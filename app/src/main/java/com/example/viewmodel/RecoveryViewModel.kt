package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CravingLog
import com.example.data.CustomUnitPrices
import com.example.data.DailyCheckIn
import com.example.data.PreferencesStore
import com.example.data.RecoveryRepository
import com.example.data.ReminderSettings
import com.example.data.SavingsGoal
import com.example.data.ThemeMode
import com.example.data.TobaccoType
import com.example.data.TriggerPlan
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StreakSnapshot(
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val totalSavedInr: Long,
    val unitsAvoided: Long,
    val milestoneBadge: String
)

class RecoveryViewModel(
    private val userId: String,
    private val repository: RecoveryRepository,
    private val preferencesStore: PreferencesStore
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    val languageCode: StateFlow<String> = preferencesStore.languageCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "en")

    val themeMode: StateFlow<ThemeMode> = preferencesStore.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ThemeMode.LIGHT)

    val customUnitPrices: StateFlow<CustomUnitPrices> = preferencesStore.customUnitPrices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CustomUnitPrices())

    val reminderSettings: StateFlow<ReminderSettings> = preferencesStore.reminderSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReminderSettings())

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(userId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load recovery profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cravingsState: StateFlow<UiState<List<CravingLog>>> = repository.observeCravings(userId)
        .map<List<CravingLog>, UiState<List<CravingLog>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load cravings"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val goalsState: StateFlow<UiState<List<SavingsGoal>>> = repository.observeGoals(userId)
        .map<List<SavingsGoal>, UiState<List<SavingsGoal>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load goals"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val checkInsState: StateFlow<UiState<List<DailyCheckIn>>> = repository.observeCheckIns(userId)
        .map<List<DailyCheckIn>, UiState<List<DailyCheckIn>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load check-ins"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val triggerPlansState: StateFlow<UiState<List<TriggerPlan>>> = repository.observeTriggerPlans(userId)
        .map<List<TriggerPlan>, UiState<List<TriggerPlan>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load relapse prevention plans"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun computeStreak(profile: UserProfile?, now: Long): StreakSnapshot {
        if (profile == null || profile.quitStartMillis <= 0L) {
            return StreakSnapshot(0, 0, 0, 0L, 0L, "Naya Arambh")
        }
        val elapsedMs = (now - profile.quitStartMillis).coerceAtLeast(0L)
        val totalMinutes = elapsedMs / 60_000L
        val days = (totalMinutes / (60 * 24)).toInt()
        val hours = ((totalMinutes % (60 * 24)) / 60).toInt()
        val minutes = (totalMinutes % 60).toInt()

        val daysFraction = elapsedMs / 86_400_000.0
        val savedInr = (daysFraction * profile.dailySpendInr.coerceAtLeast(0)).toLong()
        val unitsAvoided = (daysFraction * profile.dailyUnits.coerceAtLeast(0)).toLong()

        val badge = when {
            days >= 365 -> "Nasha Mukt Ratna"
            days >= 180 -> "Ardha Varsha Veer"
            days >= 90 -> "Sankalp Samrat"
            days >= 30 -> "Maas Vijeta"
            days >= 14 -> "Paksh Yodha"
            days >= 7 -> "Saptah Veer"
            days >= 1 -> "Pratham Vijay"
            else -> "Naya Arambh"
        }

        return StreakSnapshot(days, hours, minutes, savedInr, unitsAvoided, badge)
    }

    fun usesSmokeless(profile: UserProfile?): Boolean {
        val types = profile?.tobaccoTypes ?: return false
        return types.any { TobaccoType.fromCode(it).isSmokeless }
    }

    fun setLanguage(lang: AppLanguage, alsoSaveProfile: Boolean = true) {
        viewModelScope.launch {
            preferencesStore.setLanguageCode(lang.code)
            if (alsoSaveProfile && (profileState.value as? UiState.Success)?.data != null) {
                repository.updateProfileFields(mapOf("languageCode" to lang.code))
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesStore.setThemeMode(mode) }
    }

    fun saveCustomPrices(prices: CustomUnitPrices) {
        viewModelScope.launch {
            preferencesStore.setCustomUnitPrices(prices)
            _events.emit("Custom prices saved locally")
        }
    }

    fun saveReminderSettings(settings: ReminderSettings, message: String? = null) {
        viewModelScope.launch {
            preferencesStore.setReminderSettings(settings)
            if (message != null) _events.emit(message)
        }
    }

    fun completeOnboarding(
        profile: UserProfile,
        firstGoalTitle: String?,
        firstGoalAmount: Int?
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveInitialProfile(profile)
            if (result.isSuccess) {
                preferencesStore.setLanguageCode(profile.languageCode)
                if (!firstGoalTitle.isNullOrBlank() && (firstGoalAmount ?: 0) > 0) {
                    repository.addGoal(firstGoalTitle, firstGoalAmount!!, "GOLD")
                }
                _events.emit("Sankalp saved! Your tobacco-free journey has begun.")
            } else {
                _events.emit("Could not save profile. Please check your connection and try again.")
            }
            _isSaving.value = false
        }
    }

    fun updateProfile(fields: Map<String, Any>, successMessage: String = "Profile updated") {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateProfileFields(fields)
            if (result.isSuccess) {
                _events.emit(successMessage)
            } else {
                _events.emit("Update failed. Changes will retry when online.")
            }
            _isSaving.value = false
        }
    }

    fun resetStreak(currentProfile: UserProfile) {
        viewModelScope.launch {
            _isSaving.value = true
            val currentDays = computeStreak(currentProfile, System.currentTimeMillis()).days
            val best = maxOf(currentProfile.longestStreakDays, currentDays)
            val result = repository.updateProfileFields(
                mapOf(
                    "quitStartMillis" to System.currentTimeMillis(),
                    "longestStreakDays" to best,
                    "totalResets" to (currentProfile.totalResets + 1)
                )
            )
            if (result.isSuccess) {
                _nowMillis.value = System.currentTimeMillis()
                _events.emit("A slip is not defeat. Your new Sankalp starts right now.")
            } else {
                _events.emit("Failed to reset streak. Please try again.")
            }
            _isSaving.value = false
        }
    }

    fun logCraving(log: CravingLog) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addCraving(log)
            if (result.isSuccess) {
                _events.emit(
                    if (log.resisted) "Shabash! Craving logged as resisted."
                    else "Logged honestly. Be kind to yourself and breathe."
                )
            } else {
                _events.emit("Could not save craving entry.")
            }
            _isSaving.value = false
        }
    }

    fun updateCraving(log: CravingLog) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateCraving(log)
            if (result.isSuccess) _events.emit("Craving entry updated")
            else _events.emit("Could not update craving entry")
            _isSaving.value = false
        }
    }

    fun deleteCraving(cravingId: String) {
        viewModelScope.launch {
            val result = repository.deleteCraving(cravingId)
            if (result.isSuccess) _events.emit("Craving entry removed")
            else _events.emit("Could not remove craving entry")
        }
    }

    fun addSavingsGoal(title: String, targetAmountInr: Int, iconKey: String) {
        viewModelScope.launch {
            val result = repository.addGoal(title, targetAmountInr, iconKey)
            if (result.isSuccess) _events.emit("Savings goal added!")
            else _events.emit("Could not add goal")
        }
    }

    fun updateSavingsGoal(goalId: String, title: String, targetAmountInr: Int) {
        viewModelScope.launch {
            val result = repository.updateGoal(goalId, title, targetAmountInr)
            if (result.isSuccess) _events.emit("Savings goal updated!")
            else _events.emit("Could not update goal")
        }
    }

    fun toggleGoalAchieved(goalId: String, achieved: Boolean) {
        viewModelScope.launch {
            val result = repository.updateGoalAchieved(goalId, achieved)
            if (result.isSuccess && achieved) _events.emit("Badhai! Savings goal achieved!")
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    fun saveDailyCheckIn(
        tobaccoFree: Boolean,
        mood: Int,
        energy: Int,
        pranayamaDone: Boolean,
        peakTrigger: String = "",
        note: String = ""
    ) {
        viewModelScope.launch {
            val result = repository.saveTodayCheckIn(tobaccoFree, mood, energy, pranayamaDone, peakTrigger, note)
            if (result.isSuccess) _events.emit("Daily Sankalp check-in saved!")
            else _events.emit("Could not save daily check-in")
        }
    }

    fun addTriggerPlan(trigger: String, copingAction: String, thenPlan: String) {
        viewModelScope.launch {
            val result = repository.addTriggerPlan(trigger, copingAction, thenPlan)
            if (result.isSuccess) _events.emit("If-Then plan saved!")
            else _events.emit("Could not save plan")
        }
    }

    fun updateTriggerPlan(planId: String, trigger: String, copingAction: String, thenPlan: String) {
        viewModelScope.launch {
            val result = repository.updateTriggerPlan(planId, trigger, copingAction, thenPlan)
            if (result.isSuccess) _events.emit("If-Then plan updated!")
            else _events.emit("Could not update plan")
        }
    }

    fun deleteTriggerPlan(planId: String) {
        viewModelScope.launch {
            val result = repository.deleteTriggerPlan(planId)
            if (result.isSuccess) _events.emit("Plan removed")
            else _events.emit("Could not remove plan")
        }
    }

    fun wipeAllUserData(onDone: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteAllUserData()
            _isSaving.value = false
            if (result.isSuccess) {
                _events.emit("Account data deleted.")
                onDone()
            } else {
                _events.emit("Failed to delete account data.")
            }
        }
    }
}
