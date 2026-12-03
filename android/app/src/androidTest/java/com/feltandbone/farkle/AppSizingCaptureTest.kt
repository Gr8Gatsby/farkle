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
import com.feltandbone.farkle.data.GameStore
import com.feltandbone.farkle.engine.GameEngine
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.screens.*
import com.feltandbone.farkle.ui.theme.*
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Native sample-data captures. Never requires a live viewer, photo, or store service. */
class AppSizingCaptureTest {
    @get:Rule val compose = createComposeRule()

    @Test fun captureAppSizes() {
        val args = InstrumentationRegistry.getArguments()
        val label = args.getString("visualLabel") ?: return
        val before = label.startsWith("before")
        val app = fixtureApplication()
        val store = GameStore(app)
        val game = fixture(3)
        store.saveActiveGame(game)
        val history = (0..3).map { index -> game.copy(id = "history-$index", endedAt = System.currentTimeMillis() - index * 86400000L, winnerPlayerId = game.players[0].id) }
        store.saveHistory(history)
        var vm by mutableStateOf(AppViewModel(app))
        var surface by mutableStateOf("play")
        compose.setContent {
            FarkleTheme {
                Box(Modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.widthIn(max = if (!before && surface in listOf("play", "eight", "final")) 1280.dp else 840.dp).fillMaxSize()) {
                        when (surface) {
                            "play", "eight", "final" -> ActiveGameScreen(vm)
                            "home" -> HomeScreen(game, history, {}, {}, {}, {}, Modifier.statusBarsPadding())
                            "setup" -> NewGameScreen(game.players, 10000, HouseRules(), {}, { _, _, _ -> }, Modifier.statusBarsPadding())
                            "settings" -> SettingsScreen(vm.settings, {}, {}, {})
                            "guide" -> Sheet(onDismiss = {}) { ScoreHelperSheet(HouseRules()) { _, _ -> } }
                            "rules" -> RulesScreen(HouseRules(), Modifier.statusBarsPadding())
                            "history" -> HistoryScreen(history, "Maya", {})
                            "stats" -> StatsScreen(history, "Maya", {})
                            "onboarding" -> OnboardingScreen({})
                            "viewers" -> Sheet(onDismiss = {}) { InviteViewersSheet("2468", 1, {}, {}) }
                            "roster" -> Sheet(onDismiss = {}) { EditPlayersSheet(game, { _, _ -> }, {}, {}, {}) }
                            "bust" -> Sheet(onDismiss = {}) { FarkleConfirmSheet(game, {}, {}) }
                            "finish" -> GameOverScreen(vm)
                            "scoreboard" -> ScoreboardView(game, "2468", null, false, {}, {})
                            "discovery" -> DiscoveryList(emptyList(), {}) {}
                            "edit" -> Sheet(onDismiss = {}) { EditActionSheet(game, game.actions.first(), {}, {}, {}) }
                        }
                    }
                }
            }
        }
        val surfaces = args.getString("screens")?.split(',') ?: listOf("play", "home", "setup", "settings", "guide", "rules", "history", "stats", "onboarding", "viewers", "roster", "bust", "eight", "final", "finish", "scoreboard", "discovery", "edit")
        try {
            for (next in surfaces) {
                compose.runOnIdle {
                    if (next in listOf("play", "eight", "final", "finish")) {
                        val nextGame = when (next) {
                            "eight" -> fixture(8)
                            "final" -> GameEngine.bank(GameEngine.addToPending(fixture(3).copy(pendingTurnScore = 0), 10000))
                            "finish" -> history[0]
                            else -> game
                        }
                        vm.stopHosting(); store.saveActiveGame(nextGame); vm = AppViewModel(app)
                    }
                    surface = next
                }
                compose.mainClock.advanceTimeBy(1800); compose.waitForIdle()
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                android.os.SystemClock.sleep(600) // Wait for the emulator compositor after Compose is idle.
                val folder = File(app.getExternalFilesDir(null), "android-parity/$label").apply { mkdirs() }
                File(folder, "$next.jpg").outputStream().use { out ->
                    InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                val lowerTarget = when (next) {
                    "settings" -> compose.onNodeWithText("Export game history")
                    "guide" -> compose.onNodeWithContentDescription("Add Four and a pair, 1500 points. Selected 0 times")
                    "setup" -> compose.onNodeWithText("First bank")
                    else -> null
                }
                lowerTarget?.let {
                    it.performScrollTo().assertIsDisplayed(); compose.waitForIdle(); android.os.SystemClock.sleep(600)
                    File(folder, "$next-lower.jpg").outputStream().use { out ->
                        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.JPEG,90,out)
                    }
                }
            }
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }

    private fun fixture(count: Int): Game {
        val names = listOf("Maya", "Jules", "Camille", "Alexandria Catherine", "Leo", "Ava", "Sofia", "Max")
        val players = names.take(count).mapIndexed { i, name -> Player(name = name, avatarIndex = i, orderIndex = i, bankedScore = listOf(1900, 700, 1000, 1250, 800, 550, 2000, 950)[i]) }
        val actions = players.mapIndexed { i, p -> ActionLogEntry(playerId = p.id, kind = ActionKind.BANK, amount = p.bankedScore, orderIndex = i, timestamp = System.currentTimeMillis() - (count - i) * 65000L, roundNumber = 1, pendingTurnAtAction = p.bankedScore) }
        return Game.create("Thursday at the table", 10000, HouseRules(), players).copy(actions = actions, pendingTurnScore = 350)
    }
}
