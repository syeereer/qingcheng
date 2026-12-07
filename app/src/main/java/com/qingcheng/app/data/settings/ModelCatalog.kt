package com.qingcheng.app.data.settings

data class AvailableModel(
    val id: String,
    val name: String,
    val description: String,
    val inputModalities: List<String>,
    val outputModalities: List<String>,
    val reasoningEfforts: List<String>,
    val defaultReasoningEffort: String,
    val contextLength: Int?,
    val maxOutputTokens: Int?,
    val supportsImages: Boolean,
    val supportsReasoning: Boolean,
    val isDefault: Boolean,
)
