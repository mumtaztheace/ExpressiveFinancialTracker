package com.tally.finance.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class DateRangeMillis(
    val startMillis: Long,
    val endMillisExclusive: Long,
    val startDate: LocalDate,
    val endDateInclusive: LocalDate
)

object PeriodCalculator {

    fun rangeFor(
        period: ReportPeriod,
        cycleStartDay: Int = 1,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DateRangeMillis {
        val clampedStartDay = cycleStartDay.coerceIn(1, 28)
        val (startDate, endInclusive) = when (period) {
            ReportPeriod.TODAY -> today to today
            ReportPeriod.THIS_WEEK -> {
                val start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                start to start.plusDays(6)
            }
            ReportPeriod.THIS_MONTH -> {
                if (clampedStartDay == 1) {
                    val start = today.withDayOfMonth(1)
                    start to start.plusMonths(1).minusDays(1)
                } else {
                    val start = if (today.dayOfMonth >= clampedStartDay) {
                        today.withDayOfMonth(clampedStartDay)
                    } else {
                        today.minusMonths(1).withDayOfMonth(clampedStartDay)
                    }
                    start to start.plusMonths(1).minusDays(1)
                }
            }
            ReportPeriod.LAST_MONTH -> {
                val currentMonthRange = rangeFor(ReportPeriod.THIS_MONTH, clampedStartDay, today, zoneId)
                val start = currentMonthRange.startDate.minusMonths(1)
                start to currentMonthRange.startDate.minusDays(1)
            }
        }
        return DateRangeMillis(
            startMillis = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli(),
            endMillisExclusive = endInclusive.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli(),
            startDate = startDate,
            endDateInclusive = endInclusive
        )
    }

    fun todayRange(
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DateRangeMillis = rangeFor(ReportPeriod.TODAY, 1, today, zoneId)

    fun epochToLocalDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
    }

    fun localDateToEpochMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun buildCategoryBreakdown(
        amountsByCategory: List<Triple<Long, String, Pair<String, CategoryColorToken>>>,
        totalsByCategory: Map<Long, Long>
    ): List<CategoryBreakdown> {
        val grandTotal = totalsByCategory.values.sum()
        if (grandTotal <= 0L) return emptyList()
        return amountsByCategory
            .mapNotNull { (id, name, iconAndColor) ->
                val total = totalsByCategory[id] ?: 0L
                if (total <= 0L) null
                else CategoryBreakdown(
                    categoryId = id,
                    categoryName = name,
                    iconKey = iconAndColor.first,
                    colorToken = iconAndColor.second,
                    totalAmount = total,
                    percentage = ((total.toDouble() / grandTotal.toDouble()) * 100.0).toInt().coerceIn(1, 100)
                )
            }
            .sortedByDescending { it.totalAmount }
    }
}
