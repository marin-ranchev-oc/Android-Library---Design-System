package com.stamsoft.designsystem.tokens

import kotlin.test.Test
import kotlin.test.assertEquals

class ButtonTokensTest {
    @Test
    fun `default button tokens are correct`() {
        val tokens = DSButtonTokens()
        
        assertEquals(48f, tokens.iconButtonSize.value)
        assertEquals(40f, tokens.minHeight.value)
        assertEquals(173f, tokens.smallMinWidth.value)
    }

    @Test
    fun `custom button tokens are preserved`() {
        val tokens = DSButtonTokens(
            iconButtonSize = androidx.compose.ui.unit.Dp(56f),
            minHeight = androidx.compose.ui.unit.Dp(48f),
            smallMinWidth = androidx.compose.ui.unit.Dp(200f)
        )
        
        assertEquals(56f, tokens.iconButtonSize.value)
        assertEquals(48f, tokens.minHeight.value)
        assertEquals(200f, tokens.smallMinWidth.value)
    }

    @Test
    fun `default button tokens singleton is valid`() {
        assertEquals(48f, DefaultButtonTokens.iconButtonSize.value)
        assertEquals(40f, DefaultButtonTokens.minHeight.value)
        assertEquals(173f, DefaultButtonTokens.smallMinWidth.value)
    }

    @Test
    fun `button tokens equality works`() {
        val tokens1 = DSButtonTokens()
        val tokens2 = DSButtonTokens()
        
        assertEquals(tokens1, tokens2)
    }
}