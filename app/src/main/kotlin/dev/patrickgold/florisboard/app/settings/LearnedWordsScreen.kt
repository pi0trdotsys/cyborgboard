package dev.patrickgold.florisboard.app.settings

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.nlp.latin.LearnedWords
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.jetpref.datastore.ui.ExperimentalJetPrefDatastoreUi
import dev.patrickgold.jetpref.datastore.ui.Preference
import dev.patrickgold.jetpref.datastore.ui.PreferenceGroup
import org.florisboard.lib.compose.stringRes

/** The words the keyboard learned from you: look at them, forget the ones you do not want, back them up. */
@OptIn(ExperimentalJetPrefDatastoreUi::class)
@Composable
fun LearnedWordsScreen() = FlorisScreen {
    title = stringRes(R.string.settings__learned__title)
    previewFieldVisible = true
    iconSpaceReserved = false

    val context = LocalContext.current

    content {
        val store = remember { LearnedWords.shared(context.filesDir) }
        var version by remember { mutableIntStateOf(0) }
        var query by remember { mutableStateOf("") }
        var confirmClear by remember { mutableStateOf(false) }
        val all = remember(version) { store.taughtWords() }
        val shown = remember(version, query) {
            val q = query.trim().lowercase()
            (if (q.isEmpty()) all else all.filter { it.contains(q) }).take(MAX_SHOWN)
        }

        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            text = stringRes(R.string.settings__learned__hint, "count" to all.size.toString()),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            label = { Text(stringRes(R.string.settings__learned__search)) },
        )
        PreferenceGroup(title = stringRes(R.string.settings__learned__group_words)) {
            if (shown.isEmpty()) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    text = stringRes(R.string.settings__learned__empty),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            shown.forEach { word ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = word, style = MaterialTheme.typography.bodyLarge)
                    IconButton(onClick = { store.forget(word); version++ }) {
                        Icon(Icons.Default.Delete, contentDescription = stringRes(R.string.settings__learned__forget))
                    }
                }
            }
            if (all.size > shown.size && query.isBlank()) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    text = stringRes(R.string.settings__learned__more, "shown" to shown.size.toString()),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        PreferenceGroup(title = stringRes(R.string.settings__learned__group_backup)) {
            Preference(
                title = stringRes(R.string.settings__learned__export),
                summary = stringRes(R.string.settings__learned__export_summary),
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, store.exportWords())
                    }
                    context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                },
            )
            Preference(
                title = stringRes(R.string.settings__learned__import),
                summary = stringRes(R.string.settings__learned__import_summary),
                onClick = {
                    val clip = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                        .primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                    store.importWords(clip)
                    version++
                },
            )
            Preference(
                title = stringRes(R.string.settings__learned__clear),
                summary = stringRes(R.string.settings__learned__clear_summary),
                onClick = { confirmClear = true },
            )
        }
        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                title = { Text(stringRes(R.string.settings__learned__clear)) },
                text = { Text(stringRes(R.string.settings__learned__clear_confirm)) },
                confirmButton = {
                    TextButton(onClick = { store.clear(); version++; confirmClear = false }) {
                        Text(stringRes(R.string.settings__learned__clear_yes))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClear = false }) { Text(stringRes(R.string.settings__learned__clear_no)) }
                },
            )
        }
    }
}

private const val MAX_SHOWN = 100
