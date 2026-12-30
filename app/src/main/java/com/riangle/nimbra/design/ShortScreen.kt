package com.riangle.nimbra.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/**
 * A phone whose screen is nearly square, over a keyboard of its own (Unihertz Titan 2 Elite,
 * 1080 by 1200): the bars and rows are lower, so more mail shows. The app's root sets [on] from
 * the window ([com.riangle.nimbra.app.WindowShape.isShort]); off, every measure is the kit's.
 */
object ShortScreen {
    var on by mutableStateOf(false)

    /**
     * Whether a phone-width window of this size, in dp, is short: a low one, or one nearly square.
     * The shape holds at any display size the phone is set to (the Titan's is 574 by 640 as it
     * comes); a usual phone is at least 1.7 times as high as wide.
     */
    fun isShort(width: Float, height: Float): Boolean =
        height > 0f && (height < HEIGHT || height < width * NEARLY_SQUARE)

    private const val HEIGHT = 560f
    private const val NEARLY_SQUARE = 1.3f
}

/**
 * On a [ShortScreen], hides the floating bar while reading on, and brings it back on the way up,
 * at the end, and where there is nothing to scroll.
 */
class HidesOnScroll : NestedScrollConnection {
    var isHidden by mutableStateOf(false)
        private set

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        when {
            !ShortScreen.on -> isHidden = false
            consumed.y < -SLOP -> isHidden = true
            consumed.y > SLOP || available.y != 0f -> isHidden = false
        }
        return Offset.Zero
    }

    private companion object {
        /** Pixels in one step under which a finger is only resting. */
        const val SLOP = 2f
    }
}

/** A [HidesOnScroll] whose bar shows again on another page ([page]). */
@Composable
fun rememberHidesOnScroll(page: Any?): HidesOnScroll = remember(page) { HidesOnScroll() }
