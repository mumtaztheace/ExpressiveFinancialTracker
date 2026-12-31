package com.tally.finance.ui.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DirectionsSubway
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tally.finance.R
import com.tally.finance.data.local.TransactionWithDetails
import com.tally.finance.domain.CurrencyFormatter
import com.tally.finance.domain.OverviewViewMode
import com.tally.finance.domain.TransactionType
import com.tally.finance.domain.UserPreferences
import com.tally.finance.ui.components.EmptyStateCard
import com.tally.finance.ui.components.TallyBrandTopBar
import com.tally.finance.ui.components.TransactionRowItem
import com.tally.finance.ui.theme.MonoAmountStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class QuickPreset(
    val labelRes: Int,
    val icon: ImageVector,
    val iconTint: Color,
    val type: TransactionType,
    val categoryHint: String
)

@Composable
fun OverviewScreen(
    todayTransactions: List<TransactionWithDetails>,
    monthTransactionCount: Int,
    preferences: UserPreferences,
    locale: Locale,
    onAddClick: () -> Unit,
    onPresetClick: (TransactionType, String) -> Unit,
    onTransactionClick: (Long) -> Unit,
    onToggleViewMode: (OverviewViewMode) -> Unit,
    onShowAllByDay: () -> Unit,
    onShowAllFlat: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val todayExpense = todayTransactions.filter { it.transaction.type == "EXPENSE" }.sumOf { it.transaction.amount }
    val todayIncome = todayTransactions.filter { it.transaction.type == "INCOME" }.sumOf { it.transaction.amount }
    val dailyNet = todayIncome - todayExpense
    val shortDate = DateTimeFormatter.ofPattern("d MMM", locale).format(LocalDate.now())

    val presets = listOf(
        QuickPreset(R.string.preset_coffee, Icons.Outlined.LocalCafe, MaterialTheme.colorScheme.secondary, TransactionType.EXPENSE, "Kopi"),
        QuickPreset(R.string.preset_food, Icons.Outlined.Restaurant, MaterialTheme.colorScheme.primary, TransactionType.EXPENSE, "Makan"),
        QuickPreset(R.string.preset_transport, Icons.Outlined.DirectionsSubway, MaterialTheme.colorScheme.tertiary, TransactionType.EXPENSE, "Transportasi"),
        QuickPreset(R.string.preset_income, Icons.Outlined.Payments, MaterialTheme.colorScheme.primary, TransactionType.INCOME, "Gaji")
    )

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

        // Hero Daily Summary Card
        item {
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
                    Column {
                        Text(
                            text = stringResource(R.string.today_title, shortDate),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.daily_net),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.entries_count, todayTransactions.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Text(
                    text = CurrencyFormatter.formatSignedNet(dailyNet, preferences.currency),
                    style = MaterialTheme.typography.displayMedium,
                    color = when {
                        dailyNet > 0 -> MaterialTheme.colorScheme.primary
                        dailyNet < 0 -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMiniTile(
                        label = stringResource(R.string.expense),
                        value = CurrencyFormatter.format(todayExpense, preferences.currency),
                        valueColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniTile(
                        label = stringResource(R.string.income),
                        value = CurrencyFormatter.format(todayIncome, preferences.currency),
                        valueColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onAddClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.add),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        // Quick Log Presets
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.quick_log),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.tap_to_fill),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { onPresetClick(preset.type, preset.categoryHint) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = preset.icon,
                                contentDescription = null,
                                tint = preset.iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(preset.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Today's Activity Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.today_activity),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ViewToggleIcon(
                        icon = Icons.Outlined.GridView,
                        contentDescription = stringResource(R.string.card_view),
                        selected = preferences.overviewViewMode == OverviewViewMode.CARD,
                        onClick = { onToggleViewMode(OverviewViewMode.CARD) }
                    )
                    ViewToggleIcon(
                        icon = Icons.Outlined.ViewList,
                        contentDescription = stringResource(R.string.list_view),
                        selected = preferences.overviewViewMode == OverviewViewMode.LIST,
                        onClick = { onToggleViewMode(OverviewViewMode.LIST) }
                    )
                }
            }
        }

        item {
            if (todayTransactions.isEmpty()) {
                EmptyStateCard(
                    title = stringResource(R.string.no_entries_today),
                    subtitle = stringResource(R.string.no_entries_today_sub),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    todayTransactions.forEach { item ->
                        TransactionRowItem(
                            item = item,
                            currency = preferences.currency,
                            locale = locale,
                            compact = preferences.overviewViewMode == OverviewViewMode.LIST,
                            onClick = { onTransactionClick(item.transaction.id) }
                        )
                    }
                }
            }
        }

        // Drill-down Navigation Links
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrillDownCard(
                    icon = Icons.Outlined.CalendarMonth,
                    iconContainer = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    title = stringResource(R.string.show_all),
                    subtitle = stringResource(R.string.summary_by_day),
                    onClick = onShowAllByDay
                )
                DrillDownCard(
                    icon = Icons.Outlined.ReceiptLong,
                    iconContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    title = stringResource(R.string.show_all_per_tx),
                    subtitle = stringResource(R.string.entries_this_month, monthTransactionCount),
                    onClick = onShowAllFlat
                )
            }
        }
    }
}

@Composable
private fun SummaryMiniTile(
    label: String,
    value: String,
    valueColor: Color,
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
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ViewToggleIcon(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DrillDownCard(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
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
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
