package com.riza.mywallet.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.riza.mywallet.MyWalletApplication
import com.riza.mywallet.data.local.entity.NotificationDedupEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.domain.parser.NotificationTransactionParser
import com.riza.mywallet.ui.util.PeriodUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MyWalletNotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        val now = System.currentTimeMillis()
        val recentThreshold = now - 15 * 60_000L
        runCatching {
            activeNotifications
                ?.filter { it.postTime >= recentThreshold }
                ?.forEach { handleNotification(it) }
        }.onFailure {
            Log.w(TAG, "Failed scanning active notifications", it)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn != null) handleNotification(sbn)
    }

    private fun handleNotification(sbn: StatusBarNotification) {
        val notification = sbn.notification ?: return
        val pkg = sbn.packageName ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val titleBig = extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        val resolvedTitle = titleBig.ifBlank { title }
        val resolvedBody = bigText.ifBlank { text }

        val postedAt = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
        val parsed = NotificationTransactionParser.parse(pkg, resolvedTitle, resolvedBody, postedAt) ?: return

        val app = application as? MyWalletApplication ?: return
        serviceScope.launch {
            val enabledPkgs = app.preferencesRepository.enabledNotificationPackages.first()
            if (pkg !in enabledPkgs) {
                Log.d(TAG, "Skipped disabled package: $pkg")
                return@launch
            }

            val dedupDao = app.database.notificationDedupDao()
            if (dedupDao.findByKey(parsed.dedupKey) != null) return@launch

            val wallets = app.walletRepository.observeWallets().first()
            val matchedWallet = wallets.firstOrNull { w ->
                w.name.contains(parsed.suggestedWalletName, ignoreCase = true)
            } ?: wallets.firstOrNull() ?: return@launch

            val walletUnclear = wallets.none { w ->
                w.name.contains(parsed.suggestedWalletName, ignoreCase = true)
            }
            val needsReview = parsed.isAmbiguous || walletUnclear
            val status = if (needsReview) {
                ConfirmationStatus.NEEDS_REVIEW
            } else {
                ConfirmationStatus.CONFIRMED
            }

            val categories = app.walletRepository.observeCategories().first()
            val defaultCat = categories.firstOrNull { it.type == parsed.type }?.id

            val tx = app.walletRepository.recordTransaction(
                type = parsed.type,
                amount = parsed.amount,
                walletId = matchedWallet.id,
                categoryId = defaultCat,
                source = TransactionSource.NOTIFICATION,
                status = status,
                note = parsed.description,
                occurredAt = postedAt,
            )

            dedupDao.upsert(
                NotificationDedupEntity(
                    dedupKey = parsed.dedupKey,
                    packageName = pkg,
                    amount = parsed.amount,
                    transactionType = parsed.type,
                    detectedAt = postedAt,
                    transactionId = tx.id,
                ),
            )
            dedupDao.purgeOlderThan(postedAt - 86_400_000L)

            Log.d(TAG, "Recorded ${parsed.type} ${parsed.amount} for ${matchedWallet.name} ($status)")
            val updatedWallet = app.database.walletDao().getById(matchedWallet.id) ?: matchedWallet
            postFeedbackNotification(
                needsReview = needsReview,
                type = parsed.type,
                amount = parsed.amount,
                walletName = updatedWallet.name,
                updatedBalance = updatedWallet.balance,
            )
        }
    }

    private fun postFeedbackNotification(
        needsReview: Boolean,
        type: TransactionType,
        amount: Long,
        walletName: String,
        updatedBalance: Long,
    ) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "auto_tracking_v2"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Catat Otomatis",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannel(channel)
        }
        val sign = if (type == TransactionType.INCOME) "+" else "-"
        val title = if (needsReview) {
            "Perlu Konfirmasi: $sign${PeriodUtils.formatRupiah(amount)}"
        } else {
            "Tercatat: $sign${PeriodUtils.formatRupiah(amount)} ($walletName)"
        }
        val body = if (needsReview) {
            "Ketuk MyWallet untuk konfirmasi ($walletName)"
        } else {
            "Saldo $walletName sekarang: ${PeriodUtils.formatRupiah(updatedBalance)}"
        }
        val notif = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_input_add)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            manager.notify((System.currentTimeMillis() % 100_000).toInt(), notif)
        }.onFailure {
            Log.w(TAG, "Unable to post feedback notification", it)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val TAG = "MyWalletNotif"
    }
}
