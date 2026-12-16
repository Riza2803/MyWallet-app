package com.riza.mywallet.domain.parser

import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.TransactionType

data class ParsedVoiceTransaction(
    val type: TransactionType,
    val amount: Long?,
    val walletId: String?,
    val destinationWalletId: String?,
    val categoryId: String?,
    val description: String,
)

object VoiceTransactionParser {
    private val incomeKeywords = listOf("terima", "dapat", "gaji", "pemasukan", "uang masuk", "penjualan", "cair")
    private val transferKeywords = listOf("transfer", "pindah saldo", "kirim saldo", "top up", "topup", "isi saldo")

    // Matches: "Rp15.000", "Rp 15.000", "15 ribu", "15rb", "15k", "2,5 juta", "2.5 jt", "15000"
    private val unitNumberRegex = Regex(
        pattern = """(?i)(?:rp\.?\s*)?([0-9]+(?:[.,][0-9]+)?)\s*(ribu|rb|k|juta|jt|m|ratus)?\b""",
    )

    private val numberWords = mapOf(
        "nol" to 0L, "satu" to 1L, "se" to 1L, "dua" to 2L, "tiga" to 3L,
        "empat" to 4L, "lima" to 5L, "enam" to 6L, "tujuh" to 7L,
        "delapan" to 8L, "sembilan" to 9L, "sepuluh" to 10L, "sebelas" to 11L,
    )

    private val fillerWords = setOf(
        "gue", "gw", "aku", "saya", "tadi", "barusan", "baru", "habis",
        "pakai", "pake", "menggunakan", "via", "lewat", "dari", "ke", "masuk", "rp", "rupiah",
    )

    fun parse(
        rawText: String,
        wallets: List<WalletEntity>,
        categories: List<CategoryEntity>,
    ): ParsedVoiceTransaction {
        val text = rawText.trim()
        val lower = text.lowercase()

        val type = when {
            transferKeywords.any { lower.contains(it) } &&
                findMentionedWallets(lower, wallets).size >= 2 -> TransactionType.TRANSFER
            incomeKeywords.any { lower.contains(it) } -> TransactionType.INCOME
            else -> TransactionType.EXPENSE
        }

        val amount = extractAmount(lower)
        val mentionedWallets = findMentionedWallets(lower, wallets)
        val sourceWallet = mentionedWallets.firstOrNull() ?: wallets.firstOrNull()
        val destWallet = if (type == TransactionType.TRANSFER) {
            mentionedWallets.getOrNull(1)
        } else {
            null
        }

        val categoryId = if (type != TransactionType.TRANSFER) {
            matchCategory(lower, type, categories)?.id
        } else {
            null
        }

        val desc = cleanDescription(text, wallets)
        return ParsedVoiceTransaction(
            type = type,
            amount = amount,
            walletId = sourceWallet?.id,
            destinationWalletId = destWallet?.id,
            categoryId = categoryId,
            description = desc,
        )
    }

    internal fun extractAmount(lower: String): Long? {
        var best: Long? = null
        for (match in unitNumberRegex.findAll(lower)) {
            val rawNum = match.groupValues[1]
            val unit = match.groupValues[2].lowercase()
            val value = when (unit) {
                "ribu", "rb", "k" -> parseDecimal(rawNum)?.times(1_000.0)?.toLong()
                "juta", "jt", "m" -> parseDecimal(rawNum)?.times(1_000_000.0)?.toLong()
                "ratus" -> parseDecimal(rawNum)?.times(100.0)?.toLong()
                else -> rawNum.replace(".", "").replace(",", "").toLongOrNull()
            }
            if (value != null && value > 0L) {
                if (best == null || unit.isNotEmpty() || value > best) {
                    best = value
                }
            }
        }
        return best ?: extractIndonesianWordAmount(lower)
    }

    private fun extractIndonesianWordAmount(lower: String): Long? {
        val tokens = lower.replace(Regex("[^a-z\\s]"), " ").split(Regex("\\s+")).filter { it.isNotBlank() }
        var total = 0L
        var current = 0L
        var found = false
        for (tok in tokens) {
            when {
                tok == "seratus" -> { current += 100L; found = true }
                tok == "seribu" -> { total += 1_000L; current = 0L; found = true }
                tok == "sejuta" -> { total += 1_000_000L; current = 0L; found = true }
                tok == "belas" && current > 0L -> { current += 10L; found = true }
                tok == "puluh" && current > 0L -> { current *= 10L; found = true }
                tok == "ratus" && current > 0L -> { current *= 100L; found = true }
                tok == "ribu" -> { total += (if (current > 0L) current else 1L) * 1_000L; current = 0L; found = true }
                tok == "juta" -> { total += (if (current > 0L) current else 1L) * 1_000_000L; current = 0L; found = true }
                tok in numberWords && tok != "se" -> { current += numberWords.getValue(tok); found = true }
            }
        }
        val result = total + current
        return if (found && result > 0L) result else null
    }

    private fun parseDecimal(raw: String): Double? = raw.replace(",", ".").toDoubleOrNull()

    private fun findMentionedWallets(lower: String, wallets: List<WalletEntity>): List<WalletEntity> {
        val matches = mutableListOf<Pair<Int, WalletEntity>>()
        for (w in wallets) {
            val aliases = buildSet {
                add(w.name.lowercase())
                if (w.name.equals("Cash", ignoreCase = true)) add("tunai")
                if (w.name.contains("jago", ignoreCase = true)) add("jago")
                if (w.name.contains("blu", ignoreCase = true)) add("blu")
                if (w.name.contains("seabank", ignoreCase = true)) add("seabank")
                if (w.name.contains("superbank", ignoreCase = true)) add("superbank")
                if (w.name.contains("dana", ignoreCase = true)) add("dana")
                if (w.name.contains("shopee", ignoreCase = true)) {
                    add("shopeepay")
                    add("shopee")
                }
            }
            val firstIdx = aliases.mapNotNull { alias ->
                val idx = lower.indexOf(alias)
                if (idx >= 0) idx else null
            }.minOrNull()
            if (firstIdx != null) {
                matches.add(firstIdx to w)
            }
        }
        return matches.sortedBy { it.first }.map { it.second }.distinctBy { it.id }
    }

    private fun matchCategory(
        lower: String,
        type: TransactionType,
        categories: List<CategoryEntity>,
    ): CategoryEntity? {
        val typed = categories.filter { it.type == type }
        val keywordMap = mapOf(
            "cat_food" to listOf("bakso", "makan", "minum", "kopi", "nasi", "mie", "jajan", "kafe", "warteg", "sarapan"),
            "cat_transport" to listOf("bensin", "bbm", "parkir", "tol", "gojek", "grab", "ojek", "bus", "kereta", "angkot"),
            "cat_shopping" to listOf("beli", "belanja", "baju", "sepatu", "tokopedia", "shopee", "minimarket"),
            "cat_bills" to listOf("listrik", "token", "wifi", "internet", "air", "pdam", "pulsa", "paket data", "tagihan", "kost"),
            "cat_health" to listOf("obat", "dokter", "klinik", "apotek", "rumah sakit", "vitamin"),
            "cat_salary" to listOf("gaji", "bonus", "thr"),
            "cat_freelance" to listOf("freelance", "proyek", "project", "komisi"),
            "cat_biz_sales" to listOf("penjualan", "omset", "laku", "order", "pelanggan", "rz group"),
            "cat_biz_ops" to listOf("operasional", "stok", "iklan", "packing", "modal", "rz group"),
        )
        for ((catId, keywords) in keywordMap) {
            if (keywords.any { lower.contains(it) }) {
                typed.firstOrNull { it.id == catId }?.let { return it }
            }
        }
        return typed.firstOrNull { cat -> lower.contains(cat.name.lowercase()) } ?: typed.firstOrNull()
    }

    private fun cleanDescription(raw: String, wallets: List<WalletEntity>): String {
        var cleaned = unitNumberRegex.replace(raw, " ")
        for (w in wallets) {
            cleaned = cleaned.replace(Regex("(?i)\\b${Regex.escape(w.name)}\\b"), " ")
        }
        val tokens = cleaned
            .replace(Regex("[.,!?]+"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() && it.lowercase() !in fillerWords }
        if (tokens.isEmpty()) return raw.trim()
        return tokens.joinToString(" ").replaceFirstChar { it.uppercase() }
    }
}
