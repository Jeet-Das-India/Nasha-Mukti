package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nashaMuktDataStore by preferencesDataStore(name = "nasha_mukt_prefs")

data class CustomUnitPrices(
    val cigarette: Int = 18,
    val bidi: Int = 3,
    val gutka: Int = 10,
    val khaini: Int = 12
)

data class ReminderSettings(
    val morningEnabled: Boolean = false,
    val morningHour: Int = 8,
    val morningMinute: Int = 0,
    val chaiEnabled: Boolean = false,
    val chaiHour: Int = 16,
    val chaiMinute: Int = 30
)

class PreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("language_code")
    private val keyThemeMode = stringPreferencesKey("theme_mode")

    private val keyPriceCig = intPreferencesKey("price_cigarette")
    private val keyPriceBidi = intPreferencesKey("price_bidi")
    private val keyPriceGutka = intPreferencesKey("price_gutka")
    private val keyPriceKhaini = intPreferencesKey("price_khaini")

    private val keyMorningEnabled = booleanPreferencesKey("reminder_morning_enabled")
    private val keyMorningHour = intPreferencesKey("reminder_morning_hour")
    private val keyMorningMin = intPreferencesKey("reminder_morning_min")
    private val keyChaiEnabled = booleanPreferencesKey("reminder_chai_enabled")
    private val keyChaiHour = intPreferencesKey("reminder_chai_hour")
    private val keyChaiMin = intPreferencesKey("reminder_chai_min")

    val languageCode: Flow<String> = context.nashaMuktDataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "en"
    }

    val themeMode: Flow<ThemeMode> = context.nashaMuktDataStore.data.map { prefs ->
        ThemeMode.fromCode(prefs[keyThemeMode] ?: ThemeMode.LIGHT.code)
    }

    val customUnitPrices: Flow<CustomUnitPrices> = context.nashaMuktDataStore.data.map { prefs ->
        CustomUnitPrices(
            cigarette = (prefs[keyPriceCig] ?: 18).coerceIn(1, 200),
            bidi = (prefs[keyPriceBidi] ?: 3).coerceIn(1, 100),
            gutka = (prefs[keyPriceGutka] ?: 10).coerceIn(1, 200),
            khaini = (prefs[keyPriceKhaini] ?: 12).coerceIn(1, 200)
        )
    }

    val reminderSettings: Flow<ReminderSettings> = context.nashaMuktDataStore.data.map { prefs ->
        ReminderSettings(
            morningEnabled = prefs[keyMorningEnabled] ?: false,
            morningHour = (prefs[keyMorningHour] ?: 8).coerceIn(0, 23),
            morningMinute = (prefs[keyMorningMin] ?: 0).coerceIn(0, 59),
            chaiEnabled = prefs[keyChaiEnabled] ?: false,
            chaiHour = (prefs[keyChaiHour] ?: 16).coerceIn(0, 23),
            chaiMinute = (prefs[keyChaiMin] ?: 30).coerceIn(0, 59)
        )
    }

    suspend fun setLanguageCode(code: String) {
        context.nashaMuktDataStore.edit { prefs -> prefs[keyLanguage] = code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nashaMuktDataStore.edit { prefs -> prefs[keyThemeMode] = mode.code }
    }

    suspend fun setCustomUnitPrices(prices: CustomUnitPrices) {
        context.nashaMuktDataStore.edit { prefs ->
            prefs[keyPriceCig] = prices.cigarette.coerceIn(1, 200)
            prefs[keyPriceBidi] = prices.bidi.coerceIn(1, 100)
            prefs[keyPriceGutka] = prices.gutka.coerceIn(1, 200)
            prefs[keyPriceKhaini] = prices.khaini.coerceIn(1, 200)
        }
    }

    suspend fun setReminderSettings(settings: ReminderSettings) {
        context.nashaMuktDataStore.edit { prefs ->
            prefs[keyMorningEnabled] = settings.morningEnabled
            prefs[keyMorningHour] = settings.morningHour.coerceIn(0, 23)
            prefs[keyMorningMin] = settings.morningMinute.coerceIn(0, 59)
            prefs[keyChaiEnabled] = settings.chaiEnabled
            prefs[keyChaiHour] = settings.chaiHour.coerceIn(0, 23)
            prefs[keyChaiMin] = settings.chaiMinute.coerceIn(0, 59)
        }
    }
}
