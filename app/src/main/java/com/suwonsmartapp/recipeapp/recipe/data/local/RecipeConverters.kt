package com.suwonsmartapp.recipeapp.recipe.data.local

import androidx.room.TypeConverter
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeIngredientDto
import kotlinx.serialization.json.Json

// Room은 String, Int 같은 기본 타입만 저장할 수 있음
// 재료 리스트 <-> JSON 문자열로 바꿔주는 변환기
class RecipeConverters {
    @TypeConverter
    fun ingredientsToJson(ingredients: List<RecipeIngredientDto>): String =
        Json.encodeToString(ingredients)

    @TypeConverter
    fun jsonToIngredients(json: String): List<RecipeIngredientDto> =
        Json.decodeFromString(json)
}
