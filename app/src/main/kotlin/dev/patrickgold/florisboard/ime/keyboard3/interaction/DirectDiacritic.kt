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

import dev.patrickgold.florisboard.lib.FlorisLocale
import org.k3lp.lib.text.K3StringOrDescriptor
import org.k3lp.lib.text.asK3String

/**
 * Direct Polish diacritics on long press (CyborgBoard).
 *
 * When enabled (pref `keyboard__long_press_direct_diacritic`, on by default)
 * and the active subtype is Polish (see [isPolishSubtype]), holding a letter
 * key for the long-press timeout commits its Polish diacritic straight away,
 * without opening the long-press popup and without sliding.
 *
 * The mapping is deliberately the *expected* diacritic per base letter, and
 * [resolveDirectOutput] only returns it when the key's default (first)
 * long-press popup key outputs exactly that character. This is what makes the
 * user decisions work without touching `popupMappings/pl.json` or k3lp:
 * - `z` -> `ż` (not `ź`, which stays under `x`),
 * - `a` -> `ą` (not `à`).
 *
 * The popup-default check alone does NOT protect other languages: several
 * non-Polish popup mappings share a default with Polish (e.g. Czech/Slovak/
 * Icelandic `o` -> `ó`, Lithuanian/Swedish `s` -> `ś`, Danish/Faroese
 * `l` -> `ł`), so a global default-on would silently take the popup away
 * from those keys. That is why the pref only takes effect for Polish
 * subtypes — [isPolishSubtype] is the second gate, checked in
 * `rememberPointerTracker` alongside the pref. Any key whose popup does not
 * match the expected diacritic (other layouts, multi-alternative keys
 * without a Polish default) falls back to the classic popup behaviour.
 * Shift/Caps is handled through the map itself: the shifted layer's keys
 * output the uppercase base letter, so `A` -> `Ą`, `C` -> `Ć`, etc. — as
 * long as the popup's default key for the shifted layer is the uppercase
 * diacritic, which needs a device check (see the manual test checklist).
 */
object DirectDiacritic {

    /**
     * Whether direct diacritics may apply for a subtype with this primary
     * locale. Only Polish (`pl`, incl. regional variants such as `pl-PL`)
     * gets direct diacritics by default; every other language keeps the
     * classic long-press popup.
     */
    fun isPolishSubtype(primaryLocale: FlorisLocale): Boolean {
        return primaryLocale.language == "pl"
    }

    private val byBaseOutput: Map<K3StringOrDescriptor, K3StringOrDescriptor> = mapOf(
        "a".asK3String() to "ą".asK3String(),
        "A".asK3String() to "Ą".asK3String(),
        "c".asK3String() to "ć".asK3String(),
        "C".asK3String() to "Ć".asK3String(),
        "e".asK3String() to "ę".asK3String(),
        "E".asK3String() to "Ę".asK3String(),
        "l".asK3String() to "ł".asK3String(),
        "L".asK3String() to "Ł".asK3String(),
        "n".asK3String() to "ń".asK3String(),
        "N".asK3String() to "Ń".asK3String(),
        "o".asK3String() to "ó".asK3String(),
        "O".asK3String() to "Ó".asK3String(),
        "s".asK3String() to "ś".asK3String(),
        "S".asK3String() to "Ś".asK3String(),
        "x".asK3String() to "ź".asK3String(),
        "X".asK3String() to "Ź".asK3String(),
        "z".asK3String() to "ż".asK3String(),
        "Z".asK3String() to "Ż".asK3String(),
    )

    /**
     * The Polish diacritic expected for a base-letter key output, or null if
     * the key has no direct diacritic.
     */
    fun expectedOutput(baseOutput: K3StringOrDescriptor?): K3StringOrDescriptor? {
        return byBaseOutput[baseOutput]
    }

    /**
     * The output to commit directly for a key, or null if direct commit must
     * not apply for this key.
     *
     * @param baseOutput the pressed key's own output (e.g. `a`, `A`).
     * @param popupOutputs the outputs of the key's long-press popup keys, in
     *   display order — the first entry is the default popup key (TouchModel
     *   moves the default to index 0). Only the first entry is considered.
     */
    fun resolveDirectOutput(
        baseOutput: K3StringOrDescriptor?,
        popupOutputs: List<K3StringOrDescriptor?>,
    ): K3StringOrDescriptor? {
        val expected = expectedOutput(baseOutput) ?: return null
        val defaultPopupOutput = popupOutputs.firstOrNull() ?: return null
        return if (defaultPopupOutput == expected) expected else null
    }
}
