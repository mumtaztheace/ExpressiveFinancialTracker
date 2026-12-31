package com.tally.finance

import android.app.Application
import com.tally.finance.data.local.TallyDatabase
import com.tally.finance.data.prefs.UserPreferencesRepository
import com.tally.finance.data.repository.BackupManager
import com.tally.finance.data.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TallyApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: TallyDatabase by lazy { TallyDatabase.getInstance(this) }
    val repository: FinanceRepository by lazy { FinanceRepository(database) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val backupManager: BackupManager by lazy { BackupManager(database) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
