package com.zhang.vocabapp.data.repository

import com.zhang.vocabapp.data.local.QuizResultDao
import com.zhang.vocabapp.data.local.QuizResultEntity
import com.zhang.vocabapp.data.local.WordDao
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.remote.DictionaryApi
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

/** Single source of truth for words and quiz results. ViewModels only talk to this. */
interface WordRepository {
    fun observeAllWords(): Flow<List<WordEntity>>
    fun observeMasteredCount(): Flow<Int>
    fun observeQuizResults(): Flow<List<QuizResultEntity>>

    suspend fun seedIfEmpty()
    suspend fun getStudyWords(maxLevel: Int, limit: Int): List<WordEntity>
    suspend fun getWrongOptions(word: String, count: Int): List<String>
    suspend fun recordAnswer(word: WordEntity, isCorrect: Boolean)
    suspend fun saveQuizResult(correctCount: Int, totalCount: Int)
    suspend fun resetAllProgress()
}

/**
 * Offline-first implementation: data is read from Room, and missing
 * definitions are fetched from the dictionary API and cached.
 */
class OfflineFirstWordRepository(
    private val wordDao: WordDao,
    private val quizResultDao: QuizResultDao,
    private val api: DictionaryApi
) : WordRepository {

    override fun observeAllWords() = wordDao.observeAllWords()

    override fun observeMasteredCount() = wordDao.observeMasteredCount()

    override fun observeQuizResults() = quizResultDao.observeAll()

    override suspend fun seedIfEmpty() {
        if (wordDao.countWords() == 0) {
            wordDao.insertAll(SeedWords.all)
        }
    }

    override suspend fun getStudyWords(maxLevel: Int, limit: Int): List<WordEntity> =
        wordDao.getWordsToStudy(maxLevel, limit).map { loadDetailsIfMissing(it) }

    override suspend fun getWrongOptions(word: String, count: Int): List<String> =
        wordDao.getOtherWords(word, count)

    override suspend fun recordAnswer(word: WordEntity, isCorrect: Boolean) {
        wordDao.update(word.withAnswer(isCorrect, System.currentTimeMillis()))
    }

    override suspend fun saveQuizResult(correctCount: Int, totalCount: Int) {
        quizResultDao.insert(
            QuizResultEntity(
                timestamp = System.currentTimeMillis(),
                correctCount = correctCount,
                totalCount = totalCount
            )
        )
    }

    override suspend fun resetAllProgress() {
        wordDao.resetProgress()
        quizResultDao.deleteAll()
    }

    /** Fetches the definition from the API only if we don't have it cached yet. */
    private suspend fun loadDetailsIfMissing(word: WordEntity): WordEntity {
        if (word.definition != null) return word
        return try {
            val entry = api.lookUp(word.word).firstOrNull() ?: return word
            val updated = word.withDictionaryEntry(entry)
            wordDao.update(updated)
            updated
        } catch (e: IOException) {
            word // No internet: keep the word without details
        } catch (e: HttpException) {
            word // Word not found or server error
        }
    }
}