package com.example.bookshelf.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.BookNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bookshelf_prefs"
)

@Serializable
private data class SavedStateDto(
    val books: List<Book> = emptyList(),
    val notes: List<BookNote> = emptyList()
)

class LocalBookStorage(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val SAVED_STATE = stringPreferencesKey("saved_state_json")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val darkThemeFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[Keys.DARK_THEME] ?: false }

    val savedBooksFlow: Flow<List<Book>> = context.dataStore.data
        .map { prefs -> decodeState(prefs[Keys.SAVED_STATE]).books }

    val notesFlow: Flow<List<BookNote>> = context.dataStore.data
        .map { prefs -> decodeState(prefs[Keys.SAVED_STATE]).notes }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun upsertBook(book: Book) {
        context.dataStore.edit { prefs ->
            val current = decodeState(prefs[Keys.SAVED_STATE])
            val updatedBooks = current.books.filterNot { it.id == book.id } + book
            prefs[Keys.SAVED_STATE] = json.encodeToString(current.copy(books = updatedBooks))
        }
    }

    suspend fun removeBook(bookId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeState(prefs[Keys.SAVED_STATE])
            val updatedBooks = current.books.filterNot { it.id == bookId }
            val updatedNotes = current.notes.filterNot { it.bookId == bookId }
            prefs[Keys.SAVED_STATE] = json.encodeToString(
                SavedStateDto(books = updatedBooks, notes = updatedNotes)
            )
        }
    }

    suspend fun addNote(note: BookNote) {
        context.dataStore.edit { prefs ->
            val current = decodeState(prefs[Keys.SAVED_STATE])
            val nextId = if (note.id == 0L) {
                (current.notes.maxOfOrNull { it.id } ?: 0L) + 1L
            } else {
                note.id
            }
            val newNote = note.copy(id = nextId)
            prefs[Keys.SAVED_STATE] = json.encodeToString(
                current.copy(notes = current.notes + newNote)
            )
        }
    }

    private fun decodeState(raw: String?): SavedStateDto {
        if (raw.isNullOrBlank()) return SavedStateDto()
        return runCatching { json.decodeFromString<SavedStateDto>(raw) }
            .getOrDefault(SavedStateDto())
    }
}