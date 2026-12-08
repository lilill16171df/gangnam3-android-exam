package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import org.koin.dsl.module

// dev flavor 전용 즐겨찾기 모듈 (src/dev 소스셋)
// Room 대신 메모리에만 저장하는 Fake 사용 (앱을 끄면 초기화됨)
val bookmarkModule = module {
    // 저장 화면 스크롤 테스트용: 레시피 1~10 전부 즐겨찾기
    single<BookmarkDataSource> { FakeBookmarkDataSource(initialBookmarkIds = (1L..10L).toSet()) }
}
