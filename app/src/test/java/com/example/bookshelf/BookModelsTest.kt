package com.example.bookshelf

import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BookModelsTest {

    @Test
    fun coverUrl_buildsExpectedUrlWhenCoverIdPresent() {
        val book = Book(
            id = "/works/OL1W",
            title = "Test Book",
            author = "Author",
            coverId = 12345
        )
        assertEquals("https://covers.openlibrary.org/b/id/12345-M.jpg", book.coverUrl)
    }

    @Test
    fun coverUrl_isNullWhenCoverIdMissing() {
        val book = Book(
            id = "/works/OL2W",
            title = "No Cover",
            author = "Author",
            coverId = null
        )
        assertNull(book.coverUrl)
    }

    @Test
    fun statusUpdate_preservesBookFields() {
        val original = Book(
            id = "/works/OL3W",
            title = "Dune",
            author = "Frank Herbert",
            status = ReadingStatus.WANT_TO_READ
        )
        val updated = original.copy(status = ReadingStatus.FINISHED, isFavorite = true)
        assertEquals(ReadingStatus.FINISHED, updated.status)
        assertEquals(true, updated.isFavorite)
        assertEquals("Frank Herbert", updated.author)
    }

    @Test
    fun book_hasExpectedDefaults() {
        val book = Book(
            id = "/works/OL4W",
            title = "1984",
            author = "George Orwell"
        )
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
        assertFalse(book.isFavorite)
    }

    @Test
    fun readingStatus_containsExpectedEntries() {
        val statuses = ReadingStatus.entries
        assertEquals(true, statuses.contains(ReadingStatus.WANT_TO_READ))
        assertEquals(true, statuses.contains(ReadingStatus.FINISHED))
    }
}