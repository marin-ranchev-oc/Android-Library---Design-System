package com.stamsoft.designsystem.components.buttons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.stamsoft.designsystem.theme.DesignSystem

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val textColor = if (isDestructive) {
        DesignSystem.colors.onError
    } else {
        DesignSystem.colors.onPrimaryContainer
    }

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
        Text(
            text = text,
            modifier = textModifier,
            style = DesignSystem.typography.buttons.buttonM,
            color = textColor,
        )
    }
}
