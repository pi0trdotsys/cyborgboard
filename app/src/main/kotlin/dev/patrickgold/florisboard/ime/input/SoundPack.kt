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

package dev.patrickgold.florisboard.ime.input

import dev.patrickgold.florisboard.R

/**
 * Keypress sound packs (CyborgBoard). All samples are synthesised from scratch by
 * `utils/gen_sound_packs.py`. Each pack has a regular key, space, enter and backspace sound.
 */
enum class SoundPack(val key: Int, val space: Int, val enter: Int, val back: Int) {
    CYBORG(R.raw.snd_cyborg_key, R.raw.snd_cyborg_space, R.raw.snd_cyborg_enter, R.raw.snd_cyborg_back),
    BLUE(R.raw.snd_blue_key, R.raw.snd_blue_space, R.raw.snd_blue_enter, R.raw.snd_blue_back),
    BROWN(R.raw.snd_brown_key, R.raw.snd_brown_space, R.raw.snd_brown_enter, R.raw.snd_brown_back),
    RED(R.raw.snd_red_key, R.raw.snd_red_space, R.raw.snd_red_enter, R.raw.snd_red_back),
    TOPRE(R.raw.snd_topre_key, R.raw.snd_topre_space, R.raw.snd_topre_enter, R.raw.snd_topre_back),
    TYPEWRITER(R.raw.snd_typewriter_key, R.raw.snd_typewriter_space, R.raw.snd_typewriter_enter, R.raw.snd_typewriter_back),
    TERMINAL(R.raw.snd_terminal_key, R.raw.snd_terminal_space, R.raw.snd_terminal_enter, R.raw.snd_terminal_back),
    SCIFI(R.raw.snd_scifi_key, R.raw.snd_scifi_space, R.raw.snd_scifi_enter, R.raw.snd_scifi_back),
    BUBBLE(R.raw.snd_bubble_key, R.raw.snd_bubble_space, R.raw.snd_bubble_enter, R.raw.snd_bubble_back),
    GAMEBOY(R.raw.snd_gameboy_key, R.raw.snd_gameboy_space, R.raw.snd_gameboy_enter, R.raw.snd_gameboy_back);

    val all: IntArray get() = intArrayOf(key, space, enter, back)
}
