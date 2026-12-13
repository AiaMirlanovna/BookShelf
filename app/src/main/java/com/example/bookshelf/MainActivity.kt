package com.example.bookshelf

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bookshelf.domain.ReadingStatus
import com.example.bookshelf.ui.navigation.BookShelfRoute
import com.example.bookshelf.ui.navigation.topLevelDestinations
import com.example.bookshelf.ui.screens.BookDetailsScreen
import com.example.bookshelf.ui.screens.BookShelfViewModel
import com.example.bookshelf.ui.screens.CatalogScreen
import com.example.bookshelf.ui.screens.SearchUiState
import com.example.bookshelf.ui.screens.SettingsScreen
import com.example.bookshelf.ui.screens.ShelfScreen
import com.example.bookshelf.ui.theme.BookShelfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as BookShelfApplication).container

        setContent {
            val viewModel: BookShelfViewModel = viewModel(
                factory = BookShelfViewModel.factory(appContainer.bookRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            BookShelfTheme(darkTheme = uiState.darkTheme) {
                BookShelfApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun BookShelfApp(viewModel: BookShelfViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = topLevelDestinations.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { dest ->
                        NavigationBarItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BookShelfRoute.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BookShelfRoute.Catalog.route) {
                CatalogScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = { viewModel.searchBooks() },
                    onSaveBook = viewModel::saveBook,
                    onOpenDetails = { book ->
                        navController.navigate(BookShelfRoute.Details.createRoute(book.id))
                    }
                )
            }

            composable(BookShelfRoute.Shelf.route) {
                ShelfScreen(
                    books = uiState.savedBooks,
                    onOpenDetails = { book ->
                        navController.navigate(BookShelfRoute.Details.createRoute(book.id))
                    },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onRemoveBook = viewModel::removeBook
                )
            }

            composable(BookShelfRoute.Settings.route) {
                SettingsScreen(
                    darkTheme = uiState.darkTheme,
                    savedCount = uiState.savedBooks.size,
                    finishedCount = uiState.savedBooks.count { it.status == ReadingStatus.FINISHED },
                    onToggleDarkTheme = viewModel::setDarkTheme
                )
            }

            composable(
                route = BookShelfRoute.Details.route,
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { entry ->
                val rawId = entry.arguments?.getString("bookId").orEmpty()
                val bookId = Uri.decode(rawId)
                val fromSearch = (uiState.searchState as? SearchUiState.Success)
                    ?.books
                    ?.find { it.id == bookId }
                val book = uiState.savedBooks.find { it.id == bookId } ?: fromSearch
                val bookNotes = uiState.notes.filter { it.bookId == bookId }

                BookDetailsScreen(
                    book = book,
                    notes = bookNotes,
                    onBack = { navController.popBackStack() },
                    onUpdateStatus = viewModel::updateStatus,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddNote = viewModel::addNote
                )
            }
        }
    }
}