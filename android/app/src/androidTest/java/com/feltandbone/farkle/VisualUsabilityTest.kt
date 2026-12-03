package com.feltandbone.farkle

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.feltandbone.farkle.model.HouseRules
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.screens.*
import com.feltandbone.farkle.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Real Compose controls, including score entry, recovery, guide receipts, and rematch. */
class VisualUsabilityTest {
    @get:Rule val compose = createComposeRule()

    @Test fun scoringAndVisualJourneysRemainUsable() {
        val app = fixtureApplication()
        val names = listOf("Maya", "Jules", "Camille", "Alexandria Catherine", "Sofia", "Leo", "Ava", "Max")
        val players = names.mapIndexed { i, name -> com.feltandbone.farkle.model.Player(name = name, avatarIndex = i, orderIndex = i, bankedScore = 4500 - i * 350) }
        val actions = players.mapIndexed { i, player -> com.feltandbone.farkle.model.ActionLogEntry(playerId = player.id, kind = com.feltandbone.farkle.model.ActionKind.BANK, amount = player.bankedScore, timestamp = System.currentTimeMillis(), orderIndex = i, roundNumber = 1, pendingTurnAtAction = player.bankedScore) }
        com.feltandbone.farkle.data.GameStore(app).saveActiveGame(com.feltandbone.farkle.model.Game.create("Thursday Night Roll", 10000, HouseRules(), players).copy(actions = actions))
        val vm = AppViewModel(app)
        vm.addToPending(350)
        var surface by mutableStateOf("play")
        compose.setContent {
            FarkleTheme {
                Box(Modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.widthIn(max = if (surface == "play") 1280.dp else 840.dp).fillMaxSize()) {
                        when (surface) {
                            "play" -> ActiveGameScreen(vm)
                            "home" -> HomeScreen(vm.activeGame, emptyList(), {}, {}, {}, {}, Modifier.statusBarsPadding().navigationBarsPadding())
                            "setup" -> NewGameScreen(vm.activeGame!!.players.take(2), 10000, HouseRules(), {}, { _, _, _ -> }, Modifier.statusBarsPadding())
                            "learn" -> RulesScreen(HouseRules(), Modifier.statusBarsPadding().navigationBarsPadding())
                            "guide" -> Sheet(onDismiss = {}) { ScoreHelperSheet(HouseRules()) { _, _ -> } }
                            "viewers" -> Sheet(onDismiss = {}) { InviteViewersSheet("1357", 1, {}, {}) }
                            "finish" -> GameOverScreen(vm)
                        }
                    }
                }
            }
        }
        compose.onNode(hasText("350") and hasClickAction()).performClick()
        compose.runOnIdle { assertEquals(700, vm.activeGame!!.pendingTurnScore) }
        compose.onNodeWithText("Bank 700").performClick()
        compose.runOnIdle { assertEquals("Jules", vm.activeGame!!.activePlayer!!.name) }
        compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
        compose.onNodeWithContentDescription("Undo last turn").performClick()
        compose.runOnIdle { assertEquals(700, vm.activeGame!!.pendingTurnScore) }
        compose.onNodeWithContentDescription("Redo last undo").performClick()
        compose.runOnIdle { assertEquals("Jules", vm.activeGame!!.activePlayer!!.name) }
        compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
        compose.onNodeWithContentDescription("Undo last turn").performClick()
        compose.onNodeWithContentDescription("Redo last undo").assertIsDisplayed()
        compose.onNode(hasText("50") and hasClickAction()).performClick()
        compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
        compose.runOnIdle { vm.setPending(700) }
        compose.onNodeWithText("Farkle").performClick()
        compose.onNodeWithContentDescription("Confirm Farkle").performClick()
        compose.runOnIdle { assertEquals(0, vm.activeGame!!.pendingTurnScore); assertEquals(4500, vm.activeGame!!.players[0].bankedScore) }
        compose.onNodeWithContentDescription("Undo last turn").performClick()
        compose.onNodeWithContentDescription("Scoring guide").performClick()
        compose.onNodeWithContentDescription("Add Three 1s, 300 points. Selected 0 times").performClick()
        compose.onNodeWithContentDescription("Add Single five, 50 points. Selected 0 times").performClick()
        compose.onNodeWithContentDescription("Add Four and a pair, 1500 points. Selected 0 times").performScrollTo().assertIsDisplayed()
        capture("guide-selected")
        compose.onNodeWithText("Add +350").performClick()
        compose.runOnIdle { assertEquals(1050, vm.activeGame!!.pendingTurnScore) }
        compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
        compose.onNodeWithText("Other").performClick()
        compose.onNodeWithText("Points").performTextInput("125")
        compose.onNodeWithText("Add").performClick()
        compose.runOnIdle { assertEquals(1175, vm.activeGame!!.pendingTurnScore); vm.clearPending(); vm.addToPending(350) }
        capture("play")
        compose.onNodeWithContentDescription("Invite viewers").performClick()
        compose.onNodeWithText("Stop").performClick()
        compose.runOnIdle { assertNull(vm.roomCode) }
        compose.onNodeWithContentDescription("Invite viewers").performClick()
        compose.runOnIdle { assertNotNull(vm.roomCode) }
        compose.onNodeWithText("Done").performClick()
        for (next in listOf("home", "setup", "learn", "guide", "viewers")) {
            compose.runOnIdle { surface = next }
            capture(next)
            if (next == "setup") {
                compose.onNodeWithText("Start game").assertIsDisplayed()
                compose.onNodeWithText("First bank").performScrollTo().assertIsDisplayed()
                capture("setup-rules")
            }
        }
        compose.runOnIdle {
            vm.clearPending()
            vm.addToPending(5850)
            vm.bank()
            surface = "play"
        }
        capture("final-round")
        compose.runOnIdle {
            repeat(7) { vm.addToPending(500); vm.bank() }
            assertNotNull(vm.activeGame!!.endedAt)
            surface = "finish"
        }
        capture("finish")
        compose.onNodeWithText("Save image").assertDoesNotExist()
        compose.onNodeWithText("Share the win").performClick()
        compose.onNodeWithText("Save image").assertIsDisplayed()
        // Leave the share sheet through Android Back, keeping both winner actions reachable.
        assertTrue(InstrumentationRegistry.getInstrumentation().uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
        compose.mainClock.advanceTimeBy(1800)
        compose.onNodeWithText("Rematch").performClick()
        compose.runOnIdle {
            assertEquals(8, vm.activeGame!!.players.size)
            assertTrue(vm.activeGame!!.players.all { it.bankedScore == 0 })
            surface = "play"
        }
        compose.onNode(hasText("350") and hasClickAction()).performClick()
        compose.onNodeWithText("Opens at 500").assertIsNotEnabled()
        compose.runOnIdle { vm.stopHosting() }
    }

    private fun capture(name: String) {
        compose.mainClock.advanceTimeBy(1800)
        compose.waitForIdle()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        android.os.SystemClock.sleep(600)
        val label = InstrumentationRegistry.getArguments().getString("visualLabel") ?: return
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val folder = File(context.getExternalFilesDir(null), "visual-checks/$label").apply { mkdirs() }
        File(folder, "$name.png").outputStream().use { output -> InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, output) }
    }
}
