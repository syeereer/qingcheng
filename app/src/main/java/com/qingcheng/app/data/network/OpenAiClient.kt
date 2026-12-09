package com.qingcheng.app.data.network

import com.qingcheng.app.data.settings.AppSettingsRepository
import com.qingcheng.app.data.settings.AvailableModel
import com.qingcheng.app.domain.ExerciseEstimate
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.DietIngredientTotal
import com.qingcheng.app.domain.DietInsight
import com.qingcheng.app.domain.HealthySubstitution
import com.qingcheng.app.domain.MealEstimate
import com.qingcheng.app.domain.MealIngredient
import com.qingcheng.app.domain.MealItemEstimate
import com.qingcheng.app.domain.MealPlanDish
import com.qingcheng.app.domain.MealPlanIngredient
import com.qingcheng.app.domain.MealPlanOption
import com.qingcheng.app.domain.MealPlanRecommendation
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
import java.util.UUID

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
                    "name": "菜品或食物名",
                    "amountText": "份量",
                    "estimatedGrams": 150,
                    "calories": 174,
                    "proteinGrams": 3.9,
                    "carbsGrams": 38.8,
                    "fatGrams": 0.5,
                    "confidence": 0.8
                  }],
                  "ingredients": [{
                    "name": "鸡蛋",
                    "amount": 2,
                    "unit": "个",
                    "grams": 100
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
                6. items 表示用户实际吃的菜品或食物，用于计算热量，不重复累加。
                7. ingredients 表示拆开后的可统计食材，例如番茄炒蛋拆成番茄、鸡蛋、食用油。
                8. ingredients 的 name 使用简洁标准名称，amount 必须大于 0，unit 使用 g、个、颗、份、ml 等明确单位。
                9. grams 是折算后的克数；无法合理折算时返回 null，不能编造。
                10. ingredients 至少返回一项，且应覆盖这道餐里的主要食材。
            """.trimIndent(),
            user = text,
            jsonResponse = true,
        )
        val dto = json.decodeFromString<MealResponseDto>(extractJson(content))
        require(dto.items.isNotEmpty()) { "AI 没有返回食物明细" }
        require(dto.ingredients.isNotEmpty()) { "AI 没有返回食材明细" }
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
            ingredients = dto.ingredients.map {
                MealIngredient(
                    name = it.name.trim(),
                    amount = it.amount.takeIf { amount -> amount > 0.0 }
                        ?: error("食材数量无效"),
                    unit = it.unit.trim().ifBlank { error("食材单位为空") },
                    grams = it.grams?.takeIf { grams -> grams > 0.0 },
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
            jsonResponse = true,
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

    suspend fun generateMealPlans(
        mealType: MealType,
        remainingCalories: Int,
        targetCalories: Int,
        weeklyLossKg: Double,
        inventoryText: String,
        preferenceText: String,
        inventoryOnly: Boolean,
    ): MealPlanRecommendation {
        val content = chat(
            system = """
                你是中文减脂配餐助手。根据用户现有食材、饮食偏好、目标餐次、当天剩余可摄入热量和减重目标，
                生成三套可以直接选择的成品菜组合。
                只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "options": [{
                    "name": "组合名称",
                    "description": "简短说明搭配和份量",
                    "calories": 480,
                    "proteinGrams": 38,
                    "carbsGrams": 45,
                    "fatGrams": 16,
                    "dishes": [
                      {"name": "香煎鸡胸肉", "portion": "180 g", "calories": 265},
                      {"name": "蒜蓉西兰花", "portion": "180 g", "calories": 90}
                    ],
                    "ingredients": [
                      {"name": "鸡胸肉", "amount": 180, "unit": "g"}
                    ],
                    "extras": []
                  }],
                  "assumptions": ["估算假设"]
                }
                规则：
                1. 必须返回 3 套不同组合，每套都以热量合适为第一优先级，尽量不超过当天剩余可摄入热量。
                2. 每套菜品数量不固定，可以是一道菜，也可以是多道菜，不要为了凑数量硬拆。
                3. dishes 是成品菜或直接入口的食物，用于展示和计算热量；ingredients 是用于长期统计的食材明细。
                4. ingredients 的 amount 必须大于 0，unit 使用 g、个、颗、份、ml 等明确单位。
                5. inventoryOnly 为 true 时，不得使用库存外食材，extras 必须为空。
                6. inventoryOnly 为 false 时，可以少量补充葱、姜、蒜、调料等库存外食材，并写入 extras。
                7. 用户明确想吃、不想吃或口味偏好必须优先满足。
                8. 保持高蛋白、蔬菜充足，符合减脂目标。
            """.trimIndent(),
            user = """
                目标餐次：${mealType.label}
                当天剩余可摄入：$remainingCalories kcal
                当天建议摄入：$targetCalories kcal
                每周减重目标：${"%.1f".format(weeklyLossKg)} kg
                现有食材：$inventoryText
                饮食偏好：${preferenceText.ifBlank { "无特别要求" }}
                库存条件：${if (inventoryOnly) "只使用现有库存" else "允许补充少量库存外食材"}
            """.trimIndent(),
            maxTokens = 2600,
            jsonResponse = true,
        )
        val initialDto = runCatching {
            json.decodeFromString<MealPlanResponseDto>(extractJson(content))
        }.getOrNull()
        val responseOptions = initialDto?.options?.toMutableList() ?: mutableListOf()
        val responseAssumptions = initialDto?.assumptions.orEmpty().toMutableList()
        var fallbackAttempts = 0
        while (responseOptions.size < 3 && fallbackAttempts < 1) {
            fallbackAttempts += 1
            val existingNames = responseOptions.map { it.name }.filter(String::isNotBlank)
            val fallbackContent = chat(
                system = """
                    你是中文减脂配餐助手。只返回一套此前没有出现过的成品菜组合。
                    只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                    返回结构：
                    {
                      "options": [{
                        "name": "组合名称",
                        "description": "简短说明",
                        "calories": 480,
                        "proteinGrams": 38,
                        "carbsGrams": 45,
                        "fatGrams": 16,
                        "dishes": [{"name": "成品菜", "portion": "1 份", "calories": 300}],
                        "ingredients": [{"name": "食材", "amount": 100, "unit": "g"}],
                        "extras": []
                      }],
                      "assumptions": []
                    }
                    规则：
                    1. 只返回 1 套，热量尽量接近当天剩余可摄入量。
                    2. 菜品数量不固定，一道或多道都可以。
                    3. inventoryOnly 为 true 时不得加入库存外食材，extras 必须为空。
                    4. 不得重复已有组合名称。
                """.trimIndent(),
                user = """
                    目标餐次：${mealType.label}
                    当天剩余可摄入：$remainingCalories kcal
                    现有食材：$inventoryText
                    饮食偏好：${preferenceText.ifBlank { "无特别要求" }}
                    库存条件：${if (inventoryOnly) "只使用现有库存" else "允许补充少量库存外食材"}
                    已有组合：${existingNames.joinToString("、").ifBlank { "暂无" }}
                """.trimIndent(),
                maxTokens = 1200,
                jsonResponse = true,
            )
            runCatching {
                json.decodeFromString<MealPlanResponseDto>(extractJson(fallbackContent))
            }.onSuccess { fallbackDto ->
                responseOptions += fallbackDto.options
                responseAssumptions += fallbackDto.assumptions
            }
        }
        val distinctOptions = responseOptions
            .filter { it.name.isNotBlank() }
            .distinctBy { it.name.trim() }
        val aiOptions = distinctOptions.mapIndexed { index, option ->
            option.toDomain(
                id = "plan-${UUID.randomUUID()}",
                inventoryOnly = inventoryOnly,
                fallbackIndex = index,
            )
        }
        val fallbackOptions = localMealPlanFallback(
            inventoryText = inventoryText,
            remainingCalories = remainingCalories,
            inventoryOnly = inventoryOnly,
        )
        val options = (aiOptions + fallbackOptions)
            .distinctBy { it.name.trim() }
            .take(3)
        val assumptions = responseAssumptions + if (aiOptions.size < 3) {
            listOf("部分搭配由本地按现有食材补充，仍以热量目标为优先。")
        } else {
            emptyList()
        }
        return MealPlanRecommendation(
            options = options,
            assumptions = assumptions.distinct(),
        )
    }

    suspend fun refineMealPlan(
        mealType: MealType,
        remainingCalories: Int,
        targetCalories: Int,
        weeklyLossKg: Double,
        inventoryText: String,
        preferenceText: String,
        inventoryOnly: Boolean,
        currentOption: MealPlanOption,
        refinement: String,
    ): MealPlanOption {
        val current = buildString {
            appendLine("名称：${currentOption.name}")
            appendLine("说明：${currentOption.description}")
            appendLine("热量：${currentOption.calories} kcal")
            appendLine("菜品：")
            currentOption.dishes.forEach {
                appendLine("- ${it.name} ${it.portion} ${it.calories} kcal")
            }
            appendLine("食材：")
            currentOption.ingredients.forEach {
                appendLine("- ${it.name} ${it.amount}${it.unit}")
            }
        }
        val content = chat(
            system = """
                你是中文减脂配餐助手。请根据用户对当前菜品组合的修改要求，返回一套修改后的成品菜组合。
                只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "options": [{
                    "name": "组合名称",
                    "description": "简短说明",
                    "calories": 480,
                    "proteinGrams": 38,
                    "carbsGrams": 45,
                    "fatGrams": 16,
                    "dishes": [
                      {"name": "成品菜", "portion": "1 份", "calories": 300}
                    ],
                    "ingredients": [
                      {"name": "食材", "amount": 100, "unit": "g"}
                    ],
                    "extras": []
                  }],
                  "assumptions": []
                }
                规则：
                1. 只返回一套修改后的组合，保留用户未要求改变的部分。
                2. 菜量不固定，可以是一道或多道，以热量合适为准。
                3. inventoryOnly 为 true 时不得加入库存外食材，extras 必须为空。
                4. 必须继续满足用户原始偏好和这次修改要求。
            """.trimIndent(),
            user = """
                目标餐次：${mealType.label}
                当天剩余可摄入：$remainingCalories kcal
                当天建议摄入：$targetCalories kcal
                每周减重目标：${"%.1f".format(weeklyLossKg)} kg
                现有食材：$inventoryText
                饮食偏好：${preferenceText.ifBlank { "无特别要求" }}
                库存条件：${if (inventoryOnly) "只使用现有库存" else "允许补充少量库存外食材"}
                当前组合：
                $current
                修改要求：$refinement
            """.trimIndent(),
            maxTokens = 1800,
            jsonResponse = true,
        )
        val dto = json.decodeFromString<MealPlanResponseDto>(extractJson(content))
        require(dto.options.isNotEmpty()) { "AI 没有返回调整后的组合" }
        return dto.options.first().toDomain(
            id = currentOption.id,
            inventoryOnly = inventoryOnly,
            fallbackIndex = 0,
        )
    }

    suspend fun summarizeDiet(
        rangeDays: Int,
        ingredients: List<DietIngredientTotal>,
        mealDescriptions: List<String>,
        currentPreference: String,
    ): DietInsight {
        val ingredientLines = ingredients.take(80).joinToString("\n") {
            "- ${it.name} ${formatAmount(it.amount)}${it.unit}" +
                if (it.grams > 0.0) "（约 ${formatAmount(it.grams)} g）" else ""
        }
        val content = chat(
            system = """
                你是中文饮食偏好和健康替换助手。根据用户的饮食记录，总结长期口味偏好，并给出容易尝试的健康替换建议。
                只返回 JSON，不要 Markdown，不要解释，不要增加结构外字段。
                返回结构：
                {
                  "preferenceSummary": "每周口味偏好总结",
                  "substitutions": [
                    {
                      "original": "常吃或想替换的食物",
                      "replacement": "更容易坚持的替换",
                      "reason": "口感和营养理由"
                    }
                  ],
                  "assumptions": ["说明"]
                }
                规则：
                1. preferenceSummary 要具体描述常吃、偏好口味、可能的问题，不要泛泛而谈。
                2. substitutions 返回 3 到 5 条，必须兼顾口感，替换要容易尝试。
                3. 不要要求用户完全戒掉喜欢的食物，优先做小幅度替换。
                4. 如果当前已有偏好总结，保留其中合理内容并更新。
            """.trimIndent(),
            user = """
                统计范围：最近 $rangeDays 天
                当前偏好总结：${currentPreference.ifBlank { "暂无" }}
                食材累计：
                ${ingredientLines.ifBlank { "暂无完整食材明细" }}
                最近餐次：
                ${mealDescriptions.take(30).joinToString("\n") { "- $it" }.ifBlank { "暂无" }}
            """.trimIndent(),
            maxTokens = 1800,
            jsonResponse = true,
        )
        val dto = json.decodeFromString<DietInsightResponseDto>(extractJson(content))
        return DietInsight(
            preferenceSummary = dto.preferenceSummary.trim(),
            substitutions = dto.substitutions.map {
                HealthySubstitution(
                    original = it.original.trim(),
                    replacement = it.replacement.trim(),
                    reason = it.reason.trim(),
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
        jsonResponse: Boolean = false,
    ): String {
        val settings = settingsRepository.modelSettings()
        require(settings.isConfigured) { "请先完整填写模型 URL、模型名称和 API Key" }
        val body = buildJsonObject {
            put("model", settings.modelName)
            put("temperature", 0.1)
            put("max_tokens", maxTokens)
            // Structured responses must leave budget for the final JSON, not chain-of-thought.
            val effort = if (jsonResponse) "low" else settings.reasoningEffort
            effort.takeIf(String::isNotBlank)?.let {
                put("reasoning_effort", it)
            }
            if (jsonResponse) {
                put("response_format", buildJsonObject {
                    put("type", "json_object")
                })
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
    val ingredients: List<MealIngredientDto> = emptyList(),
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
private data class MealIngredientDto(
    val name: String = "",
    val amount: Double = 0.0,
    val unit: String = "",
    val grams: Double? = null,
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
    val options: List<MealPlanOptionDto> = emptyList(),
    val assumptions: List<String> = emptyList(),
)

@Serializable
private data class MealPlanOptionDto(
    val name: String = "",
    val description: String = "",
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val dishes: List<MealPlanDishDto> = emptyList(),
    val ingredients: List<MealPlanIngredientDto> = emptyList(),
    val extras: List<String> = emptyList(),
)

@Serializable
private data class MealPlanDishDto(
    val name: String = "",
    val portion: String = "",
    val calories: Int = 0,
)

@Serializable
private data class MealPlanIngredientDto(
    val name: String = "",
    val amount: Double = 0.0,
    val unit: String = "",
)

@Serializable
private data class DietInsightResponseDto(
    val preferenceSummary: String = "",
    val substitutions: List<HealthySubstitutionDto> = emptyList(),
    val assumptions: List<String> = emptyList(),
)

@Serializable
private data class HealthySubstitutionDto(
    val original: String = "",
    val replacement: String = "",
    val reason: String = "",
)

private fun MealPlanOptionDto.toDomain(
    id: String,
    inventoryOnly: Boolean,
    fallbackIndex: Int,
): MealPlanOption {
    require(name.isNotBlank()) { "AI 没有返回配餐名称" }
    require(dishes.isNotEmpty()) { "AI 没有返回菜品" }
    require(ingredients.isNotEmpty()) { "AI 没有返回食材用量" }
    val dishCalories = dishes.sumOf { it.calories.coerceAtLeast(0) }
    val normalizedCalories = (dishCalories.takeIf { it > 0 } ?: calories).coerceIn(1, 10_000)
    var assignedCalories = 0
    val normalizedDishes = dishes.mapIndexed { index, dish ->
        val dishCalories = if (dishCalories > 0) {
            dish.calories.coerceIn(0, 10_000)
        } else if (index == dishes.lastIndex) {
            (normalizedCalories - assignedCalories).coerceAtLeast(1)
        } else {
            (normalizedCalories / dishes.size).coerceAtLeast(1).also {
                assignedCalories += it
            }
        }
        MealPlanDish(
            name = dish.name.ifBlank { "菜品 ${fallbackIndex + 1}" },
            portion = dish.portion.ifBlank { "1 份" },
            calories = dishCalories,
        )
    }
    return MealPlanOption(
        id = id,
        name = name,
        description = description,
        calories = normalizedCalories,
        proteinGrams = proteinGrams.coerceAtLeast(0.0),
        carbsGrams = carbsGrams.coerceAtLeast(0.0),
        fatGrams = fatGrams.coerceAtLeast(0.0),
        dishes = normalizedDishes,
        ingredients = ingredients.map {
            MealPlanIngredient(
                name = it.name.trim().ifBlank { error("配餐食材名称为空") },
                amount = it.amount.takeIf { amount -> amount > 0.0 }
                    ?: error("配餐食材数量无效"),
                unit = it.unit.trim().ifBlank { error("配餐食材单位为空") },
            )
        },
        extras = if (inventoryOnly) emptyList() else extras.map(String::trim).filter(String::isNotBlank),
    )
}

private fun formatAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)

private fun localMealPlanFallback(
    inventoryText: String,
    remainingCalories: Int,
    inventoryOnly: Boolean,
): List<MealPlanOption> {
    val target = remainingCalories.coerceIn(320, 900)
    val hasChicken = Regex("鸡胸|鸡肉|鸡").containsMatchIn(inventoryText)
    val hasEgg = Regex("蛋").containsMatchIn(inventoryText)
    val hasRice = Regex("米|饭").containsMatchIn(inventoryText)
    val hasTomato = Regex("番茄|西红柿").containsMatchIn(inventoryText)
    val hasGreens = Regex("生菜|西兰花|菜").containsMatchIn(inventoryText)
    val extras = if (inventoryOnly) emptyList() else listOf("黑胡椒", "少量生抽")
    fun ingredient(name: String, amount: Double, unit: String) =
        MealPlanIngredient(name, amount, unit)

    val chickenName = if (hasChicken) "鸡胸肉" else "鸡蛋"
    val greenName = if (hasGreens) "蔬菜" else "混合蔬菜"
    val riceName = if (hasRice) "米饭" else "主食"
    val eggAmount = if (hasEgg) 2.0 else 1.0
    val firstCalories = target
    val secondCalories = (target * 0.9).toInt().coerceAtLeast(280)
    val thirdCalories = (target * 0.8).toInt().coerceAtLeast(260)

    return listOf(
        MealPlanOption(
            id = "local-${UUID.randomUUID()}",
            name = if (hasChicken) "清爽鸡胸蔬菜碗" else "清爽鸡蛋蔬菜碗",
            description = "优先用现有食材，做法简单，热量接近当前目标。",
            calories = firstCalories,
            proteinGrams = if (hasChicken) 42.0 else 20.0,
            carbsGrams = 34.0,
            fatGrams = 14.0,
            dishes = listOf(
                MealPlanDish(
                    name = if (hasChicken) "鸡胸肉蔬菜碗" else "鸡蛋蔬菜碗",
                    portion = "1 碗",
                    calories = firstCalories,
                ),
            ),
            ingredients = listOf(
                ingredient(chickenName, if (hasChicken) 160.0 else eggAmount, if (hasChicken) "g" else "个"),
                ingredient(greenName, 180.0, "g"),
                ingredient(riceName, 120.0, "g"),
            ),
            extras = extras,
        ),
        MealPlanOption(
            id = "local-${UUID.randomUUID()}",
            name = "番茄鸡蛋盖饭",
            description = "番茄和鸡蛋做主菜，搭配一小碗米饭，口味稳妥。",
            calories = secondCalories,
            proteinGrams = 24.0,
            carbsGrams = 58.0,
            fatGrams = 16.0,
            dishes = listOf(
                MealPlanDish("番茄炒蛋", "1 份", (secondCalories * 0.58).toInt()),
                MealPlanDish("米饭", "1 小碗", secondCalories - (secondCalories * 0.58).toInt()),
            ),
            ingredients = listOf(
                ingredient("鸡蛋", eggAmount, "个"),
                ingredient("番茄", if (hasTomato) 2.0 else 1.0, "个"),
                ingredient(riceName, 150.0, "g"),
            ),
            extras = if (inventoryOnly) emptyList() else listOf("葱"),
        ),
        MealPlanOption(
            id = "local-${UUID.randomUUID()}",
            name = "蔬菜蛋炒饭",
            description = "一锅完成，搭配清汤，适合不想准备太多菜的时候。",
            calories = thirdCalories,
            proteinGrams = 22.0,
            carbsGrams = 54.0,
            fatGrams = 15.0,
            dishes = listOf(
                MealPlanDish("蔬菜蛋炒饭", "1 盘", (thirdCalories * 0.72).toInt()),
                MealPlanDish("番茄清汤", "1 碗", thirdCalories - (thirdCalories * 0.72).toInt()),
            ),
            ingredients = listOf(
                ingredient("鸡蛋", eggAmount, "个"),
                ingredient(greenName, 150.0, "g"),
                ingredient(riceName, 160.0, "g"),
            ),
            extras = if (inventoryOnly) emptyList() else listOf("葱"),
        ),
    )
}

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
