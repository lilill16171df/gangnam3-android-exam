package com.suwonsmartapp.recipeapp.recipe.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeIngredientDto

// saved_recipes 테이블의 한 줄 = 즐겨찾기한 레시피 하나 (레시피 정보 전체를 저장)
@Entity(tableName = "saved_recipes")
data class SavedRecipeEntity(
    @PrimaryKey val id: Long,
    val category: String,
    val name: String,
    val image: String,
    val chef: String,
    val time: String,
    val rating: Double,
    // 리스트는 DB 칸에 바로 못 넣어서 RecipeConverters가 JSON 문자열로 바꿔서 저장
    val ingredients: List<RecipeIngredientDto>,
    val reviewCount: Int,
    val serve: Int,
    val chefImage: String,
    val chefLocation: String,
)
