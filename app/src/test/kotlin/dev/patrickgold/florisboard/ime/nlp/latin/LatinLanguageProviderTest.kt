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
import io.kotest.matchers.shouldBe

/**
 * Tests for the per-language dictionary selection in
 * [LatinLanguageProvider]. The actual asset loading needs Android and is
 * covered by the device test checklist instead (see the PR description).
 */
class LatinLanguageProviderTest : FunSpec({
    context("dictionaryAssetPathFor()") {
        test("Polish uses its own dictionary") {
            LatinLanguageProvider.dictionaryAssetPathFor("pl") shouldBe "ime/dict/pl.json"
        }

        withData(
            nameFn = { language -> "`$language`" },
            "en",
            "de",
            "cs",
            "uk",
            "",
        ) { language ->
            LatinLanguageProvider.dictionaryAssetPathFor(language) shouldBe "ime/dict/data.json"
        }
    }
})
