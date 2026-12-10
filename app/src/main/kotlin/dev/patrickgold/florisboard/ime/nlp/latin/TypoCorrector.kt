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

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Typo correction for the Latin/Polish provider (CyborgBoard): a weighted edit distance that knows the
 * QWERTY layout, so `pzoodrawiam` -> `pozdrawiam` is found and a slip to a neighbouring key is cheaper than
 * a random substitution. Diacritics are ignored when comparing (`ą` is `a`), the diacritic form is picked
 * by the dictionary word itself.
 *
 * Pure Kotlin, no Android dependencies.
 */
object TypoCorrector {
    private const val ADJACENT_SUBSTITUTION = 0.6
    private const val OTHER_SUBSTITUTION = 1.0
    private const val INSERT_DELETE = 1.0
    private const val TRANSPOSITION = 0.6
    /** A letter typed twice (`kochamm`) is the most common slip, cheaper than a random extra letter. */
    private const val DOUBLED_LETTER = 0.5
    /** How much a word's frequency (0..1) counts against edit cost when ranking. */
    private const val FREQ_WEIGHT = 1.0

    private val rows = listOf("qwertyuiop" to 0.0, "asdfghjkl" to 0.25, "zxcvbnm" to 0.75)
    private val pos: Map<Char, Pair<Double, Double>> = buildMap {
        rows.forEachIndexed { r, (letters, off) -> letters.forEachIndexed { c, ch -> put(ch, (c + off) to r.toDouble()) } }
    }

    fun areAdjacent(a: Char, b: Char): Boolean {
        val pa = pos[a] ?: return false
        val pb = pos[b] ?: return false
        val dx = pa.first - pb.first
        val dy = pa.second - pb.second
        return a != b && sqrt(dx * dx + dy * dy) <= 1.2
    }

    /** Weighted Damerau-Levenshtein distance of [a] and [b], or [limit] + 1 when it exceeds [limit]. */
    fun distance(a: String, b: String, limit: Double): Double {
        if (abs(a.length - b.length) * INSERT_DELETE > limit) return limit + 1
        val n = a.length
        val m = b.length
        var prev2 = DoubleArray(m + 1)
        var prev = DoubleArray(m + 1) { it * INSERT_DELETE }
        for (i in 1..n) {
            val cur = DoubleArray(m + 1)
            cur[0] = i * INSERT_DELETE
            var rowMin = cur[0]
            for (j in 1..m) {
                val sub = if (a[i - 1] == b[j - 1]) 0.0 else if (areAdjacent(a[i - 1], b[j - 1])) ADJACENT_SUBSTITUTION else OTHER_SUBSTITUTION
                val extraTyped = if (j >= 2 && b[j - 1] == b[j - 2]) DOUBLED_LETTER else INSERT_DELETE
                var best = minOf(prev[j - 1] + sub, prev[j] + INSERT_DELETE, cur[j - 1] + extraTyped)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = minOf(best, prev2[j - 2] + TRANSPOSITION)
                }
                cur[j] = best
                if (best < rowMin) rowMin = best
            }
            if (rowMin > limit) return limit + 1
            prev2 = prev
            prev = cur
        }
        return prev[m]
    }

    class Entry(val stripped: String, val word: String, val mask: Int)

    class Index(words: Collection<String>) {
        /** Entries grouped by stripped length; [Entry.mask] is the set of letters used, for a cheap pre-filter. */
        val byLength: Array<ArrayList<Entry>> = Array(MAX_LEN + 1) { ArrayList() }

        init { for (w in words) add(w) }

        fun add(w: String) {
            val s = DiacriticAutocorrect.stripDiacritics(w)
            if (s.length in 1..MAX_LEN && s.all { it in 'a'..'z' }) byLength[s.length].add(Entry(s, w, maskOf(s)))
        }

        companion object { const val MAX_LEN = 24 }
    }

    fun maskOf(s: String): Int {
        var m = 0
        for (c in s) m = m or (1 shl (c - 'a'))
        return m
    }

    data class Candidate(val word: String, val cost: Double)

    /** Dictionary words within the typo budget of [typed], best first. [score] gives a 0..1 frequency. */
    fun candidates(typed: String, index: Index, score: (String) -> Double, max: Int = 4): List<Candidate> {
        val s = DiacriticAutocorrect.stripDiacritics(typed.lowercase())
        if (s.length < 3 || s.length > Index.MAX_LEN || s.any { it !in 'a'..'z' }) return emptyList()
        val limit = if (s.length >= 8) 1.7 else if (s.length >= 6) 1.25 else 1.05
        val sMask = maskOf(s)
        val out = ArrayList<Pair<Candidate, Double>>()
        for (len in (s.length - 1)..(s.length + 1)) {
            if (len !in 1..Index.MAX_LEN) continue
            for (e in index.byLength[len]) {
                if (Integer.bitCount(e.mask xor sMask) > 3) continue // letter sets too different
                if (e.stripped[0] != s[0] && e.stripped[1] != s[1]) continue
                val d = distance(e.stripped, s, limit)
                if (d <= limit && e.stripped != s) out.add(Candidate(e.word, d) to (d - FREQ_WEIGHT * score(e.word)))
            }
        }
        return out.sortedBy { it.second }.take(max).map { it.first }
    }

    /**
     * `czytałyście` vs `czytaliście`: same stem, only the last letters differ by a substitution that is no keyboard slip.
     * That is a different (valid) Polish ending far more often than a typo, so it is not applied automatically.
     */
    private fun looksLikeOtherInflection(typed: String, c: Candidate): Boolean {
        val s = DiacriticAutocorrect.stripDiacritics(c.word)
        if (typed.length < 7 || s.length != typed.length || c.cost < 1.0) return false
        var p = 0
        while (p < typed.length && s[p] == typed[p]) p++
        return p >= typed.length - 3
    }

    /** Whether the best candidate is safe to apply automatically on space. */
    fun autoCorrection(typed: String, cands: List<Candidate>, score: (String) -> Double): String? {
        if (typed.length < 4 || cands.isEmpty()) return null
        fun key(c: Candidate) = DiacriticAutocorrect.stripDiacritics(c.word)
        fun rank(c: Candidate) = c.cost - FREQ_WEIGHT * score(c.word)
        // Forms of the same word that only differ in diacritics count as one candidate: take the most frequent.
        val first = cands[0]
        val best = cands.filter { key(it) == key(first) }.maxByOrNull { score(it.word) } ?: first
        if (best.cost > 1.0 + (if (typed.length >= 8) 0.7 else 0.0) || score(best.word) < 0.08) return null
        if (looksLikeOtherInflection(typed, best)) return null
        val rival = cands.firstOrNull { key(it) != key(best) }
        if (rival != null && rank(rival) - rank(best) < 0.3) return null
        return best.word
    }
}
