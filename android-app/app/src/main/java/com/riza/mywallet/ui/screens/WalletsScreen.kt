package com.riza.mywallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.FinanceWorkspace
import com.riza.mywallet.data.model.WalletCategoryType
import com.riza.mywallet.data.model.WalletType
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.components.LiquidGlassSurface
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.PeriodUtils

private enum class LabelKind { WORKSPACE, WALLET_TYPE }

private data class LabelEditState(
    val kind: LabelKind,
    val id: String?, // null = add new
    val initialName: String,
    val canDelete: Boolean,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletsScreen(
    state: MainUiState,
    onSaveWallet: (
        existing: WalletEntity?,
        name: String,
        type: WalletType,
        scope: FinanceScope,
        balance: Long,
        colorHex: String,
    ) -> Unit,
    onRemoveWallet: (String) -> Unit,
    onAddWorkspace: (String) -> Unit,
    onRenameWorkspace: (id: String, newName: String) -> Unit,
    onDeleteWorkspace: (id: String) -> Unit,
    onAddWalletType: (String) -> Unit,
    onRenameWalletType: (id: String, newName: String) -> Unit,
    onDeleteWalletType: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMyWalletPalette.current
    val workspaceNames = state.workspaces.associate { it.id to it.name }
    val walletTypeNames = state.walletTypes.associate { it.id to it.name }
    var editorTarget by remember { mutableStateOf<WalletEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var labelEditor by remember { mutableStateOf<LabelEditState?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dompet",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                )
                Button(
                    onClick = {
                        editorTarget = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary,
                    ),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Text("Tambah", modifier = Modifier.padding(start = 4.dp))
                }
            }
        }

        items(state.wallets, key = { it.id }) { wallet ->
            val walletColor = parseHexOrNull(wallet.colorHex) ?: Color(0xFF1E293B)
            LiquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(walletColor)
                            .border(1.dp, palette.border, CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = wallet.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                        )
                        val typeText = walletTypeNames[wallet.type.id] ?: wallet.type.id
                        val scopeText = workspaceNames[wallet.scope.id] ?: wallet.scope.id
                        Text(
                            text = "$typeText | $scopeText",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                        Text(
                            text = PeriodUtils.formatRupiah(wallet.balance),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textBody,
                        )
                    }
                    IconButton(
                        onClick = {
                            editorTarget = wallet
                            showEditor = true
                        },
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit ${wallet.name}", tint = palette.textBody)
                    }
                    if (state.wallets.size > 1) {
                        IconButton(onClick = { onRemoveWallet(wallet.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Hapus ${wallet.name}", tint = palette.expense)
                        }
                    }
                }
            }
        }

        // Manage Ruang Keuangan (Add / Rename / Delete)
        item {
            LiquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Ruang Keuangan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                            )
                            Text(
                                text = "Ketuk chip untuk ubah nama atau hapus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        TextButton(
                            onClick = {
                                labelEditor = LabelEditState(
                                    kind = LabelKind.WORKSPACE,
                                    id = null,
                                    initialName = "",
                                    canDelete = false,
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        state.workspaces.forEach { ws ->
                            AssistChip(
                                onClick = {
                                    labelEditor = LabelEditState(
                                        kind = LabelKind.WORKSPACE,
                                        id = ws.id,
                                        initialName = ws.name,
                                        canDelete = state.workspaces.size > 1,
                                    )
                                },
                                label = { Text(ws.name) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit ${ws.name}",
                                        modifier = Modifier.size(14.dp),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        // Manage Tipe Wallet (Add / Rename / Delete)
        item {
            LiquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Tipe Wallet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                            )
                            Text(
                                text = "Ketuk chip untuk ubah nama atau hapus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        TextButton(
                            onClick = {
                                labelEditor = LabelEditState(
                                    kind = LabelKind.WALLET_TYPE,
                                    id = null,
                                    initialName = "",
                                    canDelete = false,
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        state.walletTypes.forEach { wt ->
                            AssistChip(
                                onClick = {
                                    labelEditor = LabelEditState(
                                        kind = LabelKind.WALLET_TYPE,
                                        id = wt.id,
                                        initialName = wt.name,
                                        canDelete = state.walletTypes.size > 1,
                                    )
                                },
                                label = { Text(wt.name) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit ${wt.name}",
                                        modifier = Modifier.size(14.dp),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        WalletEditorDialog(
            existing = editorTarget,
            workspaces = state.workspaces,
            walletTypes = state.walletTypes,
            onQuickAddWorkspace = {
                labelEditor = LabelEditState(LabelKind.WORKSPACE, null, "", false)
            },
            onQuickAddWalletType = {
                labelEditor = LabelEditState(LabelKind.WALLET_TYPE, null, "", false)
            },
            onDismiss = { showEditor = false },
            onSave = { name, type, scope, balance, colorHex ->
                onSaveWallet(editorTarget, name, type, scope, balance, colorHex)
                showEditor = false
            },
        )
    }

    labelEditor?.let { target ->
        LabelCrudDialog(
            state = target,
            onDismiss = { labelEditor = null },
            onSave = { newName ->
                if (target.id == null) {
                    if (target.kind == LabelKind.WORKSPACE) onAddWorkspace(newName)
                    else onAddWalletType(newName)
                } else {
                    if (target.kind == LabelKind.WORKSPACE) onRenameWorkspace(target.id, newName)
                    else onRenameWalletType(target.id, newName)
                }
                labelEditor = null
            },
            onDelete = {
                if (target.id != null) {
                    if (target.kind == LabelKind.WORKSPACE) onDeleteWorkspace(target.id)
                    else onDeleteWalletType(target.id)
                }
                labelEditor = null
            },
        )
    }
}

@Composable
private fun LabelCrudDialog(
    state: LabelEditState,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    var text by remember(state) { mutableStateOf(state.initialName) }
    val title = when {
        state.kind == LabelKind.WORKSPACE && state.id == null -> "Tambah Ruang Keuangan"
        state.kind == LabelKind.WORKSPACE -> "Ubah Ruang Keuangan"
        state.id == null -> "Tambah Tipe Wallet"
        else -> "Ubah Tipe Wallet"
    }
    val hint = if (state.kind == LabelKind.WORKSPACE) {
        "Nama ruang (misal: Bisnis, Keluarga, Tabungan)"
    } else {
        "Nama tipe (misal: Investasi, Kripto, Rekening Giro)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(hint) },
                    singleLine = true,
                )
                if (state.canDelete) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.expense),
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = text.trim()
                    if (trimmed.isNotEmpty()) onSave(trimmed)
                },
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

private val WALLET_COLOR_PRESETS = listOf(
    "#1E293B", // Titanium Slate
    "#FFD85C", // Kuning Amber
    "#0A84FF", // Ocean Blue
    "#10B981", // Hijau Emerald
    "#14B8A6", // Teal
    "#F43F5E", // Merah Rose
    "#4F46E5", // Indigo
    "#27272A", // Charcoal
)

private fun parseHexOrNull(hex: String): Color? = runCatching {
    val clean = hex.trim().removePrefix("#")
    if (clean.length == 6) Color(("FF$clean").toLong(16))
    else if (clean.length == 8) Color(clean.toLong(16))
    else null
}.getOrNull()

@Composable
private fun WalletEditorDialog(
    existing: WalletEntity?,
    workspaces: List<FinanceWorkspace>,
    walletTypes: List<WalletCategoryType>,
    onQuickAddWorkspace: () -> Unit,
    onQuickAddWalletType: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, type: WalletType, scope: FinanceScope, balance: Long, colorHex: String) -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing, walletTypes) {
        mutableStateOf(
            existing?.type ?: walletTypes.firstOrNull()?.toWalletType() ?: WalletType.BANK,
        )
    }
    var scope by remember(existing, workspaces) {
        mutableStateOf(
            existing?.scope ?: workspaces.firstOrNull()?.toScope() ?: FinanceScope.PERSONAL,
        )
    }
    var balanceText by remember(existing) { mutableStateOf(existing?.balance?.toString() ?: "0") }
    var colorHex by remember(existing) {
        mutableStateOf(existing?.colorHex ?: WALLET_COLOR_PRESETS.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Tambah Wallet" else "Edit Wallet") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama wallet (misal: blu, SeaBank, DANA)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { input -> balanceText = input.filter { it.isDigit() } },
                    label = { Text("Saldo (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text("Tipe Wallet", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    walletTypes.forEach { wt ->
                        FilterChip(
                            selected = type.id == wt.id,
                            onClick = { type = wt.toWalletType() },
                            label = { Text(wt.name) },
                        )
                    }
                    AssistChip(
                        onClick = onQuickAddWalletType,
                        label = { Text("+ Tipe") },
                    )
                }
                Text("Ruang Keuangan", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    workspaces.forEach { ws ->
                        FilterChip(
                            selected = scope.id == ws.id,
                            onClick = { scope = ws.toScope() },
                            label = { Text(ws.name) },
                        )
                    }
                    AssistChip(
                        onClick = onQuickAddWorkspace,
                        label = { Text("+ Ruang") },
                    )
                }
                Text("Warna Kartu", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WALLET_COLOR_PRESETS.forEach { preset ->
                        val c = parseHexOrNull(preset) ?: Color(0xFF1E293B)
                        val selected = colorHex.equals(preset, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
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
                                    tint = if (c.luminance() > 0.56f) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = colorHex,
                    onValueChange = { input ->
                        val filtered = input.filter { it == '#' || it.isLetterOrDigit() }.take(9)
                        colorHex = filtered
                    },
                    label = { Text("Kode Warna Custom (opsional, misal: #1E293B)") },
                    singleLine = true,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(parseHexOrNull(colorHex) ?: Color(0xFF1E293B))
                                .border(1.dp, palette.border, CircleShape),
                        )
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val bal = balanceText.toLongOrNull() ?: 0L
                    val finalHex = if (parseHexOrNull(colorHex) != null) colorHex else WALLET_COLOR_PRESETS.first()
                    if (name.isNotBlank()) onSave(name.trim(), type, scope, bal, finalHex)
                },
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
