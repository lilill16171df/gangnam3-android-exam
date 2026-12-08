package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.core.di.bookmarkModule
import com.suwonsmartapp.recipeapp.core.di.networkModule
import com.suwonsmartapp.recipeapp.core.di.repositoryModule
import com.suwonsmartapp.recipeapp.core.di.useCaseModule
import com.suwonsmartapp.recipeapp.core.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)
            modules(networkModule, bookmarkModule, repositoryModule, useCaseModule, viewModelModule)
        }
    }
}
