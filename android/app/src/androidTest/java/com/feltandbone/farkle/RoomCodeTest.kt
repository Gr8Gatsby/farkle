package com.feltandbone.farkle

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.theme.FarkleTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RoomCodeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun roomCodeConnectsOnlyToADiscoveredRoomAndShowsMissingRoomFeedback() {
        var connected: String? = null
        val host = com.feltandbone.farkle.net.DiscoveredHost("Farkle-2468","2468")
        var hosts by mutableStateOf(emptyList<com.feltandbone.farkle.net.DiscoveredHost>())
        compose.setContent {
            FarkleTheme { com.feltandbone.farkle.ui.screens.DiscoveryList(hosts, {}) { connected = it } }
        }
        compose.onNodeWithText("Room code").performTextReplacement("2468")
        compose.onNodeWithText("Join", substring = false).performClick()
        compose.onNodeWithText("Room not found yet. Keep both devices on the same Wi-Fi.").assertIsDisplayed()
        compose.runOnIdle { assertNull(connected) }
        compose.runOnIdle { hosts = listOf(host) }
        compose.onNodeWithText("Join", substring = false).performClick()
        compose.onNodeWithText("Room not found yet. Keep both devices on the same Wi-Fi.").assertDoesNotExist()
        compose.runOnIdle { assertEquals("2468",connected); connected = null }
        compose.onNodeWithText("Room code").performTextReplacement("٢٤٦٨")
        compose.onNodeWithText("Join", substring = false).performClick()
        compose.runOnIdle { assertEquals("2468",connected) }
    }

}
