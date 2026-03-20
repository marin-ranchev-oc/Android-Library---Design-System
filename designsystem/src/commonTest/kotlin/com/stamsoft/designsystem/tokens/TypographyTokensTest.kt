package com.stamsoft.designsystem.tokens

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals

class TypographyTokensTest {
    @Test
    fun `default heading styles have correct font sizes`() {
        val headings = DefaultTypographyTokens.headings
        
        assertEquals(36.sp, headings.h1.fontSize)
        assertEquals(34.sp, headings.h2.fontSize)
        assertEquals(32.sp, headings.h3.fontSize)
        assertEquals(28.sp, headings.h4.fontSize)
        assertEquals(26.sp, headings.h5.fontSize)
        assertEquals(24.sp, headings.h6.fontSize)
    }

    @Test
    fun `default heading styles are bold`() {
        val headings = DefaultTypographyTokens.headings
        
        assertEquals(FontWeight.Bold, headings.h1.fontWeight)
        assertEquals(FontWeight.Bold, headings.h2.fontWeight)
        assertEquals(FontWeight.Bold, headings.h3.fontWeight)
        assertEquals(FontWeight.Bold, headings.h4.fontWeight)
        assertEquals(FontWeight.Bold, headings.h5.fontWeight)
        assertEquals(FontWeight.Bold, headings.h6.fontWeight)
    }

    @Test
    fun `default body styles have correct font sizes`() {
        val body = DefaultTypographyTokens.body
        
        assertEquals(18.sp, body.body1Regular.fontSize)
        assertEquals(18.sp, body.body1Medium.fontSize)
        assertEquals(18.sp, body.body1Bold.fontSize)
        assertEquals(16.sp, body.body2Regular.fontSize)
        assertEquals(12.sp, body.body3Regular.fontSize)
    }

    @Test
    fun `default body styles have correct font weights`() {
        val body = DefaultTypographyTokens.body
        
        assertEquals(FontWeight.Normal, body.body1Regular.fontWeight)
        assertEquals(FontWeight.Medium, body.body1Medium.fontWeight)
        assertEquals(FontWeight.Bold, body.body1Bold.fontWeight)
        assertEquals(FontWeight.Light, body.body2Light.fontWeight)
    }

    @Test
    fun `default button styles have correct values`() {
        val buttons = DefaultTypographyTokens.buttons
        
        assertEquals(18.sp, buttons.buttonL.fontSize)
        assertEquals(16.sp, buttons.buttonM.fontSize)
        assertEquals(12.sp, buttons.buttonS.fontSize)
        
        assertEquals(FontWeight.Bold, buttons.buttonL.fontWeight)
        assertEquals(FontWeight.Bold, buttons.buttonM.fontWeight)
        assertEquals(FontWeight.Bold, buttons.buttonS.fontWeight)
    }

    @Test
    fun `custom heading text styles can be created`() {
        val customHeadings = DSHeadingTextStyles(
            h1 = androidx.compose.ui.text.TextStyle(fontSize = 40.sp, fontWeight = FontWeight.Bold),
            h2 = androidx.compose.ui.text.TextStyle(fontSize = 38.sp, fontWeight = FontWeight.Bold),
            h3 = androidx.compose.ui.text.TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),
            h4 = androidx.compose.ui.text.TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold),
            h5 = androidx.compose.ui.text.TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold),
            h6 = androidx.compose.ui.text.TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
        )
        
        assertEquals(40.sp, customHeadings.h1.fontSize)
        assertEquals(30.sp, customHeadings.h6.fontSize)
    }

    @Test
    fun `custom body text styles can be created`() {
        val customBody = DSBodyTextStyles(
            body1Regular = androidx.compose.ui.text.TextStyle(fontSize = 20.sp),
            body1Medium = androidx.compose.ui.text.TextStyle(fontSize = 20.sp),
            body1Bold = androidx.compose.ui.text.TextStyle(fontSize = 20.sp),
            body2Regular = androidx.compose.ui.text.TextStyle(fontSize = 18.sp),
            body2Light = androidx.compose.ui.text.TextStyle(fontSize = 18.sp),
            body2Bold = androidx.compose.ui.text.TextStyle(fontSize = 18.sp),
            body3Regular = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
            body3Light = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
            body3Bold = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
        )
        
        assertEquals(20.sp, customBody.body1Regular.fontSize)
        assertEquals(14.sp, customBody.body3Regular.fontSize)
    }
}