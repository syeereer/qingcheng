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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.MealItemEstimate
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.ui.ExerciseSheetState
import com.qingcheng.app.ui.MealIngredientDraft
import com.qingcheng.app.ui.MealSheetState
import com.qingcheng.app.ui.theme.DisplayFamily
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MealEntrySheet(
    state: MealSheetState,
    onTextChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onEstimate: () -> Unit,
    onManual: () -> Unit,
    onReturnToInput: () -> Unit,
    onCaloriesChange: (String) -> Unit,
    onAddMealItem: () -> Unit,
    onRemoveMealItem: (Int) -> Unit,
    onMealItemNameChange: (Int, String) -> Unit,
    onMealItemPortionChange: (Int, String) -> Unit,
    onMealItemCaloriesChange: (Int, String) -> Unit,
    onAddIngredient: () -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onIngredientNameChange: (String, String) -> Unit,
    onIngredientAmountChange: (String, String) -> Unit,
    onIngredientUnitChange: (String, String) -> Unit,
    onIngredientGramsChange: (String, String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    var ingredientsExpanded by remember(state.editingMealId) { mutableStateOf(false) }
    LaunchedEffect(state.manualMode, state.legacyNeedsReview) {
        if (state.manualMode || state.legacyNeedsReview) {
            ingredientsExpanded = true
        }
    }
    LaunchedEffect(state.error) {
        val message = state.error.orEmpty()
        if (message.contains("食材") || message.contains("克数")) {
            ingredientsExpanded = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        val inputStage = state.estimate == null && !state.manualMode
        Column(
            Modifier
                .fillMaxWidth()
                .then(if (inputStage) Modifier else Modifier.fillMaxHeight(0.92f))
                .imePadding(),
        ) {
            Column(Modifier.padding(horizontal = 18.dp)) {
                SheetHeader(
                    title = when {
                        state.editingMealId != null -> "修改${state.mealType.label}"
                        state.estimate != null -> "核对这一餐"
                        state.manualMode -> "手动录入"
                        else -> "记一餐"
                    },
                    onDismiss = onDismiss,
                )
                Spacer(Modifier.height(10.dp))
                MealDateContext(state.date)
                Spacer(Modifier.height(10.dp))
                MealTypeSwitch(state.mealType, onSelect = onMealTypeChange)
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .then(if (inputStage) Modifier.fillMaxWidth() else Modifier.weight(1f))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
            ) {
                when {
                    state.estimate != null -> MealEstimateStage(
                        state = state,
                        ingredientsExpanded = ingredientsExpanded,
                        onToggleIngredients = { ingredientsExpanded = !ingredientsExpanded },
                        onAddMealItem = onAddMealItem,
                        onRemoveMealItem = onRemoveMealItem,
                        onMealItemNameChange = onMealItemNameChange,
                        onMealItemPortionChange = onMealItemPortionChange,
                        onMealItemCaloriesChange = onMealItemCaloriesChange,
                        onReestimate = onEstimate,
                        onAddIngredient = onAddIngredient,
                        onRemoveIngredient = onRemoveIngredient,
                        onIngredientNameChange = onIngredientNameChange,
                        onIngredientAmountChange = onIngredientAmountChange,
                        onIngredientUnitChange = onIngredientUnitChange,
                        onIngredientGramsChange = onIngredientGramsChange,
                    )

                    state.manualMode -> MealManualStage(
                        state = state,
                        ingredientsExpanded = ingredientsExpanded,
                        onTextChange = onTextChange,
                        onCaloriesChange = onCaloriesChange,
                        onToggleIngredients = { ingredientsExpanded = !ingredientsExpanded },
                        onReestimate = onEstimate,
                        onAddIngredient = onAddIngredient,
                        onRemoveIngredient = onRemoveIngredient,
                        onIngredientNameChange = onIngredientNameChange,
                        onIngredientAmountChange = onIngredientAmountChange,
                        onIngredientUnitChange = onIngredientUnitChange,
                        onIngredientGramsChange = onIngredientGramsChange,
                    )

                    else -> MealInputStage(
                        rawText = state.rawText,
                        onTextChange = onTextChange,
                    )
                }
            }
            state.error?.let { message ->
                Text(
                    message,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Tomato,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                )
            }
            MealSheetFooter(
                state = state,
                onEstimate = onEstimate,
                onManual = onManual,
                onReturnToInput = onReturnToInput,
                onConfirm = onConfirm,
            )
        }
    }
}

@Composable
private fun MealDateContext(date: LocalDate) {
    val today = LocalDate.now()
    val relative = when (date) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        today.plusDays(1) -> "明天"
        else -> null
    }
    val prefix = if (date.isBefore(today)) "补记到" else "记录到"
    val formatted = date.format(DateTimeFormatter.ofPattern("M月d日 · EEE", Locale.CHINA))
    val dateText = listOfNotNull(relative, formatted).joinToString(" · ")
    val backfill = date.isBefore(today)
    Row(
        Modifier
            .fillMaxWidth()
            .background(
                if (backfill) Lime.copy(alpha = 0.24f) else PaperDeep,
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (backfill) Ink else Line,
                RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            "$prefix $dateText",
            fontSize = 13.sp,
            fontWeight = if (backfill) FontWeight.SemiBold else FontWeight.Normal,
            color = if (backfill) Ink else InkSoft,
        )
    }
}

@Composable
private fun MealTypeSwitch(
    selected: MealType,
    onSelect: (MealType) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MealType.entries.forEach { type ->
            val active = type == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(
                        if (active) Ink else androidx.compose.ui.graphics.Color.Transparent,
                        RoundedCornerShape(6.dp),
                    )
                    .clickable { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    type.label,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) White else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun MealInputStage(
    rawText: String,
    onTextChange: (String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = rawText,
            onValueChange = onTextChange,
            label = { Text("吃了什么、吃了多少") },
            placeholder = { Text("例如：半碗米饭、一份番茄炒蛋和一杯无糖豆浆") },
            minLines = 4,
            shape = RoundedCornerShape(8.dp),
            textStyle = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(9.dp))
        Text(
            "先描述这一餐，下一步核对菜品、份量和食材。",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = InkSoft,
        )
    }
}

@Composable
private fun MealEstimateStage(
    state: MealSheetState,
    ingredientsExpanded: Boolean,
    onToggleIngredients: () -> Unit,
    onAddMealItem: () -> Unit,
    onRemoveMealItem: (Int) -> Unit,
    onMealItemNameChange: (Int, String) -> Unit,
    onMealItemPortionChange: (Int, String) -> Unit,
    onMealItemCaloriesChange: (Int, String) -> Unit,
    onReestimate: () -> Unit,
    onAddIngredient: () -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onIngredientNameChange: (String, String) -> Unit,
    onIngredientAmountChange: (String, String) -> Unit,
    onIngredientUnitChange: (String, String) -> Unit,
    onIngredientGramsChange: (String, String) -> Unit,
) {
    val estimate = state.estimate ?: return
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("菜品与热量", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text("可调整估算", fontSize = 12.sp, color = InkSoft)
        }
        Spacer(Modifier.height(8.dp))
        estimate.items.forEachIndexed { index, item ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            MealItemEditorCard(
                item = item,
                index = index,
                canRemove = estimate.items.size > 1,
                onNameChange = onMealItemNameChange,
                onPortionChange = onMealItemPortionChange,
                onCaloriesChange = onMealItemCaloriesChange,
                onRemove = onRemoveMealItem,
            )
        }
        Spacer(Modifier.height(8.dp))
        AddOutlineButton(text = "加一道菜", onClick = onAddMealItem)
        if (estimate.assumptions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                estimate.assumptions.joinToString("；"),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = InkSoft,
            )
        }
        Spacer(Modifier.height(12.dp))
        IngredientDetailsCard(
            ingredients = state.ingredients,
            legacyNeedsReview = state.legacyNeedsReview,
            expanded = ingredientsExpanded,
            onToggle = onToggleIngredients,
            onReestimate = onReestimate,
            onAdd = onAddIngredient,
            onRemove = onRemoveIngredient,
            onNameChange = onIngredientNameChange,
            onAmountChange = onIngredientAmountChange,
            onUnitChange = onIngredientUnitChange,
            onGramsChange = onIngredientGramsChange,
        )
        Spacer(Modifier.height(12.dp))
        MealEstimateNote()
    }
}

@Composable
private fun MealManualStage(
    state: MealSheetState,
    ingredientsExpanded: Boolean,
    onTextChange: (String) -> Unit,
    onCaloriesChange: (String) -> Unit,
    onToggleIngredients: () -> Unit,
    onReestimate: () -> Unit,
    onAddIngredient: () -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onIngredientNameChange: (String, String) -> Unit,
    onIngredientAmountChange: (String, String) -> Unit,
    onIngredientUnitChange: (String, String) -> Unit,
    onIngredientGramsChange: (String, String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = state.rawText,
            onValueChange = onTextChange,
            label = { Text("吃了什么（可选）") },
            minLines = 2,
            shape = RoundedCornerShape(8.dp),
            textStyle = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.editedCalories,
            onValueChange = onCaloriesChange,
            label = { Text("总热量 kcal") },
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = TextStyle(fontSize = 15.sp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        IngredientDetailsCard(
            ingredients = state.ingredients,
            legacyNeedsReview = state.legacyNeedsReview,
            expanded = ingredientsExpanded,
            onToggle = onToggleIngredients,
            onReestimate = onReestimate,
            onAdd = onAddIngredient,
            onRemove = onRemoveIngredient,
            onNameChange = onIngredientNameChange,
            onAmountChange = onIngredientAmountChange,
            onUnitChange = onIngredientUnitChange,
            onGramsChange = onIngredientGramsChange,
        )
        Spacer(Modifier.height(12.dp))
        MealEstimateNote()
    }
}

@Composable
private fun MealItemEditorCard(
    item: MealItemEstimate,
    index: Int,
    canRemove: Boolean,
    onNameChange: (Int, String) -> Unit,
    onPortionChange: (Int, String) -> Unit,
    onCaloriesChange: (Int, String) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = item.name,
                onValueChange = { onNameChange(index, it) },
                label = { Text("菜品") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            OutlinedTextField(
                value = item.calories.takeIf { it > 0 }?.toString().orEmpty(),
                onValueChange = { onCaloriesChange(index, it) },
                label = { Text("kcal") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier.width(84.dp),
            )
            if (canRemove) {
                Spacer(Modifier.width(2.dp))
                Box(
                    Modifier
                        .size(48.dp)
                        .clickable { onRemove(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "删除第 ${index + 1} 道菜",
                        tint = InkSoft,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = item.amountText,
            onValueChange = { onPortionChange(index, it) },
            label = { Text("份量") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            textStyle = TextStyle(fontSize = 14.sp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun IngredientDetailsCard(
    ingredients: List<MealIngredientDraft>,
    legacyNeedsReview: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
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
            .border(1.dp, Ink, RoundedCornerShape(8.dp)),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("INGREDIENTS", style = QcText.Kicker)
                Spacer(Modifier.height(2.dp))
                Text(
                    "食材明细",
                    fontFamily = DisplayFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .background(Lime, RoundedCornerShape(999.dp))
                        .border(1.dp, Ink, RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text(
                        "${ingredients.size} 项食材",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "收起食材明细" else "展开食材明细",
                    tint = InkSoft,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (expanded) {
            Hairline(color = Line)
            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                Text(
                    "识别不准可以直接改。这里按食材和用量保存，之后才能汇总鸡蛋、面条等摄入量。",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = InkSoft,
                )
                if (legacyNeedsReview) {
                    Spacer(Modifier.height(9.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(PaperDeep, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "这是旧记录，还没有食材明细，补全后才会进入饮食统计。",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Tomato,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            Modifier
                                .heightIn(min = 48.dp)
                                .clickable(onClick = onReestimate)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "重新识别",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink,
                            )
                        }
                    }
                }
                if (ingredients.isEmpty()) {
                    Spacer(Modifier.height(9.dp))
                    Text("至少补一种食材后才能保存。", fontSize = 12.sp, color = Tomato)
                }
                ingredients.forEachIndexed { index, ingredient ->
                    if (index > 0) {
                        Spacer(Modifier.height(8.dp))
                        Hairline(color = Line.copy(alpha = 0.55f))
                        Spacer(Modifier.height(8.dp))
                    } else {
                        Spacer(Modifier.height(9.dp))
                    }
                    IngredientEditorRow(
                        ingredient = ingredient,
                        onRemove = onRemove,
                        onNameChange = onNameChange,
                        onAmountChange = onAmountChange,
                        onUnitChange = onUnitChange,
                        onGramsChange = onGramsChange,
                    )
                }
                Spacer(Modifier.height(10.dp))
                AddOutlineButton(text = "补一种食材", onClick = onAdd)
                Spacer(Modifier.height(10.dp))
                Hairline(color = Line.copy(alpha = 0.7f))
                Spacer(Modifier.height(8.dp))
                Text(
                    "食材用量用于长期统计；热量仍按上面的菜品计算，不会重复相加。",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = InkSoft,
                )
            }
        }
    }
}

@Composable
private fun IngredientEditorRow(
    ingredient: MealIngredientDraft,
    onRemove: (String) -> Unit,
    onNameChange: (String, String) -> Unit,
    onAmountChange: (String, String) -> Unit,
    onUnitChange: (String, String) -> Unit,
    onGramsChange: (String, String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = ingredient.name,
                onValueChange = { onNameChange(ingredient.id, it) },
                label = { Text("食材") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier
                    .size(48.dp)
                    .clickable { onRemove(ingredient.id) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "删除这项食材",
                    tint = InkSoft,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = ingredient.amount,
                onValueChange = { onAmountChange(ingredient.id, it) },
                label = { Text("数量") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            OutlinedTextField(
                value = ingredient.unit,
                onValueChange = { onUnitChange(ingredient.id, it) },
                label = { Text("单位") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = ingredient.grams,
            onValueChange = { onGramsChange(ingredient.id, it) },
            label = { Text("折算克数，可留空") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(fontSize = 14.sp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AddOutlineButton(text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Paper, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(17.dp), tint = InkSoft)
        Spacer(Modifier.width(5.dp))
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
    }
}

@Composable
private fun MealEstimateNote() {
    Text(
        "按普通家用饭碗和常见家常做法估算。食材明细没有填完整时，这一餐不能保存。",
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = InkSoft,
        modifier = Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(11.dp),
    )
}

@Composable
private fun MealSheetFooter(
    state: MealSheetState,
    onEstimate: () -> Unit,
    onManual: () -> Unit,
    onReturnToInput: () -> Unit,
    onConfirm: () -> Unit,
) {
    val saveLabel = if (state.editingMealId == null) {
        "保存${state.mealType.label}"
    } else {
        "保存修改"
    }
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Hairline()
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 20.dp),
        ) {
            if (state.estimate != null || state.manualMode) {
                val total = state.estimate?.totalCalories ?: state.editedCalories.toIntOrNull() ?: 0
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text("预计总热量", fontSize = 13.sp, color = InkSoft)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            total.toString(),
                            style = QcText.MetricValue.copy(fontSize = 24.sp),
                            color = Ink,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("kcal", fontSize = 12.sp, color = InkSoft)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when {
                    state.estimate != null -> {
                        SecondarySheetButton(
                            text = "返回",
                            onClick = onReturnToInput,
                            modifier = Modifier.weight(1f),
                        )
                        PrimarySheetButton(
                            text = saveLabel,
                            icon = Icons.Filled.Check,
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    state.manualMode -> {
                        SecondarySheetButton(
                            text = if (state.estimating) "识别中…" else "改用 AI",
                            enabled = !state.estimating,
                            onClick = onEstimate,
                            modifier = Modifier.weight(1f),
                        )
                        PrimarySheetButton(
                            text = saveLabel,
                            icon = Icons.Filled.Check,
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    else -> {
                        PrimarySheetButton(
                            text = if (state.estimating) "识别中…" else "识别热量",
                            icon = Icons.Filled.AutoAwesome,
                            enabled = !state.estimating,
                            onClick = onEstimate,
                            modifier = Modifier.weight(1f),
                        )
                        SecondarySheetButton(
                            text = "手动录入",
                            enabled = !state.estimating,
                            onClick = onManual,
                            modifier = Modifier.weight(1f),
                        )
                    }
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
                Text(state.error, color = Tomato, fontSize = 13.sp)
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
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable {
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
                        fontSize = 13.sp,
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
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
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
        Text("运动类型", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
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
        Text("计算方式", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSoft)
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
            TextButton(
                onClick = onToggleCalculation,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    if (state.showCalculation) "收起说明" else "计算说明",
                    fontSize = 13.sp,
                    color = InkSoft,
                )
            }
        }
        if (state.showCalculation) {
            Text(
                state.formula.orEmpty(),
                fontSize = 12.sp,
                color = InkSoft,
                lineHeight = 18.sp,
            )
            state.explanation?.takeIf(String::isNotBlank)?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, fontSize = 12.sp, color = InkSoft, lineHeight = 18.sp)
            }
            if (state.assumptions.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    state.assumptions.joinToString("；"),
                    fontSize = 12.sp,
                    color = InkSoft,
                    lineHeight = 18.sp,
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
            .height(48.dp)
            .background(if (selected) Ink else White, RoundedCornerShape(24.dp))
            .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            fontSize = 13.sp,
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
            fontSize = 13.sp,
            color = InkSoft,
            modifier = Modifier.width(54.dp),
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
            .height(48.dp)
            .background(if (enabled) Ink else Ink.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(18.dp), tint = White)
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 14.sp, color = White, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SecondarySheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .height(48.dp)
            .background(if (enabled) White else White.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            fontSize = 14.sp,
            color = if (enabled) Ink else Ink.copy(alpha = 0.55f),
            fontWeight = FontWeight.SemiBold,
        )
    }
}
