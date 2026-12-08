package com.suwonsmartapp.recipeapp.core.di

import androidx.room.Room
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RoomBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.local.RecipeDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// prod flavor 전용 즐겨찾기 모듈 (src/prod 소스셋)
// Room DB 파일(recipe.db)에 저장 -> 앱을 꺼도 즐겨찾기가 남아있음
val bookmarkModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            RecipeDatabase::class.java,
            "recipe.db",
        ).build()
    }
    single { get<RecipeDatabase>().bookmarkDao() }
    single<BookmarkDataSource> { RoomBookmarkDataSource(bookmarkDao = get()) }
}
