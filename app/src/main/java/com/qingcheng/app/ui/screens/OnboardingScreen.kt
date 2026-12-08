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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.Sex
import com.qingcheng.app.domain.UserProfile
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
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    saving: Boolean,
    error: String?,
    onComplete: (UserProfile, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    var sex by remember { mutableStateOf<Sex?>(null) }
    var birthYear by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var targetWeight by remember { mutableStateOf("") }
    var weeklyLoss by remember { mutableDoubleStateOf(0.5) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val visibleError = validationError ?: error
    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 34.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(38.dp)
                    .height(38.dp)
                    .background(Lime, CircleShape)
                    .border(1.dp, Ink, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Scale, contentDescription = null, Modifier.width(19.dp), tint = Ink)
            }
            Spacer(Modifier.width(11.dp))
            Text("轻秤", style = QcText.BrandName)
        }
        Spacer(Modifier.height(42.dp))
        Text("先把身体和目标说清楚", style = QcText.ScreenTitle, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "这些数据只保存在手机里，用来计算基础代谢和建议摄入。",
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = InkSoft,
        )
        Spacer(Modifier.height(26.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            if (index <= step) Ink else PaperDeep,
                            RoundedCornerShape(4.dp),
                        ),
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        when (step) {
            0 -> ProfileBasicsStep(
                selectedSex = sex,
                onSex = { sex = it },
                birthYear = birthYear,
                onBirthYear = { birthYear = it.filter(Char::isDigit).take(4) },
            )

            1 -> ProfileBodyStep(
                height = height,
                onHeight = { height = it.filterNumeric() },
                weight = weight,
                onWeight = { weight = it.filterNumeric() },
            )

            else -> ProfileGoalStep(
                targetWeight = targetWeight,
                onTargetWeight = { targetWeight = it.filterNumeric() },
                weeklyLoss = weeklyLoss,
                onWeeklyLoss = { weeklyLoss = it },
            )
        }

        if (visibleError != null) {
            Spacer(Modifier.height(14.dp))
            Text(visibleError, color = Tomato, fontSize = 11.sp)
        }

        Spacer(Modifier.height(30.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 0) {
                TextButton(
                    onClick = { step -= 1 },
                    modifier = Modifier.heightIn(min = 46.dp),
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(5.dp))
                    Text("上一步", color = Ink)
                }
            }
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
                    .background(Ink, RoundedCornerShape(8.dp))
                    .clickable(enabled = !saving) {
                        validationError = null
                        when (step) {
                            0 -> {
                                if (sex == null) {
                                    validationError = "请选择性别"
                                    return@clickable
                                }
                                val year = birthYear.toIntOrNull()
                                if (year == null || year !in 1900..LocalDate.now().year - 14) {
                                    validationError = "请填写有效的出生年份"
                                } else {
                                    step = 1
                                }
                            }

                            1 -> {
                                val heightValue = height.toDoubleOrNull()
                                val weightValue = weight.toDoubleOrNull()
                                if (heightValue == null || heightValue !in 100.0..250.0) {
                                    validationError = "身高应在 100–250 cm 之间"
                                } else if (weightValue == null || weightValue !in 25.0..350.0) {
                                    validationError = "体重应在 25–350 kg 之间"
                                } else {
                                    step = 2
                                }
                            }

                            else -> {
                                val currentWeight = weight.toDoubleOrNull()
                                val target = targetWeight.toDoubleOrNull()
                                if (currentWeight == null || target == null || target >= currentWeight) {
                                    validationError = "目标体重需要低于当前体重"
                                } else {
                                    val selectedSex = sex
                                    if (selectedSex == null) {
                                        validationError = "请选择性别"
                                        return@clickable
                                    }
                                    onComplete(
                                        UserProfile(
                                            sex = selectedSex,
                                            birthYear = birthYear.toInt(),
                                            heightCm = height.toDouble(),
                                            targetWeightKg = target,
                                            weeklyLossKg = weeklyLoss,
                                        ),
                                        currentWeight,
                                    )
                                }
                            }
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (step == 2) {
                        if (saving) "正在保存…" else "开始使用"
                    } else {
                        "下一步"
                    },
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
                if (step < 2) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = White)
                }
            }
        }
    }
}

@Composable
private fun ProfileBasicsStep(
    selectedSex: Sex?,
    onSex: (Sex) -> Unit,
    birthYear: String,
    onBirthYear: (String) -> Unit,
) {
    Text("基础资料", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Sex.entries.forEach { sex ->
            val selected = sex == selectedSex
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
                    .background(if (selected) Ink else White, RoundedCornerShape(8.dp))
                    .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(8.dp))
                    .clickable { onSex(sex) },
                contentAlignment = Alignment.Center,
            ) {
                Text(sex.label, color = if (selected) White else Ink, fontSize = 12.sp)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(
        value = birthYear,
        onValueChange = onBirthYear,
        label = { Text("出生年份") },
        placeholder = { Text("例如 1990") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProfileBodyStep(
    height: String,
    onHeight: (String) -> Unit,
    weight: String,
    onWeight: (String) -> Unit,
) {
    Text("身体数据", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(
        value = height,
        onValueChange = onHeight,
        label = { Text("身高（cm）") },
        placeholder = { Text("填写身高") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = weight,
        onValueChange = onWeight,
        label = { Text("当前体重（kg）") },
        placeholder = { Text("填写当前体重") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProfileGoalStep(
    targetWeight: String,
    onTargetWeight: (String) -> Unit,
    weeklyLoss: Double,
    onWeeklyLoss: (Double) -> Unit,
) {
    Text("减重目标", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(
        value = targetWeight,
        onValueChange = onTargetWeight,
        label = { Text("目标体重（kg）") },
        placeholder = { Text("填写目标体重") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(17.dp))
    Text("每周减重速度", fontSize = 11.sp, color = InkSoft)
    Spacer(Modifier.height(9.dp))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeeklyLossStepButton(
            text = "−",
            enabled = weeklyLoss > 0.1,
            onClick = {
                onWeeklyLoss(
                    (((weeklyLoss - 0.1) * 10).roundToInt() / 10.0).coerceAtLeast(0.1),
                )
            },
        )
        Box(
            Modifier
                .weight(1f)
                .heightIn(min = 44.dp)
                .background(White, RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("%.1f kg / 周".format(weeklyLoss), fontSize = 10.sp, color = Ink)
        }
        WeeklyLossStepButton(
            text = "+",
            enabled = weeklyLoss < 1.0,
            onClick = {
                onWeeklyLoss(
                    (((weeklyLoss + 0.1) * 10).roundToInt() / 10.0).coerceAtMost(1.0),
                )
            },
        )
    }
}

@Composable
private fun WeeklyLossStepButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .width(44.dp)
            .heightIn(min = 44.dp)
            .background(if (enabled) White else PaperDeep, CircleShape)
            .border(1.dp, Line, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 20.sp, color = if (enabled) Ink else InkSoft)
    }
}

private fun String.filterNumeric(): String =
    filterIndexed { index, char ->
        char.isDigit() || (char == '.' && index > 0 && count { it == '.' } <= 1)
    }
