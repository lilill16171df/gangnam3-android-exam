package com.suwonsmartapp.recipeapp.recipe.domain.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe

interface BookmarkRepository {
    // 북마크한 레시피 목록 (category를 안 넘기면 전체)
    suspend fun getBookmarkedRecipes(
        category: String? = null,
    ): Result<List<Recipe>, NetworkError>

    // 북마크한 레시피 id 목록
    suspend fun getBookmarkIds(): Result<Set<Long>, NetworkError>

    // 레시피를 통째로 저장
    suspend fun addBookmark(recipe: Recipe): Result<Unit, NetworkError>

    suspend fun removeBookmark(recipeId: Long): Result<Unit, NetworkError>
}
