package com.example.bookshelf

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.ReadingStatus
import com.example.bookshelf.ui.screens.ShelfScreen
import com.example.bookshelf.ui.theme.BookShelfTheme
import org.junit.Rule
import org.junit.Test

class ShelfScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun shelfScreen_showsEmptyState_whenNoBooks() {
        composeTestRule.setContent {
            BookShelfTheme {
                ShelfScreen(
                    books = emptyList(),
                    onOpenDetails = {},
                    onToggleFavorite = {},
                    onRemoveBook = {}
                )
            }
        }

        composeTestRule.onNodeWithText("На полке пока пусто").assertIsDisplayed()
    }

    @Test
    fun shelfScreen_showsSavedBookTitle() {
        val sampleBook = Book(
            id = "/works/OL1W",
            title = "Kotlin in Action",
            author = "Dmitry Jemerov",
            coverId = null,
            status = ReadingStatus.READING,
            isFavorite = true
        )

        composeTestRule.setContent {
            BookShelfTheme {
                ShelfScreen(
                    books = listOf(sampleBook),
                    onOpenDetails = {},
                    onToggleFavorite = {},
                    onRemoveBook = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Kotlin in Action").assertIsDisplayed()
    }

    @Test
    fun shelfScreen_showsFilterChips() {
        composeTestRule.setContent {
            BookShelfTheme {
                ShelfScreen(
                    books = emptyList(),
                    onOpenDetails = {},
                    onToggleFavorite = {},
                    onRemoveBook = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Все").assertIsDisplayed()
        composeTestRule.onNodeWithText("Избранное").assertIsDisplayed()
    }
}