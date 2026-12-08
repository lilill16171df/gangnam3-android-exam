package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.local.BookmarkDao
import com.suwonsmartapp.recipeapp.recipe.data.local.toDto
import com.suwonsmartapp.recipeapp.recipe.data.local.toEntity
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipesResponseDto

// 즐겨찾기한 레시피를 통째로 Room(기기 안 DB)에 저장 -> 앱을 꺼도 남아있음
// BookmarkDataSource를 그대로 구현해서 Repository는 Fake든 Room이든 똑같이 씀
class RoomBookmarkDataSource(
    private val bookmarkDao: BookmarkDao,
) : BookmarkDataSource {
    override suspend fun getBookmarkedRecipes(
        category: String?,
    ): Response<RecipesResponseDto> {
        val savedRecipes = if (category == null) {
            bookmarkDao.getSavedRecipes()
        } else {
            bookmarkDao.getSavedRecipesByCategory(category)
        }

        return Response(
            statusCode = StatusCode.Ok,
            body = RecipesResponseDto(recipes = savedRecipes.map { it.toDto() }),
        )
    }

    override suspend fun getBookmarkIds(): Response<List<Long>> {
        return Response(statusCode = StatusCode.Ok, body = bookmarkDao.getSavedRecipeIds())
    }

    override suspend fun addBookmark(recipe: RecipeDto): Response<Unit> {
        bookmarkDao.insert(recipe.toEntity())
        return Response(statusCode = StatusCode.Ok, body = Unit)
    }

    override suspend fun removeBookmark(recipeId: Long): Response<Unit> {
        bookmarkDao.delete(recipeId)
        return Response(statusCode = StatusCode.Ok, body = Unit)
    }
}
