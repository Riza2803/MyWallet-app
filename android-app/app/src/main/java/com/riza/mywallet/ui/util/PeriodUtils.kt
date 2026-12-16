package com.riza.mywallet.ui.util

import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionType
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class PeriodMode(val label: String) {
    DAY("Hari"),
    WEEK("Minggu"),
    MONTH("Bulan"),
    YEAR("Tahun"),
}

data class PeriodRange(
    val startMillis: Long,
    val endExclusiveMillis: Long,
)

data class PeriodSummary(
    val income: Long,
    val expense: Long,
    val filteredTransactions: List<TransactionEntity>,
)

object PeriodUtils {
    private val indoLocale: Locale = Locale.forLanguageTag("id-ID")
    private val dayFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", indoLocale)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", indoLocale)
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", indoLocale)
    private val txTimeFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", indoLocale)

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getCurrencyInstance(indoLocale).apply {
            maximumFractionDigits = 0
        }
        return nf.format(amount)
    }

    fun formatTxDateTime(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zone).format(txTimeFormatter)
    }

    fun dateRangeFor(
        mode: PeriodMode,
        anchor: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): PeriodRange {
        val (start, endExclusive) = when (mode) {
            PeriodMode.DAY -> anchor to anchor.plusDays(1)
            PeriodMode.WEEK -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                monday to monday.plusWeeks(1)
            }
            PeriodMode.MONTH -> {
                val first = anchor.withDayOfMonth(1)
                first to first.plusMonths(1)
            }
            PeriodMode.YEAR -> {
                val jan1 = anchor.withDayOfYear(1)
                jan1 to jan1.plusYears(1)
            }
        }
        return PeriodRange(
            startMillis = start.atStartOfDay(zone).toInstant().toEpochMilli(),
            endExclusiveMillis = endExclusive.atStartOfDay(zone).toInstant().toEpochMilli(),
        )
    }

    fun shiftAnchor(mode: PeriodMode, anchor: LocalDate, delta: Long): LocalDate {
        return when (mode) {
            PeriodMode.DAY -> anchor.plusDays(delta)
            PeriodMode.WEEK -> anchor.plusWeeks(delta)
            PeriodMode.MONTH -> anchor.plusMonths(delta)
            PeriodMode.YEAR -> anchor.plusYears(delta)
        }
    }

    fun formatPeriodLabel(mode: PeriodMode, anchor: LocalDate): String {
        return when (mode) {
            PeriodMode.DAY -> anchor.format(dayFormatter)
            PeriodMode.WEEK -> {
                val mon = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val sun = mon.plusDays(6)
                "${mon.format(shortDateFormatter)} - ${sun.format(shortDateFormatter)} ${sun.year}"
            }
            PeriodMode.MONTH -> anchor.format(monthYearFormatter)
            PeriodMode.YEAR -> "Tahun ${anchor.year}"
        }
    }

    fun computeSummary(
        transactions: List<TransactionEntity>,
        range: PeriodRange,
        scopeFilter: FinanceScope?,
        walletIdFilter: String? = null,
        categoryIdFilter: String? = null,
    ): PeriodSummary {
        val filtered = transactions.filter { tx ->
            val inRange = tx.occurredAt >= range.startMillis && tx.occurredAt < range.endExclusiveMillis
            val matchScope = scopeFilter == null || tx.scope == scopeFilter
            val matchWallet = walletIdFilter == null ||
                tx.walletId == walletIdFilter ||
                tx.destinationWalletId == walletIdFilter
            val matchCategory = categoryIdFilter == null || tx.categoryId == categoryIdFilter
            inRange && matchScope && matchWallet && matchCategory
        }
        var income = 0L
        var expense = 0L
        for (tx in filtered) {
            when (tx.type) {
                TransactionType.INCOME -> income += tx.amount
                TransactionType.EXPENSE -> expense += tx.amount
                TransactionType.TRANSFER -> Unit // Transfer internal tidak dihitung pemasukan/pengeluaran
            }
        }
        return PeriodSummary(income = income, expense = expense, filteredTransactions = filtered)
    }
}
