package com.example.bookshelf.di

import android.content.Context
import com.example.bookshelf.data.local.LocalBookStorage
import com.example.bookshelf.data.remote.OpenLibraryApi
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val api: OpenLibraryApi = retrofit.create(OpenLibraryApi::class.java)

    private val localStorage: LocalBookStorage = LocalBookStorage(context.applicationContext)

    val bookRepository: BookRepository = BookRepository(
        api = api,
        localStorage = localStorage
    )
}