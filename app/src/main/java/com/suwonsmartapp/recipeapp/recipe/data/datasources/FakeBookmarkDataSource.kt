package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipesResponseDto

class FakeBookmarkDataSource(
    private val statusCode: StatusCode = StatusCode.Ok,
    // 레시피 정보는 레시피 Fake에서 가져옴 (북마크 id만 따로 관리)
    private val recipeDataSource: RecipeDataSource = FakeRecipeDataSource(),
    // 서버에 저장된 북마크 id (추가/삭제하면 바뀜)
    initialBookmarkIds: Set<Long> = setOf(1L, 3L, 5L),
) : BookmarkDataSource {
    private val bookmarkIds = initialBookmarkIds.toMutableSet()

    override suspend fun getBookmarkedRecipes(
        category: String?,
    ): Response<RecipesResponseDto> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }

        val response = recipeDataSource.getRecipes(category = category)
        val body = response.body ?: return response

        // 북마크 해제된 레시피는 빼고 내려주는 것처럼 흉내
        val bookmarkedRecipes = body.recipes.filter { recipe ->
            recipe.id != null && recipe.id in bookmarkIds
        }

        return Response(
            statusCode = statusCode,
            body = body.copy(recipes = bookmarkedRecipes),
        )
    }

    override suspend fun getBookmarkIds(): Response<List<Long>> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        return Response(statusCode = statusCode, body = bookmarkIds.toList())
    }

    override suspend fun addBookmark(recipe: RecipeDto): Response<Unit> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        // Fake는 id만 기억 (레시피 정보는 recipeDataSource에서 찾음)
        recipe.id?.let { bookmarkIds += it }
        return Response(statusCode = statusCode, body = Unit)
    }

    override suspend fun removeBookmark(recipeId: Long): Response<Unit> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        bookmarkIds -= recipeId
        return Response(statusCode = statusCode, body = Unit)
    }
}
