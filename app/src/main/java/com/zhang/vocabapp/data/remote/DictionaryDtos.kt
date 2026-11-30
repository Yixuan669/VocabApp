package com.zhang.vocabapp.data.remote

/**
 * Data classes that match the JSON returned by the Free Dictionary API.
 * Fields are nullable because the API does not always include every field.
 */
data class DictionaryEntryDto(
    val word: String,
    val phonetic: String?,
    val phonetics: List<PhoneticDto>?,
    val meanings: List<MeaningDto>?
)

data class PhoneticDto(
    val text: String?,
    val audio: String?
)

data class MeaningDto(
    val partOfSpeech: String?,
    val definitions: List<DefinitionDto>?
)

data class DefinitionDto(
    val definition: String?,
    val example: String?
)