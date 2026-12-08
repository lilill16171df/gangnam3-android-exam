package com.suwonsmartapp.recipeapp.recipe.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RoomBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.local.RecipeDatabase
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

// 통합 테스트: Room(in-memory DB) -> RoomBookmarkDataSource -> BookmarkRepositoryImpl -> UseCase
// - prod에서 쓰는 Room 코드를 실제로 연결해서 확인 (가짜 없이)
// - in-memory DB는 파일을 안 만들고 메모리에만 있어서 테스트마다 새로 시작하고, 끝나면 사라짐
// - androidTestStaging 폴더라 staging 빌드에서만 실행됨
// 실행: ./gradlew connectedStagingDebugAndroidTest (에뮬레이터/기기 필요, API 26 이상)
// JUnit5라서 @RunWith 없이 @Test만 붙이면 됨 (android-junit 플러그인이 실행해줌)
class BookmarkRoomIntegrationTest {
    private lateinit var database: RecipeDatabase
    private lateinit var bookmarkRepository: BookmarkRepositoryImpl
    private val recipeRepository = RecipeRepositoryImpl(FakeRecipeDataSource())
    private lateinit var getSavedRecipes: GetSavedRecipesUseCase
    private lateinit var toggleBookmark: ToggleBookmarkUseCase

    @BeforeEach
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RecipeDatabase::class.java,
        ).build()

        bookmarkRepository = BookmarkRepositoryImpl(RoomBookmarkDataSource(database.bookmarkDao()))
        getSavedRecipes = GetSavedRecipesUseCase(bookmarkRepository)
        toggleBookmark = ToggleBookmarkUseCase(bookmarkRepository, recipeRepository)
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    private suspend fun savedIds() = (getSavedRecipes() as Result.Success).value.map { it.id }

    private suspend fun recipe(id: Long) =
        (recipeRepository.getRecipes() as Result.Success).value.first { it.id == id }

    @Test
    fun 처음에는_저장된_레시피가_없다() = runTest {
        assertEquals(emptyList<Long>(), savedIds())
    }

    @Test
    fun 즐겨찾기하면_저장된_레시피에_나온다() = runTest {
        val result = toggleBookmark(1L)

        assertEquals(Result.Success(true), result)
        assertEquals(listOf(1L), savedIds())
    }

    @Test
    fun 여러_개를_즐겨찾기하면_모두_저장된다() = runTest {
        toggleBookmark(1L)
        toggleBookmark(3L)
        toggleBookmark(5L)

        assertEquals(listOf(1L, 3L, 5L), savedIds())
    }

    @Test
    fun 저장된_레시피는_원본과_내용이_같다() = runTest {
        toggleBookmark(1L)

        val saved = (getSavedRecipes() as Result.Success).value.single()

        // 이름, 셰프, 재료 목록까지 전부 같아야 함 (재료는 TypeConverter로 저장됨)
        assertEquals(recipe(1L), saved)
    }

    @Test
    fun 같은_레시피를_두_번_저장해도_하나만_남는다() = runTest {
        bookmarkRepository.addBookmark(recipe(1L))
        bookmarkRepository.addBookmark(recipe(1L))

        assertEquals(listOf(1L), savedIds())
    }

    @Test
    fun 즐겨찾기를_해제하면_저장된_레시피에서_빠진다() = runTest {
        toggleBookmark(1L)
        toggleBookmark(3L)

        val result = toggleBookmark(1L)

        assertEquals(Result.Success(false), result)
        assertEquals(listOf(3L), savedIds())
    }

    @Test
    fun 두_번_토글하면_원래대로_돌아온다() = runTest {
        toggleBookmark(2L)
        toggleBookmark(2L)

        assertEquals(emptyList<Long>(), savedIds())
    }

    @Test
    fun 없는_레시피를_즐겨찾기하면_에러가_나고_저장되지_않는다() = runTest {
        val result = toggleBookmark(999L)

        assertEquals(Result.Error(NetworkError.NULL_DATA_ERR), result)
        assertEquals(emptyList<Long>(), savedIds())
    }

    @Test
    fun 카테고리로_저장된_레시피를_걸러서_가져온다() = runTest {
        toggleBookmark(1L) // Indian
        toggleBookmark(3L) // Chinese

        // 대소문자가 달라도 찾아짐
        val result = bookmarkRepository.getBookmarkedRecipes(category = "chinese")

        assertEquals(listOf(3L), (result as Result.Success).value.map { it.id })
    }
}
