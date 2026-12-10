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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiacriticAutocorrectTest {
    private val dict = mapOf(
        "zrobić" to 195, "który" to 210, "sąsiad" to 150, "źle" to 200, "złe" to 192,
        "dziękuję" to 216, "dziękuje" to 182, "chcę" to 220, "chce" to 200, "że" to 244, "ze" to 219,
        "te" to 214, "nie" to 255,
    )
    private val index = DiacriticAutocorrect.buildStrippedIndex(dict.keys)

    private fun fix(w: String) = DiacriticAutocorrect.findDiacriticCorrection(w, index, dict)

    @Test fun `unique candidate is corrected`() {
        assertEquals("zrobić", fix("zrobic"))
        assertEquals("który", fix("ktory"))
        assertEquals("sąsiad", fix("sasiad"))
    }

    @Test fun `clearly dominant candidate wins`() = assertEquals("dziękuję", fix("dziekuje"))

    @Test fun `ambiguous forms are left alone`() = assertNull(fix("zle"))

    @Test fun `valid word is fixed only when the diacritic form is far more common`() {
        assertEquals("chcę", fix("chce"))
        assertNull(fix("ze"))
        assertNull(fix("te"))
        assertNull(fix("nie"))
    }

    @Test fun `case and typed diacritics are respected`() {
        assertEquals("Zrobić", fix("Zrobic"))
        assertNull(fix("ZROBIC"))
        assertNull(fix("zrobić"))
        assertNull(fix("zrobic2"))
    }

    @Test fun `l with stroke is stripped`() = assertEquals("l", DiacriticAutocorrect.stripDiacritics("ł"))
}
