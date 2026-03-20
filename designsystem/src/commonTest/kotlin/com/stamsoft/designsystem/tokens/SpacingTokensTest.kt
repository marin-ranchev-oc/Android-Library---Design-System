package com.stamsoft.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class SpacingTokensTest {
    @Test
    fun `default spacing values are correct`() {
        val spacing = DSSpacingTokens()
        
        assertEquals(0.dp, spacing.none)
        assertEquals(1.dp, spacing.hairline)
        assertEquals(2.dp, spacing.xxs)
        assertEquals(4.dp, spacing.xs)
        assertEquals(8.dp, spacing.sm)
        assertEquals(12.dp, spacing.md)
        assertEquals(16.dp, spacing.lg)
        assertEquals(24.dp, spacing.xl)
        assertEquals(32.dp, spacing.xxl)
        assertEquals(40.dp, spacing.xxxl)
        assertEquals(48.dp, spacing.xxxxl)
        assertEquals(56.dp, spacing.giant)
        assertEquals(64.dp, spacing.huge)
        assertEquals(72.dp, spacing.massive)
        assertEquals(80.dp, spacing.hero)
    }

    @Test
    fun `custom spacing values are preserved`() {
        val spacing = DSSpacingTokens(
            md = 10.dp,
            xl = 20.dp,
            huge = 100.dp
        )
        
        assertEquals(10.dp, spacing.md)
        assertEquals(20.dp, spacing.xl)
        assertEquals(100.dp, spacing.huge)
    }

    @Test
    fun `spacing tokens equality works`() {
        val spacing1 = DSSpacingTokens()
        val spacing2 = DSSpacingTokens()
        
        assertEquals(spacing1, spacing2)
    }

    @Test
    fun `default spacing tokens singleton is valid`() {
        assertEquals(0.dp, DefaultSpacingTokens.none)
        assertEquals(12.dp, DefaultSpacingTokens.md)
        assertEquals(80.dp, DefaultSpacingTokens.hero)
    }
}