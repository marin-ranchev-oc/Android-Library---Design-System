package com.stamsoft.designsystem.components.buttons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.stamsoft.designsystem.theme.DesignSystem

@Composable
internal fun filledButtonBackground(
    enabled: Boolean,
    isPressed: Boolean,
    isDestructive: Boolean,
): Color = when {
    !enabled -> DesignSystem.colors.outlineVariant
    isDestructive -> DesignSystem.colors.error
    isPressed -> DesignSystem.colors.primary
    else -> DesignSystem.colors.primaryContainer
}
