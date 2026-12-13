package com.example.bookshelf.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class SearchResponse(
    val docs: List<BookDocDto> = emptyList()
)

@Serializable
data class BookDocDto(
    val key: String = "",
    val title: String = "Без названия",
    @SerialName("author_name")
    val authorName: List<String>? = null,
    @SerialName("first_publish_year")
    val firstPublishYear: Int? = null,
    @SerialName("cover_i")
    val coverId: Int? = null
)

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): SearchResponse
}