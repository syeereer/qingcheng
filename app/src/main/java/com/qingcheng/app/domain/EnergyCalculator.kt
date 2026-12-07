package com.qingcheng.app.domain

import kotlin.math.max
import kotlin.math.roundToInt

object EnergyCalculator {
    fun bmr(profile: UserProfile, weightKg: Double): Int {
        val base = 10.0 * weightKg + 6.25 * profile.heightCm - 5.0 * profile.age()
        val result = when (profile.sex) {
            Sex.MALE -> base + 5.0
            Sex.FEMALE -> base - 161.0
        }
        return result.roundToInt()
    }

    fun stepCalories(
        profile: UserProfile,
        weightKg: Double,
        steps: Int,
    ): Int {
        val strideMeters = profile.heightCm * 0.415 / 100.0
        val distanceKm = steps * strideMeters / 1000.0
        return max(0, (weightKg * distanceKm * 0.53).roundToInt())
    }

    fun energyBreakdown(
        profile: UserProfile,
        weightKg: Double,
        steps: Int,
        exercises: List<ExerciseRecord>,
        mode: EnergyMode,
        adjustmentKcal: Int,
        manualOverrideKcal: Int?,
    ): EnergyBreakdown {
        val bmr = bmr(profile, weightKg)
        val stepKcal = stepCalories(profile, weightKg, steps)
        val exerciseKcal = exercises
            .filterNot { it.includedInSteps }
            .sumOf { it.calories }
        val autoTotal = bmr + stepKcal + exerciseKcal
        return EnergyBreakdown(
            bmrKcal = bmr,
            stepKcal = stepKcal,
            exerciseKcal = exerciseKcal,
            autoTotalKcal = autoTotal,
            adjustmentKcal = adjustmentKcal,
            manualOverrideKcal = manualOverrideKcal,
            mode = mode,
        )
    }

    fun targetCalories(
        profile: UserProfile,
        bmrKcal: Int,
        averageExpenditureKcal: Double,
    ): Int {
        val dailyDeficit = profile.weeklyLossKg * 7700.0 / 7.0
        return max(bmrKcal, (averageExpenditureKcal - dailyDeficit).roundToInt())
    }
}
