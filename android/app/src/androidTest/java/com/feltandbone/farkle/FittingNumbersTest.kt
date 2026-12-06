package com.feltandbone.farkle

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*
import com.feltandbone.farkle.ui.components.FittingScoreText
import com.feltandbone.farkle.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FittingNumbersTest {
    @get:Rule val compose = createComposeRule()

    @Test fun completeAmountsFitWithMaterialTrackingAndEnlargedText() {
        var value by mutableStateOf("350")
        var width by mutableStateOf(90.dp)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f),
                LocalTextStyle provides TextStyle(letterSpacing = 0.5.sp)) {
                Box(Modifier.width(width)) { FittingScoreText(value, 26.sp, Ink) }
            }
        }
        for ((amount, available) in listOf("350" to 90.dp, "1,500" to 70.dp,
            "123,456,789" to 90.dp, "R12 · 10,000" to 130.dp)) {
            compose.runOnIdle { value = amount; width = available }
            val results = mutableListOf<TextLayoutResult>()
            compose.onNodeWithText(amount).assertIsDisplayed()
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            assertTrue("$amount must stay intact", results.isNotEmpty() && results.all { it.lineCount == 1 && !it.hasVisualOverflow })
        }
    }
}
