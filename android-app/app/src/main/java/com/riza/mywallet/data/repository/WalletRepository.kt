package com.riza.mywallet.data.repository

import androidx.room.withTransaction
import com.riza.mywallet.data.local.MyWalletDatabase
import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType
import java.util.UUID
import kotlinx.coroutines.flow.Flow

class WalletRepository(private val db: MyWalletDatabase) {

    private val walletDao = db.walletDao()
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()

    fun observeWallets(): Flow<List<WalletEntity>> = walletDao.observeActiveWallets()

    fun observeTotalBalance(scope: FinanceScope): Flow<Long> =
        walletDao.observeTotalBalanceByScope(scope)

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAllActive()

    fun observeTransactions(): Flow<List<TransactionEntity>> = transactionDao.observeAll()

    suspend fun createWallet(
        name: String,
        type: WalletType,
        scope: FinanceScope,
        initialBalance: Long,
        colorHex: String,
        iconKey: String,
    ): WalletEntity {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Nama wallet tidak boleh kosong" }
        val wallet = WalletEntity(
            id = "wal_${UUID.randomUUID()}",
            name = trimmed,
            type = type,
            scope = scope,
            balance = initialBalance,
            colorHex = colorHex,
            iconKey = iconKey,
            createdAt = System.currentTimeMillis(),
        )
        walletDao.insert(wallet)
        return wallet
    }

    suspend fun updateWallet(wallet: WalletEntity) {
        val trimmed = wallet.name.trim()
        require(trimmed.isNotEmpty()) { "Nama wallet tidak boleh kosong" }
        walletDao.update(wallet.copy(name = trimmed))
    }

    suspend fun reassignScope(oldScope: FinanceScope, newScope: FinanceScope) {
        walletDao.reassignScope(oldScope, newScope)
        transactionDao.reassignScope(oldScope, newScope)
    }

    suspend fun reassignWalletType(oldType: WalletType, newType: WalletType) {
        walletDao.reassignType(oldType, newType)
    }

    suspend fun createCategory(
        name: String,
        type: TransactionType,
        iconKey: String,
        colorHex: String,
        bgColorHex: String,
    ): CategoryEntity {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Nama kategori tidak boleh kosong" }
        val category = CategoryEntity(
            id = "cat_${UUID.randomUUID()}",
            name = trimmed,
            type = type,
            iconKey = iconKey,
            colorHex = colorHex,
            bgColorHex = bgColorHex,
            isDefault = false,
        )
        categoryDao.insert(category)
        return category
    }

    suspend fun archiveOrDeleteWallet(walletId: String) {
        if (transactionDao.countByWallet(walletId) > 0) {
            walletDao.archive(walletId)
        } else {
            walletDao.deleteById(walletId)
        }
    }

    suspend fun archiveOrDeleteCategory(categoryId: String) {
        if (transactionDao.countByCategory(categoryId) > 0) {
            categoryDao.archive(categoryId)
        } else {
            categoryDao.deleteById(categoryId)
        }
    }

    suspend fun recordTransaction(
        type: TransactionType,
        amount: Long,
        walletId: String,
        destinationWalletId: String? = null,
        adminFee: Long = 0L,
        categoryId: String? = null,
        source: TransactionSource = TransactionSource.MANUAL,
        status: ConfirmationStatus = ConfirmationStatus.CONFIRMED,
        note: String = "",
        occurredAt: Long = System.currentTimeMillis(),
    ): TransactionEntity {
        BalanceCalculator.validateTransactionInput(type, amount, adminFee, walletId, destinationWalletId)

        val now = System.currentTimeMillis()
        val tx = db.withTransaction {
            val sourceWallet = requireNotNull(walletDao.getById(walletId)) {
                "Wallet sumber tidak ditemukan"
            }
            if (type == TransactionType.TRANSFER) {
                requireNotNull(walletDao.getById(destinationWalletId!!)) {
                    "Wallet tujuan tidak ditemukan"
                }
            }
            val entity = TransactionEntity(
                id = "tx_${UUID.randomUUID()}",
                type = type,
                amount = amount,
                adminFee = if (type == TransactionType.TRANSFER) adminFee else 0L,
                walletId = walletId,
                destinationWalletId = if (type == TransactionType.TRANSFER) destinationWalletId else null,
                categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
                scope = sourceWallet.scope,
                source = source,
                status = status,
                note = note.trim(),
                occurredAt = occurredAt,
                createdAt = now,
            )
            transactionDao.insert(entity)
            if (status == ConfirmationStatus.CONFIRMED) {
                BalanceCalculator.applyDeltas(entity).forEach { (id, delta) ->
                    walletDao.adjustBalance(id, delta)
                }
            }
            entity
        }
        return tx
    }

    suspend fun confirmAndUpdateTransaction(updated: TransactionEntity) {
        BalanceCalculator.validateTransactionInput(
            updated.type,
            updated.amount,
            updated.adminFee,
            updated.walletId,
            updated.destinationWalletId,
        )
        db.withTransaction {
            val existing = requireNotNull(transactionDao.getById(updated.id)) {
                "Transaksi tidak ditemukan"
            }
            if (existing.status == ConfirmationStatus.CONFIRMED) {
                BalanceCalculator.revertDeltas(existing).forEach { (id, delta) ->
                    walletDao.adjustBalance(id, delta)
                }
            }
            val confirmed = updated.copy(status = ConfirmationStatus.CONFIRMED)
            transactionDao.update(confirmed)
            BalanceCalculator.applyDeltas(confirmed).forEach { (id, delta) ->
                walletDao.adjustBalance(id, delta)
            }
        }
    }

    suspend fun updateTransaction(updated: TransactionEntity) {
        confirmAndUpdateTransaction(updated)
    }

    suspend fun deleteTransaction(transactionId: String) {
        db.withTransaction {
            val existing = transactionDao.getById(transactionId) ?: return@withTransaction
            if (existing.status == ConfirmationStatus.CONFIRMED) {
                BalanceCalculator.revertDeltas(existing).forEach { (id, delta) ->
                    walletDao.adjustBalance(id, delta)
                }
            }
            transactionDao.deleteById(transactionId)
        }
    }
}
