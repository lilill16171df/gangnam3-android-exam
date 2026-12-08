@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ToggleBookmarkUseCaseTest {
    private val repository = BookmarkRepositoryImpl(
        FakeBookmarkDataSource(initialBookmarkIds = setOf(1L, 3L)),
    )
    private val recipeRepository = RecipeRepositoryImpl(FakeRecipeDataSource())
    private val useCase = ToggleBookmarkUseCase(repository, recipeRepository)

    private suspend fun bookmarkIds() = (repository.getBookmarkIds() as Result.Success).value

    @Test
    fun `즐겨찾기된 레시피면 해제하고 false를 돌려준다`() = runTest {
        val result = useCase(1L)

        assertThat(result).isEqualTo(Result.Success(false))
        assertThat(bookmarkIds()).containsExactlyInAnyOrder(3L)
    }

    @Test
    fun `즐겨찾기 안 된 레시피면 추가하고 true를 돌려준다`() = runTest {
        val result = useCase(2L)

        assertThat(result).isEqualTo(Result.Success(true))
        assertThat(bookmarkIds()).containsExactlyInAnyOrder(1L, 2L, 3L)
    }

    @Test
    fun `두 번 토글하면 원래대로 돌아온다`() = runTest {
        useCase(1L)
        useCase(1L)

        assertThat(bookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }

    @Test
    fun `즐겨찾기 조회가 실패하면 에러를 돌려준다`() = runTest {
        val errorUseCase = ToggleBookmarkUseCase(
            BookmarkRepositoryImpl(FakeBookmarkDataSource(statusCode = StatusCode.InternalServerError)),
            recipeRepository,
        )

        assertThat(errorUseCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `없는 레시피를 추가하면 NULL_DATA_ERR를 돌려주고 저장하지 않는다`() = runTest {
        assertThat(useCase(999L)).isEqualTo(Result.Error(NetworkError.NULL_DATA_ERR))
        assertThat(bookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려주고 저장하지 않는다`() = runTest {
        val errorUseCase = ToggleBookmarkUseCase(
            repository,
            RecipeRepositoryImpl(FakeRecipeDataSource(statusCode = StatusCode.InternalServerError)),
        )

        assertThat(errorUseCase(2L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
        assertThat(bookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }
}
