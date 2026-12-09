package com.qingcheng.app.domain

import java.time.LocalDate

enum class Sex(val storageValue: String, val label: String) {
    FEMALE("female", "女"),
    MALE("male", "男");

    companion object {
        fun fromStorage(value: String): Sex =
            entries.firstOrNull { it.storageValue == value } ?: FEMALE
    }
}

enum class MealType(val storageValue: String, val label: String) {
    BREAKFAST("breakfast", "早餐"),
    LUNCH("lunch", "午餐"),
    DINNER("dinner", "晚餐"),
    SNACK("snack", "加餐");

    companion object {
        fun fromStorage(value: String): MealType =
            entries.firstOrNull { it.storageValue == value } ?: SNACK
    }
}

enum class EnergyMode(val storageValue: String, val label: String) {
    AUTO_ADJUSTED("auto_adjusted", "自动 + 调整"),
    MANUAL_OVERRIDE("manual_override", "手动总消耗");

    companion object {
        fun fromStorage(value: String): EnergyMode =
            entries.firstOrNull { it.storageValue == value } ?: AUTO_ADJUSTED
    }
}

data class UserProfile(
    val sex: Sex,
    val birthYear: Int,
    val heightCm: Double,
    val targetWeightKg: Double,
    val weeklyLossKg: Double,
) {
    fun age(today: LocalDate = LocalDate.now()): Int = today.year - birthYear
}

data class WeightRecord(
    val date: LocalDate,
    val weightKg: Double,
)

data class InventoryItem(
    val id: String,
    val name: String,
    val amount: Double,
    val unit: String,
)

data class WeightProjectionPoint(
    val date: LocalDate,
    val weightKg: Double,
)

data class MealPlanIngredient(
    val name: String,
    val amount: Double,
    val unit: String,
)

data class MealPlanDish(
    val name: String,
    val portion: String,
    val calories: Int,
)

data class MealPlanOption(
    val id: String,
    val name: String,
    val description: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val dishes: List<MealPlanDish>,
    val ingredients: List<MealPlanIngredient>,
    val extras: List<String> = emptyList(),
    val assumptions: List<String> = emptyList(),
)

data class MealPlanRecommendation(
    val options: List<MealPlanOption>,
    val assumptions: List<String> = emptyList(),
)

data class MealItemEstimate(
    val name: String,
    val amountText: String,
    val estimatedGrams: Double?,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val confidence: Double,
)

data class MealIngredient(
    val name: String,
    val amount: Double,
    val unit: String,
    val grams: Double? = null,
)

data class MealEstimate(
    val items: List<MealItemEstimate>,
    val ingredients: List<MealIngredient> = emptyList(),
    val assumptions: List<String> = emptyList(),
    val needsClarification: Boolean = false,
    val question: String? = null,
) {
    val totalCalories: Int get() = items.sumOf { it.calories }
}

enum class ExerciseMetricType(
    val storageValue: String,
    val label: String,
    val unitLabel: String,
) {
    DURATION("duration", "时长", "分钟"),
    DISTANCE("distance", "距离", "公里"),
    COUNT("count", "个数", "个"),
    STEPS("steps", "步数", "步"),
    SETS("sets", "组数", "组");

    companion object {
        fun fromStorage(value: String): ExerciseMetricType =
            entries.firstOrNull { it.storageValue == value } ?: DURATION
    }
}

data class ExerciseMetrics(
    val durationMinutes: Int? = null,
    val distanceKm: Double? = null,
    val countValue: Int? = null,
    val stepsValue: Int? = null,
    val setsValue: Int? = null,
) {
    fun hasValue(type: ExerciseMetricType): Boolean = value(type) != null

    fun value(type: ExerciseMetricType): Double? = when (type) {
        ExerciseMetricType.DURATION -> durationMinutes?.toDouble()
        ExerciseMetricType.DISTANCE -> distanceKm
        ExerciseMetricType.COUNT -> countValue?.toDouble()
        ExerciseMetricType.STEPS -> stepsValue?.toDouble()
        ExerciseMetricType.SETS -> setsValue?.toDouble()
    }

    fun withValue(type: ExerciseMetricType, rawValue: String): ExerciseMetrics {
        val normalized = rawValue.trim().replace(',', '.')
        return when (type) {
            ExerciseMetricType.DURATION -> copy(
                durationMinutes = normalized.toDoubleOrNull()?.takeIf { it > 0 }?.toInt(),
            )

            ExerciseMetricType.DISTANCE -> copy(
                distanceKm = normalized.toDoubleOrNull()?.takeIf { it > 0 },
            )

            ExerciseMetricType.COUNT -> copy(
                countValue = normalized.toDoubleOrNull()?.takeIf { it > 0 }?.toInt(),
            )

            ExerciseMetricType.STEPS -> copy(
                stepsValue = normalized.toDoubleOrNull()?.takeIf { it > 0 }?.toInt(),
            )

            ExerciseMetricType.SETS -> copy(
                setsValue = normalized.toDoubleOrNull()?.takeIf { it > 0 }?.toInt(),
            )
        }
    }
}

data class ExerciseEstimate(
    val type: String,
    val metrics: ExerciseMetrics = ExerciseMetrics(),
    val preferredMetric: ExerciseMetricType? = null,
    val intensity: String,
    val estimatedCalories: Int,
    val assumptions: List<String> = emptyList(),
    val needsClarification: Boolean = false,
    val question: String? = null,
) {
    val minutes: Int? get() = metrics.durationMinutes
}

data class MealGroup(
    val id: String,
    val type: MealType,
    val rawText: String,
    val items: List<MealItemEstimate>,
    val ingredients: List<MealIngredient> = emptyList(),
) {
    val calories: Int get() = items.sumOf { it.calories }
    val hasIngredientDetails: Boolean get() = ingredients.isNotEmpty()
}

data class DietIngredientTotal(
    val name: String,
    val unit: String,
    val amount: Double,
    val grams: Double,
)

data class DietPreference(
    val summary: String,
    val updatedAt: Long,
    val manuallyEdited: Boolean,
)

data class HealthySubstitution(
    val original: String,
    val replacement: String,
    val reason: String,
)

data class DietInsight(
    val preferenceSummary: String,
    val substitutions: List<HealthySubstitution>,
    val assumptions: List<String> = emptyList(),
)

data class ExerciseRecord(
    val type: String,
    val metrics: ExerciseMetrics,
    val primaryMetric: ExerciseMetricType,
    val intensity: String,
    val calories: Int,
    val calculatedCalories: Int,
    val includedInSteps: Boolean,
) {
    val minutes: Int? get() = metrics.durationMinutes
}

data class EnergyBreakdown(
    val bmrKcal: Int,
    val stepKcal: Int,
    val exerciseKcal: Int,
    val autoTotalKcal: Int,
    val adjustmentKcal: Int,
    val manualOverrideKcal: Int?,
    val mode: EnergyMode,
) {
    val finalTotalKcal: Int
        get() = when (mode) {
            EnergyMode.AUTO_ADJUSTED -> autoTotalKcal + adjustmentKcal
            EnergyMode.MANUAL_OVERRIDE -> manualOverrideKcal ?: autoTotalKcal
        }
}

data class TrendDay(
    val date: LocalDate,
    val intakeKcal: Int,
    val expenditureKcal: Int,
    val steps: Int,
)
