package com.qingcheng.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles WHERE id = 1")
    suspend fun get(): ProfileEntity?

    @Upsert
    suspend fun upsert(profile: ProfileEntity)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries ORDER BY epochDay ASC")
    suspend fun getAll(): List<WeightEntryEntity>

    @Query("SELECT * FROM weight_entries ORDER BY epochDay DESC LIMIT 1")
    suspend fun getLatest(): WeightEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WeightEntryEntity)
}

@Dao
interface MealDao {
    @Transaction
    @Query("SELECT * FROM meal_entries ORDER BY epochDay ASC, createdAt ASC")
    suspend fun getAll(): List<MealWithItems>

    @Transaction
    @Query("SELECT * FROM meal_entries WHERE epochDay = :epochDay ORDER BY createdAt ASC")
    suspend fun getForDay(epochDay: Long): List<MealWithItems>

    @Transaction
    @Query(
        "SELECT * FROM meal_entries WHERE epochDay BETWEEN :fromEpochDay AND :toEpochDay " +
            "ORDER BY epochDay ASC, createdAt ASC",
    )
    suspend fun getBetween(fromEpochDay: Long, toEpochDay: Long): List<MealWithItems>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMeal(meal: MealEntryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItems(items: List<MealItemEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIngredients(ingredients: List<MealIngredientEntity>)

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMeal(id: String)

    @Transaction
    suspend fun insertWithItems(
        meal: MealEntryEntity,
        items: List<MealItemEntity>,
        ingredients: List<MealIngredientEntity>,
    ) {
        insertMeal(meal)
        insertItems(items)
        insertIngredients(ingredients)
    }
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercise_entries WHERE epochDay = :epochDay ORDER BY createdAt ASC")
    suspend fun getForDay(epochDay: Long): List<ExerciseEntryEntity>

    @Query(
        "SELECT * FROM exercise_entries WHERE epochDay BETWEEN :fromEpochDay AND :toEpochDay " +
            "ORDER BY epochDay ASC, createdAt ASC",
    )
    suspend fun getBetween(fromEpochDay: Long, toEpochDay: Long): List<ExerciseEntryEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: ExerciseEntryEntity)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_daily WHERE epochDay = :epochDay")
    suspend fun getForDay(epochDay: Long): HealthDailyEntity?

    @Query(
        "SELECT * FROM health_daily WHERE epochDay BETWEEN :fromEpochDay AND :toEpochDay " +
            "ORDER BY epochDay ASC",
    )
    suspend fun getBetween(fromEpochDay: Long, toEpochDay: Long): List<HealthDailyEntity>

    @Query("SELECT * FROM health_daily ORDER BY epochDay ASC")
    suspend fun getAll(): List<HealthDailyEntity>

    @Query(
        """
        INSERT INTO health_daily(epochDay, importedSteps, stepOverride, syncedAt)
        VALUES (:epochDay, :importedSteps, NULL, :syncedAt)
        ON CONFLICT(epochDay) DO UPDATE SET
            importedSteps = excluded.importedSteps,
            syncedAt = excluded.syncedAt
        """,
    )
    suspend fun upsertImported(epochDay: Long, importedSteps: Int, syncedAt: Long)

    @Query("UPDATE health_daily SET stepOverride = :steps WHERE epochDay = :epochDay")
    suspend fun setOverride(epochDay: Long, steps: Int?)

    @Query(
        """
        INSERT INTO health_daily(epochDay, importedSteps, stepOverride, syncedAt)
        VALUES (:epochDay, :steps, :steps, :updatedAt)
        ON CONFLICT(epochDay) DO UPDATE SET stepOverride = excluded.stepOverride
        """,
    )
    suspend fun setOverrideWithoutImport(epochDay: Long, steps: Int, updatedAt: Long)
}

@Dao
interface DailyEnergySettingsDao {
    @Query("SELECT * FROM daily_energy_settings WHERE epochDay = :epochDay")
    suspend fun getForDay(epochDay: Long): DailyEnergySettingsEntity?

    @Query(
        "SELECT * FROM daily_energy_settings WHERE epochDay BETWEEN :fromEpochDay AND :toEpochDay",
    )
    suspend fun getBetween(fromEpochDay: Long, toEpochDay: Long): List<DailyEnergySettingsEntity>

    @Query("SELECT * FROM daily_energy_settings ORDER BY epochDay ASC")
    suspend fun getAll(): List<DailyEnergySettingsEntity>

    @Upsert
    suspend fun upsert(settings: DailyEnergySettingsEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<InventoryItemEntity>

    @Upsert
    suspend fun upsert(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM inventory_items")
    suspend fun clear()
}

@Dao
interface DietPreferenceDao {
    @Query("SELECT * FROM diet_preference WHERE id = 1")
    suspend fun get(): DietPreferenceEntity?

    @Upsert
    suspend fun upsert(preference: DietPreferenceEntity)
}

@Dao
interface MaintenanceDao {
    @Query("DELETE FROM meal_items")
    suspend fun clearMealItems()

    @Query("DELETE FROM meal_ingredients")
    suspend fun clearMealIngredients()

    @Query("DELETE FROM meal_entries")
    suspend fun clearMeals()

    @Query("DELETE FROM exercise_entries")
    suspend fun clearExercises()

    @Query("DELETE FROM health_daily")
    suspend fun clearHealth()

    @Query("DELETE FROM daily_energy_settings")
    suspend fun clearEnergySettings()

    @Query("DELETE FROM weight_entries")
    suspend fun clearWeights()

    @Query("DELETE FROM profiles")
    suspend fun clearProfile()

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("DELETE FROM diet_preference")
    suspend fun clearDietPreference()
}
