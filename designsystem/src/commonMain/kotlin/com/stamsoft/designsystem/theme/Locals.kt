package com.stamsoft.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.stamsoft.designsystem.tokens.DSColorTokens
import com.stamsoft.designsystem.tokens.DSButtonTokens
import com.stamsoft.designsystem.tokens.DSRadiusTokens
import com.stamsoft.designsystem.tokens.DSSizeTokens
import com.stamsoft.designsystem.tokens.DSSpacingTokens
import com.stamsoft.designsystem.tokens.DSTypography
import com.stamsoft.designsystem.tokens.DefaultButtonTokens
import com.stamsoft.designsystem.tokens.DefaultRadiusTokens
import com.stamsoft.designsystem.tokens.DefaultSizeTokens
import com.stamsoft.designsystem.tokens.DefaultSpacingTokens
import com.stamsoft.designsystem.tokens.DefaultTypographyTokens

val LocalDSColors = staticCompositionLocalOf<DSColorTokens> {
    error("DSColorTokens must be provided")
}

val LocalDSSpacing = staticCompositionLocalOf<DSSpacingTokens> { DefaultSpacingTokens }
val LocalDSRadius = staticCompositionLocalOf<DSRadiusTokens> { DefaultRadiusTokens }
val LocalDSSizes = staticCompositionLocalOf<DSSizeTokens> { DefaultSizeTokens }
val LocalDSButtons = staticCompositionLocalOf<DSButtonTokens> { DefaultButtonTokens }
val LocalDSTypography = staticCompositionLocalOf<DSTypography> { DefaultTypographyTokens }
