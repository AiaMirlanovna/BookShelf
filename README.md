# BookShelf

Читательский дневник и каталог книг на Android (`Kotlin + Jetpack Compose`). Позволяет искать книги через Open Library API, сохранять их на полку, менять статус чтения и отмечать избранное, вести заметки и оценки, переключать светлую/тёмную тему и получать напоминания о чтении.

## Выбранный трек и стек
* **Трек:** Kotlin + Jetpack Compose (Material 3, Navigation Compose).
* **Почему выбран:** современный декларативный UI на Compose, единый язык Kotlin во всём проекте и удобная работа с реактивным состоянием (`StateFlow`, `Flow`).
* **Архитектура:** MVVM + Repository с ручным DI-контейнером (`AppContainer`), `Preferences DataStore`, `Coil` для загрузки обложек и `WorkManager` (`ReadingReminderWorker`).

## Используемый API
* **Open Library Search API** (`https://openlibrary.org/search.json`) — поиск книг по запросу и получение метаданных (название, автор, год издания, идентификатор обложки для `covers.openlibrary.org`).

## Скриншоты

| Светлая тема | Тёмная тема |
| :---: | :---: |
| ![Light Mode](screenshots/light_mode.png) | ![Dark Mode](screenshots/dark_mode.png) |

## Как запустить проект
1. Клонируй репозиторий:
   ```bash
   git clone [https://github.com/AiaMirlanovna/BookShelf.git](https://github.com/AiaMirlanovna/BookShelf.git)