package com.qingcheng.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.TrendDay
import com.qingcheng.app.ui.TrendsUiState
import com.qingcheng.app.ui.components.BrandTopBar
import com.qingcheng.app.ui.theme.ChartGrid
import com.qingcheng.app.ui.theme.ChartLabel
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.LimeDeep
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.MonoFamily
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Sky
import com.qingcheng.app.ui.theme.SkyInsight
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.max

@Composable
fun TrendsScreen(
    state: TrendsUiState,
    onRangeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState()),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 22.dp)) {
            BrandTopBar(
                title = "趋势",
                leadingIcon = Icons.AutoMirrored.Filled.ShowChart,
                trailingIcon = Icons.Filled.CalendarToday,
                trailingDescription = "选择时间段",
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text("BODY / ENERGY", style = QcText.Kicker)
                    Spacer(Modifier.height(4.dp))
                    Text("最近变化", style = QcText.ScreenTitle, color = Ink)
                }
                RangeSwitch(
                    selected = state.rangeDays,
                    onSelect = onRangeChange,
                )
            }
        }
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            TrendHero(state)
            Spacer(Modifier.height(20.dp))
            WeightPanel(state)
            Spacer(Modifier.height(18.dp))
            IntakePanel(state)
            Spacer(Modifier.height(18.dp))
            SummaryGrid(state)
            Spacer(Modifier.height(14.dp))
            InsightCard(state)
        }
    }
}

@Composable
private fun RangeSwitch(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .background(PaperDeep, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(3.dp),
    ) {
        listOf(7, 30).forEach { days ->
            val active = selected == days
            Box(
                Modifier
                    .height(24.dp)
                    .background(
                        color = if (active) Ink else Color.Transparent,
                        shape = RoundedCornerShape(5.dp),
                    )
                    .clickable { onSelect(days) }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "近 $days 天",
                    fontSize = 9.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) White else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun TrendHero(state: TrendsUiState) {
    val change = state.weightChangeKg
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("当前体重", fontSize = 10.sp, color = InkSoft)
            Text(
                when {
                    change < 0 -> "较 ${state.rangeDays} 天前 -${"%.1f".format(change.absoluteValue)} kg"
                    change > 0 -> "较 ${state.rangeDays} 天前 +${"%.1f".format(change)} kg"
                    else -> "暂无足够体重记录"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (change <= 0) LimeDeep else Tomato,
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("%.1f".format(Locale.CHINA, state.latestWeightKg), style = QcText.TrendValue, color = Ink)
            Spacer(Modifier.width(6.dp))
            Text("KG", style = QcText.Unit, color = InkSoft, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun WeightPanel(state: TrendsUiState) {
    val measurer = rememberTextMeasurer()
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(start = 14.dp, end = 14.dp, top = 15.dp, bottom = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("体重趋势", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("共 ${state.weights.size} 次记录", fontSize = 9.sp, color = InkSoft)
        }
        Spacer(Modifier.height(10.dp))
        if (state.weights.isEmpty()) {
            EmptyChart("记录体重后会显示曲线")
        } else {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(340f / 142f),
            ) {
                val sx = size.width / 340f
                val sy = size.height / 142f
                listOf(28f, 72f, 116f).forEach { y ->
                    drawLine(
                        color = ChartGrid,
                        start = Offset(0f, y * sy),
                        end = Offset(size.width, y * sy),
                        strokeWidth = 1f,
                    )
                }
                val minWeight = state.weights.minOf { it.weightKg }
                val maxWeight = state.weights.maxOf { it.weightKg }
                val range = max(1.0, maxWeight - minWeight)
                val points = state.weights.mapIndexed { index, record ->
                    val x = if (state.weights.size == 1) {
                        size.width / 2
                    } else {
                        index.toFloat() / (state.weights.lastIndex) * size.width
                    }
                    val y = (28f + ((maxWeight - record.weightKg) / range * 82f).toFloat()) * sy
                    Offset(x, y)
                }
                val line = smoothPath(points)
                val baseline = 118f * sy
                val area = Path().apply {
                    addPath(line)
                    lineTo(points.last().x, baseline)
                    lineTo(points.first().x, baseline)
                    close()
                }
                drawPath(
                    path = area,
                    brush = Brush.verticalGradient(
                        colors = listOf(Sky.copy(alpha = 0.20f), Sky.copy(alpha = 0f)),
                    ),
                )
                drawPath(
                    path = line,
                    color = Sky,
                    style = Stroke(width = 3f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                points.forEachIndexed { index, point ->
                    val radius = if (index == points.lastIndex) 4f * sx else 3f * sx
                    drawCircle(White, radius, point)
                    drawCircle(Sky, radius, point, style = Stroke(width = 2f * sx))
                }
                val labelStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = MonoFamily,
                    fontSize = 7.sp,
                    color = ChartLabel,
                )
                val labels = if (state.weights.size <= 7) {
                    state.weights.map { it.date.format(DateTimeFormatter.ofPattern("M.d")) }
                } else {
                    listOf(
                        state.days.first().date,
                        state.days[state.days.size / 2].date,
                        state.days.last().date,
                    ).map { it.format(DateTimeFormatter.ofPattern("M.d")) }
                }
                labels.forEachIndexed { index, label ->
                    val pointIndex = when {
                        labels.size == 1 -> 0
                        labels.size == state.weights.size -> index
                        else -> index * state.weights.lastIndex / (labels.size - 1)
                    }
                    val layout = measurer.measure(label, labelStyle)
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            points[pointIndex].x - layout.size.width / 2f,
                            133f * sy,
                        ),
                    )
                }
            }
        }
    }
}

private fun smoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val previous = points[index - 1]
        val current = points[index]
        val midX = (previous.x + current.x) / 2f
        val midY = (previous.y + current.y) / 2f
        path.quadraticTo(previous.x, previous.y, midX, midY)
    }
    path.lineTo(points.last().x, points.last().y)
    return path
}

@Composable
private fun EmptyChart(text: String) {
    Box(
        Modifier.fillMaxWidth().height(126.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 10.sp, color = InkSoft)
    }
}

@Composable
private fun IntakePanel(state: TrendsUiState) {
    val visibleDays = state.days.takeLast(if (state.rangeDays == 7) 7 else 14)
    val maxValue = max(
        visibleDays.maxOfOrNull { max(it.intakeKcal, state.targetCalories) } ?: 1,
        1,
    )
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(start = 14.dp, end = 14.dp, top = 15.dp, bottom = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("摄入与目标", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
            Row(verticalAlignment = Alignment.CenterVertically) {
                LegendDot(LimeDeep)
                Spacer(Modifier.width(4.dp))
                Text("目标", fontSize = 8.sp, color = InkSoft)
                Spacer(Modifier.width(10.dp))
                LegendDot(Tomato)
                Spacer(Modifier.width(4.dp))
                Text("摄入", fontSize = 8.sp, color = InkSoft)
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(126.dp)) {
            Canvas(Modifier.matchParentSize()) {
                listOf(0.33f, 0.66f, 1f).forEach { fraction ->
                    drawLine(
                        color = ChartGrid,
                        start = Offset(0f, size.height * fraction),
                        end = Offset(size.width, size.height * fraction),
                        strokeWidth = 1f,
                    )
                }
            }
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                visibleDays.forEach { day ->
                    BarColumn(
                        day = day,
                        fraction = day.intakeKcal.toFloat() / maxValue,
                        targetFraction = state.targetCalories.toFloat() / maxValue,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            visibleDays.forEach { day ->
                Text(
                    day.date.format(DateTimeFormatter.ofPattern("d")),
                    fontSize = 7.sp,
                    color = InkSoft,
                    fontFamily = MonoFamily,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun BarColumn(
    day: TrendDay,
    fraction: Float,
    targetFraction: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier
                .width(15.dp)
                .fillMaxHeight(fraction.coerceIn(0.02f, 1f))
                .background(Tomato, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
        ) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 3.dp)
                    .width(9.dp)
                    .fillMaxHeight(targetFraction.coerceIn(0.02f, 1f))
                    .background(LimeDeep, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(Modifier.size(6.dp).background(color, CircleShape))
}

@Composable
private fun SummaryGrid(state: TrendsUiState) {
    val rows = listOf(
        listOf("平均摄入" to state.averageIntake.toString(), "平均消耗" to state.averageExpenditure.toString()),
        listOf("平均步数" to state.averageSteps.toString(), "达标天数" to "${state.goalDays} / ${state.rangeDays}"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, value) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PaperDeep)
                            .padding(start = 13.dp, end = 13.dp, top = 14.dp, bottom = 14.dp),
                    ) {
                        Text(label, fontSize = 9.sp, color = InkSoft)
                        Spacer(Modifier.height(7.dp))
                        Text(value, style = QcText.TileValue, color = Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(state: TrendsUiState) {
    val text = when {
        state.weights.size < 2 ->
            "继续记录体重和饮食，至少两次体重记录后就能判断趋势。"

        state.weightChangeKg < 0 ->
            "最近 ${state.rangeDays} 天体重下降 ${"%.1f".format(state.weightChangeKg.absoluteValue)} kg。当前平均摄入 ${state.averageIntake} kcal。"

        state.weightChangeKg > 0 ->
            "最近 ${state.rangeDays} 天体重上升 ${"%.1f".format(state.weightChangeKg)} kg，可以检查饮食完整度和周末摄入。"

        else -> "最近体重整体稳定，继续观察更长周期。"
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 0.dp))
            .background(SkyInsight),
    ) {
        Box(Modifier.width(3.dp).height(72.dp).background(Sky))
        Row(
            Modifier.weight(1f).padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                Modifier.size(17.dp),
                tint = Sky,
            )
            Spacer(Modifier.width(10.dp))
            Text(text, fontSize = 10.sp, color = InkSoft, lineHeight = 17.sp)
        }
    }
}
