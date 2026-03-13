package com.stamsoft.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DSButtonTokens(
    val iconButtonSize: Dp = 48.dp,
    val minHeight: Dp = 40.dp,
    val smallMinWidth: Dp = 173.dp,
)

val DefaultButtonTokens = DSButtonTokens()
