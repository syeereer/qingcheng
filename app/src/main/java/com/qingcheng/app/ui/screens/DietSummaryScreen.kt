package com.qingcheng.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.ui.DietSummaryUiState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White

@Composable
fun DietSummaryScreen(
    state: DietSummaryUiState,
    onRangeChange: (Int) -> Unit,
    onRefreshInsight: () -> Unit,
    onSavePreference: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingPreference by remember { mutableStateOf(false) }
    var preferenceDraft by remember { mutableStateOf("") }
    val savedPreference = state.preference?.summary
        ?: state.insight?.preferenceSummary
        .orEmpty()
    val preferenceText = savedPreference.ifBlank {
        "还没有足够的完整饮食记录，先补全几餐食材后就能总结。"
    }

    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 30.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(38.dp).background(Lime, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.RestaurantMenu, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("饮食总结", style = QcText.ScreenTitle, color = Ink)
                Text("从每餐食材明细里看长期变化", fontSize = 9.sp, color = InkSoft)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            RangeSwitch(state.rangeDays, onRangeChange)
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryStat("完整餐次", state.completeMealCount.toString(), Modifier.weight(1f))
                SummaryStat(
                    "待补全",
                    state.incompleteMealCount.toString(),
                    Modifier.weight(1f),
                    highlight = state.incompleteMealCount > 0,
                )
            }
            Spacer(Modifier.height(18.dp))

            SectionTitle("食材累计", if (state.ingredients.isEmpty()) "暂无完整明细" else "按食材和单位汇总")
            if (state.ingredients.isEmpty()) {
                EmptyPanel("还没有可统计的食材。旧餐需要重新识别或手动补全后才能进入汇总。")
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp)),
                ) {
                    state.ingredients.forEachIndexed { index, item ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
                                if (item.grams > 0.0) {
                                    Text("约 ${formatAmount(item.grams)} g", fontSize = 8.sp, color = InkSoft)
                                }
                            }
                            Text(
                                "${formatAmount(item.amount)} ${item.unit}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink,
                            )
                        }
                        if (index != state.ingredients.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Line.copy(alpha = 0.55f)))
                        }
                    }
                }
            }
            if (state.incompleteMealCount > 0) {
                Spacer(Modifier.height(9.dp))
                Text(
                    "有 ${state.incompleteMealCount} 餐还没有食材明细，不会计入上面的累计。打开对应餐次补全即可。",
                    fontSize = 8.sp,
                    lineHeight = 14.sp,
                    color = Tomato,
                )
            }
            Spacer(Modifier.height(22.dp))

            SectionTitle("每周口味偏好", "AI 总结 · 可手动修正")
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(White, RoundedCornerShape(8.dp))
                    .border(1.dp, Line, RoundedCornerShape(8.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Ink, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        state.preference?.let {
                            if (it.manuallyEdited) "手动修正的偏好" else "最近一次 AI 总结"
                        } ?: "尚未生成",
                        fontSize = 9.sp,
                        color = InkSoft,
                    )
                }
                Spacer(Modifier.height(9.dp))
                Text(preferenceText, fontSize = 10.sp, lineHeight = 17.sp, color = Ink)
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionButton(
                        text = if (state.insightLoading) "生成中" else "更新 AI 总结",
                        icon = Icons.Filled.Refresh,
                        onClick = onRefreshInsight,
                        enabled = !state.insightLoading,
                        modifier = Modifier.weight(1f),
                    )
                    ActionButton(
                        text = "手动修改",
                        icon = Icons.Filled.Edit,
                        onClick = {
                            preferenceDraft = savedPreference
                            editingPreference = true
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            SectionTitle("更容易坚持的替换", "兼顾口感，不要求完全戒掉")
            val substitutions = state.insight?.substitutions.orEmpty()
            if (substitutions.isEmpty()) {
                EmptyPanel("更新 AI 总结后，会得到几条小幅度、容易尝试的健康替换建议。")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    substitutions.forEach { substitution ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(PaperDeep, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = Ink,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${substitution.original} → ${substitution.replacement}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(substitution.reason, fontSize = 8.sp, lineHeight = 14.sp, color = InkSoft)
                            }
                        }
                    }
                }
            }
            state.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, fontSize = 9.sp, color = Tomato)
            }
        }
    }

    if (editingPreference) {
        AlertDialog(
            onDismissRequest = { editingPreference = false },
            title = { Text("修改饮食偏好") },
            text = {
                OutlinedTextField(
                    value = preferenceDraft,
                    onValueChange = { preferenceDraft = it },
                    label = { Text("写成你希望 AI 长期记住的偏好") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSavePreference(preferenceDraft)
                        editingPreference = false
                    },
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { editingPreference = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun RangeSwitch(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(7, 30, 90).forEach { days ->
            Box(
                Modifier
                    .weight(1f)
                    .height(34.dp)
                    .background(if (selected == days) Ink else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(6.dp))
                    .clickable { onSelect(days) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$days 天",
                    fontSize = 9.sp,
                    fontWeight = if (selected == days) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected == days) White else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(
        modifier
            .background(if (highlight) Tomato.copy(alpha = 0.1f) else PaperDeep, RoundedCornerShape(8.dp))
            .padding(11.dp),
    ) {
        Text(label, fontSize = 8.sp, color = InkSoft)
        Spacer(Modifier.height(3.dp))
        Text(value, style = QcText.TileValue, color = if (highlight) Tomato else Ink)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = QcText.Kicker)
        Text(subtitle, fontSize = 8.sp, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun EmptyPanel(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .padding(14.dp),
    ) {
        Text(text, fontSize = 9.sp, lineHeight = 15.sp, color = InkSoft)
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .height(40.dp)
            .background(if (enabled) White else PaperDeep, RoundedCornerShape(7.dp))
            .border(1.dp, Line, RoundedCornerShape(7.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) Ink else InkSoft, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, fontSize = 9.sp, color = if (enabled) Ink else InkSoft, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
