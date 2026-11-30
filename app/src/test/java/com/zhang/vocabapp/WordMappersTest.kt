package com.zhang.vocabapp

import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.remote.DefinitionDto
import com.zhang.vocabapp.data.remote.DictionaryEntryDto
import com.zhang.vocabapp.data.remote.MeaningDto
import com.zhang.vocabapp.data.remote.PhoneticDto
import com.zhang.vocabapp.data.repository.MASTERY_THRESHOLD
import com.zhang.vocabapp.data.repository.withAnswer
import com.zhang.vocabapp.data.repository.withDictionaryEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordMappersTest {

    private val word = WordEntity(word = "apple", level = 1)

    @Test
    fun withAnswer_correct_increasesCorrectCount() {
        val updated = word.withAnswer(isCorrect = true, now = 100L)
        assertEquals(1, updated.timesCorrect)
        assertEquals(0, updated.timesWrong)
        assertEquals(100L, updated.lastReviewed)
        assertFalse(updated.isMastered)
    }

    @Test
    fun withAnswer_wrong_increasesWrongCount() {
        val updated = word.withAnswer(isCorrect = false, now = 100L)
        assertEquals(0, updated.timesCorrect)
        assertEquals(1, updated.timesWrong)
    }

    @Test
    fun withAnswer_reachingThreshold_marksWordAsMastered() {
        val almostMastered = word.copy(timesCorrect = MASTERY_THRESHOLD - 1)
        assertTrue(almostMastered.withAnswer(isCorrect = true, now = 0L).isMastered)
    }

    @Test
    fun withDictionaryEntry_copiesDefinitionAndFirstAvailableExample() {
        val entry = DictionaryEntryDto(
            word = "apple",
            phonetic = "/ˈæp.əl/",
            phonetics = null,
            meanings = listOf(
                MeaningDto(
                    partOfSpeech = "noun",
                    definitions = listOf(
                        DefinitionDto(definition = "A round fruit.", example = null),
                        DefinitionDto(definition = "Another meaning.", example = "An apple a day.")
                    )
                )
            )
        )

        val updated = word.withDictionaryEntry(entry)

        assertEquals("/ˈæp.əl/", updated.phonetic)
        assertEquals("noun", updated.partOfSpeech)
        assertEquals("A round fruit.", updated.definition)
        assertEquals("An apple a day.", updated.example)
    }

    @Test
    fun withDictionaryEntry_usesPhoneticsListWhenPhoneticIsMissing() {
        val entry = DictionaryEntryDto(
            word = "apple",
            phonetic = null,
            phonetics = listOf(PhoneticDto(text = null, audio = "a.mp3"), PhoneticDto(text = "/test/", audio = null)),
            meanings = emptyList()
        )

        val updated = word.withDictionaryEntry(entry)

        assertEquals("/test/", updated.phonetic)
        assertNull(updated.definition)
    }
}