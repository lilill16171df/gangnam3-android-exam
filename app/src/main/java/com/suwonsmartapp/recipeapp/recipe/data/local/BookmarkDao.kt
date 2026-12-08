package com.suwonsmartapp.recipeapp.recipe.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// saved_recipes 테이블에 접근하는 함수 모음 (SQL은 Room이 만들어줌)
@Dao
interface BookmarkDao {
    @Query("SELECT * FROM saved_recipes")
    suspend fun getSavedRecipes(): List<SavedRecipeEntity>

    // COLLATE NOCASE: 대소문자 구분 없이 비교 (chinese == Chinese)
    @Query("SELECT * FROM saved_recipes WHERE category = :category COLLATE NOCASE")
    suspend fun getSavedRecipesByCategory(category: String): List<SavedRecipeEntity>

    @Query("SELECT id FROM saved_recipes")
    suspend fun getSavedRecipeIds(): List<Long>

    // 같은 id가 이미 있으면 새 정보로 덮어씀 (중복 저장 안 됨)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: SavedRecipeEntity)

    @Query("DELETE FROM saved_recipes WHERE id = :recipeId")
    suspend fun delete(recipeId: Long)
}
