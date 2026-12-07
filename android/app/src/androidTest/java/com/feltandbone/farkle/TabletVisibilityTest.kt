package com.feltandbone.farkle

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.window.layout.WindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.feltandbone.farkle.data.AppSettings
import com.feltandbone.farkle.data.GameStore
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.FarkleApp
import com.feltandbone.farkle.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

/** The production app route with no hinge metadata: normal tablets must work too. */
class TabletVisibilityTest {
    @get:Rule(order = 0) val publisher = WindowLayoutInfoPublisherRule()
    @get:Rule(order = 1) val compose = createComposeRule()

    @Test fun typicalGamesShowEveryPlayerWithoutScrolling() {
        val app = fixtureApplication()
        val store = GameStore(app)
        store.saveSettings(AppSettings(seenOnboarding = true))
        fun fixture(count: Int): AppViewModel {
            val names = listOf("One", "Two", "Camille", "Alexandria Catherine")
            val players = names.take(count).mapIndexed { i, name ->
                Player(name = name, avatarIndex = i, orderIndex = i, bankedScore = 1300 + i * 100)
            }
            val actions = players.mapIndexed { i, p -> ActionLogEntry(playerId = p.id, kind = ActionKind.BANK,
                amount = p.bankedScore, timestamp = System.currentTimeMillis() - (count - i) * 65000L,
                orderIndex = i, roundNumber = 1, pendingTurnAtAction = p.bankedScore) }
            store.saveActiveGame(Game.create("Tablet visibility", 10000, HouseRules(), players)
                .copy(actions = actions, pendingTurnScore = 350))
            return AppViewModel(app)
        }
        var vm by mutableStateOf(fixture(2))
        publisher.overrideWindowLayoutInfo(WindowLayoutInfo(emptyList()))
        compose.setContent {
            FarkleTheme { Surface(Modifier.fillMaxSize(), color = Paper) { FarkleApp(vm) } }
        }
        fun assertWholeTable() {
            compose.waitForIdle()
            val viewport = compose.onNodeWithTag("scorebook-board").getUnclippedBoundsInRoot()
            vm.activeGame!!.orderedPlayers.forEach { player ->
                val node = compose.onNodeWithContentDescription("${player.name}, ${player.bankedScore} banked", substring = true)
                node.assertIsDisplayed()
                val row = node.getUnclippedBoundsInRoot()
                // assertIsDisplayed alone accepts a clipped sliver of a player card.
                assertTrue("${player.name} is clipped above the table", row.top >= viewport.top)
                assertTrue("${player.name} is clipped below the table", row.bottom <= viewport.bottom)
                assertTrue("${player.name} overflows the table width", row.left >= viewport.left && row.right <= viewport.right)
            }
            compose.onNodeWithTag("bank-turn").assertIsDisplayed()
            compose.onNodeWithTag("farkle-turn").assertIsDisplayed()
            compose.onNodeWithContentDescription("Add 350 points").assertIsDisplayed()
            compose.onNodeWithText("1,500").assertIsDisplayed()
        }
        try {
            for (count in 2..4) {
                if (count > 2) compose.runOnIdle { vm.stopHosting(); vm = fixture(count) }
                assertWholeTable()
                val label = InstrumentationRegistry.getArguments().getString("visualLabel")
                if (label != null) {
                    compose.mainClock.advanceTimeBy(1000); compose.waitForIdle()
                    android.os.SystemClock.sleep(400)
                    val folder = File(app.getExternalFilesDir(null), "tablet-visibility").apply { mkdirs() }
                    File(folder, "$label-$count.jpg").outputStream().use { out ->
                        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                }
            }
            compose.onNodeWithTag("bank-turn").performClick()
            compose.runOnIdle { assertEquals(1650, vm.activeGame!!.players[0].bankedScore) }
            assertWholeTable()
            compose.onNodeWithContentDescription("Undo last turn").performClick()
            compose.runOnIdle { assertEquals(1300, vm.activeGame!!.players[0].bankedScore) }
            assertWholeTable()
            compose.onNodeWithContentDescription("Redo last undo").performClick()
            assertWholeTable()
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }
}
