package com.riza.mywallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.NotificationDedupEntity
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets WHERE is_archived = 0 ORDER BY created_at ASC")
    fun observeActiveWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(wallet: WalletEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(wallets: List<WalletEntity>)

    @Update
    suspend fun update(wallet: WalletEntity)

    @Query("UPDATE wallets SET balance = balance + :delta WHERE id = :walletId")
    suspend fun adjustBalance(walletId: String, delta: Long)

    @Query("UPDATE wallets SET is_archived = 1 WHERE id = :walletId")
    suspend fun archive(walletId: String)

    @Query("DELETE FROM wallets WHERE id = :walletId")
    suspend fun deleteById(walletId: String)

    @Query("SELECT COALESCE(SUM(balance), 0) FROM wallets WHERE is_archived = 0 AND scope = :scope")
    fun observeTotalBalanceByScope(scope: FinanceScope): Flow<Long>

    @Query("UPDATE wallets SET scope = :newScope WHERE scope = :oldScope")
    suspend fun reassignScope(oldScope: FinanceScope, newScope: FinanceScope)

    @Query("UPDATE wallets SET type = :newType WHERE type = :oldType")
    suspend fun reassignType(oldType: WalletType, newType: WalletType)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE is_archived = 0 AND type = :type ORDER BY is_default DESC, name ASC")
    fun observeByType(type: TransactionType): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE is_archived = 0 ORDER BY name ASC")
    fun observeAllActive(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity)

    @Query("UPDATE categories SET is_archived = 1 WHERE id = :categoryId")
    suspend fun archive(categoryId: String)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: String)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY occurred_at DESC, created_at DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE wallet_id = :walletId OR destination_wallet_id = :walletId")
    suspend fun countByWallet(walletId: String): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE category_id = :categoryId")
    suspend fun countByCategory(categoryId: String): Int

    @Query("UPDATE transactions SET scope = :newScope WHERE scope = :oldScope")
    suspend fun reassignScope(oldScope: FinanceScope, newScope: FinanceScope)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NotificationDedupDao {
    @Query("SELECT * FROM notification_dedup WHERE dedup_key = :key LIMIT 1")
    suspend fun findByKey(key: String): NotificationDedupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: NotificationDedupEntity)

    @Query("DELETE FROM notification_dedup WHERE detected_at < :olderThanMillis")
    suspend fun purgeOlderThan(olderThanMillis: Long)
}
