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

import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Runs the real Polish dictionary and the hand-written corpus in `src/test/resources/pl_autocorrect_corpus.tsv`
 * through [AutocorrectEngine] and prints a report to `build/autocorrect-report.txt`.
 *
 * Corpus lines: `typed<TAB>expected<TAB>previous word (- for none)<TAB>category`. `expected` of `=` means
 * the word must stay unchanged. The thresholds below keep today's quality from slipping; raise them when the
 * engine improves.
 */
class AutocorrectCorpusTest {
    private class Row(val typed: String, val expected: String, val prev: String?, val category: String, val start: Boolean = false)

    private val dictionary: MutableMap<String, Int> = Json.decodeFromString(
        MapSerializer(String.serializer(), Int.serializer()),
        File("src/main/assets/ime/dict/pl.json").readText(),
    ).toMutableMap()

    private val seedPairs: Map<String, Set<String>> = File("src/main/assets/ime/dict/pl_bigrams.txt").readLines()
        .map { it.trim().lowercase().split(' ') }.filter { it.size == 2 }
        .groupBy({ it[0] }, { it[1] }).mapValues { it.value.toSet() }

    private val foreign: Set<String> = buildSet {
        val english = Json.decodeFromString(
            MapSerializer(String.serializer(), Int.serializer()), File("src/main/assets/ime/dict/data.json").readText())
        for ((w, s) in english) if (s >= 150 && w.length >= 3 && w.all { it in 'a'..'z' }) add(w)
        File("src/main/assets/ime/dict/tech_words.txt").readLines().filter { !it.startsWith("#") }
            .flatMap { it.lowercase().split(Regex("\\s+")) }.filter { it.isNotEmpty() }.forEach { add(it) }
    }

    private val rows: List<Row> = File("src/test/resources/pl_autocorrect_corpus.tsv").readLines()
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .map { l -> l.split('\t').let { Row(it[0], it[1], it[2].takeIf { p -> p != "-" && p != "^" }, it[3], it[2] == "^") } }

    private var explain: (String, String?) -> String = { _, _ -> "" }
    private var rareChanged = 0

    private fun run(): Pair<List<Pair<Row, String?>>, String> {
        val engine = AutocorrectEngine(dictionary, foreign) { prev, word -> if (seedPairs[prev]?.contains(word) == true) 1 else 0 }
        val results = rows.map { r -> r to engine.correct(r.typed, r.prev, r.start).fix }
        explain = { typed, prev -> engine.explain(typed, prev) }
        val sb = StringBuilder()
        sb.appendLine("category        total  right  missed  wrong-fix  false-fix")
        var falseFixes = 0
        var rightFixes = 0
        var wantedFixes = 0
        for ((cat, list) in results.groupBy { it.first.category }) {
            var right = 0; var missed = 0; var wrong = 0; var falseFix = 0
            for ((r, fix) in list) {
                val changed = fix != null && !fix.equals(r.typed, true)
                if (r.expected == "=") { if (changed) falseFix++ else right++ }
                else if (!changed) missed++ else if (fix.equals(r.expected, true)) right++ else wrong++
            }
            sb.appendLine("%-14s %5d %6d %7d %10d %10d".format(cat, list.size, right, missed, wrong, falseFix))
            falseFixes += falseFix
            if (cat in FIX_CATEGORIES) { rightFixes += right; wantedFixes += list.size }
        }
        sb.appendLine()
        sb.appendLine("wanted fixes applied correctly: $rightFixes / $wantedFixes; words changed that should have stayed: $falseFixes")
        sb.appendLine()
        for ((r, fix) in results) {
            val changed = fix != null && !fix.equals(r.typed, true)
            val ok = if (r.expected == "=") !changed else changed && fix.equals(r.expected, true)
            if (!ok) {
                sb.appendLine("[${r.category}] ${r.prev ?: "-"} | ${r.typed} -> ${fix ?: "(unchanged)"} (wanted ${if (r.expected == "=") "unchanged" else r.expected})")
                if (r.category == "typos" && r.expected != "=") sb.appendLine("      candidates: ${explain(r.typed, r.prev)}")
            }
        }
        // Every dictionary word is correct Polish by definition: count how many the engine would change.
        val rare = dictionary.entries.filter { it.value < 150 && it.key.length >= 5 && it.key.all { c -> c.isLetter() } }
            .map { it.key }.sorted().shuffled(java.util.Random(7)).take(3000)
        val changedRare = rare.mapNotNull { w -> engine.correct(w, null).fix?.takeIf { !it.equals(w, true) }?.let { w to it } }
        sb.appendLine()
        sb.appendLine("rare dictionary words changed: ${changedRare.size} / ${rare.size} (score < 150)")
        changedRare.take(60).forEach { sb.appendLine("   ${it.first} -> ${it.second}") }
        rareChanged = changedRare.size
        val missing = rows.filter { it.expected != "=" && it.expected !in dictionary }
        if (missing.isNotEmpty()) sb.appendLine("\nCorpus targets missing from the dictionary: " + missing.joinToString { it.expected })
        return results to sb.toString()
    }

    @Test
    fun `corpus quality does not regress`() {
        val (results, report) = run()
        File("build").mkdirs()
        File("build/autocorrect-report.txt").writeText(report)
        println(report)
        val falseFixes = results.count { (r, fix) -> r.expected == "=" && fix != null && !fix.equals(r.typed, true) }
        val wanted = results.filter { it.first.category in FIX_CATEGORIES }
        val right = wanted.count { (r, fix) -> fix != null && fix.equals(r.expected, true) }
        assertTrue(falseFixes <= MAX_FALSE_FIXES, "too many words changed that should stay: $falseFixes\n$report")
        assertTrue(rareChanged <= 10, "too many rare dictionary words changed: $rareChanged\n$report")
        assertTrue(right * 100 >= wanted.size * MIN_FIX_PERCENT, "only $right of ${wanted.size} wanted fixes applied\n$report")
    }

    @Test
    fun `canonical spelling merges sound-alikes`() {
        assertEquals(Orthography.canon("żółty"), Orthography.variants("zulty").first { it == Orthography.canon("żółty") })
        assertEquals("hleb", Orthography.canon("chleb"))
        assertEquals("rzeka", Orthography.canon("żeka"))
    }

    private companion object {
        val FIX_CATEGORIES = setOf("diacritics", "typos", "ortho", "context", "start")
        // Set from the first measurement (see the report); tighten when the engine gets better.
        const val MAX_FALSE_FIXES = 4
        const val MIN_FIX_PERCENT = 94
    }
}
