package com.zhang.vocabapp.data.repository

import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.remote.DictionaryEntryDto

/** A word counts as "mastered" after this many correct answers. */
const val MASTERY_THRESHOLD = 3

/** Copies phonetic, part of speech, definition and example from the API result into the word. */
fun WordEntity.withDictionaryEntry(entry: DictionaryEntryDto): WordEntity {
    val phoneticText = entry.phonetic
        ?: entry.phonetics?.firstOrNull { !it.text.isNullOrBlank() }?.text

    val firstMeaning = entry.meanings?.firstOrNull { !it.definitions.isNullOrEmpty() }

    val firstExample = entry.meanings.orEmpty()
        .flatMap { it.definitions.orEmpty() }
        .firstOrNull { !it.example.isNullOrBlank() }
        ?.example

    return copy(
        phonetic = phoneticText,
        partOfSpeech = firstMeaning?.partOfSpeech,
        definition = firstMeaning?.definitions?.firstOrNull()?.definition,
        example = firstExample
    )
}

/** Returns an updated word after the learner answers a quiz question about it. */
fun WordEntity.withAnswer(isCorrect: Boolean, now: Long): WordEntity {
    val newCorrect = if (isCorrect) timesCorrect + 1 else timesCorrect
    val newWrong = if (isCorrect) timesWrong else timesWrong + 1
    return copy(
        timesCorrect = newCorrect,
        timesWrong = newWrong,
        isMastered = newCorrect >= MASTERY_THRESHOLD,
        lastReviewed = now
    )
}