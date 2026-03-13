package com.stamsoft.designsystem.sample.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.stamsoft.designsystem.components.buttons.LeadingIconButton
import com.stamsoft.designsystem.components.buttons.OutlineButton
import com.stamsoft.designsystem.components.buttons.PrimaryButton
import com.stamsoft.designsystem.components.text.Body1Regular
import com.stamsoft.designsystem.components.text.H3
import com.stamsoft.designsystem.theme.DesignSystem
import com.stamsoft.designsystem.theme.DesignSystemTheme
import com.stamsoft.designsystem.tokens.DSColorTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DesignSystemTheme(colors = SampleColors) {
                SampleScreen()
            }
        }
    }
}

@Composable
private fun SampleScreen() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignSystem.colors.background),
        color = DesignSystem.colors.background,
    ) {
        Column(
            modifier = Modifier.padding(DesignSystem.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(DesignSystem.spacing.lg),
        ) {
            H3(text = "Design System Sample", color = DesignSystem.colors.onBackground)
            Body1Regular(
                text = "This Android sample validates the shared reusable theme and component APIs.",
                color = DesignSystem.colors.onSurfaceVariant,
            )
            PrimaryButton(text = "Primary Action", onClick = {})
            OutlineButton(text = "Secondary Action", onClick = {})
            LeadingIconButton(text = "Icon Slot", onClick = {}, painter = null)
        }
    }
}

private val SampleColors = DSColorTokens(
    primary = Color(0xFF1D3557),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF457B9D),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFE63946),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDECEE),
    onSecondaryContainer = Color(0xFFE63946),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF1D3557),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D3557),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF6B7A90),
    error = Color(0xFFD92D20),
    onError = Color(0xFFFFFFFF),
    success = Color(0xFF12B76A),
    onSuccess = Color(0xFFFFFFFF),
    warning = Color(0xFFF79009),
    onWarning = Color(0xFFFFFFFF),
    outline = Color(0xFFC7D0DD),
    outlineVariant = Color(0xFFDDE4EE),
    inverseSurface = Color(0xFF1D3557),
    inverseOnSurface = Color(0xFFFFFFFF),
    scrim = Color(0xFF000000),
)
