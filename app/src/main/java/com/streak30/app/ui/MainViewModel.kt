package com.streak30.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streak30.app.data.ChallengeRepository
import com.streak30.app.domain.AchievementBadge
import com.streak30.app.domain.ActivityLevel
import com.streak30.app.domain.CalorieCalculator
import com.streak30.app.domain.CalorieRecommendation
import com.streak30.app.domain.DailyLog
import com.streak30.app.domain.DailyTask
import com.streak30.app.domain.Gender
import com.streak30.app.domain.StreakCalculator
import com.streak30.app.domain.StreakSummary
import com.streak30.app.domain.UserProfile
import com.streak30.app.notification.ReminderNotificationHelper
import com.streak30.app.worker.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class AppTab(val label: String) {
    TODAY("Hôm nay"),
    PROGRESS("Tiến độ"),
    CALENDAR("30 ngày"),
    SETTINGS("Calo & Cài đặt")
}

data class MainUiState(
    val profile: UserProfile = UserProfile(),
    val logsByDate: Map<LocalDate, DailyLog> = emptyMap(),
    val summary: StreakSummary = StreakCalculator.summarize(UserProfile(), emptyMap()),
    val badges: List<AchievementBadge> = StreakCalculator.evaluateBadges(
        StreakCalculator.summarize(UserProfile(), emptyMap())
    ),
    val calories: CalorieRecommendation = CalorieCalculator.calculate(
        weightKg = 70.0,
        heightCm = 170,
        age = 26,
        gender = Gender.MALE,
        activityLevel = ActivityLevel.MODERATE
    ),
    val today: LocalDate = LocalDate.now(),
    val selectedTab: AppTab = AppTab.TODAY,
    val selectedCalendarDayNumber: Int = 1,
    val hasNotificationPermission: Boolean = true,
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ChallengeRepository(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            hasNotificationPermission = ReminderNotificationHelper.hasNotificationPermission(application)
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeChallengeData()
    }

    private fun observeChallengeData() {
        viewModelScope.launch {
            repository.dataFlow.collectLatest { stored ->
                val today = LocalDate.now()
                val summary = StreakCalculator.summarize(
                    profile = stored.profile,
                    logsByDate = stored.logsByDate,
                    today = today
                )
                val badges = StreakCalculator.evaluateBadges(
                    summary = summary,
                    targetLossKg = stored.profile.targetLossKg
                )
                val calories = CalorieCalculator.calculate(
                    weightKg = summary.latestWeightKg,
                    heightCm = stored.profile.heightCm,
                    age = stored.profile.age,
                    gender = stored.profile.gender,
                    activityLevel = stored.profile.activityLevel,
                    targetLossKg = stored.profile.targetLossKg
                )
                _uiState.update { current ->
                    current.copy(
                        profile = stored.profile,
                        logsByDate = stored.logsByDate,
                        summary = summary,
                        badges = badges,
                        calories = calories,
                        today = today,
                        selectedCalendarDayNumber = current.selectedCalendarDayNumber
                            .takeIf { it in 1..UserProfile.CHALLENGE_DAYS }
                            ?: summary.currentDayNumber
                    )
                }
            }
        }
    }

    fun refreshPermissions() {
        val granted = ReminderNotificationHelper.hasNotificationPermission(getApplication())
        _uiState.update { it.copy(hasNotificationPermission = granted) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { current ->
            current.copy(
                selectedTab = tab,
                selectedCalendarDayNumber = if (tab == AppTab.CALENDAR) {
                    current.summary.currentDayNumber
                } else {
                    current.selectedCalendarDayNumber
                }
            )
        }
    }

    fun selectCalendarDay(dayNumber: Int) {
        _uiState.update {
            it.copy(selectedCalendarDayNumber = dayNumber.coerceIn(1, UserProfile.CHALLENGE_DAYS))
        }
    }

    fun toggleTask(date: LocalDate, task: DailyTask) {
        viewModelScope.launch {
            repository.toggleTask(date, task)
        }
    }

    fun logWeight(date: LocalDate, weightKg: Double) {
        viewModelScope.launch {
            repository.logWeight(date, weightKg)
            _uiState.update {
                it.copy(snackbarMessage = "Đã lưu cân nặng ${String.format("%.1f", weightKg)} kg")
            }
        }
    }

    fun updateProfile(
        startWeightKg: Double,
        targetLossKg: Double,
        heightCm: Int,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                startWeightKg = startWeightKg,
                targetLossKg = targetLossKg,
                heightCm = heightCm,
                age = age,
                gender = gender,
                activityLevel = activityLevel
            )
            _uiState.update { it.copy(snackbarMessage = "Đã cập nhật hồ sơ & mục tiêu calo") }
        }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminder(enabled, hour, minute)
            val context = getApplication<Application>()
            if (enabled) {
                ReminderScheduler.scheduleNextReminder(context, hour, minute)
                _uiState.update {
                    it.copy(
                        snackbarMessage = String.format(
                            "Đã đặt nhắc nhở hằng ngày lúc %02d:%02d",
                            hour,
                            minute
                        )
                    )
                }
            } else {
                ReminderScheduler.cancelReminder(context)
                _uiState.update { it.copy(snackbarMessage = "Đã tắt nhắc nhở hằng ngày") }
            }
        }
    }

    fun sendTestReminder() {
        val state = _uiState.value
        val posted = ReminderNotificationHelper.showTestNotification(
            context = getApplication(),
            dayNumber = state.summary.currentDayNumber,
            currentStreak = state.summary.currentStreak
        )
        _uiState.update {
            it.copy(
                snackbarMessage = if (posted) {
                    "Đã gửi thông báo thử nghiệm"
                } else {
                    "Vui lòng cấp quyền Thông báo trước khi thử"
                }
            )
        }
    }

    fun resetChallenge() {
        viewModelScope.launch {
            repository.resetChallenge(LocalDate.now())
            _uiState.update {
                it.copy(
                    selectedCalendarDayNumber = 1,
                    snackbarMessage = "Đã bắt đầu lại thử thách 30 ngày mới!"
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
