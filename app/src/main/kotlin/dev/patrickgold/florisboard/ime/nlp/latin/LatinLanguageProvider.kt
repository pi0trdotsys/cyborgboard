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
import dev.patrickgold.florisboard.ime.nlp.SpellingProvider
import dev.patrickgold.florisboard.ime.nlp.SpellingResult
import dev.patrickgold.florisboard.ime.nlp.SuggestionCandidate
import dev.patrickgold.florisboard.ime.nlp.SuggestionProvider
import dev.patrickgold.florisboard.lib.devtools.flogDebug
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import org.florisboard.lib.android.readText
import org.k3lp.runtime.K3Content

/**
 * A loaded word dictionary for one language: the word -> frequency map
 * (frequency 0-255, same format as `ime/dict/data.json`) plus the
 * diacritic-stripped index used by [DiacriticAutocorrect].
 */
data class LanguageDictionary(
    val words: Map<String, Int>,
    val strippedIndex: Map<String, List<String>>,
) {
    companion object {
        val EMPTY = LanguageDictionary(emptyMap(), emptyMap())
    }
}

class LatinLanguageProvider(context: Context) : SpellingProvider, SuggestionProvider {
    companion object {
        // Default user ID used for all subtypes, unless otherwise specified.
        // See `ime/core/Subtype.kt` Line 210 and 211 for the default usage
        const val ProviderId = "org.florisboard.nlp.providers.latin"

        /** Language of the fallback dictionary (`ime/dict/data.json`). */
        const val DEFAULT_LANGUAGE = "en"

        /**
         * Asset path of the word dictionary for [language] (ISO 639 language
         * code, e.g. `pl`). Polish uses its own dictionary
         * (`ime/dict/pl.json`, see its README-pl.md for source and licence);
         * every other language falls back to the English test dictionary.
         */
        fun dictionaryAssetPathFor(language: String): String {
            return if (language == "pl") "ime/dict/pl.json" else "ime/dict/data.json"
        }
    }

    private val appContext by context.appContext()

    /**
     * Loaded dictionaries by language. Published via a volatile reference so
     * [getDiacriticCorrection] can read it lock-free from the input path
     * (no suspension, no blocking); loading happens in [preload] on IO.
     * A repeated preload for the same language is a harmless no-op.
     */
    @Volatile
    private var dictionaries: Map<String, LanguageDictionary> = emptyMap()

    private val wordDataSerializer = MapSerializer(String.serializer(), Int.serializer())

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

        // Load the dictionary for this subtype's language (Polish gets
        // pl.json, everything else falls back to data.json). Dictionaries
        // are cached per language, so switching between two subtypes keeps
        // both loaded instead of reloading on every switch.
        val language = subtype.primaryLocale.language
        if (dictionaries.containsKey(language)) return@withContext
        val rawData = appContext.assets.readText(dictionaryAssetPathFor(language))
        val jsonData = Json.decodeFromString(wordDataSerializer, rawData)
        val dictionary = LanguageDictionary(
            words = jsonData,
            strippedIndex = DiacriticAutocorrect.buildStrippedIndex(jsonData.keys),
        )
        dictionaries = dictionaries + (language to dictionary)
    }

    /**
     * Unambiguous diacritic correction for [word] in [language]
     * (see [DiacriticAutocorrect]).
     *
     * Synchronous and lock-free on purpose: it is called from the input
     * path (space key) where suspending or blocking is not acceptable.
     * Returns null when no dictionary for [language] is loaded yet, when
     * [isPrivateSession] is true (no learning/autocorrect in password or
     * incognito fields), or when the word must be left alone.
     */
    fun getDiacriticCorrection(word: String, language: String, isPrivateSession: Boolean): String? {
        if (isPrivateSession) return null
        val dictionary = dictionaries[language] ?: return null
        return DiacriticAutocorrect.findDiacriticCorrection(
            word = word,
            strippedIndex = dictionary.strippedIndex,
            dictionary = dictionary.words.keys,
        )
    }

    private fun dictionaryFor(subtype: Subtype): LanguageDictionary {
        val language = subtype.primaryLocale.language
        return dictionaries[language] ?: dictionaries[DEFAULT_LANGUAGE] ?: LanguageDictionary.EMPTY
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
        content: K3Content,
        maxCandidateCount: Int,
        allowPossiblyOffensive: Boolean,
        isPrivateSession: Boolean,
    ): List<SuggestionCandidate> {
        return emptyList()
        /*val word = content.composingText.ifBlank { "next" }
        val suggestions = buildList {
            for (n in 0 until maxCandidateCount) {
                add(WordSuggestionCandidate(
                    text = "$word$n",
                    secondaryText = if (n % 2 == 1) "secondary" else null,
                    confidence = 0.5,
                    isEligibleForAutoCommit = false,//n == 0 && word.startsWith("auto"),
                    // We set ourselves as the source provider so we can get notify events for our candidate
                    sourceProvider = this@LatinLanguageProvider,
                ))
            }
        }
        return suggestions*/
    }

    override suspend fun notifySuggestionAccepted(subtype: Subtype, candidate: SuggestionCandidate) {
        // We can use flogDebug, flogInfo, flogWarning and flogError for debug logging, which is a wrapper for Logcat
        flogDebug { candidate.toString() }
    }

    override suspend fun notifySuggestionReverted(subtype: Subtype, candidate: SuggestionCandidate) {
        flogDebug { candidate.toString() }
    }

    override suspend fun removeSuggestion(subtype: Subtype, candidate: SuggestionCandidate): Boolean {
        flogDebug { candidate.toString() }
        return false
    }

    override suspend fun getListOfWords(subtype: Subtype): List<String> {
        return dictionaryFor(subtype).words.keys.toList()
    }

    override suspend fun getFrequencyForWord(subtype: Subtype, word: String): Double {
        return (dictionaryFor(subtype).words[word] ?: 0) / 255.0
    }

    override suspend fun destroy() {
        // Here we have the chance to de-allocate memory and finish our work. However this might never be called if
        // the app process is killed (which will most likely always be the case).
    }
}
