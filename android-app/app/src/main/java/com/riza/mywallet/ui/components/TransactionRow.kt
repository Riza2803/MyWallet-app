package com.riza.mywallet.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riza.mywallet.data.local.entity.TransactionEntity
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.PeriodUtils

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    walletName: String,
    destinationWalletName: String?,
    categoryName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    workspaceNames: Map<String, String> = emptyMap(),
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

    val scopeLabel = workspaceNames[transaction.scope.id]
        ?: if (transaction.scope == FinanceScope.RZ_GROUP) "RZ Group" else "Personal"
    val subLabel = buildString {
        append(walletName)
        if (transaction.type == TransactionType.TRANSFER && destinationWalletName != null) {
            append(" -> ")
            append(destinationWalletName)
        } else if (!categoryName.isNullOrBlank() && transaction.note.isNotBlank()) {
            append(" | ")
            append(categoryName)
        }
        append(" | ")
        append(scopeLabel)
        append(" | ")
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
        animationSpec = tween(durationMillis = 100),
        label = "row_press_scale",
    )

    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                Icon(imageVector = icon, contentDescription = null, tint = tint)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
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
}
