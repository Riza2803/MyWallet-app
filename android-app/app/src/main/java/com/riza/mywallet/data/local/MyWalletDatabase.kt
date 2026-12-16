package com.riza.mywallet.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.riza.mywallet.data.local.dao.CategoryDao
import com.riza.mywallet.data.local.dao.NotificationDedupDao
import com.riza.mywallet.data.local.dao.TransactionDao
import com.riza.mywallet.data.local.dao.WalletDao
import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.NotificationDedupEntity
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter fun fromFinanceScope(v: FinanceScope): String = v.name
    @TypeConverter fun toFinanceScope(v: String): FinanceScope = FinanceScope.valueOf(v)

    @TypeConverter fun fromWalletType(v: WalletType): String = v.name
    @TypeConverter fun toWalletType(v: String): WalletType = WalletType.valueOf(v)

    @TypeConverter fun fromTransactionType(v: TransactionType): String = v.name
    @TypeConverter fun toTransactionType(v: String): TransactionType = TransactionType.valueOf(v)

    @TypeConverter fun fromTransactionSource(v: TransactionSource): String = v.name
    @TypeConverter fun toTransactionSource(v: String): TransactionSource = TransactionSource.valueOf(v)

    @TypeConverter fun fromConfirmationStatus(v: ConfirmationStatus): String = v.name
    @TypeConverter fun toConfirmationStatus(v: String): ConfirmationStatus = ConfirmationStatus.valueOf(v)
}

@Database(
    entities = [
        WalletEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        NotificationDedupEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class MyWalletDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDedupDao(): NotificationDedupDao

    companion object {
        @Volatile
        private var instance: MyWalletDatabase? = null

        fun getInstance(context: Context): MyWalletDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(appContext: Context): MyWalletDatabase {
            return Room.databaseBuilder(
                appContext,
                MyWalletDatabase::class.java,
                "mywallet_v2.db",
            )
                .addCallback(SeedCallback(appContext))
                .build()
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(appContext)
                database.walletDao().insertAll(defaultWallets(System.currentTimeMillis()))
                database.categoryDao().insertAll(defaultCategories())
            }
        }
    }
}

internal fun defaultWallets(nowMillis: Long): List<WalletEntity> = listOf(
    WalletEntity(
        id = "wal_cash",
        name = "Cash",
        type = WalletType.CASH,
        scope = FinanceScope.PERSONAL,
        balance = 0L,
        colorHex = "#F9D938",
        iconKey = "cash",
        createdAt = nowMillis,
    ),
    WalletEntity(
        id = "wal_rz_capital",
        name = "Modal RZ Group",
        type = WalletType.BUSINESS_CAPITAL,
        scope = FinanceScope.RZ_GROUP,
        balance = 0L,
        colorHex = "#0D7A6F",
        iconKey = "business",
        createdAt = nowMillis + 1,
    ),
)

internal fun defaultCategories(): List<CategoryEntity> = listOf(
    CategoryEntity("cat_food", "Makanan & Minuman", TransactionType.EXPENSE, "restaurant", "#F97316", "#FFF7ED", isDefault = true),
    CategoryEntity("cat_transport", "Transportasi", TransactionType.EXPENSE, "car", "#1AC8DB", "#E3F8FB", isDefault = true),
    CategoryEntity("cat_shopping", "Belanja", TransactionType.EXPENSE, "cart", "#C21833", "#FCEBE9", isDefault = true),
    CategoryEntity("cat_bills", "Tagihan & Utilitas", TransactionType.EXPENSE, "receipt", "#F24379", "#FDE7EE", isDefault = true),
    CategoryEntity("cat_health", "Kesehatan", TransactionType.EXPENSE, "medical", "#0D7A6F", "#E6F7F5", isDefault = true),
    CategoryEntity("cat_biz_ops", "Operasional RZ Group", TransactionType.EXPENSE, "briefcase", "#4D45C7", "#EFEBFE", isDefault = true),
    CategoryEntity("cat_salary", "Gaji", TransactionType.INCOME, "cash", "#4D45C7", "#EFEBFE", isDefault = true),
    CategoryEntity("cat_freelance", "Side Project", TransactionType.INCOME, "briefcase", "#0D7A6F", "#E6F7F5", isDefault = true),
    CategoryEntity("cat_biz_sales", "Penjualan RZ Group", TransactionType.INCOME, "trending_up", "#8C7200", "#FDF6D6", isDefault = true),
)
