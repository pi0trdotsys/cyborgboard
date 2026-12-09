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

import java.text.Normalizer

/**
 * Unambiguous Polish diacritic autocorrect (CyborgBoard).
 *
 * Rule: if the word just typed — written without any diacritics — matches
 * exactly ONE word in the Polish dictionary after stripping diacritics
 * (`zrobic` -> `zrobić`, `ktory` -> `który`, `sasiad` -> `sąsiad`), it is
 * replaced when the user presses space. Anything else is left alone:
 *
 * - the typed word is already a valid dictionary word (`te`, `na`, `nie`)
 *   -> no correction, the user typed a real word;
 * - the stripped form is ambiguous (`zle` -> `źle` / `złe`,
 *   `zeby` -> `żeby` / `zęby`, `ksiazka` -> `książka` / `książką`)
 *   -> no correction, only a suggestion could disambiguate;
 * - the typed word already contains a diacritic (`zróbic`, `ą`) -> no
 *   correction, the user is already typing diacritics deliberately;
 * - the word is capitalised beyond the first letter, all-caps, or
 *   contains digits or other non-letters (`ZROBIC`, `zrobic2`, `McDonald`)
 *   -> no correction (proper nouns, acronyms, codes);
 * - the word is part of a longer token (URL, e-mail, number, hyphenated
 *   word: `www.onet.pl`, `test@zrobic`, `123zrobic`, `ala-ma`)
 *   -> no correction, see [extractWordBeforeCursor].
 *
 * This object is pure Kotlin with no Android dependencies, so the rule is
 * fully unit-testable on the JVM. The dictionary itself lives in
 * `ime/dict/pl.json` (see its README-pl.md for source and licence).
 */
object DiacriticAutocorrect {

    /** Chars allowed directly before a correctable word (start of word). */
    private val wordStartPredecessors = setOf('(', '[', '{', '\'', '"', '„', '«')

    /**
     * Removes Polish diacritics from [word] (`zrobić` -> `zrobic`).
     *
     * Note: `ł`/`Ł` have no NFD decomposition, so they are mapped
     * explicitly; the remaining diacritics decompose under NFD and the
     * combining marks are dropped.
     */
    fun stripDiacritics(word: String): String {
        val withoutStrokeL = word.replace('ł', 'l').replace('Ł', 'L')
        val decomposed = Normalizer.normalize(withoutStrokeL, Normalizer.Form.NFD)
        return decomposed.filter { it.category != CharCategory.NON_SPACING_MARK }
    }

    /**
     * Builds the lookup index used by [findDiacriticCorrection]: maps a
     * diacritic-stripped word form to all dictionary words with that shape.
     */
    fun buildStrippedIndex(words: Collection<String>): Map<String, List<String>> {
        return words.groupBy { stripDiacritics(it) }
    }

    /**
     * Returns the unambiguous diacritic correction for [word], or null if
     * the word must be left alone (see the class doc).
     *
     * @param word the word as typed by the user.
     * @param strippedIndex index from [buildStrippedIndex] for the active
     *  dictionary.
     * @param dictionary the set of valid words of the active dictionary.
     */
    fun findDiacriticCorrection(
        word: String,
        strippedIndex: Map<String, List<String>>,
        dictionary: Set<String>,
    ): String? {
        if (word.isEmpty() || word.any { !it.isLetter() }) return null
        // ALL-CAPS (acronyms, shouting) is never corrected.
        if (word.all { it.isUpperCase() }) return null
        // Mixed case (proper nouns, camelCase) is never corrected.
        if (word[0].isUpperCase() && word.drop(1).any { it.isUpperCase() }) return null
        val lower = word.lowercase()
        // The user already typed a diacritic: leave the word alone.
        if (stripDiacritics(lower) != lower) return null
        // Already a valid word: leave it alone.
        if (lower in dictionary) return null
        val candidates = strippedIndex[stripDiacritics(lower)]
            ?.filter { it != lower }
            ?: return null
        // Ambiguous stripped form: only a suggestion could disambiguate.
        if (candidates.size != 1) return null
        val correction = candidates[0]
        // Sentence-initial capitalisation is preserved.
        return if (word[0].isUpperCase()) {
            correction.replaceFirstChar { it.uppercaseChar() }
        } else {
            correction
        }
    }

    /**
     * Extracts the word directly before the cursor from [textBefore], or
     * null if there is no correctable word there.
     *
     * Returns null when the trailing letter run is empty, or when the char
     * before the run shows the run is part of a longer token (URL, e-mail,
     * number, hyphenated word). A word at the start of the text or after
     * whitespace / opening punctuation is returned as-is.
     */
    fun extractWordBeforeCursor(textBefore: String): String? {
        var start = textBefore.length
        while (start > 0 && textBefore[start - 1].isLetter()) {
            start--
        }
        if (start == textBefore.length) return null
        if (start > 0) {
            val prev = textBefore[start - 1]
            if (!prev.isWhitespace() && prev !in wordStartPredecessors) return null
        }
        return textBefore.substring(start)
    }

    /**
     * Replaces the trailing [word] of [text] with [correction]. The caller
     * must guarantee that [text] ends with [word].
     */
    fun replaceWordAtEnd(text: String, word: String, correction: String): String {
        require(text.endsWith(word)) { "Text does not end with the given word" }
        return text.dropLast(word.length) + correction
    }
}
