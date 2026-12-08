package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository

// 즐겨찾기한 레시피 목록 (prod에서는 Room에 저장된 레시피를 그대로 가져옴)
class GetSavedRecipesUseCase(
    private val bookmarkRepository: BookmarkRepository,
) {
    suspend operator fun invoke(): Result<List<Recipe>, NetworkError> =
        bookmarkRepository.getBookmarkedRecipes()
}
