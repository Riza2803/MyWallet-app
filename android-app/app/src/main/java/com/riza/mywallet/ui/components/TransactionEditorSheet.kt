package com.riza.mywallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riza.mywallet.data.local.entity.CategoryEntity
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.local.entity.WalletEntity
import com.riza.mywallet.data.model.ConfirmationStatus
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionSource
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.domain.parser.ParsedVoiceTransaction
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.AmountExpressionEvaluator
import com.riza.mywallet.ui.util.PeriodUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditorSheet(
    editing: TransactionEntity?,
    voiceDraft: ParsedVoiceTransaction? = null,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    workspaceNames: Map<String, String> = emptyMap(),
    onDismiss: () -> Unit,
    onSaveNew: (
        type: TransactionType,
        amount: Long,
        walletId: String,
        destWalletId: String?,
        adminFee: Long,
        categoryId: String?,
        note: String,
        source: TransactionSource,
    ) -> Unit,
    onUpdateExisting: (TransactionEntity) -> Unit,
    onDeleteExisting: (String) -> Unit,
    onCreateCategory: (name: String, type: TransactionType) -> Unit,
) {
    val palette = LocalMyWalletPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(editing, voiceDraft) {
        mutableStateOf(editing?.type ?: voiceDraft?.type ?: TransactionType.EXPENSE)
    }
    var expr by remember(editing, voiceDraft) {
        mutableStateOf((editing?.amount ?: voiceDraft?.amount)?.toString() ?: "")
    }
    var selectedWalletId by remember(editing, voiceDraft, wallets) {
        mutableStateOf(editing?.walletId ?: voiceDraft?.walletId ?: wallets.firstOrNull()?.id ?: "")
    }
    var destWalletId by remember(editing, voiceDraft, wallets) {
        mutableStateOf(
            editing?.destinationWalletId
                ?: voiceDraft?.destinationWalletId
                ?: wallets.firstOrNull { it.id != selectedWalletId }?.id
                ?: "",
        )
    }
    val typeCategories = categories.filter { it.type == type }
    var selectedCategoryId by remember(editing, voiceDraft, type, categories) {
        mutableStateOf(
            (editing?.categoryId ?: voiceDraft?.categoryId)?.takeIf { id ->
                typeCategories.any { it.id == id }
            } ?: typeCategories.firstOrNull()?.id,
        )
    }
    var note by remember(editing, voiceDraft) {
        mutableStateOf(editing?.note ?: voiceDraft?.description ?: "")
    }
    var showSourceMenu by remember { mutableStateOf(false) }
    var showDestMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showNewCatDialog by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }

    val sourceWallet = wallets.firstOrNull { it.id == selectedWalletId }
    val destWallet = wallets.firstOrNull { it.id == destWalletId }
    val evaluatedAmount = AmountExpressionEvaluator.evaluate(expr)
    val canSubmit = (evaluatedAmount ?: 0L) > 0L && selectedWalletId.isNotBlank() &&
        (type != TransactionType.TRANSFER || (destWalletId.isNotBlank() && destWalletId != selectedWalletId))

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
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.surfaceSubtle)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    listOf(
                        TransactionType.EXPENSE to "Keluar",
                        TransactionType.INCOME to "Masuk",
                        TransactionType.TRANSFER to "Transfer",
                    ).forEach { (itemType, label) ->
                        val selected = type == itemType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) palette.surfaceCard else palette.surfaceSubtle)
                                .clickable {
                                    type = itemType
                                    selectedCategoryId = categories.firstOrNull { it.type == itemType }?.id
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.textMain else palette.textMuted,
                            )
                        }
                    }
                }
                if (editing != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            tint = palette.expense,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showSourceMenu = true }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val scopeTag = sourceWallet?.let { w ->
                            workspaceNames[w.scope.id]
                                ?: if (w.scope == FinanceScope.RZ_GROUP) "RZ Group" else "Personal"
                        } ?: "Personal"
                        Text(
                            text = "${sourceWallet?.name ?: "Wallet"} · $scopeTag",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = palette.textMuted,
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Pilih wallet",
                            tint = palette.textMuted,
                        )
                    }
                    DropdownMenu(expanded = showSourceMenu, onDismissRequest = { showSourceMenu = false }) {
                        wallets.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.name} (${PeriodUtils.formatRupiah(w.balance)})") },
                                onClick = {
                                    selectedWalletId = w.id
                                    if (destWalletId == w.id) {
                                        destWalletId = wallets.firstOrNull { it.id != w.id }?.id ?: ""
                                    }
                                    showSourceMenu = false
                                },
                            )
                        }
                    }
                }

                if (type == TransactionType.TRANSFER) {
                    Text("->", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showDestMenu = true }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = destWallet?.name ?: "Tujuan",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textMain,
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Pilih wallet tujuan",
                                tint = palette.textMuted,
                            )
                        }
                        DropdownMenu(expanded = showDestMenu, onDismissRequest = { showDestMenu = false }) {
                            wallets.filter { it.id != selectedWalletId }.forEach { w ->
                                DropdownMenuItem(
                                    text = { Text("${w.name} (${PeriodUtils.formatRupiah(w.balance)})") },
                                    onClick = {
                                        destWalletId = w.id
                                        showDestMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(vertical = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Rp",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMuted,
                    )
                    Text(
                        text = AmountExpressionEvaluator.formatExpressionForDisplay(expr),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textMain,
                        maxLines = 1,
                    )
                }
                if (AmountExpressionEvaluator.hasOperator(expr) && evaluatedAmount != null) {
                    Text(
                        text = "= ${PeriodUtils.formatRupiah(evaluatedAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.income,
                    )
                }
                sourceWallet?.let { w ->
                    Text(
                        text = "Tersedia ${PeriodUtils.formatRupiah(w.balance)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        textDecoration = TextDecoration.Underline,
                    )
                }
            }

            if (type != TransactionType.TRANSFER) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    typeCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showNewCatDialog = true },
                        label = { Text("+ Kategori") },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceSubtle)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                if (note.isEmpty()) {
                    Text(
                        text = "Tambah catatan (opsional)...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMuted,
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textMain),
                    cursorBrush = SolidColor(palette.textMain),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            CalculatorKeypad(
                onDigit = { d -> expr = AmountExpressionEvaluator.appendDigit(expr, d) },
                onOperator = { op -> expr = AmountExpressionEvaluator.appendOperator(expr, op) },
                onBackspace = { expr = AmountExpressionEvaluator.backspace(expr) },
            )

            Button(
                onClick = {
                    val finalAmount = evaluatedAmount ?: return@Button
                    if (editing == null) {
                        onSaveNew(
                            type,
                            finalAmount,
                            selectedWalletId,
                            destWalletId.takeIf { type == TransactionType.TRANSFER },
                            0L,
                            selectedCategoryId.takeIf { type != TransactionType.TRANSFER },
                            note,
                            if (voiceDraft != null) TransactionSource.VOICE else TransactionSource.MANUAL,
                        )
                    } else {
                        val walletScope = sourceWallet?.scope ?: editing.scope
                        onUpdateExisting(
                            editing.copy(
                                type = type,
                                amount = finalAmount,
                                adminFee = if (type == TransactionType.TRANSFER) editing.adminFee else 0L,
                                walletId = selectedWalletId,
                                destinationWalletId = destWalletId.takeIf { type == TransactionType.TRANSFER },
                                categoryId = selectedCategoryId.takeIf { type != TransactionType.TRANSFER },
                                scope = walletScope,
                                note = note.trim(),
                            ),
                        )
                    }
                    onDismiss()
                },
                enabled = canSubmit,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onAccentPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                Text(
                    text = when {
                        editing?.status == ConfirmationStatus.NEEDS_REVIEW -> "Konfirmasi & Simpan"
                        editing == null -> "Simpan"
                        else -> "Simpan Perubahan"
                    },
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
        }
    }

    if (showDeleteConfirm && editing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Transaksi?") },
            text = { Text("Saldo wallet akan dikembalikan otomatis.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteExisting(editing.id)
                        onDismiss()
                    },
                ) { Text("Hapus", color = palette.expense) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
    }

    if (showNewCatDialog) {
        AlertDialog(
            onDismissRequest = { showNewCatDialog = false },
            title = { Text("Tambah Kategori") },
            text = {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    label = { Text("Nama kategori") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCatName.isNotBlank()) {
                            onCreateCategory(newCatName.trim(), type)
                            newCatName = ""
                            showNewCatDialog = false
                        }
                    },
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCatDialog = false }) { Text("Batal") }
            },
        )
    }
}
