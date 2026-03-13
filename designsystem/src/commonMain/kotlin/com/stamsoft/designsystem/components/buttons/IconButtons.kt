package com.stamsoft.designsystem.components.buttons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.stamsoft.designsystem.components.text.Body2Regular
import com.stamsoft.designsystem.theme.DesignSystem

@Composable
fun LeadingIconButton(
    text: String,
    onClick: () -> Unit,
    painter: Painter?,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
    iconSize: Dp = DesignSystem.sizes.iconXs,
    iconTint: Color = DesignSystem.colors.onPrimaryContainer,
    textColor: Color = if (isDestructive) DesignSystem.colors.onError else DesignSystem.colors.onPrimaryContainer,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .semantics { role = Role.Button }
            .clip(RoundedCornerShape(DesignSystem.radius.md))
            .background(
                filledButtonBackground(
                    enabled = enabled,
                    isPressed = isPressed,
                    isDestructive = isDestructive,
                )
            )
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
            .heightIn(min = DesignSystem.buttons.minHeight),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (painter != null) {
                Icon(
                    painter = painter,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize),
                )
                Spacer(modifier = Modifier.width(DesignSystem.spacing.sm))
            }
            Body2Regular(text = text, color = textColor, modifier = textModifier)
        }
    }
}

@Composable
fun FilledIconButton(
    painter: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
    contentDescription: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .then(
                if (contentDescription != null) {
                    Modifier.semantics {
                        this.contentDescription = contentDescription
                        role = Role.Button
                    }
                } else {
                    Modifier.semantics { role = Role.Button }
                }
            )
            .clip(RoundedCornerShape(DesignSystem.radius.md))
            .background(
                filledButtonBackground(
                    enabled = enabled,
                    isPressed = isPressed,
                    isDestructive = isDestructive,
                )
            )
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
            .size(DesignSystem.buttons.iconButtonSize),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = imageModifier.then(Modifier.size(DesignSystem.sizes.iconSm)),
        )
    }
}

@Composable
fun BorderedTextIconButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = DesignSystem.colors.outline,
    textColor: Color = DesignSystem.colors.onSurface,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .semantics { role = Role.Button }
            .clip(RoundedCornerShape(DesignSystem.radius.md))
            .border(
                width = DesignSystem.spacing.hairline,
                color = borderColor,
                shape = RoundedCornerShape(DesignSystem.radius.md),
            )
            .background(Color.Transparent)
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
            .size(DesignSystem.buttons.iconButtonSize),
        contentAlignment = Alignment.Center,
    ) {
        Body2Regular(text = text, color = textColor, modifier = textModifier)
    }
}
