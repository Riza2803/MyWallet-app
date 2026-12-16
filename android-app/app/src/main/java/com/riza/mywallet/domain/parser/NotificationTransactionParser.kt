package com.riza.mywallet.domain.parser

import com.riza.mywallet.data.model.TransactionType
import java.text.NumberFormat
import java.util.Locale

data class ParsedNotification(
    val packageName: String,
    val appDisplayName: String,
    val suggestedWalletName: String,
    val amount: Long,
    val type: TransactionType,
    val isAmbiguous: Boolean,
    val description: String,
    val dedupKey: String,
)

object NotificationTransactionParser {
    private val ignoredKeywords = listOf(
        "otp",
        "kode rahasia",
        "kode verifikasi",
        "verifikasi",
        "password",
        "kata sandi",
        "cvv",
        "jangan berikan",
        "rahasia",
        "login",
        "masuk ke akun",
        "promo",
        "diskon",
        "voucher",
        "cashback hingga",
        "gratis ongkir",
        "menangkan",
        "hadiah",
    )

    private val incomeKeywords = listOf(
        "uang masuk",
        "dana masuk",
        "transfer masuk",
        "saldo masuk",
        "udah masuk",
        "sudah masuk",
        "berhasil masuk",
        "menerima",
        "diterima",
        "terima",
        "top up berhasil",
        "topup berhasil",
        "isi saldo berhasil",
        "kredit",
        "refund",
        "pengembalian dana",
        "gaji",
        "bunga cair",
    )

    private val expenseKeywords = listOf(
        "bayar",
        "pembayaran",
        "berhasil dibayar",
        "transaksi berhasil",
        "qris",
        "melakukan transfer",
        "transfer real-time",
        "transfer ke",
        "transfer berhasil",
        "kirim uang",
        "kirim saldo",
        "tarik tunai",
        "debit",
        "pembelian",
        "beli",
        "tagihan",
        "keluar",
        "berhasil ditransfer",
    )

    // Matches Rp15.000, Rp 1.250.000,00, IDR 50,000, Rp15000
    private val amountRegex = Regex(
        pattern = """(?i)(?:rp|idr)\.?\s*([0-9]{1,3}(?:[.,][0-9]{3})+|[0-9]{3,})(?:[.,]([0-9]{2}))?\b""",
    )

    fun parse(
        packageName: String,
        title: String,
        body: String,
        postedAtMillis: Long,
    ): ParsedNotification? {
        val app = TargetFinanceApps.findByPackage(packageName) ?: return null
        val combined = "$title $body".trim()
        if (combined.isBlank()) return null

        val lower = combined.lowercase()
        if (ignoredKeywords.any { lower.contains(it) }) {
            return null
        }

        val amount = extractAmount(combined) ?: return null
        if (amount <= 0L) return null

        val hasIncome = incomeKeywords.any { lower.contains(it) }
        val hasExpense = expenseKeywords.any { lower.contains(it) }

        val (type, isAmbiguous) = when {
            hasIncome && !hasExpense -> TransactionType.INCOME to false
            hasExpense && !hasIncome -> TransactionType.EXPENSE to false
            else -> TransactionType.EXPENSE to true
        }

        val cleanDesc = buildDescription(type, amount)
        val bucket2Min = postedAtMillis / 120_000L
        val dedupKey = "$packageName|${type.name}|$amount|$bucket2Min"

        return ParsedNotification(
            packageName = packageName,
            appDisplayName = app.displayName,
            suggestedWalletName = app.defaultWalletName,
            amount = amount,
            type = type,
            isAmbiguous = isAmbiguous,
            description = cleanDesc,
            dedupKey = dedupKey,
        )
    }

    internal fun extractAmount(text: String): Long? {
        val match = amountRegex.find(text) ?: return null
        val digitsOnly = match.groupValues[1].replace(".", "").replace(",", "")
        return digitsOnly.toLongOrNull()
    }

    private fun buildDescription(type: TransactionType, amount: Long): String {
        val nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
        val formatted = nf.format(amount)
        return when (type) {
            TransactionType.INCOME -> "Dana masuk sebesar $formatted"
            TransactionType.EXPENSE -> "Dana keluar sebesar $formatted"
            TransactionType.TRANSFER -> "Transfer sebesar $formatted"
        }
    }
}
