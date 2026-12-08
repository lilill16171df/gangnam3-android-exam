package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository

// 즐겨찾기돼 있으면 해제, 아니면 레시피를 찾아서 통째로 저장
// 성공하면 바뀐 뒤의 즐겨찾기 여부를 돌려줌
class ToggleBookmarkUseCase(
    private val bookmarkRepository: BookmarkRepository,
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<Boolean, NetworkError> {
        val bookmarkIds = when (val result = bookmarkRepository.getBookmarkIds()) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        // 이미 즐겨찾기돼 있으면 해제
        if (recipeId in bookmarkIds) {
            return when (val result = bookmarkRepository.removeBookmark(recipeId)) {
                is Result.Success -> Result.Success(false)
                is Result.Error -> result
            }
        }

        // 저장할 레시피 정보를 찾아옴 (없으면 NULL_DATA_ERR)
        val recipe = when (val result = recipeRepository.getRecipes()) {
            is Result.Success -> result.value.find { it.id == recipeId }
                ?: return Result.Error(NetworkError.NULL_DATA_ERR)

            is Result.Error -> return result
        }

        return when (val result = bookmarkRepository.addBookmark(recipe)) {
            is Result.Success -> Result.Success(true)
            is Result.Error -> result
        }
    }
}
