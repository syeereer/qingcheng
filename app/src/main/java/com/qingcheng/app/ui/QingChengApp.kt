package com.qingcheng.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.qingcheng.app.ui.components.ExerciseEntrySheet
import com.qingcheng.app.ui.components.MealEntrySheet
import com.qingcheng.app.ui.navigation.AppDestination
import com.qingcheng.app.ui.navigation.QingChengNavHost
import com.qingcheng.app.ui.screens.OnboardingScreen
import com.qingcheng.app.ui.screens.InventoryEditorDialog
import com.qingcheng.app.ui.screens.InventoryScreen
import com.qingcheng.app.ui.screens.DietSummaryScreen
import com.qingcheng.app.ui.screens.MealPlannerScreen
import com.qingcheng.app.ui.screens.MonthCalendarScreen
import com.qingcheng.app.ui.screens.SettingsScreen
import com.qingcheng.app.ui.screens.TodayScreen
import com.qingcheng.app.ui.screens.TrendsScreen
import java.time.LocalDate
import com.qingcheng.app.ui.theme.Paper

@Composable
fun QingChengApp(viewModel: QingChengViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showInventory by rememberSaveable { mutableStateOf(false) }
    val healthPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        viewModel.onHealthPermissionsResult(granted)
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        uri?.let(viewModel::exportData)
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    DisposableEffect(lifecycleOwner, state.profile) {
        if (state.profile == null) {
            onDispose {}
        } else {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.onAppResumed()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.profile == null -> {
                OnboardingScreen(
                    saving = state.onboardingSaving,
                    error = state.onboardingError,
                    onComplete = viewModel::completeOnboarding,
                )
            }

            else -> {
                QingChengNavHost { destination ->
                    when (destination) {
                        AppDestination.TODAY -> state.today?.let { today ->
                            TodayScreen(
                                state = today,
                                healthPermissionGranted = state.healthPermissionGranted,
                                healthBackgroundGranted = state.healthBackgroundGranted,
                                healthSyncing = state.healthSyncing,
                                onRequestHealthPermission = {
                                    if (state.healthAvailable) {
                                        healthPermissionLauncher.launch(viewModel.healthPermissions)
                                    } else {
                                        viewModel.showMessage("此设备不支持 Health Connect")
                                    }
                                },
                                onSyncHealth = viewModel::syncHealth,
                                onOpenHealthSyncSettings = viewModel::openHealthSharingSettings,
                                onAddMeal = viewModel::openMealSheet,
                                onAddExercise = viewModel::openExerciseSheet,
                                onEditSteps = viewModel::saveStepOverride,
                                onResetSteps = viewModel::clearStepOverride,
                                onEditWeight = viewModel::saveWeight,
                                onSaveEnergy = viewModel::saveEnergySettings,
                                onOpenInventory = { showInventory = true },
                                onPlanMeal = { viewModel.openMealPlanner() },
                                onPreviousDate = viewModel::selectPreviousDate,
                                onNextDate = viewModel::selectNextDate,
                                onOpenCalendar = viewModel::openMonthCalendar,
                                onEditMeal = viewModel::openMealEditor,
                            )
                        }

                        AppDestination.TRENDS -> state.trends?.let { trends ->
                            TrendsScreen(
                                state = trends,
                                onRangeChange = viewModel::setTrendRange,
                                onOpenCalendar = viewModel::openMonthCalendar,
                            )
                        }

                        AppDestination.DIET -> state.dietSummary?.let { summary ->
                            DietSummaryScreen(
                                state = summary,
                                onRangeChange = viewModel::setDietSummaryRange,
                                onRefreshInsight = viewModel::refreshDietInsights,
                                onSavePreference = viewModel::saveDietPreference,
                            )
                        }

                        AppDestination.SETTINGS -> SettingsScreen(
                            state = state,
                            onRequestHealthPermission = {
                                if (state.healthAvailable) {
                                    healthPermissionLauncher.launch(viewModel.healthPermissions)
                                } else {
                                    viewModel.showMessage("此设备不支持 Health Connect")
                                }
                            },
                            onSyncHealth = viewModel::syncHealth,
                            onOpenHealthSyncSettings = viewModel::openHealthSharingSettings,
                            onSaveProfile = viewModel::updateProfile,
                            onThemeChange = viewModel::setTheme,
                            onLoadModels = viewModel::loadModels,
                            onTestConnection = viewModel::testConnection,
                            onCheckUpdate = { viewModel.checkUpdate(manual = true) },
                            onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
                            onResumeUpdateInstall = viewModel::resumeUpdateInstall,
                            onOpenUnknownSources = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        "package:${context.packageName}".toUri(),
                                    ),
                                )
                            },
                            onExportData = {
                                exportLauncher.launch("qingcheng-${LocalDate.now()}.json")
                            },
                            onClearData = viewModel::clearAllData,
                        )
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 92.dp),
        )
    }

    state.mealSheet?.let { sheet ->
        MealEntrySheet(
            state = sheet,
            onTextChange = viewModel::updateMealText,
            onMealTypeChange = viewModel::setMealSheetType,
            onEstimate = viewModel::estimateMeal,
            onManual = viewModel::switchMealToManual,
            onReturnToInput = viewModel::returnToMealInput,
            onCaloriesChange = viewModel::updateMealCalories,
            onAddMealItem = viewModel::addMealItem,
            onRemoveMealItem = viewModel::removeMealItem,
            onMealItemNameChange = viewModel::updateMealItemName,
            onMealItemPortionChange = viewModel::updateMealItemPortion,
            onMealItemCaloriesChange = viewModel::updateMealItemCalories,
            onAddIngredient = viewModel::addMealIngredient,
            onRemoveIngredient = viewModel::removeMealIngredient,
            onIngredientNameChange = viewModel::updateMealIngredientName,
            onIngredientAmountChange = viewModel::updateMealIngredientAmount,
            onIngredientUnitChange = viewModel::updateMealIngredientUnit,
            onIngredientGramsChange = viewModel::updateMealIngredientGrams,
            onConfirm = viewModel::confirmMeal,
            onDismiss = viewModel::dismissMealSheet,
        )
    }
    state.exerciseSheet?.let { sheet ->
        ExerciseEntrySheet(
            state = sheet,
            onTextChange = viewModel::updateExerciseText,
            onEstimate = viewModel::estimateExercise,
            onManual = viewModel::switchExerciseToManual,
            onSelectType = viewModel::selectExerciseType,
            onMetricChange = viewModel::updateExerciseMetric,
            onModeChange = viewModel::selectExerciseCalculationMode,
            onToggleCalculation = viewModel::toggleExerciseCalculationDetails,
            onCaloriesChange = viewModel::updateExerciseCalories,
            onIncludedInStepsChange = viewModel::setExerciseIncludedInSteps,
            onConfirm = viewModel::confirmExercise,
            onDismiss = viewModel::dismissExerciseSheet,
        )
    }
    if (showInventory) {
        Dialog(
            onDismissRequest = { showInventory = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Paper) {
                InventoryScreen(
                    items = state.inventory,
                    onBack = { showInventory = false },
                    onAdd = viewModel::openInventoryEditor,
                    onEdit = { viewModel.openInventoryEditor(it.id) },
                    onPlanMeal = {
                        showInventory = false
                        viewModel.openMealPlanner()
                    },
                )
            }
        }
    }
    state.inventoryEditor?.let { editor ->
        InventoryEditorDialog(
            state = editor,
            onNameChange = viewModel::updateInventoryName,
            onAmountChange = viewModel::updateInventoryAmount,
            onUnitChange = viewModel::updateInventoryUnit,
            onSave = viewModel::saveInventoryItem,
            onDelete = viewModel::deleteInventoryItem,
            onDismiss = viewModel::dismissInventoryEditor,
        )
    }
    if (!showInventory) {
        state.mealPlanner?.let { planner ->
            Dialog(
                onDismissRequest = viewModel::dismissMealPlanner,
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(Modifier.fillMaxSize(), color = Paper) {
                    MealPlannerScreen(
                        state = planner,
                        inventory = state.inventory,
                        remainingCalories = state.today?.remainingCalories ?: 0,
                        targetCalories = state.today?.targetCalories ?: 0,
                        onBack = viewModel::dismissMealPlanner,
                        onOpenInventory = { showInventory = true },
                        onPreferenceTextChange = viewModel::updateMealPlannerPreferenceText,
                        onInventoryOnlyChange = viewModel::setMealPlannerInventoryOnly,
                        onMealTypeChange = viewModel::setMealPlannerType,
                        onGenerate = viewModel::generateMealPlan,
                        onSelectOption = viewModel::selectMealPlanOption,
                        onRefinementChange = viewModel::updateMealPlannerRefinement,
                        onRefine = viewModel::refineMealPlan,
                        onRecordChange = viewModel::setMealPlannerRecordMeal,
                        onDeductInventoryChange = viewModel::setMealPlannerDeductInventory,
                        onConfirm = viewModel::confirmMealPlan,
                    )
                }
            }
        }
    }
    state.monthCalendar?.let { calendar ->
        Dialog(
            onDismissRequest = viewModel::closeMonthCalendar,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Paper) {
                MonthCalendarScreen(
                    state = calendar,
                    selectedDate = state.selectedDate,
                    onBack = viewModel::closeMonthCalendar,
                    onPreviousMonth = { viewModel.shiftCalendarMonth(-1) },
                    onNextMonth = { viewModel.shiftCalendarMonth(1) },
                    onSelectDate = {
                        viewModel.selectDate(it)
                        viewModel.closeMonthCalendar()
                    },
                )
            }
        }
    }
}
