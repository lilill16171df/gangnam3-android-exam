package com.suwonsmartapp.recipeapp.recipe.data.local

import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto

// DTO -> DB에 넣을 Entity
fun RecipeDto.toEntity(): SavedRecipeEntity = SavedRecipeEntity(
    id = id ?: 0L,
    category = category.orEmpty(),
    name = name.orEmpty(),
    image = image.orEmpty(),
    chef = chef.orEmpty(),
    time = time.orEmpty(),
    rating = rating ?: 0.0,
    ingredients = ingredients,
    reviewCount = reviewCount ?: 0,
    serve = serve ?: 0,
    chefImage = chefImage.orEmpty(),
    chefLocation = chefLocation.orEmpty(),
)

// DB Entity -> DTO (BookmarkDataSource가 DTO로 돌려줘야 해서)
fun SavedRecipeEntity.toDto(): RecipeDto = RecipeDto(
    id = id,
    category = category,
    name = name,
    image = image,
    chef = chef,
    time = time,
    rating = rating,
    ingredients = ingredients,
    reviewCount = reviewCount,
    serve = serve,
    chefImage = chefImage,
    chefLocation = chefLocation,
)
