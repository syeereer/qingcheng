package com.qingcheng.app.data

import androidx.room.withTransaction
import com.qingcheng.app.data.local.DailyEnergySettingsEntity
import com.qingcheng.app.data.local.DietPreferenceEntity
import com.qingcheng.app.data.local.ExerciseEntryEntity
import com.qingcheng.app.data.local.HealthDailyEntity
import com.qingcheng.app.data.local.InventoryItemEntity
import com.qingcheng.app.data.local.MealEntryEntity
import com.qingcheng.app.data.local.MealGroupMapper
import com.qingcheng.app.data.local.MealIngredientEntity
import com.qingcheng.app.data.local.MealItemEntity
import com.qingcheng.app.data.local.MealWithItems
import com.qingcheng.app.data.local.ProfileEntity
import com.qingcheng.app.data.local.QingChengDatabase
import com.qingcheng.app.data.local.WeightEntryEntity
import com.qingcheng.app.domain.EnergyMode
import com.qingcheng.app.domain.ExerciseRecord
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.InventoryItem
import com.qingcheng.app.domain.DietPreference
import com.qingcheng.app.domain.MealEstimate
import com.qingcheng.app.domain.MealGroup
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.domain.UserProfile
import com.qingcheng.app.domain.WeightRecord
import java.time.LocalDate
import java.util.UUID

class QingChengRepository(
    private val database: QingChengDatabase,
) {
    suspend fun getProfile(): UserProfile? = database.profileDao().get()?.toDomain()

    suspend fun saveProfile(profile: UserProfile, currentWeightKg: Double, epochDay: Long) {
        database.withTransaction {
            database.profileDao().upsert(profile.toEntity())
            database.weightDao().upsert(
                WeightEntryEntity(
                    id = UUID.randomUUID().toString(),
                    epochDay = epochDay,
                    weightKg = currentWeightKg,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun getWeights(): List<WeightRecord> =
        database.weightDao().getAll().map { WeightRecord(LocalDate.ofEpochDay(it.epochDay), it.weightKg) }

    suspend fun getLatestWeight(): WeightRecord? =
        database.weightDao().getLatest()?.let {
            WeightRecord(LocalDate.ofEpochDay(it.epochDay), it.weightKg)
        }

    suspend fun saveWeight(date: LocalDate, weightKg: Double) {
        database.weightDao().upsert(
            WeightEntryEntity(
                id = UUID.randomUUID().toString(),
                epochDay = date.toEpochDay(),
                weightKg = weightKg,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getMeals(date: LocalDate): List<MealGroup> =
        database.mealDao().getForDay(date.toEpochDay()).map(MealGroupMapper::toDomain)

    suspend fun getMeals(from: LocalDate, to: LocalDate): List<MealGroupWithDate> =
        database.mealDao().getBetween(from.toEpochDay(), to.toEpochDay()).map {
            MealGroupWithDate(LocalDate.ofEpochDay(it.meal.epochDay), MealGroupMapper.toDomain(it))
        }

    suspend fun saveMeal(
        date: LocalDate,
        mealType: MealType,
        rawText: String,
        estimate: MealEstimate,
    ) {
        insertMeal(
            mealId = UUID.randomUUID().toString(),
            date = date,
            mealType = mealType,
            rawText = rawText,
            estimate = estimate,
        )
    }

    suspend fun replaceMeal(
        mealId: String,
        date: LocalDate,
        mealType: MealType,
        rawText: String,
        estimate: MealEstimate,
    ) {
        database.withTransaction {
            database.mealDao().deleteMeal(mealId)
            insertMeal(mealId, date, mealType, rawText, estimate)
        }
    }

    private suspend fun insertMeal(
        mealId: String,
        date: LocalDate,
        mealType: MealType,
        rawText: String,
        estimate: MealEstimate,
    ) {
        val now = System.currentTimeMillis()
        database.mealDao().insertWithItems(
            MealEntryEntity(
                id = mealId,
                epochDay = date.toEpochDay(),
                mealType = mealType.storageValue,
                rawText = rawText,
                createdAt = now,
            ),
            estimate.items.map { item ->
                MealItemEntity(
                    id = UUID.randomUUID().toString(),
                    mealId = mealId,
                    name = item.name,
                    amountText = item.amountText,
                    estimatedGrams = item.estimatedGrams,
                    calories = item.calories,
                    proteinGrams = item.proteinGrams,
                    carbsGrams = item.carbsGrams,
                    fatGrams = item.fatGrams,
                    confidence = item.confidence,
                )
            },
            estimate.ingredients.mapIndexed { index, ingredient ->
                MealIngredientEntity(
                    id = UUID.randomUUID().toString(),
                    mealId = mealId,
                    name = ingredient.name.trim(),
                    amount = ingredient.amount,
                    unit = ingredient.unit.trim(),
                    grams = ingredient.grams,
                    sortOrder = index,
                )
            },
        )
    }

    suspend fun getExercises(date: LocalDate): List<ExerciseRecord> =
        database.exerciseDao().getForDay(date.toEpochDay()).map { it.toDomain() }

    suspend fun getExercises(from: LocalDate, to: LocalDate): List<ExerciseWithDate> =
        database.exerciseDao().getBetween(from.toEpochDay(), to.toEpochDay()).map {
            ExerciseWithDate(LocalDate.ofEpochDay(it.epochDay), it.toDomain())
        }

    suspend fun saveExercise(
        date: LocalDate,
        rawText: String,
        type: String,
        metrics: ExerciseMetrics,
        primaryMetric: ExerciseMetricType,
        intensity: String,
        calories: Int,
        calculatedCalories: Int,
        includedInSteps: Boolean,
        source: String,
    ) {
        database.exerciseDao().insert(
            ExerciseEntryEntity(
                id = UUID.randomUUID().toString(),
                epochDay = date.toEpochDay(),
                rawText = rawText,
                type = type,
                minutes = metrics.durationMinutes,
                distanceKm = metrics.distanceKm,
                countValue = metrics.countValue,
                stepsValue = metrics.stepsValue,
                setsValue = metrics.setsValue,
                primaryMetric = primaryMetric.storageValue,
                calculatedCalories = calculatedCalories,
                intensity = intensity,
                activeCalories = calories,
                includedInSteps = includedInSteps,
                source = source,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getHealth(date: LocalDate): HealthDailyEntity? =
        database.healthDao().getForDay(date.toEpochDay())

    suspend fun getHealth(from: LocalDate, to: LocalDate): List<HealthDailyEntity> =
        database.healthDao().getBetween(from.toEpochDay(), to.toEpochDay())

    suspend fun saveImportedSteps(date: LocalDate, steps: Int) {
        database.healthDao().upsertImported(
            epochDay = date.toEpochDay(),
            importedSteps = steps,
            syncedAt = System.currentTimeMillis(),
        )
    }

    suspend fun saveStepOverride(date: LocalDate, steps: Int) {
        database.healthDao().setOverrideWithoutImport(
            epochDay = date.toEpochDay(),
            steps = steps,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun clearStepOverride(date: LocalDate) {
        database.healthDao().setOverride(date.toEpochDay(), null)
    }

    suspend fun getEnergySettings(date: LocalDate): DailyEnergySettingsEntity? =
        database.energySettingsDao().getForDay(date.toEpochDay())

    suspend fun getEnergySettings(from: LocalDate, to: LocalDate): List<DailyEnergySettingsEntity> =
        database.energySettingsDao().getBetween(from.toEpochDay(), to.toEpochDay())

    suspend fun saveEnergySettings(
        date: LocalDate,
        mode: EnergyMode,
        adjustmentKcal: Int,
        manualOverrideKcal: Int?,
    ) {
        database.energySettingsDao().upsert(
            DailyEnergySettingsEntity(
                epochDay = date.toEpochDay(),
                mode = mode.storageValue,
                adjustmentKcal = adjustmentKcal,
                manualOverrideKcal = manualOverrideKcal,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getInventory(): List<InventoryItem> =
        database.inventoryDao().getAll().map {
            InventoryItem(
                id = it.id,
                name = it.name,
                amount = it.amount,
                unit = it.unit,
            )
        }

    suspend fun saveInventoryItem(
        id: String?,
        name: String,
        amount: Double,
        unit: String,
    ) {
        database.inventoryDao().upsert(
            InventoryItemEntity(
                id = id ?: UUID.randomUUID().toString(),
                name = name.trim(),
                amount = amount,
                unit = unit.trim(),
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteInventoryItem(id: String) {
        database.inventoryDao().delete(id)
    }

    suspend fun deductInventory(usages: List<com.qingcheng.app.domain.MealPlanIngredient>) {
        database.withTransaction {
            val items = database.inventoryDao().getAll()
            usages.forEach { usage ->
                val item = items.firstOrNull {
                    it.name.equals(usage.name.trim(), ignoreCase = true) &&
                        it.unit.equals(usage.unit.trim(), ignoreCase = true)
                } ?: return@forEach
                val remaining = item.amount - usage.amount
                if (remaining > 0.0) {
                    database.inventoryDao().upsert(item.copy(amount = remaining, updatedAt = System.currentTimeMillis()))
                } else {
                    database.inventoryDao().delete(item.id)
                }
            }
        }
    }

    suspend fun getDietPreference(): DietPreference? =
        database.dietPreferenceDao().get()?.let {
            DietPreference(
                summary = it.summary,
                updatedAt = it.updatedAt,
                manuallyEdited = it.manuallyEdited,
            )
        }

    suspend fun saveDietPreference(summary: String, manuallyEdited: Boolean) {
        database.dietPreferenceDao().upsert(
            DietPreferenceEntity(
                summary = summary.trim(),
                updatedAt = System.currentTimeMillis(),
                manuallyEdited = manuallyEdited,
            ),
        )
    }

    suspend fun clearAllData() {
        database.withTransaction {
            database.maintenanceDao().clearMealItems()
            database.maintenanceDao().clearMealIngredients()
            database.maintenanceDao().clearMeals()
            database.maintenanceDao().clearExercises()
            database.maintenanceDao().clearHealth()
            database.maintenanceDao().clearEnergySettings()
            database.maintenanceDao().clearWeights()
            database.maintenanceDao().clearProfile()
            database.maintenanceDao().clearInventory()
            database.maintenanceDao().clearDietPreference()
        }
    }

    suspend fun exportRows(): ExportRows = ExportRows(
        profile = database.profileDao().get(),
        weights = database.weightDao().getAll(),
        meals = database.mealDao().getAll(),
        exercises = database.exerciseDao().getBetween(Long.MIN_VALUE, Long.MAX_VALUE),
        health = database.healthDao().getAll(),
        energySettings = database.energySettingsDao().getAll(),
        inventory = database.inventoryDao().getAll(),
        dietPreference = database.dietPreferenceDao().get(),
    )
}

data class MealGroupWithDate(
    val date: LocalDate,
    val group: MealGroup,
)

data class ExerciseWithDate(
    val date: LocalDate,
    val exercise: ExerciseRecord,
)

data class ExportRows(
    val profile: ProfileEntity?,
    val weights: List<WeightEntryEntity>,
    val meals: List<MealWithItems>,
    val exercises: List<ExerciseEntryEntity>,
    val health: List<HealthDailyEntity>,
    val energySettings: List<DailyEnergySettingsEntity>,
    val inventory: List<InventoryItemEntity>,
    val dietPreference: DietPreferenceEntity?,
)

private fun ProfileEntity.toDomain(): UserProfile = UserProfile(
    sex = com.qingcheng.app.domain.Sex.fromStorage(sex),
    birthYear = birthYear,
    heightCm = heightCm,
    targetWeightKg = targetWeightKg,
    weeklyLossKg = weeklyLossKg,
)

private fun UserProfile.toEntity(): ProfileEntity = ProfileEntity(
    sex = sex.storageValue,
    birthYear = birthYear,
    heightCm = heightCm,
    targetWeightKg = targetWeightKg,
    weeklyLossKg = weeklyLossKg,
)

private fun ExerciseEntryEntity.toDomain(): ExerciseRecord = ExerciseRecord(
    type = type,
    metrics = ExerciseMetrics(
        durationMinutes = minutes,
        distanceKm = distanceKm,
        countValue = countValue,
        stepsValue = stepsValue,
        setsValue = setsValue,
    ),
    primaryMetric = ExerciseMetricType.fromStorage(primaryMetric),
    intensity = intensity,
    calories = activeCalories,
    calculatedCalories = calculatedCalories.takeIf { it > 0 } ?: activeCalories,
    includedInSteps = includedInSteps,
)
