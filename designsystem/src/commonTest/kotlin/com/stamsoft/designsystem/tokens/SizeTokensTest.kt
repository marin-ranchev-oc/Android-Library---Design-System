package com.stamsoft.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class SizeTokensTest {
    @Test
    fun `default size values are correct`() {
        val sizes = DSSizeTokens()
        
        assertEquals(16.dp, sizes.iconXs)
        assertEquals(24.dp, sizes.iconSm)
        assertEquals(28.dp, sizes.iconMd)
        assertEquals(32.dp, sizes.iconLg)
        assertEquals(36.dp, sizes.iconXl)
        assertEquals(40.dp, sizes.icon2xl)
        assertEquals(44.dp, sizes.touchTargetMin)
    }

    @Test
    fun `custom size values are preserved`() {
        val sizes = DSSizeTokens(
            iconMd = 30.dp,
            touchTargetMin = 50.dp
        )
        
        assertEquals(30.dp, sizes.iconMd)
        assertEquals(50.dp, sizes.touchTargetMin)
    }

    @Test
    fun `size tokens equality works`() {
        val sizes1 = DSSizeTokens()
        val sizes2 = DSSizeTokens()
        
        assertEquals(sizes1, sizes2)
    }

    @Test
    fun `default size tokens singleton is valid`() {
        assertEquals(16.dp, DefaultSizeTokens.iconXs)
        assertEquals(44.dp, DefaultSizeTokens.touchTargetMin)
    }
}