package com.feltandbone.farkle

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.feltandbone.farkle.data.*
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.*
import com.feltandbone.farkle.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

class WinVisibilityTest {
    @get:Rule val compose = createComposeRule()

    @Test fun winnerStandingsAndActionsAreVisibleTogether() {
        val app = fixtureApplication()
        val store = GameStore(app)
        store.saveSettings(AppSettings(seenOnboarding = true))
        fun fixture(count: Int): AppViewModel {
            val players = listOf("One", "Two", "Camille", "Alexandria Catherine").take(count).mapIndexed { i, name ->
                Player(name = name, avatarIndex = i, orderIndex = i, bankedScore = 11100 - i * 50)
            }
            store.saveActiveGame(Game.create("Sunday afternoon roll", 10000, HouseRules(), players)
                .copy(endedAt = System.currentTimeMillis(), winnerPlayerId = players[0].id))
            return AppViewModel(app).also { it.navigate(Screen.ActiveGame) }
        }
        var vm by mutableStateOf(fixture(2))
        compose.setContent {
            FarkleTheme { Surface(Modifier.fillMaxSize(), color = Paper) { FarkleApp(vm) } }
        }
        try {
            for (count in listOf(2, 4)) {
                if (count == 4) compose.runOnIdle { vm.stopHosting(); vm = fixture(count) }
                compose.onNodeWithText("One wins.").assertIsDisplayed()
                val root = compose.onRoot().getUnclippedBoundsInRoot()
                val standings = compose.onNodeWithTag("win-standings").getUnclippedBoundsInRoot()
                vm.activeGame!!.orderedPlayers.forEachIndexed { i, p ->
                    val node = compose.onNodeWithContentDescription("Place ${i + 1}, ${p.name}, ${p.bankedScore} points")
                    node.assertIsDisplayed()
                    val row = node.getUnclippedBoundsInRoot()
                    assertTrue("${p.name} requires scrolling", row.top >= standings.top && row.bottom <= standings.bottom)
                }
                for (tag in listOf("win-result", "winning-score", "share-win", "rematch")) {
                    val node = compose.onNodeWithTag(tag).assertIsDisplayed()
                    val bounds = node.getUnclippedBoundsInRoot()
                    assertTrue("$tag is outside the screen", bounds.top >= root.top && bounds.bottom <= root.bottom)
                }
                val label = InstrumentationRegistry.getArguments().getString("visualLabel")
                if (label != null) {
                    compose.mainClock.advanceTimeBy(1800); compose.waitForIdle(); android.os.SystemClock.sleep(400)
                    val folder = File(app.getExternalFilesDir(null), "tablet-visibility").apply { mkdirs() }
                    File(folder, "$label-win-$count.jpg").outputStream().use {
                        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.JPEG, 90, it)
                    }
                }
            }
            compose.onNodeWithTag("rematch").performClick()
            compose.runOnIdle {
                assertNull(vm.activeGame!!.endedAt)
                assertEquals(4, vm.activeGame!!.players.size)
                assertTrue(vm.activeGame!!.players.all { it.bankedScore == 0 })
            }
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }
}
