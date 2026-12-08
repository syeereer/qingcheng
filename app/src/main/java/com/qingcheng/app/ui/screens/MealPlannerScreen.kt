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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.ui.MealPlannerState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.GameInk
import com.qingcheng.app.ui.theme.GamePaper
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.LimeDeep
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import com.qingcheng.app.ui.theme.LocalAppTheme

@Composable
fun MealPlannerScreen(
    state: MealPlannerState,
    remainingCalories: Int,
    targetCalories: Int,
    onBack: () -> Unit,
    onInventoryTextChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onGenerate: () -> Unit,
    onRecordChange: (Boolean) -> Unit,
    onDeductInventoryChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    BackHandler(onBack = onBack)
    Column(
        modifier
            .fillMaxSize()
            .background(if (gameTheme) GamePaper else Paper)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(bottom = 28.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(38.dp).background(PaperDeep, CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Ink)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("按食材配一餐", style = QcText.ScreenTitle, color = if (gameTheme) GameInk else Ink)
                Text("结合减重计划和今天剩余可摄入量生成", fontSize = 9.sp, color = InkSoft)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PlannerMetric("今日剩余", remainingCalories.toString(), Modifier.weight(1f))
                PlannerMetric("建议摄入", targetCalories.toString(), Modifier.weight(1f))
                PlannerMetric("当前库存", state.inventoryText.split("、").count { it.isNotBlank() }.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = state.inventoryText,
                onValueChange = onInventoryTextChange,
                label = { Text("写下你有哪些食材和大概数量") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(13.dp))
            Text("记录为哪一餐", fontSize = 9.sp, color = InkSoft)
            Spacer(Modifier.height(7.dp))
            MealTypeSwitch(selected = state.mealType, onSelect = onMealTypeChange)
            state.error?.let {
                Spacer(Modifier.height(9.dp))
                Text(it, fontSize = 9.sp, color = Tomato)
            }

            if (state.suggestion == null) {
                Spacer(Modifier.height(15.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .background(Ink, RoundedCornerShape(8.dp))
                        .clickable(enabled = !state.loading, onClick = onGenerate),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.loading) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(if (state.loading) "正在搭配" else "生成配餐", fontSize = 11.sp, color = White)
                }
            } else {
                val plan = state.suggestion
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Ink, RoundedCornerShape(8.dp))
                        .padding(14.dp),
                ) {
                    Text("AI 配餐建议", style = QcText.Kicker)
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = Ink,
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(plan.name, style = QcText.ScreenTitle, color = Ink)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(plan.description, fontSize = 9.sp, lineHeight = 15.sp, color = InkSoft)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        PlannerValue("热量", "${plan.calories} kcal")
                        PlannerValue("蛋白质", "${plan.proteinGrams.toInt()} g")
                        PlannerValue("碳水 / 脂肪", "${plan.carbsGrams.toInt()} / ${plan.fatGrams.toInt()} g")
                    }
                }
                Spacer(Modifier.height(13.dp))
                Text("本次使用", fontSize = 9.sp, color = InkSoft)
                Spacer(Modifier.height(5.dp))
                Column(
                    Modifier.fillMaxWidth().background(White, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp),
                ) {
                    plan.ingredients.forEach { ingredient ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(ingredient.name, fontSize = 10.sp, color = Ink)
                            Text(
                                "${formatPlanAmount(ingredient.amount)}${ingredient.unit}",
                                fontSize = 9.sp,
                                color = InkSoft,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("记录为哪一餐", fontSize = 9.sp, color = InkSoft)
                Spacer(Modifier.height(7.dp))
                MealTypeSwitch(selected = state.mealType, onSelect = onMealTypeChange)
                Spacer(Modifier.height(10.dp))
                PlannerCheckbox(
                    checked = state.recordMeal,
                    text = "记录为${state.mealType.label}",
                    onCheckedChange = onRecordChange,
                )
                Spacer(Modifier.height(7.dp))
                PlannerCheckbox(
                    checked = state.deductInventory,
                    text = "从剩余食材中扣除本次用量",
                    enabled = state.recordMeal,
                    onCheckedChange = onDeductInventoryChange,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onGenerate, modifier = Modifier.weight(1f)) {
                        Text("换一个", color = Ink)
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .background(Ink, RoundedCornerShape(8.dp))
                            .clickable(onClick = onConfirm),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("确认记录", fontSize = 10.sp, color = White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.background(PaperDeep, RoundedCornerShape(8.dp)).padding(10.dp),
    ) {
        Text(label, fontSize = 8.sp, color = InkSoft)
        Spacer(Modifier.height(3.dp))
        Text(value, style = QcText.TileValue, color = Ink)
    }
}

@Composable
private fun PlannerValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 8.sp, color = InkSoft)
        Text(value, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}

@Composable
private fun MealTypeSwitch(selected: MealType, onSelect: (MealType) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MealType.entries.forEach { type ->
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 32.dp)
                    .background(if (selected == type) Ink else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(5.dp))
                    .clickable { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    type.label,
                    fontSize = 9.sp,
                    color = if (selected == type) White else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun PlannerCheckbox(
    checked: Boolean,
    text: String,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
        Text(text, fontSize = 9.sp, color = if (enabled) Ink else InkSoft)
    }
}

private fun formatPlanAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
