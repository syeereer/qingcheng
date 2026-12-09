package com.qingcheng.app.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.ColumnInfo

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val sex: String,
    val birthYear: Int,
    val heightCm: Double,
    val targetWeightKg: Double,
    val weeklyLossKg: Double,
)

@Entity(
    tableName = "weight_entries",
    indices = [Index(value = ["epochDay"], unique = true)],
)
data class WeightEntryEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val weightKg: Double,
    val createdAt: Long,
)

@Entity(
    tableName = "meal_entries",
    indices = [Index("epochDay")],
)
data class MealEntryEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val mealType: String,
    val rawText: String,
    val createdAt: Long,
)

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity = MealEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mealId")],
)
data class MealItemEntity(
    @PrimaryKey val id: String,
    val mealId: String,
    val name: String,
    val amountText: String,
    val estimatedGrams: Double?,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val confidence: Double,
)

@Entity(
    tableName = "meal_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = MealEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mealId")],
)
data class MealIngredientEntity(
    @PrimaryKey val id: String,
    val mealId: String,
    val name: String,
    val amount: Double,
    val unit: String,
    val grams: Double?,
    val sortOrder: Int,
)

data class MealWithItems(
    @Embedded val meal: MealEntryEntity,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val items: List<MealItemEntity>,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val ingredients: List<MealIngredientEntity>,
) {
    val totalCalories: Int get() = items.sumOf { it.calories }
}

@Entity(tableName = "diet_preference")
data class DietPreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val summary: String,
    val updatedAt: Long,
    val manuallyEdited: Boolean,
)

@Entity(
    tableName = "exercise_entries",
    indices = [Index("epochDay")],
)
data class ExerciseEntryEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val rawText: String,
    val type: String,
    val minutes: Int?,
    val distanceKm: Double? = null,
    val countValue: Int? = null,
    val stepsValue: Int? = null,
    val setsValue: Int? = null,
    @ColumnInfo(defaultValue = "DURATION") val primaryMetric: String = "DURATION",
    @ColumnInfo(defaultValue = "0") val calculatedCalories: Int = 0,
    val intensity: String,
    val activeCalories: Int,
    val includedInSteps: Boolean,
    val source: String,
    val createdAt: Long,
)

@Entity(tableName = "health_daily")
data class HealthDailyEntity(
    @PrimaryKey val epochDay: Long,
    val importedSteps: Int,
    val stepOverride: Int?,
    val syncedAt: Long,
) {
    val effectiveSteps: Int get() = stepOverride ?: importedSteps
}

@Entity(tableName = "daily_energy_settings")
data class DailyEnergySettingsEntity(
    @PrimaryKey val epochDay: Long,
    val mode: String,
    val adjustmentKcal: Int,
    val manualOverrideKcal: Int?,
    val updatedAt: Long,
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amount: Double,
    val unit: String,
    val updatedAt: Long,
)
