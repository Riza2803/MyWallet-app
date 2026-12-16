package com.riza.mywallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.riza.mywallet.data.model.WalletType
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.components.LiquidGlassSurface
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.PeriodUtils

private fun WalletType.displayLabel(): String = when (this) {
    WalletType.CASH -> "Cash"
    WalletType.BANK -> "Bank"
    WalletType.E_WALLET -> "E-Wallet"
    WalletType.SAVINGS -> "Tabungan"
    WalletType.BUSINESS_CAPITAL -> "Modal Bisnis"
}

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
    modifier: Modifier = Modifier,
) {
    val palette = LocalMyWalletPalette.current
    var editorTarget by remember { mutableStateOf<WalletEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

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
            val walletColor = parseHexOrNull(wallet.colorHex) ?: Color(0xFF7C3AED)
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
                        val scopeText = if (wallet.scope == FinanceScope.RZ_GROUP) "RZ Group" else "Personal"
                        Text(
                            text = "${wallet.type.displayLabel()} | $scopeText",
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
    }

    if (showEditor) {
        WalletEditorDialog(
            existing = editorTarget,
            onDismiss = { showEditor = false },
            onSave = { name, type, scope, balance, colorHex ->
                onSaveWallet(editorTarget, name, type, scope, balance, colorHex)
                showEditor = false
            },
        )
    }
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
    onDismiss: () -> Unit,
    onSave: (name: String, type: WalletType, scope: FinanceScope, balance: Long, colorHex: String) -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing) { mutableStateOf(existing?.type ?: WalletType.BANK) }
    var scope by remember(existing) { mutableStateOf(existing?.scope ?: FinanceScope.PERSONAL) }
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
                ) {
                    WalletType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                if (t == WalletType.BUSINESS_CAPITAL) scope = FinanceScope.RZ_GROUP
                            },
                            label = { Text(t.displayLabel()) },
                        )
                    }
                }
                Text("Scope", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = scope == FinanceScope.PERSONAL,
                        onClick = { if (type != WalletType.BUSINESS_CAPITAL) scope = FinanceScope.PERSONAL },
                        label = { Text("Personal") },
                    )
                    FilterChip(
                        selected = scope == FinanceScope.RZ_GROUP,
                        onClick = { scope = FinanceScope.RZ_GROUP },
                        label = { Text("RZ Group") },
                    )
                }
                Text("Warna Kartu", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WALLET_COLOR_PRESETS.forEach { preset ->
                        val c = parseHexOrNull(preset) ?: Color(0xFF7C3AED)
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
                    label = { Text("Kode Warna Custom (opsional, misal: #7C3AED)") },
                    singleLine = true,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(parseHexOrNull(colorHex) ?: Color(0xFF7C3AED))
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
