package com.stamsoft.designsystem.components.text

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.stamsoft.designsystem.theme.DesignSystem

@Composable
private fun StyledText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    brush: Brush? = null,
    textAlign: TextAlign? = null,
    textDecoration: TextDecoration? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) {
    val resolvedStyle = if (brush != null) {
        style.copy(brush = brush)
    } else {
        style
    }

    Text(
        text = text,
        modifier = modifier,
        style = resolvedStyle,
        color = color,
        textAlign = textAlign,
        textDecoration = textDecoration,
        overflow = overflow,
        maxLines = maxLines,
    )
}

@Composable
fun H1(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(
    text = text,
    modifier = modifier,
    color = color,
    textAlign = textAlign,
    style = DesignSystem.typography.headings.h1,
)

@Composable
fun H2(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.headings.h2, modifier, color, textAlign = textAlign)

@Composable
fun H3(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.headings.h3, modifier, color, textAlign = textAlign)

@Composable
fun H4(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.headings.h4, modifier, color, textAlign = textAlign)

@Composable
fun H5(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.headings.h5, modifier, color, textAlign = textAlign)

@Composable
fun H6(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.headings.h6, modifier, color, textAlign = textAlign)

@Composable
fun Body1Regular(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    brush: Brush? = null,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body1Regular, modifier, color, brush, textAlign)

@Composable
fun Body1Medium(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body1Medium, modifier, color, textAlign = textAlign)

@Composable
fun Body1Bold(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body1Bold, modifier, color, textAlign = textAlign)

@Composable
fun Body2Regular(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
    textDecoration: TextDecoration? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) = StyledText(
    text = text,
    style = DesignSystem.typography.body.body2Regular,
    modifier = modifier,
    color = color,
    textAlign = textAlign,
    textDecoration = textDecoration,
    overflow = overflow,
    maxLines = maxLines,
)

@Composable
fun Body2Light(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body2Light, modifier, color, textAlign = textAlign)

@Composable
fun Body2Bold(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body2Bold, modifier, color, textAlign = textAlign)

@Composable
fun Body3Regular(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
    textDecoration: TextDecoration? = null,
) = StyledText(
    text = text,
    style = DesignSystem.typography.body.body3Regular,
    modifier = modifier,
    color = color,
    textAlign = textAlign,
    textDecoration = textDecoration,
)

@Composable
fun Body3Light(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body3Light, modifier, color, textAlign = textAlign)

@Composable
fun Body3Bold(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = StyledText(text, DesignSystem.typography.body.body3Bold, modifier, color, textAlign = textAlign)

@Composable
fun ButtonTextL(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) = StyledText(text, DesignSystem.typography.buttons.buttonL, modifier, color, textAlign = textAlign, overflow = overflow, maxLines = maxLines)

@Composable
fun ButtonTextM(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) = StyledText(text, DesignSystem.typography.buttons.buttonM, modifier, color, textAlign = textAlign, overflow = overflow, maxLines = maxLines)

@Composable
fun ButtonTextS(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) = StyledText(text, DesignSystem.typography.buttons.buttonS, modifier, color, textAlign = textAlign, overflow = overflow, maxLines = maxLines)

@Composable
fun LabelRegular(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textDecoration: TextDecoration = TextDecoration.None,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) = Body2Regular(
    text = text,
    modifier = modifier,
    color = color,
    textDecoration = textDecoration,
    overflow = overflow,
    textAlign = textAlign,
)

@Composable
fun LabelSmall(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DesignSystem.colors.onBackground,
    textAlign: TextAlign? = null,
) = Body3Regular(
    text = text,
    modifier = modifier,
    color = color,
    textAlign = textAlign,
)
