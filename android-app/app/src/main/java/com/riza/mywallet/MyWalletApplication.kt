package com.riza.mywallet

import android.app.Application
import com.riza.mywallet.data.local.MyWalletDatabase
import com.riza.mywallet.data.local.UserPreferencesRepository
import com.riza.mywallet.data.repository.WalletRepository

class MyWalletApplication : Application() {
    val database: MyWalletDatabase by lazy { MyWalletDatabase.getInstance(this) }
    val walletRepository: WalletRepository by lazy { WalletRepository(database) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
}
