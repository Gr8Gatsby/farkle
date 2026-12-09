package com.feltandbone.farkle.ui.components

import com.feltandbone.farkle.ui.theme.uiSp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.ui.theme.Crimson
import com.feltandbone.farkle.ui.theme.Ink
import com.feltandbone.farkle.ui.theme.Ink2
import com.feltandbone.farkle.ui.theme.Ink3
import com.feltandbone.farkle.ui.theme.InstrumentSerif
import com.feltandbone.farkle.ui.theme.JetBrainsMono
import com.feltandbone.farkle.ui.theme.PaperSurface
import com.feltandbone.farkle.ui.theme.PlexSans
import com.feltandbone.farkle.ui.theme.Walnut
import com.feltandbone.farkle.ui.theme.WalnutInk
import com.feltandbone.farkle.ui.theme.WalnutShadow
import com.feltandbone.farkle.ui.theme.LocalInterfaceLayout

/** Chunky tactile primary CTA — walnut fill, deep drop shadow. Parity with iOS primary buttons. */
@Composable
fun PrimaryButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Walnut,
    foreground: Color = WalnutInk,
    subtext: String? = null,
    inlineSubtext: Boolean = false,
    onClick: () -> Unit,
) {
    val tablet = LocalInterfaceLayout.current.isTablet
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(if (enabled) 8.dp else 0.dp, shape, ambientColor = WalnutShadow, spotColor = WalnutShadow)
            .clip(shape)
            .background(color)
            .clickable(enabled = enabled) { onClick() }
            .heightIn(min = if (tablet) 64.dp else 58.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (tablet && subtext != null && inlineSubtext) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FittingScoreText(label, 26.sp, foreground, Modifier.weight(1f), fontFamily = PlexSans)
                FittingScoreText(subtext, 22.sp, foreground, Modifier.weight(1f), textAlign = TextAlign.End)
            }
        } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FittingScoreText(label, 18.uiSp, foreground, Modifier.fillMaxWidth(), fontFamily = PlexSans,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            if (subtext != null) {
                FittingScoreText(subtext, 12.uiSp, foreground.copy(alpha = 0.8f), Modifier.fillMaxWidth(),
                    fontFamily = PlexSans, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Outlined secondary action on paper. */
@Composable
fun SecondaryButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Walnut,
    large: Boolean = false,
    tonal: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(if (tonal) color.copy(alpha = 0.1f) else PaperSurface)
            .border(BorderStroke(1.5.dp, if (tonal) Color.Transparent else color), shape)
            .clickable(enabled = enabled) { onClick() }
            .heightIn(min = if (large) 64.dp else if (LocalInterfaceLayout.current.isTablet) 56.dp else 52.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        FittingScoreText(label, color = color, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold,
            fontSize = if (large) 24.sp else 16.uiSp, textAlign = TextAlign.Center)
    }
}

/** Quick-add value chip — mono number on paper surface with a hairline walnut border. Parity with iOS ChipButtonStyle. */
@Composable
fun ValueChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    crimsonStyle: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    minHeight: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Unspecified,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    val bg = when {
        crimsonStyle -> Crimson
        selected -> Walnut
        else -> PaperSurface
    }
    val fg = if (crimsonStyle || selected) WalnutInk else Ink
    val accent = crimsonStyle || selected
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .then(if (accent) Modifier else Modifier.border(BorderStroke(1.dp, Walnut.copy(alpha = 0.20f)), shape))
            .clickable { onClick() }
            .heightIn(min = if (minHeight != androidx.compose.ui.unit.Dp.Unspecified) minHeight else if (LocalInterfaceLayout.current.isTablet) 60.dp else 48.dp)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        FittingScoreText(label, color = fg, fontWeight = FontWeight.SemiBold, fontSize = if (fontSize != androidx.compose.ui.unit.TextUnit.Unspecified) fontSize else if (LocalInterfaceLayout.current.isTablet) 24.sp else 16.sp, textAlign = TextAlign.Center)
    }
}

/**
 * A number that animates by *counting* through the intermediate values when it changes,
 * instead of snapping. Parity with iOS `AnimatedScoreText` / `CountUpScore`.
 * Set [countFromZeroOnAppear] for the game-over reveal.
 */
@Composable
fun CountingNumber(
    value: Int,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    fontFamily: androidx.compose.ui.text.font.FontFamily = JetBrainsMono,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    durationMillis: Int = 600,
    countFromZeroOnAppear: Boolean = false,
    textAlign: TextAlign = TextAlign.End,
) {
    var target by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(if (countFromZeroOnAppear) 0 else value) }
    androidx.compose.runtime.LaunchedEffect(value) { target = value }
    val animated by androidx.compose.animation.core.animateIntAsState(
        targetValue = target,
        animationSpec = androidx.compose.animation.core.tween(durationMillis, easing = androidx.compose.animation.core.EaseOutCubic),
        label = "count",
    )
    FittingScoreText(
        text = animated.grouped(),
        modifier = modifier,
        color = color,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
    )
}

/** Small eyebrow / pill label. */
@Composable
fun Pill(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            color = foreground,
            fontFamily = PlexSans,
            fontWeight = FontWeight.Bold,
            fontSize = 11.uiSp,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
fun DisplayTitle(
    text: String,
    modifier: Modifier = Modifier,
    italic: Boolean = false,
    color: Color = Ink,
    size: Int = 34,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = InstrumentSerif,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        fontSize = LocalInterfaceLayout.current.text(size).sp,
    )
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = Ink3) {
    Text(text, modifier = modifier, color = color, fontFamily = PlexSans, fontSize = 13.uiSp)
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = Ink2) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.uiSp,
        letterSpacing = 2.sp,
    )
}
