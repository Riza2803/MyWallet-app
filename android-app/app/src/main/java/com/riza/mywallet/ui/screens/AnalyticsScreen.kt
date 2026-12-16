package com.riza.mywallet.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riza.mywallet.data.model.TransactionType
import com.riza.mywallet.ui.MainUiState
import com.riza.mywallet.ui.components.LiquidGlassSurface
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.ui.util.PeriodUtils

private data class CategoryBreakdown(
    val categoryId: String,
    val name: String,
    val total: Long,
    val ratio: Float,
    val color: Color,
)

private val CHART_COLORS = listOf(
    Color(0xFF0A84FF), // Ocean Blue
    Color(0xFFF59E0B), // Amber
    Color(0xFF10B981), // Emerald
    Color(0xFFF43F5E), // Rose
    Color(0xFF14B8A6), // Teal
    Color(0xFF6366F1), // Indigo
    Color(0xFF06B6D4), // Cyan
    Color(0xFFF97316), // Orange
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    state: MainUiState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMyWalletPalette.current
    val categoryMap = state.categories.associateBy { it.id }
    val expenses = state.transactions.filter { it.type == TransactionType.EXPENSE }
    val totalExpense = expenses.sumOf { it.amount }

    val breakdown = remember(expenses, state.categories, totalExpense) {
        expenses
            .groupBy { it.categoryId ?: "uncategorized" }
            .entries
            .sortedByDescending { entry -> entry.value.sumOf { it.amount } }
            .mapIndexed { idx, (catId, list) ->
                val sum = list.sumOf { it.amount }
                val ratio = if (totalExpense > 0L) sum.toFloat() / totalExpense.toFloat() else 0f
                CategoryBreakdown(
                    categoryId = catId,
                    name = categoryMap[catId]?.name ?: "Lainnya",
                    total = sum,
                    ratio = ratio,
                    color = CHART_COLORS[idx % CHART_COLORS.size],
                )
            }
    }

    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(breakdown) {
        if (selectedCategoryId != null && breakdown.none { it.categoryId == selectedCategoryId }) {
            selectedCategoryId = null
        }
    }

    val selectedRow = breakdown.firstOrNull { it.categoryId == selectedCategoryId }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Analitik Pengeluaran",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                )
                Text(
                    text = state.periodLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            }
        }

        // Top Summary Cashflow Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Masuk", style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
                        Text(
                            text = "+${PeriodUtils.formatRupiah(state.periodIncome)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.income,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Keluar", style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
                        Text(
                            text = "-${PeriodUtils.formatRupiah(totalExpense)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.expense,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Banking-style Donut / Pie Expense Tracker
        item {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Distribusi Pengeluaran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                        )
                        val net = state.periodIncome - state.periodExpense
                        Text(
                            text = "Bersih ${PeriodUtils.formatRupiah(net)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (net >= 0) palette.income else palette.expense,
                        )
                    }

                    if (breakdown.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PieChart,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = "Belum ada pengeluaran pada ${state.periodLabel}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        val sweepProgress by animateFloatAsState(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                            label = "donut_sweep",
                        )

                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .clickable { selectedCategoryId = null },
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 28.dp.toPx()
                                val gapDeg = if (breakdown.size > 1) 2.5f else 0f
                                var startAngle = -90f

                                // Subtle track ring
                                drawArc(
                                    color = palette.surfaceSubtle,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokePx),
                                )

                                breakdown.forEach { item ->
                                    val fullSweep = (item.ratio * 360f - gapDeg).coerceAtLeast(2f)
                                    val animatedSweep = fullSweep * sweepProgress
                                    val isSelected = selectedCategoryId == null || selectedCategoryId == item.categoryId
                                    val arcWidth = if (selectedCategoryId == item.categoryId) strokePx + 6.dp.toPx() else strokePx

                                    drawArc(
                                        color = if (isSelected) item.color else item.color.copy(alpha = 0.25f),
                                        startAngle = startAngle,
                                        sweepAngle = animatedSweep,
                                        useCenter = false,
                                        style = Stroke(width = arcWidth, cap = StrokeCap.Butt),
                                    )
                                    startAngle += item.ratio * 360f
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 24.dp),
                            ) {
                                Text(
                                    text = selectedRow?.name ?: "Total Keluar",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = PeriodUtils.formatRupiah(selectedRow?.total ?: totalExpense),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textMain,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = selectedRow?.let { "${(it.ratio * 100).toInt()}% dari total" }
                                        ?: "${breakdown.size} kategori",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = selectedRow?.color ?: palette.textMuted,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            breakdown.take(6).forEach { row ->
                                val active = selectedCategoryId == row.categoryId
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            if (active) row.color.copy(alpha = 0.16f)
                                            else palette.surfaceSubtle.copy(alpha = 0.7f),
                                        )
                                        .clickable {
                                            selectedCategoryId = if (active) null else row.categoryId
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(row.color),
                                    )
                                    Text(
                                        text = "${row.name} ${(row.ratio * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = palette.textMain,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (breakdown.isNotEmpty()) {
            item {
                Text(
                    text = "Rincian Kategori",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                )
            }

            itemsIndexed(breakdown, key = { _, item -> item.categoryId }) { _, row ->
                val animatedRatio by animateFloatAsState(
                    targetValue = row.ratio.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                    label = "cat_progress",
                )
                val isHighlighted = selectedCategoryId == row.categoryId
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    containerColor = if (isHighlighted) row.color.copy(alpha = 0.12f) else palette.surfaceGlass,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            selectedCategoryId = if (isHighlighted) null else row.categoryId
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(row.color),
                                )
                                Text(
                                    text = row.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textMain,
                                )
                            }
                            Text(
                                text = "${PeriodUtils.formatRupiah(row.total)} · ${(row.ratio * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedRatio },
                            color = row.color,
                            trackColor = palette.surfaceSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(4.dp)) }
    }
}
