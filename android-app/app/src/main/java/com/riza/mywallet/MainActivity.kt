package com.riza.mywallet

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.domain.parser.ParsedVoiceTransaction
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.MainViewModel
import com.riza.mywallet.ui.components.LiquidGlassBackground
import com.riza.mywallet.ui.components.TransactionEditorSheet
import com.riza.mywallet.ui.components.VoiceInputSheet
import com.riza.mywallet.ui.screens.AnalyticsScreen
import com.riza.mywallet.ui.screens.HomeScreen
import com.riza.mywallet.ui.screens.SplashLoadingScreen
import com.riza.mywallet.ui.screens.TransactionsScreen
import com.riza.mywallet.ui.screens.WalletsScreen
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.theme.MyWalletTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsState()
            val useDark = if (state.followSystemTheme) isSystemInDarkTheme() else state.darkMode

            LaunchedEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
            }

            var minSplashDone by remember { mutableStateOf(false) }

            val notifPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                delay(750)
                minSplashDone = true
            }

            val showMain = state.isLoaded && minSplashDone

            MyWalletTheme(darkTheme = useDark) {
                Crossfade(
                    targetState = showMain,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                    label = "splash_crossfade",
                ) { ready ->
                    if (!ready) {
                        SplashLoadingScreen()
                    } else {
                        MyWalletAppScaffold(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Outlined.Home),
    TRANSACTIONS("Transaksi", Icons.AutoMirrored.Outlined.ReceiptLong),
    ANALYTICS("Analitik", Icons.Outlined.Analytics),
    WALLETS("Dompet", Icons.Outlined.AccountBalanceWallet),
}

@Composable
private fun MyWalletAppScaffold(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    val palette = LocalMyWalletPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showTxSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var voiceDraft by remember { mutableStateOf<ParsedVoiceTransaction?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val msg = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearError()
    }

    val openNewTx = {
        editingTx = null
        voiceDraft = null
        showTxSheet = true
    }
    val openEditTx: (TransactionEntity) -> Unit = { tx ->
        editingTx = tx
        voiceDraft = null
        showTxSheet = true
    }

    LiquidGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                val activeTab = MainTab.entries[selectedTab]
                AnimatedVisibility(
                    visible = state.wallets.isNotEmpty() &&
                        activeTab != MainTab.HOME &&
                        activeTab != MainTab.WALLETS,
                    enter = scaleIn(tween(200)) + fadeIn(tween(200)),
                    exit = scaleOut(tween(140)) + fadeOut(tween(140)),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FloatingActionButton(
                            onClick = { showVoiceSheet = true },
                            containerColor = palette.surfaceCard,
                            contentColor = palette.textMain,
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = "Catat lewat suara")
                        }
                        ExtendedFloatingActionButton(
                            onClick = openNewTx,
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary,
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text("Catat") },
                        )
                    }
                }
            },
            bottomBar = {
                FloatingPillBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                )
            },
        ) { innerPadding ->
            val contentModifier = Modifier.padding(
                top = innerPadding.calculateTopPadding(),
            )
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState > initialState
                    val enter = slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    ) { width ->
                        if (forward) width / 12 else -width / 12
                    } + fadeIn(tween(200, easing = FastOutSlowInEasing))
                    val exit = fadeOut(tween(130, easing = FastOutSlowInEasing))
                    enter togetherWith exit
                },
                label = "tab_transition",
            ) { tabIdx ->
                when (MainTab.entries[tabIdx]) {
                    MainTab.HOME -> HomeScreen(
                        state = state,
                        onScopeChange = viewModel::setScopeFilter,
                        onAddWorkspace = viewModel::addWorkspace,
                        onRenameWorkspace = viewModel::renameWorkspace,
                        onDeleteWorkspace = viewModel::deleteWorkspace,
                        onPrevPeriod = { viewModel.shiftPeriod(-1) },
                        onNextPeriod = { viewModel.shiftPeriod(1) },
                        onTransactionClick = openEditTx,
                        onQuickAdd = openNewTx,
                        onQuickVoice = { showVoiceSheet = true },
                        onOpenWallets = { selectedTab = MainTab.WALLETS.ordinal },
                        onOpenTransactions = { selectedTab = MainTab.TRANSACTIONS.ordinal },
                        onThemeChange = viewModel::setThemePreference,
                        onToggleNotifPackage = viewModel::toggleNotificationPackage,
                        onUpdateProfile = viewModel::updateProfile,
                        onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                        modifier = contentModifier,
                    )
                    MainTab.TRANSACTIONS -> TransactionsScreen(
                        state = state,
                        onPeriodModeChange = viewModel::setPeriodMode,
                        onPrevPeriod = { viewModel.shiftPeriod(-1) },
                        onNextPeriod = { viewModel.shiftPeriod(1) },
                        onResetPeriod = viewModel::resetPeriod,
                        onWalletFilterChange = viewModel::setWalletFilter,
                        onCategoryFilterChange = viewModel::setCategoryFilter,
                        onTransactionClick = openEditTx,
                        modifier = contentModifier,
                    )
                    MainTab.ANALYTICS -> AnalyticsScreen(
                        state = state,
                        modifier = contentModifier,
                    )
                    MainTab.WALLETS -> WalletsScreen(
                        state = state,
                        onSaveWallet = viewModel::saveWallet,
                        onRemoveWallet = viewModel::removeWallet,
                        onAddWorkspace = viewModel::addWorkspace,
                        onRenameWorkspace = viewModel::renameWorkspace,
                        onDeleteWorkspace = viewModel::deleteWorkspace,
                        onAddWalletType = viewModel::addWalletType,
                        onRenameWalletType = viewModel::renameWalletType,
                        onDeleteWalletType = viewModel::deleteWalletType,
                        modifier = contentModifier,
                    )
                }
            }
        }
    }

    if (showVoiceSheet) {
        VoiceInputSheet(
            onDismiss = { showVoiceSheet = false },
            onParseText = { spoken ->
                voiceDraft = viewModel.parseVoiceText(spoken)
                editingTx = null
                showTxSheet = true
            },
        )
    }

    if (showTxSheet) {
        TransactionEditorSheet(
            editing = editingTx,
            voiceDraft = voiceDraft,
            wallets = state.wallets,
            categories = state.categories,
            workspaceNames = state.workspaces.associate { it.id to it.name },
            onDismiss = {
                showTxSheet = false
                voiceDraft = null
            },
            onSaveNew = viewModel::saveNewTransaction,
            onUpdateExisting = viewModel::updateExistingTransaction,
            onDeleteExisting = viewModel::deleteTransaction,
            onCreateCategory = viewModel::createCategory,
        )
    }
}

@Composable
private fun FloatingPillBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(999.dp),
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.35f),
                )
                .clip(RoundedCornerShape(999.dp))
                .background(palette.navCapsuleBg)
                .border(1.dp, palette.navCapsuleRim, RoundedCornerShape(999.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEachIndexed { idx, tab ->
                val selected = selectedTab == idx
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.94f else 1f,
                    animationSpec = tween(durationMillis = 80),
                    label = "nav_press_scale",
                )
                val pillWidth by animateDpAsState(
                    targetValue = if (selected) 114.dp else 46.dp,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    label = "nav_pill_width",
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) Color.White else Color.Transparent,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "nav_pill_bg",
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) Color(0xFF121318) else Color.White.copy(alpha = 0.72f),
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    label = "nav_content_tint",
                )
                val labelAlpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = tween(durationMillis = if (selected) 220 else 100),
                    label = "nav_label_alpha",
                )

                Row(
                    modifier = Modifier
                        .width(pillWidth)
                        .height(42.dp)
                        .scale(pressScale)
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                        ) { onSelectTab(idx) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp),
                    )
                    if (pillWidth > 62.dp) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = contentTint.copy(alpha = labelAlpha),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
