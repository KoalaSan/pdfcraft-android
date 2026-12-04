package io.github.artcraftandroid.pdfcraft.ui

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.MotionDurationScale
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

/**
 * How fast the app's animations run. Every Compose animation (sheets, bars, fades, the page
 * settling, zoom) reads this from its coroutine, because [MainActivity] puts it in the window's
 * recomposer: Android's animator duration scale as usual ("Remove animations" makes it 0), and 0
 * in E-ink mode (#13), where every animation snaps to its end.
 */
object AppMotion : MotionDurationScale {
    /** E-ink mode is on. */
    @Volatile
    var eInk = false

    /** Android's animator duration scale, read when the app comes to the front. */
    @Volatile
    var system = 1f
        private set

    override val scaleFactor: Float get() = if (eInk) 0f else system

    /** Spring for Material 3 Expressive fluid motion. */
    val EXPRESSIVE_SPRING = Spring(dampingRatio = 0.22f, stiffness = 200f)

    /** Spring for quick UI responses (buttons, toggles). */
    val QUICK_SPRING = Spring(dampingRatio = 0.3f, stiffness = 300f)

    /** Spring for page settling and zoom. */
    val PAGE_SPRING = Spring(dampingRatio = 0.35f, stiffness = 180f)

    fun readSystem(context: Context) {
        system = runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }.getOrDefault(1f)
    }
}
