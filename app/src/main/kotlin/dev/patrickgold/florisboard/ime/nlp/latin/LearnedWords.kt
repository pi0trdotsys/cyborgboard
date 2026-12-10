/*
 * Copyright (C) 2026 The FlorisBoard Contributors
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

import org.json.JSONObject
import java.io.File

/**
 * Words and word pairs learned from the user's own typing (CyborgBoard). A word becomes "known" after it was
 * committed [LEARN_THRESHOLD] times (so a single typo does not pollute the dictionary), or at once when the
 * user reverts an autocorrection of it. Stored as a small JSON file in the app's private storage.
 */
class LearnedWords(private val file: File) {
    private val words = HashMap<String, Int>()
    private val pairs = HashMap<String, Int>()
    @Volatile private var dirty = false

    @Synchronized
    fun load() {
        words.clear(); pairs.clear()
        if (!file.exists()) return
        runCatching {
            val o = JSONObject(file.readText())
            o.optJSONObject("words")?.let { w -> w.keys().forEach { words[it] = w.getInt(it) } }
            o.optJSONObject("pairs")?.let { p -> p.keys().forEach { pairs[it] = p.getInt(it) } }
        }
    }

    @Synchronized
    fun save() {
        if (!dirty) return
        runCatching {
            val o = JSONObject()
            o.put("words", JSONObject(words as Map<*, *>))
            o.put("pairs", JSONObject(pairs as Map<*, *>))
            file.writeText(o.toString())
            dirty = false
        }
    }

    @Synchronized fun knownWords(): List<String> = words.filterValues { it >= LEARN_THRESHOLD }.keys.toList()

    @Synchronized fun isKnown(word: String): Boolean = (words[word] ?: 0) >= LEARN_THRESHOLD

    /** Returns true when the word has just become known. */
    @Synchronized
    fun learnWord(word: String): Boolean {
        val before = words[word] ?: 0
        words[word] = before + 1
        dirty = true
        return before < LEARN_THRESHOLD && before + 1 >= LEARN_THRESHOLD
    }

    @Synchronized
    fun forceKnown(word: String) {
        if ((words[word] ?: 0) < LEARN_THRESHOLD) { words[word] = LEARN_THRESHOLD; dirty = true }
    }

    @Synchronized
    fun learnPair(previous: String, word: String) {
        if (pairs.size > MAX_PAIRS) return
        val k = "$previous $word"
        pairs[k] = (pairs[k] ?: 0) + 1
        dirty = true
    }

    /** Words that followed [previous] before, most frequent first. */
    @Synchronized
    fun nextWords(previous: String, max: Int): List<String> {
        val p = "$previous "
        return pairs.entries.filter { it.key.startsWith(p) }.sortedByDescending { it.value }
            .take(max).map { it.key.removePrefix(p) }
    }

    @Synchronized
    fun clear() { words.clear(); pairs.clear(); dirty = true; save() }

    companion object {
        const val LEARN_THRESHOLD = 3
        private const val MAX_PAIRS = 20000
    }
}
