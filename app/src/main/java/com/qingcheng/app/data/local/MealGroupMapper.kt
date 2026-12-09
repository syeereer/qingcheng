package com.qingcheng.app.data.local

import com.qingcheng.app.domain.MealGroup
import com.qingcheng.app.domain.MealIngredient
import com.qingcheng.app.domain.MealItemEstimate
import com.qingcheng.app.domain.MealType

object MealGroupMapper {
    fun toDomain(meal: MealWithItems): MealGroup = MealGroup(
        id = meal.meal.id,
        type = MealType.fromStorage(meal.meal.mealType),
        rawText = meal.meal.rawText,
        items = meal.items.map {
            MealItemEstimate(
                name = it.name,
                amountText = it.amountText,
                estimatedGrams = it.estimatedGrams,
                calories = it.calories,
                proteinGrams = it.proteinGrams,
                carbsGrams = it.carbsGrams,
                fatGrams = it.fatGrams,
                confidence = it.confidence,
            )
        },
        ingredients = meal.ingredients.sortedBy { it.sortOrder }.map {
            MealIngredient(
                name = it.name,
                amount = it.amount,
                unit = it.unit,
                grams = it.grams,
            )
        },
    )
}
