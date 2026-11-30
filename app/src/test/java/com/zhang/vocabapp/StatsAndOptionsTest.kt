package com.zhang.vocabapp

import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.ui.stats.calculateStats
import com.zhang.vocabapp.ui.study.buildOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsAndOptionsTest {

    private val words = listOf(
        WordEntity(word = "apple", level = 1, timesCorrect = 3, timesWrong = 1, isMastered = true, lastReviewed = 1L),
        WordEntity(word = "river", level = 1, timesCorrect = 1, timesWrong = 3, lastReviewed = 1L),
        WordEntity(word = "house", level = 1)
    )

    @Test
    fun calculateStats_noData_returnsZeros() {
        val stats = calculateStats(emptyList(), emptyList())
        assertEquals(0, stats.totalWords)
        assertEquals(0, stats.accuracyPercent)
        assertEquals(0, stats.quizzesTaken)
        assertTrue(stats.hardestWords.isEmpty())
    }

    @Test
    fun calculateStats_countsMasteredLearningAndAccuracy() {
        val stats = calculateStats(words, emptyList())
        assertEquals(3, stats.totalWords)
        assertEquals(1, stats.masteredCount)
        assertEquals(1, stats.learningCount)
        assertEquals(50, stats.accuracyPercent) // 4 correct out of 8 answers
    }

    @Test
    fun calculateStats_hardestWordsAreSortedByMistakes() {
        val stats = calculateStats(words, emptyList())
        assertEquals(listOf("river", "apple"), stats.hardestWords.map { it.word })
    }

    @Test
    fun buildOptions_containsCorrectAnswerWithoutDuplicates() {
        val options = buildOptions("apple", listOf("river", "river", "apple", "house", "ocean"))
        assertEquals(4, options.size)
        assertTrue("apple" in options)
        assertEquals(options.size, options.toSet().size)
    }
}