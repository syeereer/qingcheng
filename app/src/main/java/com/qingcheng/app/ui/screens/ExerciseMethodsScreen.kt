package com.qingcheng.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.ui.components.Hairline
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.LimeDeep

@Composable
fun ExerciseMethodsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 28.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(PaperDeep, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    Modifier.size(18.dp),
                    tint = Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("运动计算方式", style = QcText.ScreenTitle, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text("每条运动只用一个主计算方式，避免重复消耗", fontSize = 9.sp, color = InkSoft)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                "总消耗 = 基础代谢 + 步数额外消耗 + 运动额外消耗。结果为日常估算，可随时手动修正。",
                fontSize = 9.sp,
                lineHeight = 15.sp,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "小贴士：约 7,700 kcal 能量缺口 ≈ 减少 1 kg 脂肪；实际体重还会受到水分和糖原变化影响。",
                fontSize = 8.sp,
                lineHeight = 13.sp,
                color = LimeDeep,
            )
            Spacer(Modifier.height(14.dp))
            Hairline()
            ExerciseCatalog.definitions.forEachIndexed { index, definition ->
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            definition.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                        )
                        Text(
                            "默认：${definition.preferredOrder.firstOrNull()?.label ?: definition.defaultMetric.label}",
                            fontSize = 8.sp,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "可用单位：${definition.supportedMetrics.joinToString("、") { it.unitLabel }}",
                        fontSize = 8.sp,
                        color = InkSoft,
                    )
                    definition.supportedMetrics.forEach { mode ->
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "按${mode.label}：${ExerciseCatalog.formulaText(definition, mode)}",
                            fontSize = 9.sp,
                            lineHeight = 14.sp,
                            color = Ink,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(definition.note, fontSize = 8.sp, lineHeight = 13.sp, color = InkSoft)
                }
                if (index != ExerciseCatalog.definitions.lastIndex) Hairline()
            }
        }
    }
}
