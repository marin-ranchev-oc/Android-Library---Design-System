package com.stamsoft.designsystem

import com.stamsoft.designsystem.tokens.DSColorTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import androidx.compose.ui.graphics.Color

class ThemeContractTest {
    @Test
    fun `color tokens keep provided values`() {
        val colors = DSColorTokens(
            primary = Color(0xFF000001),
            onPrimary = Color(0xFF000002),
            primaryContainer = Color(0xFF000003),
            onPrimaryContainer = Color(0xFF000004),
            secondary = Color(0xFF000005),
            onSecondary = Color(0xFF000006),
            secondaryContainer = Color(0xFF000007),
            onSecondaryContainer = Color(0xFF000008),
            background = Color(0xFF000009),
            onBackground = Color(0xFF00000A),
            surface = Color(0xFF00000B),
            onSurface = Color(0xFF00000C),
            surfaceVariant = Color(0xFF00000D),
            onSurfaceVariant = Color(0xFF00000E),
            error = Color(0xFF00000F),
            onError = Color(0xFF000010),
            success = Color(0xFF000011),
            onSuccess = Color(0xFF000012),
            warning = Color(0xFF000013),
            onWarning = Color(0xFF000014),
            outline = Color(0xFF000015),
            outlineVariant = Color(0xFF000016),
            inverseSurface = Color(0xFF000017),
            inverseOnSurface = Color(0xFF000018),
            scrim = Color(0xFF000019),
        )

        assertEquals(Color(0xFF000001), colors.primary)
        assertEquals(Color(0xFF00000F), colors.error)
        assertEquals(Color(0xFF000019), colors.scrim)
    }
}
