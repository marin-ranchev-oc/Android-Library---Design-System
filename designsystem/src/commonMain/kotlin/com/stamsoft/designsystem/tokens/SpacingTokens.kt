package com.stamsoft.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DSSpacingTokens(
    val none: Dp = 0.dp,
    val hairline: Dp = 1.dp,
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 40.dp,
    val xxxxl: Dp = 48.dp,
    val giant: Dp = 56.dp,
    val huge: Dp = 64.dp,
    val massive: Dp = 72.dp,
    val hero: Dp = 80.dp,
)

val DefaultSpacingTokens = DSSpacingTokens()
