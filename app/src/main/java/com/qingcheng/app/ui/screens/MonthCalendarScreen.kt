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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.ui.CalendarDayState
import com.qingcheng.app.ui.MonthCalendarState
import com.qingcheng.app.data.settings.AppTheme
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
import java.time.LocalDate

@Composable
fun MonthCalendarScreen(
    state: MonthCalendarState,
    selectedDate: LocalDate,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    BackHandler(onBack = onBack)
    val leading = (state.month.atDay(1).dayOfWeek.value - 1).coerceIn(0, 6)
    val cells: List<CalendarDayState?> =
        List(leading) { null } + state.days + List((7 - (leading + state.days.size) % 7) % 7) { null }
    Column(
        modifier
            .fillMaxSize()
            .background(if (gameTheme) GamePaper else Paper)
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
            Column {
                Text("月历", style = QcText.ScreenTitle, color = if (gameTheme) GameInk else Ink)
                Text(
                    "基础代谢 ${state.basalMetabolismKcal} kcal · 显示每天总消耗",
                    fontSize = 9.sp,
                    color = InkSoft,
                )
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MonthNavButton(Icons.Filled.ChevronLeft, "上个月", onPreviousMonth)
                Box(
                    Modifier
                        .weight(1f)
                        .height(38.dp)
                        .background(PaperDeep, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${state.month.year}年${state.month.monthValue}月",
                        style = QcText.SectionTitle,
                    )
                }
                MonthNavButton(Icons.Filled.ChevronRight, "下个月", onNextMonth)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CalendarLegend(LimeDeep, "低于基础代谢")
                CalendarLegend(Tomato, "高于基础代谢")
                CalendarLegend(Line, "暂无记录")
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach {
                    Text(
                        it,
                        fontSize = 7.sp,
                        color = InkSoft,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(Modifier.weight(1f).height(58.dp))
                        } else {
                            CalendarDay(
                                day = day,
                                selected = day.date == selectedDate,
                                today = day.date == LocalDate.now(),
                                basalMetabolismKcal = state.basalMetabolismKcal,
                                onClick = { onSelectDate(day.date) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun MonthNavButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        Modifier.size(34.dp).border(1.dp, Line, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(15.dp), tint = Ink)
    }
}

@Composable
private fun CalendarLegend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 7.sp, color = InkSoft)
    }
}

@Composable
private fun CalendarDay(
    day: CalendarDayState,
    selected: Boolean,
    today: Boolean,
    basalMetabolismKcal: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val relationColor = when {
        day.expenditureKcal == null -> InkSoft
        day.expenditureKcal < basalMetabolismKcal -> LimeDeep
        day.expenditureKcal > basalMetabolismKcal -> Tomato
        else -> InkSoft
    }
    val background = when {
        day.expenditureKcal == null -> White
        day.expenditureKcal < basalMetabolismKcal -> Lime.copy(alpha = 0.08f)
        day.expenditureKcal > basalMetabolismKcal -> Tomato.copy(alpha = 0.07f)
        else -> White
    }
    Column(
        modifier
            .height(58.dp)
            .background(background, RoundedCornerShape(7.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) Ink else Line, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(23.dp)
                .background(if (today) Lime else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(day.date.dayOfMonth.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Text(
            day.expenditureKcal?.let { "$it\nkcal" } ?: "—",
            fontSize = 6.sp,
            lineHeight = 8.sp,
            color = relationColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}
