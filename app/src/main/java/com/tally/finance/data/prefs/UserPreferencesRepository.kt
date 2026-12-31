package com.tally.finance.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tally.finance.domain.AppLanguage
import com.tally.finance.domain.CurrencyOption
import com.tally.finance.domain.OverviewViewMode
import com.tally.finance.domain.ThemeMode
import com.tally.finance.domain.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tallyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tally_user_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CURRENCY = stringPreferencesKey("currency")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CYCLE_START_DAY = intPreferencesKey("cycle_start_day")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val OVERVIEW_VIEW_MODE = stringPreferencesKey("overview_view_mode")
        val LAST_BACKUP_EPOCH = longPreferencesKey("last_backup_epoch")
    }

    val preferencesFlow: Flow<UserPreferences> = context.tallyDataStore.data.map { prefs ->
        UserPreferences(
            currency = prefs[Keys.CURRENCY]?.let { runCatching { CurrencyOption.valueOf(it) }.getOrNull() }
                ?: CurrencyOption.IDR,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.INDONESIAN,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            cycleStartDay = (prefs[Keys.CYCLE_START_DAY] ?: 1).coerceIn(1, 28),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            overviewViewMode = prefs[Keys.OVERVIEW_VIEW_MODE]
                ?.let { runCatching { OverviewViewMode.valueOf(it) }.getOrNull() }
                ?: OverviewViewMode.CARD,
            lastBackupEpochMillis = prefs[Keys.LAST_BACKUP_EPOCH]
        )
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.tallyDataStore.edit { it[Keys.CURRENCY] = currency.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.tallyDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.tallyDataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setCycleStartDay(day: Int) {
        context.tallyDataStore.edit { it[Keys.CYCLE_START_DAY] = day.coerceIn(1, 28) }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.tallyDataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setOverviewViewMode(mode: OverviewViewMode) {
        context.tallyDataStore.edit { it[Keys.OVERVIEW_VIEW_MODE] = mode.name }
    }

    suspend fun setLastBackupEpoch(epochMillis: Long) {
        context.tallyDataStore.edit { it[Keys.LAST_BACKUP_EPOCH] = epochMillis }
    }
}
