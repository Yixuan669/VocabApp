package com.zhang.vocabapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Database queries for vocabulary words. */
@Dao
interface WordDao {

    @Query("SELECT * FROM words ORDER BY word")
    fun observeAllWords(): Flow<List<WordEntity>>

    /** Picks random words that are not mastered yet, up to the chosen difficulty. */
    @Query(
        "SELECT * FROM words WHERE level <= :maxLevel AND isMastered = 0 " +
                "ORDER BY RANDOM() LIMIT :limit"
    )
    suspend fun getWordsToStudy(maxLevel: Int, limit: Int): List<WordEntity>

    /** Random other words, used as wrong answers in the quiz. */
    @Query("SELECT word FROM words WHERE word != :word ORDER BY RANDOM() LIMIT :count")
    suspend fun getOtherWords(word: String, count: Int): List<String>

    @Query("SELECT * FROM words WHERE word = :word")
    suspend fun getWord(word: String): WordEntity?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query("SELECT COUNT(*) FROM words WHERE isMastered = 1")
    fun observeMasteredCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>)

    @Update
    suspend fun update(word: WordEntity)

    /** Clears learning progress but keeps the word list. */
    @Query("UPDATE words SET timesCorrect = 0, timesWrong = 0, isMastered = 0, lastReviewed = NULL")
    suspend fun resetProgress()
}

/** Database queries for quiz results. */
@Dao
interface QuizResultDao {

    @Insert
    suspend fun insert(result: QuizResultEntity)

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<QuizResultEntity>>

    @Query("DELETE FROM quiz_results")
    suspend fun deleteAll()
}