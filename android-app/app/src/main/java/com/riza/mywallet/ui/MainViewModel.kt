package com.riza.mywallet.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.riza.mywallet.MyWalletApplication
import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.FinanceWorkspace
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletCategoryType
import com.riza.mywallet.data.model.WalletType
import com.riza.mywallet.domain.parser.ParsedVoiceTransaction
import com.riza.mywallet.domain.parser.TargetFinanceApps
import com.riza.mywallet.domain.parser.VoiceTransactionParser
import com.riza.mywallet.ui.util.PeriodMode
import com.riza.mywallet.ui.util.PeriodUtils
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoaded: Boolean = false,
    val wallets: List<WalletEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val pendingReviewTransactions: List<TransactionEntity> = emptyList(),
    val enabledNotifPackages: Set<String> = TargetFinanceApps.DEFAULT_PACKAGE_SET,
    val personalBalance: Long = 0L,
    val businessBalance: Long = 0L,
    val periodIncome: Long = 0L,
    val periodExpense: Long = 0L,
    val scopeFilter: FinanceScope? = null,
    val periodMode: PeriodMode = PeriodMode.MONTH,
    val anchorDate: LocalDate = LocalDate.now(),
    val periodLabel: String = "",
    val isCurrentPeriod: Boolean = true,
    val walletFilterId: String? = null,
    val categoryFilterId: String? = null,
    val followSystemTheme: Boolean = true,
    val darkMode: Boolean = false,
    val profileName: String = "Riza",
    val profileColorHex: String = "#0A84FF",
    val profileImagePath: String = "",
    val workspaces: List<FinanceWorkspace> = listOf(
        FinanceWorkspace("PERSONAL", "Personal"),
        FinanceWorkspace("RZ_GROUP", "RZ Group"),
    ),
    val walletTypes: List<WalletCategoryType> = listOf(
        WalletCategoryType("CASH", "Cash"),
        WalletCategoryType("BANK", "Bank"),
        WalletCategoryType("E_WALLET", "E-Wallet"),
        WalletCategoryType("SAVINGS", "Tabungan"),
        WalletCategoryType("BUSINESS_CAPITAL", "Modal Bisnis"),
    ),
    val errorMessage: String? = null,
)

private data class ProfileBundle(
    val name: String,
    val colorHex: String,
    val imagePath: String,
    val workspaces: List<FinanceWorkspace>,
    val walletTypes: List<WalletCategoryType>,
)

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
)

private data class FilterState(
    val scopeFilter: FinanceScope?,
    val periodMode: PeriodMode,
    val anchorDate: LocalDate,
    val walletFilterId: String?,
    val categoryFilterId: String?,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MyWalletApplication
    private val walletRepo = app.walletRepository
    private val prefsRepo = app.preferencesRepository

    private val periodMode = MutableStateFlow(PeriodMode.MONTH)
    private val anchorDate = MutableStateFlow(LocalDate.now())
    private val walletFilterId = MutableStateFlow<String?>(null)
    private val categoryFilterId = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val filterFlow = combine(
        prefsRepo.activeScopeFilter,
        periodMode,
        anchorDate,
        walletFilterId,
        categoryFilterId,
    ) { scope, mode, anchor, walletId, categoryId ->
        FilterState(scope, mode, anchor, walletId, categoryId)
    }

    private val profileFlow = combine(
        prefsRepo.profileName,
        prefsRepo.profileColorHex,
        prefsRepo.profileImagePath,
        prefsRepo.workspaces,
        prefsRepo.walletTypes,
    ) { name, color, path, spaces, types -> ProfileBundle(name, color, path, spaces, types) }

    private val themeFlow = combine(
        prefsRepo.followSystemTheme,
        prefsRepo.darkMode,
        prefsRepo.enabledNotificationPackages,
        errorMessage,
        profileFlow,
    ) { follow, dark, pkgs, err, prof -> Quintuple(follow, dark, pkgs, err, prof) }

    val uiState: StateFlow<MainUiState> = combine(
        walletRepo.observeWallets(),
        walletRepo.observeCategories(),
        walletRepo.observeTransactions(),
        filterFlow,
        themeFlow,
    ) { wallets, categories, allTx, filters, (followSystem, dark, pkgs, err, profile) ->
        val confirmedTx = allTx.filter { it.status == ConfirmationStatus.CONFIRMED }
        val pendingTx = allTx.filter { it.status == ConfirmationStatus.NEEDS_REVIEW }
        val range = PeriodUtils.dateRangeFor(filters.periodMode, filters.anchorDate)
        val summary = PeriodUtils.computeSummary(
            transactions = confirmedTx,
            range = range,
            scopeFilter = filters.scopeFilter,
            walletIdFilter = filters.walletFilterId,
            categoryIdFilter = filters.categoryFilterId,
        )
        val today = LocalDate.now()
        val todayRange = PeriodUtils.dateRangeFor(filters.periodMode, today)
        val personalBal = wallets.filter { it.scope == FinanceScope.PERSONAL }.sumOf { it.balance }
        val businessBal = wallets.filter { it.scope == FinanceScope.RZ_GROUP }.sumOf { it.balance }

        MainUiState(
            isLoaded = true,
            wallets = wallets,
            categories = categories,
            transactions = summary.filteredTransactions,
            pendingReviewTransactions = pendingTx,
            enabledNotifPackages = pkgs,
            personalBalance = personalBal,
            businessBalance = businessBal,
            periodIncome = summary.income,
            periodExpense = summary.expense,
            scopeFilter = filters.scopeFilter,
            periodMode = filters.periodMode,
            anchorDate = filters.anchorDate,
            periodLabel = PeriodUtils.formatPeriodLabel(filters.periodMode, filters.anchorDate),
            isCurrentPeriod = range == todayRange,
            walletFilterId = filters.walletFilterId,
            categoryFilterId = filters.categoryFilterId,
            followSystemTheme = followSystem,
            darkMode = dark,
            profileName = profile.name,
            profileColorHex = profile.colorHex,
            profileImagePath = profile.imagePath,
            workspaces = profile.workspaces,
            walletTypes = profile.walletTypes,
            errorMessage = err,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    fun setScopeFilter(scope: FinanceScope?) {
        viewModelScope.launch { prefsRepo.setActiveScopeFilter(scope) }
    }

    fun addWorkspace(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.workspaces
            val newId = "SPACE_${System.currentTimeMillis()}"
            prefsRepo.saveWorkspaces(current + FinanceWorkspace(newId, trimmed))
        }
    }

    fun renameWorkspace(id: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val updated = uiState.value.workspaces.map { w ->
                if (w.id == id) w.copy(name = trimmed) else w
            }
            prefsRepo.saveWorkspaces(updated)
        }
    }

    fun deleteWorkspace(id: String) {
        viewModelScope.launch {
            val current = uiState.value.workspaces
            if (current.size <= 1) {
                errorMessage.value = "Minimal harus ada 1 ruang keuangan"
                return@launch
            }
            val remaining = current.filterNot { it.id == id }
            val fallback = remaining.firstOrNull() ?: return@launch
            runCatching {
                walletRepo.reassignScope(FinanceScope(id), fallback.toScope())
                if (uiState.value.scopeFilter?.id == id) {
                    prefsRepo.setActiveScopeFilter(null)
                }
                prefsRepo.saveWorkspaces(remaining)
            }.onFailure {
                errorMessage.value = it.message ?: "Gagal menghapus ruang keuangan"
            }
        }
    }

    fun addWalletType(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.walletTypes
            val newId = "WTYPE_${System.currentTimeMillis()}"
            prefsRepo.saveWalletTypes(current + WalletCategoryType(newId, trimmed))
        }
    }

    fun renameWalletType(id: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val updated = uiState.value.walletTypes.map { wt ->
                if (wt.id == id) wt.copy(name = trimmed) else wt
            }
            prefsRepo.saveWalletTypes(updated)
        }
    }

    fun deleteWalletType(id: String) {
        viewModelScope.launch {
            val current = uiState.value.walletTypes
            if (current.size <= 1) {
                errorMessage.value = "Minimal harus ada 1 tipe wallet"
                return@launch
            }
            val remaining = current.filterNot { it.id == id }
            val fallback = remaining.firstOrNull() ?: return@launch
            runCatching {
                walletRepo.reassignWalletType(WalletType(id), fallback.toWalletType())
                prefsRepo.saveWalletTypes(remaining)
            }.onFailure {
                errorMessage.value = it.message ?: "Gagal menghapus tipe wallet"
            }
        }
    }

    fun setPeriodMode(mode: PeriodMode) {
        periodMode.value = mode
    }

    fun shiftPeriod(delta: Long) {
        anchorDate.value = PeriodUtils.shiftAnchor(periodMode.value, anchorDate.value, delta)
    }

    fun resetPeriod() {
        anchorDate.value = LocalDate.now()
    }

    fun setWalletFilter(id: String?) {
        walletFilterId.value = id
    }

    fun setCategoryFilter(id: String?) {
        categoryFilterId.value = id
    }

    fun setThemePreference(followSystem: Boolean, darkMode: Boolean) {
        viewModelScope.launch { prefsRepo.setThemePreference(followSystem, darkMode) }
    }

    fun updateProfile(name: String, colorHex: String) {
        viewModelScope.launch { prefsRepo.setProfile(name, colorHex) }
    }

    fun updateProfilePhoto(uri: Uri?) {
        viewModelScope.launch {
            if (uri == null) {
                withContext(Dispatchers.IO) {
                    File(app.filesDir, "profile_avatar.jpg").delete()
                }
                prefsRepo.setProfileImagePath("")
                return@launch
            }
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val input = app.contentResolver.openInputStream(uri) ?: return@runCatching null
                    val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
                    val maxDim = 512f
                    val scale = minOf(maxDim / decoded.width, maxDim / decoded.height, 1f)
                    val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                    val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                    val scaled = if (scale < 1f) {
                        Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                    } else {
                        decoded
                    }
                    val outFile = File(app.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                    app.filesDir.listFiles { f -> f.name.startsWith("profile_avatar") }?.forEach { it.delete() }
                    FileOutputStream(outFile).use { fos ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                    }
                    if (scaled !== decoded) decoded.recycle()
                    decoded.recycle()
                    outFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                prefsRepo.setProfileImagePath(savedPath)
            } else {
                errorMessage.value = "Gagal memuat foto profil"
            }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }

    fun toggleNotificationPackage(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.enabledNotifPackages
            val updated = if (packageName in current) current - packageName else current + packageName
            prefsRepo.setEnabledNotificationPackages(updated)
        }
    }

    fun parseVoiceText(rawText: String): ParsedVoiceTransaction {
        val current = uiState.value
        return VoiceTransactionParser.parse(rawText, current.wallets, current.categories)
    }

    fun saveNewTransaction(
        type: TransactionType,
        amount: Long,
        walletId: String,
        destinationWalletId: String?,
        adminFee: Long,
        categoryId: String?,
        note: String,
        source: TransactionSource = TransactionSource.MANUAL,
    ) {
        viewModelScope.launch {
            runCatching {
                walletRepo.recordTransaction(
                    type = type,
                    amount = amount,
                    walletId = walletId,
                    destinationWalletId = destinationWalletId,
                    adminFee = adminFee,
                    categoryId = categoryId,
                    source = source,
                    status = ConfirmationStatus.CONFIRMED,
                    note = note,
                )
            }.onFailure { errorMessage.value = it.message ?: "Gagal menyimpan transaksi" }
        }
    }

    fun updateExistingTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            runCatching { walletRepo.updateTransaction(tx) }
                .onFailure { errorMessage.value = it.message ?: "Gagal memperbarui transaksi" }
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            runCatching { walletRepo.deleteTransaction(id) }
                .onFailure { errorMessage.value = it.message ?: "Gagal menghapus transaksi" }
        }
    }

    fun saveWallet(
        existing: WalletEntity?,
        name: String,
        type: WalletType,
        scope: FinanceScope,
        balance: Long,
        colorHex: String,
    ) {
        viewModelScope.launch {
            runCatching {
                if (existing == null) {
                    walletRepo.createWallet(name, type, scope, balance, colorHex, type.name.lowercase())
                } else {
                    walletRepo.updateWallet(
                        existing.copy(
                            name = name,
                            type = type,
                            scope = scope,
                            balance = balance,
                            colorHex = colorHex,
                        ),
                    )
                }
            }.onFailure { errorMessage.value = it.message ?: "Gagal menyimpan wallet" }
        }
    }

    fun removeWallet(id: String) {
        viewModelScope.launch {
            runCatching { walletRepo.archiveOrDeleteWallet(id) }
                .onFailure { errorMessage.value = it.message ?: "Gagal menghapus wallet" }
        }
    }

    fun createCategory(name: String, type: TransactionType) {
        viewModelScope.launch {
            runCatching {
                val color = if (type == TransactionType.EXPENSE) "#C21833" else "#4D45C7"
                val bg = if (type == TransactionType.EXPENSE) "#FCEBE9" else "#EFEBFE"
                walletRepo.createCategory(name, type, "tag", color, bg)
            }.onFailure { errorMessage.value = it.message ?: "Gagal menambah kategori" }
        }
    }
}
