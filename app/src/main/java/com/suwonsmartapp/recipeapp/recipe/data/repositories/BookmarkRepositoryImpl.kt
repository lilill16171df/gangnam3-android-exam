package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toDto
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class BookmarkRepositoryImpl(
    private val dataSource: BookmarkDataSource,
) : BookmarkRepository {
    override suspend fun getBookmarkedRecipes(
        category: String?,
    ): Result<List<Recipe>, NetworkError> = safeCall(
        request = {
            delay(1.seconds)
            dataSource.getBookmarkedRecipes(category = category)
        },
        transform = { body -> body.recipes.map { it.toModel() } },
    )

    override suspend fun getBookmarkIds(): Result<Set<Long>, NetworkError> = safeCall(
        request = { dataSource.getBookmarkIds() },
        transform = { body -> body.toSet() },
    )

    override suspend fun addBookmark(recipe: Recipe): Result<Unit, NetworkError> = safeCall(
        request = { dataSource.addBookmark(recipe.toDto()) },
        transform = {},
    )

    override suspend fun removeBookmark(recipeId: Long): Result<Unit, NetworkError> = safeCall(
        request = { dataSource.removeBookmark(recipeId) },
        transform = {},
    )
}
