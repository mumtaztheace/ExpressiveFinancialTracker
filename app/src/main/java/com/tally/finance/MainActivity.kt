package com.tally.finance

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tally.finance.domain.AppLanguage
import com.tally.finance.domain.UserPreferences
import com.tally.finance.ui.navigation.TallyNavHost
import com.tally.finance.ui.theme.TallyTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TallyApp

        setContent {
            val preferences by app.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            TallyTheme(themeMode = preferences.themeMode) {
                TallyNavHost(
                    app = app,
                    preferences = preferences,
                    onLanguageChanged = { applyLanguage(it) }
                )
            }
        }
    }

    private fun applyLanguage(language: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(language.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
