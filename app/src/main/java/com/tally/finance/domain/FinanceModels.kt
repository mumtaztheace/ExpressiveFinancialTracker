package com.tally.finance.domain

enum class TransactionType {
    EXPENSE,
    INCOME
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    INDONESIAN("in")
}

enum class CurrencyOption(val code: String, val symbol: String, val usesDecimals: Boolean) {
    IDR("IDR", "Rp", false),
    USD("USD", "$", true),
    EUR("EUR", "€", true),
    SGD("SGD", "S$", true)
}

enum class ReportPeriod {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    LAST_MONTH
}

enum class HistoryMode {
    BY_DAY,
    FLAT
}

enum class OverviewViewMode {
    CARD,
    LIST
}

enum class CategoryColorToken {
    PRIMARY,
    SECONDARY,
    TERTIARY,
    NEUTRAL
}

data class UserPreferences(
    val currency: CurrencyOption = CurrencyOption.IDR,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val cycleStartDay: Int = 1,
    val reminderEnabled: Boolean = true,
    val overviewViewMode: OverviewViewMode = OverviewViewMode.CARD,
    val lastBackupEpochMillis: Long? = null
)

data class CategoryBreakdown(
    val categoryId: Long,
    val categoryName: String,
    val iconKey: String,
    val colorToken: CategoryColorToken,
    val totalAmount: Long,
    val percentage: Int
)

data class DaySummary(
    val dateKey: String,
    val epochMillis: Long,
    val expenseTotal: Long,
    val incomeTotal: Long,
    val count: Int
) {
    val net: Long get() = incomeTotal - expenseTotal
}

data class MonthlySummary(
    val yearMonthKey: String,
    val label: String,
    val expenseTotal: Long,
    val incomeTotal: Long,
    val count: Int
) {
    val net: Long get() = incomeTotal - expenseTotal
}
