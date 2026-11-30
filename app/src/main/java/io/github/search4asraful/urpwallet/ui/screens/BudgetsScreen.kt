package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.BudgetPeriod
import io.github.search4asraful.urpwallet.data.model.BudgetWithProgress
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CategoryType
import io.github.search4asraful.urpwallet.data.model.CreateBudgetInput
import io.github.search4asraful.urpwallet.data.model.UpdateBudgetInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerField
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpHeroCard
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpProgressBar
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.YearMonth

@Composable
fun BudgetsScreen(
    state: WalletUiState,
    onCreateBudget: (CreateBudgetInput) -> Unit,
    onUpdateBudget: (String, UpdateBudgetInput) -> Unit,
    onDeleteBudget: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BudgetWithProgress?>(null) }
    var deleting by remember { mutableStateOf<BudgetWithProgress?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UrpHeroCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Daily Safe-to-Spend", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            CurrencyManager.formatCurrency(state.safeToSpend.dailySafeToSpend, state.baseCurrency, state.privacyMode),
                            style = UrpTextStyles.amountHero,
                            color = if (state.safeToSpend.isOverBudget) colors.danger else colors.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${state.safeToSpend.daysLeftInMonth} days left this month", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                    Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (state.budgets.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.TrackChanges,
                    title = "No budgets configured",
                    subtitle = "Create a monthly or weekly budget to track spending limits."
                )
            }
        } else {
            items(state.budgets, key = { it.budget.id }) { item ->
                val budgetCurrency = item.budget.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
                val isOver = item.spent > item.budget.amount
                val isNear = !isOver && item.spentPercentage >= 80.0
                val barColor = when {
                    isOver -> colors.danger
                    isNear -> colors.warning
                    else -> parseHexColor(item.categoryColor, colors.primary)
                }
                val (statusLabel, statusBg) = when {
                    isOver -> "Over Budget" to colors.dangerSubtle
                    isNear -> "Near Limit" to colors.warningSubtle
                    else -> "On Track" to colors.primarySubtle
                }

                UrpCard(onClick = { editing = item }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.budget.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                item.categoryName ?: "All Expenses",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        StatusPill(text = statusLabel, textColor = barColor, backgroundColor = statusBg)
                    }
                    Spacer(Modifier.height(12.dp))
                    UrpProgressBar(progress = (item.spent / item.budget.amount).toFloat(), color = barColor)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Spent ${CurrencyManager.formatCurrency(item.spent, budgetCurrency, state.privacyMode)} (${item.spentPercentage.toInt()}%)",
                            style = UrpTextStyles.amountSmall,
                            color = colors.textSecondary
                        )
                        Text(
                            "Limit ${CurrencyManager.formatCurrency(item.budget.amount, budgetCurrency, state.privacyMode)}",
                            style = UrpTextStyles.amountSmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        BudgetFormModal(
            existing = editing,
            categories = state.categories.filter { it.categoryType == CategoryType.EXPENSE },
            defaultCurrency = state.baseCurrency,
            dateFormat = state.dateFormat,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, amount, currency, period, catIds, start, end ->
                val cur = editing
                if (cur == null) {
                    onCreateBudget(CreateBudgetInput(name = name, amount = amount, currency = currency, period = period, categoryId = catIds.firstOrNull(), categoryIds = catIds, startDate = start, endDate = end))
                } else {
                    onUpdateBudget(cur.budget.id, UpdateBudgetInput(name = name, amount = amount, currency = currency, period = period, categoryIds = catIds, startDate = start, endDate = end))
                }
                showAdd = false
                editing = null
            },
            onDelete = editing?.let { item ->
                {
                    deleting = item
                    editing = null
                }
            }
        )
    }

    deleting?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete Budget",
            message = "Delete budget '${item.budget.name}'?",
            onConfirm = {
                onDeleteBudget(item.budget.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetFormModal(
    existing: BudgetWithProgress?,
    categories: List<Category>,
    defaultCurrency: String = "BDT",
    dateFormat: String = "YYYY-MM-DD",
    onDismiss: () -> Unit,
    onSave: (String, Double, String, BudgetPeriod, List<String>, String, String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val ym = YearMonth.now()
    var name by remember { mutableStateOf(existing?.budget?.name ?: "") }
    var amountStr by remember { mutableStateOf(existing?.budget?.amount?.toString() ?: "") }
    var currency by remember { mutableStateOf(existing?.budget?.currency?.takeIf { it.isNotBlank() } ?: defaultCurrency) }
    var period by remember { mutableStateOf(existing?.budget?.period ?: BudgetPeriod.MONTHLY) }
    var selectedCatIds by remember {
        mutableStateOf(
            existing?.budget?.categoryIds?.ifEmpty {
                listOfNotNull(existing.budget.categoryId)
            } ?: emptyList()
        )
    }
    var startDate by remember { mutableStateOf(existing?.budget?.startDate ?: ym.atDay(1).toString()) }
    var endDate by remember { mutableStateOf(existing?.budget?.endDate ?: ym.atEndOfMonth().toString()) }

    val colors = LocalUrpColors.current
    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Budget" else "Edit Budget",
            subtitle = "Set spending limits by category & period",
            icon = Icons.Default.TrackChanges,
            iconTint = colors.primary,
            iconBg = colors.primarySubtle,
            onDismiss = onDismiss
        )
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UrpAmountInputCard(
                label = "Budget Limit",
                value = amountStr,
                onValueChange = { amountStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = colors.primary
            )
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Budget Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                label = "Currency",
                selectedText = currency,
                options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to it.label },
                onSelect = { currency = it }
            )
            DropdownSelector(
                label = "Period",
                selectedText = period.displayName,
                options = BudgetPeriod.entries.map { it.dbValue to it.displayName },
                onSelect = { period = BudgetPeriod.fromDb(it) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UrpDatePickerField(
                    label = "Start Date",
                    isoDate = startDate,
                    dateFormat = dateFormat,
                    onDateSelected = { startDate = it },
                    modifier = Modifier.weight(1f)
                )
                UrpDatePickerField(
                    label = "End Date",
                    isoDate = endDate,
                    dateFormat = dateFormat,
                    onDateSelected = { endDate = it },
                    modifier = Modifier.weight(1f)
                )
            }
            Text("Categories (leave empty for all expenses)", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    val selected = selectedCatIds.contains(cat.id)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCatIds = if (selected) selectedCatIds - cat.id else selectedCatIds + cat.id
                        },
                        label = { Text(cat.name) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        UrpModalActionBar(
            saveLabel = if (existing == null) "Create Budget" else "Update Budget",
            saveEnabled = name.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val amt = amountStr.toDoubleOrNull() ?: return@UrpModalActionBar
                if (name.isNotBlank() && amt > 0.0) onSave(name.trim(), amt, currency, period, selectedCatIds, startDate, endDate)
            },
            onDelete = onDelete
        )
    }
}
