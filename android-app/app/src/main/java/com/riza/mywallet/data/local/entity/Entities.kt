package com.riza.mywallet.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: WalletType,
    val scope: FinanceScope,
    val balance: Long,
    @ColumnInfo(name = "color_hex") val colorHex: String,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: TransactionType,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "color_hex") val colorHex: String,
    @ColumnInfo(name = "bg_color_hex") val bgColorHex: String,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["destination_wallet_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("wallet_id"),
        Index("destination_wallet_id"),
        Index("category_id"),
        Index("occurred_at"),
        Index("scope"),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: TransactionType,
    val amount: Long,
    @ColumnInfo(name = "admin_fee") val adminFee: Long = 0,
    @ColumnInfo(name = "wallet_id") val walletId: String,
    @ColumnInfo(name = "destination_wallet_id") val destinationWalletId: String? = null,
    @ColumnInfo(name = "category_id") val categoryId: String? = null,
    val scope: FinanceScope,
    val source: TransactionSource,
    val status: ConfirmationStatus,
    val note: String,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "notification_dedup",
    indices = [Index("detected_at")],
)
data class NotificationDedupEntity(
    @PrimaryKey @ColumnInfo(name = "dedup_key") val dedupKey: String,
    @ColumnInfo(name = "package_name") val packageName: String,
    val amount: Long,
    @ColumnInfo(name = "transaction_type") val transactionType: TransactionType,
    @ColumnInfo(name = "detected_at") val detectedAt: Long,
    @ColumnInfo(name = "transaction_id") val transactionId: String? = null,
)
