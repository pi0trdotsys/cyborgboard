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
import kotlin.test.assertTrue

class TypoCorrectorTest {
    private val dict = mapOf(
        "pozdrawiam" to 240, "dziękuję" to 250, "zdrowie" to 200, "będzie" to 230, "kot" to 220, "kod" to 210,
        "wiadomość" to 235, "czekam" to 220, "chcę" to 240,
    )
    private val index = TypoCorrector.Index(dict.keys)
    private fun score(w: String) = ((dict[w] ?: 128) - 128) / 127.0
    private fun best(typed: String) = TypoCorrector.candidates(typed, index, ::score).firstOrNull()?.word
    private fun auto(typed: String) = TypoCorrector.autoCorrection(typed, TypoCorrector.candidates(typed, index, ::score), ::score)

    @Test fun `transposition is found`() = assertEquals("pozdrawiam", best("pozdrawaim"))

    @Test fun `neighbouring key slip is found`() = assertEquals("czekam", best("czekan"))

    @Test fun `diacritics are ignored when comparing`() = assertEquals("dziękuję", best("dziekujw"))

    @Test fun `missing and doubled letters are found`() {
        assertEquals("wiadomość", best("wiadomoscc"))
        assertEquals("będzie", best("bedzzie"))
    }

    @Test fun `far words are not suggested`() = assertTrue(TypoCorrector.candidates("xyzxyz", index, ::score).isEmpty())

    @Test fun `short words are not auto corrected`() = assertNull(auto("kpt"))

    @Test fun `unique cheap typo is auto corrected`() = assertEquals("pozdrawiam", auto("pozdrawaim"))

    @Test fun `adjacency is symmetric and layout aware`() {
        assertTrue(TypoCorrector.areAdjacent('a', 's'))
        assertTrue(TypoCorrector.areAdjacent('s', 'a'))
        assertTrue(!TypoCorrector.areAdjacent('a', 'p'))
    }
}
