/*
 * Copyright (C) 2022-2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.ime.nlp.latin

import android.content.Context
import dev.patrickgold.florisboard.appContext
import dev.patrickgold.florisboard.ime.core.Subtype
import dev.patrickgold.florisboard.ime.editor.EditorContent
import dev.patrickgold.florisboard.ime.nlp.SpellingProvider
import dev.patrickgold.florisboard.ime.nlp.SpellingResult
import dev.patrickgold.florisboard.ime.nlp.SuggestionCandidate
import dev.patrickgold.florisboard.ime.nlp.SuggestionProvider
import dev.patrickgold.florisboard.ime.nlp.WordSuggestionCandidate
import dev.patrickgold.florisboard.lib.devtools.flogDebug
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import org.florisboard.lib.android.readText
import org.florisboard.lib.kotlin.guardedByLock

/** Providers that learn from what the user types. */
interface LearningProvider {
    suspend fun learnWord(subtype: Subtype, word: String, previousWord: String?, isPrivateSession: Boolean)

    /** Words that are likely to follow [previous] (built-in phrases and the user's own history). */
    suspend fun nextWordSet(previous: String): Set<String>

    /** The user undid an autocorrection of [word]: from now on it is a word they mean. */
    suspend fun markIntended(subtype: Subtype, word: String, previousWord: String?)
}

class LatinLanguageProvider(context: Context) : SpellingProvider, SuggestionProvider, LearningProvider {
    companion object {
        // Default user ID used for all subtypes, unless otherwise specified.
        // See `ime/core/Subtype.kt` Line 210 and 211 for the default usage
        const val ProviderId = "org.florisboard.nlp.providers.latin"
        private const val LEARNED_SCORE = 200
        private const val FOREIGN_MIN_SCORE = 150
    }

    private val appContext by context.appContext()

    private val wordData = guardedByLock { mutableMapOf<String, Int>() }
    private val wordDataSerializer = MapSerializer(String.serializer(), Int.serializer())

    private var loadedLanguage: String? = null
    private var engine: AutocorrectEngine? = null
    private var seedPairs: Map<String, List<String>> = emptyMap()
    private val learned by lazy { LearnedWords.shared(appContext.filesDir) }
    private var seenRevision = 0
    private var foreignWords: Set<String> = emptySet()
    private var lastAutoFix: Pair<String, String>? = null // corrected -> typed
    private val saveScope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
    private var saveJob: kotlinx.coroutines.Job? = null

    override val providerId = ProviderId

    override suspend fun create() {
        // Here we initialize our provider, set up all things which are not language dependent.
    }

    override suspend fun preload(subtype: Subtype) = withContext(Dispatchers.IO) {
        // Here we have the chance to preload dictionaries and prepare a neural network for a specific language.
        // Is kept in sync with the active keyboard subtype of the user, however a new preload does not necessary mean
        // the previous language is not needed anymore (e.g. if the user constantly switches between two subtypes)

        // To read a file from the APK assets the following methods can be used:
        // appContext.assets.open()
        // appContext.assets.reader()
        // appContext.assets.bufferedReader()
        // appContext.assets.readText()
        // To copy an APK file/dir to the file system cache (appContext.cacheDir), the following methods are available:
        // appContext.assets.copy()
        // appContext.assets.copyRecursively()

        // The subtype we get here contains a lot of data, however we are only interested in subtype.primaryLocale and
        // subtype.secondaryLocales.

        val lang = if (subtype.primaryLocale.base.language == "pl") "pl" else "en"
        wordData.withLock { wordData ->
            if (wordData.isEmpty() || loadedLanguage != lang) {
                val file = if (lang == "pl") "ime/dict/pl.json" else "ime/dict/data.json"
                val rawData = appContext.assets.readText(file)
                val jsonData = Json.decodeFromString(wordDataSerializer, rawData)
                wordData.clear()
                wordData.putAll(jsonData)
                loadedLanguage = lang
                if (lang == "pl") {
                    seedPairs = loadSeedPairs()
                    foreignWords = loadForeignWords()
                    buildPolishEngine(wordData)
                } else {
                    engine = null
                    seedPairs = emptyMap()
                }
            }
        }
    }

    /** Applies the learned words to the freshly loaded dictionary and builds the engine on it. */
    private fun buildPolishEngine(data: MutableMap<String, Int>) {
        for (w in learned.knownWords()) data[w] = maxOf(data[w] ?: 0, LEARNED_SCORE)
        engine = AutocorrectEngine(data, foreignWords) { prev, word ->
            (if (seedPairs[prev]?.contains(word) == true) 1 else 0) + learned.pairCount(prev, word)
        }
        seenRevision = learned.revision
    }

    /** The user forgot, imported or cleared words in the settings: start again from the built-in dictionary. */
    private fun reloadIfLearnedChanged(data: MutableMap<String, Int>) {
        if (loadedLanguage != "pl" || learned.revision == seenRevision) return
        val raw = appContext.assets.readText("ime/dict/pl.json")
        data.clear()
        data.putAll(Json.decodeFromString(wordDataSerializer, raw))
        buildPolishEngine(data)
    }

    /** English words and tool names: they are valid in a Polish text too and must not be "corrected". */
    private fun loadForeignWords(): Set<String> = runCatching {
        val out = HashSet<String>()
        val english = Json.decodeFromString(wordDataSerializer, appContext.assets.readText("ime/dict/data.json"))
        for ((w, score) in english) if (score >= FOREIGN_MIN_SCORE && w.length >= 3 && w.all { it in 'a'..'z' }) out += w
        appContext.assets.readText("ime/dict/tech_words.txt").lineSequence().filter { !it.startsWith("#") }
            .flatMap { it.lowercase().split(Regex("\\s+")).asSequence() }.filter { it.isNotEmpty() }.forEach { out += it }
        out as Set<String>
    }.getOrDefault(emptySet())

    private fun loadSeedPairs(): Map<String, List<String>> = runCatching {
        val out = HashMap<String, MutableList<String>>()
        appContext.assets.readText("ime/dict/pl_bigrams.txt").lineSequence().forEach { line ->
            val parts = line.trim().lowercase().split(' ')
            if (parts.size == 2) out.getOrPut(parts[0]) { mutableListOf() }.add(parts[1])
        }
        out as Map<String, List<String>>
    }.getOrDefault(emptyMap())

    override suspend fun learnWord(subtype: Subtype, word: String, previousWord: String?, isPrivateSession: Boolean) {
        if (isPrivateSession || loadedLanguage != "pl") return
        val w = word.lowercase()
        if (w.length < 3 || w.any { !it.isLetter() }) return
        wordData.withLock { data ->
            if (data.containsKey(w) && !learned.isKnown(w)) {
                // already part of the built-in dictionary
            } else if (learned.learnWord(w)) {
                addToIndexes(data, w, LEARNED_SCORE)
            }
            val prev = previousWord?.lowercase()
            if (prev != null && prev.length >= 1 && prev.all { it.isLetter() }) learned.learnPair(prev, w)
        }
        scheduleSave()
    }

    override suspend fun markIntended(subtype: Subtype, word: String, previousWord: String?) {
        if (loadedLanguage != "pl") return
        val w = word.lowercase()
        if (w.length < 2 || w.any { !it.isLetter() }) return
        wordData.withLock { data ->
            learned.forceKnown(w)
            addToIndexes(data, w, LEARNED_SCORE)
            val prev = previousWord?.lowercase()
            if (prev != null && prev.all { it.isLetter() }) learned.learnPair(prev, w)
        }
        scheduleSave()
    }

    private fun addToIndexes(data: MutableMap<String, Int>, w: String, score: Int) {
        val e = engine
        if (e != null) e.add(w, score) else data[w] = maxOf(data[w] ?: 0, score)
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = saveScope.launch {
            kotlinx.coroutines.delay(3000)
            learned.save()
        }
    }

    override suspend fun spell(
        subtype: Subtype,
        word: String,
        precedingWords: List<String>,
        followingWords: List<String>,
        maxSuggestionCount: Int,
        allowPossiblyOffensive: Boolean,
        isPrivateSession: Boolean,
    ): SpellingResult {
        return when (word.lowercase()) {
            // Use typo for typing errors
            "typo" -> SpellingResult.typo(arrayOf("typo1", "typo2", "typo3"))
            // Use grammar error if the algorithm can detect this. On Android 11 and lower grammar errors are visually
            // marked as typos due to a lack of support
            "gerror" -> SpellingResult.grammarError(arrayOf("grammar1", "grammar2", "grammar3"))
            // Use valid word for valid input
            else -> SpellingResult.validWord()
        }
    }

    override suspend fun suggest(
        subtype: Subtype,
        content: EditorContent,
        maxCandidateCount: Int,
        allowPossiblyOffensive: Boolean,
        isPrivateSession: Boolean,
    ): List<SuggestionCandidate> {
        val typed = content.composingText
        if (typed.isBlank()) return nextWordSuggestions(content, maxCandidateCount, isPrivateSession)
        val prefix = typed.lowercase()
        val capitalize = typed.first().isUpperCase()
        val allCaps = typed.length > 1 && typed.all { !it.isLetter() || it.isUpperCase() }
        fun styled(word: String) = when {
            allCaps -> word.uppercase()
            capitalize -> word.replaceFirstChar { it.uppercase() }
            else -> word
        }
        fun candidate(word: String, confidence: Double, auto: Boolean) = WordSuggestionCandidate(
            text = styled(word),
            confidence = confidence,
            isEligibleForAutoCommit = auto,
            sourceProvider = this@LatinLanguageProvider,
        )
        return wordData.withLock { data ->
            reloadIfLearnedChanged(data)
            val engine = engine
            val isPolish = loadedLanguage == "pl" && !isPrivateSession && engine != null
            val outcome = if (isPolish) engine!!.correct(typed, previousWordOf(content), isSentenceStart(content)) else AutocorrectEngine.Result.NONE
            val fix = outcome.fix
            val result = ArrayList<SuggestionCandidate>()
            if (fix != null) {
                lastAutoFix = fix.lowercase() to prefix
                result += candidate(fix, 1.0, true)
            }
            outcome.alternatives.forEach { result += candidate(it, 0.7, false) }
            val room = maxCandidateCount - result.size
            if (room > 0) {
                data.entries.asSequence()
                    .filter { it.key.startsWith(prefix) && it.key != prefix && !it.key.equals(fix, true) }
                    .sortedByDescending { it.value }
                    .take(room)
                    .forEach { (word, sc) -> result += candidate(word, sc / 255.0, false) }
            }
            result
        }
    }

    /** True when the composing word opens a sentence: start of the text, or after `.`, `!`, `?` or a line break. */
    private fun isSentenceStart(content: EditorContent): Boolean {
        val before = if (content.localComposing.isValid) {
            content.text.substring(0, content.localComposing.start.coerceIn(0, content.text.length))
        } else content.textBeforeSelection
        val trimmed = before.trimEnd()
        if (trimmed.isEmpty()) return true
        if (before.last() == '\n') return true
        return before.last().isWhitespace() && trimmed.last() in ".!?…"
    }

    /** The word before the composing word, for context. */
    private fun previousWordOf(content: EditorContent): String? {
        val before = if (content.localComposing.isValid) {
            content.text.substring(0, content.localComposing.start.coerceIn(0, content.text.length))
        } else content.textBeforeSelection
        if (before.isEmpty() || !before.last().isWhitespace()) return null
        return before.trimEnd().takeLastWhile { it.isLetter() }.lowercase().ifEmpty { null }
    }

    override suspend fun nextWordSet(previous: String): Set<String> {
        if (loadedLanguage != "pl") return emptySet()
        val p = previous.lowercase()
        return (learned.nextWords(p, 50) + (seedPairs[p] ?: emptyList())).toSet()
    }

    private suspend fun nextWordSuggestions(content: EditorContent, max: Int, isPrivate: Boolean): List<SuggestionCandidate> {
        if (loadedLanguage != "pl" || isPrivate) return emptyList()
        val before = content.textBeforeSelection
        if (before.isEmpty() || !before.last().isWhitespace()) return emptyList()
        val prev = before.trimEnd().takeLastWhile { it.isLetter() }.lowercase()
        if (prev.isEmpty()) return emptyList()
        val words = (learned.nextWords(prev, max) + (seedPairs[prev] ?: emptyList())).distinct().take(max)
        return words.map {
            WordSuggestionCandidate(text = it, confidence = 0.5, isEligibleForAutoCommit = false, sourceProvider = this)
        }
    }

    override suspend fun notifySuggestionAccepted(subtype: Subtype, candidate: SuggestionCandidate) {
        // We can use flogDebug, flogInfo, flogWarning and flogError for debug logging, which is a wrapper for Logcat
        flogDebug { candidate.toString() }
    }

    override suspend fun notifySuggestionReverted(subtype: Subtype, candidate: SuggestionCandidate) {
        flogDebug { candidate.toString() }
        // The user undid an autocorrection: treat the original word as intended from now on.
        val fix = lastAutoFix
        if (fix != null && candidate.text.toString().lowercase() == fix.first) {
            wordData.withLock { data ->
                learned.forceKnown(fix.second)
                addToIndexes(data, fix.second, LEARNED_SCORE)
            }
            scheduleSave()
        }
    }

    override suspend fun removeSuggestion(subtype: Subtype, candidate: SuggestionCandidate): Boolean {
        flogDebug { candidate.toString() }
        return false
    }

    override suspend fun getListOfWords(subtype: Subtype): List<String> {
        return wordData.withLock { it.keys.toList() }
    }

    override suspend fun getFrequencyForWord(subtype: Subtype, word: String): Double {
        return wordData.withLock { it.getOrDefault(word, 0) / 255.0 }
    }

    override suspend fun destroy() {
        // Here we have the chance to de-allocate memory and finish our work. However this might never be called if
        // the app process is killed (which will most likely always be the case).
    }
}
