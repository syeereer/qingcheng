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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.MealGroup
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.White
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MealHistorySheet(
    mealType: MealType,
    date: LocalDate,
    meals: List<MealGroup>,
    onEditMeal: (MealGroup) -> Unit,
    onAddMeal: (MealType) -> Unit,
    onDismiss: () -> Unit,
) {
    val groups = meals.filter { it.type == mealType }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, bottom = 26.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${mealType.label}记录",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${mealDateLabel(date)} · 共 ${groups.size} 条",
                        fontSize = 12.sp,
                        color = InkSoft,
                    )
                }
                SheetCloseButton(onDismiss)
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(8.dp))
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text("这一餐合计", fontSize = 13.sp, color = InkSoft)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        groups.sumOf { it.calories }.toString(),
                        style = QcText.MetricValue.copy(fontSize = 24.sp),
                        color = Ink,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("kcal", fontSize = 11.sp, color = InkSoft)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (groups.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(PaperDeep, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 26.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${mealDateLabel(date)}还没有${mealType.label}记录，点下方按钮补一份。",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = InkSoft,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                groups.forEachIndexed { index, group ->
                    if (index > 0) Spacer(Modifier.height(9.dp))
                    MealHistoryCard(
                        group = group,
                        onEdit = { onEditMeal(group) },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Ink, RoundedCornerShape(8.dp))
                    .clickable { onAddMeal(mealType) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp), tint = White)
                Spacer(Modifier.width(6.dp))
                Text(
                    "添加${mealType.label}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = White,
                )
            }
        }
    }
}

@Composable
private fun MealHistoryCard(
    group: MealGroup,
    onEdit: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(13.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    group.rawText.ifBlank { group.items.joinToString("、") { it.name } },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (group.items.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        group.items.joinToString(" · ") { "${it.name} ${it.amountText}".trim() },
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = InkSoft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    group.calories.toString(),
                    style = QcText.MetricValue.copy(fontSize = 19.sp),
                    color = Ink,
                )
                Text("kcal", fontSize = 10.sp, color = InkSoft)
            }
        }
        if (group.ingredients.isNotEmpty()) {
            Spacer(Modifier.height(9.dp))
            Text(
                group.ingredients.joinToString(" · ") {
                    "${it.name} ${formatAmount(it.amount)}${it.unit}"
                },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = InkSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Paper, RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .clickable(onClick = onEdit),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null, Modifier.size(16.dp), tint = Ink)
            Spacer(Modifier.width(6.dp))
            Text("修改这条", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        }
    }
}

@Composable
fun NutritionSummarySheet(
    date: LocalDate,
    consumedCalories: Int,
    meals: List<MealGroup>,
    onDismiss: () -> Unit,
) {
    val items = meals.flatMap { it.items }
    val protein = items.sumOf { it.proteinGrams }
    val carbs = items.sumOf { it.carbsGrams }
    val fat = items.sumOf { it.fatGrams }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, bottom = 26.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("营养明细", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text(mealDateLabel(date), fontSize = 12.sp, color = InkSoft)
                }
                SheetCloseButton(onDismiss)
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Lime, RoundedCornerShape(8.dp))
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text("当日摄入", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        consumedCalories.toString(),
                        style = QcText.MetricValue.copy(fontSize = 25.sp),
                        color = Ink,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("kcal", fontSize = 11.sp, color = Ink)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NutritionMacroCell("蛋白质", protein, "g", Modifier.weight(1f))
                NutritionMacroCell("碳水", carbs, "g", Modifier.weight(1f))
                NutritionMacroCell("脂肪", fat, "g", Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Hairline()
            MealType.entries.forEach { type ->
                val groups = meals.filter { it.type == type }
                val mealItems = groups.flatMap { it.items }
                val mealProtein = mealItems.sumOf { it.proteinGrams }
                val mealCarbs = mealItems.sumOf { it.carbsGrams }
                val mealFat = mealItems.sumOf { it.fatGrams }
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(type.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (groups.isEmpty()) {
                                "还没有记录"
                            } else {
                                "蛋白质 ${mealProtein.toInt()} g · 碳水 ${mealCarbs.toInt()} g · 脂肪 ${mealFat.toInt()} g"
                            },
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${groups.sumOf { it.calories }} kcal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                    )
                }
                Hairline()
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "按已记录餐次和常见食材估算，菜品或份量变化后会自动更新。",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = InkSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(8.dp))
                    .padding(11.dp),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(White, RoundedCornerShape(8.dp))
                    .border(1.dp, Line, RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("关闭", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            }
        }
    }
}

@Composable
private fun NutritionMacroCell(
    label: String,
    value: Double,
    unit: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, fontSize = 12.sp, color = InkSoft)
        Spacer(Modifier.height(5.dp))
        Text(
            value.toInt().toString(),
            style = QcText.TileValue.copy(fontSize = 23.sp),
            color = Ink,
        )
        Text(unit, fontSize = 10.sp, color = InkSoft)
    }
}

@Composable
private fun SheetCloseButton(onDismiss: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .border(1.dp, Line, CircleShape)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Close, contentDescription = "关闭", Modifier.size(18.dp), tint = Ink)
    }
}

private fun mealDateLabel(date: LocalDate): String {
    val today = LocalDate.now()
    val relative = when (date) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        today.plusDays(1) -> "明天"
        else -> null
    }
    val formatted = date.format(DateTimeFormatter.ofPattern("M月d日 · EEE", Locale.CHINA))
    return listOfNotNull(relative, formatted).joinToString(" · ")
}

private fun formatAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(Locale.CHINA, value)
