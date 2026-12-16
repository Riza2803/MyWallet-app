package com.riza.mywallet.domain.parser

import com.riza.mywallet.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationTransactionParserTest {

    @Test
    fun `parses DANA QRIS payment as expense`() {
        val result = NotificationTransactionParser.parse(
            packageName = "id.dana",
            title = "Pembayaran QRIS Berhasil",
            body = "Kamu bayar Rp15.000 ke Bakso Mas Budi",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNotNull(result)
        assertEquals(TransactionType.EXPENSE, result?.type)
        assertEquals(15_000L, result?.amount)
        assertEquals("DANA", result?.suggestedWalletName)
        assertEquals("Dana keluar sebesar Rp15.000", result?.description)
        assertFalse(result?.isAmbiguous ?: true)
    }

    @Test
    fun `parses SeaBank uang masuk as income`() {
        val result = NotificationTransactionParser.parse(
            packageName = "id.co.bankbkemobile.digitalbank",
            title = "Uang Masuk",
            body = "Dana masuk sebesar Rp 250.000,00 dari Riza",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNotNull(result)
        assertEquals(TransactionType.INCOME, result?.type)
        assertEquals(250_000L, result?.amount)
        assertEquals("SeaBank", result?.suggestedWalletName)
        assertFalse(result?.isAmbiguous ?: true)
    }

    @Test
    fun `ignores OTP and verification notifications`() {
        val otp = NotificationTransactionParser.parse(
            packageName = "com.bcadigital.blu",
            title = "Kode OTP blu",
            body = "Kode OTP kamu 482910 untuk transaksi Rp50.000. Jangan berikan ke siapa pun.",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNull(otp)
    }

    @Test
    fun `ignores unsupported app packages`() {
        val other = NotificationTransactionParser.parse(
            packageName = "com.whatsapp",
            title = "Budi",
            body = "Bayar Rp50.000 ya",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNull(other)
    }

    @Test
    fun `parses real SeaBank outgoing transfer notification as expense`() {
        val result = NotificationTransactionParser.parse(
            packageName = "id.co.bankbkemobile.digitalbank",
            title = "",
            body = "Kamu baru melakukan transfer real-time senilai Rp10.000 pada 16 Dec 2026 12:29. Jika kamu tidak melakukan ini, segera hubungi 1500130.",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNotNull(result)
        assertEquals(TransactionType.EXPENSE, result?.type)
        assertEquals(10_000L, result?.amount)
        assertEquals("SeaBank", result?.suggestedWalletName)
        assertFalse(result?.isAmbiguous ?: true)
    }

    @Test
    fun `parses real Superbank incoming notification as income`() {
        val result = NotificationTransactionParser.parse(
            packageName = "id.co.bankfama.android",
            title = "Asik, ada uang masuk dari RIZA ADITIA PIRMANSYAH ",
            body = "Rp10.000,00 udah masuk ke Tabungan Utama kamu. Klik untuk lihat detailnya",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNotNull(result)
        assertEquals(TransactionType.INCOME, result?.type)
        assertEquals(10_000L, result?.amount)
        assertEquals("Superbank", result?.suggestedWalletName)
        assertEquals("Dana masuk sebesar Rp10.000", result?.description)
        assertFalse(result?.isAmbiguous ?: true)
    }

    @Test
    fun `marks ambiguous when direction is unclear`() {
        val ambiguous = NotificationTransactionParser.parse(
            packageName = "com.jago.digitalBanking",
            title = "Info Saldo",
            body = "Mutasi tercatat Rp120.000 di Kantong Utama",
            postedAtMillis = 1_700_000_000_000L,
        )
        assertNotNull(ambiguous)
        assertTrue(ambiguous?.isAmbiguous ?: false)
        assertEquals(120_000L, ambiguous?.amount)
    }
}
