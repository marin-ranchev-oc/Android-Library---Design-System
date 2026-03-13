# Stamsoft Design System Library

Reusable KMP-first Compose design system for:

- Kotlin Multiplatform + Compose Multiplatform apps
- pure Android Kotlin + Jetpack Compose apps

The library architecture is now based on the `road-alert-mobile` `:core:ui` module, with reusable ideas migrated from the older Android-only package.

## Current Direction

- Kotlin Multiplatform module with Android and iOS targets
- shared theme, tokens, typography, and components in `commonMain`
- required semantic color palette with no default colors
- default structural tokens for spacing, radius, sizes, buttons, and typography

## Module

- `:designsystem`

Core source layout:

- `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/theme/`
- `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/tokens/`
- `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/components/`

## Theme Contract

The main entry point is `DesignSystemTheme(...)`.

`colors` is required. There are intentionally no default brand colors in the library.

```kotlin
DesignSystemTheme(
    colors = myColors,
) {
    App()
}
```

### Required semantic palette

`DSColorTokens` requires these roles:

- `primary`, `onPrimary`
- `primaryContainer`, `onPrimaryContainer`
- `secondary`, `onSecondary`
- `secondaryContainer`, `onSecondaryContainer`
- `background`, `onBackground`
- `surface`, `onSurface`
- `surfaceVariant`, `onSurfaceVariant`
- `error`, `onError`
- `success`, `onSuccess`
- `warning`, `onWarning`
- `outline`, `outlineVariant`
- `inverseSurface`, `inverseOnSurface`
- `scrim`

Example:

```kotlin
import androidx.compose.ui.graphics.Color
import com.stamsoft.designsystem.tokens.DSColorTokens

val MyAppColors = DSColorTokens(
    primary = Color(0xFF091F3C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3A4C63),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFBA0A0A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF8E6E6),
    onSecondaryContainer = Color(0xFFBA0A0A),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF091F3C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF091F3C),
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF666666),
    error = Color(0xFFEC3A3A),
    onError = Color(0xFFFFFFFF),
    success = Color(0xFF97D330),
    onSuccess = Color(0xFF091F3C),
    warning = Color(0xFFDD8029),
    onWarning = Color(0xFF091F3C),
    outline = Color(0xFF999999),
    outlineVariant = Color(0xFFCCCCCC),
    inverseSurface = Color(0xFF091F3C),
    inverseOnSurface = Color(0xFFFFFFFF),
    scrim = Color(0xFF000000),
)
```

## Default structural tokens

These ship with defaults and can be overridden:

- `DSSpacingTokens`
- `DSRadiusTokens`
- `DSSizeTokens`
- `DSButtonTokens`
- `DSTypography`

Example:

```kotlin
DesignSystemTheme(
    colors = MyAppColors,
    spacing = DefaultSpacingTokens,
    radius = DefaultRadiusTokens,
) {
    App()
}
```

## Theme access

Use `DesignSystem` inside components:

```kotlin
val colors = DesignSystem.colors
val spacing = DesignSystem.spacing
val radius = DesignSystem.radius
val typography = DesignSystem.typography
```

## Available APIs

### Typography

- headings: `H1` - `H6`
- body: `Body1Regular`, `Body1Medium`, `Body1Bold`, `Body2Regular`, `Body2Light`, `Body2Bold`, `Body3Regular`, `Body3Light`, `Body3Bold`
- buttons: `ButtonTextL`, `ButtonTextM`, `ButtonTextS`
- labels: `LabelRegular`, `LabelSmall`

### Buttons

- `PrimaryButton`
- `OutlineButton`
- `LeadingIconButton`
- `FilledIconButton`
- `BorderedTextIconButton`

## Android usage

```kotlin
setContent {
    DesignSystemTheme(colors = MyAppColors) {
        PrimaryButton(
            text = "Continue",
            onClick = { }
        )
    }
}
```

## Compose Multiplatform usage

```kotlin
@Composable
fun App() {
    DesignSystemTheme(colors = MyAppColors) {
        H3(text = "Hello")
    }
}
```

## Build

```bash
./gradlew :designsystem:build
```

Android sample app:

```bash
./gradlew :sample-android:assembleDebug
```

## Current migration status

- KMP-first architecture is in place
- legacy Android-only source implementation has been removed
- Road Alert acts as the current KMP consumer validation path
- `:sample-android` provides a pure Android Compose sample consumer

## Next planned work

- migrate more reusable components from `road-alert-mobile` `:core:ui`
- add Road Alert adoption layer
- add sample Android and KMP consumers
- finalize publishing/distribution strategy
