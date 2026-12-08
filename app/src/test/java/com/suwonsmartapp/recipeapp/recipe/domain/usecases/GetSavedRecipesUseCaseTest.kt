@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GetSavedRecipesUseCaseTest {
    @Test
    fun `즐겨찾기한 레시피만 돌려준다`() = runTest {
        val useCase = GetSavedRecipesUseCase(
            BookmarkRepositoryImpl(FakeBookmarkDataSource(initialBookmarkIds = setOf(2L, 4L))),
        )

        val result = useCase() as Result.Success

        assertThat(result.value.map { it.id }).containsExactly(2L, 4L)
    }

    @Test
    fun `즐겨찾기가 없으면 빈 목록이다`() = runTest {
        val useCase = GetSavedRecipesUseCase(
            BookmarkRepositoryImpl(FakeBookmarkDataSource(initialBookmarkIds = emptySet())),
        )

        val result = useCase() as Result.Success

        assertThat(result.value).isEmpty()
    }

    @Test
    fun `즐겨찾기 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = GetSavedRecipesUseCase(
            BookmarkRepositoryImpl(FakeBookmarkDataSource(statusCode = StatusCode.InternalServerError)),
        )

        assertThat(useCase()).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `레시피 정보 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = GetSavedRecipesUseCase(
            BookmarkRepositoryImpl(
                FakeBookmarkDataSource(
                    recipeDataSource = FakeRecipeDataSource(statusCode = StatusCode.NotFound),
                ),
            ),
        )

        assertThat(useCase()).isEqualTo(Result.Error(NetworkError.CLIENT_ERR))
    }
}
