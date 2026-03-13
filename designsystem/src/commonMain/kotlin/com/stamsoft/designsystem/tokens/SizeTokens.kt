package com.stamsoft.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DSSizeTokens(
    val iconXs: Dp = 16.dp,
    val iconSm: Dp = 24.dp,
    val iconMd: Dp = 28.dp,
    val iconLg: Dp = 32.dp,
    val iconXl: Dp = 36.dp,
    val icon2xl: Dp = 40.dp,
    val touchTargetMin: Dp = 44.dp,
)

val DefaultSizeTokens = DSSizeTokens()
