package com.riangle.nimbra.design

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.riangle.nimbra.app.WindowShape
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortScreenTest {
    @After
    fun reset() {
        ShortScreen.on = false
    }

    private fun HidesOnScroll.scroll(consumed: Float, left: Float = 0f) =
        onPostScroll(Offset(0f, consumed), Offset(0f, left), NestedScrollSource.UserInput)

    @Test
    fun onlyANearlySquarePhoneIsShort() {
        // The Titan 2 Elite as it comes, and with its display size set larger.
        assertTrue(WindowShape(574f, 640f).isShort)
        assertTrue(WindowShape(432f, 480f).isShort)
        assertFalse(WindowShape(360f, 640f).isShort)
        assertFalse(WindowShape(412f, 915f).isShort)
        // A phone on its side has the two columns.
        assertFalse(WindowShape(915f, 412f).isShort)
        assertFalse(WindowShape(0f, 0f).isShort)
    }

    @Test
    fun theBarHidesReadingOnAndComesBack() {
        ShortScreen.on = true
        val bar = HidesOnScroll()
        bar.scroll(-20f)
        assertTrue(bar.isHidden)
        bar.scroll(1f)
        assertTrue(bar.isHidden)
        bar.scroll(20f)
        assertFalse(bar.isHidden)
        // The end reached, and a list too short to scroll.
        bar.scroll(-20f)
        bar.scroll(0f, left = -20f)
        assertFalse(bar.isHidden)
    }

    @Test
    fun elsewhereTheBarStaysAndTheMeasuresAreTheKits() {
        val bar = HidesOnScroll()
        bar.scroll(-20f)
        assertFalse(bar.isHidden)
        assertEquals(44f, FloatingChrome.itemSize.value)
        assertEquals(62f, TabBarMeasures.height.value)
        assertEquals(56f, ThreadActionBarMeasures.height.value)
    }
}
