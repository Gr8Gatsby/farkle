package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun OnboardingScreen(onStart: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            DisplayTitle("Roll, hold,", size = 52)
            DisplayTitle("repeat.", size = 52, italic = true, color = Walnut)
            Caption("Keep score for physical dice.")
            TurnLesson()
            Caption("First bank ≥500")
        }
        PrimaryButton("Start a game", Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp), onClick = onStart)
    }
}
