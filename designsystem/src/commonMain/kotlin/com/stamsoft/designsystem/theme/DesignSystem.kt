package com.stamsoft.designsystem.theme

import androidx.compose.runtime.Composable
import com.stamsoft.designsystem.tokens.DSButtonTokens
import com.stamsoft.designsystem.tokens.DSColorTokens
import com.stamsoft.designsystem.tokens.DSRadiusTokens
import com.stamsoft.designsystem.tokens.DSSizeTokens
import com.stamsoft.designsystem.tokens.DSSpacingTokens
import com.stamsoft.designsystem.tokens.DSTypography

object DesignSystem {
    val colors: DSColorTokens
        @Composable get() = LocalDSColors.current

    val spacing: DSSpacingTokens
        @Composable get() = LocalDSSpacing.current

    val radius: DSRadiusTokens
        @Composable get() = LocalDSRadius.current

    val sizes: DSSizeTokens
        @Composable get() = LocalDSSizes.current

    val buttons: DSButtonTokens
        @Composable get() = LocalDSButtons.current

    val typography: DSTypography
        @Composable get() = LocalDSTypography.current
}
