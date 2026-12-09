package com.qingcheng.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.domain.InventoryItem
import com.qingcheng.app.domain.MealPlanOption
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.ui.MealPlannerState
import com.qingcheng.app.ui.theme.GameInk
import com.qingcheng.app.ui.theme.GamePaper
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.LocalAppTheme
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White

@Composable
fun MealPlannerScreen(
    state: MealPlannerState,
    inventory: List<InventoryItem>,
    remainingCalories: Int,
    targetCalories: Int,
    onBack: () -> Unit,
    onOpenInventory: () -> Unit,
    onPreferenceTextChange: (String) -> Unit,
    onInventoryOnlyChange: (Boolean) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onGenerate: () -> Unit,
    onSelectOption: (String) -> Unit,
    onRefinementChange: (String) -> Unit,
    onRefine: () -> Unit,
    onRecordChange: (Boolean) -> Unit,
    onDeductInventoryChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    val ink = if (gameTheme) GameInk else Ink
    val paper = if (gameTheme) GamePaper else Paper
    BackHandler(onBack = onBack)

    Column(
        modifier
            .fillMaxSize()
            .background(paper)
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = ink)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("按食材配一餐", style = QcText.ScreenTitle, color = ink)
                Text("先定条件，再看 AI 给出的多套成品菜", fontSize = 9.sp, color = InkSoft)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(38.dp)
                    .background(PaperDeep, CircleShape)
                    .clickable(onClick = onOpenInventory),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Backpack, contentDescription = "查看和编辑食材库存", tint = ink)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PlannerMetric("今日剩余", remainingCalories.toString(), Modifier.weight(1f))
                PlannerMetric("建议摄入", targetCalories.toString(), Modifier.weight(1f))
                PlannerMetric("当前库存", inventory.size.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))

            if (state.options.isEmpty()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("现有食材", fontSize = 9.sp, color = InkSoft)
                    Spacer(Modifier.weight(1f))
                    Text("已自动读取", fontSize = 8.sp, color = InkSoft)
                }
                Spacer(Modifier.height(7.dp))
                PlannerInventoryStrip(inventory = inventory, onOpenInventory = onOpenInventory)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.preferenceText,
                    onValueChange = onPreferenceTextChange,
                    label = { Text("今天更想吃什么 / 不想吃什么（可选）") },
                    placeholder = { Text("例如：想吃清淡一点，不想吃西兰花") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(13.dp))
                Text("生成条件", fontSize = 9.sp, color = InkSoft)
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    PlannerSourceChoice(
                        text = "只使用现有库存",
                        subtitle = "不补充库存外食材",
                        selected = state.inventoryOnly,
                        onClick = { onInventoryOnlyChange(true) },
                        modifier = Modifier.weight(1f),
                    )
                    PlannerSourceChoice(
                        text = "允许补充食材",
                        subtitle = "可加葱、蒜或调料",
                        selected = !state.inventoryOnly,
                        onClick = { onInventoryOnlyChange(false) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(13.dp))
                Text("记录为哪一餐", fontSize = 9.sp, color = InkSoft)
                Spacer(Modifier.height(7.dp))
                MealTypeSwitch(selected = state.mealType, onSelect = onMealTypeChange)
                state.error?.let {
                    Spacer(Modifier.height(9.dp))
                    Text(it, fontSize = 9.sp, color = Tomato)
                }
                Spacer(Modifier.height(15.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .background(ink, RoundedCornerShape(8.dp))
                        .clickable(enabled = !state.loading) {
                            if (inventory.isEmpty()) onOpenInventory() else onGenerate()
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.loading) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(if (state.loading) "正在生成组合" else "生成多套搭配", fontSize = 11.sp, color = White)
                }
                Spacer(Modifier.height(9.dp))
                Text(
                    "AI 会按今日热量给出多套成品菜组合；一套可能只有一道菜，也可能有多道菜。",
                    fontSize = 8.sp,
                    lineHeight = 14.sp,
                    color = InkSoft,
                )
            } else {
                Text("AI 菜品组合", style = QcText.Kicker)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("选一套搭配", style = QcText.ScreenTitle, color = ink)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .background(Lime, RoundedCornerShape(999.dp))
                            .border(1.dp, ink, RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text("${state.options.size} 套", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ink)
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text("优先匹配今日剩余热量，菜的数量不固定。", fontSize = 9.sp, color = InkSoft)
                Text(
                    "本次条件：${if (state.inventoryOnly) "只使用现有库存" else "允许补充少量库存外食材"}",
                    fontSize = 8.sp,
                    color = ink,
                )
                if (state.preferenceText.isNotBlank()) {
                    Text("本次偏好：${state.preferenceText}", fontSize = 8.sp, color = InkSoft)
                }
                Spacer(Modifier.height(12.dp))
                state.options.forEach { option ->
                    PlannerOptionCard(
                        option = option,
                        selected = option.id == state.selectedOptionId,
                        onClick = { onSelectOption(option.id) },
                    )
                    Spacer(Modifier.height(9.dp))
                }
                val selected = state.options.firstOrNull { it.id == state.selectedOptionId }
                    ?: state.options.first()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(PaperDeep, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("当前选择", fontSize = 8.sp, color = InkSoft)
                        Text(selected.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ink)
                    }
                    Text("${selected.calories} kcal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink)
                }
                Spacer(Modifier.height(13.dp))
                Text("继续调整这套", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ink)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(
                        value = state.refinementText,
                        onValueChange = onRefinementChange,
                        placeholder = { Text("例如：不要西兰花，换成生菜") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onRefine,
                        enabled = !state.refining,
                        modifier = Modifier.heightIn(min = 52.dp),
                    ) {
                        if (state.refining) {
                            CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp)
                        } else {
                            Text("调整", fontSize = 9.sp, color = ink)
                        }
                    }
                }
                Text("可以继续改菜、口味或做法，调整后仍按今日热量目标控制。", fontSize = 8.sp, color = InkSoft)
                Spacer(Modifier.height(13.dp))
                Text("记录为哪一餐", fontSize = 9.sp, color = InkSoft)
                Spacer(Modifier.height(7.dp))
                MealTypeSwitch(selected = state.mealType, onSelect = onMealTypeChange)
                Spacer(Modifier.height(9.dp))
                PlannerCheckbox(
                    checked = state.recordMeal,
                    text = "记录为${state.mealType.label}",
                    onCheckedChange = onRecordChange,
                )
                Spacer(Modifier.height(7.dp))
                PlannerCheckbox(
                    checked = state.deductInventory,
                    text = "从库存中扣除这套可用的食材",
                    enabled = state.recordMeal,
                    onCheckedChange = onDeductInventoryChange,
                )
                state.error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, fontSize = 9.sp, color = Tomato)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onGenerate, modifier = Modifier.weight(1f), enabled = !state.loading) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("换一批", color = ink)
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .background(ink, RoundedCornerShape(8.dp))
                            .clickable(onClick = onConfirm),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("记录这套", fontSize = 10.sp, color = White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerInventoryStrip(
    inventory: List<InventoryItem>,
    onOpenInventory: () -> Unit,
) {
    if (inventory.isEmpty()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(PaperDeep, RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenInventory)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("库存里还没有食材，先添加食材", fontSize = 9.sp, color = InkSoft)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.Backpack, contentDescription = null, tint = Ink, modifier = Modifier.size(16.dp))
        }
        return
    }

    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        inventory.forEach { item ->
            Row(
                Modifier
                    .background(White, RoundedCornerShape(999.dp))
                    .border(1.dp, Line, RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(item.name, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.width(4.dp))
                Text(
                    "${formatPlannerAmount(item.amount)}${item.unit}",
                    fontSize = 8.sp,
                    color = InkSoft,
                )
            }
        }
    }
}

@Composable
private fun PlannerOptionCard(
    option: MealPlanOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) Ink else Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(if (selected) 11.dp else 12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(17.dp)
                    .background(if (selected) Ink else White, CircleShape)
                    .border(1.dp, if (selected) Ink else Line, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(Modifier.size(6.dp).background(Lime, CircleShape))
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(option.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(option.description, fontSize = 8.sp, lineHeight = 13.sp, color = InkSoft)
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .background(
                            if (option.extras.isEmpty()) Lime.copy(alpha = 0.35f) else Tomato.copy(alpha = 0.12f),
                            RoundedCornerShape(999.dp),
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                ) {
                    Text(
                        if (option.extras.isEmpty()) "库存完整" else "需补充 ${option.extras.size} 项",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (option.extras.isEmpty()) Ink else Tomato,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(option.calories.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("kcal", fontSize = 7.sp, color = InkSoft)
            }
        }
        Spacer(Modifier.height(9.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        option.dishes.forEach { dish ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(dish.name, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Text("${dish.portion} · ${dish.calories} kcal", fontSize = 8.sp, color = InkSoft)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line.copy(alpha = 0.45f)))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("蛋白 ${option.proteinGrams.toInt()} g", fontSize = 8.sp, color = InkSoft)
            Text("碳水 ${option.carbsGrams.toInt()} g", fontSize = 8.sp, color = InkSoft)
            Text("脂肪 ${option.fatGrams.toInt()} g", fontSize = 8.sp, color = InkSoft)
        }
        if (option.extras.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("需补充：${option.extras.joinToString("、")}", fontSize = 8.sp, color = Tomato)
        }
    }
}

@Composable
private fun PlannerSourceChoice(
    text: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .heightIn(min = 62.dp)
            .background(if (selected) Lime.copy(alpha = 0.25f) else White, RoundedCornerShape(8.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) Ink else Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(if (selected) 9.dp else 10.dp),
    ) {
        Text(text, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, fontSize = 7.sp, lineHeight = 12.sp, color = InkSoft)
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
                    .background(if (selected == type) Ink else Color.Transparent, RoundedCornerShape(5.dp))
                    .clickable { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(type.label, fontSize = 9.sp, color = if (selected == type) White else InkSoft)
            }
        }
    }
}

private fun formatPlannerAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)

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
