package com.qingcheng.app.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qingcheng.app.QingChengApplication
import com.qingcheng.app.data.ExerciseWithDate
import com.qingcheng.app.data.MealGroupWithDate
import com.qingcheng.app.data.health.HealthConnectManager
import com.qingcheng.app.data.local.DailyEnergySettingsEntity
import com.qingcheng.app.data.local.ExerciseEntryEntity
import com.qingcheng.app.data.local.HealthDailyEntity
import com.qingcheng.app.data.local.MealWithItems
import com.qingcheng.app.data.settings.ModelSettings
import com.qingcheng.app.data.settings.AvailableModel
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.data.update.InstallLaunchResult
import com.qingcheng.app.data.update.UpdateCheckResult
import com.qingcheng.app.data.update.UpdateManifest
import com.qingcheng.app.domain.EnergyBreakdown
import com.qingcheng.app.domain.EnergyCalculator
import com.qingcheng.app.domain.EnergyMode
import com.qingcheng.app.domain.ExerciseCatalog
import com.qingcheng.app.domain.ExerciseEstimate
import com.qingcheng.app.domain.ExerciseMetricType
import com.qingcheng.app.domain.ExerciseMetrics
import com.qingcheng.app.domain.ExerciseRecord
import com.qingcheng.app.domain.DietIngredientTotal
import com.qingcheng.app.domain.DietInsight
import com.qingcheng.app.domain.DietPreference
import com.qingcheng.app.domain.HealthySubstitution
import com.qingcheng.app.domain.MealEstimate
import com.qingcheng.app.domain.MealIngredient
import com.qingcheng.app.domain.MealItemEstimate
import com.qingcheng.app.domain.MealPlanDish
import com.qingcheng.app.domain.MealPlanOption
import com.qingcheng.app.domain.MealType
import com.qingcheng.app.domain.InventoryItem
import com.qingcheng.app.domain.TrendDay
import com.qingcheng.app.domain.UserProfile
import com.qingcheng.app.domain.WeightProjectionPoint
import com.qingcheng.app.domain.WeightRecord
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.roundToInt

data class TodayUiState(
    val date: LocalDate,
    val targetCalories: Int,
    val consumedCalories: Int,
    val remainingCalories: Int,
    val deficitCalories: Int,
    val energy: EnergyBreakdown,
    val importedSteps: Int,
    val effectiveSteps: Int,
    val stepOverride: Int?,
    val meals: List<com.qingcheng.app.domain.MealGroup>,
    val exercises: List<ExerciseRecord>,
    val weightKg: Double,
    val weightChangeKg: Double,
    val targetWeightKg: Double,
)

data class TrendsUiState(
    val rangeDays: Int,
    val days: List<TrendDay>,
    val weights: List<WeightRecord>,
    val latestWeightKg: Double,
    val latestWeightDate: LocalDate? = null,
    val weightChangeKg: Double,
    val averageIntake: Int,
    val averageExpenditure: Int,
    val averageSteps: Int,
    val goalDays: Int,
    val targetCalories: Int,
    val plannedWeightProjection: List<WeightProjectionPoint> = emptyList(),
    val deficitWeightProjection: List<WeightProjectionPoint> = emptyList(),
    val averageDeficitKcal: Int? = null,
    val deficitSampleDays: Int = 0,
)

data class InventoryEditorState(
    val itemId: String? = null,
    val name: String = "",
    val amount: String = "",
    val unit: String = "",
    val error: String? = null,
)

data class MealPlannerState(
    val mealType: MealType = MealType.LUNCH,
    val preferenceText: String = "",
    val inventoryOnly: Boolean = false,
    val loading: Boolean = false,
    val options: List<MealPlanOption> = emptyList(),
    val selectedOptionId: String? = null,
    val refinementText: String = "",
    val refining: Boolean = false,
    val recordMeal: Boolean = true,
    val deductInventory: Boolean = true,
    val error: String? = null,
    val assumptions: List<String> = emptyList(),
)

data class CalendarDayState(
    val date: LocalDate,
    val expenditureKcal: Int?,
)

data class MonthCalendarState(
    val month: YearMonth,
    val days: List<CalendarDayState>,
    val basalMetabolismKcal: Int,
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object NotPublished : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val manifest: UpdateManifest) : UpdateUiState
    data class Required(val manifest: UpdateManifest) : UpdateUiState
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long?,
    ) : UpdateUiState
    data object Verifying : UpdateUiState
    data object ReadyToInstall : UpdateUiState
    data object UnknownSourcesRequired : UpdateUiState
    data class Failed(val message: String) : UpdateUiState
}

data class MealSheetState(
    val editingMealId: String? = null,
    val mealType: MealType,
    val date: LocalDate = LocalDate.now(),
    val rawText: String = "",
    val estimating: Boolean = false,
    val estimate: MealEstimate? = null,
    val editedCalories: String = "",
    val manualMode: Boolean = false,
    val ingredients: List<MealIngredientDraft> = emptyList(),
    val legacyNeedsReview: Boolean = false,
    val error: String? = null,
)

data class MealIngredientDraft(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val amount: String = "",
    val unit: String = "",
    val grams: String = "",
)

data class DietSummaryUiState(
    val rangeDays: Int = 30,
    val ingredients: List<DietIngredientTotal> = emptyList(),
    val completeMealCount: Int = 0,
    val incompleteMealCount: Int = 0,
    val preference: DietPreference? = null,
    val insight: DietInsight? = null,
    val loading: Boolean = false,
    val insightLoading: Boolean = false,
    val error: String? = null,
)

data class ExerciseSheetState(
    val rawText: String = "",
    val estimating: Boolean = false,
    val estimate: ExerciseEstimate? = null,
    val typeKey: String = ExerciseCatalog.OTHER_KEY,
    val metrics: ExerciseMetrics = ExerciseMetrics(),
    val calculationMode: ExerciseMetricType = ExerciseMetricType.DURATION,
    val intensity: String = "中等",
    val calculatedCalories: Int? = null,
    val formula: String? = null,
    val explanation: String? = null,
    val assumptions: List<String> = emptyList(),
    val showCalculation: Boolean = false,
    val editedCalories: String = "",
    val manualMode: Boolean = false,
    val includedInSteps: Boolean = false,
    val error: String? = null,
)

data class QingChengUiState(
    val loading: Boolean = true,
    val profile: UserProfile? = null,
    val today: TodayUiState? = null,
    val trends: TrendsUiState? = null,
    val dietSummary: DietSummaryUiState? = null,
    val modelSettings: ModelSettings = ModelSettings(),
    val modelCatalog: List<AvailableModel> = emptyList(),
    val modelCatalogLoading: Boolean = false,
    val modelCatalogError: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val theme: AppTheme = AppTheme.MINIMAL,
    val inventory: List<InventoryItem> = emptyList(),
    val inventoryEditor: InventoryEditorState? = null,
    val mealPlanner: MealPlannerState? = null,
    val monthCalendar: MonthCalendarState? = null,
    val healthAvailable: Boolean = false,
    val healthPermissionGranted: Boolean = false,
    val healthBackgroundGranted: Boolean = false,
    val healthSyncing: Boolean = false,
    val connectionTesting: Boolean = false,
    val connectionResult: String? = null,
    val updateState: UpdateUiState = UpdateUiState.Idle,
    val mealSheet: MealSheetState? = null,
    val exerciseSheet: ExerciseSheetState? = null,
    val onboardingSaving: Boolean = false,
    val onboardingError: String? = null,
    val message: String? = null,
)

class QingChengViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val container = (application as QingChengApplication).container
    private val repository = container.repository
    private val settingsRepository = container.settingsRepository
    private val healthManager = container.healthConnectManager
    private val openAiClient = container.openAiClient
    private val updateManager = container.updateManager
    private val json = Json { prettyPrint = true }

    private val _state = MutableStateFlow(QingChengUiState())
    val state: StateFlow<QingChengUiState> = _state.asStateFlow()
    val healthPermissions: Set<String> = container.healthConnectManager.readPermissions

    private var refreshJob: Job? = null
    private var trendRangeDays = 7
    private var pendingUpdateFile: File? = null

    init {
        refreshAll()
        if (!com.qingcheng.app.BuildConfig.DEBUG) {
            viewModelScope.launch {
                runCatching { updateManager.check(manual = false) }.onSuccess(::applyUpdateResult)
            }
        }
    }

    fun refreshAll(syncHealth: Boolean = true) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(loading = it.profile == null) }
            runCatching {
                val profile = repository.getProfile()
                val modelSettings = settingsRepository.modelSettings()
                val theme = settingsRepository.appTheme()
                val inventory = repository.getInventory()
                val selectedDate = _state.value.selectedDate
                val dietSummary = buildDietSummary(_state.value.dietSummary?.rangeDays ?: 30)
                val healthAvailable = healthManager.isAvailable()
                val permissions = healthManager.grantedPermissions()
                if (syncHealth && selectedDate == LocalDate.now() && profile != null && healthAvailable &&
                    permissions.contains(healthManager.stepsPermission)
                ) {
                    _state.update { it.copy(healthSyncing = true) }
                    healthManager.syncAndStore(selectedDate)
                }
                val snapshot = profile?.let { buildSnapshot(it, selectedDate) }
                _state.update {
                    it.copy(
                        loading = false,
                        profile = profile,
                        today = snapshot?.first,
                        trends = snapshot?.second,
                        modelSettings = modelSettings,
                        theme = theme,
                        inventory = inventory,
                        dietSummary = dietSummary,
                        healthAvailable = healthAvailable,
                        healthPermissionGranted = permissions.contains(healthManager.stepsPermission),
                        healthBackgroundGranted = permissions.contains(healthManager.backgroundPermission),
                        healthSyncing = false,
                        onboardingError = null,
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        loading = false,
                        healthSyncing = false,
                        message = it.message ?: "加载数据失败",
                    )
                }
            }
        }
    }

    fun setTrendRange(days: Int) {
        trendRangeDays = if (days == 30) 30 else 7
        refreshAll(syncHealth = false)
    }

    fun setDietSummaryRange(days: Int) {
        val range = days.takeIf { it in listOf(7, 30, 90) } ?: 30
        _state.update {
            it.copy(
                dietSummary = (it.dietSummary ?: DietSummaryUiState()).copy(
                    rangeDays = range,
                    loading = true,
                    error = null,
                ),
            )
        }
        viewModelScope.launch {
            runCatching { buildDietSummary(range) }
                .onSuccess { summary ->
                    _state.update { it.copy(dietSummary = summary) }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            dietSummary = (it.dietSummary ?: DietSummaryUiState()).copy(
                                rangeDays = range,
                                loading = false,
                                error = it.message ?: "加载饮食总结失败",
                            ),
                        )
                    }
                }
        }
    }

    fun refreshDietInsights() {
        val current = _state.value.dietSummary ?: return
        if (current.insightLoading) return
        _state.update {
            it.copy(dietSummary = current.copy(insightLoading = true, error = null))
        }
        viewModelScope.launch {
            runCatching {
                val end = LocalDate.now()
                val meals = repository.getMeals(end.minusDays(6), end)
                    .filter { it.group.hasIngredientDetails }
                val totals = aggregateDietIngredients(meals)
                openAiClient.summarizeDiet(
                    rangeDays = 7,
                    ingredients = totals,
                    mealDescriptions = meals.map {
                        "${it.date} ${it.group.type.label}：${it.group.rawText}"
                    },
                    currentPreference = current.preference?.summary.orEmpty(),
                )
            }.onSuccess { insight ->
                runCatching {
                    repository.saveDietPreference(
                        summary = insight.preferenceSummary,
                        manuallyEdited = false,
                    )
                }
                val preference = repository.getDietPreference()
                _state.update {
                    it.copy(
                        dietSummary = (it.dietSummary ?: current).copy(
                            insight = insight,
                            preference = preference,
                            insightLoading = false,
                            error = null,
                        ),
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        dietSummary = (it.dietSummary ?: current).copy(
                            insightLoading = false,
                            error = it.message ?: "生成饮食偏好失败",
                        ),
                    )
                }
            }
        }
    }

    fun saveDietPreference(summary: String) {
        if (summary.isBlank()) {
            showMessage("偏好内容不能为空")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveDietPreference(summary, manuallyEdited = true)
            }.onSuccess {
                val preference = repository.getDietPreference()
                _state.update {
                    it.copy(
                        dietSummary = it.dietSummary?.copy(
                            preference = preference,
                            error = null,
                        ),
                    )
                }
                showMessage("饮食偏好已更新")
            }.onFailure {
                showMessage(it.message ?: "保存饮食偏好失败")
            }
        }
    }

    fun selectPreviousDate() {
        _state.update { it.copy(selectedDate = it.selectedDate.minusDays(1), monthCalendar = null) }
        refreshAll(syncHealth = false)
    }

    fun selectNextDate() {
        _state.update { it.copy(selectedDate = it.selectedDate.plusDays(1), monthCalendar = null) }
        refreshAll(syncHealth = false)
    }

    fun selectDate(date: LocalDate) {
        _state.update { it.copy(selectedDate = date, monthCalendar = null) }
        refreshAll(syncHealth = false)
    }

    fun openMonthCalendar() {
        viewModelScope.launch {
            loadMonthCalendar(YearMonth.from(_state.value.selectedDate))
        }
    }

    fun shiftCalendarMonth(offset: Long) {
        val month = _state.value.monthCalendar?.month ?: YearMonth.from(_state.value.selectedDate)
        viewModelScope.launch {
            loadMonthCalendar(month.plusMonths(offset))
        }
    }

    fun closeMonthCalendar() {
        _state.update { it.copy(monthCalendar = null) }
    }

    fun setTheme(theme: AppTheme) {
        _state.update { it.copy(theme = theme) }
        viewModelScope.launch {
            settingsRepository.saveAppTheme(theme)
        }
    }

    fun completeOnboarding(profile: UserProfile, currentWeightKg: Double) {
        if (_state.value.onboardingSaving) return
        _state.update { it.copy(onboardingSaving = true, onboardingError = null) }
        viewModelScope.launch {
            runCatching {
                repository.saveProfile(profile, currentWeightKg, LocalDate.now().toEpochDay())
            }.onSuccess {
                _state.update { it.copy(onboardingSaving = false) }
                refreshAll()
            }.onFailure {
                _state.update {
                    it.copy(
                        onboardingSaving = false,
                        onboardingError = it.message ?: "保存失败",
                    )
                }
            }
        }
    }

    fun updateProfile(profile: UserProfile) {
        val currentWeightKg = _state.value.today?.weightKg
        if (currentWeightKg == null) {
            showMessage("请先记录当前体重")
            return
        }
        if (profile.birthYear !in 1900..LocalDate.now().year - 14) {
            showMessage("请填写有效的出生年份")
            return
        }
        if (profile.heightCm !in 100.0..250.0) {
            showMessage("身高应在 100–250 cm 之间")
            return
        }
        if (profile.targetWeightKg !in 25.0..350.0 || profile.targetWeightKg >= currentWeightKg) {
            showMessage("目标体重需要低于当前体重")
            return
        }
        if (profile.weeklyLossKg !in 0.1..1.0) {
            showMessage("请选择有效的每周减重速度")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveProfile(profile, currentWeightKg, LocalDate.now().toEpochDay())
            }.onSuccess {
                showMessage("身体与目标已更新")
                refreshAll(syncHealth = false)
            }.onFailure {
                showMessage(it.message ?: "保存身体与目标失败")
            }
        }
    }

    fun onHealthPermissionsResult(granted: Set<String>) {
        val hasSteps = granted.contains(healthManager.stepsPermission)
        _state.update {
            it.copy(
                healthPermissionGranted = hasSteps,
                healthBackgroundGranted = granted.contains(healthManager.backgroundPermission),
            )
        }
        if (hasSteps) {
            refreshAll(syncHealth = true)
        } else {
            showMessage("未授权读取步数")
        }
    }

    fun onAppResumed() {
        if (_state.value.profile == null || _state.value.loading) return
        viewModelScope.launch {
            val available = healthManager.isAvailable()
            val permissions = healthManager.grantedPermissions()
            _state.update {
                it.copy(
                    healthAvailable = available,
                    healthPermissionGranted = permissions.contains(healthManager.stepsPermission),
                    healthBackgroundGranted = permissions.contains(healthManager.backgroundPermission),
                )
            }
            if (
                available &&
                permissions.contains(healthManager.stepsPermission) &&
                _state.value.today != null
            ) {
                syncHealth()
            }
        }
    }

    fun openHealthSharingSettings() {
        if (!healthManager.openHealthSharingSettings()) {
            showMessage("未找到系统健康应用，请到系统设置中开启 Health Connect 数据共享")
        }
    }

    fun syncHealth() {
        if (_state.value.healthSyncing) return
        _state.update { it.copy(healthSyncing = true) }
        viewModelScope.launch {
            healthManager.syncAndStore(_state.value.selectedDate)
                .onSuccess {
                    _state.update { it.copy(healthSyncing = false) }
                    refreshAll(syncHealth = false)
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            healthSyncing = false,
                            message = it.message ?: "步数同步失败",
                        )
                    }
                }
        }
    }

    fun saveStepOverride(steps: Int) {
        viewModelScope.launch {
            runCatching {
                repository.saveStepOverride(_state.value.selectedDate, steps.coerceAtLeast(0))
            }.onSuccess {
                showMessage("今日步数已调整")
                refreshAll(syncHealth = false)
            }.onFailure { showMessage(it.message ?: "步数调整失败") }
        }
    }

    fun clearStepOverride() {
        viewModelScope.launch {
            runCatching { repository.clearStepOverride(_state.value.selectedDate) }
                .onSuccess {
                    showMessage("已恢复 Health Connect 自动步数")
                    refreshAll(syncHealth = true)
                }
                .onFailure { showMessage(it.message ?: "恢复自动步数失败") }
        }
    }

    fun saveWeight(weightKg: Double) {
        if (weightKg !in 25.0..350.0) {
            showMessage("体重应在 25–350 kg 之间")
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveWeight(_state.value.selectedDate, weightKg) }
                .onSuccess {
                    showMessage("体重已记录")
                    refreshAll(syncHealth = false)
                }
                .onFailure { showMessage(it.message ?: "体重记录失败") }
        }
    }

    fun saveEnergySettings(
        mode: EnergyMode,
        adjustmentKcal: Int,
        manualOverrideKcal: Int?,
    ) {
        if (mode == EnergyMode.MANUAL_OVERRIDE && (manualOverrideKcal ?: 0) <= 0) {
            showMessage("请输入有效的手动总消耗")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveEnergySettings(
                    _state.value.selectedDate,
                    mode,
                    adjustmentKcal,
                    manualOverrideKcal,
                )
            }.onSuccess {
                showMessage("每日消耗口径已更新")
                refreshAll(syncHealth = false)
            }.onFailure { showMessage(it.message ?: "保存失败") }
        }
    }

    fun openInventoryEditor(itemId: String? = null) {
        val item = itemId?.let { id -> _state.value.inventory.firstOrNull { it.id == id } }
        _state.update {
            it.copy(
                inventoryEditor = InventoryEditorState(
                    itemId = item?.id,
                    name = item?.name.orEmpty(),
                    amount = item?.amount?.let { value -> "%.1f".format(value) }.orEmpty(),
                    unit = item?.unit.orEmpty(),
                ),
            )
        }
    }

    fun updateInventoryName(value: String) {
        _state.update { it.copy(inventoryEditor = it.inventoryEditor?.copy(name = value, error = null)) }
    }

    fun updateInventoryAmount(value: String) {
        _state.update {
            it.copy(
                inventoryEditor = it.inventoryEditor?.copy(
                    amount = value.filterIndexed { index, char ->
                        char.isDigit() || (char == '.' && index > 0 && value.count { c -> c == '.' } <= 1)
                    },
                    error = null,
                ),
            )
        }
    }

    fun updateInventoryUnit(value: String) {
        _state.update { it.copy(inventoryEditor = it.inventoryEditor?.copy(unit = value, error = null)) }
    }

    fun dismissInventoryEditor() {
        _state.update { it.copy(inventoryEditor = null) }
    }

    fun saveInventoryItem() {
        val editor = _state.value.inventoryEditor ?: return
        val amount = editor.amount.toDoubleOrNull()
        when {
            editor.name.isBlank() -> {
                _state.update { it.copy(inventoryEditor = editor.copy(error = "请填写食材名称")) }
                return
            }

            amount == null || amount <= 0.0 -> {
                _state.update { it.copy(inventoryEditor = editor.copy(error = "数量需要大于 0")) }
                return
            }

            editor.unit.isBlank() -> {
                _state.update { it.copy(inventoryEditor = editor.copy(error = "请填写单位")) }
                return
            }
        }
        viewModelScope.launch {
            runCatching {
                repository.saveInventoryItem(
                    id = editor.itemId,
                    name = editor.name,
                    amount = amount,
                    unit = editor.unit,
                )
            }.onSuccess {
                _state.update { it.copy(inventoryEditor = null) }
                showMessage(if (editor.itemId == null) "食材已加入冰箱" else "食材已更新")
                refreshAll(syncHealth = false)
            }.onFailure {
                _state.update {
                    it.copy(inventoryEditor = editor.copy(error = it.message ?: "保存食材失败"))
                }
            }
        }
    }

    fun deleteInventoryItem() {
        val editor = _state.value.inventoryEditor ?: return
        val id = editor.itemId ?: return
        viewModelScope.launch {
            runCatching { repository.deleteInventoryItem(id) }
                .onSuccess {
                    _state.update { it.copy(inventoryEditor = null) }
                    showMessage("食材已移出冰箱")
                    refreshAll(syncHealth = false)
                }
                .onFailure { showMessage(it.message ?: "删除食材失败") }
        }
    }

    fun openMealPlanner(mealType: MealType = MealType.LUNCH) {
        _state.update {
            it.copy(
                mealPlanner = MealPlannerState(
                    mealType = mealType,
                ),
            )
        }
    }

    fun dismissMealPlanner() {
        _state.update { it.copy(mealPlanner = null) }
    }

    fun updateMealPlannerPreferenceText(value: String) {
        _state.update {
            it.copy(mealPlanner = it.mealPlanner?.copy(preferenceText = value, error = null))
        }
    }

    fun setMealPlannerInventoryOnly(value: Boolean) {
        _state.update {
            it.copy(
                mealPlanner = it.mealPlanner?.copy(
                    inventoryOnly = value,
                    options = emptyList(),
                    selectedOptionId = null,
                    error = null,
                ),
            )
        }
    }

    fun setMealPlannerType(type: MealType) {
        _state.update { it.copy(mealPlanner = it.mealPlanner?.copy(mealType = type)) }
    }

    fun selectMealPlanOption(id: String) {
        _state.update {
            it.copy(mealPlanner = it.mealPlanner?.copy(selectedOptionId = id))
        }
    }

    fun updateMealPlannerRefinement(value: String) {
        _state.update {
            it.copy(mealPlanner = it.mealPlanner?.copy(refinementText = value, error = null))
        }
    }

    fun setMealPlannerRecordMeal(record: Boolean) {
        _state.update {
            it.copy(
                mealPlanner = it.mealPlanner?.copy(
                    recordMeal = record,
                    deductInventory = if (record) it.mealPlanner.deductInventory else false,
                ),
            )
        }
    }

    fun setMealPlannerDeductInventory(deduct: Boolean) {
        _state.update {
            it.copy(mealPlanner = it.mealPlanner?.copy(deductInventory = deduct))
        }
    }

    fun generateMealPlan() {
        val planner = _state.value.mealPlanner ?: return
        val profile = _state.value.profile ?: return
        val today = _state.value.today ?: return
        val inventoryText = currentInventoryText()
        if (inventoryText.isBlank()) {
            _state.update { it.copy(mealPlanner = planner.copy(error = "请先在库存中添加食材")) }
            return
        }
        _state.update { it.copy(mealPlanner = planner.copy(loading = true, error = null)) }
        viewModelScope.launch {
            runCatching {
                openAiClient.generateMealPlans(
                    mealType = planner.mealType,
                    remainingCalories = today.remainingCalories,
                    targetCalories = today.targetCalories,
                    weeklyLossKg = profile.weeklyLossKg,
                    inventoryText = inventoryText,
                    preferenceText = planner.preferenceText,
                    inventoryOnly = planner.inventoryOnly,
                )
            }.onSuccess { recommendation ->
                _state.update {
                    it.copy(
                        mealPlanner = it.mealPlanner?.copy(
                            loading = false,
                            options = recommendation.options,
                            selectedOptionId = recommendation.options.firstOrNull()?.id,
                            error = null,
                            assumptions = recommendation.assumptions,
                        ),
                    )
                }
            }.onFailure {
                Log.e(LOG_TAG, "Meal plan generation failed", it)
                _state.update {
                    it.copy(
                        mealPlanner = it.mealPlanner?.copy(
                            loading = false,
                            error = it.message ?: "生成配餐失败",
                        ),
                    )
                }
            }
        }
    }

    fun refineMealPlan() {
        val planner = _state.value.mealPlanner ?: return
        val profile = _state.value.profile ?: return
        val today = _state.value.today ?: return
        val inventoryText = currentInventoryText()
        val current = planner.options.firstOrNull { it.id == planner.selectedOptionId }
            ?: planner.options.firstOrNull()
            ?: return
        if (planner.refinementText.isBlank()) {
            _state.update {
                it.copy(mealPlanner = planner.copy(error = "先写下想怎么调整"))
            }
            return
        }
        _state.update {
            it.copy(mealPlanner = planner.copy(refining = true, error = null))
        }
        viewModelScope.launch {
            runCatching {
                openAiClient.refineMealPlan(
                    mealType = planner.mealType,
                    remainingCalories = today.remainingCalories,
                    targetCalories = today.targetCalories,
                    weeklyLossKg = profile.weeklyLossKg,
                    inventoryText = inventoryText,
                    preferenceText = planner.preferenceText,
                    inventoryOnly = planner.inventoryOnly,
                    currentOption = current,
                    refinement = planner.refinementText,
                )
            }.onSuccess { refined ->
                _state.update { currentState ->
                    val latest = currentState.mealPlanner ?: return@update currentState
                    currentState.copy(
                        mealPlanner = latest.copy(
                            refining = false,
                            options = latest.options.map { option ->
                                if (option.id == current.id) refined else option
                            },
                            selectedOptionId = refined.id,
                            refinementText = "",
                            error = null,
                        ),
                    )
                }
                showMessage("已按你的要求调整这套")
            }.onFailure {
                val fallback = current.copy(
                    description = "已保留当前搭配，AI 暂时没有返回结构化调整结果。",
                )
                _state.update {
                    val latest = it.mealPlanner ?: return@update it
                    it.copy(
                        mealPlanner = latest.copy(
                            refining = false,
                            options = latest.options.map { option ->
                                if (option.id == current.id) fallback else option
                            },
                            selectedOptionId = fallback.id,
                            refinementText = "",
                            error = null,
                        ),
                    )
                }
                showMessage("AI 暂时不可用，已保留当前搭配")
            }
        }
    }

    fun confirmMealPlan() {
        val planner = _state.value.mealPlanner ?: return
        val selected = planner.options.firstOrNull { it.id == planner.selectedOptionId }
            ?: planner.options.firstOrNull()
            ?: return
        val selectedDate = _state.value.selectedDate
        viewModelScope.launch {
            runCatching {
                if (planner.recordMeal) {
                    val items = selected.dishes.mapIndexed { index, dish ->
                        val ratio = if (selected.calories > 0) {
                            dish.calories.toDouble() / selected.calories
                        } else {
                            0.0
                        }
                        MealItemEstimate(
                            name = dish.name,
                            amountText = dish.portion,
                            estimatedGrams = null,
                            calories = dish.calories,
                            proteinGrams = selected.proteinGrams * ratio,
                            carbsGrams = selected.carbsGrams * ratio,
                            fatGrams = selected.fatGrams * ratio,
                            confidence = 0.7,
                        )
                    }
                    repository.saveMeal(
                        date = selectedDate,
                        mealType = planner.mealType,
                        rawText = selected.name,
                        estimate = MealEstimate(
                            items = items,
                            ingredients = selected.ingredients.map {
                                MealIngredient(
                                    name = it.name,
                                    amount = it.amount,
                                    unit = it.unit,
                                )
                            },
                            assumptions = selected.assumptions,
                        ),
                    )
                }
                if (planner.recordMeal && planner.deductInventory) {
                    repository.deductInventory(selected.ingredients)
                }
            }.onSuccess {
                _state.update { it.copy(mealPlanner = null) }
                showMessage(if (planner.recordMeal) "配餐已记录" else "配餐方案已关闭")
                refreshAll(syncHealth = false)
            }.onFailure {
                _state.update { it.copy(mealPlanner = planner.copy(error = it.message ?: "保存配餐失败")) }
            }
        }
    }

    fun openMealSheet(type: MealType) {
        _state.update {
            it.copy(
                mealSheet = MealSheetState(
                    mealType = type,
                    date = it.selectedDate,
                    ingredients = listOf(MealIngredientDraft()),
                ),
            )
        }
    }

    fun openMealEditor(meal: com.qingcheng.app.domain.MealGroup) {
        _state.update {
            it.copy(
                mealSheet = MealSheetState(
                    editingMealId = meal.id,
                    mealType = meal.type,
                    date = it.selectedDate,
                    rawText = meal.rawText,
                    estimate = MealEstimate(
                        items = meal.items,
                        ingredients = meal.ingredients,
                    ),
                    editedCalories = meal.calories.toString(),
                    ingredients = meal.ingredients
                        .map {
                            MealIngredientDraft(
                                name = it.name,
                                amount = formatIngredientAmount(it.amount),
                                unit = it.unit,
                                grams = it.grams?.let(::formatIngredientAmount).orEmpty(),
                            )
                        }
                        .ifEmpty { listOf(MealIngredientDraft()) },
                    legacyNeedsReview = meal.ingredients.isEmpty(),
                ),
            )
        }
    }

    fun setMealSheetType(type: MealType) {
        _state.update {
            it.copy(
                mealSheet = it.mealSheet?.copy(
                    mealType = type,
                    error = null,
                ),
            )
        }
    }

    fun returnToMealInput() {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            it.copy(
                mealSheet = sheet.copy(
                    estimate = null,
                    manualMode = false,
                    editedCalories = "",
                    legacyNeedsReview = false,
                    ingredients = listOf(MealIngredientDraft()),
                    error = null,
                ),
            )
        }
    }

    fun dismissMealSheet() {
        _state.update { it.copy(mealSheet = null) }
    }

    fun updateMealText(text: String) {
        _state.update {
            it.copy(mealSheet = it.mealSheet?.copy(rawText = text, error = null))
        }
    }

    fun addMealIngredient() {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            it.copy(
                mealSheet = sheet.copy(
                    ingredients = sheet.ingredients + MealIngredientDraft(),
                    error = null,
                ),
            )
        }
    }

    fun removeMealIngredient(id: String) {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            it.copy(
                mealSheet = sheet.copy(
                    ingredients = sheet.ingredients.filterNot { draft -> draft.id == id },
                    error = null,
                ),
            )
        }
    }

    fun updateMealIngredientName(id: String, value: String) {
        updateMealIngredientDraft(id) { it.copy(name = value) }
    }

    fun updateMealIngredientAmount(id: String, value: String) {
        updateMealIngredientDraft(id) {
            it.copy(amount = value.filterIndexed { index, char ->
                char.isDigit() || (char == '.' && index > 0 && value.count { c -> c == '.' } <= 1)
            })
        }
    }

    fun updateMealIngredientUnit(id: String, value: String) {
        updateMealIngredientDraft(id) { it.copy(unit = value) }
    }

    fun updateMealIngredientGrams(id: String, value: String) {
        updateMealIngredientDraft(id) {
            it.copy(grams = value.filterIndexed { index, char ->
                char.isDigit() || (char == '.' && index > 0 && value.count { c -> c == '.' } <= 1)
            })
        }
    }

    private fun updateMealIngredientDraft(
        id: String,
        transform: (MealIngredientDraft) -> MealIngredientDraft,
    ) {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            it.copy(
                mealSheet = sheet.copy(
                    ingredients = sheet.ingredients.map { draft ->
                        if (draft.id == id) transform(draft) else draft
                    },
                    error = null,
                ),
            )
        }
    }

    fun addMealItem() {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            val estimate = sheet.estimate ?: return@update it
            val updated = estimate.copy(
                items = estimate.items + MealItemEstimate(
                    name = "",
                    amountText = "",
                    estimatedGrams = null,
                    calories = 0,
                    proteinGrams = 0.0,
                    carbsGrams = 0.0,
                    fatGrams = 0.0,
                    confidence = 1.0,
                ),
            )
            it.copy(
                mealSheet = sheet.copy(
                    estimate = updated,
                    editedCalories = updated.totalCalories.toString(),
                    error = null,
                ),
            )
        }
    }

    fun removeMealItem(index: Int) {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            val estimate = sheet.estimate ?: return@update it
            if (estimate.items.size <= 1 || index !in estimate.items.indices) return@update it
            val items = estimate.items.toMutableList().apply { removeAt(index) }
            val updated = estimate.copy(items = items)
            it.copy(
                mealSheet = sheet.copy(
                    estimate = updated,
                    editedCalories = updated.totalCalories.toString(),
                    error = null,
                ),
            )
        }
    }

    fun updateMealItemName(index: Int, value: String) {
        updateMealItem(index) { it.copy(name = value) }
    }

    fun updateMealItemPortion(index: Int, value: String) {
        updateMealItem(index) { it.copy(amountText = value) }
    }

    fun updateMealItemCalories(index: Int, value: String) {
        val calories = value.filter(Char::isDigit).toIntOrNull() ?: 0
        updateMealItem(index) { item ->
            val ratio = if (item.calories > 0) calories.toDouble() / item.calories else 0.0
            item.copy(
                calories = calories,
                proteinGrams = item.proteinGrams * ratio,
                carbsGrams = item.carbsGrams * ratio,
                fatGrams = item.fatGrams * ratio,
            )
        }
    }

    private fun updateMealItem(
        index: Int,
        transform: (MealItemEstimate) -> MealItemEstimate,
    ) {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            val estimate = sheet.estimate ?: return@update it
            val item = estimate.items.getOrNull(index) ?: return@update it
            val items = estimate.items.toMutableList().apply {
                set(index, transform(item))
            }
            val updated = estimate.copy(items = items)
            it.copy(
                mealSheet = sheet.copy(
                    estimate = updated,
                    editedCalories = updated.totalCalories.toString(),
                    error = null,
                ),
            )
        }
    }

    fun switchMealToManual() {
        _state.update {
            val sheet = it.mealSheet ?: return@update it
            it.copy(
                mealSheet = sheet.copy(
                    manualMode = true,
                    estimate = null,
                    editedCalories = "",
                    ingredients = sheet.ingredients.ifEmpty {
                        listOf(MealIngredientDraft())
                    },
                    error = null,
                ),
            )
        }
    }

    fun updateMealCalories(value: String) {
        _state.update {
            it.copy(mealSheet = it.mealSheet?.copy(editedCalories = value.filter(Char::isDigit)))
        }
    }

    fun estimateMeal() {
        val sheet = _state.value.mealSheet ?: return
        if (sheet.rawText.isBlank()) {
            _state.update { it.copy(mealSheet = sheet.copy(error = "请先描述这餐吃了什么")) }
            return
        }
        _state.update { it.copy(mealSheet = sheet.copy(estimating = true, error = null)) }
        viewModelScope.launch {
            runCatching { openAiClient.estimateMeal(sheet.rawText) }
                .onSuccess { estimate ->
                    _state.update {
                        it.copy(
                            mealSheet = it.mealSheet?.copy(
                                estimating = false,
                                estimate = estimate,
                                editedCalories = estimate.totalCalories.toString(),
                                manualMode = false,
                                ingredients = estimate.ingredients.map { ingredient ->
                                    MealIngredientDraft(
                                        name = ingredient.name,
                                        amount = formatIngredientAmount(ingredient.amount),
                                        unit = ingredient.unit,
                                        grams = ingredient.grams?.let(::formatIngredientAmount).orEmpty(),
                                    )
                                },
                                legacyNeedsReview = false,
                            ),
                        )
                    }
                }
                .onFailure {
                    Log.e(LOG_TAG, "Meal estimation failed", it)
                    _state.update {
                        it.copy(
                            mealSheet = it.mealSheet?.copy(
                                estimating = false,
                                manualMode = true,
                                error = "${it.message ?: it::class.simpleName ?: "AI 识别失败"}，可手动填写热量",
                            ),
                        )
                    }
                }
        }
    }

    fun confirmMeal() {
        val sheet = _state.value.mealSheet ?: return
        val structuredEstimate = sheet.estimate?.takeIf { it.items.isNotEmpty() }
        val manualCalories = if (structuredEstimate == null) {
            val total = sheet.editedCalories.toIntOrNull() ?: 0
            if (total <= 0) {
                _state.update { it.copy(mealSheet = sheet.copy(error = "请输入有效热量")) }
                return
            }
            total
        } else {
            val invalidIndex = structuredEstimate.items.indexOfFirst { item ->
                item.name.isBlank() || item.amountText.isBlank() || item.calories <= 0
            }
            if (invalidIndex >= 0) {
                _state.update {
                    it.copy(
                        mealSheet = sheet.copy(
                            error = "请补全第 ${invalidIndex + 1} 道菜的名称、份量和热量",
                        ),
                    )
                }
                return
            }
            0
        }

        val parsedIngredients = sheet.ingredients.map { draft ->
            val amount = draft.amount.toDoubleOrNull()
            val grams = draft.grams.toDoubleOrNull()
            when {
                draft.name.isBlank() -> {
                    _state.update {
                        it.copy(mealSheet = sheet.copy(error = "请补全食材名称"))
                    }
                    return
                }

                amount == null || amount <= 0.0 -> {
                    _state.update {
                        it.copy(mealSheet = sheet.copy(error = "食材数量需要大于 0"))
                    }
                    return
                }

                draft.unit.isBlank() -> {
                    _state.update {
                        it.copy(mealSheet = sheet.copy(error = "请填写食材单位"))
                    }
                    return
                }

                draft.grams.isNotBlank() && (grams == null || grams <= 0.0) -> {
                    _state.update {
                        it.copy(mealSheet = sheet.copy(error = "食材克数需要大于 0，或留空"))
                    }
                    return
                }
            }
            MealIngredient(
                name = draft.name.trim(),
                amount = amount,
                unit = draft.unit.trim(),
                grams = grams,
            )
        }
        if (parsedIngredients.isEmpty()) {
            _state.update { it.copy(mealSheet = sheet.copy(error = "至少保存一种食材明细")) }
            return
        }

        val estimate = structuredEstimate?.copy(ingredients = parsedIngredients)
            ?: manualMealEstimate(sheet.rawText, manualCalories, parsedIngredients)

        viewModelScope.launch {
            runCatching {
                if (sheet.editingMealId == null) {
                    repository.saveMeal(
                        sheet.date,
                        sheet.mealType,
                        sheet.rawText,
                        estimate,
                    )
                } else {
                    repository.replaceMeal(
                        mealId = sheet.editingMealId,
                        date = sheet.date,
                        mealType = sheet.mealType,
                        rawText = sheet.rawText,
                        estimate = estimate,
                    )
                }
            }.onSuccess {
                _state.update { it.copy(mealSheet = null) }
                showMessage(
                    if (sheet.editingMealId == null) {
                        "${sheet.mealType.label}已记录"
                    } else {
                        "${sheet.mealType.label}已更新"
                    },
                )
                refreshAll(syncHealth = false)
            }.onFailure {
                _state.update {
                    it.copy(mealSheet = sheet.copy(error = it.message ?: "保存失败"))
                }
            }
        }
    }

    fun openExerciseSheet() {
        _state.update { it.copy(exerciseSheet = ExerciseSheetState()) }
    }

    fun dismissExerciseSheet() {
        _state.update { it.copy(exerciseSheet = null) }
    }

    fun updateExerciseText(text: String) {
        _state.update {
            it.copy(exerciseSheet = it.exerciseSheet?.copy(rawText = text, error = null))
        }
    }

    fun selectExerciseType(typeKey: String) {
        _state.update { current ->
            val sheet = current.exerciseSheet ?: return@update current
            val definition = ExerciseCatalog.definitionFor(typeKey)
            val metrics = sheet.metrics
            val mode = if (
                sheet.calculationMode in definition.supportedMetrics &&
                metrics.hasValue(sheet.calculationMode)
            ) {
                sheet.calculationMode
            } else {
                ExerciseCatalog.preferredMetric(definition, metrics)
            }
            current.copy(
                exerciseSheet = recalculateExerciseSheet(
                    sheet.copy(
                        typeKey = definition.key,
                        calculationMode = mode,
                        error = null,
                    ),
                ),
            )
        }
    }

    fun updateExerciseMetric(type: ExerciseMetricType, value: String) {
        _state.update { current ->
            val sheet = current.exerciseSheet ?: return@update current
            val metrics = sheet.metrics.withValue(type, value)
            val definition = ExerciseCatalog.definitionFor(sheet.typeKey)
            val mode = if (
                sheet.calculationMode in definition.supportedMetrics &&
                metrics.hasValue(sheet.calculationMode)
            ) {
                sheet.calculationMode
            } else {
                ExerciseCatalog.preferredMetric(definition, metrics)
            }
            current.copy(
                exerciseSheet = recalculateExerciseSheet(
                    sheet.copy(
                        metrics = metrics,
                        calculationMode = mode,
                        error = null,
                    ),
                ),
            )
        }
    }

    fun selectExerciseCalculationMode(mode: ExerciseMetricType) {
        _state.update { current ->
            val sheet = current.exerciseSheet ?: return@update current
            val definition = ExerciseCatalog.definitionFor(sheet.typeKey)
            if (mode !in definition.supportedMetrics) return@update current
            current.copy(
                exerciseSheet = recalculateExerciseSheet(
                    sheet.copy(calculationMode = mode, error = null),
                ),
            )
        }
    }

    fun toggleExerciseCalculationDetails() {
        _state.update {
            val sheet = it.exerciseSheet ?: return@update it
            it.copy(exerciseSheet = sheet.copy(showCalculation = !sheet.showCalculation))
        }
    }

    fun updateExerciseCalories(value: String) {
        _state.update {
            it.copy(
                exerciseSheet = it.exerciseSheet?.copy(
                    editedCalories = value.filter(Char::isDigit),
                ),
            )
        }
    }

    fun setExerciseIncludedInSteps(included: Boolean) {
        _state.update {
            it.copy(exerciseSheet = it.exerciseSheet?.copy(includedInSteps = included))
        }
    }

    fun switchExerciseToManual() {
        _state.update { current ->
            val sheet = current.exerciseSheet ?: return@update current
            val inferred = ExerciseCatalog.definitionForText(sheet.rawText)
                ?: ExerciseCatalog.definitionFor(sheet.typeKey)
            val metrics = sheet.metrics
            val mode = ExerciseCatalog.preferredMetric(inferred, metrics)
            current.copy(
                exerciseSheet = recalculateExerciseSheet(
                    sheet.copy(
                        typeKey = inferred.key,
                        calculationMode = mode,
                        manualMode = true,
                        error = null,
                        assumptions = listOf(inferred.note),
                    ),
                ),
            )
        }
    }

    fun estimateExercise() {
        val sheet = _state.value.exerciseSheet ?: return
        if (sheet.rawText.isBlank()) {
            _state.update {
                it.copy(exerciseSheet = sheet.copy(error = "请描述运动内容"))
            }
            return
        }
        _state.update {
            it.copy(exerciseSheet = sheet.copy(estimating = true, error = null))
        }
        viewModelScope.launch {
            runCatching {
                openAiClient.estimateExercise(
                    text = sheet.rawText,
                    weightKg = _state.value.today?.weightKg,
                    heightCm = _state.value.profile?.heightCm,
                )
            }
                .onSuccess { estimate ->
                    _state.update { current ->
                        val sheet = current.exerciseSheet ?: return@update current
                        val definition = ExerciseCatalog.definitionForName(estimate.type)
                            ?: ExerciseCatalog.definitionForText(sheet.rawText)
                            ?: ExerciseCatalog.definitionFor(ExerciseCatalog.OTHER_KEY)
                        val mode = estimate.preferredMetric
                            ?.takeIf { it in definition.supportedMetrics }
                            ?: ExerciseCatalog.preferredMetric(definition, estimate.metrics)
                        val weightKg = current.today?.weightKg
                        val heightCm = current.profile?.heightCm
                        val local = if (weightKg != null && heightCm != null) {
                            ExerciseCatalog.calculate(
                                definition = definition,
                                mode = mode,
                                metrics = estimate.metrics,
                                weightKg = weightKg,
                                heightCm = heightCm,
                                intensity = estimate.intensity,
                            )
                        } else {
                            null
                        }
                        val calories = local?.calories
                            ?: estimate.estimatedCalories.coerceAtLeast(1)
                        current.copy(
                            exerciseSheet = sheet.copy(
                                estimating = false,
                                estimate = estimate,
                                typeKey = definition.key,
                                metrics = estimate.metrics,
                                calculationMode = mode,
                                intensity = estimate.intensity,
                                calculatedCalories = calories,
                                formula = local?.formula ?: "AI 综合估算",
                                explanation = local?.explanation
                                    ?: "根据运动描述、时长和强度综合估算。",
                                assumptions = (estimate.assumptions + definition.note)
                                    .filter(String::isNotBlank)
                                    .distinct(),
                                editedCalories = calories.toString(),
                                manualMode = false,
                                error = null,
                            ),
                        )
                    }
                }
                .onFailure {
                    Log.e(LOG_TAG, "Exercise estimation failed", it)
                    _state.update {
                        it.copy(
                            exerciseSheet = it.exerciseSheet?.copy(
                                estimating = false,
                                manualMode = true,
                                error = "${it.message ?: it::class.simpleName ?: "AI 识别失败"}，可手动填写消耗",
                            ),
                        )
                    }
                }
        }
    }

    fun confirmExercise() {
        val sheet = _state.value.exerciseSheet ?: return
        val definition = ExerciseCatalog.definitionFor(sheet.typeKey)
        val calculatedCalories = sheet.calculatedCalories
            ?: sheet.estimate?.estimatedCalories
            ?: 0
        val calories = sheet.editedCalories.toIntOrNull()
            ?: calculatedCalories
        if (calories <= 0) {
            _state.update {
                it.copy(exerciseSheet = sheet.copy(error = "请输入有效运动消耗"))
            }
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveExercise(
                    date = _state.value.selectedDate,
                    rawText = sheet.rawText,
                    type = definition.name,
                    metrics = sheet.metrics,
                    primaryMetric = sheet.calculationMode,
                    intensity = sheet.intensity,
                    calories = calories,
                    calculatedCalories = calculatedCalories.takeIf { it > 0 } ?: calories,
                    includedInSteps = sheet.includedInSteps,
                    source = if (sheet.manualMode || sheet.estimate == null) "MANUAL" else "AI",
                )
            }.onSuccess {
                _state.update { it.copy(exerciseSheet = null) }
                showMessage("运动消耗已记录")
                refreshAll(syncHealth = false)
            }.onFailure {
                _state.update {
                    it.copy(exerciseSheet = sheet.copy(error = it.message ?: "保存失败"))
                }
            }
        }
    }

    private fun recalculateExerciseSheet(sheet: ExerciseSheetState): ExerciseSheetState {
        val definition = ExerciseCatalog.definitionFor(sheet.typeKey)
        val weightKg = _state.value.today?.weightKg
        val heightCm = _state.value.profile?.heightCm
        val calculation = if (weightKg != null && heightCm != null) {
            ExerciseCatalog.calculate(
                definition = definition,
                mode = sheet.calculationMode,
                metrics = sheet.metrics,
                weightKg = weightKg,
                heightCm = heightCm,
                intensity = sheet.intensity,
            )
        } else {
            null
        }
        return if (calculation == null) {
            sheet.copy(
                calculatedCalories = null,
                formula = ExerciseCatalog.formulaText(definition, sheet.calculationMode),
                explanation = if (weightKg == null || heightCm == null) {
                    "请先完善身体资料和当前体重。"
                } else {
                    "请填写${sheet.calculationMode.label}后计算。"
                },
                assumptions = listOf(definition.note),
            )
        } else {
            sheet.copy(
                calculatedCalories = calculation.calories,
                formula = calculation.formula,
                explanation = calculation.explanation,
                assumptions = listOf(definition.note),
                editedCalories = calculation.calories.toString(),
            )
        }
    }

    fun saveModelSettings(settings: ModelSettings) {
        viewModelScope.launch {
            runCatching { settingsRepository.saveModelSettings(settings) }
                .onSuccess {
                    _state.update {
                        it.copy(
                            modelSettings = settings,
                            connectionResult = "配置已保存",
                        )
                    }
                }
                .onFailure { showMessage(it.message ?: "保存配置失败") }
        }
    }

    fun loadModels(baseUrl: String, apiKey: String) {
        if (_state.value.modelCatalogLoading) return
        _state.update {
            it.copy(
                modelCatalogLoading = true,
                modelCatalogError = null,
                connectionResult = null,
            )
        }
        viewModelScope.launch {
            runCatching { openAiClient.listModels(baseUrl, apiKey) }
                .onSuccess { models ->
                    _state.update {
                        it.copy(
                            modelCatalog = models,
                            modelCatalogLoading = false,
                            modelCatalogError = null,
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            modelCatalogLoading = false,
                            modelCatalogError = it.message ?: "获取模型列表失败",
                        )
                    }
                }
        }
    }

    fun testConnection(settings: ModelSettings) {
        if (_state.value.connectionTesting) return
        _state.update { it.copy(connectionTesting = true, connectionResult = null) }
        viewModelScope.launch {
            runCatching {
                settingsRepository.saveModelSettings(settings)
                openAiClient.testConnection()
            }.onSuccess {
                _state.update {
                    it.copy(
                        modelSettings = settings,
                        connectionTesting = false,
                        connectionResult = "连接成功",
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        connectionTesting = false,
                        connectionResult = it.message ?: "连接失败",
                    )
                }
            }
        }
    }

    fun checkUpdate(manual: Boolean = true) {
        if (com.qingcheng.app.BuildConfig.DEBUG) {
            showMessage("轻秤开发版不检查正式更新")
            return
        }
        if (_state.value.updateState == UpdateUiState.Checking) return
        _state.update { it.copy(updateState = UpdateUiState.Checking) }
        viewModelScope.launch {
            runCatching { updateManager.check(manual) }
                .onSuccess(::applyUpdateResult)
                .onFailure {
                    _state.update {
                        it.copy(
                            updateState = UpdateUiState.Failed(it.message ?: "检查更新失败"),
                        )
                    }
                }
        }
    }

    fun downloadAndInstallUpdate() {
        val manifest = when (val update = _state.value.updateState) {
            is UpdateUiState.Available -> update.manifest
            is UpdateUiState.Required -> update.manifest
            else -> return
        }
        _state.update {
            it.copy(updateState = UpdateUiState.Downloading(downloadedBytes = 0, totalBytes = null))
        }
        viewModelScope.launch {
            val download = updateManager.downloadApk(
                manifest = manifest,
                onProgress = { downloadedBytes, totalBytes ->
                    _state.update {
                        it.copy(
                            updateState = UpdateUiState.Downloading(
                                downloadedBytes = downloadedBytes,
                                totalBytes = totalBytes,
                            ),
                        )
                    }
                },
                onVerifying = {
                    _state.update { it.copy(updateState = UpdateUiState.Verifying) }
                },
            )
            download.onSuccess { file ->
                pendingUpdateFile = file
                when (val install = updateManager.launchInstaller(file)) {
                    InstallLaunchResult.Started -> {
                        _state.update { it.copy(updateState = UpdateUiState.ReadyToInstall) }
                    }

                    InstallLaunchResult.UnknownSourcesRequired -> {
                        _state.update {
                            it.copy(updateState = UpdateUiState.UnknownSourcesRequired)
                        }
                    }

                    is InstallLaunchResult.Failed -> {
                        _state.update {
                            it.copy(updateState = UpdateUiState.Failed(install.message))
                        }
                    }
                }
            }.onFailure {
                _state.update {
                    it.copy(updateState = UpdateUiState.Failed(it.message ?: "下载更新失败"))
                }
            }
        }
    }

    fun resumeUpdateInstall() {
        val context = getApplication<Application>()
        val cachedFile = pendingUpdateFile ?: context.cacheDir
            .resolve("updates")
            .listFiles()
            ?.filter { it.extension == "apk" }
            ?.maxByOrNull { it.lastModified() }
        if (cachedFile == null) {
            _state.update { it.copy(updateState = UpdateUiState.Failed("没有可安装的更新包")) }
            return
        }
        pendingUpdateFile = cachedFile
        _state.update { it.copy(updateState = UpdateUiState.Verifying) }
        when (val install = updateManager.launchInstaller(cachedFile)) {
            InstallLaunchResult.Started -> {
                _state.update { it.copy(updateState = UpdateUiState.ReadyToInstall) }
            }

            InstallLaunchResult.UnknownSourcesRequired -> {
                _state.update { it.copy(updateState = UpdateUiState.UnknownSourcesRequired) }
            }

            is InstallLaunchResult.Failed -> {
                _state.update { it.copy(updateState = UpdateUiState.Failed(install.message)) }
            }
        }
    }

    fun exportData(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val rows = repository.exportRows()
                val content = exportJson(rows).toString()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(content.toByteArray(Charsets.UTF_8))
                } ?: error("无法打开导出文件")
            }.onSuccess {
                showMessage("数据已导出")
            }.onFailure {
                showMessage(it.message ?: "导出失败")
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            runCatching {
                repository.clearAllData()
                settingsRepository.clear()
            }.onSuccess {
                _state.value = QingChengUiState()
                refreshAll(syncHealth = false)
                showMessage("本地数据已清空")
            }.onFailure {
                showMessage(it.message ?: "清空失败")
            }
        }
    }

    fun showMessage(message: String) {
        _state.update { it.copy(message = message) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private suspend fun loadMonthCalendar(month: YearMonth) {
        val profile = _state.value.profile ?: return
        val from = month.atDay(1)
        val to = month.atEndOfMonth()
        val health = repository.getHealth(from, to).associateBy { it.epochDay }
        val settings = repository.getEnergySettings(from, to).associateBy { it.epochDay }
        val exercises = repository.getExercises(from, to)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.map { it.exercise } }
        val weights = repository.getWeights()
        val fallbackWeight = weights.lastOrNull()?.weightKg ?: error("请先记录当前体重")
        val activeDays = health.keys + settings.keys + exercises.keys
        val bmr = EnergyCalculator.energyBreakdown(
            profile = profile,
            weightKg = fallbackWeight,
            steps = 0,
            exercises = emptyList(),
            mode = EnergyMode.AUTO_ADJUSTED,
            adjustmentKcal = 0,
            manualOverrideKcal = null,
        ).bmrKcal
        val days = (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            val epochDay = date.toEpochDay()
            val expenditure = if (epochDay !in activeDays) {
                null
            } else {
                val weight = weights.lastOrNull { it.date <= date }?.weightKg ?: fallbackWeight
                val daySettings = settings[epochDay]
                EnergyCalculator.energyBreakdown(
                    profile = profile,
                    weightKg = weight,
                    steps = health[epochDay]?.effectiveSteps ?: 0,
                    exercises = exercises[epochDay].orEmpty(),
                    mode = daySettings?.let { EnergyMode.fromStorage(it.mode) } ?: EnergyMode.AUTO_ADJUSTED,
                    adjustmentKcal = daySettings?.adjustmentKcal ?: 0,
                    manualOverrideKcal = daySettings?.manualOverrideKcal,
                ).finalTotalKcal
            }
            CalendarDayState(date = date, expenditureKcal = expenditure)
        }
        _state.update {
            it.copy(
                monthCalendar = MonthCalendarState(
                    month = month,
                    days = days,
                    basalMetabolismKcal = bmr,
                ),
            )
        }
    }

    private suspend fun buildSnapshot(
        profile: UserProfile,
        selectedDate: LocalDate,
    ): Pair<TodayUiState, TrendsUiState> {
        val today = selectedDate
        val weights = repository.getWeights()
        val weightsInLastWeek = weights.filter { it.date in today.minusDays(6)..today }
        val latestWeightRecord = weights.lastOrNull { it.date <= today } ?: error("请先记录当前体重")
        val latestWeight = latestWeightRecord.weightKg
        val averageWeight = weightsInLastWeek.takeIf { it.isNotEmpty() }
            ?.map { it.weightKg }
            ?.average()
            ?: latestWeight
        val meals = repository.getMeals(today)
        val exercises = repository.getExercises(today)
        val health = repository.getHealth(today)
        val energySettings = repository.getEnergySettings(today)
        val mode = energySettings?.let { EnergyMode.fromStorage(it.mode) }
            ?: EnergyMode.AUTO_ADJUSTED
        val adjustment = energySettings?.adjustmentKcal ?: 0
        val override = energySettings?.manualOverrideKcal
        val energy = EnergyCalculator.energyBreakdown(
            profile = profile,
            weightKg = averageWeight,
            steps = health?.effectiveSteps ?: 0,
            exercises = exercises,
            mode = mode,
            adjustmentKcal = adjustment,
            manualOverrideKcal = override,
        )

        val previousStart = today.minusDays(6)
        val previousEnd = today.minusDays(1)
        val historyHealth = repository.getHealth(previousStart, previousEnd).associateBy { it.epochDay }
        val historyExercises = repository.getExercises(previousStart, previousEnd)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.map { it.exercise } }
        val historySettings = repository.getEnergySettings(previousStart, previousEnd)
            .associateBy { it.epochDay }
        val historyTotals = (0L..5L).mapNotNull { offset ->
            val date = previousStart.plusDays(offset)
            val dayHealth = historyHealth[date.toEpochDay()] ?: return@mapNotNull null
            val dayExercises = historyExercises[date.toEpochDay()].orEmpty()
            val daySettings = historySettings[date.toEpochDay()]
            val dayEnergy = EnergyCalculator.energyBreakdown(
                profile = profile,
                weightKg = averageWeight,
                steps = dayHealth.effectiveSteps,
                exercises = dayExercises,
                mode = daySettings?.let { EnergyMode.fromStorage(it.mode) }
                    ?: EnergyMode.AUTO_ADJUSTED,
                adjustmentKcal = daySettings?.adjustmentKcal ?: 0,
                manualOverrideKcal = daySettings?.manualOverrideKcal,
            )
            dayEnergy.finalTotalKcal.toDouble()
        }
        val averageExpenditure = historyTotals.takeIf { it.isNotEmpty() }
            ?.average()
            ?: energy.finalTotalKcal.toDouble()
        val targetCalories = EnergyCalculator.targetCalories(
            profile = profile,
            bmrKcal = energy.bmrKcal,
            averageExpenditureKcal = averageExpenditure,
        )
        val consumed = meals.sumOf { it.calories }
        val weightChange = weights
            .filter { it.date >= today.minusDays(6) }
            .let { recent ->
                if (recent.size < 2) 0.0 else recent.last().weightKg - recent.first().weightKg
            }

        val trends = buildTrends(
            profile = profile,
            targetCalories = targetCalories,
            weights = weights,
            today = today,
        )
        val todayUi = TodayUiState(
            date = today,
            targetCalories = targetCalories,
            consumedCalories = consumed,
            remainingCalories = (targetCalories - consumed).coerceAtLeast(0),
            deficitCalories = energy.finalTotalKcal - consumed,
            energy = energy,
            importedSteps = health?.importedSteps ?: 0,
            effectiveSteps = health?.effectiveSteps ?: 0,
            stepOverride = health?.stepOverride,
            meals = meals,
            exercises = exercises,
            weightKg = latestWeight,
            weightChangeKg = weightChange,
            targetWeightKg = profile.targetWeightKg,
        )
        return todayUi to trends
    }

    private suspend fun buildTrends(
        profile: UserProfile,
        targetCalories: Int,
        weights: List<WeightRecord>,
        today: LocalDate,
    ): TrendsUiState {
        val from = today.minusDays((trendRangeDays - 1).toLong())
        val health = repository.getHealth(from, today).associateBy { it.epochDay }
        val settings = repository.getEnergySettings(from, today).associateBy { it.epochDay }
        val exercises = repository.getExercises(from, today)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.map { it.exercise } }
        val meals = repository.getMeals(from, today)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.sumOf { it.group.calories } }
        val latestWeightRecord = weights.lastOrNull { it.date <= today }
            ?: error("请先记录当前体重")
        val latestWeight = latestWeightRecord.weightKg
        val days = (0 until trendRangeDays).map { offset ->
            val date = from.plusDays(offset.toLong())
            val epochDay = date.toEpochDay()
            val healthDay = health[epochDay]
            val energy = EnergyCalculator.energyBreakdown(
                profile = profile,
                weightKg = latestWeight,
                steps = healthDay?.effectiveSteps ?: 0,
                exercises = exercises[epochDay].orEmpty(),
                mode = settings[epochDay]?.let { EnergyMode.fromStorage(it.mode) }
                    ?: EnergyMode.AUTO_ADJUSTED,
                adjustmentKcal = settings[epochDay]?.adjustmentKcal ?: 0,
                manualOverrideKcal = settings[epochDay]?.manualOverrideKcal,
            )
            TrendDay(
                date = date,
                intakeKcal = meals[epochDay] ?: 0,
                expenditureKcal = energy.finalTotalKcal,
                steps = healthDay?.effectiveSteps ?: 0,
            )
        }
        val rangeWeights = weights.filter { it.date >= from && it.date <= today }
        val weightChange = if (rangeWeights.size < 2) {
            0.0
        } else {
            rangeWeights.last().weightKg - rangeWeights.first().weightKg
        }
        val deficitFrom = today.minusDays(29)
        val deficitHealth = repository.getHealth(deficitFrom, today).associateBy { it.epochDay }
        val deficitSettings = repository.getEnergySettings(deficitFrom, today).associateBy { it.epochDay }
        val deficitExercises = repository.getExercises(deficitFrom, today)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.map { it.exercise } }
        val deficitMeals = repository.getMeals(deficitFrom, today)
            .groupBy { it.date.toEpochDay() }
            .mapValues { (_, values) -> values.sumOf { it.group.calories } }
        val deficitSamples = (0 until 30).mapNotNull { offset ->
            val date = deficitFrom.plusDays(offset.toLong())
            val epochDay = date.toEpochDay()
            val intake = deficitMeals[epochDay] ?: return@mapNotNull null
            if (intake <= 0) return@mapNotNull null
            val weight = weights.lastOrNull { it.date <= date }?.weightKg ?: latestWeight
            val daySettings = deficitSettings[epochDay]
            val expenditure = EnergyCalculator.energyBreakdown(
                profile = profile,
                weightKg = weight,
                steps = deficitHealth[epochDay]?.effectiveSteps ?: 0,
                exercises = deficitExercises[epochDay].orEmpty(),
                mode = daySettings?.let { EnergyMode.fromStorage(it.mode) } ?: EnergyMode.AUTO_ADJUSTED,
                adjustmentKcal = daySettings?.adjustmentKcal ?: 0,
                manualOverrideKcal = daySettings?.manualOverrideKcal,
            ).finalTotalKcal
            expenditure - intake
        }
        val averageDeficit = deficitSamples.takeIf { it.isNotEmpty() }
            ?.average()
            ?.roundToInt()
        val projectionDays = 7
        val plannedProjection = (0..projectionDays).map { offset ->
            val projected = (latestWeight - profile.weeklyLossKg / 7.0 * offset)
                .coerceAtLeast(profile.targetWeightKg)
            WeightProjectionPoint(today.plusDays(offset.toLong()), projected)
        }
        val deficitProjection = averageDeficit?.let { deficit ->
            (0..projectionDays).map { offset ->
                val projected = latestWeight - deficit / 7700.0 * offset
                WeightProjectionPoint(today.plusDays(offset.toLong()), projected.coerceAtLeast(25.0))
            }
        }.orEmpty()
        return TrendsUiState(
            rangeDays = trendRangeDays,
            days = days,
            weights = rangeWeights,
            latestWeightKg = latestWeight,
            latestWeightDate = latestWeightRecord.date,
            weightChangeKg = weightChange,
            averageIntake = days.map { it.intakeKcal }.filter { it > 0 }.averageOrZero(),
            averageExpenditure = days.map { it.expenditureKcal }.averageOrZero(),
            averageSteps = days.map { it.steps }.averageOrZero(),
            goalDays = days.count { it.intakeKcal in 1..targetCalories },
            targetCalories = targetCalories,
            plannedWeightProjection = plannedProjection,
            deficitWeightProjection = deficitProjection,
            averageDeficitKcal = averageDeficit,
            deficitSampleDays = deficitSamples.size,
        )
    }

    private suspend fun buildDietSummary(rangeDays: Int): DietSummaryUiState {
        val end = LocalDate.now()
        val meals = repository.getMeals(end.minusDays(rangeDays.toLong() - 1), end)
        val completeMeals = meals.filter { it.group.hasIngredientDetails }
        return DietSummaryUiState(
            rangeDays = rangeDays,
            ingredients = aggregateDietIngredients(completeMeals),
            completeMealCount = completeMeals.size,
            incompleteMealCount = meals.size - completeMeals.size,
            preference = repository.getDietPreference(),
            insight = _state.value.dietSummary?.insight,
            loading = false,
        )
    }

    private fun aggregateDietIngredients(meals: List<MealGroupWithDate>): List<DietIngredientTotal> {
        val totals = linkedMapOf<String, DietIngredientTotal>()
        meals.forEach { meal ->
            meal.group.ingredients.forEach { ingredient ->
                val name = ingredient.name.trim()
                val unit = ingredient.unit.trim()
                if (name.isBlank() || unit.isBlank()) return@forEach
                val key = "${name.lowercase()}\u0000${unit.lowercase()}"
                val existing = totals[key]
                totals[key] = DietIngredientTotal(
                    name = existing?.name ?: name,
                    unit = existing?.unit ?: unit,
                    amount = (existing?.amount ?: 0.0) + ingredient.amount,
                    grams = (existing?.grams ?: 0.0) + (ingredient.grams ?: 0.0),
                )
            }
        }
        return totals.values.sortedWith(
            compareByDescending<DietIngredientTotal> { it.grams }
                .thenByDescending { it.amount }
                .thenBy { it.name },
        )
    }

    private fun applyUpdateResult(result: UpdateCheckResult) {
        _state.update {
            it.copy(
                updateState = when (result) {
                    UpdateCheckResult.NotPublished -> UpdateUiState.NotPublished
                    UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate
                    is UpdateCheckResult.Available -> UpdateUiState.Available(result.manifest)
                    is UpdateCheckResult.Required -> UpdateUiState.Required(result.manifest)
                    is UpdateCheckResult.Failed -> UpdateUiState.Failed(result.message)
                },
            )
        }
    }

    private fun manualMealEstimate(
        text: String,
        calories: Int,
        ingredients: List<MealIngredient>,
    ): MealEstimate =
        MealEstimate(
            items = listOf(
                MealItemEstimate(
                    name = text.ifBlank { "饮食记录" },
                    amountText = "手动录入",
                    estimatedGrams = null,
                    calories = calories,
                    proteinGrams = 0.0,
                    carbsGrams = 0.0,
                    fatGrams = 0.0,
                    confidence = 1.0,
                ),
            ),
            ingredients = ingredients,
        )

    private fun formatIngredientAmount(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)

    private fun exportJson(rows: com.qingcheng.app.data.ExportRows) = buildJsonObject {
        rows.profile?.let { profile ->
            put("profile", buildJsonObject {
                put("sex", profile.sex)
                put("birthYear", profile.birthYear)
                put("heightCm", profile.heightCm)
                put("targetWeightKg", profile.targetWeightKg)
                put("weeklyLossKg", profile.weeklyLossKg)
            })
        }
        put("weights", buildJsonArray {
            rows.weights.forEach { weight ->
                add(buildJsonObject {
                    put("epochDay", weight.epochDay)
                    put("weightKg", weight.weightKg)
                })
            }
        })
        put("meals", buildJsonArray {
            rows.meals.forEach { meal ->
                add(buildJsonObject {
                    put("epochDay", meal.meal.epochDay)
                    put("mealType", meal.meal.mealType)
                    put("rawText", meal.meal.rawText)
                    put("calories", meal.totalCalories)
                    put("items", buildJsonArray {
                        meal.items.forEach { item ->
                            add(buildJsonObject {
                                put("name", item.name)
                                put("amountText", item.amountText)
                                put("estimatedGrams", item.estimatedGrams)
                                put("calories", item.calories)
                            })
                        }
                    })
                    put("ingredients", buildJsonArray {
                        meal.ingredients.forEach { ingredient ->
                            add(buildJsonObject {
                                put("name", ingredient.name)
                                put("amount", ingredient.amount)
                                put("unit", ingredient.unit)
                                put("grams", ingredient.grams)
                            })
                        }
                    })
                })
            }
        })
        put("exercises", buildJsonArray {
            rows.exercises.forEach { exercise ->
                add(buildJsonObject {
                    put("epochDay", exercise.epochDay)
                    put("type", exercise.type)
                    put("minutes", exercise.minutes)
                    exercise.distanceKm?.let { put("distanceKm", it) }
                    exercise.countValue?.let { put("countValue", it) }
                    exercise.stepsValue?.let { put("stepsValue", it) }
                    exercise.setsValue?.let { put("setsValue", it) }
                    put("primaryMetric", exercise.primaryMetric)
                    put("calories", exercise.activeCalories)
                    put("calculatedCalories", exercise.calculatedCalories)
                })
            }
        })
        put("health", buildJsonArray {
            rows.health.forEach { health ->
                add(buildJsonObject {
                    put("epochDay", health.epochDay)
                    put("importedSteps", health.importedSteps)
                    put("stepOverride", health.stepOverride)
                })
            }
        })
        put("energySettings", buildJsonArray {
            rows.energySettings.forEach { setting ->
                add(buildJsonObject {
                    put("epochDay", setting.epochDay)
                    put("mode", setting.mode)
                    put("adjustmentKcal", setting.adjustmentKcal)
                    put("manualOverrideKcal", setting.manualOverrideKcal)
                })
            }
        })
        put("inventory", buildJsonArray {
            rows.inventory.forEach { item ->
                add(buildJsonObject {
                    put("name", item.name)
                    put("amount", item.amount)
                    put("unit", item.unit)
                })
            }
        })
        rows.dietPreference?.let { preference ->
            put("dietPreference", buildJsonObject {
                put("summary", preference.summary)
                put("updatedAt", preference.updatedAt)
                put("manuallyEdited", preference.manuallyEdited)
            })
        }
    }

    private fun List<Int>.averageOrZero(): Int =
        if (isEmpty()) 0 else average().toInt()

    private fun formatInventoryAmount(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)

    private fun currentInventoryText(): String =
        _state.value.inventory.joinToString("、") {
            "${it.name} ${formatInventoryAmount(it.amount)}${it.unit}"
        }

    companion object {
        private const val LOG_TAG = "QingChengAI"

        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QingChengViewModel(application) as T
                }
            }
    }
}
