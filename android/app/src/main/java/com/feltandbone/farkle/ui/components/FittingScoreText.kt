package com.feltandbone.farkle.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.ui.theme.JetBrainsMono

/** Keep the complete amount on one line, fitting only when its available width requires it. */
@Composable
fun FittingScoreText(
    text: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = JetBrainsMono,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start,
) {
    val measurer = rememberTextMeasurer()
    val style = TextStyle(
        color = color,
        textAlign = textAlign,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        // Text otherwise inherits Material's body tracking, while TextMeasurer
        // uses zero tracking. That mismatch can clip the last digit after fitting.
        letterSpacing = if (letterSpacing == TextUnit.Unspecified) 0.sp else letterSpacing,
    )
    BoxWithConstraints(modifier) {
        val width = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width
        var fittedSize = fontSize.value
        if (constraints.hasBoundedWidth && width > constraints.maxWidth) {
            var lower = 0.1f
            var upper = fontSize.value
            // Measure actual sp sizes: Android's enlarged-text scaling is nonlinear.
            repeat(12) {
                val candidate = (lower + upper) / 2
                val measured = measurer.measure(text, style.copy(fontSize = candidate.sp), softWrap = false, maxLines = 1).size.width
                if (measured <= constraints.maxWidth - 1) lower = candidate else upper = candidate
            }
            fittedSize = lower
        }
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(fontSize = fittedSize.sp),
            maxLines = 1,
            softWrap = false,
        )
    }
}
