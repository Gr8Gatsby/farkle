package com.feltandbone.farkle.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FarkleColors = lightColorScheme(
    primary = Walnut,
    onPrimary = WalnutInk,
    secondary = Felt,
    onSecondary = WalnutInk,
    tertiary = Gold,
    background = Paper,
    onBackground = Ink,
    surface = PaperSurface,
    onSurface = Ink,
    error = Crimson,
    onError = WalnutInk,
)

@Composable
fun FarkleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = InterfaceLayout(maxWidth.value.toInt())
        val typography = AppTypography.copy(
            bodyLarge = AppTypography.bodyLarge.copy(fontSize = layout.text(16).sp),
            bodyMedium = AppTypography.bodyMedium.copy(fontSize = layout.text(14).sp),
            bodySmall = AppTypography.bodySmall.copy(fontSize = layout.text(12).sp),
            labelLarge = AppTypography.labelLarge.copy(fontSize = layout.text(14).sp),
            labelMedium = AppTypography.labelMedium.copy(fontFamily = PlexSans, fontSize = layout.text(12).sp),
            labelSmall = AppTypography.labelSmall.copy(fontFamily = PlexSans, fontSize = layout.text(10).sp),
            titleMedium = AppTypography.titleMedium.copy(fontSize = layout.text(16).sp),
        )
        CompositionLocalProvider(LocalInterfaceLayout provides layout) {
            // Paper remains the default on both platforms.
            MaterialTheme(colorScheme = FarkleColors, typography = typography, content = content)
        }
    }
}
