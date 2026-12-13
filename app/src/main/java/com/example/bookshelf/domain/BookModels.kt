package com.example.bookshelf.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ReadingStatus(val label: String) {
    WANT_TO_READ("Хочу прочитать"),
    READING("Читаю"),
    FINISHED("Прочитано")
}

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val firstPublishYear: Int? = null,
    val coverId: Int? = null,
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val isFavorite: Boolean = false
) {
    val coverUrl: String?
        get() = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
}

@Serializable
data class BookNote(
    val id: Long = 0L,
    val bookId: String,
    val text: String,
    val rating: Int = 5
)