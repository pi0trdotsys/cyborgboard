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

package dev.patrickgold.florisboard.app.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.enumDisplayEntriesOf
import dev.patrickgold.florisboard.ime.input.SoundPack
import dev.patrickgold.florisboard.ime.theme.extCoreTheme
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.ExperimentalJetPrefDatastoreUi
import dev.patrickgold.jetpref.datastore.ui.ListPreference
import dev.patrickgold.jetpref.datastore.ui.Preference
import dev.patrickgold.jetpref.datastore.ui.PreferenceGroup
import dev.patrickgold.jetpref.datastore.ui.SwitchPreference
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes

/** One screen with the few settings most people want, in plain words. Everything else stays in the normal menus. */
@OptIn(ExperimentalJetPrefDatastoreUi::class)
@Composable
fun QuickSettingsScreen() = FlorisScreen {
    title = stringRes(R.string.settings__quick__title)
    previewFieldVisible = true
    iconSpaceReserved = false

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    content {
        val dayTheme by prefs.theme.dayThemeId.observeAsState()

        PreferenceGroup(title = stringRes(R.string.settings__quick__group_look)) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                text = stringRes(R.string.settings__quick__theme_hint),
                style = MaterialTheme.typography.bodyMedium,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(THEME_PREVIEWS) { t ->
                    val selected = dayTheme.componentId == t.id && dayTheme.extensionId == "org.florisboard.themes"
                    ThemeSwatch(t, selected) {
                        scope.launch {
                            prefs.theme.dayThemeId.set(extCoreTheme(t.id))
                            prefs.theme.nightThemeId.set(extCoreTheme(t.id))
                        }
                    }
                }
            }
        }

        PreferenceGroup(title = stringRes(R.string.settings__quick__group_typing)) {
            SwitchPreference(
                prefs.glide.enabled,
                title = stringRes(R.string.settings__quick__glide),
                summary = stringRes(R.string.settings__quick__glide_summary),
            )
            SwitchPreference(
                prefs.suggestion.enabled,
                title = stringRes(R.string.settings__quick__suggestions),
                summary = stringRes(R.string.settings__quick__suggestions_summary),
            )
            SwitchPreference(
                prefs.correction.autoCapitalization,
                title = stringRes(R.string.settings__quick__capitalize),
                summary = stringRes(R.string.settings__quick__capitalize_summary),
            )
            SwitchPreference(
                prefs.keyboard.numberRow,
                title = stringRes(R.string.settings__quick__number_row),
                summary = stringRes(R.string.settings__quick__number_row_summary),
            )
        }

        PreferenceGroup(title = stringRes(R.string.settings__quick__group_sound)) {
            SwitchPreference(
                prefs.inputFeedback.audioEnabled,
                title = stringRes(R.string.settings__quick__sound),
                summary = stringRes(R.string.settings__quick__sound_summary),
            )
            ListPreference(
                prefs.inputFeedback.soundPack,
                title = stringRes(R.string.pref__input_feedback__sound_pack__label),
                entries = enumDisplayEntriesOf(SoundPack::class),
            )
            Preference(
                title = stringRes(R.string.settings__quick__sound_preview),
                summary = stringRes(R.string.settings__quick__sound_preview_summary),
                onClick = {
                    dev.patrickgold.florisboard.ime.input.SoundPreview.play(
                        context, prefs.inputFeedback.soundPack.get(),
                        (prefs.inputFeedback.audioVolume.get() / 100f).coerceIn(0.1f, 1f),
                    )
                },
            )
            SwitchPreference(
                prefs.inputFeedback.hapticEnabled,
                title = stringRes(R.string.settings__quick__vibration),
                summary = stringRes(R.string.settings__quick__vibration_summary),
            )
        }
    }
}

@Composable
private fun ThemeSwatch(t: ThemePreview, selected: Boolean, onClick: () -> Unit) {
    val border = if (selected) BorderStroke(3.dp, Color(t.accent)) else BorderStroke(1.dp, Color(0x55888888))
    Column(modifier = Modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(width = 104.dp, height = 72.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(t.background))
                .padding(6.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { r ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(if (r == 2) 3 else 5) { c ->
                            val special = r == 2 && c == 2
                            Box(
                                modifier = Modifier.size(width = if (r == 2 && c == 1) 30.dp else 14.dp, height = 12.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(if (special) t.accent else t.key)),
                            )
                        }
                    }
                }
            }
            Text("Abc", color = Color(t.text), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd))
        }
        Box(modifier = Modifier.height(4.dp))
        Text(
            text = (if (selected) "✓ " else "") + t.label,
            fontSize = 11.sp,
            maxLines = 2,
            modifier = Modifier.size(width = 104.dp, height = 32.dp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
