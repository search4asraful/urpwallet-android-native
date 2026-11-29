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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import io.github.search4asraful.urpwallet.data.model.BillFrequency
import io.github.search4asraful.urpwallet.data.model.BillWithDetails
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CreateBillInput
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.UpdateBillInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.ConfirmPayBillDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerField
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.LocalDate

@Composable
fun BillsScreen(
    state: WalletUiState,
    onCreateBill: (CreateBillInput) -> Unit,
    onUpdateBill: (String, UpdateBillInput) -> Unit,
    onDeleteBill: (String) -> Unit,
    onPayBill: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BillWithDetails?>(null) }
    var deleting by remember { mutableStateOf<BillWithDetails?>(null) }
    var paying by remember { mutableStateOf<BillWithDetails?>(null) }
    val today = remember { LocalDate.now().toString() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recurring Schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Bill", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (state.bills.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "No recurring bills",
                    subtitle = "Track rent, subscriptions, utilities, or recurring salary deposits."
                )
            }
        } else {
            items(state.bills, key = { it.bill.id }) { item ->
                val b = item.bill
                val isOverdue = b.isActive && b.nextDate < today
                val isDueToday = b.isActive && b.nextDate == today

                UrpCard(onClick = { editing = item }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    b.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (b.isActive) colors.textPrimary else colors.textMuted,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                when {
                                    !b.isActive -> StatusPill("Paused", colors.textMuted, colors.surfaceSubtle)
                                    isOverdue -> StatusPill("Overdue", colors.danger, colors.dangerSubtle)
                                    isDueToday -> StatusPill("Due Today", colors.warning, colors.warningSubtle)
                                }
                            }
                            Text(
                                "${b.frequency.displayName} • ${item.accountName ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                "Next: ${DateFormatUtils.formatDate(b.nextDate, state.dateFormat)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                CurrencyManager.formatCurrency(b.amount, state.baseCurrency, state.privacyMode),
                                style = UrpTextStyles.amountMedium,
                                color = if (b.billType == TransactionType.INCOME) colors.primary else colors.textPrimary
                            )
                            if (b.isActive) {
                                FilledTonalButton(
                                    onClick = { paying = item },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Pay Now", style = MaterialTheme.typography.labelMedium) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        BillFormModal(
            existing = editing,
            accounts = state.accounts.filter { !it.isArchived },
            categories = state.categories,
            dateFormat = state.dateFormat,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, amount, billType, accountId, categoryId, payee, freq, nextDate, autoRec, active ->
                val cur = editing
                if (cur == null) {
                    onCreateBill(CreateBillInput(name = name, amount = amount, billType = billType, accountId = accountId, categoryId = categoryId, payee = payee, frequency = freq, nextDate = nextDate, autoRecord = autoRec, isActive = active))
                } else {
                    onUpdateBill(cur.bill.id, UpdateBillInput(name = name, amount = amount, billType = billType, accountId = accountId, categoryId = categoryId, updateCategoryId = true, payee = payee, updatePayee = true, frequency = freq, nextDate = nextDate, autoRecord = autoRec, isActive = active))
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
            title = "Delete Bill",
            message = "Delete recurring bill '${item.bill.name}'?",
            onConfirm = {
                onDeleteBill(item.bill.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }

    paying?.let { item ->
        ConfirmPayBillDialog(
            billName = item.bill.name,
            billTypeLabel = item.bill.billType.displayName.lowercase(),
            formattedAmount = CurrencyManager.formatCurrency(item.bill.amount, state.baseCurrency, false),
            onConfirm = {
                onPayBill(item.bill.id)
                paying = null
            },
            onDismiss = { paying = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillFormModal(
    existing: BillWithDetails?,
    accounts: List<Account>,
    categories: List<Category>,
    dateFormat: String = "YYYY-MM-DD",
    onDismiss: () -> Unit,
    onSave: (String, Double, TransactionType, String, String?, String?, BillFrequency, String, Boolean, Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val b = existing?.bill
    var name by remember { mutableStateOf(b?.name ?: "") }
    var amountStr by remember { mutableStateOf(b?.amount?.toString() ?: "") }
    var billType by remember { mutableStateOf(b?.billType ?: TransactionType.EXPENSE) }
    var accountId by remember { mutableStateOf(b?.accountId ?: accounts.firstOrNull()?.id ?: "") }
    var categoryId by remember { mutableStateOf(b?.categoryId) }
    var payee by remember { mutableStateOf(b?.payee ?: "") }
    var freq by remember { mutableStateOf(b?.frequency ?: BillFrequency.MONTHLY) }
    var nextDate by remember { mutableStateOf(b?.nextDate ?: LocalDate.now().toString()) }
    var autoRecord by remember { mutableStateOf(b?.autoRecord ?: false) }
    var isActive by remember { mutableStateOf(b?.isActive ?: true) }

    val colors = LocalUrpColors.current
    val activeAccent = if (billType == TransactionType.INCOME) colors.primary else colors.info
    val activeBg = if (billType == TransactionType.INCOME) colors.primarySubtle else colors.infoSubtle

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Recurring Bill" else "Edit Recurring Bill",
            subtitle = "Automate recurring bills & subscriptions",
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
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
                options = listOf(TransactionType.EXPENSE to "Expense", TransactionType.INCOME to "Income"),
                selected = billType,
                onSelect = { billType = it },
                activeColor = activeAccent
            )
            UrpAmountInputCard(
                label = "Bill Amount",
                value = amountStr,
                onValueChange = { amountStr = it },
                accentColor = activeAccent
            )
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Bill Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                label = "Account",
                selectedText = accounts.firstOrNull { it.id == accountId }?.name ?: "Select account",
                options = accounts.map { it.id to it.name },
                onSelect = { accountId = it }
            )
            DropdownSelector(
                label = "Category",
                selectedText = categories.firstOrNull { it.id == categoryId }?.name ?: "None",
                options = listOf("" to "None") + categories.map { it.id to it.name },
                onSelect = { categoryId = it.ifBlank { null } }
            )
            DropdownSelector(
                label = "Frequency",
                selectedText = freq.displayName,
                options = BillFrequency.entries.map { it.dbValue to it.displayName },
                onSelect = { freq = BillFrequency.fromDb(it) }
            )
            UrpDatePickerField(
                label = "Next Date",
                isoDate = nextDate,
                dateFormat = dateFormat,
                onDateSelected = { nextDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(value = payee, onValueChange = { payee = it }, label = { Text("Payee (optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Auto-record when due")
                Switch(checked = autoRecord, onCheckedChange = { autoRecord = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Active")
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Spacer(Modifier.height(8.dp))
        }
        UrpModalActionBar(
            saveLabel = if (existing == null) "Create Bill" else "Update Bill",
            saveEnabled = name.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0.0 && accountId.isNotBlank(),
            onSave = {
                val amt = amountStr.toDoubleOrNull() ?: return@UrpModalActionBar
                if (name.isNotBlank() && amt > 0.0 && accountId.isNotBlank()) {
                    onSave(name.trim(), amt, billType, accountId, categoryId, payee.takeIf { it.isNotBlank() }, freq, nextDate, autoRecord, isActive)
                }
            },
            onDelete = onDelete
        )
    }
}
