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

package dev.patrickgold.florisboard.ime.keyboard3.interaction

import dev.patrickgold.florisboard.ime.keyboard3.ImeActions
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.k3lp.lib.text.asK3String

class DirectDiacriticTest : FunSpec({
    context("expectedOutput()") {
        withData(
            nameFn = { (base, _) -> "`$base`" },
            // Lowercase: the nine Polish base letters (popupMappings/pl.json)
            "a" to "ą",
            "c" to "ć",
            "e" to "ę",
            "l" to "ł",
            "n" to "ń",
            "o" to "ó",
            "s" to "ś",
            "x" to "ź",
            "z" to "ż",
            // Uppercase (Shift/Caps layers)
            "A" to "Ą",
            "C" to "Ć",
            "E" to "Ę",
            "L" to "Ł",
            "N" to "Ń",
            "O" to "Ó",
            "S" to "Ś",
            "X" to "Ź",
            "Z" to "Ż",
        ) { (base, expected) ->
            DirectDiacritic.expectedOutput(base.asK3String()) shouldBe expected.asK3String()
        }

        test("letters without a Polish diacritic have no direct output") {
            for (base in listOf("b", "d", "f", "g", "q", "w", "y", "1", " ", ",")) {
                DirectDiacritic.expectedOutput(base.asK3String()).shouldBeNull()
            }
        }

        test("null and non-text outputs have no direct output") {
            DirectDiacritic.expectedOutput(null).shouldBeNull()
            DirectDiacritic.expectedOutput(ImeActions.Backspace).shouldBeNull()
        }
    }

    context("resolveDirectOutput()") {
        test("commits the default popup key when it matches the expected diacritic") {
            DirectDiacritic.resolveDirectOutput(
                "a".asK3String(),
                listOf("ą".asK3String(), "à".asK3String()),
            ) shouldBe "ą".asK3String()
            DirectDiacritic.resolveDirectOutput(
                "z".asK3String(),
                listOf("ż".asK3String(), "ź".asK3String()),
            ) shouldBe "ż".asK3String()
            DirectDiacritic.resolveDirectOutput(
                "x".asK3String(),
                listOf("ź".asK3String()),
            ) shouldBe "ź".asK3String()
            DirectDiacritic.resolveDirectOutput(
                "A".asK3String(),
                listOf("Ą".asK3String()),
            ) shouldBe "Ą".asK3String()
        }

        test("does not commit when the default popup key is a different character") {
            // z with ź first (not the user decision) must fall back to the popup
            DirectDiacritic.resolveDirectOutput(
                "z".asK3String(),
                listOf("ź".asK3String(), "ż".asK3String()),
            ).shouldBeNull()
            // a with à first must fall back to the popup
            DirectDiacritic.resolveDirectOutput(
                "a".asK3String(),
                listOf("à".asK3String(), "ą".asK3String()),
            ).shouldBeNull()
            // Expected diacritic present, but not as the default (first) popup key
            DirectDiacritic.resolveDirectOutput(
                "a".asK3String(),
                listOf("à".asK3String(), "ą".asK3String()),
            ).shouldBeNull()
        }

        test("does not commit without any popup keys or without a mapping") {
            DirectDiacritic.resolveDirectOutput(
                "a".asK3String(),
                emptyList(),
            ).shouldBeNull()
            DirectDiacritic.resolveDirectOutput(
                "b".asK3String(),
                listOf("ß".asK3String()),
            ).shouldBeNull()
            DirectDiacritic.resolveDirectOutput(null, listOf("ą".asK3String())).shouldBeNull()
        }
    }
})
