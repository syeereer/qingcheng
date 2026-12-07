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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qingcheng.app.BuildConfig
import com.qingcheng.app.data.settings.ModelSettings
import com.qingcheng.app.ui.QingChengUiState
import com.qingcheng.app.ui.UpdateUiState
import com.qingcheng.app.ui.components.BrandTopBar
import com.qingcheng.app.ui.components.Hairline
import com.qingcheng.app.ui.theme.DangerText
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.LimeDeep
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.MonoFamily
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.TomatoBorder
import com.qingcheng.app.ui.theme.TomatoTint
import com.qingcheng.app.ui.theme.White

@Composable
fun SettingsScreen(
    state: QingChengUiState,
    onRequestHealthPermission: () -> Unit,
    onSyncHealth: () -> Unit,
    onOpenHealthSyncSettings: () -> Unit,
    onLoadModels: (String, String) -> Unit,
    onTestConnection: (ModelSettings) -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onResumeUpdateInstall: () -> Unit,
    onOpenUnknownSources: () -> Unit,
    onExportData: () -> Unit,
    onClearData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmClear by remember { mutableStateOf(false) }
    var showUpdate by remember { mutableStateOf(false) }
    var showExerciseMethods by rememberSaveable { mutableStateOf(false) }
    var showModelSettings by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.updateState) {
        if (
            state.updateState is UpdateUiState.Available ||
            state.updateState is UpdateUiState.Required
        ) {
            showUpdate = true
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState()),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 22.dp)) {
            BrandTopBar(
                title = "设置",
                leadingIcon = Icons.Filled.Tune,
                trailingIcon = Icons.Filled.Info,
                trailingDescription = "关于",
            )
            Spacer(Modifier.height(14.dp))
            Text("LOCAL / PRIVATE", style = QcText.Kicker)
            Spacer(Modifier.height(4.dp))
            Text("我的轻秤", style = QcText.ScreenTitle, color = Ink)
        }
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            GroupTitle("身体与目标")
            SettingsCard {
                SettingsRow(
                    Icons.Filled.Person,
                    "身体资料",
                    state.profile?.let {
                        "${it.sex.label} · ${it.birthYear} 年 · ${it.heightCm.toInt()} cm"
                    } ?: "尚未设置",
                )
                Hairline()
                SettingsRow(
                    Icons.Filled.Flag,
                    "减重目标",
                    state.today?.let {
                        "%.1f kg → %.1f kg".format(it.weightKg, it.targetWeightKg)
                    } ?: "尚未设置",
                    trailingText = state.profile?.let { "${it.weeklyLossKg} kg / 周" },
                )
            }
            Spacer(Modifier.height(22.dp))

            GroupTitle(
                "Health Connect",
                action = when {
                    !state.healthAvailable -> "不可用"
                    state.healthPermissionGranted && state.healthBackgroundGranted -> "已授权"
                    state.healthPermissionGranted -> "仅前台"
                    else -> "未授权"
                },
                highlighted = state.healthPermissionGranted,
            )
            SettingsCard {
                SettingsRow(
                    Icons.AutoMirrored.Filled.DirectionsWalk,
                    "手机步数",
                    when {
                        !state.healthAvailable -> "此设备不支持 Health Connect"
                        state.healthPermissionGranted && state.healthBackgroundGranted ->
                            "点击刷新今日步数"

                        state.healthPermissionGranted ->
                            "已读取步数，后台同步未授权"

                        else -> "点击授权读取 Health Connect 步数"
                    },
                    trailingIcon = Icons.Filled.Refresh,
                    onClick = {
                        if (!state.healthAvailable) return@SettingsRow
                        if (state.healthPermissionGranted && state.healthBackgroundGranted) {
                            onSyncHealth()
                        } else {
                            onRequestHealthPermission()
                        }
                    },
                )
                Hairline()
                SettingsRow(
                    Icons.Filled.SystemUpdate,
                    "同步状态",
                    when {
                        state.healthSyncing -> "正在同步"
                        state.healthPermissionGranted && state.healthBackgroundGranted ->
                            "前台打开时自动同步，后台每日同步"

                        state.healthPermissionGranted ->
                            "前台打开时会读取，点击手机步数可重新授权后台读取"

                        else -> "授权后自动读取 Android 手机来源步数"
                    },
                )
                Hairline()
                SettingsRow(
                    Icons.Filled.Sync,
                    "一加健康同步",
                    "步数为 0 时，直接打开一加健康的 Health Connect 数据共享页面",
                    onClick = onOpenHealthSyncSettings,
                )
            }
            Spacer(Modifier.height(22.dp))

            GroupTitle("运动")
            SettingsCard {
                SettingsRow(
                    Icons.Filled.Calculate,
                    "运动计算方式",
                    "查看距离、时长、个数、步数和组数的估算公式",
                    onClick = { showExerciseMethods = true },
                )
            }
            Spacer(Modifier.height(22.dp))

            GroupTitle("模型配置", action = "仅存本机")
            SettingsCard {
                SettingsRow(
                    Icons.Filled.Bolt,
                    "模型与思考强度",
                    state.modelSettings.modelDisplayName
                        .ifBlank { state.modelSettings.modelName }
                        .ifBlank { "尚未选择模型" },
                    trailingText = reasoningEffortLabel(state.modelSettings.reasoningEffort),
                    onClick = { showModelSettings = true },
                )
            }
            Spacer(Modifier.height(22.dp))

            GroupTitle("更新", action = "当前 ${BuildConfig.VERSION_NAME}")
            SettingsCard {
                SettingsRow(
                    Icons.Filled.SystemUpdate,
                    "检查更新",
                    updateDescription(state.updateState),
                    trailingText = when (state.updateState) {
                        UpdateUiState.Checking -> "检查中"
                        UpdateUiState.Downloading -> "下载中"
                        UpdateUiState.ReadyToInstall -> "已下载"
                        else -> "检查"
                    },
                    onClick = {
                        when (val update = state.updateState) {
                            is UpdateUiState.Available -> {
                                showUpdate = true
                            }

                            is UpdateUiState.Required -> {
                                showUpdate = true
                            }

                            UpdateUiState.Downloading -> Unit
                            UpdateUiState.ReadyToInstall -> showUpdate = true
                            UpdateUiState.UnknownSourcesRequired -> onOpenUnknownSources()
                            else -> onCheckUpdate()
                        }
                    },
                )
            }
            if (state.updateState == UpdateUiState.UnknownSourcesRequired) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "安装权限",
                        icon = Icons.Filled.SystemUpdate,
                        onClick = onOpenUnknownSources,
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryButton(
                        text = "继续安装",
                        icon = Icons.Filled.Download,
                        onClick = onResumeUpdateInstall,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            GroupTitle("数据", action = "只保存在本机")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    text = "导出数据",
                    icon = Icons.Filled.Download,
                    onClick = onExportData,
                    modifier = Modifier.weight(1f),
                )
                DangerButton(
                    text = "清空数据",
                    icon = Icons.Filled.Delete,
                    onClick = { confirmClear = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("清空全部本地数据？") },
            text = { Text("饮食、体重、运动、步数和模型配置都会删除，无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        onClearData()
                    },
                ) { Text("清空", color = DangerText) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("取消") }
            },
        )
    }

    if (showUpdate) {
        UpdateDialog(
            state = state.updateState,
            onDismiss = { showUpdate = false },
            onDownload = {
                showUpdate = false
                onDownloadAndInstall()
            },
            onOpenSettings = {
                showUpdate = false
                onOpenUnknownSources()
            },
        )
    }
    if (showExerciseMethods) {
        Dialog(
            onDismissRequest = { showExerciseMethods = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Paper) {
                ExerciseMethodsScreen(onBack = { showExerciseMethods = false })
            }
        }
    }
    if (showModelSettings) {
        Dialog(
            onDismissRequest = { showModelSettings = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Paper) {
                ModelSettingsScreen(
                    state = state,
                    onBack = { showModelSettings = false },
                    onLoadModels = onLoadModels,
                    onSaveAndTest = onTestConnection,
                )
            }
        }
    }
}

private fun reasoningEffortLabel(value: String): String? = when (value.lowercase()) {
    "low", "minimal" -> "低"
    "medium" -> "中"
    "high" -> "高"
    "xhigh" -> "很高"
    "max" -> "最大"
    else -> null
}

private fun updateDescription(state: UpdateUiState): String = when (state) {
    UpdateUiState.Idle -> "点击检查 Gitee / GitHub 发布版本"
    UpdateUiState.Checking -> "正在读取更新清单"
    UpdateUiState.NotPublished -> "当前尚未发布 APK"
    UpdateUiState.UpToDate -> "已经是最新版本"
    is UpdateUiState.Available -> "发现新版本 ${state.manifest.versionName}"
    is UpdateUiState.Required -> "需要更新到 ${state.manifest.versionName}"
    UpdateUiState.Downloading -> "正在下载并校验 APK"
    UpdateUiState.ReadyToInstall -> "APK 已交给系统安装器"
    UpdateUiState.UnknownSourcesRequired -> "需要允许轻秤安装未知应用"
    is UpdateUiState.Failed -> state.message
}

@Composable
private fun UpdateDialog(
    state: UpdateUiState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val manifest = when (state) {
        is UpdateUiState.Available -> state.manifest
        is UpdateUiState.Required -> state.manifest
        else -> null
    }
    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateUiState.Required) onDismiss()
        },
        title = {
            Text(
                when (state) {
                    is UpdateUiState.Available -> "发现新版本 ${manifest?.versionName}"
                    is UpdateUiState.Required -> "需要更新到 ${manifest?.versionName}"
                    UpdateUiState.ReadyToInstall -> "等待系统安装"
                    UpdateUiState.UnknownSourcesRequired -> "需要安装权限"
                    else -> "更新"
                },
            )
        },
        text = {
            Text(
                when (state) {
                    is UpdateUiState.Available -> manifest?.releaseNotes.orEmpty()
                    is UpdateUiState.Required -> manifest?.releaseNotes.orEmpty()
                    UpdateUiState.ReadyToInstall -> "请在弹出的 Android 系统安装界面确认覆盖安装。"
                    UpdateUiState.UnknownSourcesRequired -> "请允许轻秤安装应用，然后重新点击更新。"
                    else -> ""
                },
                lineHeight = 19.sp,
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when (state) {
                        UpdateUiState.ReadyToInstall -> onDismiss()
                        UpdateUiState.UnknownSourcesRequired -> onOpenSettings()
                        else -> onDownload()
                    }
                },
            ) {
                Text(
                    when (state) {
                        UpdateUiState.UnknownSourcesRequired -> "去设置"
                        UpdateUiState.ReadyToInstall -> "知道了"
                        else -> "立即更新"
                    },
                )
            }
        },
        dismissButton = if (state is UpdateUiState.Required) {
            null
        } else {
            {
                TextButton(onClick = onDismiss) { Text("稍后") }
            }
        },
    )
}

@Composable
private fun GroupTitle(
    title: String,
    action: String? = null,
    highlighted: Boolean = false,
) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = QcText.Kicker)
        if (action != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (highlighted) {
                    Box(Modifier.size(5.dp).background(LimeDeep, CircleShape))
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    action,
                    fontSize = 9.sp,
                    fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (highlighted) LimeDeep else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp)),
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    trailingIcon: ImageVector? = null,
    onClick: () -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(17.dp), tint = InkSoft)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                fontSize = 9.sp,
                color = InkSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingText != null) {
            Spacer(Modifier.width(8.dp))
            Text(trailingText, fontSize = 9.sp, color = InkSoft, fontFamily = MonoFamily)
        }
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(26.dp).background(PaperDeep, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(trailingIcon, contentDescription = null, Modifier.size(14.dp), tint = Ink)
            }
        }
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, Modifier.size(15.dp), tint = InkSoft)
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            singleLine = true,
            trailingIcon = trailingIcon?.let { icon ->
                {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.clickable { onTrailingClick?.invoke() },
                    )
                }
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .background(Ink, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(15.dp), tint = White)
        Spacer(Modifier.width(7.dp))
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = White)
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .heightIn(min = 44.dp)
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(15.dp), tint = Ink)
        Spacer(Modifier.width(7.dp))
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}

@Composable
private fun DangerButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .heightIn(min = 44.dp)
            .background(TomatoTint, RoundedCornerShape(8.dp))
            .border(1.dp, TomatoBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(15.dp), tint = DangerText)
        Spacer(Modifier.width(7.dp))
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DangerText)
    }
}
