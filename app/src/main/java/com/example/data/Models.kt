package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TobaccoType(val code: String, val labelEn: String, val defaultCostPerUnit: Int, val isSmokeless: Boolean) {
    CIGARETTE("CIGARETTE", "Cigarette", 18, false),
    BIDI("BIDI", "Bidi", 3, false),
    GUTKA("GUTKA", "Gutka", 10, true),
    KHAINI("KHAINI", "Khaini", 12, true),
    PAN_MASALA("PAN_MASALA", "Pan Masala", 15, true),
    ZARDA("ZARDA", "Zarda / Tobacco", 10, true);

    companion object {
        fun fromCode(raw: String): TobaccoType =
            entries.firstOrNull { it.code == raw } ?: CIGARETTE
    }
}

enum class TriggerType(val code: String, val labelEn: String) {
    CHAI_BREAK("CHAI_BREAK", "Chai Break"),
    AFTER_MEAL("AFTER_MEAL", "After Meal"),
    STRESS("STRESS", "Work / Stress"),
    FRIENDS("FRIENDS", "Friends / Social"),
    COMMUTE("COMMUTE", "Commute / Driving"),
    MORNING("MORNING", "Morning Routine"),
    BOREDOM("BOREDOM", "Boredom"),
    LATE_NIGHT("LATE_NIGHT", "Late Night");

    companion object {
        fun fromCode(raw: String): TriggerType =
            entries.firstOrNull { it.code == raw } ?: STRESS
    }
}

enum class CopingAction(val code: String, val labelEn: String) {
    ANULOM_VILOM("ANULOM_VILOM", "Anulom Vilom"),
    DEEP_BREATH("DEEP_BREATH", "4-7-8 Breathing"),
    SAUNF_CHEW("SAUNF_CHEW", "Saunf & Ajwain"),
    MULETHI("MULETHI", "Mulethi / Clove"),
    WARM_WATER("WARM_WATER", "Warm Water"),
    WALK("WALK", "5-Min Walk"),
    CALL_FRIEND("CALL_FRIEND", "Called Family/Friend"),
    QUITLINE("QUITLINE", "Quitline Support");

    companion object {
        fun fromCode(raw: String): CopingAction =
            entries.firstOrNull { it.code == raw } ?: DEEP_BREATH
    }
}

enum class ThemeMode(val code: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Warm Light"),
    DARK("dark", "Banyan Dark");

    companion object {
        fun fromCode(raw: String): ThemeMode =
            entries.firstOrNull { it.code == raw } ?: LIGHT
    }
}

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val contactPhone: String = "",
    val recoveryEmail: String = "",
    val buddyName: String = "",
    val buddyPhone: String = "",
    val stateCode: String = "Maharashtra",
    val languageCode: String = "en",
    val onboardingCompleted: Boolean = false,
    val tobaccoTypes: List<String> = emptyList(),
    val dailyUnits: Int = 0,
    val dailySpendInr: Int = 0,
    val yearsUsed: Int = 0,
    val triggers: List<String> = emptyList(),
    val motivation: String = "",
    val quitStartMillis: Long = 0L,
    val longestStreakDays: Int = 0,
    val totalResets: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CravingLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val intensity: Int = 5,
    val tobaccoType: String = "CIGARETTE",
    val trigger: String = "CHAI_BREAK",
    val copingAction: String = "ANULOM_VILOM",
    val resisted: Boolean = true,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val targetAmountInr: Int = 1000,
    val iconKey: String = "GOLD",
    val achieved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyCheckIn(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val tobaccoFree: Boolean = true,
    val mood: Int = 4,
    val energy: Int = 4,
    val pranayamaDone: Boolean = false,
    val peakTrigger: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TriggerPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val trigger: String = "CHAI_BREAK",
    val copingAction: String = "SAUNF_CHEW",
    val thenPlan: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
