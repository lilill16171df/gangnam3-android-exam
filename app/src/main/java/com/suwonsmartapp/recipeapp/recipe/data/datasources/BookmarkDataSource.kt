package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipesResponseDto

interface BookmarkDataSource {
    // 서버 쿼리 예: /bookmarks?category=Chinese → 북마크한 레시피만 내려줌
    // category가 null이면 전체
    suspend fun getBookmarkedRecipes(
        category: String? = null,
    ): Response<RecipesResponseDto>

    // GET /bookmarks/ids → 북마크한 레시피 id 목록
    suspend fun getBookmarkIds(): Response<List<Long>>

    // POST /bookmarks (body: 레시피)
    suspend fun addBookmark(recipe: RecipeDto): Response<Unit>

    // DELETE /bookmarks/{recipeId}
    suspend fun removeBookmark(recipeId: Long): Response<Unit>
}
