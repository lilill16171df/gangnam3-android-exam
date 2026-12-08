package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import org.koin.dsl.module

// staging flavor 전용 즐겨찾기 모듈 (src/staging 소스셋)
// Room 대신 메모리에만 저장하는 Fake 사용 (앱을 끄면 초기화됨)
val bookmarkModule = module {
    single<BookmarkDataSource> { FakeBookmarkDataSource() }
}
