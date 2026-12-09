package com.feltandbone.farkle.ui.screens

import com.feltandbone.farkle.model.HouseRules

internal data class ScoreCombo(val id: String, val label: String, val points: Int, val groups: List<List<Int>>, val caption: String? = null) {
    val dice: Int get() = groups.sumOf { it.size }
}

internal fun scoreSections(rules: HouseRules): List<Pair<String, List<ScoreCombo>>> = listOf(
    "Singles" to listOf(
        ScoreCombo("single-1", "Single one", 100, listOf(listOf(1))),
        ScoreCombo("single-5", "Single five", 50, listOf(listOf(5))),
    ),
    "Three matching" to (1..6).map { face -> ScoreCombo("three-$face", "Three ${face}s", if (face == 1) 300 else face * 100, listOf(List(3) { face })) },
    "Four / five / six matching" to (4..6).map { count -> ScoreCombo("matching-$count", "$count matching dice", (count - 3) * 1000, listOf(List(count) { 4 }), "Any matching face") },
    "Special combinations" to buildList {
        if (rules.straight) add(ScoreCombo("straight", "Straight 1–6", 1500, listOf((1..6).toList()), "Straight 1–6"))
        if (rules.threePair) add(ScoreCombo("pairs", "Three pairs", 1500, listOf(listOf(2,2), listOf(4,4), listOf(6,6)), "Three pairs"))
        if (rules.twoTriples) add(ScoreCombo("triples", "Two triplets", 2500, listOf(listOf(3,3,3), listOf(5,5,5)), "Two triplets"))
        if (rules.fourOfAKindWithPair) add(ScoreCombo("four-pair", "Four and a pair", 1500, listOf(listOf(4,4,4,4), listOf(6,6)), "Four and a pair"))
    },
)
