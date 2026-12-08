package com.qingcheng.app.domain

import java.util.Locale
import kotlin.math.roundToInt

data class ExerciseDefinition(
    val key: String,
    val name: String,
    val aliases: List<String>,
    val supportedMetrics: List<ExerciseMetricType>,
    val preferredOrder: List<ExerciseMetricType>,
    val met: Double,
    val distanceFactor: Double? = null,
    val countFactor: Double? = null,
    val setsFactor: Double? = null,
    val note: String,
) {
    val defaultMetric: ExerciseMetricType
        get() = preferredOrder.firstOrNull() ?: supportedMetrics.first()
}

data class ExerciseCalculation(
    val calories: Int,
    val formula: String,
    val explanation: String,
)

object ExerciseCatalog {
    const val OTHER_KEY = "other"

    val definitions = listOf(
        ExerciseDefinition(
            key = "running",
            name = "跑步",
            aliases = listOf("跑步", "慢跑", "快跑", "跑了", "跑"),
            supportedMetrics = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            met = 8.3,
            distanceFactor = 1.036,
            note = "距离模式按体重和里程估算，时长模式按运动时间估算。",
        ),
        ExerciseDefinition(
            key = "walking",
            name = "快走",
            aliases = listOf("快走", "步行", "走路", "散步"),
            supportedMetrics = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.STEPS,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.STEPS,
                ExerciseMetricType.DURATION,
            ),
            met = 4.3,
            distanceFactor = 0.53,
            note = "步数模式会按身高推算步幅，避免和手动距离重复计算。",
        ),
        ExerciseDefinition(
            key = "cycling",
            name = "骑行",
            aliases = listOf("骑行", "骑车", "自行车", "单车"),
            supportedMetrics = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DURATION,
                ExerciseMetricType.DISTANCE,
            ),
            met = 6.8,
            distanceFactor = 0.28,
            note = "骑行通常更适合按时长估算，有距离时可切换为按距离。",
        ),
        ExerciseDefinition(
            key = "swimming",
            name = "游泳",
            aliases = listOf("游泳"),
            supportedMetrics = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DURATION,
                ExerciseMetricType.DISTANCE,
            ),
            met = 6.0,
            distanceFactor = 0.4,
            note = "泳姿和速度差异较大，结果只作为日常估算。",
        ),
        ExerciseDefinition(
            key = "jump_rope",
            name = "跳绳",
            aliases = listOf("跳绳"),
            supportedMetrics = listOf(
                ExerciseMetricType.COUNT,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.COUNT,
                ExerciseMetricType.DURATION,
            ),
            met = 10.0,
            countFactor = 0.0017,
            note = "个数模式按体重和次数估算，时长模式忽略次数。",
        ),
        ExerciseDefinition(
            key = "strength",
            name = "力量训练",
            aliases = listOf("力量", "撸铁", "健身", "器械"),
            supportedMetrics = listOf(
                ExerciseMetricType.SETS,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DURATION,
                ExerciseMetricType.SETS,
            ),
            met = 5.0,
            setsFactor = 0.12,
            note = "组数模式只适合缺少时长时的粗略估算。",
        ),
        ExerciseDefinition(
            key = "yoga",
            name = "瑜伽",
            aliases = listOf("瑜伽", "拉伸", "普拉提"),
            supportedMetrics = listOf(ExerciseMetricType.DURATION),
            preferredOrder = listOf(ExerciseMetricType.DURATION),
            met = 2.5,
            note = "按运动时长估算，默认强度为中等。",
        ),
        ExerciseDefinition(
            key = "hiking",
            name = "徒步",
            aliases = listOf("徒步", "爬山", "登山"),
            supportedMetrics = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            preferredOrder = listOf(
                ExerciseMetricType.DISTANCE,
                ExerciseMetricType.DURATION,
            ),
            met = 6.0,
            distanceFactor = 0.7,
            note = "爬升高度暂未单独计算，结果可能偏低。",
        ),
        ExerciseDefinition(
            key = "ball",
            name = "球类运动",
            aliases = listOf("篮球", "足球", "羽毛球", "网球", "球类"),
            supportedMetrics = listOf(ExerciseMetricType.DURATION),
            preferredOrder = listOf(ExerciseMetricType.DURATION),
            met = 6.0,
            note = "不同球类强度差异较大，结果按中等强度估算。",
        ),
        ExerciseDefinition(
            key = OTHER_KEY,
            name = "其他运动",
            aliases = listOf("其他运动", "其他"),
            supportedMetrics = listOf(ExerciseMetricType.DURATION),
            preferredOrder = listOf(ExerciseMetricType.DURATION),
            met = 4.0,
            note = "未知运动的保守估算，也可以直接修改最终消耗。",
        ),
    )

    val selectableDefinitions: List<ExerciseDefinition> = definitions

    fun definitionFor(key: String): ExerciseDefinition =
        definitions.firstOrNull { it.key == key } ?: definitions.last()

    fun definitionForName(name: String): ExerciseDefinition? {
        val normalized = name.trim()
        return definitions.firstOrNull { it.name == normalized }
            ?: definitions.firstOrNull { definition ->
                definition.aliases.any { normalized.contains(it, ignoreCase = true) }
            }
    }

    fun definitionForText(text: String): ExerciseDefinition? {
        val normalized = text.trim()
        if (normalized.isBlank()) return null
        return definitions.firstOrNull { definition ->
            definition.aliases.any { normalized.contains(it, ignoreCase = true) }
        }
    }

    fun preferredMetric(
        definition: ExerciseDefinition,
        metrics: ExerciseMetrics,
    ): ExerciseMetricType =
        definition.preferredOrder.firstOrNull(metrics::hasValue)
            ?: definition.defaultMetric

    fun formulaText(
        definition: ExerciseDefinition,
        mode: ExerciseMetricType,
    ): String = when (mode) {
        ExerciseMetricType.DURATION ->
            "MET ${format(definition.met)} × 3.5 × 体重kg ÷ 200 × 分钟"

        ExerciseMetricType.DISTANCE ->
            "体重kg × 公里数 × ${format(definition.distanceFactor ?: 0.0)}"

        ExerciseMetricType.COUNT ->
            "体重kg × 次数 × ${format(definition.countFactor ?: 0.0)}"

        ExerciseMetricType.STEPS ->
            "步数 × 身高推算步幅 × 体重kg × 0.53"

        ExerciseMetricType.SETS ->
            "体重kg × 组数 × ${format(definition.setsFactor ?: 0.0)}"
    }

    fun calculate(
        definition: ExerciseDefinition,
        mode: ExerciseMetricType,
        metrics: ExerciseMetrics,
        weightKg: Double,
        heightCm: Double,
        intensity: String,
    ): ExerciseCalculation? {
        if (mode !in definition.supportedMetrics) return null
        val weight = weightKg.takeIf { it > 0.0 } ?: return null
        val intensityFactor = when (intensity) {
            "低" -> 0.85
            "高" -> 1.2
            else -> 1.0
        }
        val result = when (mode) {
            ExerciseMetricType.DURATION -> {
                val minutes = metrics.durationMinutes?.takeIf { it > 0 } ?: return null
                (definition.met * 3.5 * weight / 200.0 * minutes * intensityFactor).roundToInt()
            }

            ExerciseMetricType.DISTANCE -> {
                val distance = metrics.distanceKm?.takeIf { it > 0.0 } ?: return null
                (weight * distance * (definition.distanceFactor ?: return null)).roundToInt()
            }

            ExerciseMetricType.COUNT -> {
                val count = metrics.countValue?.takeIf { it > 0 } ?: return null
                (weight * count * (definition.countFactor ?: return null)).roundToInt()
            }

            ExerciseMetricType.STEPS -> {
                val steps = metrics.stepsValue?.takeIf { it > 0 } ?: return null
                val validHeight = heightCm.takeIf { it in 100.0..250.0 } ?: return null
                val strideMeters = validHeight * 0.415 / 100.0
                val distanceKm = steps * strideMeters / 1000.0
                (weight * distanceKm * 0.53).roundToInt()
            }

            ExerciseMetricType.SETS -> {
                val sets = metrics.setsValue?.takeIf { it > 0 } ?: return null
                (weight * sets * (definition.setsFactor ?: return null)).roundToInt()
            }
        }
        val bounded = result.coerceIn(1, 10_000)
        val intensityText = if (mode == ExerciseMetricType.DURATION && intensityFactor != 1.0) {
            "，强度系数 ${format(intensityFactor)}"
        } else {
            ""
        }
        return ExerciseCalculation(
            calories = bounded,
            formula = formulaText(definition, mode),
            explanation = "按${mode.label}估算：${metricSummary(metrics, mode)}$intensityText，约 $bounded kcal。",
        )
    }

    fun metricSummary(
        metrics: ExerciseMetrics,
        primaryMetric: ExerciseMetricType? = null,
    ): String {
        val summary = buildList {
            metrics.durationMinutes?.takeIf { it > 0 }?.let { add("$it 分钟") }
            metrics.distanceKm?.takeIf { it > 0.0 }?.let { add("${trimDecimal(it)} 公里") }
            metrics.countValue?.takeIf { it > 0 }?.let { add("$it 个") }
            metrics.stepsValue?.takeIf { it > 0 }?.let { add("$it 步") }
            metrics.setsValue?.takeIf { it > 0 }?.let { add("$it 组") }
        }.ifEmpty { listOf("未填写计量") }.joinToString(" · ")
        return if (primaryMetric == null) summary else "$summary · 按${primaryMetric.label}"
    }

    fun trimDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString()
        else String.format(Locale.CHINA, "%.1f", value)

    private fun format(value: Double): String =
        String.format(Locale.US, "%.3f", value).trimEnd('0').trimEnd('.')
}
