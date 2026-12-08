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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.InventoryItem
import com.qingcheng.app.R
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.ui.InventoryEditorState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.GameInk
import com.qingcheng.app.ui.theme.GameLine
import com.qingcheng.app.ui.theme.GamePaper
import com.qingcheng.app.ui.theme.GamePaperDeep
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Sky
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import com.qingcheng.app.ui.theme.LocalAppTheme

@Composable
fun InventoryScreen(
    items: List<InventoryItem>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (InventoryItem) -> Unit,
    onPlanMeal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    val screenBackground = if (gameTheme) GamePaper else Paper
    val fridgeBorder = if (gameTheme) GameInk else Ink
    val fridgeSurface = if (gameTheme) GamePaperDeep else White.copy(alpha = 0.38f)
    BackHandler(onBack = onBack)
    val shelves = listOf(
        items.filter { categoryFor(it.name) == 0 },
        items.filter { categoryFor(it.name) == 1 },
        items.filter { categoryFor(it.name) == 2 },
        items.filter { categoryFor(it.name) == 3 },
    )
    Column(
        modifier
            .fillMaxSize()
            .background(screenBackground)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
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
            Column(Modifier.weight(1f)) {
                Text("食材冰箱", style = QcText.ScreenTitle, color = Ink)
                Text("按层存放，下一餐会从这里取用", fontSize = 9.sp, color = InkSoft)
            }
            Box(
                Modifier.size(38.dp).border(1.dp, Line, CircleShape).clickable(onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "添加食材", tint = Ink)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(8.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(items.size.toString(), style = QcText.TileValue, color = Ink)
                    Text("当前食材种类", fontSize = 8.sp, color = InkSoft)
                }
                Row(
                    Modifier
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .clickable(onClick = onPlanMeal)
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.SoupKitchen, contentDescription = null, modifier = Modifier.size(18.dp), tint = Ink)
                    Spacer(Modifier.width(6.dp))
                    Text("下一餐", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
            }
            Spacer(Modifier.height(13.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(fridgeSurface, RoundedCornerShape(18.dp))
                    .border(3.dp, fridgeBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                shelves.forEach { shelf ->
                    FridgeShelf(items = shelf, onEdit = onEdit)
                }
            }
        }
    }
}

@Composable
private fun FridgeShelf(
    items: List<InventoryItem>,
    onEdit: (InventoryItem) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
    ) {
        if (items.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                Text("这一层还是空的", fontSize = 8.sp, color = InkSoft)
            }
        } else {
            items.chunked(3).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowItems.forEach { item ->
                        Column(
                            Modifier
                                .weight(1f)
                                .clickable { onEdit(item) }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val visual = foodVisual(item.name)
                            Box(
                                Modifier.size(72.dp).background(visual.background, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(visual.drawableRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(62.dp),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                            Text(
                                item.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink,
                                maxLines = 1,
                            )
                            Text(
                                "${formatAmount(item.amount)} ${item.unit}",
                                fontSize = 8.sp,
                                color = InkSoft,
                            )
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Line.copy(alpha = 0.6f), RoundedCornerShape(3.dp)),
        )
    }
}

@Composable
fun InventoryEditorDialog(
    state: InventoryEditorState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.itemId == null) "添加食材" else "编辑食材") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("食材名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.amount,
                    onValueChange = onAmountChange,
                    label = { Text("数量") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.unit,
                    onValueChange = onUnitChange,
                    label = { Text("单位，例如 g、个、颗、份") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let { Text(it, fontSize = 9.sp, color = com.qingcheng.app.ui.theme.Tomato) }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("保存") } },
        dismissButton = {
            Row {
                if (state.itemId != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("删除")
                    }
                }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
    )
}

private fun categoryFor(name: String): Int = when {
    Regex("蛋|奶|奶酪|芝士|黄油|豆腐|酸奶|egg|milk|cheese|yogurt", RegexOption.IGNORE_CASE).containsMatchIn(name) -> 0
    Regex("鸡|牛|猪|羊|鱼|虾|肉|培根|香肠|火腿|chicken|beef|pork|fish|shrimp|meat", RegexOption.IGNORE_CASE).containsMatchIn(name) -> 2
    Regex("米|饭|面|面包|罐头|蜂蜜|土豆|玉米|rice|noodle|bread|potato|corn", RegexOption.IGNORE_CASE).containsMatchIn(name) -> 3
    else -> 1
}

private data class FoodVisual(
    val drawableRes: Int,
    val background: Color,
)

private fun foodVisual(name: String): FoodVisual = when {
    Regex("蛋|egg", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_egg, Color(0xFFFFF0C7))
    Regex("鸡|牛|猪|羊|肉|培根|香肠|火腿|chicken|beef|pork|meat", RegexOption.IGNORE_CASE).containsMatchIn(name) ->
        FoodVisual(R.drawable.food_poultry, Tomato.copy(alpha = 0.12f))
    Regex("鱼|fish", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_fish, Sky.copy(alpha = 0.12f))
    Regex("虾|shrimp", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_shrimp, Sky.copy(alpha = 0.12f))
    Regex("米|饭|rice", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_rice, Color(0xFFF7E8D0))
    Regex("面|noodle", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_noodles, Color(0xFFFFE8D2))
    Regex("面包|bread", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_bread, Color(0xFFF7E5CE))
    Regex("牛奶|酸奶|milk|yogurt", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_milk, Sky.copy(alpha = 0.12f))
    Regex("西兰花|broccoli", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_broccoli, Color(0xFFE8F3D2))
    Regex("番茄|tomato", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_tomato, Tomato.copy(alpha = 0.12f))
    Regex("胡萝卜|carrot", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_carrot, Color(0xFFFFE7CF))
    Regex("玉米|corn", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_corn, Color(0xFFFFF2C9))
    Regex("蘑菇|mushroom", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_mushroom, Color(0xFFF3E4D4))
    Regex("菜|西兰花|菠菜|生菜|黄瓜|胡萝卜|玉米|蘑菇|broccoli|lettuce|vegetable", RegexOption.IGNORE_CASE).containsMatchIn(name) ->
        FoodVisual(R.drawable.food_leafy_green, Color(0xFFE8F3D2))
    Regex("苹果|香蕉|葡萄|西瓜|番茄|水果|apple|banana|grape|watermelon|tomato|fruit", RegexOption.IGNORE_CASE).containsMatchIn(name) ->
        when {
            Regex("苹果|apple", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_apple, Tomato.copy(alpha = 0.12f))
            Regex("香蕉|banana", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_banana, Color(0xFFFFF2C9))
            Regex("葡萄|grape", RegexOption.IGNORE_CASE).containsMatchIn(name) -> FoodVisual(R.drawable.food_grapes, Color(0xFFEDE3F4))
            else -> FoodVisual(R.drawable.food_watermelon, Color(0xFFE8F3D2))
        }
    else -> FoodVisual(R.drawable.food_canned, PaperDeep)
}

private fun formatAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
