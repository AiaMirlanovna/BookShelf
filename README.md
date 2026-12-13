# BookShelf

Reading diary and book catalog Android application built with **Kotlin** and **Jetpack Compose**.

## Features
- **Book Catalog & Search:** Search books via the Open Library API with loading, empty, error, and success states.
- **Personal Shelf:** Save books, filter by reading status (`Хочу прочитать`, `Читаю`, `Прочитано`) or favorites, and remove books.
- **Book Details & Notes:** View book info and cover, update reading status, rate books (1–5), and save reading notes.
- **Settings & Reminders:** Toggle dark/light theme persisted in Preferences DataStore and trigger a background reading reminder via `WorkManager`.

## Architecture & Tech Stack
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **State & Architecture:** MVVM + Repository pattern, `StateFlow`
- **Networking & Images:** Retrofit + `kotlinx.serialization`, Coil
- **Local Persistence:** Preferences DataStore (`bookshelf_prefs`)
- **Background Work:** `WorkManager` (`ReadingReminderWorker`)
- **Dependency Injection:** Manual `AppContainer` initialized in `BookShelfApplication` (chosen to avoid Hilt/KSP plugin incompatibility with AGP 9.4.1 while keeping dependencies explicit and easy to maintain)

## Testing
Unit tests are located in `app/src/test/java/com/example/bookshelf/BookModelsTest.kt` and can be run via `./gradlew test`.