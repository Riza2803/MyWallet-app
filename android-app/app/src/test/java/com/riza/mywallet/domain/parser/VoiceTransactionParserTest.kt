package com.riza.mywallet.domain.parser

import com.riza.mywallet.data.local.defaultCategories
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceTransactionParserTest {

    private val sampleWallets = listOf(
        WalletEntity("wal_cash", "Cash", WalletType.CASH, FinanceScope.PERSONAL, 100_000L, "#1A1A1A", "cash", createdAt = 1L),
        WalletEntity("wal_jago", "Bank Jago", WalletType.BANK, FinanceScope.PERSONAL, 500_000L, "#1A1A1A", "bank", createdAt = 2L),
        WalletEntity("wal_dana", "DANA", WalletType.E_WALLET, FinanceScope.PERSONAL, 50_000L, "#1A1A1A", "e_wallet", createdAt = 3L),
    )
    private val sampleCategories = defaultCategories()

    @Test
    fun `parses PRD example bakso 15 ribu pakai cash`() {
        val parsed = VoiceTransactionParser.parse(
            rawText = "Gue tadi beli bakso 15 ribu pakai cash.",
            wallets = sampleWallets,
            categories = sampleCategories,
        )
        assertEquals(TransactionType.EXPENSE, parsed.type)
        assertEquals(15_000L, parsed.amount)
        assertEquals("wal_cash", parsed.walletId)
        assertEquals("cat_food", parsed.categoryId)
        assertEquals("Beli bakso", parsed.description)
    }

    @Test
    fun `parses income with juta unit`() {
        val parsed = VoiceTransactionParser.parse(
            rawText = "Terima gaji 2,5 juta masuk ke jago",
            wallets = sampleWallets,
            categories = sampleCategories,
        )
        assertEquals(TransactionType.INCOME, parsed.type)
        assertEquals(2_500_000L, parsed.amount)
        assertEquals("wal_jago", parsed.walletId)
        assertEquals("cat_salary", parsed.categoryId)
    }

    @Test
    fun `parses Google Speech Rp15_000 without space and Indonesian word numbers`() {
        val withRp = VoiceTransactionParser.parse(
            rawText = "saya beli baso sebesar Rp15.000 pakai superbank",
            wallets = sampleWallets,
            categories = sampleCategories,
        )
        assertEquals(15_000L, withRp.amount)

        val withWords = VoiceTransactionParser.parse(
            rawText = "saya beli baso sebesar lima belas ribu pakai cash",
            wallets = sampleWallets,
            categories = sampleCategories,
        )
        assertEquals(15_000L, withWords.amount)
    }

    @Test
    fun `parses internal transfer between two wallets`() {
        val parsed = VoiceTransactionParser.parse(
            rawText = "Transfer 100 rb dari jago ke dana",
            wallets = sampleWallets,
            categories = sampleCategories,
        )
        assertEquals(TransactionType.TRANSFER, parsed.type)
        assertEquals(100_000L, parsed.amount)
        assertEquals("wal_jago", parsed.walletId)
        assertEquals("wal_dana", parsed.destinationWalletId)
    }
}
