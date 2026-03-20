package com.stamsoft.designsystem.tokens

import kotlin.test.Test
import kotlin.test.assertEquals

class RadiusTokensTest {
    @Test
    fun `default radius values are correct`() {
        val radius = DSRadiusTokens()
        
        assertEquals(0f, radius.none.value)
        assertEquals(2f, radius.xs.value)
        assertEquals(4f, radius.sm.value)
        assertEquals(8f, radius.md.value)
        assertEquals(16f, radius.lg.value)
        assertEquals(100f, radius.xl.value)
        assertEquals(9999f, radius.pill.value)
    }

    @Test
    fun `custom radius values are preserved`() {
        val radius = DSRadiusTokens(
            md = androidx.compose.ui.unit.Dp(12f),
            lg = androidx.compose.ui.unit.Dp(20f)
        )
        
        assertEquals(12f, radius.md.value)
        assertEquals(20f, radius.lg.value)
    }

    @Test
    fun `default radius tokens singleton is valid`() {
        assertEquals(0f, DefaultRadiusTokens.none.value)
        assertEquals(8f, DefaultRadiusTokens.md.value)
        assertEquals(9999f, DefaultRadiusTokens.pill.value)
    }

    @Test
    fun `radius tokens equality works`() {
        val radius1 = DSRadiusTokens()
        val radius2 = DSRadiusTokens()
        
        assertEquals(radius1, radius2)
    }
}