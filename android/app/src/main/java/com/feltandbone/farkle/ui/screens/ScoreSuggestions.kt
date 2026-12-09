package com.feltandbone.farkle.ui.screens

// MARK: - Combo suggestion (parity with iOS ScoreboardView.comboSuggestion)

private data class Hand(val name: String, val plural: String, val value: Int)

private val comboHands = listOf(
    Hand("six-of-a-kind", "six-of-a-kinds", 3000),
    Hand("two triplets", "double triplets", 2500),
    Hand("five-of-a-kind", "five-of-a-kinds", 2000),
    Hand("a straight", "straights", 1500),
    Hand("three pairs", "three-pair rolls", 1500),
    Hand("four-of-a-kind", "four-of-a-kinds", 1000),
    Hand("three 6s", "triple 6s", 600),
    Hand("three 5s", "triple 5s", 500),
    Hand("three 4s", "triple 4s", 400),
    Hand("three 3s", "triple 3s", 300),
    Hand("three 1s", "triple 1s", 300),
    Hand("three 2s", "triple 2s", 200),
)

/** Deterministic, tongue-in-cheek "just roll X" suggestion seeded by player id. */
internal fun comboSuggestion(needed: Int, seed: String): String {
    val h = seed.hashCode()
    val shuffled = comboHands.shuffled(java.util.Random(h.toLong())).toMutableList()
    var remaining = needed
    val picks = LinkedHashMap<String, Int>()
    while (remaining > 0 && shuffled.isNotEmpty() && picks.size < 4) {
        val idx = shuffled.indexOfFirst { it.value <= remaining }
        if (idx >= 0) {
            val hand = shuffled[idx]
            picks[hand.name] = (picks[hand.name] ?: 0) + 1
            remaining -= hand.value
        } else {
            shuffled.removeAt(0)
        }
    }
    if (remaining > 0) {
        val ones = (remaining + 99) / 100
        picks[if (ones == 1) "a lucky 1" else "$ones lucky 1s"] = 1
    }
    val parts = picks.map { (name, count) ->
        if (count == 1) name else "$count ${comboHands.firstOrNull { it.name == name }?.plural ?: name}"
    }
    val combo = if (parts.size == 1) parts[0] else parts.dropLast(1).joinToString(", ") + ", and " + parts.last()
    val prefixes = listOf("Just roll ", "All you need is ", "Easy — just roll ", "No big deal, just ", "Simple — ")
    val suffixes = listOf(" Easy!", " No sweat.", " Simple.", " What could go wrong?", " Totally doable.", " You got this.")
    val prefix = prefixes[Math.floorMod(h, prefixes.size)]
    val suffix = suffixes[Math.floorMod(h / 7, suffixes.size)]
    return "$prefix$combo.$suffix"
}
