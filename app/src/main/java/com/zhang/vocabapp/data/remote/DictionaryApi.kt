package com.zhang.vocabapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/** Retrofit service for https://dictionaryapi.dev (free, no API key needed). */
interface DictionaryApi {

    /** Looks up an English word and returns its phonetics, meanings and examples. */
    @GET("api/v2/entries/en/{word}")
    suspend fun lookUp(@Path("word") word: String): List<DictionaryEntryDto>

    companion object {
        private const val BASE_URL = "https://api.dictionaryapi.dev/"

        fun create(): DictionaryApi =
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DictionaryApi::class.java)
    }
}