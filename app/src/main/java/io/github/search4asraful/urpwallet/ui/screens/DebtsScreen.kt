package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.CreateDebtInput
import io.github.search4asraful.urpwallet.data.model.Debt
import io.github.search4asraful.urpwallet.data.model.DebtStatus
import io.github.search4asraful.urpwallet.data.model.DebtType
import io.github.search4asraful.urpwallet.data.model.UpdateDebtInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpAmountDialer
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerField
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpProgressBar
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles

@Composable
fun DebtsScreen(
    state: WalletUiState,
    onCreateDebt: (CreateDebtInput) -> Unit,
    onUpdateDebt: (String, UpdateDebtInput) -> Unit,
    onDeleteDebt: (String) -> Unit,
    onRecordPayment: (String, Double, String?) -> Unit
) {
    val colors = LocalUrpColors.current
    var filterType by remember { mutableStateOf<DebtType?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Debt?>(null) }
    var repaying by remember { mutableStateOf<Debt?>(null) }
    var deleting by remember { mutableStateOf<Debt?>(null) }

    val displayed = state.debts.filter { filterType == null || it.debtType == filterType }
    val owedToMe = state.debts.filter { it.debtType == DebtType.LOAN_OWED_TO_ME && it.status == DebtStatus.ACTIVE }
        .sumOf { d ->
            val rem = (d.amount - d.settledAmount).coerceAtLeast(0.0)
            val dCurr = d.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
            CurrencyManager.convertCurrency(rem, dCurr, state.baseCurrency)
        }
    val iOwe = state.debts.filter { it.debtType == DebtType.DEBT_I_OWE && it.status == DebtStatus.ACTIVE }
        .sumOf { d ->
            val rem = (d.amount - d.settledAmount).coerceAtLeast(0.0)
            val dCurr = d.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
            CurrencyManager.convertCurrency(rem, dCurr, state.baseCurrency)
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UrpCard(modifier = Modifier.weight(1f)) {
                    Text("Owed to You", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        CurrencyManager.formatCurrency(owedToMe, state.baseCurrency, state.privacyMode),
                        style = UrpTextStyles.amountLarge,
                        color = colors.primary
                    )
                }
                UrpCard(modifier = Modifier.weight(1f)) {
                    Text("You Owe", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        CurrencyManager.formatCurrency(iOwe, state.baseCurrency, state.privacyMode),
                        style = UrpTextStyles.amountLarge,
                        color = colors.danger
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterType == null, onClick = { filterType = null }, label = { Text("All") })
                    DebtType.entries.forEach { t ->
                        FilterChip(selected = filterType == t, onClick = { filterType = t }, label = { Text(if (t == DebtType.DEBT_I_OWE) "I Owe" else "Owed") })
                    }
                }
                Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (displayed.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Handshake,
                    title = "No debts or loans",
                    subtitle = "Keep track of money you lent or borrowed."
                )
            }
        } else {
            items(displayed, key = { it.id }) { debt ->
                val debtCurr = debt.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
                val linkedAccountName = debt.accountId?.let { aid -> state.accounts.firstOrNull { it.id == aid }?.name }
                val remaining = (debt.amount - debt.settledAmount).coerceAtLeast(0.0)
                val progress = if (debt.amount > 0.0) (debt.settledAmount / debt.amount).toFloat() else 0f
                val accent = if (debt.debtType == DebtType.LOAN_OWED_TO_ME) colors.primary else colors.danger
                val pillBg = if (debt.debtType == DebtType.LOAN_OWED_TO_ME) colors.primarySubtle else colors.dangerSubtle
                UrpCard(onClick = { editing = debt }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    debt.personName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                StatusPill(debt.status.displayName, accent, pillBg)
                            }
                            Text(
                                buildString {
                                    append(debt.debtType.displayName)
                                    if (!linkedAccountName.isNullOrBlank()) append(" • $linkedAccountName")
                                    debt.dueDate?.let { append(" • Due ${DateFormatUtils.formatDate(it, state.dateFormat)}") }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        if (debt.status == DebtStatus.ACTIVE) {
                            FilledTonalButton(
                                onClick = { repaying = debt },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Repay", style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    UrpProgressBar(progress = progress, color = accent)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Remaining ${CurrencyManager.formatCurrency(remaining, debtCurr, state.privacyMode)}",
                            style = UrpTextStyles.amountSmall,
                            color = accent
                        )
                        Text(
                            "Total ${CurrencyManager.formatCurrency(debt.amount, debtCurr, state.privacyMode)}",
                            style = UrpTextStyles.amountSmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        DebtFormModal(
            existing = editing,
            accounts = state.accounts.filter { !it.isArchived },
            baseCurrency = state.baseCurrency,
            dateFormat = state.dateFormat,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { type, person, amount, currency, accountId, settled, due, notes ->
                val cur = editing
                if (cur == null) {
                    onCreateDebt(CreateDebtInput(debtType = type, personName = person, amount = amount, currency = currency, accountId = accountId, settledAmount = settled, dueDate = due, notes = notes))
                } else {
                    onUpdateDebt(cur.id, UpdateDebtInput(debtType = type, personName = person, amount = amount, currency = currency, accountId = accountId, updateAccountId = true, settledAmount = settled, dueDate = due, updateDueDate = true, notes = notes, updateNotes = true))
                }
                showAdd = false
                editing = null
            },
            onDelete = editing?.let { d ->
                {
                    deleting = d
                    editing = null
                }
            }
        )
    }

    repaying?.let { debt ->
        RepayDebtModal(
            debt = debt,
            accounts = state.accounts.filter { !it.isArchived },
            baseCurrency = state.baseCurrency,
            onDismiss = { repaying = null },
            onConfirm = { amt, accId ->
                onRecordPayment(debt.id, amt, accId)
                repaying = null
            }
        )
    }

    deleting?.let { debt ->
        ConfirmDeleteDialog(
            title = "Delete Record",
            message = "Delete debt record with '${debt.personName}'?",
            onConfirm = {
                onDeleteDebt(debt.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormModal(
    existing: Debt?,
    accounts: List<Account>,
    baseCurrency: String = "BDT",
    dateFormat: String = "YYYY-MM-DD",
    onDismiss: () -> Unit,
    onSave: (DebtType, String, Double, String, String?, Double, String?, String?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var type by remember { mutableStateOf(existing?.debtType ?: DebtType.DEBT_I_OWE) }
    var person by remember { mutableStateOf(existing?.personName ?: "") }
    var amountStr by remember { mutableStateOf(existing?.amount?.toString() ?: "") }
    var accountId by remember { mutableStateOf(existing?.accountId ?: "") }
    var currency by remember {
        mutableStateOf(
            existing?.currency?.takeIf { it.isNotBlank() }
                ?: accounts.firstOrNull { it.id == accountId }?.currency
                ?: baseCurrency
        )
    }
    var settledStr by remember { mutableStateOf((existing?.settledAmount ?: 0.0).toString()) }
    var dueDate by remember { mutableStateOf(existing?.dueDate ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    val colors = LocalUrpColors.current
    val activeAccent = if (type == DebtType.LOAN_OWED_TO_ME) colors.primary else colors.danger
    val activeBg = if (type == DebtType.LOAN_OWED_TO_ME) colors.primarySubtle else colors.dangerSubtle

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Debt / Loan" else "Edit Debt / Loan",
            subtitle = "Track money owed or lent",
            icon = Icons.Default.Handshake,
            iconTint = activeAccent,
            iconBg = activeBg,
            onDismiss = onDismiss
        )
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UrpSegmentedSelector(
                options = listOf(DebtType.DEBT_I_OWE to "I Owe", DebtType.LOAN_OWED_TO_ME to "Owed to Me"),
                selected = type,
                onSelect = { type = it },
                activeColor = activeAccent
            )
            UrpAmountInputCard(
                label = "Total Amount",
                value = amountStr,
                onValueChange = { amountStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = activeAccent
            )
            OutlinedTextField(value = person, onValueChange = { person = it }, label = { Text("Person Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                label = if (existing == null) "Account (records transaction)" else "Linked Account",
                selectedText = accounts.firstOrNull { it.id == accountId }?.let { "${it.name} (${it.currency})" } ?: "None (no transaction)",
                options = listOf("" to "None (no transaction)") + accounts.map { it.id to "${it.name} (${it.currency})" },
                onSelect = { newId ->
                    accountId = newId
                    accounts.firstOrNull { it.id == newId }?.let { acc ->
                        currency = acc.currency
                    }
                }
            )
            DropdownSelector(
                label = "Currency",
                selectedText = currency,
                options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to it.label },
                onSelect = { currency = it }
            )
            UrpAmountInputCard(
                label = "Already Settled",
                value = settledStr,
                onValueChange = { settledStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = activeAccent
            )
            UrpDatePickerField(
                label = "Due Date",
                isoDate = dueDate,
                dateFormat = dateFormat,
                optional = true,
                onDateSelected = { dueDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))
        }
        UrpModalActionBar(
            saveLabel = if (existing == null) "Save Record" else "Update Record",
            saveEnabled = person.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val amt = amountStr.toDoubleOrNull() ?: return@UrpModalActionBar
                val set = settledStr.toDoubleOrNull() ?: 0.0
                if (person.isNotBlank() && amt > 0.0) {
                    onSave(type, person.trim(), amt, currency, accountId.takeIf { it.isNotBlank() }, set, dueDate.takeIf { it.isNotBlank() }, notes.takeIf { it.isNotBlank() })
                }
            },
            onDelete = onDelete
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepayDebtModal(
    debt: Debt,
    accounts: List<Account>,
    baseCurrency: String = "BDT",
    onDismiss: () -> Unit,
    onConfirm: (Double, String?) -> Unit
) {
    val colors = LocalUrpColors.current
    val debtCurr = debt.currency?.takeIf { it.isNotBlank() } ?: baseCurrency
    val remaining = (debt.amount - debt.settledAmount).coerceAtLeast(0.0)
    var payStr by remember { mutableStateOf(remaining.toString()) }
    var accountId by remember { mutableStateOf(debt.accountId ?: accounts.firstOrNull()?.id ?: "") }

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = "Record Repayment",
            subtitle = debt.personName,
            icon = Icons.Default.Handshake,
            iconTint = colors.primary,
            iconBg = colors.primarySubtle,
            onDismiss = onDismiss
        )
        Spacer(Modifier.height(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            UrpAmountInputCard(
                label = "Payment Amount",
                value = payStr,
                onValueChange = { payStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(debtCurr),
                accentColor = colors.primary,
                inlineDialer = true
            )
            DropdownSelector(
                label = "Linked Account (optional)",
                selectedText = accounts.firstOrNull { it.id == accountId }?.name ?: "None (no transaction)",
                options = listOf("" to "None (no transaction)") + accounts.map { it.id to it.name },
                onSelect = { accountId = it }
            )
            Spacer(Modifier.weight(1f))
            UrpAmountDialer(
                amountText = payStr,
                onAmountChange = { payStr = it }
            )
        }
        UrpModalActionBar(
            saveLabel = "Record Payment",
            saveEnabled = (payStr.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val amt = payStr.toDoubleOrNull() ?: return@UrpModalActionBar
                if (amt > 0.0) onConfirm(amt, accountId.takeIf { it.isNotBlank() })
            }
        )
    }
}
