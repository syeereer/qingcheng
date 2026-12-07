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
        ExerciseEntryEntity::class,
        HealthDailyEntity::class,
        DailyEnergySettingsEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class QingChengDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun weightDao(): WeightDao
    abstract fun mealDao(): MealDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun healthDao(): HealthDao
    abstract fun energySettingsDao(): DailyEnergySettingsDao
    abstract fun maintenanceDao(): MaintenanceDao

    companion object {
        fun create(context: Context): QingChengDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                QingChengDatabase::class.java,
                "qingcheng.db",
            )
                .addMigrations(MIGRATION_1_2)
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
    }
}
