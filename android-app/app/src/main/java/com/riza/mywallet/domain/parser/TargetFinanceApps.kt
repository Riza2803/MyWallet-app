package com.riza.mywallet.domain.parser

data class TargetFinanceApp(
    val packageName: String,
    val displayName: String,
    val defaultWalletName: String,
    val isEWallet: Boolean,
)

object TargetFinanceApps {
    val ALL: List<TargetFinanceApp> = listOf(
        TargetFinanceApp("com.bcadigital.blu", "blu by BCA Digital", "blu", isEWallet = false),
        TargetFinanceApp("id.co.bankfama.android", "Superbank", "Superbank", isEWallet = false),
        TargetFinanceApp("id.co.bankbkemobile.digitalbank", "SeaBank", "SeaBank", isEWallet = false),
        TargetFinanceApp("com.jago.digitalBanking", "Bank Jago", "Bank Jago", isEWallet = false),
        TargetFinanceApp("id.dana", "DANA", "DANA", isEWallet = true),
        TargetFinanceApp("com.shopeepay.id", "ShopeePay", "ShopeePay", isEWallet = true),
        TargetFinanceApp("com.shopee.id", "Shopee (ShopeePay)", "ShopeePay", isEWallet = true),
    )

    val DEFAULT_PACKAGE_SET: Set<String> = ALL.map { it.packageName }.toSet()

    fun findByPackage(packageName: String): TargetFinanceApp? =
        ALL.firstOrNull { it.packageName == packageName }
}
