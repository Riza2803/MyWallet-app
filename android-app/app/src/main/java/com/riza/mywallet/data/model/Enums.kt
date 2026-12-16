package com.riza.mywallet.data.model

enum class FinanceScope {
    PERSONAL,
    RZ_GROUP,
}

enum class WalletType {
    CASH,
    BANK,
    E_WALLET,
    SAVINGS,
    BUSINESS_CAPITAL,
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
