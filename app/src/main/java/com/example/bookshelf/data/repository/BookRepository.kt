package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.LocalBookStorage
import com.example.bookshelf.data.remote.OpenLibraryApi
import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.BookNote
import com.example.bookshelf.domain.ReadingStatus
import kotlinx.coroutines.flow.Flow

class BookRepository(
    private val api: OpenLibraryApi,
    private val localStorage: LocalBookStorage
) {
    val savedBooks: Flow<List<Book>> = localStorage.savedBooksFlow
    val notes: Flow<List<BookNote>> = localStorage.notesFlow
    val darkTheme: Flow<Boolean> = localStorage.darkThemeFlow

    suspend fun searchBooks(query: String): Result<List<Book>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return Result.success(emptyList())

        return runCatching {
            val response = api.searchBooks(query = trimmed)
            response.docs.mapIndexed { index, doc ->
                val rawId = doc.key.ifBlank { "${trimmed}_${doc.title}_$index" }
                Book(
                    id = rawId,
                    title = doc.title.ifBlank { "Без названия" },
                    author = doc.authorName?.firstOrNull()?.ifBlank { "Неизвестный автор" }
                        ?: "Неизвестный автор",
                    firstPublishYear = doc.firstPublishYear,
                    coverId = doc.coverId
                )
            }
        }
    }

    suspend fun saveBook(book: Book) {
        localStorage.upsertBook(book)
    }

    suspend fun updateStatus(book: Book, status: ReadingStatus) {
        localStorage.upsertBook(book.copy(status = status))
    }

    suspend fun toggleFavorite(book: Book) {
        localStorage.upsertBook(book.copy(isFavorite = !book.isFavorite))
    }

    suspend fun removeBook(bookId: String) {
        localStorage.removeBook(bookId)
    }

    suspend fun addNote(bookId: String, text: String, rating: Int) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        localStorage.addNote(
            BookNote(
                bookId = bookId,
                text = cleanText,
                rating = rating.coerceIn(1, 5)
            )
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        localStorage.setDarkTheme(enabled)
    }
}