package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.datasources.FakeAuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.repositories.AuthRepositoryImpl
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.profile.data.datasources.FakeUserDataSource
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.profile.data.repositories.UserRepositoryImpl
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    // Fake는 생성자 기본값(statusCode, json)을 써야 해서 직접 생성
    // singleOf는 기본값을 무시하고 모든 파라미터를 get()으로 찾으려다 크래시남
    single<RecipeDataSource> { FakeRecipeDataSource() }
    // BookmarkDataSource는 flavor마다 다름 (prod는 Room) -> 각 소스셋의 BookmarkModule.kt 참고
    single<IngredientDataSource> { FakeIngredientDataSource() }
    single<ProcedureDataSource> { FakeProcedureDataSource() }
    single<UserDataSource> { FakeUserDataSource() }
    // 개발 중: 아무것도 안 쳐도 Sign In 버튼만 누르면 통과
    single<AuthDataSource> { FakeAuthDataSource(skipValidation = true) }

    // bind 인터페이스 이름으로도 찾을 수 있게 해줌
    singleOf(::RecipeRepositoryImpl) bind RecipeRepository::class
    singleOf(::BookmarkRepositoryImpl) bind BookmarkRepository::class
    singleOf(::IngredientRepositoryImpl) bind IngredientRepository::class
    singleOf(::ProcedureRepositoryImpl) bind ProcedureRepository::class
    singleOf(::UserRepositoryImpl) bind UserRepository::class
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
}
