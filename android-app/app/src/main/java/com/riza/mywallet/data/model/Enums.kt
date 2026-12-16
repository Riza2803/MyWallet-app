package com.riza.mywallet.data.model

data class FinanceScope(val id: String) {
    val name: String get() = id

    companion object {
        val PERSONAL = FinanceScope("PERSONAL")
        val RZ_GROUP = FinanceScope("RZ_GROUP")
    }
}

data class FinanceWorkspace(
    val id: String,
    val name: String,
) {
    fun toScope(): FinanceScope = FinanceScope(id)
}

data class WalletType(val id: String) {
    val name: String get() = id

    companion object {
        val CASH = WalletType("CASH")
        val BANK = WalletType("BANK")
        val E_WALLET = WalletType("E_WALLET")
        val SAVINGS = WalletType("SAVINGS")
        val BUSINESS_CAPITAL = WalletType("BUSINESS_CAPITAL")
        val entries: List<WalletType> = listOf(CASH, BANK, E_WALLET, SAVINGS, BUSINESS_CAPITAL)
    }
}

data class WalletCategoryType(
    val id: String,
    val name: String,
) {
    fun toWalletType(): WalletType = WalletType(id)
}

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,
}

enum class TransactionSource {
    MANUAL,
    VOICE,
    NOTIFICATION,
}

enum class ConfirmationStatus {
    CONFIRMED,
    NEEDS_REVIEW,
}
