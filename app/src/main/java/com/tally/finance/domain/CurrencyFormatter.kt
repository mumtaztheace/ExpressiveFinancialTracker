package com.tally.finance.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {

    /**
     * Amounts are stored as Long integer values:
     * - For zero-decimal currencies (IDR): exact whole rupiah (e.g., 45000 -> Rp45.000).
     * - For decimal currencies (USD/EUR/SGD): minor units or whole units formatted cleanly.
     *   To keep currency switching lossless in offline Phase 1, we format the raw stored Long
     *   as whole units when IDR, and with `.00` (or two decimals) when a decimal currency is selected.
     */
    fun format(
        amount: Long,
        currency: CurrencyOption = CurrencyOption.IDR,
        showSign: Boolean = false,
        isExpense: Boolean = false
    ): String {
        val absValue = abs(amount)
        val symbols = if (currency == CurrencyOption.IDR) {
            DecimalFormatSymbols(Locale("in", "ID")).apply {
                groupingSeparator = '.'
                decimalSeparator = ','
            }
        } else {
            DecimalFormatSymbols(Locale.US).apply {
                groupingSeparator = ','
                decimalSeparator = '.'
            }
        }
        val pattern = if (currency.usesDecimals) "#,##0.00" else "#,##0"
        val number = DecimalFormat(pattern, symbols).format(absValue)

        val prefix = when {
            isExpense && amount > 0 -> "-"
            amount < 0 -> "-"
            showSign && amount > 0 -> "+"
            else -> ""
        }
        return "$prefix${currency.symbol}$number"
    }

    fun formatSignedNet(net: Long, currency: CurrencyOption): String {
        return when {
            net > 0 -> "+${format(net, currency)}"
            net < 0 -> "-${format(abs(net), currency)}"
            else -> format(0, currency)
        }
    }

    fun formatPlainInput(amount: Long, currency: CurrencyOption = CurrencyOption.IDR): String {
        if (amount <= 0L) return ""
        val symbols = if (currency == CurrencyOption.IDR) {
            DecimalFormatSymbols(Locale("in", "ID")).apply { groupingSeparator = '.' }
        } else {
            DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
        }
        return DecimalFormat("#,##0", symbols).format(amount)
    }

    fun parseDigits(input: String): Long {
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return 0L
        return digits.take(15).toLongOrNull() ?: 0L
    }

    fun formatSavingsRate(income: Long, expense: Long, language: AppLanguage): String {
        if (income <= 0L) return "0%"
        val rate = ((income - expense).toDouble() / income.toDouble()) * 100.0
        val sign = if (rate >= 0) "+" else ""
        val formatted = if (language == AppLanguage.INDONESIAN) {
            String.format(Locale("in", "ID"), "%.1f", rate)
        } else {
            String.format(Locale.US, "%.1f", rate)
        }
        return "$sign$formatted%"
    }
}
