package com.suwonsmartapp.recipeapp.recipe.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// 앱의 Room DB (테이블이 늘어나면 entities에 추가하고 version을 올림)
@Database(
    entities = [SavedRecipeEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(RecipeConverters::class)
abstract class RecipeDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
}
