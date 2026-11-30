package com.zhang.vocabapp.data.repository

import com.zhang.vocabapp.data.local.WordEntity

/**
 * Starter word list bundled with the app, grouped by difficulty.
 * Definitions are filled in later from the dictionary API.
 */
object SeedWords {

    private val easy = listOf(
        "apple", "house", "happy", "river", "friend", "garden", "music",
        "window", "travel", "simple", "bright", "quiet", "family", "dream", "ocean"
    )

    private val medium = listOf(
        "curious", "journey", "ancient", "balance", "courage", "gentle", "harvest",
        "observe", "predict", "reliable", "efficient", "genuine", "flexible",
        "essential", "temporary"
    )

    private val hard = listOf(
        "ambiguous", "meticulous", "resilient", "eloquent", "pragmatic", "ubiquitous",
        "ephemeral", "benevolent", "candid", "diligent", "scrutinize", "tenacious",
        "inevitable", "profound", "coherent"
    )

    val all: List<WordEntity> =
        easy.map { WordEntity(word = it, level = 1) } +
                medium.map { WordEntity(word = it, level = 2) } +
                hard.map { WordEntity(word = it, level = 3) }
}