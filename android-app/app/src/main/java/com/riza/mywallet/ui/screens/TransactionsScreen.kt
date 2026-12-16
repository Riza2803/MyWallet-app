package com.riza.mywallet.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.components.LiquidGlassSurface
import com.riza.mywallet.ui.components.PeriodNavigator
import com.riza.mywallet.ui.components.TransactionRow
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.PeriodMode
import com.riza.mywallet.ui.util.PeriodUtils

@Composable
fun TransactionsScreen(
    state: MainUiState,
    onPeriodModeChange: (PeriodMode) -> Unit,
    onPrevPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onResetPeriod: () -> Unit,
    onWalletFilterChange: (String?) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMyWalletPalette.current
    val walletNames = state.wallets.associate { it.id to it.name }
    val categoryNames = state.categories.associate { it.id to it.name }
    val workspaceNames = state.workspaces.associate { it.id to it.name }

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
                    text = "Riwayat Transaksi",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                )
                Text(
                    text = "${state.transactions.size} item",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textMuted,
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Masuk", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                        Text(
                            text = "+${PeriodUtils.formatRupiah(state.periodIncome)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.income,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Keluar", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                        Text(
                            text = "-${PeriodUtils.formatRupiah(state.periodExpense)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.expense,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        item {
            PeriodNavigator(
                periodMode = state.periodMode,
                periodLabel = state.periodLabel,
                isCurrentPeriod = state.isCurrentPeriod,
                onModeChange = onPeriodModeChange,
                onPrev = onPrevPeriod,
                onNext = onNextPeriod,
                onReset = onResetPeriod,
            )
        }

        item {
            LiquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Filter Dompet", style = MaterialTheme.typography.labelMedium, color = palette.textBody)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = state.walletFilterId == null,
                            onClick = { onWalletFilterChange(null) },
                            label = { Text("Semua") },
                        )
                        state.wallets.forEach { w ->
                            FilterChip(
                                selected = state.walletFilterId == w.id,
                                onClick = { onWalletFilterChange(w.id) },
                                label = { Text(w.name) },
                            )
                        }
                    }
                    Text("Filter Kategori", style = MaterialTheme.typography.labelMedium, color = palette.textBody)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = state.categoryFilterId == null,
                            onClick = { onCategoryFilterChange(null) },
                            label = { Text("Semua") },
                        )
                        state.categories.forEach { c ->
                            FilterChip(
                                selected = state.categoryFilterId == c.id,
                                onClick = { onCategoryFilterChange(c.id) },
                                label = { Text(c.name) },
                            )
                        }
                    }
                }
            }
        }

        if (state.transactions.isEmpty()) {
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "Tidak ada transaksi sesuai filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(state.transactions, key = { it.id }) { tx ->
                TransactionRow(
                    transaction = tx,
                    walletName = walletNames[tx.walletId] ?: "Wallet",
                    destinationWalletName = tx.destinationWalletId?.let { walletNames[it] },
                    categoryName = tx.categoryId?.let { categoryNames[it] },
                    onClick = { onTransactionClick(tx) },
                    modifier = Modifier.animateItem(),
                    workspaceNames = workspaceNames,
                )
            }
        }
    }
}
