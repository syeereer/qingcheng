@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.qingcheng.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.data.settings.AvailableModel
import com.qingcheng.app.data.settings.ModelSettings
import com.qingcheng.app.ui.QingChengUiState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.LimeDeep
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.MonoFamily
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White

@Composable
fun ModelSettingsScreen(
    state: QingChengUiState,
    onBack: () -> Unit,
    onLoadModels: (String, String) -> Unit,
    onSaveAndTest: (ModelSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var baseUrl by remember { mutableStateOf(state.modelSettings.baseUrl) }
    var apiKey by remember { mutableStateOf(state.modelSettings.apiKey) }
    var revealKey by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf(state.modelSettings.modelName) }
    var reasoningEffort by rememberSaveable {
        mutableStateOf(state.modelSettings.reasoningEffort)
    }
    var localError by remember { mutableStateOf<String?>(null) }
    var autoLoaded by rememberSaveable { mutableStateOf(false) }
    var showModelPicker by rememberSaveable { mutableStateOf(false) }
    var autoPickerOpened by rememberSaveable { mutableStateOf(false) }
    var modelSearch by rememberSaveable { mutableStateOf("") }

    val selectedModel = state.modelCatalog.firstOrNull { it.id == selectedId }
        ?: state.modelCatalog.firstOrNull { it.isDefault }
        ?: state.modelCatalog.firstOrNull()

    LaunchedEffect(state.modelCatalog) {
        val model = state.modelCatalog.firstOrNull { it.id == selectedId }
            ?: state.modelCatalog.firstOrNull { it.isDefault }
            ?: state.modelCatalog.firstOrNull()
        if (model != null) {
            selectedId = model.id
            if (reasoningEffort !in model.reasoningEfforts) {
                reasoningEffort = model.defaultReasoningEffort
                    .ifBlank { model.reasoningEfforts.firstOrNull().orEmpty() }
            }
        }
        if (
            state.modelCatalog.isNotEmpty() &&
            state.modelSettings.modelName.isBlank() &&
            !autoPickerOpened
        ) {
            autoPickerOpened = true
            showModelPicker = true
        }
    }

    LaunchedEffect(Unit) {
        if (
            !autoLoaded &&
            baseUrl.isNotBlank() &&
            apiKey.isNotBlank() &&
            state.modelCatalog.isEmpty()
        ) {
            autoLoaded = true
            onLoadModels(baseUrl, apiKey)
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 30.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(PaperDeep, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    Modifier.size(18.dp),
                    tint = Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("模型配置", style = QcText.ScreenTitle, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text("从接口读取模型、输入输出能力和思考强度", fontSize = 9.sp, color = InkSoft)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it; localError = null },
                label = { Text("API Base URL") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it; localError = null },
                label = { Text("API Key") },
                visualTransformation = if (revealKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                trailingIcon = {
                    Icon(
                        if (revealKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (revealKey) "隐藏密钥" else "显示密钥",
                        Modifier.clickable { revealKey = !revealKey },
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            ActionRow(
                text = if (state.modelCatalogLoading) "正在读取模型" else "获取模型列表",
                icon = Icons.Filled.Refresh,
                enabled = !state.modelCatalogLoading,
                onClick = {
                    if (baseUrl.isBlank() || apiKey.isBlank()) {
                        localError = "请先填写 API Base URL 和 API Key"
                    } else {
                        localError = null
                        onLoadModels(baseUrl, apiKey)
                    }
                },
            )
            state.modelCatalogError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, fontSize = 9.sp, color = Tomato)
            }
            localError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, fontSize = 9.sp, color = Tomato)
            }

            if (state.modelCatalogLoading && state.modelCatalog.isEmpty()) {
                Spacer(Modifier.height(22.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            }

            selectedModel?.let { model ->
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("当前模型", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
                    TextButton(onClick = { showModelPicker = true }) {
                        Text("选择模型", fontSize = 9.sp, color = InkSoft)
                    }
                }
                Spacer(Modifier.height(7.dp))
                Text(model.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text(model.id, fontSize = 8.sp, color = InkSoft, fontFamily = MonoFamily)
                Spacer(Modifier.height(10.dp))
                ModelCapabilities(model = model)
                if (model.reasoningEfforts.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "思考强度",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        model.reasoningEfforts.forEach { effort ->
                            ChoiceChip(
                                text = reasoningLabel(effort),
                                selected = reasoningEffort == effort,
                                onClick = { reasoningEffort = effort },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                ActionRow(
                    text = if (state.connectionTesting) "正在测试连接" else "保存并测试连接",
                    icon = Icons.Filled.Bolt,
                    enabled = !state.connectionTesting,
                    dark = true,
                    onClick = {
                        onSaveAndTest(
                            ModelSettings(
                                baseUrl = baseUrl.trim(),
                                modelName = model.id,
                                apiKey = apiKey.trim(),
                                modelDisplayName = model.name,
                                reasoningEffort = reasoningEffort,
                                inputModalities = model.inputModalities,
                                outputModalities = model.outputModalities,
                            ),
                        )
                    },
                )
                state.connectionResult?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        it,
                        fontSize = 9.sp,
                        color = if ("成功" in it) LimeDeep else Tomato,
                    )
                }
            }

        }
    }

    if (showModelPicker) {
        ModelPickerSheet(
            models = state.modelCatalog,
            selectedId = selectedModel?.id,
            query = modelSearch,
            onQueryChange = { modelSearch = it },
            onSelect = { model ->
                selectedId = model.id
                reasoningEffort = model.defaultReasoningEffort
                    .ifBlank { model.reasoningEfforts.firstOrNull().orEmpty() }
                showModelPicker = false
            },
            onDismiss = { showModelPicker = false },
        )
    }
}

@Composable
private fun ModelPickerSheet(
    models: List<AvailableModel>,
    selectedId: String?,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (AvailableModel) -> Unit,
    onDismiss: () -> Unit,
) {
    val filtered = models.filter { model ->
        query.isBlank() ||
            model.name.contains(query, ignoreCase = true) ||
            model.id.contains(query, ignoreCase = true) ||
            model.description.contains(query, ignoreCase = true)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(start = 18.dp, end = 18.dp, bottom = 24.dp),
        ) {
            Text("选择要添加的模型", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("搜索模型") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(Modifier.weight(1f)) {
                items(filtered, key = { it.id }) { model ->
                    ModelOptionRow(
                        model = model,
                        selected = selectedId == model.id,
                        onClick = { onSelect(model) },
                    )
                    Spacer(Modifier.height(7.dp))
                }
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            "没有匹配的模型",
                            fontSize = 10.sp,
                            color = InkSoft,
                            modifier = Modifier.padding(vertical = 20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelOptionRow(
    model: AvailableModel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (selected) PaperDeep else White, RoundedCornerShape(8.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Ink else Line,
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(model.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (model.isDefault) {
                Text("默认", fontSize = 8.sp, color = LimeDeep, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(model.id, fontSize = 8.sp, color = InkSoft, fontFamily = MonoFamily)
        if (model.description.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(model.description, fontSize = 8.sp, lineHeight = 13.sp, color = InkSoft)
        }
    }
}

@Composable
private fun ModelCapabilities(model: AvailableModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(13.dp),
    ) {
        CapabilityLine("默认输入", model.inputModalities.joinToString("、") { modalityLabel(it) })
        Spacer(Modifier.height(8.dp))
        CapabilityLine("默认输出", model.outputModalities.joinToString("、") { modalityLabel(it) })
        model.contextLength?.let {
            Spacer(Modifier.height(8.dp))
            CapabilityLine("上下文", "${formatNumber(it)} tokens")
        }
        model.maxOutputTokens?.let {
            Spacer(Modifier.height(8.dp))
            CapabilityLine("最大输出", "${formatNumber(it)} tokens")
        }
    }
}

@Composable
private fun CapabilityLine(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, fontSize = 9.sp, color = InkSoft)
        Text(value, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}

@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .heightIn(min = 30.dp)
            .background(if (selected) Ink else White, RoundedCornerShape(15.dp))
            .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 9.sp,
            color = if (selected) White else Ink,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun ActionRow(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    dark: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .background(
                if (dark) Ink else White,
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (dark) Ink else Line,
                RoundedCornerShape(8.dp),
            )
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            Modifier.size(15.dp),
            tint = if (dark) White else Ink,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (dark) White else Ink,
        )
    }
}

private fun reasoningLabel(value: String): String = when (value.lowercase()) {
    "low", "minimal" -> "低"
    "medium" -> "中"
    "high" -> "高"
    "xhigh" -> "很高"
    "max" -> "最大"
    else -> value
}

private fun modalityLabel(value: String): String = when (value.lowercase()) {
    "text" -> "文本"
    "image" -> "图片"
    "audio" -> "音频"
    "video" -> "视频"
    else -> value
}

private fun formatNumber(value: Int): String =
    if (value >= 1000) "${value / 1000}K" else value.toString()
