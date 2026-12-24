/*
 * Copyright (C) 2025 The FlorisBoard Contributors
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

package dev.patrickgold.florisboard.app

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Every English text of the app has a Polish one, with the same placeholders. */
class PolishStringsTest {
    private fun read(folder: String): Map<String, String> {
        val file = listOf("src/main/res", "app/src/main/res").map { File(it, "$folder/strings.xml") }.first { it.exists() }
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement.childNodes
        return (0 until nodes.length).map { nodes.item(it) }.filterIsInstance<Element>()
            .filter { it.getAttribute("translatable") != "false" }
            .associate { it.getAttribute("name") to it.textContent }
    }

    private fun placeholders(text: String) = Regex("""\{\w+\}|%(\d+\$)?[ds]""").findAll(text).map { it.value }.toSortedSet().toList()

    private val en = read("values")
    private val pl = read("values-pl")

    @Test
    fun `nothing is missing in Polish`() {
        assertEquals(emptySet<String>(), en.keys - pl.keys)
        assertTrue(en.keys.all { en.getValue(it).isBlank() || pl.getValue(it).isNotBlank() })
    }

    @Test
    fun `placeholders match`() {
        val different = en.keys.intersect(pl.keys).filter { placeholders(en.getValue(it)) != placeholders(pl.getValue(it)) }
        assertEquals(emptyList<String>(), different)
    }
}
