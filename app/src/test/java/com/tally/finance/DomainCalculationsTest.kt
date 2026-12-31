package com.tally.finance

import com.tally.finance.domain.AppLanguage
import com.tally.finance.domain.CategoryColorToken
import com.tally.finance.domain.CurrencyFormatter
import com.tally.finance.domain.CurrencyOption
import com.tally.finance.domain.PeriodCalculator
import com.tally.finance.domain.ReportPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DomainCalculationsTest {

    @Test
    fun formatIdrExpenseAndIncome() {
        assertEquals("-Rp24.000", CurrencyFormatter.format(24_000L, CurrencyOption.IDR, isExpense = true))
        assertEquals("+Rp100.000", CurrencyFormatter.format(100_000L, CurrencyOption.IDR, showSign = true))
        assertEquals("Rp1.250.000", CurrencyFormatter.format(1_250_000L, CurrencyOption.IDR))
    }

    @Test
    fun formatSignedNetAndParseDigits() {
        assertEquals("+Rp2.450.000", CurrencyFormatter.formatSignedNet(2_450_000L, CurrencyOption.IDR))
        assertEquals("-Rp185.000", CurrencyFormatter.formatSignedNet(-185_000L, CurrencyOption.IDR))
        assertEquals(45_000L, CurrencyFormatter.parseDigits("Rp 45.000"))
        assertEquals(0L, CurrencyFormatter.parseDigits(""))
    }

    @Test
    fun formatSavingsRateBilingual() {
        assertEquals("+32,7%", CurrencyFormatter.formatSavingsRate(7_500_000L, 5_050_000L, AppLanguage.INDONESIAN))
        assertEquals("+32.7%", CurrencyFormatter.formatSavingsRate(7_500_000L, 5_050_000L, AppLanguage.ENGLISH))
        assertEquals("0%", CurrencyFormatter.formatSavingsRate(0L, 100_000L, AppLanguage.ENGLISH))
    }

    @Test
    fun periodRangeRespectsCycleStartDay() {
        val today = LocalDate.of(2026, 12, 31)
        val defaultMonth = PeriodCalculator.rangeFor(ReportPeriod.THIS_MONTH, 1, today, ZoneId.of("UTC"))
        assertEquals(LocalDate.of(2026, 12, 1), defaultMonth.startDate)
        assertEquals(LocalDate.of(2026, 12, 31), defaultMonth.endDateInclusive)

        val customCycle = PeriodCalculator.rangeFor(ReportPeriod.THIS_MONTH, 25, LocalDate.of(2026, 12, 10), ZoneId.of("UTC"))
        assertEquals(LocalDate.of(2026, 11, 25), customCycle.startDate)
        assertEquals(LocalDate.of(2026, 12, 24), customCycle.endDateInclusive)
    }

    @Test
    fun categoryBreakdownSortsDescendingAndComputesPercent() {
        val meta = listOf(
            Triple(1L, "Makan", "restaurant" to CategoryColorToken.SECONDARY),
            Triple(2L, "Tempat Tinggal", "home_work" to CategoryColorToken.PRIMARY)
        )
        val totals = mapOf(1L to 250_000L, 2L to 750_000L)
        val result = PeriodCalculator.buildCategoryBreakdown(meta, totals)
        assertEquals(2, result.size)
        assertEquals("Tempat Tinggal", result[0].categoryName)
        assertEquals(75, result[0].percentage)
        assertTrue(result[0].totalAmount > result[1].totalAmount)
    }
}
