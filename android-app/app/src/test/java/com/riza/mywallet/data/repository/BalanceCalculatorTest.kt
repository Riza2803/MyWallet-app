package com.riza.mywallet.data.repository

import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

    private fun sampleTx(
        type: TransactionType,
        amount: Long,
        adminFee: Long = 0L,
        walletId: String = "wal_cash",
        destId: String? = null,
    ) = TransactionEntity(
        id = "tx_1",
        type = type,
        amount = amount,
        adminFee = adminFee,
        walletId = walletId,
        destinationWalletId = destId,
        categoryId = if (type == TransactionType.TRANSFER) null else "cat_food",
        scope = FinanceScope.PERSONAL,
        source = TransactionSource.MANUAL,
        status = ConfirmationStatus.CONFIRMED,
        note = "test",
        occurredAt = 1_700_000_000_000L,
        createdAt = 1_700_000_000_000L,
    )

    @Test
    fun `expense reduces source wallet balance and reverts cleanly`() {
        val tx = sampleTx(TransactionType.EXPENSE, 15_000L)
        assertEquals(listOf(BalanceDelta("wal_cash", -15_000L)), BalanceCalculator.applyDeltas(tx))
        assertEquals(listOf(BalanceDelta("wal_cash", 15_000L)), BalanceCalculator.revertDeltas(tx))
    }

    @Test
    fun `income increases source wallet balance and reverts cleanly`() {
        val tx = sampleTx(TransactionType.INCOME, 250_000L)
        assertEquals(listOf(BalanceDelta("wal_cash", 250_000L)), BalanceCalculator.applyDeltas(tx))
        assertEquals(listOf(BalanceDelta("wal_cash", -250_000L)), BalanceCalculator.revertDeltas(tx))
    }

    @Test
    fun `transfer moves balance from source with admin fee to destination`() {
        val tx = sampleTx(
            type = TransactionType.TRANSFER,
            amount = 100_000L,
            adminFee = 2_500L,
            walletId = "wal_jago",
            destId = "wal_dana",
        )
        assertEquals(
            listOf(
                BalanceDelta("wal_jago", -102_500L),
                BalanceDelta("wal_dana", 100_000L),
            ),
            BalanceCalculator.applyDeltas(tx),
        )
        assertEquals(
            listOf(
                BalanceDelta("wal_jago", 102_500L),
                BalanceDelta("wal_dana", -100_000L),
            ),
            BalanceCalculator.revertDeltas(tx),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate rejects zero or negative amount`() {
        BalanceCalculator.validateTransactionInput(
            type = TransactionType.EXPENSE,
            amount = 0L,
            adminFee = 0L,
            walletId = "wal_cash",
            destinationWalletId = null,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate rejects transfer to same wallet`() {
        BalanceCalculator.validateTransactionInput(
            type = TransactionType.TRANSFER,
            amount = 50_000L,
            adminFee = 0L,
            walletId = "wal_cash",
            destinationWalletId = "wal_cash",
        )
    }
}
