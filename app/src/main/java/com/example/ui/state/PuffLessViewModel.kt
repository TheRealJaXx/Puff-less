package com.example.ui.state

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.analytics.AnalyticsCalculator
import com.example.data.analytics.DashboardSnapshot
import com.example.data.local.PuffLessDatabase
import com.example.data.model.CigaretteLog
import com.example.data.model.FurnitureColor
import com.example.data.model.GoalType
import com.example.data.model.HouseRoomType
import com.example.data.model.SmokingTrigger
import com.example.data.repository.BehavioralInsightResult
import com.example.data.repository.BehavioralSummary
import com.example.data.repository.CoachContext
import com.example.data.repository.CoachingPromptResult
import com.example.data.repository.CravingCoachRepository
import com.example.data.repository.FirebaseAiCoachRepository
import com.example.data.repository.HabitRepository
import com.example.util.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PuffLessViewModel"

sealed interface AppUiState {
    data object Loading : AppUiState
    data object Onboarding : AppUiState
    data class Ready(val snapshot: DashboardSnapshot) : AppUiState
}

sealed interface PromptUiState {
    data object Idle : PromptUiState
    data object Loading : PromptUiState
    data class Loaded(val result: CoachingPromptResult) : PromptUiState
    data class Error(val message: String) : PromptUiState
}

sealed interface InsightUiState {
    data object Idle : InsightUiState
    data object Loading : InsightUiState
    data class Loaded(val result: BehavioralInsightResult) : InsightUiState
    data class Error(val message: String) : InsightUiState
}

class PuffLessViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PuffLessDatabase.getInstance(application)
    private val repository = HabitRepository(database.habitDao())
    private val coachRepository: CravingCoachRepository = FirebaseAiCoachRepository()

    init {
        viewModelScope.launch {
            repository.ensureHouseSeeded()
        }
    }

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    private val houseDataFlow = combine(
        repository.houseRooms,
        repository.houseFurniture,
        repository.activeHouseIssues
    ) { rooms, furniture, issues ->
        Triple(rooms, furniture, issues)
    }

    val uiState: StateFlow<AppUiState> = combine(
        repository.profile,
        repository.cigaretteLogs,
        repository.cravingVictories,
        houseDataFlow,
        tickerFlow
    ) { profile, logs, victories, houseTriple, nowMillis ->
        if (profile == null) {
            AppUiState.Onboarding
        } else {
            val todayEpoch = DateUtils.currentEpochDay(nowMillis)
            if (!profile.day1Completed && todayEpoch > profile.startDateEpochDay) {
                val day1Logs = logs.count { it.epochDay == profile.startDateEpochDay }
                if (day1Logs > 0) {
                    viewModelScope.launch {
                        repository.completeDay1Baseline(day1Logs)
                    }
                }
            }
            val snapshot = AnalyticsCalculator.compute(
                profile = profile,
                logs = logs,
                victories = victories,
                houseRooms = houseTriple.first,
                houseFurniture = houseTriple.second,
                activeHouseIssues = houseTriple.third,
                nowMillis = nowMillis
            )
            AppUiState.Ready(snapshot)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppUiState.Loading
    )

    private val _promptState = MutableStateFlow<PromptUiState>(PromptUiState.Idle)
    val promptState: StateFlow<PromptUiState> = _promptState.asStateFlow()

    private val _insightState = MutableStateFlow<InsightUiState>(InsightUiState.Idle)
    val insightState: StateFlow<InsightUiState> = _insightState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun completeOnboarding(
        packPrice: Double,
        cigsPerPack: Int,
        currencySymbol: String,
        goalType: GoalType,
        targetCigsPerDay: Int,
        targetDateEpochDay: Long?
    ) {
        viewModelScope.launch {
            repository.createInitialProfile(
                packPrice = packPrice,
                cigsPerPack = cigsPerPack,
                currencySymbol = currencySymbol,
                goalType = goalType,
                targetCigsPerDay = targetCigsPerDay,
                targetDateEpochDay = targetDateEpochDay
            )
        }
    }

    fun updateSettings(
        packPrice: Double,
        cigsPerPack: Int,
        currencySymbol: String,
        goalType: GoalType,
        targetCigsPerDay: Int,
        targetDateEpochDay: Long?
    ) {
        viewModelScope.launch {
            repository.updatePackAndGoal(
                packPrice = packPrice,
                cigsPerPack = cigsPerPack,
                currencySymbol = currencySymbol,
                goalType = goalType,
                targetCigsPerDay = targetCigsPerDay,
                targetDateEpochDay = targetDateEpochDay
            )
            _snackbarMessage.value = "Settings and goal updated"
        }
    }

    fun logCigarette(trigger: SmokingTrigger, note: String = "") {
        viewModelScope.launch {
            val relapseIssueTitle = repository.logCigarette(trigger, note)
            _snackbarMessage.value = if (relapseIssueTitle != null) {
                "Over daily limit! '$relapseIssueTitle' appeared in your House."
            } else {
                "Logged (${trigger.displayName}). ${trigger.quickTip}"
            }
        }
    }

    fun deleteCigaretteLog(log: CigaretteLog) {
        viewModelScope.launch {
            repository.deleteCigaretteLog(log)
            _snackbarMessage.value = "Cigarette log removed"
        }
    }

    fun finishDay1Baseline(explicitBaselineCount: Int) {
        viewModelScope.launch {
            repository.completeDay1Baseline(explicitBaselineCount)
            _snackbarMessage.value = "Day 1 baseline locked! +75 XP & +50 House Credits!"
        }
    }

    fun repairRoom(roomType: HouseRoomType, availableCredits: Int) {
        viewModelScope.launch {
            val repaired = repository.repairRoom(roomType, availableCredits)
            _snackbarMessage.value = if (repaired) {
                "${roomType.displayName} restored! (+40 XP)"
            } else {
                "Need ${roomType.repairCostCredits} Credits to repair ${roomType.displayName}."
            }
        }
    }

    fun buyOrRecolorFurniture(
        itemId: String,
        itemName: String,
        color: FurnitureColor,
        availableCredits: Int
    ) {
        viewModelScope.launch {
            val success = repository.buyOrRecolorFurniture(itemId, color, availableCredits)
            _snackbarMessage.value = if (success) {
                "$itemName styled in ${color.displayName}"
            } else {
                "Not enough House Credits yet—keep saving!"
            }
        }
    }

    fun fixIssueWithCredits(issueId: Long, availableCredits: Int) {
        viewModelScope.launch {
            val fixed = repository.fixIssueWithCredits(issueId, availableCredits)
            _snackbarMessage.value = if (fixed) {
                "House repaired with credits! (+15 XP)"
            } else {
                "Not enough credits—try watching the ad break to fix for free!"
            }
        }
    }

    fun fixIssueWithAd(issueId: Long) {
        viewModelScope.launch {
            val fixed = repository.fixIssueWithAd(issueId)
            if (fixed) {
                _snackbarMessage.value = "House issue repaired via ad reward!"
            }
        }
    }

    fun requestCravingPrompt(trigger: SmokingTrigger, snapshot: DashboardSnapshot) {
        viewModelScope.launch {
            _promptState.value = PromptUiState.Loading
            try {
                val context = CoachContext(
                    trigger = trigger,
                    todayCount = snapshot.todayCount,
                    baselineCount = snapshot.profile.day1BaselineCount,
                    dailyTarget = snapshot.dailyTarget,
                    goalType = snapshot.profile.goalType,
                    totalMoneySavedFormatted = DateUtils.formatCurrency(
                        snapshot.profile.currencySymbol,
                        snapshot.totalSaved
                    ),
                    minutesSinceLastCig = snapshot.minutesSinceLastCig,
                    hourOfDay = DateUtils.hourOfDay(System.currentTimeMillis())
                )
                val result = coachRepository.getPersonalizedPrompt(context)
                _promptState.value = PromptUiState.Loaded(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Personalized prompt request timed out", e)
                _promptState.value = PromptUiState.Error(
                    "Coaching request timed out after 60 seconds. Check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate personalized craving prompt", e)
                _promptState.value = PromptUiState.Error(
                    e.localizedMessage ?: "Unable to reach the craving coach right now."
                )
            }
        }
    }

    fun requestBehavioralInsight(snapshot: DashboardSnapshot) {
        viewModelScope.launch {
            _insightState.value = InsightUiState.Loading
            try {
                val totalLogs = snapshot.triggerStats.sumOf { it.count }
                val postBaselineAvg = if (snapshot.last7Days.isNotEmpty()) {
                    snapshot.last7Days.map { it.count }.average()
                } else 0.0
                val summary = BehavioralSummary(
                    totalLogs = totalLogs,
                    topTrigger = snapshot.topTrigger,
                    triggerStats = snapshot.triggerStats,
                    peakTimeWindow = snapshot.peakTimeWindow,
                    baselineCount = snapshot.profile.day1BaselineCount,
                    averagePostBaseline = postBaselineAvg
                )
                val result = coachRepository.getBehavioralInsight(summary)
                _insightState.value = InsightUiState.Loaded(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Behavioral insight request timed out", e)
                _insightState.value = InsightUiState.Error(
                    "Pattern analysis timed out after 60 seconds. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate behavioral insight", e)
                _insightState.value = InsightUiState.Error(
                    e.localizedMessage ?: "Unable to analyze behavioral patterns right now."
                )
            }
        }
    }

    fun recordCravingVictory(trigger: SmokingTrigger, promptUsed: String) {
        viewModelScope.launch {
            repository.logCravingVictory(trigger, promptUsed)
            _snackbarMessage.value = "Craving defeated! +25 XP & +15 House Credits"
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _promptState.value = PromptUiState.Idle
            _insightState.value = InsightUiState.Idle
        }
    }
}
