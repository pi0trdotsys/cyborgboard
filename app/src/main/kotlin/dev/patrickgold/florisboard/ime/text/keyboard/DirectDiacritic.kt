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

package dev.patrickgold.florisboard.ime.text.keyboard

import dev.patrickgold.florisboard.lib.FlorisLocale

/**
 * Direct Polish diacritics on long press (CyborgBoard).
 *
 * On a Polish subtype, holding a letter key for the long-press delay commits its Polish character
 * immediately instead of opening the popup. Only keys whose popup set really contains the expected
 * character are affected; everything else keeps the classic popup. Other languages are never affected,
 * because several of them share popup characters with Polish (e.g. Czech `o` -> `ó`).
 */
object DirectDiacritic {
    private const val LOWER = "aącćeęlłnńoósśxźzż"
    private const val UPPER = "AĄCĆEĘLŁNŃOÓSŚXŹZŻ"

    private val map: Map<Char, Char> = buildMap {
        for (i in LOWER.indices step 2) put(LOWER[i], LOWER[i + 1])
        for (i in UPPER.indices step 2) put(UPPER[i], UPPER[i + 1])
    }

    fun isPolishSubtype(locale: FlorisLocale): Boolean = locale.language == "pl"

    /** Expected Polish character for [base] (a single letter), or null. */
    fun expectedFor(base: Char): Char? = map[base]

    /**
     * Returns the popup key data to commit directly, or null if the popup must be shown as usual.
     * [popupKeys] are the key's popups; the one whose code equals the expected character is used.
     */
    fun <T : dev.patrickgold.florisboard.ime.keyboard.KeyData> resolve(
        base: dev.patrickgold.florisboard.ime.keyboard.KeyData,
        popupKeys: Collection<T>,
    ): T? {
        val baseChar = base.code.takeIf { it in 1..0xFFFF }?.toChar() ?: return null
        val expected = expectedFor(baseChar)?.code ?: return null
        return popupKeys.firstOrNull { it.code == expected }
    }
}
