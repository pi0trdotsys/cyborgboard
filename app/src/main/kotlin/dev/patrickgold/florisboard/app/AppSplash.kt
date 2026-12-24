package dev.patrickgold.florisboard.app

import android.animation.ValueAnimator
import android.app.Activity
import android.os.Build
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

private const val ANIMATION_MS = 900L
private const val EXIT_MS = 220L

/**
 * Shows the splash screen, lets its short animation finish (0.9 s from its start at most) and fades it into the app.
 * With animations switched off in the system settings, and before Android 13, it goes away as soon as the app is ready.
 * Call it before `super.onCreate()`.
 */
fun Activity.showAppSplash(): SplashScreen = installSplashScreen().apply {
    // On Android 12 a custom exit resets the colours of the system bars to those of the XML theme, so white icons would
    // stay on a light screen.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@apply
    setOnExitAnimationListener { splash ->
        val started = splash.iconAnimationStartMillis
        if (!ValueAnimator.areAnimatorsEnabled() || started <= 0) {
            splash.remove()
            return@setOnExitAnimationListener
        }
        val left = (started + ANIMATION_MS - System.currentTimeMillis()).coerceIn(0, ANIMATION_MS)
        splash.view.postDelayed({
            splash.view.animate().alpha(0f).scaleX(1.06f).scaleY(1.06f).setDuration(EXIT_MS)
                .withEndAction { splash.remove() }.start()
        }, left)
    }
}
