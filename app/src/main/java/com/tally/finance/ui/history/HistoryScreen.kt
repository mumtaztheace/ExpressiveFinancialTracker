package com.tally.finance.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tally.finance.R
import com.tally.finance.data.local.TransactionWithDetails
import com.tally.finance.domain.CurrencyFormatter
import com.tally.finance.domain.CurrencyOption
import com.tally.finance.domain.HistoryMode
import com.tally.finance.domain.PeriodCalculator
import com.tally.finance.ui.components.EmptyStateCard
import com.tally.finance.ui.components.TallySubPageTopBar
import com.tally.finance.ui.components.TransactionRowItem
import com.tally.finance.ui.theme.MonoAmountStyle
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class TypeFilter { ALL, EXPENSE, INCOME }

@Composable
fun HistoryScreen(
    mode: HistoryMode,
    transactions: List<TransactionWithDetails>,
    currency: CurrencyOption,
    locale: Locale,
    onBack: () -> Unit,
    onTransactionClick: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf(TypeFilter.ALL) }

    val filtered = remember(transactions, searchQuery, typeFilter) {
        transactions.filter { item ->
            val matchesType = when (typeFilter) {
                TypeFilter.ALL -> true
                TypeFilter.EXPENSE -> item.transaction.type == "EXPENSE"
                TypeFilter.INCOME -> item.transaction.type == "INCOME"
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.transaction.note.contains(q, ignoreCase = true) ||
                item.category.name.contains(q, ignoreCase = true) ||
                item.wallet.name.contains(q, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    val groupedByDay = remember(filtered) {
        filtered.groupBy { PeriodCalculator.epochToLocalDate(it.transaction.timestampMillis) }
            .toSortedMap(compareByDescending { it })
    }
    val dateHeaderFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", locale)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TallySubPageTopBar(
            title = stringResource(
                if (mode == HistoryMode.BY_DAY) R.string.all_by_day else R.string.all_transactions
            ),
            onBackClick = onBack
        )

        // Search & Filter Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = stringResource(R.string.close)
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill(
                    label = stringResource(R.string.all),
                    selected = typeFilter == TypeFilter.ALL,
                    onClick = { typeFilter = TypeFilter.ALL }
                )
                FilterPill(
                    label = stringResource(R.string.expense),
                    selected = typeFilter == TypeFilter.EXPENSE,
                    onClick = { typeFilter = TypeFilter.EXPENSE }
                )
                FilterPill(
                    label = stringResource(R.string.income),
                    selected = typeFilter == TypeFilter.INCOME,
                    onClick = { typeFilter = TypeFilter.INCOME }
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                title = stringResource(R.string.no_transactions_found),
                subtitle = stringResource(R.string.no_transactions_found_sub),
                modifier = Modifier.padding(16.dp)
            )
        } else if (mode == HistoryMode.BY_DAY) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                groupedByDay.forEach { (date, dayItems) ->
                    item(key = date.toString()) {
                        val dayExpense = dayItems.filter { it.transaction.type == "EXPENSE" }
                            .sumOf { it.transaction.amount }
                        val dayIncome = dayItems.filter { it.transaction.type == "INCOME" }
                            .sumOf { it.transaction.amount }
                        val dayNet = dayIncome - dayExpense

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dateHeaderFormatter.format(date),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = CurrencyFormatter.formatSignedNet(dayNet, currency),
                                    style = MonoAmountStyle,
                                    color = if (dayNet >= 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                            dayItems.forEach { txItem ->
                                TransactionRowItem(
                                    item = txItem,
                                    currency = currency,
                                    locale = locale,
                                    onClick = { onTransactionClick(txItem.transaction.id) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .padding(8.dp)
                    ) {
                        filtered.forEach { txItem ->
                            TransactionRowItem(
                                item = txItem,
                                currency = currency,
                                locale = locale,
                                showDate = true,
                                onClick = { onTransactionClick(txItem.transaction.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
