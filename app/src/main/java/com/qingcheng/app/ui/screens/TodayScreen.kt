package com.qingcheng.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.domain.EnergyBreakdown
import com.qingcheng.app.domain.EnergyMode
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.domain.ExerciseRecord
import com.qingcheng.app.domain.MealGroup
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.ui.TodayUiState
import com.qingcheng.app.ui.components.BrandTopBar
import com.qingcheng.app.ui.components.ExerciseDetailSheet
import com.qingcheng.app.ui.components.Hairline
import com.qingcheng.app.ui.components.MealHistorySheet
import com.qingcheng.app.ui.components.NutritionSummarySheet
import com.qingcheng.app.ui.components.SectionHead
import com.qingcheng.app.ui.components.VerticalHairline
import com.qingcheng.app.ui.theme.ChartLabel
import com.qingcheng.app.ui.theme.HeroRing
import com.qingcheng.app.ui.theme.GameLime
import com.qingcheng.app.ui.theme.GamePaper
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.InkSubline
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.OnInk16
import com.qingcheng.app.ui.theme.OnInk58
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.RingInner
import com.qingcheng.app.ui.theme.Sky
import com.qingcheng.app.ui.theme.SkyTint
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import com.qingcheng.app.ui.theme.LocalAppTheme
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

@Composable
fun TodayScreen(
    state: TodayUiState,
    healthPermissionGranted: Boolean,
    healthBackgroundGranted: Boolean,
    healthSyncing: Boolean,
    onRequestHealthPermission: () -> Unit,
    onSyncHealth: () -> Unit,
    onOpenHealthSyncSettings: () -> Unit,
    onAddMeal: (MealType) -> Unit,
    onAddExercise: () -> Unit,
    onEditSteps: (Int) -> Unit,
    onResetSteps: () -> Unit,
    onEditWeight: (Double) -> Unit,
    onSaveEnergy: (EnergyMode, Int, Int?) -> Unit,
    onOpenInventory: () -> Unit,
    onPlanMeal: () -> Unit,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    onOpenCalendar: () -> Unit,
    onEditMeal: (MealGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    var stepDialog by remember { mutableStateOf(false) }
    var weightDialog by remember { mutableStateOf(false) }
    var energyDialog by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf<ExerciseRecord?>(null) }
    var mealHistoryType by remember { mutableStateOf<MealType?>(null) }
    var nutritionSheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .background(if (gameTheme) GamePaper else Paper)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 15.dp)) {
            BrandTopBar(
                title = "轻秤",
                leadingIcon = Icons.Filled.Scale,
                trailingIcon = Icons.Filled.Backpack,
                trailingDescription = "食材冰箱",
                onTrailingClick = onOpenInventory,
            )
            Spacer(Modifier.height(8.dp))
            DateNavigator(
                date = state.date,
                onPrevious = onPreviousDate,
                onNext = onNextDate,
                onOpenCalendar = onOpenCalendar,
            )
        }
        EnergyHero(
            state = state,
            accent = if (gameTheme) GameLime else Lime,
            onEditEnergy = { energyDialog = true },
        )
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(18.dp))
            TodayActionsRow(
                weightKg = state.weightKg,
                onLogMeal = { onAddMeal(mealTypeForNow()) },
                onLogWeight = { weightDialog = true },
            )
            Spacer(Modifier.height(24.dp))
            SectionHead(
                title = "今天吃了什么",
                action = "查看营养",
                onActionClick = { nutritionSheetVisible = true },
            )
            Spacer(Modifier.height(2.dp))
            MealList(
                meals = state.meals,
                onOpenHistory = { mealHistoryType = it },
                onAddMeal = onAddMeal,
            )
            Spacer(Modifier.height(18.dp))
            NextMealCard(onClick = onPlanMeal)
            Spacer(Modifier.height(25.dp))
            HealthPanel(
                state = state,
                granted = healthPermissionGranted,
                backgroundGranted = healthBackgroundGranted,
                syncing = healthSyncing,
                onRequestPermission = onRequestHealthPermission,
                onSync = onSyncHealth,
                onOpenHealthSyncSettings = onOpenHealthSyncSettings,
                onAddExercise = onAddExercise,
                onEditSteps = { stepDialog = true },
            )
            Spacer(Modifier.height(16.dp))
            ExerciseLogList(
                exercises = state.exercises,
                onClick = { selectedExercise = it },
            )
        }
    }

    if (stepDialog) {
        NumberDialog(
            title = "调整今日步数",
            initial = state.effectiveSteps.toString(),
            suffix = "步",
            onDismiss = { stepDialog = false },
            onReset = if (state.stepOverride != null) {
                {
                    stepDialog = false
                    onResetSteps()
                }
            } else {
                null
            },
            onConfirm = {
                stepDialog = false
                onEditSteps(it)
            },
        )
    }
    if (weightDialog) {
        DecimalDialog(
            title = "记录今日体重",
            initial = "%.1f".format(Locale.CHINA, state.weightKg),
            suffix = "kg",
            onDismiss = { weightDialog = false },
            onConfirm = {
                weightDialog = false
                onEditWeight(it)
            },
        )
    }
    if (energyDialog) {
        EnergyDialog(
            energy = state.energy,
            onDismiss = { energyDialog = false },
            onConfirm = { mode, adjustment, override ->
                energyDialog = false
                onSaveEnergy(mode, adjustment, override)
            },
        )
    }
    selectedExercise?.let { exercise ->
        ExerciseDetailSheet(
            exercise = exercise,
            onDismiss = { selectedExercise = null },
        )
    }
    mealHistoryType?.let { type ->
        MealHistorySheet(
            mealType = type,
            date = state.date,
            meals = state.meals,
            onEditMeal = { meal ->
                mealHistoryType = null
                onEditMeal(meal)
            },
            onAddMeal = { selectedType ->
                mealHistoryType = null
                onAddMeal(selectedType)
            },
            onDismiss = { mealHistoryType = null },
        )
    }
    if (nutritionSheetVisible) {
        NutritionSummarySheet(
            date = state.date,
            consumedCalories = state.consumedCalories,
            meals = state.meals,
            onDismiss = { nutritionSheetVisible = false },
        )
    }
}

private fun mealTypeForNow(): MealType {
    val hour = LocalTime.now().hour
    return when {
        hour < 10 -> MealType.BREAKFAST
        hour < 15 -> MealType.LUNCH
        hour < 21 -> MealType.DINNER
        else -> MealType.SNACK
    }
}

@Composable
private fun DateNavigator(
    date: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenCalendar: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).border(1.dp, Line, CircleShape).clickable(onClick = onPrevious),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "前一天", modifier = Modifier.size(20.dp), tint = Ink)
        }
        Row(
            Modifier
                .weight(1f)
                .height(48.dp)
                .background(PaperDeep, RoundedCornerShape(9.dp))
                .clickable(onClick = onOpenCalendar),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                date.format(DateTimeFormatter.ofPattern("M月d日 · EEE", Locale.CHINA)),
                fontSize = 13.sp,
                color = Ink,
            )
            Spacer(Modifier.width(7.dp))
            Text(
                when (date) {
                    LocalDate.now() -> "今天"
                    LocalDate.now().minusDays(1) -> "昨天"
                    LocalDate.now().plusDays(1) -> "明天"
                    else -> "已选择"
                },
                fontSize = 11.sp,
                color = InkSoft,
            )
        }
        Box(
            Modifier.size(48.dp).border(1.dp, Line, CircleShape).clickable(onClick = onNext),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "后一天", modifier = Modifier.size(20.dp), tint = Ink)
        }
    }
}

@Composable
private fun NextMealCard(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).background(Lime, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.SoupKitchen, contentDescription = null, modifier = Modifier.size(19.dp), tint = Ink)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("下一餐 · 用现有食材烹饪", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text("结合冰箱库存和今天剩余热量", fontSize = 12.sp, color = InkSoft)
        }
        Box(
            Modifier
                .background(White.copy(alpha = 0.68f), RoundedCornerShape(999.dp))
                .border(1.dp, Ink.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                .padding(horizontal = 7.dp, vertical = 4.dp),
        ) {
            Text("AI", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
        }
    }
}

@Composable
private fun EnergyHero(
    state: TodayUiState,
    accent: Color,
    onEditEnergy: () -> Unit,
) {
    var showDetails by remember { mutableStateOf(false) }
    val isOver = state.consumedCalories > state.targetCalories
    val displayedCalories = if (isOver) {
        state.consumedCalories - state.targetCalories
    } else {
        state.remainingCalories
    }
    val progress = if (state.targetCalories <= 0) {
        0f
    } else {
        (state.consumedCalories.toFloat() / state.targetCalories).coerceIn(0f, 1f)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp))
            .background(accent),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 166.dp),
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    color = HeroRing,
                    radius = 77.dp.toPx(),
                    center = Offset(size.width - 40.dp.toPx(), size.height + 26.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isOver) "已超过目标" else "今天还能摄入",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOver) Color(0xFF8C321F) else Ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            displayedCalories.toString(),
                            style = QcText.HeroNumber,
                            color = Ink,
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("kcal", style = QcText.Unit, modifier = Modifier.padding(bottom = 10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "建议 ${state.targetCalories} · 已摄入 ${state.consumedCalories}",
                        fontSize = 13.sp,
                        color = InkSubline,
                    )
                    Row(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable { showDetails = !showDetails },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("能量构成", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            if (showDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (showDetails) "收起能量构成" else "展开能量构成",
                            modifier = Modifier.size(18.dp),
                            tint = Ink,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                ProgressRing(progress, isOver = isOver)
            }
        }
        if (showDetails) {
            MetricStrip(state, onEditEnergy = onEditEnergy)
        }
    }
}

@Composable
private fun ProgressRing(percent: Float, modifier: Modifier = Modifier, isOver: Boolean = false) {
    Box(modifier.size(106.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = 9.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            drawCircle(
                color = Color.White.copy(alpha = 0.52f),
                radius = radius,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = if (isOver) Tomato else Ink,
                startAngle = -90f,
                sweepAngle = 360f * percent,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Butt),
            )
            drawCircle(color = RingInner, radius = radius - 9.dp.toPx())
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(percent * 100).toInt()}%", style = QcText.RingValue, color = Ink)
            Text("今日进度", fontSize = 10.sp, color = InkSoft)
        }
    }
}

@Composable
private fun MetricStrip(state: TodayUiState, onEditEnergy: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(PaperDeep)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            MetricCell("基础代谢", state.energy.bmrKcal.toString(), Modifier.weight(1f))
            VerticalHairline()
            MetricCell("步数消耗", state.energy.stepKcal.toString(), Modifier.weight(1f))
            VerticalHairline()
            MetricCell("最终消耗", state.energy.finalTotalKcal.toString(), Modifier.weight(1f))
        }
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onEditEnergy)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Tune, contentDescription = null, Modifier.size(16.dp), tint = InkSoft)
            Spacer(Modifier.width(7.dp))
            Text(
                if (state.energy.mode == EnergyMode.AUTO_ADJUSTED) {
                    "自动 + 调整 ${signedKcal(state.energy.adjustmentKcal)}"
                } else {
                    "手动覆盖 ${state.energy.finalTotalKcal} kcal"
                },
                fontSize = 13.sp,
                color = InkSoft,
                modifier = Modifier.weight(1f),
            )
            Text("调整", fontSize = 13.sp, color = Ink)
            Icon(Icons.Filled.ChevronRight, contentDescription = null, Modifier.size(16.dp), tint = Ink)
        }
        Hairline()
    }
}

private fun signedKcal(value: Int): String = if (value >= 0) "+$value" else value.toString()

@Composable
private fun MetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(top = 15.dp, bottom = 14.dp, start = 4.dp, end = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, fontSize = 12.sp, color = InkSoft)
        Spacer(Modifier.height(4.dp))
        Text(value, style = QcText.MetricValue, color = Ink)
    }
}

@Composable
private fun TodayActionsRow(
    weightKg: Double,
    onLogMeal: () -> Unit,
    onLogWeight: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier
                .weight(1.12f)
                .heightIn(min = 76.dp)
                .background(White, RoundedCornerShape(8.dp))
                .border(1.dp, Ink, RoundedCornerShape(8.dp))
                .clickable(onClick = onLogMeal)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(38.dp).background(Tomato, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.RestaurantMenu,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = White,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("记一餐", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "输入吃了什么",
                    fontSize = 11.sp,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            Modifier
                .weight(0.88f)
                .heightIn(min = 76.dp)
                .background(White, RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .clickable(onClick = onLogWeight)
                .padding(horizontal = 11.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(38.dp).background(SkyTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.MonitorWeight,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = Sky,
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text("记体重", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "%.1f kg".format(Locale.CHINA, weightKg),
                    fontSize = 11.sp,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private data class MealVisual(
    val icon: ImageVector,
)

private val mealVisuals = mapOf(
    MealType.BREAKFAST to MealVisual(Icons.Filled.WbTwilight),
    MealType.LUNCH to MealVisual(Icons.Filled.LightMode),
    MealType.DINNER to MealVisual(Icons.Filled.NightsStay),
    MealType.SNACK to MealVisual(Icons.Filled.Cookie),
)

@Composable
private fun MealList(
    meals: List<MealGroup>,
    onOpenHistory: (MealType) -> Unit,
    onAddMeal: (MealType) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Hairline(color = Ink)
        MealType.entries.forEach { type ->
            val groups = meals.filter { it.type == type }
            val firstGroup = groups.firstOrNull()
            val description = when {
                firstGroup == null -> "还没有记录"
                groups.size > 1 -> {
                    val firstName = firstGroup.items.firstOrNull()?.name
                        ?: firstGroup.rawText.ifBlank { "已记录" }
                    "$firstName 等 ${groups.size} 条"
                }

                else -> firstGroup.items.joinToString(" · ") { it.name }
                    .ifBlank { firstGroup.rawText }
                    .ifBlank { "已记录" }
            }
            val calories = groups.sumOf { it.calories }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 78.dp).padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clickable { onOpenHistory(type) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(40.dp).background(PaperDeep, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            mealVisuals.getValue(type).icon,
                            contentDescription = null,
                            Modifier.size(19.dp),
                            tint = Ink,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(type.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            description,
                            fontSize = 12.sp,
                            color = InkSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            calories.toString(),
                            style = QcText.MetricValue.copy(fontSize = 21.sp),
                            color = Ink,
                        )
                        Text("KCAL", fontSize = 10.sp, color = InkSoft)
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier
                        .size(48.dp)
                        .border(1.dp, Line, CircleShape)
                        .clickable { onAddMeal(type) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "添加${type.label}", Modifier.size(18.dp), tint = Ink)
                }
            }
            Hairline()
        }
    }
}

@Composable
private fun HealthPanel(
    state: TodayUiState,
    granted: Boolean,
    backgroundGranted: Boolean,
    syncing: Boolean,
    onRequestPermission: () -> Unit,
    onSync: () -> Unit,
    onOpenHealthSyncSettings: () -> Unit,
    onAddExercise: () -> Unit,
    onEditSteps: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Ink),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Lime.copy(alpha = 0.13f),
                radius = 64.dp.toPx(),
                center = Offset(size.width - 12.dp.toPx(), 8.dp.toPx()),
                style = Stroke(width = 28.dp.toPx()),
            )
        }
        Column(Modifier.fillMaxWidth().padding(17.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("活动与消耗", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = White)
                Row(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable {
                            if (granted) onSync() else onRequestPermission()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = null,
                        Modifier.size(16.dp),
                        tint = Lime,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        when {
                            syncing -> "同步中"
                            granted -> "同步"
                            else -> "连接步数"
                        },
                        fontSize = 12.sp,
                        color = Lime,
                    )
                }
            }
            Spacer(Modifier.height(17.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                HealthStat("今日步数", state.effectiveSteps.toString(), Modifier.weight(1.2f), onClick = onEditSteps)
                VerticalHairline(color = OnInk16)
                HealthStat("步数消耗", state.energy.stepKcal.toString(), Modifier.weight(1f), leading = true)
                VerticalHairline(color = OnInk16)
                HealthStat("运动消耗", state.energy.exerciseKcal.toString(), Modifier.weight(1f), leading = true)
            }
            if (state.stepOverride != null) {
                Spacer(Modifier.height(9.dp))
                Text(
                    "原始步数 ${state.importedSteps}，已手动调整",
                    fontSize = 11.sp,
                    color = OnInk58,
                )
            }
            if (!granted) {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "只读取手机步数，不读取其他健康数据",
                        fontSize = 11.sp,
                        color = OnInk58,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onRequestPermission)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("去授权", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Lime)
                    }
                }
            }
            if (granted && !backgroundGranted) {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("后台读取未开启", fontSize = 11.sp, color = OnInk58, modifier = Modifier.weight(1f))
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onRequestPermission)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("重新授权", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Lime)
                    }
                }
            }
            if (granted && state.effectiveSteps == 0 && state.stepOverride == null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "未收到系统健康应用步数",
                        fontSize = 11.sp,
                        color = OnInk58,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenHealthSyncSettings)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("去开启同步", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Lime)
                    }
                }
            }
            Spacer(Modifier.height(13.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(OnInk16, RoundedCornerShape(7.dp))
                    .clickable(onClick = onAddExercise),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.DirectionsRun, contentDescription = null, Modifier.size(16.dp), tint = White)
                Spacer(Modifier.width(7.dp))
                Text("记录运动", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = White)
            }
        }
    }
}

@Composable
private fun ExerciseLogList(
    exercises: List<ExerciseRecord>,
    onClick: (ExerciseRecord) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("运动明细", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(
                "${exercises.size} 条",
                fontSize = 12.sp,
                color = InkSoft,
            )
        }
        Hairline()
        if (exercises.isEmpty()) {
            Text(
                "今天还没有运动记录",
                fontSize = 12.sp,
                color = InkSoft,
                modifier = Modifier.padding(vertical = 15.dp),
            )
            Hairline()
        } else {
            exercises.forEach { exercise ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .clickable { onClick(exercise) }
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(36.dp).background(PaperDeep, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.DirectionsRun,
                            contentDescription = null,
                            Modifier.size(18.dp),
                            tint = Ink,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            exercise.type,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            ExerciseCatalog.metricSummary(exercise.metrics),
                            fontSize = 12.sp,
                            color = InkSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("${exercise.calories}", style = QcText.MetricValue, color = Ink)
                    Spacer(Modifier.width(3.dp))
                    Text("kcal", fontSize = 10.sp, color = InkSoft)
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        Modifier.size(16.dp),
                        tint = ChartLabel,
                    )
                }
                Hairline()
            }
        }
    }
}

@Composable
private fun HealthStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leading: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier
            .padding(start = if (leading) 10.dp else 0.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
    ) {
        Text(value, style = QcText.BigValue, color = White)
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 11.sp, color = OnInk58)
    }
}

@Composable
private fun NumberDialog(
    title: String,
    initial: String,
    suffix: String,
    onDismiss: () -> Unit,
    onReset: (() -> Unit)? = null,
    onConfirm: (Int) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.filter(Char::isDigit) },
                label = { Text(suffix) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    value.toIntOrNull()?.let(onConfirm)
                },
            ) { Text("保存") }
        },
        dismissButton = {
            Row {
                if (onReset != null) {
                    TextButton(onClick = onReset) { Text("恢复自动") }
                }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
    )
}

@Composable
private fun DecimalDialog(
    title: String,
    initial: String,
    suffix: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { input ->
                    value = input.filterIndexed { index, char ->
                        char.isDigit() || (char == '.' && index > 0 && input.count { it == '.' } <= 1)
                    }
                },
                label = { Text(suffix) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    value.toDoubleOrNull()?.let(onConfirm)
                },
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
private fun EnergyDialog(
    energy: EnergyBreakdown,
    onDismiss: () -> Unit,
    onConfirm: (EnergyMode, Int, Int?) -> Unit,
) {
    var mode by remember { mutableStateOf(energy.mode) }
    var adjustment by remember { mutableStateOf(energy.adjustmentKcal.toString()) }
    var override by remember {
        mutableStateOf((energy.manualOverrideKcal ?: energy.autoTotalKcal).toString())
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("每日消耗口径") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "自动计算：基础代谢 ${energy.bmrKcal} + 步数 ${energy.stepKcal} + 运动 ${energy.exerciseKcal} = ${energy.autoTotalKcal}",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = InkSoft,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnergyMode.entries.forEach { option ->
                        val selected = mode == option
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .background(if (selected) Ink else White, RoundedCornerShape(8.dp))
                                .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(8.dp))
                                .clickable { mode = option },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(option.label, fontSize = 13.sp, color = if (selected) White else Ink)
                        }
                    }
                }
                if (mode == EnergyMode.AUTO_ADJUSTED) {
                    OutlinedTextField(
                        value = adjustment,
                        onValueChange = { input ->
                            adjustment = input.filterIndexed { index, c ->
                                c.isDigit() || (c == '-' && index == 0)
                            }
                        },
                        label = { Text("调整 kcal，可填负数") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                } else {
                    OutlinedTextField(
                        value = override,
                        onValueChange = { override = it.filter(Char::isDigit) },
                        label = { Text("手动总消耗 kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        mode,
                        adjustment.toIntOrNull() ?: 0,
                        override.toIntOrNull(),
                    )
                },
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}
