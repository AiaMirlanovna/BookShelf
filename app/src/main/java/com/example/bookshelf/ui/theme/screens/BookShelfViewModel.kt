package com.example.bookshelf.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.repository.BookRepository
import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.BookNote
import com.example.bookshelf.domain.ReadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: String) : SearchUiState
    data class Success(val books: List<Book>) : SearchUiState
}

data class BookShelfUiState(
    val searchQuery: String = "",
    val searchState: SearchUiState = SearchUiState.Idle,
    val savedBooks: List<Book> = emptyList(),
    val notes: List<BookNote> = emptyList(),
    val darkTheme: Boolean = false
)

class BookShelfViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)

    val uiState: StateFlow<BookShelfUiState> = combine(
        searchQuery,
        searchState,
        repository.savedBooks,
        repository.notes,
        repository.darkTheme
    ) { query, search, saved, notes, dark ->
        BookShelfUiState(
            searchQuery = query,
            searchState = search,
            savedBooks = saved,
            notes = notes,
            darkTheme = dark
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookShelfUiState()
    )

    fun onQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun searchBooks(query: String = searchQuery.value) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            searchState.value = SearchUiState.Idle
            return
        }
        viewModelScope.launch {
            searchState.value = SearchUiState.Loading
            val result = repository.searchBooks(clean)
            searchState.value = result.fold(
                onSuccess = { list ->
                    if (list.isEmpty()) SearchUiState.Empty
                    else SearchUiState.Success(list)
                },
                onFailure = { err ->
                    SearchUiState.Error(
                        err.localizedMessage ?: "Не удалось загрузить книги. Проверь интернет."
                    )
                }
            )
        }
    }

    fun saveBook(book: Book) {
        viewModelScope.launch {
            repository.saveBook(book)
        }
    }

    fun updateStatus(book: Book, status: ReadingStatus) {
        viewModelScope.launch {
            repository.updateStatus(book, status)
        }
    }

    fun toggleFavorite(book: Book) {
        viewModelScope.launch {
            repository.toggleFavorite(book)
        }
    }

    fun removeBook(bookId: String) {
        viewModelScope.launch {
            repository.removeBook(bookId)
        }
    }

    fun addNote(bookId: String, text: String, rating: Int) {
        viewModelScope.launch {
            repository.addNote(bookId, text, rating)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(enabled)
        }
    }

    companion object {
        fun factory(repository: BookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BookShelfViewModel(repository) as T
                }
            }
    }
}