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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qingcheng.app.domain.TrendDay
import com.qingcheng.app.domain.WeightProjectionPoint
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
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.max

@Composable
fun TrendsScreen(
    state: TrendsUiState,
    onRangeChange: (Int) -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showWeightChart by remember { mutableStateOf(false) }
    var showForecast by remember { mutableStateOf(false) }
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
                onTrailingClick = onOpenCalendar,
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
            WeightPanel(
                state = state,
                showForecast = showForecast,
                onToggleForecast = { showForecast = !showForecast },
                onExpand = { showWeightChart = true },
            )
            Spacer(Modifier.height(18.dp))
            IntakePanel(state)
            Spacer(Modifier.height(18.dp))
            SummaryGrid(state)
            Spacer(Modifier.height(14.dp))
            InsightCard(state)
        }
    }
    if (showWeightChart) {
        Dialog(
            onDismissRequest = { showWeightChart = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Paper) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("实测体重", style = QcText.ScreenTitle, color = Ink)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "近 ${state.rangeDays} 天称重记录",
                                fontSize = 12.sp,
                                color = InkSoft,
                            )
                        }
                        TextButton(
                            onClick = { showWeightChart = false },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("关闭", fontSize = 14.sp, color = InkSoft)
                        }
                    }
                    WeightLegend(state, showForecast = showForecast)
                    Spacer(Modifier.height(10.dp))
                    WeightChartCanvas(
                        state = state,
                        showForecast = showForecast,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.45f),
                    )
                    Spacer(Modifier.height(8.dp))
                    ForecastToggleButton(
                        showForecast = showForecast,
                        onToggle = { showForecast = !showForecast },
                    )
                    if (showForecast) {
                        Spacer(Modifier.height(10.dp))
                        ForecastPanel(state)
                    }
                }
            }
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
                    .height(48.dp)
                    .background(
                        color = if (active) Ink else Color.Transparent,
                        shape = RoundedCornerShape(5.dp),
                    )
                    .clickable { onSelect(days) }
                    .padding(horizontal = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "近 $days 天",
                    fontSize = 13.sp,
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
    val hasEnoughRecords = state.weights.size >= 2
    val isFlat = hasEnoughRecords && change.absoluteValue < 0.05
    val latestDate = state.latestWeightDate?.format(DateTimeFormatter.ofPattern("M月d日"))
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (hasEnoughRecords) "近 ${state.rangeDays} 天变化" else "记录不足",
                fontSize = 14.sp,
                color = InkSoft,
            )
            Text(
                when {
                    !hasEnoughRecords -> "记录 ${state.weights.size} 次"
                    isFlat -> "保持稳定 · 记录 ${state.weights.size} 次"
                    else -> "记录 ${state.weights.size} 次"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    !hasEnoughRecords -> InkSoft
                    isFlat || change < 0 -> LimeDeep
                    else -> Tomato
                },
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                when {
                    !hasEnoughRecords -> "暂无"
                    isFlat -> "0.0"
                    else -> formatWeightChange(change)
                },
                style = if (hasEnoughRecords) {
                    QcText.TrendValue
                } else {
                    QcText.TrendValue.copy(fontSize = 38.sp, lineHeight = 38.sp)
                },
                color = Ink,
            )
            if (hasEnoughRecords) {
                Spacer(Modifier.width(8.dp))
                Text("KG", style = QcText.Unit, color = InkSoft, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            if (!hasEnoughRecords) {
                "至少再称 1 次才能看出变化"
            } else {
                "当前体重 ${"%.1f".format(Locale.CHINA, state.latestWeightKg)} kg" +
                    (latestDate?.let { " · $it 称重" } ?: "")
            },
            fontSize = 13.sp,
            color = InkSoft,
        )
    }
}

private fun formatWeightChange(value: Double): String =
    if (value < 0) "−${"%.1f".format(Locale.CHINA, value.absoluteValue)}" else "+${"%.1f".format(Locale.CHINA, value)}"

@Composable
private fun WeightPanel(
    state: TrendsUiState,
    showForecast: Boolean,
    onToggleForecast: () -> Unit,
    onExpand: () -> Unit,
) {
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
            Text("实测体重", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
            TextButton(
                onClick = onExpand,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("放大", fontSize = 13.sp, color = InkSoft)
            }
        }
        WeightLegend(state, showForecast = showForecast)
        Spacer(Modifier.height(8.dp))
        if (state.weights.isEmpty()) {
            EmptyChart("记录体重后会显示曲线")
        } else {
            WeightChartCanvas(
                state = state,
                showForecast = showForecast,
                modifier = Modifier.fillMaxWidth().aspectRatio(340f / 150f).clickable(onClick = onExpand),
            )
        }
        Spacer(Modifier.height(8.dp))
        ForecastToggleButton(
            showForecast = showForecast,
            onToggle = onToggleForecast,
        )
        if (showForecast) {
            Spacer(Modifier.height(8.dp))
            ForecastPanel(state)
        }
    }
}

@Composable
private fun WeightLegend(state: TrendsUiState, showForecast: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendLine(Sky, "实测", dashed = false)
        if (showForecast) {
            LegendLine(LimeDeep, "按计划", dashed = true)
            if (state.deficitWeightProjection.isNotEmpty()) {
                LegendLine(Tomato, "按热量缺口", dashed = true)
            }
        }
    }
}

@Composable
private fun LegendLine(color: Color, text: String, dashed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(width = 16.dp, height = 4.dp)) {
            drawLine(
                color = color,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 4f)) else null,
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 11.sp, color = InkSoft)
    }
}

@Composable
private fun WeightChartCanvas(
    state: TrendsUiState,
    showForecast: Boolean,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val today = state.days.last().date
        val start = state.days.first().date
        val historyDays = ChronoUnit.DAYS.between(start, today).coerceAtLeast(1)
        val chartLeft = 4.dp.toPx()
        val todayX = if (showForecast) size.width * 0.68f else size.width - chartLeft
        fun xFor(date: java.time.LocalDate): Float {
            return if (date <= today) {
                chartLeft +
                    ChronoUnit.DAYS.between(start, date).toFloat() / historyDays * (todayX - chartLeft)
            } else {
                todayX + ChronoUnit.DAYS.between(today, date).toFloat() / 7f * (size.width - todayX)
            }
        }

        listOf(0.2f, 0.52f, 0.82f).forEach { fraction ->
            drawLine(
                color = ChartGrid,
                start = Offset(0f, size.height * fraction),
                end = Offset(size.width, size.height * fraction),
                strokeWidth = 1f,
            )
        }
        if (showForecast) {
            drawRect(
                color = PaperDeep.copy(alpha = 0.7f),
                topLeft = Offset(todayX, 0f),
                size = Size(size.width - todayX, size.height),
            )
            drawLine(
                color = Line,
                start = Offset(todayX, 0f),
                end = Offset(todayX, size.height * 0.9f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)),
            )
        }

        val allWeights = state.weights.map { it.weightKg } +
            if (showForecast) {
                state.plannedWeightProjection.map { it.weightKg } +
                    state.deficitWeightProjection.map { it.weightKg }
            } else {
                emptyList()
            }
        val minWeight = allWeights.minOrNull() ?: return@Canvas
        val maxWeight = allWeights.maxOrNull() ?: return@Canvas
        val range = max(1.0, maxWeight - minWeight)
        fun yFor(weight: Double): Float =
            (size.height * 0.18f + ((maxWeight - weight) / range * size.height * 0.58).toFloat())

        val actualPoints = state.weights.map { Offset(xFor(it.date), yFor(it.weightKg)) }
        if (actualPoints.isNotEmpty()) {
            val line = smoothPath(actualPoints)
            val baseline = size.height * 0.86f
            val area = Path().apply {
                addPath(line)
                lineTo(actualPoints.last().x, baseline)
                lineTo(actualPoints.first().x, baseline)
                close()
            }
            drawPath(
                area,
                brush = Brush.verticalGradient(listOf(Sky.copy(alpha = 0.2f), Sky.copy(alpha = 0f))),
            )
            drawPath(
                line,
                color = Sky,
                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            actualPoints.forEach { point ->
                drawCircle(White, 3.5.dp.toPx(), point)
                drawCircle(Sky, 3.5.dp.toPx(), point, style = Stroke(2.dp.toPx()))
            }
        }

        fun drawProjection(points: List<WeightProjectionPoint>, color: Color, dash: FloatArray) {
            if (points.isEmpty()) return
            val offsets = points.map { Offset(xFor(it.date), yFor(it.weightKg)) }
            val path = Path().apply {
                moveTo(offsets.first().x, offsets.first().y)
                offsets.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path,
                color = color,
                style = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(dash),
                ),
            )
            offsets.lastOrNull()?.let { drawCircle(White, 3.5.dp.toPx(), it); drawCircle(color, 3.5.dp.toPx(), it, style = Stroke(2.dp.toPx())) }
        }

        if (showForecast) {
            drawProjection(state.plannedWeightProjection, LimeDeep, floatArrayOf(9f, 7f))
            drawProjection(state.deficitWeightProjection, Tomato, floatArrayOf(6f, 6f))
        }

        val labelStyle = androidx.compose.ui.text.TextStyle(
            fontFamily = MonoFamily,
            fontSize = 10.sp,
            color = ChartLabel,
        )
        val labelTexts = if (showForecast) {
            listOf(
                start.format(DateTimeFormatter.ofPattern("M.d")),
                "今天",
                today.plusDays(7).format(DateTimeFormatter.ofPattern("M.d")),
            )
        } else {
            listOf(
                start.format(DateTimeFormatter.ofPattern("M.d")),
                "今天",
            )
        }
        labelTexts.forEachIndexed { index, label ->
            val layout = measurer.measure(label, labelStyle)
            val x = when (index) {
                0 -> 0f
                else -> if (showForecast && index == 1) {
                    todayX - layout.size.width / 2f
                } else {
                    size.width - layout.size.width
                }
            }
            drawText(layout, topLeft = Offset(x, size.height - layout.size.height))
        }
    }
}

@Composable
private fun ForecastToggleButton(
    showForecast: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .heightIn(min = 48.dp)
            .background(White, RoundedCornerShape(24.dp))
            .border(1.dp, Line, RoundedCornerShape(24.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (showForecast) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = InkSoft,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            if (showForecast) "收起未来 7 天预测" else "查看未来 7 天预测",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkSoft,
        )
    }
}

@Composable
private fun ForecastPanel(state: TrendsUiState) {
    val planChange = state.plannedWeightProjection.lastOrNull()?.weightKg
        ?.let { it - state.latestWeightKg }
    val deficitChange = state.deficitWeightProjection.lastOrNull()?.weightKg
        ?.let { it - state.latestWeightKg }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Paper, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        ForecastRow("按当前减重计划", signedKg(planChange))
        ForecastRow("按前 30 天平均热量缺口", signedKg(deficitChange))
        Spacer(Modifier.height(4.dp))
        ForecastNote(state)
    }
}

@Composable
private fun ForecastRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 13.sp, color = InkSoft)
        Spacer(Modifier.width(12.dp))
        Text(
            value,
            style = QcText.MetricValue.copy(fontSize = 20.sp),
            color = Ink,
        )
    }
}

@Composable
private fun ForecastNote(state: TrendsUiState) {
    val planChange = state.plannedWeightProjection.lastOrNull()?.weightKg
        ?.let { it - state.latestWeightKg }
    val deficitChange = state.deficitWeightProjection.lastOrNull()?.weightKg
        ?.let { it - state.latestWeightKg }
    val text = if (state.averageDeficitKcal == null) {
        "最近 30 天饮食记录不足，暂时无法生成热量缺口预测。按计划预计未来 7 天 ${signedKg(planChange)}。"
    } else {
        "前 30 天平均热量缺口 ${state.averageDeficitKcal} kcal/日，基于 ${state.deficitSampleDays} 天记录，预计未来 7 天 ${signedKg(deficitChange)}；按计划预计 ${signedKg(planChange)}。"
    }
    Text(
        text,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = InkSoft,
        modifier = Modifier.fillMaxWidth().background(PaperDeep, RoundedCornerShape(8.dp)).padding(9.dp),
    )
}

private fun signedKg(value: Double?): String = when {
    value == null -> "无法估算"
    value.absoluteValue < 0.05 -> "0.0 kg"
    else -> "${formatWeightChange(value)} kg"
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
        Text(text, fontSize = 12.sp, color = InkSoft)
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
            Text("摄入与目标", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
            Row(verticalAlignment = Alignment.CenterVertically) {
                LegendDot(LimeDeep)
                Spacer(Modifier.width(4.dp))
                Text("目标", fontSize = 11.sp, color = InkSoft)
                Spacer(Modifier.width(10.dp))
                LegendDot(Tomato)
                Spacer(Modifier.width(4.dp))
                Text("摄入", fontSize = 11.sp, color = InkSoft)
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
                    fontSize = 10.sp,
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
                        Text(label, fontSize = 12.sp, color = InkSoft)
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
        Box(Modifier.width(3.dp).height(88.dp).background(Sky))
        Row(
            Modifier.weight(1f).padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                Modifier.size(20.dp),
                tint = Sky,
            )
            Spacer(Modifier.width(10.dp))
            Text(text, fontSize = 13.sp, color = InkSoft, lineHeight = 20.sp)
        }
    }
}
