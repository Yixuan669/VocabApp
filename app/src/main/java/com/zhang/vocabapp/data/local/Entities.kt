package com.zhang.vocabapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A vocabulary word the learner can study.
 * Definition, phonetic and example are fetched from the dictionary API and cached here.
 */
@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val word: String,
    val level: Int,                     // 1 = easy, 2 = medium, 3 = hard
    val phonetic: String? = null,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val example: String? = null,
    val timesCorrect: Int = 0,
    val timesWrong: Int = 0,
    val isMastered: Boolean = false,
    val lastReviewed: Long? = null
)

/** One finished quiz session, used by the statistics screen. */
@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val correctCount: Int,
    val totalCount: Int
)