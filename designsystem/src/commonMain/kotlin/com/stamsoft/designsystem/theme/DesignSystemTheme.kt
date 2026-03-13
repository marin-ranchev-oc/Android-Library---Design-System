package com.stamsoft.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.stamsoft.designsystem.tokens.DSButtonTokens
import com.stamsoft.designsystem.tokens.DSColorTokens
import com.stamsoft.designsystem.tokens.DSRadiusTokens
import com.stamsoft.designsystem.tokens.DSSizeTokens
import com.stamsoft.designsystem.tokens.DSSpacingTokens
import com.stamsoft.designsystem.tokens.DSTypography
import com.stamsoft.designsystem.tokens.DefaultButtonTokens
import com.stamsoft.designsystem.tokens.DefaultRadiusTokens
import com.stamsoft.designsystem.tokens.DefaultSizeTokens
import com.stamsoft.designsystem.tokens.DefaultSpacingTokens
import com.stamsoft.designsystem.tokens.DefaultTypographyTokens

@Composable
fun DesignSystemTheme(
    colors: DSColorTokens,
    darkTheme: Boolean = isSystemInDarkTheme(),
    spacing: DSSpacingTokens = DefaultSpacingTokens,
    radius: DSRadiusTokens = DefaultRadiusTokens,
    sizes: DSSizeTokens = DefaultSizeTokens,
    buttons: DSButtonTokens = DefaultButtonTokens,
    typography: DSTypography = DefaultTypographyTokens,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDSColors provides colors,
        LocalDSSpacing provides spacing,
        LocalDSRadius provides radius,
        LocalDSSizes provides sizes,
        LocalDSButtons provides buttons,
        LocalDSTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(isDarkTheme = darkTheme),
            typography = typography.material,
            content = content,
        )
    }
}

@Composable
fun MyApplicationTheme(
    colors: DSColorTokens,
    darkTheme: Boolean = isSystemInDarkTheme(),
    spacing: DSSpacingTokens = DefaultSpacingTokens,
    radius: DSRadiusTokens = DefaultRadiusTokens,
    sizes: DSSizeTokens = DefaultSizeTokens,
    buttons: DSButtonTokens = DefaultButtonTokens,
    typography: DSTypography = DefaultTypographyTokens,
    content: @Composable () -> Unit,
) {
    DesignSystemTheme(
        colors = colors,
        darkTheme = darkTheme,
        spacing = spacing,
        radius = radius,
        sizes = sizes,
        buttons = buttons,
        typography = typography,
        content = content,
    )
}
