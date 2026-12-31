package com.tally.finance.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tally.finance.R
import com.tally.finance.data.local.TransactionWithDetails
import com.tally.finance.domain.CurrencyFormatter
import com.tally.finance.domain.PeriodCalculator
import com.tally.finance.domain.ReportPeriod
import com.tally.finance.domain.UserPreferences
import com.tally.finance.ui.components.EmptyStateCard
import com.tally.finance.ui.components.IconMapper
import com.tally.finance.ui.components.TallyBrandTopBar
import com.tally.finance.ui.theme.MonoAmountStyle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

private enum class BreakdownMode { BY_CATEGORY, CHART }
private enum class PeriodBreakdownDialog { MONTHLY, WEEKLY }

@Composable
fun ReportsScreen(
    allTransactions: List<TransactionWithDetails>,
    preferences: UserPreferences,
    locale: Locale,
    onOpenSettings: () -> Unit
) {
    var selectedPeriod by remember { mutableStateOf(ReportPeriod.THIS_MONTH) }
    var periodMenuExpanded by remember { mutableStateOf(false) }
    var breakdownMode by remember { mutableStateOf(BreakdownMode.BY_CATEGORY) }
    var activeDialog by remember { mutableStateOf<PeriodBreakdownDialog?>(null) }

    val range = remember(selectedPeriod, preferences.cycleStartDay) {
        PeriodCalculator.rangeFor(selectedPeriod, preferences.cycleStartDay)
    }
    val periodItems = remember(allTransactions, range) {
        allTransactions.filter {
            it.transaction.timestampMillis in range.startMillis until range.endMillisExclusive
        }
    }

    val totalExpense = periodItems.filter { it.transaction.type == "EXPENSE" }.sumOf { it.transaction.amount }
    val totalIncome = periodItems.filter { it.transaction.type == "INCOME" }.sumOf { it.transaction.amount }
    val netBalance = totalIncome - totalExpense
    val savingsRateText = CurrencyFormatter.formatSavingsRate(totalIncome, totalExpense, preferences.language)

    val expenseBreakdown = remember(periodItems) {
        val expenses = periodItems.filter { it.transaction.type == "EXPENSE" }
        val meta = expenses.distinctBy { it.category.id }.map {
            Triple(
                it.category.id,
                it.category.name,
                it.category.iconKey to IconMapper.parseColorToken(it.category.colorToken)
            )
        }
        val totals = expenses.groupBy { it.category.id }
            .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
        PeriodCalculator.buildCategoryBreakdown(meta, totals)
    }

    val incomeBreakdown = remember(periodItems) {
        val incomes = periodItems.filter { it.transaction.type == "INCOME" }
        val meta = incomes.distinctBy { it.category.id }.map {
            Triple(
                it.category.id,
                it.category.name,
                it.category.iconKey to IconMapper.parseColorToken(it.category.colorToken)
            )
        }
        val totals = incomes.groupBy { it.category.id }
            .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
        PeriodCalculator.buildCategoryBreakdown(meta, totals)
    }

    val dateLabelFormatter = DateTimeFormatter.ofPattern("d MMM", locale)
    val yearLabelFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    val rangeLabel = if (range.startDate == range.endDateInclusive) {
        yearLabelFormatter.format(range.startDate)
    } else {
        "${dateLabelFormatter.format(range.startDate)} – ${yearLabelFormatter.format(range.endDateInclusive)}"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TallyBrandTopBar(onMoreClick = onOpenSettings)
        }

        // Period Selector Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.reports_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = rangeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { periodMenuExpanded = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(periodLabelRes(selectedPeriod)),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Icon(
                            imageVector = Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = periodMenuExpanded,
                        onDismissRequest = { periodMenuExpanded = false }
                    ) {
                        ReportPeriod.entries.forEach { period ->
                            DropdownMenuItem(
                                text = { Text(stringResource(periodLabelRes(period))) },
                                onClick = {
                                    selectedPeriod = period
                                    periodMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Total Summary Card
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.net_balance),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (totalIncome > 0L) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.saved_rate, savingsRateText),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Text(
                    text = CurrencyFormatter.formatSignedNet(netBalance, preferences.currency),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (netBalance >= 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReportMiniTile(
                        label = stringResource(R.string.expense),
                        value = CurrencyFormatter.format(totalExpense, preferences.currency),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    ReportMiniTile(
                        label = stringResource(R.string.income),
                        value = CurrencyFormatter.format(totalIncome, preferences.currency),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Breakdown Card (Category Bars OR Vertical Chart)
        item {
            if (expenseBreakdown.isEmpty() && incomeBreakdown.isEmpty()) {
                EmptyStateCard(
                    title = stringResource(R.string.no_data_period),
                    subtitle = stringResource(R.string.no_data_period_sub),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else if (expenseBreakdown.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.top_expense_categories),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.categories_count, expenseBreakdown.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (breakdownMode == BreakdownMode.BY_CATEGORY) {
                        // Stacked Distribution Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            expenseBreakdown.take(5).forEach { cat ->
                                Box(
                                    modifier = Modifier
                                        .weight(cat.totalAmount.toFloat().coerceAtLeast(1f))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(IconMapper.barColor(cat.colorToken))
                                )
                            }
                        }

                        // Rows
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            expenseBreakdown.take(6).forEach { cat ->
                                val (bgColor, tintColor) = IconMapper.containerColors(cat.colorToken)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bgColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = IconMapper.iconFor(cat.iconKey),
                                                contentDescription = null,
                                                tint = tintColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = cat.categoryName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.percent_expense, cat.percentage),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(cat.totalAmount, preferences.currency),
                                        style = MonoAmountStyle,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        // Simple Expressive Horizontal Bar Chart
                        val maxAmount = max(expenseBreakdown.maxOfOrNull { it.totalAmount } ?: 1L, 1L)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            expenseBreakdown.take(6).forEach { cat ->
                                val fraction = (cat.totalAmount.toFloat() / maxAmount.toFloat()).coerceIn(0.05f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat.categoryName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = CurrencyFormatter.format(cat.totalAmount, preferences.currency),
                                            style = MonoAmountStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(12.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainer)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(IconMapper.barColor(cat.colorToken))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Income Sources Card
        if (incomeBreakdown.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.top_income_categories),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    incomeBreakdown.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.categoryName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = CurrencyFormatter.format(cat.totalAmount, preferences.currency),
                                style = MonoAmountStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Report Mode Switcher & Drill-downs
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModePillButton(
                        icon = Icons.Outlined.Category,
                        label = stringResource(R.string.by_category),
                        selected = breakdownMode == BreakdownMode.BY_CATEGORY,
                        onClick = { breakdownMode = BreakdownMode.BY_CATEGORY },
                        modifier = Modifier.weight(1f)
                    )
                    ModePillButton(
                        icon = Icons.Outlined.BarChart,
                        label = stringResource(R.string.chart_mode),
                        selected = breakdownMode == BreakdownMode.CHART,
                        onClick = { breakdownMode = BreakdownMode.CHART },
                        modifier = Modifier.weight(1f)
                    )
                }

                ReportDrillDownCard(
                    title = stringResource(R.string.monthly_report),
                    subtitle = stringResource(R.string.monthly_report_sub),
                    onClick = { activeDialog = PeriodBreakdownDialog.MONTHLY }
                )
                ReportDrillDownCard(
                    title = stringResource(R.string.weekly_report),
                    subtitle = stringResource(R.string.weekly_report_sub),
                    onClick = { activeDialog = PeriodBreakdownDialog.WEEKLY }
                )
            }
        }
    }

    activeDialog?.let { dialogType ->
        if (dialogType == PeriodBreakdownDialog.MONTHLY) {
            MonthlyBreakdownDialog(
                allTransactions = allTransactions,
                preferences = preferences,
                locale = locale,
                onDismiss = { activeDialog = null }
            )
        } else {
            WeeklyBreakdownDialog(
                allTransactions = allTransactions,
                preferences = preferences,
                locale = locale,
                onDismiss = { activeDialog = null }
            )
        }
    }
}

@Composable
private fun MonthlyBreakdownDialog(
    allTransactions: List<TransactionWithDetails>,
    preferences: UserPreferences,
    locale: Locale,
    onDismiss: () -> Unit
) {
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
    val grouped = remember(allTransactions) {
        allTransactions.groupBy {
            YearMonth.from(PeriodCalculator.epochToLocalDate(it.transaction.timestampMillis))
        }.toSortedMap(compareByDescending { it })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.monthly_report)) },
        text = {
            if (grouped.isEmpty()) {
                Text(stringResource(R.string.no_data_period))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    grouped.entries.take(6).forEach { (ym, items) ->
                        val expense = items.filter { it.transaction.type == "EXPENSE" }.sumOf { it.transaction.amount }
                        val income = items.filter { it.transaction.type == "INCOME" }.sumOf { it.transaction.amount }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(monthFormatter.format(ym), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    CurrencyFormatter.formatSignedNet(income - expense, preferences.currency),
                                    style = MonoAmountStyle,
                                    color = if (income >= expense) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                            Text(
                                text = "-${CurrencyFormatter.format(expense, preferences.currency)} · +${CurrencyFormatter.format(income, preferences.currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
private fun WeeklyBreakdownDialog(
    allTransactions: List<TransactionWithDetails>,
    preferences: UserPreferences,
    locale: Locale,
    onDismiss: () -> Unit
) {
    val today = LocalDate.now()
    val dayFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", locale)
    val last7Days = remember(allTransactions, today) {
        (0..6).map { offset ->
            val date = today.minusDays(offset.toLong())
            val items = allTransactions.filter {
                PeriodCalculator.epochToLocalDate(it.transaction.timestampMillis) == date
            }
            Triple(
                date,
                items.filter { it.transaction.type == "EXPENSE" }.sumOf { it.transaction.amount },
                items.filter { it.transaction.type == "INCOME" }.sumOf { it.transaction.amount }
            )
        }
    }
    val maxDay = max(last7Days.maxOfOrNull { max(it.second, it.third) } ?: 1L, 1L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.weekly_report)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                last7Days.forEach { (date, expense, income) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dayFormatter.format(date), style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = CurrencyFormatter.formatSignedNet(income - expense, preferences.currency),
                                style = MonoAmountStyle,
                                color = if (income >= expense) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            val ratio = (expense.toFloat() / maxDay.toFloat()).coerceIn(0f, 1f)
                            if (ratio > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceAtLeast(0.04f))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
private fun ReportMiniTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MonoAmountStyle,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun ModePillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun ReportDrillDownCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun periodLabelRes(period: ReportPeriod): Int = when (period) {
    ReportPeriod.TODAY -> R.string.period_today
    ReportPeriod.THIS_WEEK -> R.string.period_week
    ReportPeriod.THIS_MONTH -> R.string.period_month
    ReportPeriod.LAST_MONTH -> R.string.period_last_month
}
