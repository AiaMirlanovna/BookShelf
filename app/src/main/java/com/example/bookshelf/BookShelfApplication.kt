package com.example.bookshelf

import android.app.Application
import com.example.bookshelf.di.AppContainer

class BookShelfApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}