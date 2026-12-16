package com.riza.mywallet.ui.screens

import android.content.ComponentName
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.FinanceWorkspace
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.data.model.WalletType
import com.riza.mywallet.domain.parser.TargetFinanceApps
import com.riza.mywallet.service.MyWalletNotificationListener
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.components.LiquidGlassCircleButton
import com.riza.mywallet.ui.components.LiquidGlassSurface
import com.riza.mywallet.ui.theme.AccentOcean
import com.riza.mywallet.ui.theme.HeroCardEnd
import com.riza.mywallet.ui.theme.HeroCardMid
import com.riza.mywallet.ui.theme.HeroCardStart
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.theme.PeekAmberEnd
import com.riza.mywallet.ui.theme.PeekAmberStart
import com.riza.mywallet.ui.theme.PeekAmberText
import com.riza.mywallet.ui.util.PeriodUtils
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

@Composable
private fun rememberAnimatedAmount(target: Long): Long {
    val animated by animateFloatAsState(
        targetValue = target.toFloat(),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "amount_roll",
    )
    return animated.roundToLong()
}

@Composable
fun HomeScreen(
    state: MainUiState,
    onScopeChange: (FinanceScope?) -> Unit,
    onAddWorkspace: (String) -> Unit,
    onRenameWorkspace: (id: String, newName: String) -> Unit,
    onDeleteWorkspace: (id: String) -> Unit,
    onPrevPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onQuickAdd: () -> Unit,
    onQuickVoice: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenTransactions: () -> Unit,
    onThemeChange: (followSystem: Boolean, darkMode: Boolean) -> Unit,
    onToggleNotifPackage: (String) -> Unit,
    onUpdateProfile: (name: String, colorHex: String) -> Unit,
    onUpdateProfilePhoto: (Uri?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMyWalletPalette.current
    val walletNames = state.wallets.associate { it.id to it.name }
    val categoryNames = state.categories.associate { it.id to it.name }
    val workspaceNames = state.workspaces.associate { it.id to it.name }
    val walletTypeNames = state.walletTypes.associate { it.id to it.name }

    val filteredWallets = remember(state.wallets, state.scopeFilter) {
        if (state.scopeFilter == null) state.wallets
        else state.wallets.filter { it.scope == state.scopeFilter }
    }

    val heroAmount = rememberAnimatedAmount(filteredWallets.sumOf { it.balance })
    val animExpense = rememberAnimatedAmount(state.periodExpense)
    val animIncome = rememberAnimatedAmount(state.periodIncome)

    var showScopeMenu by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    val avatarColor = remember(state.profileColorHex) {
        parseWalletColor(state.profileColorHex) ?: AccentOcean
    }
    val profileBitmap = remember(state.profileImagePath) {
        if (state.profileImagePath.isNotBlank() && File(state.profileImagePath).exists()) {
            runCatching { BitmapFactory.decodeFile(state.profileImagePath)?.asImageBitmap() }.getOrNull()
        } else {
            null
        }
    }

    val listState = rememberLazyListState()
    val scrollParallax by remember {
        derivedStateOf {
            when (listState.firstVisibleItemIndex) {
                0 -> listState.firstVisibleItemScrollOffset.toFloat()
                1 -> 260f + listState.firstVisibleItemScrollOffset.toFloat()
                else -> 520f
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top bar + Greeting Header (with subtle parallax motion)
        item {
            Column(
                modifier = Modifier.graphicsLayer {
                    translationY = -scrollParallax * 0.18f
                    alpha = (1f - scrollParallax / 320f).coerceIn(0.35f, 1f)
                },
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidGlassCircleButton(onClick = { showScopeMenu = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreHoriz,
                            contentDescription = "Menu dan pengaturan",
                            tint = palette.textMain,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LiquidGlassCircleButton(
                            onClick = {
                                onThemeChange(false, !palette.isDark)
                            },
                        ) {
                            Icon(
                                imageVector = if (palette.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (palette.isDark) "Aktifkan mode terang" else "Aktifkan mode gelap",
                                tint = palette.textMain,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        LiquidGlassCircleButton(onClick = onOpenTransactions) {
                            Box(
                                modifier = Modifier.size(22.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifikasi dan transaksi perlu konfirmasi",
                                    tint = palette.textMain,
                                    modifier = Modifier.size(20.dp),
                                )
                                if (state.pendingReviewTransactions.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.expense),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(avatarColor)
                                .border(1.5.dp, palette.glassRimStart, CircleShape)
                                .clickable { showProfileSheet = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (profileBitmap != null) {
                                Image(
                                    bitmap = profileBitmap,
                                    contentDescription = "Foto profil ${state.profileName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(
                                    text = state.profileName.firstOrNull()?.uppercase() ?: "R",
                                    color = if (avatarColor.luminance() > 0.56f) PeekAmberText else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Halo, ${state.profileName}!",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = palette.textMain,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Kelola saldo dan pengeluaranmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted,
                        )
                        if (state.scopeFilter != null) {
                            Text(
                                text = workspaceNames[state.scopeFilter.id] ?: state.scopeFilter.id,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentOcean,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(AccentOcean.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        // Stacked Balance Cards + Add Card Button (with layered parallax)
        item {
            StackedBalanceCards(
                heroAmount = heroAmount,
                periodIncome = animIncome,
                periodExpense = animExpense,
                wallets = filteredWallets,
                scopeFilter = state.scopeFilter,
                workspaceNames = workspaceNames,
                walletTypeNames = walletTypeNames,
                scrollParallax = scrollParallax,
                onCardClick = onOpenWallets,
                onAddCardClick = onOpenWallets,
            )
        }

        // Quick Actions Floating Glass Card
        item {
            QuickActionsCard(
                onCatat = onQuickAdd,
                onSuara = onQuickVoice,
                onTransaksi = onOpenTransactions,
                onDompet = onOpenWallets,
            )
        }

        // Pending Review Section (only when auto-tracked transactions need confirmation)
        if (state.pendingReviewTransactions.isNotEmpty()) {
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Perlu Konfirmasi (${state.pendingReviewTransactions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.expense,
                        )
                        state.pendingReviewTransactions.forEachIndexed { index, tx ->
                            if (index > 0) {
                                HorizontalDivider(color = palette.border.copy(alpha = 0.45f))
                            }
                            ExpenseGlassRow(
                                transaction = tx,
                                walletName = walletNames[tx.walletId] ?: "Wallet",
                                destinationWalletName = tx.destinationWalletId?.let { walletNames[it] },
                                categoryName = tx.categoryId?.let { categoryNames[it] },
                                onClick = { onTransactionClick(tx) },
                            )
                        }
                    }
                }
            }
        }

        // Expenses / Recent Transactions Glass Card
        item {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.border),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pengeluaran & Riwayat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                        )
                        Text(
                            text = "Lihat Semua",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = palette.textMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onOpenTransactions)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    // Compact period switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = "Periode sebelumnya",
                                tint = palette.textMuted,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onPrevPeriod)
                                    .padding(4.dp),
                            )
                            Text(
                                text = state.periodLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textBody,
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Periode berikutnya",
                                tint = palette.textMuted,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onNextPeriod)
                                    .padding(4.dp),
                            )
                        }
                        Text(
                            text = "${state.transactions.size} transaksi",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                        )
                    }

                    if (state.transactions.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = "Belum ada transaksi pada ${state.periodLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textMain,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Ketuk Catat atau Suara di atas untuk mulai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        val visibleTransactions = state.transactions.take(8)
                        visibleTransactions.forEachIndexed { index, tx ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = palette.border.copy(alpha = 0.4f),
                                    modifier = Modifier.padding(vertical = 2.dp),
                                )
                            }
                            ExpenseGlassRow(
                                transaction = tx,
                                walletName = walletNames[tx.walletId] ?: "Wallet",
                                destinationWalletName = tx.destinationWalletId?.let { walletNames[it] },
                                categoryName = tx.categoryId?.let { categoryNames[it] },
                                onClick = { onTransactionClick(tx) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showScopeMenu) {
        DashboardMenuSheet(
            selectedScope = state.scopeFilter,
            wallets = state.wallets,
            workspaces = state.workspaces,
            followSystemTheme = state.followSystemTheme,
            darkMode = state.darkMode,
            enabledNotifPackages = state.enabledNotifPackages,
            onSelectScope = {
                onScopeChange(it)
                showScopeMenu = false
            },
            onAddWorkspace = onAddWorkspace,
            onRenameWorkspace = onRenameWorkspace,
            onDeleteWorkspace = onDeleteWorkspace,
            onThemeChange = onThemeChange,
            onToggleNotifPackage = onToggleNotifPackage,
            onOpenProfile = {
                showScopeMenu = false
                showProfileSheet = true
            },
            onOpenWallets = {
                showScopeMenu = false
                onOpenWallets()
            },
            onDismiss = { showScopeMenu = false },
        )
    }

    if (showProfileSheet) {
        ProfileEditorSheet(
            currentName = state.profileName,
            currentColorHex = state.profileColorHex,
            currentImagePath = state.profileImagePath,
            onSave = { newName, newColor ->
                onUpdateProfile(newName, newColor)
                showProfileSheet = false
            },
            onPhotoPicked = onUpdateProfilePhoto,
            onDismiss = { showProfileSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DashboardMenuSheet(
    selectedScope: FinanceScope?,
    wallets: List<WalletEntity>,
    workspaces: List<FinanceWorkspace>,
    followSystemTheme: Boolean,
    darkMode: Boolean,
    enabledNotifPackages: Set<String>,
    onSelectScope: (FinanceScope?) -> Unit,
    onAddWorkspace: (String) -> Unit,
    onRenameWorkspace: (id: String, newName: String) -> Unit,
    onDeleteWorkspace: (id: String) -> Unit,
    onThemeChange: (followSystem: Boolean, darkMode: Boolean) -> Unit,
    onToggleNotifPackage: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWallets: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalMyWalletPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val enabledListeners = Settings.Secure.getString(
        context.contentResolver,
        "enabled_notification_listeners",
    ).orEmpty()
    val listenerName = ComponentName(context, MyWalletNotificationListener::class.java).flattenToString()
    val hasNotifPermission = enabledListeners.contains(listenerName)

    var showWorkspaceDialog by remember { mutableStateOf(false) }
    var editingWorkspace by remember { mutableStateOf<FinanceWorkspace?>(null) }
    var workspaceNameInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ruang Keuangan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                )
                TextButton(
                    onClick = {
                        editingWorkspace = null
                        workspaceNameInput = ""
                        showWorkspaceDialog = true
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah")
                }
            }

            // "Semua Ruang" card
            val allActive = selectedScope == null
            val totalAll = wallets.sumOf { it.balance }
            LiquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                shadowElevation = if (allActive) 6.dp else 2.dp,
                containerColor = if (allActive) AccentOcean.copy(alpha = 0.14f) else palette.surfaceGlass,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectScope(null) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (allActive) AccentOcean else palette.surfaceSubtle),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = if (allActive) Color.White else palette.textMain,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Semua Ruang",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                            )
                            Text(
                                text = "${wallets.size} dompet · ${PeriodUtils.formatRupiah(totalAll)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }

                    if (allActive) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(AccentOcean),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Aktif",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            // Dynamic user-managed workspaces
            workspaces.forEach { ws ->
                val scopeObj = ws.toScope()
                val active = selectedScope?.id == ws.id
                val wsWallets = wallets.filter { it.scope.id == ws.id }
                val wsTotal = wsWallets.sumOf { it.balance }
                val wsIcon = if (ws.id == "PERSONAL") Icons.Outlined.Person else Icons.Outlined.BusinessCenter

                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = if (active) 6.dp else 2.dp,
                    containerColor = if (active) AccentOcean.copy(alpha = 0.14f) else palette.surfaceGlass,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectScope(scopeObj) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (active) AccentOcean else palette.surfaceSubtle),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = wsIcon,
                                    contentDescription = null,
                                    tint = if (active) Color.White else palette.textMain,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = ws.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${wsWallets.size} dompet · ${PeriodUtils.formatRupiah(wsTotal)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Ubah nama ${ws.name}",
                                tint = palette.textMuted,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        editingWorkspace = ws
                                        workspaceNameInput = ws.name
                                        showWorkspaceDialog = true
                                    }
                                    .padding(6.dp),
                            )
                            if (workspaces.size > 1) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus ${ws.name}",
                                    tint = palette.expense,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { onDeleteWorkspace(ws.id) }
                                        .padding(6.dp),
                                )
                            }
                            if (active) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(AccentOcean),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Aktif",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textMain,
            )

            // Theme Mode Segmented Control
            LiquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Tema Tampilan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMain,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceSubtle)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf(
                            Triple(true, darkMode, "Sistem") to followSystemTheme,
                            Triple(false, false, "Terang") to (!followSystemTheme && !darkMode),
                            Triple(false, true, "Gelap") to (!followSystemTheme && darkMode),
                        ).forEach { (cfg, selected) ->
                            val (follow, dark, label) = cfg
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) palette.surfaceCard else Color.Transparent)
                                    .clickable { onThemeChange(follow, dark) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.textMain else palette.textMuted,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenProfile),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = AccentOcean,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Edit Profil",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMain,
                        )
                    }
                }

                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenWallets),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = AccentOcean,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Kelola Dompet",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMain,
                        )
                    }
                }
            }

            // Auto-Tracking Notifikasi (moved from WalletsScreen)
            LiquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Tracking Notifikasi",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                            )
                            Text(
                                text = if (hasNotifPermission) "Izin Akses Notifikasi Aktif" else "Perlu Izin Akses Notifikasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasNotifPermission) palette.income else palette.expense,
                            )
                        }
                        TextButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
                                )
                            },
                        ) {
                            Text(if (hasNotifPermission) "Atur" else "Aktifkan")
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TargetFinanceApps.ALL.forEach { appInfo ->
                            val active = appInfo.packageName in enabledNotifPackages
                            FilterChip(
                                selected = active,
                                onClick = { onToggleNotifPackage(appInfo.packageName) },
                                label = { Text(appInfo.displayName) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWorkspaceDialog) {
        AlertDialog(
            onDismissRequest = { showWorkspaceDialog = false },
            title = {
                Text(if (editingWorkspace == null) "Tambah Ruang Keuangan" else "Ubah Nama Ruang")
            },
            text = {
                OutlinedTextField(
                    value = workspaceNameInput,
                    onValueChange = { workspaceNameInput = it },
                    label = { Text("Nama ruang (misal: Bisnis, Keluarga, Tabungan)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = workspaceNameInput.trim()
                        if (trimmed.isNotEmpty()) {
                            val target = editingWorkspace
                            if (target == null) {
                                onAddWorkspace(trimmed)
                            } else {
                                onRenameWorkspace(target.id, trimmed)
                            }
                            showWorkspaceDialog = false
                        }
                    },
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showWorkspaceDialog = false }) { Text("Batal") }
            },
        )
    }
}

private val PROFILE_COLOR_PRESETS = listOf(
    "#0A84FF", // Ocean Blue
    "#1E293B", // Titanium Slate
    "#FFD85C", // Amber Gold
    "#10B981", // Emerald
    "#14B8A6", // Teal
    "#F43F5E", // Rose
    "#F97316", // Orange
    "#27272A", // Charcoal
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileEditorSheet(
    currentName: String,
    currentColorHex: String,
    currentImagePath: String,
    onSave: (name: String, colorHex: String) -> Unit,
    onPhotoPicked: (Uri?) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(currentName) { mutableStateOf(currentName) }
    var colorHex by remember(currentColorHex) { mutableStateOf(currentColorHex) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

    val previewColor = parseWalletColor(colorHex) ?: AccentOcean
    val previewBitmap = remember(currentImagePath) {
        if (currentImagePath.isNotBlank() && File(currentImagePath).exists()) {
            runCatching { BitmapFactory.decodeFile(currentImagePath)?.asImageBitmap() }.getOrNull()
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Profil Pengguna",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.textMain,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(previewColor)
                        .border(2.dp, palette.glassRimStart, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Preview foto profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = name.trim().firstOrNull()?.uppercase() ?: "R",
                            color = if (previewColor.luminance() > 0.56f) PeekAmberText else Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (previewBitmap == null) "Pilih Foto" else "Ganti Foto")
                    }

                    if (previewBitmap != null) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onPhotoPicked(null) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = palette.expense,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Hapus foto",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.expense,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Panggilan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Warna Avatar",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.textMain,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PROFILE_COLOR_PRESETS.forEach { preset ->
                    val c = parseWalletColor(preset) ?: AccentOcean
                    val selected = colorHex.equals(preset, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) palette.textMain else palette.border,
                                shape = CircleShape,
                            )
                            .clickable { colorHex = preset },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Terpilih",
                                tint = if (c.luminance() > 0.56f) PeekAmberText else Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(name, colorHex) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentOcean,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Simpan Profil",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}

private data class DeckCardItem(
    val title: String,
    val subtitle: String,
    val badge: String,
    val amount: Long,
    val ownerLabel: String,
    val gradient: List<Color>,
    val contentColor: Color,
    val isSummary: Boolean,
)

private fun parseWalletColor(hex: String): Color? = runCatching {
    val clean = hex.trim().removePrefix("#")
    if (clean.length == 6) Color(("FF$clean").toLong(16))
    else if (clean.length == 8) Color(clean.toLong(16))
    else null
}.getOrNull()

private fun cardColorsForWallet(wallet: WalletEntity, index: Int): Pair<List<Color>, Color> {
    val parsed = parseWalletColor(wallet.colorHex)
    if (parsed == null) {
        return if (index % 2 == 0) {
            listOf(PeekAmberStart, PeekAmberEnd) to PeekAmberText
        } else {
            listOf(HeroCardStart, HeroCardMid, HeroCardEnd) to Color.White
        }
    }

    // Honor the exact wallet color chosen by the user
    if (wallet.colorHex.equals("#FFD85C", ignoreCase = true) ||
        wallet.colorHex.equals("#F9D938", ignoreCase = true)
    ) {
        return listOf(PeekAmberStart, PeekAmberEnd) to PeekAmberText
    }

    val darker = Color(
        red = (parsed.red * 0.72f).coerceIn(0f, 1f),
        green = (parsed.green * 0.72f).coerceIn(0f, 1f),
        blue = (parsed.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f,
    )
    val lighter = Color(
        red = (parsed.red + (1f - parsed.red) * 0.16f).coerceIn(0f, 1f),
        green = (parsed.green + (1f - parsed.green) * 0.16f).coerceIn(0f, 1f),
        blue = (parsed.blue + (1f - parsed.blue) * 0.16f).coerceIn(0f, 1f),
        alpha = 1f,
    )
    val textColor = if (parsed.luminance() > 0.56f) PeekAmberText else Color.White
    return listOf(lighter, parsed, darker) to textColor
}

private fun WalletType.shortLabel(): String = when (this) {
    WalletType.CASH -> "Cash"
    WalletType.BANK -> "Bank"
    WalletType.E_WALLET -> "E-Wallet"
    WalletType.SAVINGS -> "Tabungan"
    WalletType.BUSINESS_CAPITAL -> "Modal Bisnis"
    else -> id
}

@Composable
private fun StackedBalanceCards(
    heroAmount: Long,
    periodIncome: Long,
    periodExpense: Long,
    wallets: List<WalletEntity>,
    scopeFilter: FinanceScope?,
    workspaceNames: Map<String, String>,
    walletTypeNames: Map<String, String>,
    scrollParallax: Float,
    onCardClick: () -> Unit,
    onAddCardClick: () -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    val scope = rememberCoroutineScope()

    val deck = remember(wallets, heroAmount, scopeFilter, workspaceNames, walletTypeNames) {
        val summaryCard = DeckCardItem(
            title = if (scopeFilter == null) {
                "Total Saldo"
            } else {
                "Saldo ${workspaceNames[scopeFilter.id] ?: scopeFilter.id}"
            },
            subtitle = "MyWallet",
            badge = "${wallets.size} dompet aktif",
            amount = heroAmount,
            ownerLabel = "Semua Dompet",
            gradient = listOf(HeroCardStart, HeroCardMid, HeroCardEnd),
            contentColor = Color.White,
            isSummary = true,
        )
        val walletCards = wallets.mapIndexed { idx, w ->
            val (grad, textCol) = cardColorsForWallet(w, idx)
            DeckCardItem(
                title = "Saldo ${w.name}",
                subtitle = w.name,
                badge = walletTypeNames[w.type.id] ?: w.type.shortLabel(),
                amount = w.balance,
                ownerLabel = workspaceNames[w.scope.id] ?: w.scope.id,
                gradient = grad,
                contentColor = textCol,
                isSummary = false,
            )
        }
        listOf(summaryCard) + walletCards
    }

    var activeIndex by remember { mutableIntStateOf(0) }
    var lastDirection by remember { mutableIntStateOf(1) }
    val dragOffsetY = remember { Animatable(0f) }

    LaunchedEffect(deck.size) {
        if (activeIndex >= deck.size) activeIndex = 0
    }

    val safeIndex = activeIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))
    val frontCard = deck[safeIndex]
    val backCard = if (deck.size > 1) deck[(safeIndex + 1) % deck.size] else frontCard
    val cardShadow by animateColorAsState(
        targetValue = if (palette.isDark) Color.Black.copy(alpha = 0.55f) else frontCard.gradient.last().copy(alpha = 0.26f),
        animationSpec = tween(durationMillis = 320),
        label = "card_shadow",
    )

    val backBgStart by animateColorAsState(
        targetValue = backCard.gradient.first(),
        animationSpec = tween(durationMillis = 300),
        label = "back_card_start",
    )
    val backBgEnd by animateColorAsState(
        targetValue = backCard.gradient.last(),
        animationSpec = tween(durationMillis = 300),
        label = "back_card_end",
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        // Back stacked card peeking at top (tap to switch to next card, layered parallax)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .graphicsLayer {
                    translationY = scrollParallax * 0.14f
                    val s = 1f - (scrollParallax / 2600f).coerceIn(0f, 0.04f)
                    scaleX = s
                    scaleY = s
                }
                .height(92.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(colors = listOf(backBgStart, backBgEnd)))
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .clickable {
                    if (deck.size > 1) {
                        lastDirection = 1
                        activeIndex = (safeIndex + 1) % deck.size
                    }
                }
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Crossfade(
                targetState = backCard,
                animationSpec = tween(durationMillis = 240),
                label = "back_card_content",
            ) { peek ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(peek.contentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = peek.contentColor,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = peek.subtitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = peek.contentColor,
                        )
                    }
                    Text(
                        text = PeriodUtils.formatRupiah(peek.amount),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = peek.contentColor.copy(alpha = 0.88f),
                    )
                }
            }
        }

        // Front swipeable Liquid Glass Card with physical drag & spring shuffle
        AnimatedContent(
            targetState = safeIndex,
            transitionSpec = {
                val enter = slideInVertically(
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { h ->
                    if (lastDirection >= 0) (h * 0.45f).toInt() else -(h * 0.45f).toInt()
                } + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                ) + fadeIn(tween(240))

                val exit = slideOutVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                ) { h ->
                    if (lastDirection >= 0) -(h * 0.35f).toInt() else (h * 0.35f).toInt()
                } + scaleOut(
                    targetScale = 0.90f,
                    animationSpec = tween(200),
                ) + fadeOut(tween(180))

                enter togetherWith exit
            },
            label = "wallet_card_swipe",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 46.dp)
                .graphicsLayer {
                    val drag = dragOffsetY.value
                    val progress = (abs(drag) / 140f).coerceIn(0f, 1f)
                    val scrollScale = 1f - (scrollParallax / 3000f).coerceIn(0f, 0.025f)
                    translationY = drag + (scrollParallax * 0.04f)
                    scaleX = (1f - (progress * 0.05f)) * scrollScale
                    scaleY = (1f - (progress * 0.05f)) * scrollScale
                    rotationX = -(drag / 28f).coerceIn(-5f, 5f)
                }
                .pointerInput(deck.size) {
                    if (deck.size <= 1) return@pointerInput
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val next = (dragOffsetY.value + dragAmount).coerceIn(-130f, 130f)
                                dragOffsetY.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            val currentOffset = dragOffsetY.value
                            scope.launch {
                                if (currentOffset < -38f) {
                                    lastDirection = 1
                                    activeIndex = (safeIndex + 1) % deck.size
                                } else if (currentOffset > 38f) {
                                    lastDirection = -1
                                    activeIndex = (safeIndex - 1 + deck.size) % deck.size
                                }
                                dragOffsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.78f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                dragOffsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        },
                    )
                },
        ) { idx ->
            val card = deck[idx.coerceIn(0, (deck.size - 1).coerceAtLeast(0))]
            val fg = card.contentColor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = cardShadow,
                        spotColor = cardShadow,
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(colors = card.gradient))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.14f),
                            ),
                        ),
                        shape = RoundedCornerShape(28.dp),
                    )
                    .clickable(onClick = onCardClick)
                    .padding(horizontal = 22.dp, vertical = 20.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = card.subtitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                            if (deck.size > 1) {
                                Text(
                                    text = "${idx + 1}/${deck.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(fg.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = card.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = fg.copy(alpha = 0.85f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = fg.copy(alpha = 0.80f),
                            )
                            Text(
                                text = PeriodUtils.formatRupiah(card.amount),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = fg,
                            )
                        }
                        if (card.isSummary) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "+${PeriodUtils.formatRupiah(periodIncome)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFD1FAE5),
                                )
                                Text(
                                    text = "-${PeriodUtils.formatRupiah(periodExpense)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFEE2E2),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = if (card.isSummary) "Geser atas/bawah" else "Ruang",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.72f),
                            )
                            Text(
                                text = card.ownerLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = fg,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF0E0F14))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                                .clickable(role = Role.Button, onClick = onAddCardClick)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = Color(0xFF0E0F14),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = "Tambah Kartu",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsCard(
    onCatat: () -> Unit,
    onSuara: () -> Unit,
    onTransaksi: () -> Unit,
    onDompet: () -> Unit,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuickActionItem(
                icon = Icons.Outlined.Add,
                label = "Catat",
                onClick = onCatat,
            )
            QuickActionItem(
                icon = Icons.Outlined.Mic,
                label = "Suara",
                onClick = onSuara,
            )
            QuickActionItem(
                icon = Icons.Outlined.SwapHoriz,
                label = "Riwayat",
                onClick = onTransaksi,
            )
            QuickActionItem(
                icon = Icons.Outlined.AccountBalanceWallet,
                label = "Dompet",
                onClick = onDompet,
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "quick_action_scale",
    )

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(palette.surfaceSubtle.copy(alpha = if (palette.isDark) 0.85f else 0.9f))
                .border(1.dp, palette.glassRimStart.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.textMain,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = palette.textBody,
        )
    }
}

@Composable
private fun ExpenseGlassRow(
    transaction: TransactionEntity,
    walletName: String,
    destinationWalletName: String?,
    categoryName: String?,
    onClick: () -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    val (icon, tint, bg) = when (transaction.type) {
        TransactionType.EXPENSE -> Triple(Icons.Outlined.ArrowUpward, palette.expense, palette.expenseBg)
        TransactionType.INCOME -> Triple(Icons.Outlined.ArrowDownward, palette.income, palette.incomeBg)
        TransactionType.TRANSFER -> Triple(Icons.Outlined.SwapHoriz, palette.mint, palette.mintBg)
    }

    val title = when {
        transaction.note.isNotBlank() -> transaction.note
        transaction.type == TransactionType.TRANSFER ->
            "Transfer ke ${destinationWalletName ?: "Wallet"}"
        !categoryName.isNullOrBlank() -> categoryName
        else -> "Transaksi"
    }

    val subLabel = buildString {
        append(walletName)
        if (transaction.type == TransactionType.TRANSFER && destinationWalletName != null) {
            append(" -> ")
            append(destinationWalletName)
        } else if (!categoryName.isNullOrBlank() && transaction.note.isNotBlank()) {
            append(" · ")
            append(categoryName)
        }
        append(" · ")
        append(PeriodUtils.formatTxDateTime(transaction.occurredAt))
    }

    val amountText = when (transaction.type) {
        TransactionType.EXPENSE -> "-${PeriodUtils.formatRupiah(transaction.amount)}"
        TransactionType.INCOME -> "+${PeriodUtils.formatRupiah(transaction.amount)}"
        TransactionType.TRANSFER -> PeriodUtils.formatRupiah(transaction.amount)
    }
    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> palette.expense
        TransactionType.INCOME -> palette.income
        TransactionType.TRANSFER -> palette.mint
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "expense_row_scale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.textMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = amountText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = amountColor,
        )
    }
}
