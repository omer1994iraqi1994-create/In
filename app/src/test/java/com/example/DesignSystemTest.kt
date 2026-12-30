package com.example

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppShapes
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.CleanWhiteBackground
import com.example.ui.theme.InkCharcoalText
import com.example.ui.theme.SoftIndigoCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DesignSystemTest {

    @Test
    fun lightPaletteMatchesRequestedBrandColors() {
        assertEquals(Color(0xFFFFFFFF), CleanWhiteBackground)
        assertEquals(Color(0xFFEEF2FF), SoftIndigoCard)
        assertEquals(Color(0xFF2547D0), BrandRoyalBlue)
        assertEquals(Color(0xFF111827), InkCharcoalText)
    }

    @Test
    fun appShapesUse16dpCornersForMediumAndLargeCards() {
        assertEquals(RoundedCornerShape(16.dp), AppShapes.medium)
        assertEquals(RoundedCornerShape(16.dp), AppShapes.large)
    }

    @Test
    fun almaraiFontResourceIsBundled() {
        assertTrue("Expected R.font.almarai resource id > 0", R.font.almarai != 0)
    }
}
