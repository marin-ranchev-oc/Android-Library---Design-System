package com.stamsoft.designsystem.tokens

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class DSHeadingTextStyles(
    val h1: TextStyle,
    val h2: TextStyle,
    val h3: TextStyle,
    val h4: TextStyle,
    val h5: TextStyle,
    val h6: TextStyle,
)

data class DSBodyTextStyles(
    val body1Regular: TextStyle,
    val body1Medium: TextStyle,
    val body1Bold: TextStyle,
    val body2Regular: TextStyle,
    val body2Light: TextStyle,
    val body2Bold: TextStyle,
    val body3Regular: TextStyle,
    val body3Light: TextStyle,
    val body3Bold: TextStyle,
)

data class DSButtonTextStyles(
    val buttonL: TextStyle,
    val buttonM: TextStyle,
    val buttonS: TextStyle,
)

data class DSTypography(
    val headings: DSHeadingTextStyles,
    val body: DSBodyTextStyles,
    val buttons: DSButtonTextStyles,
    val material: Typography,
)

val DefaultTypographyTokens = DSTypography(
    headings = DSHeadingTextStyles(
        h1 = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),
        h2 = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold),
        h3 = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold),
        h4 = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        h5 = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
        h6 = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    ),
    body = DSBodyTextStyles(
        body1Regular = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Normal),
        body1Medium = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium),
        body1Bold = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
        body2Regular = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
        body2Light = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Light),
        body2Bold = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
        body3Regular = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
        body3Light = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light),
        body3Bold = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    ),
    buttons = DSButtonTextStyles(
        buttonL = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
        buttonM = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
        buttonS = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    ),
    material = Typography(),
)
