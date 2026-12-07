@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.qingcheng.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.domain.ExerciseRecord
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Lime
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep

@Composable
fun ExerciseDetailSheet(
    exercise: ExerciseRecord,
    onDismiss: () -> Unit,
) {
    val definition = ExerciseCatalog.definitionForName(exercise.type)
        ?: ExerciseCatalog.definitionFor(ExerciseCatalog.OTHER_KEY)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Text(exercise.type, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(5.dp))
            Text(
                ExerciseCatalog.metricSummary(exercise.metrics),
                fontSize = 10.sp,
                color = InkSoft,
            )
            Spacer(Modifier.height(16.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(8.dp))
                    .padding(14.dp),
            ) {
                DetailLine("最终消耗", "${exercise.calories} kcal", emphasized = true)
                Spacer(Modifier.height(9.dp))
                DetailLine("原始估算", "${exercise.calculatedCalories} kcal")
                Spacer(Modifier.height(9.dp))
                DetailLine("计算方式", "按${exercise.primaryMetric.label}")
                Spacer(Modifier.height(9.dp))
                DetailLine("强度", exercise.intensity)
                if (exercise.calories != exercise.calculatedCalories) {
                    Spacer(Modifier.height(9.dp))
                    DetailLine("结果状态", "已手动修正", accent = true)
                }
                if (exercise.includedInSteps) {
                    Spacer(Modifier.height(9.dp))
                    DetailLine("步数关系", "已包含在步数估算中")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("计算说明", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(7.dp))
            Text(
                ExerciseCatalog.formulaText(definition, exercise.primaryMetric),
                fontSize = 9.sp,
                lineHeight = 15.sp,
                color = InkSoft,
            )
            Spacer(Modifier.height(6.dp))
            Text(definition.note, fontSize = 9.sp, lineHeight = 15.sp, color = InkSoft)
        }
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
    emphasized: Boolean = false,
    accent: Boolean = false,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 9.sp, color = InkSoft)
        Text(
            value,
            fontSize = if (emphasized) 16.sp else 10.sp,
            fontWeight = if (emphasized || accent) FontWeight.Bold else FontWeight.Normal,
            color = if (accent) Lime else Ink,
        )
    }
}
