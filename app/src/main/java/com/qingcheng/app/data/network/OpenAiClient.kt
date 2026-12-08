package com.qingcheng.app.data.network

import com.qingcheng.app.data.settings.AppSettingsRepository
import com.qingcheng.app.data.settings.AvailableModel
import com.qingcheng.app.domain.ExerciseEstimate
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.MealEstimate
import com.qingcheng.app.domain.MealItemEstimate
import com.qingcheng.app.domain.MealPlanIngredient
import com.qingcheng.app.domain.MealPlanSuggestion
import com.qingcheng.app.domain.MealType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class OpenAiClient(
    private val settingsRepository: AppSettingsRepository,
    private val baseClient: OkHttpClient,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    private val client = baseClient.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun estimateMeal(text: String): MealEstimate {
        val content = chat(
            system = """
                你是中文饮食热量估算助手。根据用户描述，按中国常见食物、常见家用份量和常见做法拆分食物。
                只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "items": [{
                    "name": "食物名",
                    "amountText": "份量",
                    "estimatedGrams": 150,
                    "calories": 174,
                    "proteinGrams": 3.9,
                    "carbsGrams": 38.8,
                    "fatGrams": 0.5,
                    "confidence": 0.8
                  }],
                  "assumptions": ["估算假设"],
                  "needsClarification": false,
                  "question": null
                }
                规则：
                1. calories、proteinGrams、carbsGrams、fatGrams 必须是非负数值，calories 必须是正整数。
                2. confidence 必须是 0 到 1 的数字。
                3. amountText 使用“半碗、一杯、一份、两个”等用户能理解的中文份量。
                4. 信息不足时仍给保守估算，并在 assumptions 中说明关键假设。
                5. 只有缺少关键信息且无法合理估算时，才把 needsClarification 设为 true 并填写 question。
            """.trimIndent(),
            user = text,
        )
        val dto = json.decodeFromString<MealResponseDto>(extractJson(content))
        require(dto.items.isNotEmpty()) { "AI 没有返回食物明细" }
        return MealEstimate(
            items = dto.items.map {
                MealItemEstimate(
                    name = it.name,
                    amountText = it.amountText,
                    estimatedGrams = it.estimatedGrams,
                    calories = it.calories.coerceIn(1, 10_000),
                    proteinGrams = it.proteinGrams.coerceAtLeast(0.0),
                    carbsGrams = it.carbsGrams.coerceAtLeast(0.0),
                    fatGrams = it.fatGrams.coerceAtLeast(0.0),
                    confidence = it.confidence.toConfidence(),
                )
            },
            assumptions = dto.assumptions,
            needsClarification = dto.needsClarification,
            question = dto.question,
        )
    }

    suspend fun estimateExercise(
        text: String,
        weightKg: Double? = null,
        heightCm: Double? = null,
    ): ExerciseEstimate {
        val context = buildString {
            append("用户输入：")
            append(text)
            weightKg?.takeIf { it > 0 }?.let { append("\n体重：${"%.1f".format(it)} kg") }
            heightCm?.takeIf { it > 0 }?.let { append("\n身高：${"%.1f".format(it)} cm") }
        }
        val content = chat(
            system = """
                你是中文运动消耗估算助手。只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "type": "跑步",
                  "durationMinutes": 30,
                  "distanceKm": 5.0,
                  "count": null,
                  "steps": null,
                  "sets": null,
                  "calculationMode": "DISTANCE",
                  "intensity": "中等",
                  "estimatedCalories": 260,
                  "assumptions": ["估算假设"],
                  "needsClarification": false,
                  "question": null
                }
                规则：
                1. type 优先使用：跑步、快走、骑行、游泳、跳绳、力量训练、瑜伽、徒步、球类运动、其他运动。
                2. calculationMode 只能是 DURATION、DISTANCE、COUNT、STEPS、SETS 之一。
                3. 距离单位固定公里，时长单位固定分钟，个数、步数和组数使用正整数。
                4. 同一项运动只选择一个主计算方式，避免重复计算。
                5. 只填写用户明确提供或可以合理推断的计量，无法推断的字段返回 null。
                6. intensity 只能是“低”“中等”“高”。
                7. 缺少信息时做保守估算并写明假设。
            """.trimIndent(),
            user = context,
        )
        val dto = json.decodeFromString<ExerciseResponseDto>(extractJson(content))
        val metrics = ExerciseMetrics(
            durationMinutes = (dto.durationMinutes ?: dto.minutes)?.takeIf { it > 0 },
            distanceKm = dto.distanceKm?.takeIf { it.isFinite() && it > 0.0 },
            countValue = dto.count?.takeIf { it > 0 },
            stepsValue = dto.steps?.takeIf { it > 0 },
            setsValue = dto.sets?.takeIf { it > 0 },
        )
        return ExerciseEstimate(
            type = dto.type.ifBlank { "运动" },
            metrics = metrics,
            preferredMetric = dto.calculationMode?.let {
                ExerciseMetricType.entries.firstOrNull { metric ->
                    metric.storageValue.equals(it, ignoreCase = true) ||
                        metric.name.equals(it, ignoreCase = true)
                }
            },
            intensity = dto.intensity.ifBlank { "中等" },
            estimatedCalories = dto.estimatedCalories.coerceIn(1, 10_000),
            assumptions = dto.assumptions,
            needsClarification = dto.needsClarification,
            question = dto.question,
        )
    }

    suspend fun generateMealPlan(
        mealType: MealType,
        remainingCalories: Int,
        targetCalories: Int,
        weeklyLossKg: Double,
        inventoryText: String,
    ): MealPlanSuggestion {
        val content = chat(
            system = """
                你是中文减脂配餐助手。根据用户现有食材、目标餐次、当天剩余可摄入热量和减重目标，生成一份可执行的单餐方案。
                只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "name": "菜品名称",
                  "description": "简短说明搭配和份量",
                  "calories": 480,
                  "proteinGrams": 38,
                  "carbsGrams": 45,
                  "fatGrams": 16,
                  "ingredients": [
                    {"name": "鸡胸肉", "amount": 150, "unit": "g"}
                  ],
                  "assumptions": ["估算假设"]
                }
                规则：
                1. calories 必须是正整数，并且尽量不超过当天剩余可摄入热量。
                2. 优先使用库存中的食材，不要编造库存完全没有的主要食材。
                3. ingredients 只填写本次实际使用的食材和数量，名称尽量与库存名称一致。
                4. amount 必须大于 0，unit 使用 g、个、颗、份、ml 等明确单位。
                5. 保持高蛋白、蔬菜充足，符合减脂目标。
            """.trimIndent(),
            user = """
                目标餐次：${mealType.label}
                当天剩余可摄入：$remainingCalories kcal
                当天建议摄入：$targetCalories kcal
                每周减重目标：${"%.1f".format(weeklyLossKg)} kg
                现有食材：$inventoryText
            """.trimIndent(),
            maxTokens = 1400,
        )
        val dto = json.decodeFromString<MealPlanResponseDto>(extractJson(content))
        require(dto.name.isNotBlank()) { "AI 没有返回配餐名称" }
        require(dto.ingredients.isNotEmpty()) { "AI 没有返回食材用量" }
        return MealPlanSuggestion(
            name = dto.name,
            description = dto.description,
            calories = dto.calories.coerceIn(1, 10_000),
            proteinGrams = dto.proteinGrams.coerceAtLeast(0.0),
            carbsGrams = dto.carbsGrams.coerceAtLeast(0.0),
            fatGrams = dto.fatGrams.coerceAtLeast(0.0),
            ingredients = dto.ingredients.map {
                MealPlanIngredient(
                    name = it.name,
                    amount = it.amount.takeIf { amount -> amount > 0.0 } ?: error("配餐食材数量无效"),
                    unit = it.unit,
                )
            },
            assumptions = dto.assumptions,
        )
    }

    suspend fun testConnection(): String {
        val content = chat(
            system = "只回复 OK。",
            user = "连接测试",
            maxTokens = 8,
        )
        return content.trim().ifBlank { "OK" }
    }

    suspend fun listModels(baseUrl: String, apiKey: String): List<AvailableModel> {
        val normalizedBaseUrl = baseUrl.trim()
        val normalizedKey = apiKey.trim()
        require(normalizedBaseUrl.isNotBlank()) { "请填写 API Base URL" }
        require(normalizedKey.isNotBlank()) { "请填写 API Key" }
        val request = Request.Builder()
            .url(modelsUrl(normalizedBaseUrl))
            .header("Authorization", "Bearer $normalizedKey")
            .get()
            .build()
        return withContext(Dispatchers.IO) {
            try {
                client.newCall(request).execute().use { response ->
                    val responseBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IOException(
                            when (response.code) {
                                401, 403 -> "API Key 无效或无权限"
                                404 -> "模型列表接口不存在"
                                429 -> "请求过于频繁，请稍后重试"
                                in 500..599 -> "模型服务暂时不可用"
                                else -> "获取模型列表失败（HTTP ${response.code}）"
                            },
                        )
                    }
                    val dto = json.decodeFromString<ModelsResponseDto>(responseBody)
                    val models = dto.data.map { model ->
                        val reasoningEfforts = buildList {
                            addAll(model.reasoningSupportedEfforts)
                            addAll(model.supportedReasoningLevels.mapNotNull { it.effort })
                            model.reasoningEffort?.takeIf(String::isNotBlank)?.let(::add)
                            model.reasoningDefaultEffort?.takeIf(String::isNotBlank)?.let(::add)
                        }.map(String::lowercase).distinct()
                        AvailableModel(
                            id = model.id,
                            name = model.name?.takeIf(String::isNotBlank) ?: model.id,
                            description = model.description.orEmpty(),
                            inputModalities = model.modalities?.input
                                ?.map(String::lowercase)
                                ?.distinct()
                                ?.takeIf(List<String>::isNotEmpty)
                                ?: buildList {
                                    add("text")
                                    if (model.supportsImages) add("image")
                                },
                            outputModalities = model.modalities?.output
                                ?.map(String::lowercase)
                                ?.distinct()
                                ?.takeIf(List<String>::isNotEmpty)
                                ?: listOf("text"),
                            reasoningEfforts = reasoningEfforts,
                            defaultReasoningEffort = (
                                model.reasoningDefaultEffort
                                    ?: model.reasoningEffort
                                    ?: reasoningEfforts.firstOrNull()
                                    ?: ""
                                ).lowercase(),
                            contextLength = model.contextLength,
                            maxOutputTokens = model.maxOutputTokens,
                            supportsImages = model.supportsImages,
                            supportsReasoning = model.supportsReasoning ||
                                reasoningEfforts.isNotEmpty() ||
                                model.onlyReasoning,
                            isDefault = model.isDefault,
                        )
                    }.sortedWith(
                        compareByDescending<AvailableModel> { it.isDefault }
                            .thenBy { it.name.lowercase() },
                    )
                    models.takeIf(List<AvailableModel>::isNotEmpty)
                        ?: error("模型列表为空")
                }
            } catch (error: IOException) {
                throw error
            } catch (error: Exception) {
                throw IOException("模型列表格式不正确：${error.message}", error)
            }
        }
    }

    private suspend fun chat(
        system: String,
        user: String,
        maxTokens: Int = 1200,
    ): String {
        val settings = settingsRepository.modelSettings()
        require(settings.isConfigured) { "请先完整填写模型 URL、模型名称和 API Key" }
        val body = buildJsonObject {
            put("model", settings.modelName)
            put("temperature", 0.1)
            put("max_tokens", maxTokens)
            settings.reasoningEffort.takeIf(String::isNotBlank)?.let {
                put("reasoning_effort", it)
            }
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", system)
                })
                add(buildJsonObject {
                    put("role", "user")
                    put("content", user)
                })
            })
        }.toString().toRequestBody(JSON_MEDIA_TYPE)
        val request = Request.Builder()
            .url(chatCompletionsUrl(settings.baseUrl))
            .header("Authorization", "Bearer ${settings.apiKey}")
            .header("Content-Type", "application/json")
            .post(body)
            .build()

        return withContext(Dispatchers.IO) {
            try {
                client.newCall(request).execute().use { response ->
                    val responseBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IOException(
                            when (response.code) {
                                401, 403 -> "API Key 无效或无权限"
                                404 -> "接口地址或模型名称不正确"
                                429 -> "请求过于频繁，请稍后重试"
                                in 500..599 -> "模型服务暂时不可用"
                                else -> "模型请求失败（HTTP ${response.code}）"
                            },
                        )
                    }
                    val root = json.parseToJsonElement(responseBody).jsonObject
                    val content = root["choices"]
                        ?.jsonArray
                        ?.firstOrNull()
                        ?.jsonObject
                        ?.get("message")
                        ?.jsonObject
                        ?.get("content")
                        ?.jsonPrimitive
                        ?.contentOrNull
                    require(!content.isNullOrBlank()) { "模型响应缺少内容" }
                    content
                }
            } catch (error: IOException) {
                throw error
            } catch (error: Exception) {
                throw IOException("模型返回格式不正确：${error.message}", error)
            }
        }
    }

    private fun extractJson(value: String): String {
        val trimmed = value.trim()
        val withoutFence = trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = withoutFence.indexOf('{')
        val end = withoutFence.lastIndexOf('}')
        require(start >= 0 && end > start) { "模型没有返回 JSON" }
        return withoutFence.substring(start, end + 1)
    }

    private fun chatCompletionsUrl(baseUrl: String): String {
        val normalized = baseUrl.trim().trimEnd('/')
        return when {
            normalized.endsWith("/chat/completions") -> normalized
            normalized.endsWith("/v1") -> "$normalized/chat/completions"
            else -> "$normalized/v1/chat/completions"
        }
    }

    private fun modelsUrl(baseUrl: String): String {
        val normalized = baseUrl.trim().trimEnd('/')
        return when {
            normalized.endsWith("/models") -> normalized
            normalized.endsWith("/v1") -> "$normalized/models"
            else -> "$normalized/v1/models"
        }
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}

@Serializable
private data class MealResponseDto(
    val items: List<MealItemDto> = emptyList(),
    val assumptions: List<String> = emptyList(),
    val needsClarification: Boolean = false,
    val question: String? = null,
)

@Serializable
private data class MealItemDto(
    val name: String,
    val amountText: String = "一份",
    val estimatedGrams: Double? = null,
    val calories: Int,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val confidence: JsonElement? = null,
)

@Serializable
private data class ExerciseResponseDto(
    val type: String = "运动",
    val minutes: Int? = null,
    val durationMinutes: Int? = null,
    val distanceKm: Double? = null,
    val count: Int? = null,
    val steps: Int? = null,
    val sets: Int? = null,
    val calculationMode: String? = null,
    val intensity: String = "中等",
    @SerialName("estimatedCalories") val estimatedCalories: Int = 0,
    val assumptions: List<String> = emptyList(),
    val needsClarification: Boolean = false,
    val question: String? = null,
)

@Serializable
private data class MealPlanResponseDto(
    val name: String = "",
    val description: String = "",
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val ingredients: List<MealPlanIngredientDto> = emptyList(),
    val assumptions: List<String> = emptyList(),
)

@Serializable
private data class MealPlanIngredientDto(
    val name: String,
    val amount: Double,
    val unit: String,
)

@Serializable
private data class ModelsResponseDto(
    val data: List<ModelDto> = emptyList(),
)

@Serializable
private data class ModelDto(
    val id: String = "",
    val name: String? = null,
    val description: String? = null,
    val modalities: ModelModalitiesDto? = null,
    @SerialName("context_length") val contextLength: Int? = null,
    @SerialName("max_output_tokens") val maxOutputTokens: Int? = null,
    @SerialName("supports_images") val supportsImages: Boolean = false,
    @SerialName("supports_reasoning") val supportsReasoning: Boolean = false,
    @SerialName("only_reasoning") val onlyReasoning: Boolean = false,
    @SerialName("reasoning_default_effort") val reasoningDefaultEffort: String? = null,
    @SerialName("reasoning_effort") val reasoningEffort: String? = null,
    @SerialName("reasoning_supported_efforts")
    val reasoningSupportedEfforts: List<String> = emptyList(),
    @SerialName("supported_reasoning_levels")
    val supportedReasoningLevels: List<ReasoningLevelDto> = emptyList(),
    @SerialName("is_default") val isDefault: Boolean = false,
)

@Serializable
private data class ModelModalitiesDto(
    val input: List<String> = emptyList(),
    val output: List<String> = emptyList(),
)

@Serializable
private data class ReasoningLevelDto(
    val effort: String? = null,
)

private fun JsonElement?.toConfidence(): Double {
    val primitive = this as? JsonPrimitive ?: return 0.6
    primitive.content.toDoubleOrNull()?.let { return it.coerceIn(0.0, 1.0) }
    return when (primitive.content.lowercase()) {
        "high", "高" -> 0.9
        "medium", "中" -> 0.6
        "low", "低" -> 0.3
        else -> 0.6
    }
}
