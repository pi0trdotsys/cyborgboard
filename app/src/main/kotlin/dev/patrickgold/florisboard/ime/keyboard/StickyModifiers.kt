package dev.patrickgold.florisboard.ime.keyboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * One-shot Ctrl/Alt modifiers of the developer row. They apply to the next key press only and are
 * observable so that the keys can be drawn highlighted while armed.
 */
object StickyModifiers {
    var ctrl by mutableStateOf(false)
    var alt by mutableStateOf(false)
}
