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

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/** Plays a short sample typing sequence of a sound pack from the settings screen. */
object SoundPreview {
    fun play(context: Context, pack: SoundPack, volume: Float) {
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            ).build()
        val seq = listOf(pack.key, pack.key, pack.key, pack.space, pack.key, pack.key, pack.back, pack.enter)
        val ids = HashMap<Int, Int>()
        var loaded = 0
        val distinct = seq.distinct()
        pool.setOnLoadCompleteListener { _, _, _ ->
            if (++loaded == distinct.size) {
                Thread {
                    for ((i, res) in seq.withIndex()) {
                        pool.play(ids[res] ?: continue, volume, volume, 1, 0, 0.97f + (i % 3) * 0.03f)
                        Thread.sleep(150)
                    }
                    Thread.sleep(700)
                    pool.release()
                }.start()
            }
        }
        for (res in distinct) ids[res] = pool.load(context.applicationContext, res, 1)
    }
}
