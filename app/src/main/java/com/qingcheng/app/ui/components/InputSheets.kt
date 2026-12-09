@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.qingcheng.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.MealEstimate
import com.qingcheng.app.ui.ExerciseSheetState
import com.qingcheng.app.ui.MealIngredientDraft
import com.qingcheng.app.ui.MealSheetState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White

@Composable
fun MealEntrySheet(
    state: MealSheetState,
    onTextChange: (String) -> Unit,
    onEstimate: () -> Unit,
    onManual: () -> Unit,
    onCaloriesChange: (String) -> Unit,
    onAddIngredient: () -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onIngredientNameChange: (String, String) -> Unit,
    onIngredientAmountChange: (String, String) -> Unit,
    onIngredientUnitChange: (String, String) -> Unit,
    onIngredientGramsChange: (String, String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 26.dp),
        ) {
            SheetHeader(
                title = if (state.editingMealId == null) {
                    "记一餐 · ${state.mealType.label}"
                } else {
                    "修改${state.mealType.label}"
                },
                onDismiss = onDismiss,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.rawText,
                onValueChange = onTextChange,
                label = { Text("吃了什么、吃了多少") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            if (state.error != null) {
                Text(state.error, color = Tomato, fontSize = 10.sp)
                Spacer(Modifier.height(8.dp))
            }

            if (state.estimate != null || state.manualMode) {
                EstimateCard(
                    estimate = state.estimate,
                    editedCalories = state.editedCalories,
                    onCaloriesChange = onCaloriesChange,
                )
                Spacer(Modifier.height(12.dp))
                MealIngredientEditor(
                    ingredients = state.ingredients,
                    legacyNeedsReview = state.legacyNeedsReview,
                    onReestimate = onEstimate,
                    onAdd = onAddIngredient,
                    onRemove = onRemoveIngredient,
                    onNameChange = onIngredientNameChange,
                    onAmountChange = onIngredientAmountChange,
                    onUnitChange = onIngredientUnitChange,
                    onGramsChange = onIngredientGramsChange,
                )
                Spacer(Modifier.height(10.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.manualMode && state.estimate == null) {
                    SecondarySheetButton(
                        text = "改用 AI",
                        onClick = onEstimate,
                        modifier = Modifier.weight(1f),
                    )
                    PrimarySheetButton(
                        text = if (state.editingMealId == null) "确认记录" else "保存修改",
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                } else if (state.estimate == null) {
                    PrimarySheetButton(
                        text = if (state.estimating) "识别中…" else "AI 识别",
                        icon = Icons.Filled.AutoAwesome,
                        enabled = !state.estimating,
                        onClick = onEstimate,
                        modifier = Modifier.weight(1f),
                    )
                    SecondarySheetButton(
                        text = "手动录入",
                        onClick = onManual,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    SecondarySheetButton(
                        text = "手动调整",
                        onClick = onManual,
                        modifier = Modifier.weight(1f),
                    )
                    PrimarySheetButton(
                        text = if (state.editingMealId == null) "确认记录" else "保存修改",
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseEntrySheet(
    state: ExerciseSheetState,
    onTextChange: (String) -> Unit,
    onEstimate: () -> Unit,
    onManual: () -> Unit,
    onSelectType: (String) -> Unit,
    onMetricChange: (ExerciseMetricType, String) -> Unit,
    onModeChange: (ExerciseMetricType) -> Unit,
    onToggleCalculation: () -> Unit,
    onCaloriesChange: (String) -> Unit,
    onIncludedInStepsChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 26.dp),
        ) {
            SheetHeader(title = "记录运动", onDismiss = onDismiss)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.rawText,
                onValueChange = onTextChange,
                label = { Text("例如：跳绳1000下，大约20分钟") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            if (state.error != null) {
                Text(state.error, color = Tomato, fontSize = 10.sp)
                Spacer(Modifier.height(8.dp))
            }
            if (state.estimate != null || state.manualMode) {
                ExerciseEstimateCard(
                    state = state,
                    onSelectType = onSelectType,
                    onMetricChange = onMetricChange,
                    onModeChange = onModeChange,
                    onToggleCalculation = onToggleCalculation,
                    onCaloriesChange = onCaloriesChange,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().clickable {
                        onIncludedInStepsChange(!state.includedInSteps)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = state.includedInSteps,
                        onCheckedChange = onIncludedInStepsChange,
                    )
                    Text(
                        "这项运动已经包含在今天步数估算中",
                        fontSize = 10.sp,
                        color = InkSoft,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.manualMode && state.estimate == null) {
                    SecondarySheetButton(
                        text = "改用 AI",
                        onClick = onEstimate,
                        modifier = Modifier.weight(1f),
                    )
                    PrimarySheetButton(
                        text = "确认记录",
                        icon = Icons.Filled.DirectionsRun,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                } else if (state.estimate == null) {
                    PrimarySheetButton(
                        text = if (state.estimating) "识别中…" else "AI 计算消耗",
                        icon = Icons.Filled.DirectionsRun,
                        enabled = !state.estimating,
                        onClick = onEstimate,
                        modifier = Modifier.weight(1f),
                    )
                    SecondarySheetButton(
                        text = "手动录入",
                        onClick = onManual,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    SecondarySheetButton(
                        text = "重新描述",
                        onClick = onManual,
                        modifier = Modifier.weight(1f),
                    )
                    PrimarySheetButton(
                        text = "确认记录",
                        icon = Icons.Filled.DirectionsRun,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onDismiss: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Box(
            Modifier
                .size(32.dp)
                .border(1.dp, Line, CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Close, contentDescription = "关闭", Modifier.size(16.dp), tint = Ink)
        }
    }
}

@Composable
private fun EstimateCard(
    estimate: MealEstimate?,
    editedCalories: String,
    onCaloriesChange: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(13.dp),
    ) {
        estimate?.items?.forEach { item ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(item.amountText, fontSize = 8.sp, color = InkSoft)
                }
                Text("${item.calories} kcal", fontSize = 10.sp, color = Ink)
            }
        }
        if (estimate?.assumptions?.isNotEmpty() == true) {
            Text(
                estimate.assumptions.joinToString("；"),
                fontSize = 8.sp,
                lineHeight = 14.sp,
                color = InkSoft,
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = editedCalories,
            onValueChange = onCaloriesChange,
            label = { Text("总热量 kcal，可调整") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MealIngredientEditor(
    ingredients: List<MealIngredientDraft>,
    legacyNeedsReview: Boolean,
    onReestimate: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onNameChange: (String, String) -> Unit,
    onAmountChange: (String, String) -> Unit,
    onUnitChange: (String, String) -> Unit,
    onGramsChange: (String, String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("食材明细", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("${ingredients.size} 项 · 只用于长期统计，不重复计算热量", fontSize = 8.sp, color = InkSoft)
            }
            TextButton(onClick = onAdd) {
                Text("补一种", fontSize = 9.sp, color = Ink)
            }
        }
        if (legacyNeedsReview) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(6.dp))
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "这是旧记录，还没有食材明细，补全后才会进入饮食统计。",
                    fontSize = 8.sp,
                    lineHeight = 13.sp,
                    color = Tomato,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onReestimate) {
                    Text("重新识别", fontSize = 9.sp, color = Ink)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line.copy(alpha = 0.55f)))
                Spacer(Modifier.height(8.dp))
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = ingredient.name,
                    onValueChange = { onNameChange(ingredient.id, it) },
                    label = { Text("食材") },
                    singleLine = true,
                    modifier = Modifier.weight(1.5f),
                )
                Spacer(Modifier.width(5.dp))
                OutlinedTextField(
                    value = ingredient.amount,
                    onValueChange = { onAmountChange(ingredient.id, it) },
                    label = { Text("数量") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.8f),
                )
                Spacer(Modifier.width(5.dp))
                OutlinedTextField(
                    value = ingredient.unit,
                    onValueChange = { onUnitChange(ingredient.id, it) },
                    label = { Text("单位") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f),
                )
                Box(
                    Modifier.size(34.dp).clickable { onRemove(ingredient.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除食材", tint = InkSoft, modifier = Modifier.size(16.dp))
                }
            }
            OutlinedTextField(
                value = ingredient.grams,
                onValueChange = { onGramsChange(ingredient.id, it) },
                label = { Text("折算克数，可留空") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
            )
        }
        if (ingredients.isEmpty()) {
            Text("至少补一种食材后才能保存。", fontSize = 8.sp, color = Tomato)
        }
    }
}

@Composable
private fun ExerciseEstimateCard(
    state: ExerciseSheetState,
    onSelectType: (String) -> Unit,
    onMetricChange: (ExerciseMetricType, String) -> Unit,
    onModeChange: (ExerciseMetricType) -> Unit,
    onToggleCalculation: () -> Unit,
    onCaloriesChange: (String) -> Unit,
) {
    val definition = ExerciseCatalog.definitionFor(state.typeKey)
    Column(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(13.dp),
    ) {
        Text("运动类型", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
        Spacer(Modifier.height(7.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ExerciseCatalog.selectableDefinitions.forEach { item ->
                ExerciseChoiceChip(
                    text = item.name,
                    selected = state.typeKey == item.key,
                    onClick = { onSelectType(item.key) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        definition.supportedMetrics.forEach { metric ->
            ExerciseMetricInput(
                metric = metric,
                value = metric.inputValue(state.metrics),
                onValueChange = { onMetricChange(metric, it) },
            )
            Spacer(Modifier.height(7.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text("计算方式", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            definition.supportedMetrics.forEach { metric ->
                ExerciseChoiceChip(
                    text = "按${metric.label}",
                    selected = state.calculationMode == metric,
                    onClick = { onModeChange(metric) },
                )
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                state.calculatedCalories?.let { "预计 $it kcal" }
                    ?: "填写计量后自动计算",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            TextButton(onClick = onToggleCalculation) {
                Text(
                    if (state.showCalculation) "收起说明" else "计算说明",
                    fontSize = 9.sp,
                    color = InkSoft,
                )
            }
        }
        if (state.showCalculation) {
            Text(
                state.formula.orEmpty(),
                fontSize = 8.sp,
                color = InkSoft,
                lineHeight = 13.sp,
            )
            state.explanation?.takeIf(String::isNotBlank)?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, fontSize = 8.sp, color = InkSoft, lineHeight = 13.sp)
            }
            if (state.assumptions.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    state.assumptions.joinToString("；"),
                    fontSize = 8.sp,
                    color = InkSoft,
                    lineHeight = 13.sp,
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        OutlinedTextField(
            value = state.editedCalories,
            onValueChange = onCaloriesChange,
            label = { Text("运动消耗 kcal，可调整") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ExerciseChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .height(30.dp)
            .background(if (selected) Ink else White, RoundedCornerShape(15.dp))
            .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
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
private fun ExerciseMetricInput(
    metric: ExerciseMetricType,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            metric.label,
            fontSize = 9.sp,
            color = InkSoft,
            modifier = Modifier.width(42.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(metric.unitLabel) },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (metric == ExerciseMetricType.DISTANCE) {
                    KeyboardType.Decimal
                } else {
                    KeyboardType.Number
                },
            ),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun ExerciseMetricType.inputValue(metrics: ExerciseMetrics): String = when (this) {
    ExerciseMetricType.DURATION -> metrics.durationMinutes?.toString().orEmpty()
    ExerciseMetricType.DISTANCE ->
        metrics.distanceKm?.let(ExerciseCatalog::trimDecimal).orEmpty()

    ExerciseMetricType.COUNT -> metrics.countValue?.toString().orEmpty()
    ExerciseMetricType.STEPS -> metrics.stepsValue?.toString().orEmpty()
    ExerciseMetricType.SETS -> metrics.setsValue?.toString().orEmpty()
}

@Composable
private fun PrimarySheetButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .height(44.dp)
            .background(if (enabled) Ink else Ink.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(15.dp), tint = White)
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 10.sp, color = White, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SecondarySheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .height(44.dp)
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, fontSize = 10.sp, color = Ink, fontWeight = FontWeight.SemiBold)
    }
}
