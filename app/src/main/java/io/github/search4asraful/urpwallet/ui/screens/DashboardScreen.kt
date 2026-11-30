package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.BillWithDetails
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.TransactionWithDetails
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmPayBillDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.SectionHeader
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpHeroCard
import io.github.search4asraful.urpwallet.ui.components.UrpProgressBar
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles

@Composable
fun DashboardScreen(
    state: WalletUiState,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionWithDetails) -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToBudgets: () -> Unit,
    onPayBill: (String) -> Unit,
    onSettleOverdue: (String) -> Unit = onPayBill,
    onSeedDemo: () -> Unit
) {
    val colors = LocalUrpColors.current
    val curr = state.baseCurrency
    val priv = state.privacyMode
    var payingBill by remember { mutableStateOf<BillWithDetails?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (state.accounts.isEmpty() && state.transactions.isEmpty()) {
            item {
                UrpCard {
                    Text("Welcome to UrpWallet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("Your ledger is currently empty. Add an account or load sample demo data to explore all features.", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onSeedDemo, shape = RoundedCornerShape(12.dp)) {
                        Text("Load Demo Data", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Net Worth Hero Card
        item {
            UrpHeroCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Net Worth", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    StatusPill(
                        text = curr,
                        textColor = colors.primary,
                        backgroundColor = colors.primary.copy(alpha = 0.14f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    CurrencyManager.formatCurrency(state.netWorth, curr, priv),
                    style = UrpTextStyles.amountHero,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusPill(
                        text = "Assets ${CurrencyManager.formatCurrency(state.totalAssets, curr, priv)}",
                        textColor = colors.primary,
                        backgroundColor = colors.primary.copy(alpha = 0.12f)
                    )
                    StatusPill(
                        text = "Debt ${CurrencyManager.formatCurrency(state.totalLiabilities, curr, priv)}",
                        textColor = colors.danger,
                        backgroundColor = colors.danger.copy(alpha = 0.12f)
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton(
                    icon = Icons.Default.Remove,
                    label = "Expense",
                    tint = colors.danger,
                    bg = colors.dangerSubtle,
                    onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    icon = Icons.Default.Add,
                    label = "Income",
                    tint = colors.primary,
                    bg = colors.primarySubtle,
                    onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    icon = Icons.Default.SwapHoriz,
                    label = "Transfer",
                    tint = colors.info,
                    bg = colors.infoSubtle,
                    onClick = { onQuickAddTransaction(TransactionType.TRANSFER) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Monthly Cash Flow
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                UrpCard(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(colors.primarySubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Income", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        CurrencyManager.formatCurrency(state.cashFlow.income, curr, priv),
                        style = UrpTextStyles.amountLarge,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                UrpCard(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(colors.dangerSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = colors.danger, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Expenses", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        CurrencyManager.formatCurrency(state.cashFlow.expense, curr, priv),
                        style = UrpTextStyles.amountLarge,
                        color = colors.danger,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Safe-to-Spend Card
        item {
            val sts = state.safeToSpend
            UrpCard(onClick = onNavigateToBudgets) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Daily Safe-to-Spend", style = MaterialTheme.typography.labelLarge, color = colors.textMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            CurrencyManager.formatCurrency(sts.dailySafeToSpend, curr, priv),
                            style = UrpTextStyles.amountLarge,
                            color = if (sts.isOverBudget) colors.danger else colors.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(
                            text = if (sts.isOverBudget) "Over Budget" else "${sts.daysLeftInMonth}d left",
                            textColor = if (sts.isOverBudget) colors.danger else colors.primary,
                            backgroundColor = if (sts.isOverBudget) colors.dangerSubtle else colors.primarySubtle
                        )
                        Text("Savings ${state.cashFlow.savingsRate.toInt()}%", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                }
                if (sts.totalBudgeted > 0.0) {
                    Spacer(Modifier.height(12.dp))
                    UrpProgressBar(
                        progress = (sts.totalSpent / sts.totalBudgeted).toFloat(),
                        color = if (sts.isOverBudget) colors.danger else colors.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Spent ${CurrencyManager.formatCurrency(sts.totalSpent, curr, priv)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            "Budget ${CurrencyManager.formatCurrency(sts.totalBudgeted, curr, priv)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }

        // Upcoming Active Bills
        val activeBills = state.bills.filter { it.bill.isActive }.take(3)
        if (activeBills.isNotEmpty()) {
            item {
                SectionHeader("Upcoming Bills", actionLabel = "View all", onAction = onNavigateToBills)
            }
            items(activeBills, key = { "bill_${it.bill.id}" }) { item ->
                UrpCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.bill.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Due ${DateFormatUtils.formatDate(item.bill.nextDate, state.dateFormat)} • ${item.bill.frequency.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                CurrencyManager.formatCurrency(item.bill.amount, curr, priv),
                                style = UrpTextStyles.amountSmall,
                                color = if (item.bill.billType == TransactionType.INCOME) colors.primary else colors.textPrimary
                            )
                            FilledTonalButton(
                                onClick = { payingBill = item },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Pay", style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                }
            }
        }

        // Recent Transactions
        item {
            SectionHeader("Recent Activity", actionLabel = "See all", onAction = onNavigateToTransactions)
        }

        val recentTxs = state.transactions.take(6)
        if (recentTxs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "No transactions yet",
                    subtitle = "Tap + Expense or + Income above to record your first entry."
                )
            }
        } else {
            items(recentTxs, key = { "dash_tx_${it.transaction.id}" }) { item ->
                val tx = item.transaction
                val iconTint = parseHexColor(item.categoryColor, colors.primary)
                UrpCard(onClick = { onEditTransaction(item) }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(iconTint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tx.txType == TransactionType.TRANSFER) Icons.Default.SwapHoriz else iconForName(item.categoryIcon),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tx.payee?.takeIf { it.isNotBlank() } ?: item.categoryName ?: tx.txType.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${DateFormatUtils.formatDate(tx.date, state.dateFormat)} • ${item.accountName ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val amountColor = when (tx.txType) {
                            TransactionType.INCOME -> colors.primary
                            TransactionType.EXPENSE -> colors.danger
                            TransactionType.TRANSFER -> colors.info
                        }
                        val prefix = if (priv) "" else when (tx.txType) {
                            TransactionType.INCOME -> "+"
                            TransactionType.EXPENSE -> "-"
                            TransactionType.TRANSFER -> ""
                        }
                        Text(
                            "$prefix${CurrencyManager.formatCurrency(tx.amount, tx.currency, priv)}",
                            style = UrpTextStyles.amountMedium,
                            color = amountColor
                        )
                    }
                }
            }
        }
    }

    payingBill?.let { item ->
        val billCurr = item.bill.currency?.takeIf { it.isNotBlank() } ?: item.accountCurrency ?: curr
        val dueDates = remember(item.bill) {
            io.github.search4asraful.urpwallet.data.repository.BillRepository.computeDueOccurrences(item.bill)
        }
        if (dueDates.size > 1) {
            val nextAfter = io.github.search4asraful.urpwallet.data.repository.BillRepository.calculateNextDate(dueDates.last(), item.bill.frequency)
            io.github.search4asraful.urpwallet.ui.components.ConfirmSettleOverdueDialog(
                billName = item.bill.name,
                billTypeLabel = item.bill.billType.displayName.lowercase(),
                singleFormattedAmount = CurrencyManager.formatCurrency(item.bill.amount, billCurr, false),
                totalFormattedAmount = CurrencyManager.formatCurrency(item.bill.amount * dueDates.size, billCurr, false),
                dueDates = dueDates,
                scheduleTime = item.bill.nextTime,
                dateFormat = state.dateFormat,
                nextDateAfterSettle = nextAfter,
                onSettleAll = {
                    onSettleOverdue(item.bill.id)
                    payingBill = null
                },
                onDismiss = { payingBill = null }
            )
        } else {
            val schedLabel = buildString {
                append(DateFormatUtils.formatDate(item.bill.nextDate, state.dateFormat))
                item.bill.nextTime?.takeIf { it.isNotBlank() }?.let {
                    append(" • ")
                    append(DateFormatUtils.formatTime12h(it))
                }
            }
            ConfirmPayBillDialog(
                billName = item.bill.name,
                billTypeLabel = item.bill.billType.displayName.lowercase(),
                formattedAmount = CurrencyManager.formatCurrency(item.bill.amount, billCurr, false),
                scheduleLabel = schedLabel,
                onConfirm = {
                    onPayBill(item.bill.id)
                    payingBill = null
                },
                onDismiss = { payingBill = null }
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalUrpColors.current
    UrpCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
        }
    }
}
