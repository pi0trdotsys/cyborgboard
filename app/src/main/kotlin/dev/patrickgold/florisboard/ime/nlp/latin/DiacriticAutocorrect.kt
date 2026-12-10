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
 * Rule: a word typed without Polish letters is replaced on space when the dictionary
 * has a diacritic form of it (`zrobic` -> `zrobić`, `ktory` -> `który`, `dziekuje` -> `dziękuję`).
 * The correction is chosen by frequency and only when it is clear-cut:
 *
 * - one candidate, or one that beats the runner-up by [AMBIGUITY_MARGIN] score points;
 * - truly ambiguous forms stay untouched (`zle` -> `źle` / `złe`, `ksiazka` -> `książka` / `książką`);
 * - a typed word that is itself valid is kept (`te`, `ze`, `na`), unless it is at least
 *   [MIN_LENGTH_FOR_VALID_WORD_FIX] letters long and its diacritic form is far more common
 *   (`chce` -> `chcę`).
 *
 * Anything else is left alone:
 *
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

    /** Score margin (frequency, 128..255 log scale) by which the best candidate must beat the runner-up. */
    private const val AMBIGUITY_MARGIN = 15

    /** Margin by which a diacritic form must beat a typed word that is itself valid (e.g. `chce` -> `chcę`). */
    private const val VALID_WORD_MARGIN = 20

    /** Score points taken off a candidate for every diacritic it adds: `która` (one) beats `którą` (two) for `ktora`. */
    private const val EXTRA_DIACRITIC_PENALTY = 6

    /** Number of letters in which [candidate] differs from [typed] (the diacritics it adds). */
    private fun changes(typed: String, candidate: String): Int {
        if (typed.length != candidate.length) return 0
        var n = 0
        for (i in typed.indices) if (typed[i] != candidate[i]) n++
        return n
    }

    /** Valid typed words shorter than this are never corrected (`ze`, `te`, `ja`). */
    private const val MIN_LENGTH_FOR_VALID_WORD_FIX = 4

    /**
     * Returns the diacritic correction for [word], or null if the word must be left alone (see the class doc).
     *
     * @param word the word as typed by the user.
     * @param strippedIndex index from [buildStrippedIndex] for the active dictionary.
     * @param dictionary the active dictionary (word -> frequency score).
     * @param bonus extra score points for a candidate, e.g. when the previous word makes it more likely.
     */
    fun findDiacriticCorrection(
        word: String,
        strippedIndex: Map<String, List<String>>,
        dictionary: Map<String, Int>,
        bonus: (String) -> Int = { 0 },
    ): String? {
        if (word.isEmpty() || word.any { !it.isLetter() }) return null
        // ALL-CAPS (acronyms, shouting) is never corrected.
        if (word.all { it.isUpperCase() }) return null
        // Mixed case (proper nouns, camelCase) is never corrected.
        if (word[0].isUpperCase() && word.drop(1).any { it.isUpperCase() }) return null
        val lower = word.lowercase()
        // The user already typed a diacritic: leave the word alone.
        if (stripDiacritics(lower) != lower) return null
        val typedScore = dictionary[lower]
        val ranked = strippedIndex[stripDiacritics(lower)]
            ?.filter { it != lower }
            ?.sortedByDescending { (dictionary[it] ?: 0) + bonus(it) - EXTRA_DIACRITIC_PENALTY * changes(lower, it) }
            ?: return null
        if (ranked.isEmpty()) return null
        val best = ranked[0]
        fun effective(w: String) = (dictionary[w] ?: 0) + bonus(w) - EXTRA_DIACRITIC_PENALTY * changes(lower, w)
        val bestScore = effective(best)
        val correction = when {
            // A real word was typed: only fix it when the diacritic form is far more common.
            typedScore != null ->
                if (lower.length >= MIN_LENGTH_FOR_VALID_WORD_FIX && (dictionary[best] ?: 0) + bonus(best) - typedScore >= VALID_WORD_MARGIN) best else null
            ranked.size == 1 -> best
            // Several candidates: only when one clearly dominates (`dziekuje` -> `dziękuję`, but not `zle`).
            bestScore - effective(ranked[1]) >= AMBIGUITY_MARGIN -> best
            else -> null
        } ?: return null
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
