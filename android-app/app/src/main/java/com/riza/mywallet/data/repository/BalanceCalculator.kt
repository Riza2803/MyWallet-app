package com.riza.mywallet.data.repository

import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.model.TransactionType

data class BalanceDelta(
    val walletId: String,
    val delta: Long,
)

object BalanceCalculator {

    fun validateTransactionInput(
        type: TransactionType,
        amount: Long,
        adminFee: Long,
        walletId: String,
        destinationWalletId: String?,
    ) {
        require(amount > 0L) { "Nominal transaksi harus lebih besar dari 0" }
        require(adminFee >= 0L) { "Biaya admin tidak boleh negatif" }
        if (type == TransactionType.TRANSFER) {
            require(!destinationWalletId.isNullOrBlank()) {
                "Wallet tujuan wajib dipilih untuk transfer internal"
            }
            require(destinationWalletId != walletId) {
                "Wallet asal dan tujuan tidak boleh sama"
            }
        }
    }

    fun applyDeltas(tx: TransactionEntity): List<BalanceDelta> {
        return when (tx.type) {
            TransactionType.INCOME -> listOf(BalanceDelta(tx.walletId, tx.amount))
            TransactionType.EXPENSE -> listOf(BalanceDelta(tx.walletId, -tx.amount))
            TransactionType.TRANSFER -> {
                val destId = requireNotNull(tx.destinationWalletId) {
                    "Transfer membutuhkan destinationWalletId"
                }
                listOf(
                    BalanceDelta(tx.walletId, -(tx.amount + tx.adminFee)),
                    BalanceDelta(destId, tx.amount),
                )
            }
        }
    }

    fun revertDeltas(tx: TransactionEntity): List<BalanceDelta> {
        return applyDeltas(tx).map { it.copy(delta = -it.delta) }
    }
}
