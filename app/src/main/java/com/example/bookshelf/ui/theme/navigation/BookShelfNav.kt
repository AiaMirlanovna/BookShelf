package com.example.bookshelf.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BookShelfRoute(val route: String) {
    data object Catalog : BookShelfRoute("catalog")
    data object Shelf : BookShelfRoute("shelf")
    data object Settings : BookShelfRoute("settings")
    data object Details : BookShelfRoute("details/{bookId}") {
        fun createRoute(bookId: String): String = "details/${Uri.encode(bookId)}"
    }
}

data class TopDest(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopDest(BookShelfRoute.Catalog.route, "Каталог", Icons.Default.Search),
    TopDest(BookShelfRoute.Shelf.route, "Полка", Icons.Default.AutoStories),
    TopDest(BookShelfRoute.Settings.route, "Настройки", Icons.Default.Settings)
)