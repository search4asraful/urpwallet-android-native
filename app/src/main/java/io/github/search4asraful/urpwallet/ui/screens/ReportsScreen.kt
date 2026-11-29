package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.MetricsCalculator
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpHeroCard
import io.github.search4asraful.urpwallet.ui.components.UrpProgressBar
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun ReportsScreen(
    state: WalletUiState,
    onMonthChange: (YearMonth) -> Unit
) {
    val colors = LocalUrpColors.current
    val curr = state.baseCurrency
    val priv = state.privacyMode
    val monthTitle = state.reportMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    val currentYm = remember { YearMonth.now(ZoneOffset.UTC) }
    val monthCashFlow = remember(state.transactions, state.reportMonth, curr) {
        MetricsCalculator.calculateCashFlow(state.transactions, state.reportMonth.toString(), curr)
    }
    val totalExpense = state.categoryBreakdown.sumOf { it.total }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Month Navigator
        item {
            UrpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onMonthChange(state.reportMonth.minusMonths(1)) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = colors.textPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        if (state.reportMonth != currentYm) {
                            TextButton(onClick = { onMonthChange(currentYm) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                Text("Jump to Current", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                            }
                        }
                    }
                    IconButton(onClick = { onMonthChange(state.reportMonth.plusMonths(1)) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = colors.textPrimary)
                    }
                }
            }
        }

        // Monthly Cash Flow Summary Hero
        item {
            val isPositive = monthCashFlow.netDelta >= 0.0
            UrpHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Monthly Net Cash Flow", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            (if (!priv && isPositive && monthCashFlow.netDelta > 0) "+" else "") +
                                CurrencyManager.formatCurrency(monthCashFlow.netDelta, curr, priv),
                            style = UrpTextStyles.amountLarge,
                            color = if (isPositive) colors.primary else colors.danger
                        )
                    }
                    StatusPill(
                        text = if (isPositive) "${monthCashFlow.savingsRate.toInt()}% Saved" else "Deficit",
                        textColor = if (isPositive) colors.primary else colors.danger,
                        backgroundColor = if (isPositive) colors.primary.copy(alpha = 0.14f) else colors.dangerSubtle
                    )
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.border)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Income", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            CurrencyManager.formatCurrency(monthCashFlow.income, curr, priv),
                            style = UrpTextStyles.amountMedium,
                            color = colors.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Expenses", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            CurrencyManager.formatCurrency(monthCashFlow.expense, curr, priv),
                            style = UrpTextStyles.amountMedium,
                            color = colors.danger
                        )
                    }
                }
            }
        }

        // Category Spending Breakdown + Donut Chart
        item {
            UrpCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Spending by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    if (state.categoryBreakdown.isNotEmpty()) {
                        Text("${state.categoryBreakdown.size} categories", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (state.categoryBreakdown.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.BarChart,
                        title = "No expenses for $monthTitle",
                        subtitle = "Expense breakdowns will appear here once transactions are recorded."
                    )
                } else {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(168.dp)) {
                            var startAngle = -90f
                            val stroke = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
                            val total = totalExpense.coerceAtLeast(0.01)
                            state.categoryBreakdown.forEach { item ->
                                val sweep = ((item.total / total) * 360.0).toFloat()
                                drawArc(
                                    color = parseHexColor(item.categoryColor, colors.primary),
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                                    useCenter = false,
                                    style = stroke
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total Spent", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                            Text(
                                CurrencyManager.formatCurrency(totalExpense, curr, priv),
                                style = UrpTextStyles.amountMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    state.categoryBreakdown.forEach { item ->
                        val catColor = parseHexColor(item.categoryColor, colors.primary)
                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(catColor))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        item.categoryName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    "${CurrencyManager.formatCurrency(item.total, curr, priv)} (${item.percentage.toInt()}%)",
                                    style = UrpTextStyles.amountSmall,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            UrpProgressBar(progress = (item.percentage / 100.0).toFloat(), color = catColor)
                        }
                    }
                }
            }
        }

        // Weekly Cash Flow Vertical Bar Chart
        item {
            UrpCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Weekly Cash Flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LegendDot("In", colors.primary)
                        LegendDot("Out", colors.danger)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(124.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    state.weeklyFlow.forEach { wf ->
                        VerticalDualBarColumn(
                            label = "W${wf.weekNumber}",
                            incomeRatio = wf.incomeRatio.toFloat(),
                            expenseRatio = wf.expenseRatio.toFloat(),
                            incomeColor = colors.primary,
                            expenseColor = colors.danger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
                state.weeklyFlow.forEach { wf ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${wf.label} (${wf.dateRange})", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Text(
                            (if (!priv && wf.isPositive && wf.net > 0) "+" else "") +
                                CurrencyManager.formatCurrency(wf.net, curr, priv),
                            style = UrpTextStyles.amountSmall,
                            color = if (wf.isPositive) colors.primary else colors.danger
                        )
                    }
                }
            }
        }

        // 6-Month Trajectory Vertical Bar Chart
        item {
            UrpCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("6-Month Trajectory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LegendDot("In", colors.primary)
                        LegendDot("Out", colors.danger)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(124.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    state.monthlyTrends.forEach { mt ->
                        VerticalDualBarColumn(
                            label = mt.monthName.substringBefore(" "),
                            incomeRatio = mt.incomeRatio.toFloat(),
                            expenseRatio = mt.expenseRatio.toFloat(),
                            incomeColor = colors.primary,
                            expenseColor = colors.danger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
                state.monthlyTrends.forEach { mt ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mt.monthName, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Text(
                            (if (!priv && mt.isPositive && mt.net > 0) "+" else "") +
                                CurrencyManager.formatCurrency(mt.net, curr, priv),
                            style = UrpTextStyles.amountSmall,
                            color = if (mt.isPositive) colors.primary else colors.danger
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalDualBarColumn(
    label: String,
    incomeRatio: Float,
    expenseRatio: Float,
    incomeColor: Color,
    expenseColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalUrpColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(
            modifier = Modifier.height(92.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height((92f * incomeRatio.coerceIn(0.04f, 1f)).dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(if (incomeRatio > 0f) incomeColor else colors.surfaceSubtle)
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height((92f * expenseRatio.coerceIn(0.04f, 1f)).dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(if (expenseRatio > 0f) expenseColor else colors.surfaceSubtle)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val colors = LocalUrpColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
    }
}
