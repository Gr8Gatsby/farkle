# Farkle — TestFlight 1.1.0

The Apple release candidate is version **1.1.0**, build **5**, for iPhone and iPad running iOS/iPadOS 17 or later. Install it using the TestFlight invitation supplied by the developer. TestFlight builds expire 90 days after upload.

## Core game

- Start a game with 2–8 players. Try a custom 1,000-point target for a short test.
- Add quick scores, including 350, and enter a custom amount through Other. The default first bank must reach 500.
- Open the visual Scoring Dice guide, select combinations, and add their points.
- Bank and Farkle. Verify the pending amount clears and the next player takes over.
- Undo a bank or Farkle: the previous player and pending points return. Redo restores the undone state until a new scoring operation.
- Correct a recent bank while the current player has points pending. Their pending amount must remain intact.
- Reorder players, then Undo. The player whose turn was undone must become active.
- Reach the target, finish the other players' final turns, and check the winner and complete standings. The final-round trigger wins a tie at the highest score.
- Share the win through the system share sheet. Try Rematch.
- Close and reopen the app during a game. Saved scores and pending points should remain.

## iPad and accessibility

- Check portrait and landscape. Larger standings, scoring reference, and scoring controls should remain readable and reachable.
- Try a narrow window and larger text. Numeric amounts, including the dedicated 350 button, must stay intact.
- Settings → Privacy Policy should open without a network connection.

## Nearby viewers — requires two devices

- Keep a host game open and tap Invite viewers to see its room code. On the other device, choose Watch nearby and select the room or enter the code.
- Confirm scores update as the host adds points, banks, and finishes the game.
- Optionally choose a seat and attach a photo through the system Photos or Contacts picker. Confirm the host and viewers see it.
- Leave and rejoin. Background and return to the host or viewer, and check reconnection.
- Swipe away the Join sheet without joining; normal screen sleep should resume.
- Decline Local Network permission and verify local scorekeeping still works.

## Report an issue

Use TestFlight → Send Beta Feedback, or the project's support page. Include the device and OS version, steps to reproduce, expected and actual behavior, and a screenshot where useful. Avoid sharing private player information in public reports.

## Verification limits

Simulator and native fixture tests cover scoring, corrections, persistence, join-session cancellation, layout, and animation. They do not establish physical-device Wi-Fi/Bluetooth behavior. No new live two-device check is claimed for this release preparation.
