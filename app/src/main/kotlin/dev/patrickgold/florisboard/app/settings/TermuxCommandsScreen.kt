package dev.patrickgold.florisboard.app.settings

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.keyboard.TermuxCommands
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.ExperimentalJetPrefDatastoreUi
import dev.patrickgold.jetpref.datastore.ui.Preference
import dev.patrickgold.jetpref.datastore.ui.PreferenceGroup
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes

/** Edit the command snippets of the Termux panel (Programmer layout, "Cmd" key): one command per line. */
@OptIn(ExperimentalJetPrefDatastoreUi::class)
@Composable
fun TermuxCommandsScreen() = FlorisScreen {
    title = stringRes(R.string.settings__termux__title)
    previewFieldVisible = true
    iconSpaceReserved = false

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    content {
        val saved by prefs.keyboard.termuxCommands.observeAsState()
        var text by remember { mutableStateOf(saved) }
        // Follow changes made elsewhere (e.g. the "+" key on the keyboard) while the screen is open.
        LaunchedEffect(saved) { if (saved != text) text = saved }

        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            text = stringRes(R.string.settings__termux__hint, "max" to TermuxCommands.MAX_COMMANDS.toString()),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            value = text,
            onValueChange = {
                text = it
                scope.launch { prefs.keyboard.termuxCommands.set(it) }
            },
            minLines = 8,
        )
        PreferenceGroup(title = stringRes(R.string.settings__termux__group)) {
            Preference(
                title = stringRes(R.string.settings__termux__paste),
                summary = stringRes(R.string.settings__termux__paste_summary),
                onClick = {
                    val clip = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                        .primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                    val added = clip.split('\n').map { it.trimEnd('\r') }.filter { it.isNotBlank() }
                    val merged = TermuxCommands.parse(TermuxCommands.format(TermuxCommands.parse(text) + added))
                    text = TermuxCommands.format(merged)
                    scope.launch { prefs.keyboard.termuxCommands.set(text) }
                },
            )
            Preference(
                title = stringRes(R.string.settings__termux__reset),
                summary = stringRes(R.string.settings__termux__reset_summary),
                onClick = {
                    text = TermuxCommands.DEFAULTS
                    scope.launch { prefs.keyboard.termuxCommands.set(text) }
                },
            )
        }
    }
}
