package com.qingcheng.app.data.health

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.qingcheng.app.data.QingChengRepository
import java.time.LocalDate
import java.time.ZoneId

class HealthConnectManager(
    private val context: Context,
    private val repository: QingChengRepository,
) {
    val readPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND,
    )

    val stepsPermission: String = HealthPermission.getReadPermission(StepsRecord::class)
    val backgroundPermission: String =
        HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND

    suspend fun isAvailable(): Boolean =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    suspend fun grantedPermissions(): Set<String> =
        runCatching {
            if (!isAvailable()) return emptySet()
            HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())

    suspend fun hasStepsPermission(): Boolean =
        grantedPermissions().contains(stepsPermission)

    fun openHealthSharingSettings(): Boolean {
        val directComponents = listOf(
            ComponentName(
                "com.heytap.health",
                "com.heytap.health.dataShare.HealthConnectActivity",
            ),
            ComponentName(
                "com.oplus.health",
                "com.oplus.health.dataShare.HealthConnectActivity",
            ),
        )
        directComponents.forEach { component ->
            val intent = Intent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (tryStart(intent)) return true
        }
        listOf("com.heytap.health", "com.oplus.health").forEach { packageName ->
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (tryStart(intent)) return true
        }
        val healthConnectSettings = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (tryStart(healthConnectSettings)) return true
        return false
    }

    private fun tryStart(intent: Intent): Boolean =
        runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)

    suspend fun syncAndStore(date: LocalDate): Result<Int> = runCatching {
        if (!isAvailable()) error("此设备不支持 Health Connect")
        if (!hasStepsPermission()) error("尚未授权读取步数")

        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant()
        val client = HealthConnectClient.getOrCreate(context)
        val androidSteps = aggregateSteps(
            client = client,
            start = start,
            end = end,
            dataOrigin = DataOrigin("android"),
        )
        val selectedOrigin = if (androidSteps > 0) {
            DataOrigin("android")
        } else {
            findBestStepOrigin(client, start, end)
        }
        val steps = if (selectedOrigin == null) {
            0
        } else {
            aggregateSteps(client, start, end, selectedOrigin)
        }.coerceAtLeast(0)
        repository.saveImportedSteps(date, steps)
        steps
    }

    private suspend fun aggregateSteps(
        client: HealthConnectClient,
        start: java.time.Instant,
        end: java.time.Instant,
        dataOrigin: DataOrigin,
    ): Int {
        val response = client.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end),
                dataOriginFilter = setOf(dataOrigin),
            ),
        )
        return (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceAtLeast(0L).toInt()
    }

    private suspend fun findBestStepOrigin(
        client: HealthConnectClient,
        start: java.time.Instant,
        end: java.time.Instant,
    ): DataOrigin? {
        val totals = linkedMapOf<String, Long>()
        var pageToken: String? = null
        do {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end),
                    pageToken = pageToken,
                ),
            )
            response.records.forEach { record ->
                val origin = record.metadata.dataOrigin
                totals[origin.packageName] = (totals[origin.packageName] ?: 0L) + record.count
            }
            pageToken = response.pageToken
        } while (pageToken != null)

        val packageName = STEPS_ORIGIN_PRIORITY.firstOrNull { (totals[it] ?: 0L) > 0L }
            ?: totals.maxByOrNull { it.value }
                ?.takeIf { it.value > 0L }
                ?.key
        if (totals.isNotEmpty()) {
            Log.i(
                "QingChengHealth",
                "step origins=" + totals.entries.joinToString { "${it.key}:${it.value}" },
            )
        }
        return packageName?.let(::DataOrigin)
    }

    private companion object {
        val STEPS_ORIGIN_PRIORITY = listOf(
            "android",
            "com.heytap.health",
            "com.oplus.health",
            "com.google.android.apps.fitness",
            "com.google.android.apps.healthdata",
        )
    }
}
