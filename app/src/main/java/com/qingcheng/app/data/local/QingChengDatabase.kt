package com.qingcheng.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProfileEntity::class,
        WeightEntryEntity::class,
        MealEntryEntity::class,
        MealItemEntity::class,
        MealIngredientEntity::class,
        ExerciseEntryEntity::class,
        HealthDailyEntity::class,
        DailyEnergySettingsEntity::class,
        InventoryItemEntity::class,
        DietPreferenceEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class QingChengDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun weightDao(): WeightDao
    abstract fun mealDao(): MealDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun healthDao(): HealthDao
    abstract fun energySettingsDao(): DailyEnergySettingsDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun dietPreferenceDao(): DietPreferenceDao
    abstract fun maintenanceDao(): MaintenanceDao

    companion object {
        fun create(context: Context): QingChengDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                QingChengDatabase::class.java,
                "qingcheng.db",
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN distanceKm REAL",
                )
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN countValue INTEGER",
                )
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN stepsValue INTEGER",
                )
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN setsValue INTEGER",
                )
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN primaryMetric TEXT NOT NULL DEFAULT 'DURATION'",
                )
                database.execSQL(
                    "ALTER TABLE exercise_entries ADD COLUMN calculatedCalories INTEGER NOT NULL DEFAULT 0",
                )
                database.execSQL(
                    "UPDATE exercise_entries SET calculatedCalories = activeCalories",
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS inventory_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        amount REAL NOT NULL,
                        unit TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS meal_ingredients (
                        id TEXT NOT NULL PRIMARY KEY,
                        mealId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        amount REAL NOT NULL,
                        unit TEXT NOT NULL,
                        grams REAL,
                        sortOrder INTEGER NOT NULL,
                        FOREIGN KEY(mealId) REFERENCES meal_entries(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_meal_ingredients_mealId " +
                        "ON meal_ingredients(mealId)",
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diet_preference (
                        id INTEGER NOT NULL PRIMARY KEY,
                        summary TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        manuallyEdited INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
