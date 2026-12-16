package com.riza.mywallet.ui.util

import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodUtilsTest {

    private val wib: ZoneId = ZoneId.of("Asia/Jakarta")

    private fun txAt(
        id: String,
        type: TransactionType,
        amount: Long,
        scope: FinanceScope,
        walletId: String,
        categoryId: String?,
        date: LocalDate,
        hour: Int,
    ): TransactionEntity {
        val millis = date.atTime(hour, 15).atZone(wib).toInstant().toEpochMilli()
        return TransactionEntity(
            id = id,
            type = type,
            amount = amount,
            walletId = walletId,
            destinationWalletId = if (type == TransactionType.TRANSFER) "wal_dest" else null,
            categoryId = categoryId,
            scope = scope,
            source = TransactionSource.MANUAL,
            status = ConfirmationStatus.CONFIRMED,
            note = "",
            occurredAt = millis,
            createdAt = millis,
        )
    }

    @Test
    fun `early morning WIB transaction stays on local date`() {
        val dec16 = LocalDate.of(2026, 12, 16)
        val range = PeriodUtils.dateRangeFor(PeriodMode.DAY, dec16, wib)
        // 01:15 WIB on Dec 16 is still Dec 15 in UTC; local range must include it on Dec 16
        val earlyMorning = txAt("t1", TransactionType.EXPENSE, 15_000L, FinanceScope.PERSONAL, "wal_cash", "cat_food", dec16, 1)
        val summary = PeriodUtils.computeSummary(listOf(earlyMorning), range, scopeFilter = null)
        assertEquals(1, summary.filteredTransactions.size)
        assertEquals(15_000L, summary.expense)
    }

    @Test
    fun `computeSummary excludes internal transfer from income and expense`() {
        val dec16 = LocalDate.of(2026, 12, 16)
        val range = PeriodUtils.dateRangeFor(PeriodMode.MONTH, dec16, wib)
        val list = listOf(
            txAt("t1", TransactionType.INCOME, 500_000L, FinanceScope.PERSONAL, "wal_jago", "cat_salary", dec16, 9),
            txAt("t2", TransactionType.EXPENSE, 50_000L, FinanceScope.PERSONAL, "wal_jago", "cat_food", dec16, 12),
            txAt("t3", TransactionType.TRANSFER, 200_000L, FinanceScope.PERSONAL, "wal_jago", null, dec16, 14),
            txAt("t4", TransactionType.EXPENSE, 100_000L, FinanceScope.RZ_GROUP, "wal_rz", "cat_biz_ops", dec16, 15),
        )
        val allSummary = PeriodUtils.computeSummary(list, range, scopeFilter = null)
        assertEquals(500_000L, allSummary.income)
        assertEquals(150_000L, allSummary.expense)
        assertEquals(4, allSummary.filteredTransactions.size)

        val bizSummary = PeriodUtils.computeSummary(list, range, scopeFilter = FinanceScope.RZ_GROUP)
        assertEquals(0L, bizSummary.income)
        assertEquals(100_000L, bizSummary.expense)
        assertEquals(1, bizSummary.filteredTransactions.size)
    }

    @Test
    fun `shiftAnchor handles month end without skipping`() {
        val jan31 = LocalDate.of(2026, 1, 31)
        assertEquals(LocalDate.of(2026, 2, 28), PeriodUtils.shiftAnchor(PeriodMode.MONTH, jan31, 1))
    }
}
