package com.tally.finance.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutSmall
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DonutSmall
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tally.finance.R
import com.tally.finance.TallyApp
import com.tally.finance.domain.AppLanguage
import com.tally.finance.domain.HistoryMode
import com.tally.finance.domain.PeriodCalculator
import com.tally.finance.domain.ReportPeriod
import com.tally.finance.domain.TransactionType
import com.tally.finance.domain.UserPreferences
import com.tally.finance.notification.DailyReminderScheduler
import com.tally.finance.ui.categories.ManageCategoriesScreen
import com.tally.finance.ui.history.HistoryScreen
import com.tally.finance.ui.overview.OverviewScreen
import com.tally.finance.ui.reports.ReportsScreen
import com.tally.finance.ui.settings.SettingsScreen
import com.tally.finance.ui.transaction.AddEditTransactionScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val ADD_TX = "add_tx?type={type}&preset={preset}&id={id}"
    const val HISTORY = "history/{mode}"
    const val CATEGORIES = "categories"

    fun addTx(
        type: TransactionType = TransactionType.EXPENSE,
        preset: String = "",
        id: Long = -1L
    ): String = "add_tx?type=${type.name}&preset=${Uri.encode(preset)}&id=$id"

    fun history(mode: HistoryMode): String = "history/${mode.name}"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun TallyNavHost(
    app: TallyApp,
    preferences: UserPreferences,
    onLanguageChanged: (AppLanguage) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allTransactions by app.repository.observeAllTransactions()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val categories by app.repository.observeCategories()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val wallets by app.repository.observeWallets()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val locale = remember(preferences.language) {
        if (preferences.language == AppLanguage.INDONESIAN) Locale("in", "ID") else Locale.US
    }

    val todayRange = remember { PeriodCalculator.todayRange() }
    val monthRange = remember(preferences.cycleStartDay) {
        PeriodCalculator.rangeFor(ReportPeriod.THIS_MONTH, preferences.cycleStartDay)
    }

    val todayTransactions = remember(allTransactions, todayRange) {
        allTransactions.filter {
            it.transaction.timestampMillis in todayRange.startMillis until todayRange.endMillisExclusive
        }
    }
    val monthCount = remember(allTransactions, monthRange) {
        allTransactions.count {
            it.transaction.timestampMillis in monthRange.startMillis until monthRange.endMillisExclusive
        }
    }

    val bottomTabs = listOf(
        BottomNavTab(Routes.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavTab(Routes.REPORTS, R.string.nav_reports, Icons.Filled.DonutSmall, Icons.Outlined.DonutSmall),
        BottomNavTab(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.REPORTS, Routes.SETTINGS)

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        if (route == Routes.HOME) {
            val popped = navController.popBackStack(
                route = Routes.HOME,
                inclusive = false,
                saveState = true
            )
            if (!popped) {
                navController.navigate(Routes.HOME) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            return
        }
        navController.navigate(route) {
            popUpTo(Routes.HOME) {
                inclusive = false
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                TallyBottomBar(
                    tabs = bottomTabs,
                    currentRoute = currentRoute,
                    onSelect = ::navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                OverviewScreen(
                    todayTransactions = todayTransactions,
                    monthTransactionCount = monthCount,
                    preferences = preferences,
                    locale = locale,
                    onAddClick = { navController.navigate(Routes.addTx()) },
                    onPresetClick = { type, hint ->
                        navController.navigate(Routes.addTx(type = type, preset = hint))
                    },
                    onTransactionClick = { txId ->
                        navController.navigate(Routes.addTx(id = txId))
                    },
                    onToggleViewMode = { mode ->
                        scope.launch { app.preferencesRepository.setOverviewViewMode(mode) }
                    },
                    onShowAllByDay = { navController.navigate(Routes.history(HistoryMode.BY_DAY)) },
                    onShowAllFlat = { navController.navigate(Routes.history(HistoryMode.FLAT)) },
                    onOpenSettings = { navigateToTab(Routes.SETTINGS) }
                )
            }

            composable(Routes.REPORTS) {
                ReportsScreen(
                    allTransactions = allTransactions,
                    preferences = preferences,
                    locale = locale,
                    onOpenSettings = { navigateToTab(Routes.SETTINGS) }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    preferences = preferences,
                    expenseCategoryCount = categories.count { it.type == "EXPENSE" },
                    incomeCategoryCount = categories.count { it.type == "INCOME" },
                    locale = locale,
                    onSelectCurrency = { scope.launch { app.preferencesRepository.setCurrency(it) } },
                    onSelectLanguage = { lang ->
                        scope.launch {
                            app.preferencesRepository.setLanguage(lang)
                            onLanguageChanged(lang)
                        }
                    },
                    onSelectTheme = { scope.launch { app.preferencesRepository.setThemeMode(it) } },
                    onSelectCycleDay = { scope.launch { app.preferencesRepository.setCycleStartDay(it) } },
                    onToggleReminder = { enabled ->
                        scope.launch {
                            app.preferencesRepository.setReminderEnabled(enabled)
                            if (enabled) DailyReminderScheduler.schedule(context)
                            else DailyReminderScheduler.cancel(context)
                        }
                    },
                    onOpenManageCategories = { navController.navigate(Routes.CATEGORIES) },
                    onExportJsonToUri = { uri ->
                        scope.launch {
                            val ok = runCatching {
                                val json = withContext(Dispatchers.IO) { app.backupManager.exportJson() }
                                withContext(Dispatchers.IO) {
                                    context.contentResolver.openOutputStream(uri)?.use {
                                        it.write(json.toByteArray(Charsets.UTF_8))
                                    } ?: error("Null output stream")
                                }
                                app.preferencesRepository.setLastBackupEpoch(System.currentTimeMillis())
                            }.isSuccess
                            snackbarHostState.showSnackbar(
                                context.getString(if (ok) R.string.backup_success else R.string.backup_error)
                            )
                        }
                    },
                    onExportCsvToUri = { uri ->
                        scope.launch {
                            val ok = runCatching {
                                val csv = withContext(Dispatchers.IO) { app.backupManager.exportCsv() }
                                withContext(Dispatchers.IO) {
                                    context.contentResolver.openOutputStream(uri)?.use {
                                        it.write(csv.toByteArray(Charsets.UTF_8))
                                    } ?: error("Null output stream")
                                }
                                app.preferencesRepository.setLastBackupEpoch(System.currentTimeMillis())
                            }.isSuccess
                            snackbarHostState.showSnackbar(
                                context.getString(if (ok) R.string.backup_success else R.string.backup_error)
                            )
                        }
                    },
                    onImportJsonFromUri = { uri ->
                        scope.launch {
                            val count = runCatching {
                                val raw = withContext(Dispatchers.IO) {
                                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                                        it.readText()
                                    } ?: error("Null input stream")
                                }
                                withContext(Dispatchers.IO) { app.backupManager.importJson(raw) }
                            }.getOrNull()
                            if (count != null) {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.restore_success, count)
                                )
                            } else {
                                snackbarHostState.showSnackbar(context.getString(R.string.backup_error))
                            }
                        }
                    },
                    onDeleteAllTransactions = {
                        scope.launch {
                            app.repository.deleteAllTransactions()
                            snackbarHostState.showSnackbar(context.getString(R.string.all_deleted))
                        }
                    }
                )
            }

            composable(
                route = Routes.ADD_TX,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType; defaultValue = "EXPENSE" },
                    navArgument("preset") { type = NavType.StringType; defaultValue = "" },
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { entry ->
                val typeArg = entry.arguments?.getString("type") ?: "EXPENSE"
                val presetArg = entry.arguments?.getString("preset").orEmpty().ifBlank { null }
                val idArg = entry.arguments?.getLong("id") ?: -1L
                val existing = if (idArg > 0L) {
                    allTransactions.firstOrNull { it.transaction.id == idArg }?.transaction
                } else null
                val initialType = runCatching { TransactionType.valueOf(typeArg) }
                    .getOrDefault(TransactionType.EXPENSE)

                AddEditTransactionScreen(
                    existingTransaction = existing,
                    initialType = initialType,
                    initialCategoryHint = presetArg,
                    categories = categories,
                    wallets = wallets,
                    currency = preferences.currency,
                    locale = locale,
                    onBack = { navController.popBackStack() },
                    onSave = { type, amount, catId, walletId, note, timestamp ->
                        scope.launch {
                            if (existing != null) {
                                app.repository.updateTransaction(
                                    existing.copy(
                                        type = type.name,
                                        amount = amount,
                                        categoryId = catId,
                                        walletId = walletId,
                                        note = note,
                                        timestampMillis = timestamp
                                    )
                                )
                            } else {
                                app.repository.addTransaction(
                                    type = type,
                                    amount = amount,
                                    categoryId = catId,
                                    walletId = walletId,
                                    note = note,
                                    timestampMillis = timestamp
                                )
                            }
                            navController.popBackStack()
                        }
                    },
                    onDelete = { txId ->
                        scope.launch {
                            app.repository.deleteTransaction(txId)
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = Routes.HISTORY,
                arguments = listOf(navArgument("mode") { type = NavType.StringType })
            ) { entry ->
                val modeArg = entry.arguments?.getString("mode") ?: HistoryMode.BY_DAY.name
                val mode = runCatching { HistoryMode.valueOf(modeArg) }.getOrDefault(HistoryMode.BY_DAY)
                HistoryScreen(
                    mode = mode,
                    transactions = allTransactions,
                    currency = preferences.currency,
                    locale = locale,
                    onBack = { navController.popBackStack() },
                    onTransactionClick = { txId ->
                        navController.navigate(Routes.addTx(id = txId))
                    }
                )
            }

            composable(Routes.CATEGORIES) {
                ManageCategoriesScreen(
                    categories = categories,
                    onBack = { navController.popBackStack() },
                    onAddCategory = { name, type, iconKey, colorToken ->
                        scope.launch {
                            app.repository.addCategory(name, type, iconKey, colorToken)
                        }
                    },
                    onDeleteCategory = { cat ->
                        scope.launch {
                            val deleted = app.repository.tryDeleteCategory(cat)
                            if (!deleted) {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.cannot_delete_last)
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TallyBottomBar(
    tabs: List<BottomNavTab>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { onSelect(tab.route) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
