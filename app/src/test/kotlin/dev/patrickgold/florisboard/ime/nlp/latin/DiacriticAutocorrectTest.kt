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

import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/**
 * Tests for the unambiguous Polish diacritic autocorrect rule.
 *
 * The fake dictionary mirrors the real `ime/dict/pl.json` semantics:
 * diacritic-less misspellings ("sie", "juz") are NOT words (the generator
 * drops them), valid diacritic-less words ("te", "ze") ARE words, and
 * genuinely ambiguous forms ("zle" -> "źle"/"złe") have both candidates.
 */
class DiacriticAutocorrectTest : FunSpec({
    // Small fake dictionary: word -> frequency (frequencies do not matter here).
    val words = mapOf(
        "zrobić" to 195,
        "który" to 216,
        "sąsiad" to 163,
        "źle" to 187,
        "złe" to 150,
        "miał" to 207,
        "być" to 217,
        "też" to 220,
        "jeść" to 174,
        "się" to 249,
        "już" to 225,
        "są" to 214,
        "będzie" to 200,
        "więc" to 210,
        "coś" to 205,
        "jeśli" to 195,
        "mówi" to 190,
        "życie" to 202,
        "dzień" to 198,
        "żeby" to 185,
        "zęby" to 120,
        "książka" to 180,
        "książką" to 140,
        "te" to 200,
        "tę" to 180,
        "na" to 248,
        "nie" to 247,
        "a" to 236,
        "i" to 251,
        "z" to 247,
        "ze" to 190,
        "że" to 240,
    )
    val strippedIndex = DiacriticAutocorrect.buildStrippedIndex(words.keys)

    fun correct(word: String): String? {
        return DiacriticAutocorrect.findDiacriticCorrection(word, strippedIndex, words.keys)
    }

    context("stripDiacritics()") {
        withData(
            nameFn = { (input, _) -> "`$input`" },
            "zrobić" to "zrobic",
            "książka" to "ksiazka",
            "łąka" to "laka",
            "ŁÓDŹ" to "LODZ",
            "Zażółć gęślą jaźń" to "Zazolc gesla jazn",
            "nie" to "nie",
        ) { (input, expected) ->
            DiacriticAutocorrect.stripDiacritics(input) shouldBe expected
        }
    }

    context("findDiacriticCorrection() corrects unambiguous words") {
        withData(
            nameFn = { (input, _) -> "`$input`" },
            "zrobic" to "zrobić",
            "ktory" to "który",
            "sasiad" to "sąsiad",
            "mial" to "miał",
            "byc" to "być",
            "tez" to "też",
            "jesc" to "jeść",
            "sie" to "się",
            "juz" to "już",
            "sa" to "są",
            "bedzie" to "będzie",
            "wiec" to "więc",
            "cos" to "coś",
            "jesli" to "jeśli",
            "mowi" to "mówi",
            "zycie" to "życie",
            "dzien" to "dzień",
            // Sentence-initial capitalisation is preserved.
            "Zrobic" to "Zrobić",
            "Ktory" to "Który",
            "Sasiad" to "Sąsiad",
        ) { (input, expected) ->
            correct(input) shouldBe expected
        }
    }

    context("findDiacriticCorrection() leaves everything else alone") {
        withData(
            nameFn = { (input, _) -> "`$input`" },
            // Ambiguous stripped forms: only a suggestion could disambiguate.
            "zle" to "źle / złe",
            "zeby" to "żeby / zęby",
            "ksiazka" to "książka / książką",
            // Already a valid dictionary word.
            "te" to "valid word",
            "na" to "valid word",
            "nie" to "valid word",
            "a" to "valid word",
            "i" to "valid word",
            "z" to "valid word",
            "ze" to "valid word",
            // Already correct (with diacritics).
            "zrobić" to "already correct",
            "książka" to "already correct",
            // User already typed a diacritic: never touched.
            "ą" to "typed diacritic",
            "zróbic" to "typed diacritic",
            // All-caps / mixed case: acronyms, shouting, proper nouns.
            "ZROBIC" to "all caps",
            "McDonald" to "mixed case",
            // Digits / non-letters / empty.
            "zrobic2" to "contains a digit",
            "zrobic!" to "contains punctuation",
            "" to "empty",
        ) { (input, _) ->
            correct(input).shouldBeNull()
        }
    }

    context("extractWordBeforeCursor()") {
        withData(
            nameFn = { (input, _) -> "`$input`" },
            "ala ma kota zrobic" to "zrobic",
            "zrobic" to "zrobic",
            "(zrobic" to "zrobic",
            "„zrobic" to "zrobic",
            "ala zrobic " to null,
            "ala zrobic," to null,
            "www.onet.pl" to null,
            "test@zrobic" to null,
            "123zrobic" to null,
            "ala-ma" to null,
            "" to null,
            "ala " to null,
        ) { (input, expected) ->
            DiacriticAutocorrect.extractWordBeforeCursor(input) shouldBe expected
        }
    }

    context("replaceWordAtEnd()") {
        test("replaces the trailing word only") {
            DiacriticAutocorrect.replaceWordAtEnd("ala ma kota zrobic", "zrobic", "zrobić") shouldBe
                "ala ma kota zrobić"
            DiacriticAutocorrect.replaceWordAtEnd("zrobic", "zrobic", "zrobić") shouldBe "zrobić"
        }
    }
})
