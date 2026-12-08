@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedRecipesScreenViewModelTest {
    private val bookmarkRepository = BookmarkRepositoryImpl(FakeBookmarkDataSource())

    @BeforeEach
    fun setUp() {
        // Repository의 delay(1초)를 advanceUntilIdle()로 넘기려고 StandardTestDispatcher 사용
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        bookmarkRepository: BookmarkRepository = this.bookmarkRepository,
    ) = SavedRecipesScreenViewModel(
        getSavedRecipesUseCase = GetSavedRecipesUseCase(bookmarkRepository),
        toggleBookmarkUseCase = ToggleBookmarkUseCase(bookmarkRepository, RecipeRepositoryImpl(FakeRecipeDataSource())),
    )

    // ViewModel을 만들고 로딩이 끝날 때까지 시간을 넘김
    private fun TestScope.loadedViewModel(
        bookmarkRepository: BookmarkRepository = this@SavedRecipesScreenViewModelTest.bookmarkRepository,
    ): SavedRecipesScreenViewModel {
        val viewModel = createViewModel(bookmarkRepository)
        advanceUntilIdle()
        return viewModel
    }

    // event는 SharedFlow라 emit 전에 미리 구독해둬야 받을 수 있음
    // backgroundScope: 테스트가 끝나면 자동으로 수집 취소
    private fun TestScope.collectEvents(
        viewModel: SavedRecipesScreenViewModel,
    ): List<SavedRecipesEvent> {
        val events = mutableListOf<SavedRecipesEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.event.toList(events)
        }
        return events
    }

    private fun SavedRecipesScreenViewModel.success() =
        state.value.result as SavedRecipesResult.Success

    @Test
    fun `생성 직후에는 Loading 상태다`() = runTest {
        val viewModel = createViewModel()

        assertThat(viewModel.state.value.result).isEqualTo(SavedRecipesResult.Loading)
    }

    @Test
    fun `생성되면 북마크한 레시피 3개를 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(1L, 3L, 5L)
    }

    @Test
    fun `첫 번째 레시피 이름이 맞다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.success().recipes.first().name)
            .isEqualTo("Traditional spare ribs baked")
    }

    @Test
    fun `북마크를 누르면 목록은 그대로고 북마크만 해제된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(SavedRecipesAction.BookmarkClick(target.id))
        advanceUntilIdle()

        assertThat(viewModel.success().recipes).hasSize(3)
        assertThat(viewModel.state.value.unbookmarkedIds).containsExactly(target.id)
    }

    @Test
    fun `북마크를 누르면 Repository에서도 해제된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(SavedRecipesAction.BookmarkClick(target.id))
        advanceUntilIdle()

        val ids = (bookmarkRepository.getBookmarkIds() as Result.Success).value
        assertThat(ids).doesNotContain(target.id)
    }

    @Test
    fun `북마크를 두 번 누르면 다시 활성화된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(SavedRecipesAction.BookmarkClick(target.id))
        advanceUntilIdle()
        viewModel.onAction(SavedRecipesAction.BookmarkClick(target.id))
        advanceUntilIdle()

        assertThat(viewModel.state.value.unbookmarkedIds).isEmpty()
        val ids = (bookmarkRepository.getBookmarkIds() as Result.Success).value
        assertThat(ids).contains(target.id)
    }

    @Test
    fun `레시피를 누르면 상세 이동 이벤트가 발생한다`() = runTest {
        val viewModel = loadedViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(SavedRecipesAction.RecipeClick(3L))
        advanceUntilIdle()

        assertThat(events).containsExactly(SavedRecipesEvent.NavigateToRecipeDetail(3L))
    }

    @Test
    fun `북마크 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = BookmarkRepositoryImpl(
            FakeBookmarkDataSource(statusCode = StatusCode.InternalServerError)
        )
        val viewModel = loadedViewModel(bookmarkRepository = errorRepository)

        assertThat(viewModel.state.value.result).isEqualTo(SavedRecipesResult.Error("서버 문제"))
    }

    @Test
    fun `레시피 정보 조회가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = BookmarkRepositoryImpl(
            FakeBookmarkDataSource(
                recipeDataSource = FakeRecipeDataSource(statusCode = StatusCode.InternalServerError),
            )
        )
        val viewModel = loadedViewModel(bookmarkRepository = errorRepository)

        assertThat(viewModel.state.value.result).isEqualTo(SavedRecipesResult.Error("서버 문제"))
    }
}
