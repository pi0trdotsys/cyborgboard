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

/**
 * Polish spelling by ear: `ó`/`u`, `rz`/`ż` and `ch`/`h` sound the same, so people mix them up
 * (`zulty` for `żółty`, `hleb` for `chleb`, `morze` for `może`).
 *
 * Every dictionary word gets a canonical form ([canon]): `ż` becomes `rz`, `ch` becomes `h`, the other
 * Polish diacritics are dropped, and `ó` is kept. A typed word stands for every spelling that
 * [variants] derives from it, so a lookup of the variants in the canonical index finds the intended word.
 */
object Orthography {
    private val plain = mapOf('ą' to 'a', 'ę' to 'e', 'ć' to 'c', 'ń' to 'n', 'ś' to 's', 'ź' to 'z', 'ł' to 'l')
    private const val MAX_FLIPS = 6

    fun canon(word: String): String {
        val sb = StringBuilder(word.length + 2)
        for (ch in word.lowercase()) {
            val p = plain[ch]
            when {
                p != null -> sb.append(p)
                ch == 'ż' -> sb.append("rz")
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace("ch", "h")
    }

    /** Canonical forms the typed [word] may stand for (itself included). */
    fun variants(word: String): Set<String> {
        val base = canon(word)
        val positions = base.indices.filter { base[it] == 'u' || base[it] == 'o' || base[it] == 'ó' || base[it] == 'z' }
        if (positions.size > MAX_FLIPS) return setOf(base)
        val out = LinkedHashSet<String>()
        for (mask in 0 until (1 shl positions.size)) {
            val sb = StringBuilder()
            var last = 0
            for ((i, pos) in positions.withIndex()) {
                sb.append(base, last, pos)
                val flip = (mask shr i) and 1 == 1
                sb.append(
                    when (base[pos]) {
                        'u' -> if (flip) "ó" else "u"
                        'o' -> if (flip) "ó" else "o"
                        'ó' -> if (flip) "u" else "ó"
                        else -> if (flip) "rz" else "z"
                    },
                )
                last = pos + 1
            }
            sb.append(base, last, base.length)
            out.add(sb.toString())
        }
        return out
    }
}

/**
 * The whole autocorrect decision for the Polish provider as pure Kotlin (no Android), so it can be measured
 * against a corpus on the JVM. Order: missing diacritics, spelling by ear, then keyboard typos. A word that is
 * in the dictionary is only changed when the previous word makes another spelling clearly more likely.
 *
 * @param data word -> frequency score (128..255), shared with the provider, which adds learned words.
 * @param pairWeight how often [word] follows [previous] (0 when unknown); built-in phrases and the user's history.
 * @param foreignWords words of other languages (English, commands, tool names) that are never "corrected".
 */
class AutocorrectEngine(
    private val data: MutableMap<String, Int>,
    private val foreignWords: Set<String> = emptySet(),
    private val pairWeight: (previous: String, word: String) -> Int = { _, _ -> 0 },
) {
    private val strippedIndex: MutableMap<String, List<String>> = HashMap(DiacriticAutocorrect.buildStrippedIndex(data.keys))
    private val typoIndex = TypoCorrector.Index(data.keys)
    private val orthoIndex = HashMap<String, MutableList<String>>()

    init {
        for (w in data.keys) indexOrtho(w)
    }

    private fun indexOrtho(w: String) {
        val list = orthoIndex.getOrPut(Orthography.canon(w)) { ArrayList(2) }
        if (w !in list) list.add(w)
    }

    /** Adds (or raises the score of) a word, e.g. a learned one. */
    fun add(word: String, score: Int) {
        val isNew = word !in data
        data[word] = maxOf(data[word] ?: 0, score)
        val key = DiacriticAutocorrect.stripDiacritics(word)
        if (word !in (strippedIndex[key] ?: emptyList())) strippedIndex[key] = (strippedIndex[key] ?: emptyList()) + word
        if (isNew) typoIndex.add(word)
        indexOrtho(word)
    }

    /** Suggestions for a mistyped word. [fix] is applied automatically, [alternatives] go to the suggestion bar. */
    class Result(val fix: String?, val alternatives: List<String>) {
        companion object { val NONE = Result(null, emptyList()) }
    }

    private fun contextPoints(previous: String?, word: String): Int =
        if (previous != null && pairWeight(previous, word) > 0) CONTEXT_POINTS else 0

    fun correct(typed: String, previousWord: String?, sentenceStart: Boolean = false): Result {
        if (typed.isBlank()) return Result.NONE
        val prefix = typed.lowercase()
        val prev = previousWord?.lowercase()?.takeIf { it.isNotEmpty() }
        fun points(w: String) = (data[w] ?: 128) + contextPoints(prev, w)
        fun score(w: String) = (points(w) - 128) / 127.0

        // 1) a word without its Polish letters
        var fix: String? = DiacriticAutocorrect.findDiacriticCorrection(typed, strippedIndex, data) { contextPoints(prev, it) }
            ?.lowercase()
        val alternatives = ArrayList<String>()

        // The first word of a sentence is capitalised by the keyboard itself, so a capital there says nothing.
        val startsLower = sentenceStart || !typed[0].isUpperCase()
        val letters = prefix.all { it.isLetter() }
        if (fix == null && letters && startsLower) {
            val typedScore = data[prefix]
            // A word the dictionary has with a very low score is often a typo in the source (`wszytsko`): treat it as
            // unknown, but then only a much more common word one slip away may replace it.
            val weak = typedScore != null && typedScore < WEAK_BELOW
            val foreign = prefix in foreignWords
            val valid = (typedScore != null && !weak) || foreign
            fun betterThanTyped(w: String) = !weak || (points(w) - points(prefix) >= WEAK_GAP)
            // 2) spelling by ear (ó/u, rz/ż, ch/h)
            val ortho = if (foreign) emptyList() else orthoCandidates(prefix).filter(::betterThanTyped)
            if (!valid) {
                val ranked = ortho.sortedByDescending { points(it) }
                if (ranked.isNotEmpty()) {
                    val best = ranked[0]
                    val second = ranked.getOrNull(1)
                    if (score(best) >= MIN_ORTHO_SCORE && (second == null || points(best) - points(second) >= DOMINANCE)) fix = best
                    alternatives += ranked.filter { it != fix }.take(2)
                }
            } else if (prev != null && !foreign && pairWeight(prev, prefix) == 0) {
                // a real word, but the previous word asks for its sound-alike or its diacritic form
                // (`nie morze` -> `nie może`, `wiem ze` -> `wiem że`, `widzę ja` -> `widzę ją`)
                val alternatives = (orthoCandidates(prefix) + (strippedIndex[DiacriticAutocorrect.stripDiacritics(prefix)] ?: emptyList()))
                    .filter { it != prefix }
                fix = alternatives.filter { pairWeight(prev, it) > 0 && (data[prefix] ?: 0) - (data[it] ?: 0) < CONTEXT_SWAP_MAX_LOSS }
                    .maxByOrNull { points(it) }
            }
            // 3) keyboard typos in a word the dictionary does not know
            if (fix == null && !valid) {
                // A capital at the start of a sentence may be a name (`Sopot`, `Katowice`): there only the safest slips
                // count (letter typed twice, two letters swapped) or a long word with a single missing letter.
                val cautious = sentenceStart && typed[0].isUpperCase()
                val cands = TypoCorrector.candidates(prefix, typoIndex, ::score).filter {
                    betterThanTyped(it.word) && (!weak || it.cost <= WEAK_MAX_COST) &&
                        (!cautious || it.cost <= 0.6 || prefix.length >= CAUTIOUS_MIN_LENGTH)
                }
                fix = TypoCorrector.autoCorrection(prefix, cands, ::score)
                alternatives += cands.map { it.word }.filter { it != fix && it !in alternatives }.take(3)
            }
        }
        return Result(fix, alternatives.filter { !it.equals(fix, true) }.distinct().take(3))
    }

    /** For tests and tuning: the typo candidates with their costs, as one line. */
    fun explain(typed: String, previousWord: String?): String {
        val prefix = typed.lowercase()
        val prev = previousWord?.lowercase()
        fun score(w: String) = (((data[w] ?: 128) + contextPoints(prev, w)) - 128) / 127.0
        val c = TypoCorrector.candidates(prefix, typoIndex, ::score, max = 6)
        return c.joinToString { "${it.word}(cost %.2f, score %.2f)".format(it.cost, score(it.word)) }
    }

    private fun orthoCandidates(prefix: String): List<String> {
        val out = LinkedHashSet<String>()
        for (v in Orthography.variants(prefix)) orthoIndex[v]?.let { out.addAll(it) }
        out.remove(prefix)
        return out.toList()
    }

    companion object {
        /** Score points a known phrase adds to a word, on the dictionary's 128..255 scale. */
        const val CONTEXT_POINTS = 25
        private const val DOMINANCE = 15
        private const val MIN_ORTHO_SCORE = 0.03
        private const val CONTEXT_SWAP_MAX_LOSS = 90
        /** Dictionary scores below this mark a word as possibly a typo of the source corpus. */
        private const val WEAK_BELOW = 150
        private const val WEAK_GAP = 70
        private const val WEAK_MAX_COST = 0.6
        private const val CAUTIOUS_MIN_LENGTH = 9
    }
}
