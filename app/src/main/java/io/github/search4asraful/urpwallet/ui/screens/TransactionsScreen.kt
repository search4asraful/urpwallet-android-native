package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CategoryType
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.PaymentType
import io.github.search4asraful.urpwallet.data.model.TransactionFilter
import io.github.search4asraful.urpwallet.data.model.TransactionStatus
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.TransactionWithDetails
import io.github.search4asraful.urpwallet.data.model.UpdateTransactionInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionsScreen(
    state: WalletUiState,
    onFilterChange: (TransactionFilter) -> Unit,
    onCreateTransaction: (CreateTransactionInput) -> Unit,
    onUpdateTransaction: (String, UpdateTransactionInput) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onDeleteBulk: (List<String>) -> Unit,
    showAddSheet: Boolean,
    initialTxType: TransactionType = TransactionType.EXPENSE,
    onDismissAddSheet: () -> Unit
) {
    val colors = LocalUrpColors.current
    var searchQuery by remember { mutableStateOf(state.txFilter.search ?: "") }
    var editingTx by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var deletingTx by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectionMode by remember { mutableStateOf(false) }

    val grouped = remember(state.filteredTransactions) {
        state.filteredTransactions.groupBy { it.transaction.date }
    }
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val yesterdayStr = remember { LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    onFilterChange(state.txFilter.copy(search = it.takeIf { s -> s.isNotBlank() }))
                },
                placeholder = { Text("Search payee, note, category...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            onFilterChange(state.txFilter.copy(search = null))
                        }) { Icon(Icons.Default.Close, contentDescription = null) }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.txFilter.txType == null,
                    onClick = { onFilterChange(state.txFilter.copy(txType = null)) },
                    label = { Text("All") }
                )
                TransactionType.entries.forEach { t ->
                    FilterChip(
                        selected = state.txFilter.txType == t,
                        onClick = { onFilterChange(state.txFilter.copy(txType = if (state.txFilter.txType == t) null else t)) },
                        label = { Text(t.displayName) }
                    )
                }
                if (selectionMode) {
                    FilterChip(
                        selected = true,
                        onClick = {
                            onDeleteBulk(selectedIds.toList())
                            selectedIds = emptySet()
                            selectionMode = false
                        },
                        label = { Text("Delete (${selectedIds.size})") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (grouped.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "No matching transactions",
                        subtitle = "Try clearing your search or filter, or tap + to add a new transaction."
                    )
                }
            } else {
                grouped.forEach { (dateKey, txsForDate) ->
                    item(key = "header_$dateKey") {
                        val headerTitle = when (dateKey) {
                            todayStr -> "Today"
                            yesterdayStr -> "Yesterday"
                            else -> DateFormatUtils.formatDate(dateKey, state.dateFormat)
                        }
                        Text(
                            headerTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(txsForDate, key = { it.transaction.id }) { item ->
                        val tx = item.transaction
                        val iconTint = parseHexColor(item.categoryColor, colors.primary)
                        UrpCard(
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    if (selectionMode) {
                                        selectedIds = if (selectedIds.contains(tx.id)) selectedIds - tx.id else selectedIds + tx.id
                                        if (selectedIds.isEmpty()) selectionMode = false
                                    } else {
                                        editingTx = item
                                    }
                                },
                                onLongClick = {
                                    selectionMode = true
                                    selectedIds = selectedIds + tx.id
                                }
                            )
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                if (selectionMode) {
                                    Checkbox(
                                        checked = selectedIds.contains(tx.id),
                                        onCheckedChange = { checked ->
                                            selectedIds = if (checked) selectedIds + tx.id else selectedIds - tx.id
                                            if (selectedIds.isEmpty()) selectionMode = false
                                        }
                                    )
                                }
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
                                    val subtitle = if (tx.txType == TransactionType.TRANSFER) {
                                        "${item.accountName ?: ""} → ${item.toAccountName ?: ""}"
                                    } else {
                                        "${item.categoryName ?: "Uncategorized"} • ${item.accountName ?: ""}"
                                    }
                                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val amountColor = when (tx.txType) {
                                        TransactionType.INCOME -> colors.primary
                                        TransactionType.EXPENSE -> colors.danger
                                        TransactionType.TRANSFER -> colors.info
                                    }
                                    val prefix = if (state.privacyMode) "" else when (tx.txType) {
                                        TransactionType.INCOME -> "+"
                                        TransactionType.EXPENSE -> "-"
                                        TransactionType.TRANSFER -> ""
                                    }
                                    Text(
                                        "$prefix${CurrencyManager.formatCurrency(tx.amount, tx.currency, state.privacyMode)}",
                                        style = UrpTextStyles.amountMedium,
                                        color = amountColor
                                    )
                                    Text(tx.paymentType.displayName, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddSheet || editingTx != null) {
        val knownPayees = remember(state.transactions) {
            state.transactions.mapNotNull { it.transaction.payee?.trim()?.takeIf { p -> p.isNotEmpty() } }
                .distinct()
                .sorted()
        }
        TransactionFormModal(
            existing = editingTx,
            initialType = initialTxType,
            accounts = state.accounts.filter { !it.isArchived },
            categories = state.categories,
            knownPayees = knownPayees,
            dateFormat = state.dateFormat,
            onDismiss = {
                editingTx = null
                onDismissAddSheet()
            },
            onSave = { accountId, toAccountId, categoryId, txType, amount, date, time, payee, note, paymentType, status ->
                val existing = editingTx
                if (existing == null) {
                    onCreateTransaction(
                        CreateTransactionInput(
                            accountId = accountId,
                            toAccountId = toAccountId,
                            categoryId = categoryId,
                            txType = txType,
                            amount = amount,
                            date = date,
                            time = time,
                            payee = payee,
                            note = note,
                            paymentType = paymentType,
                            status = status
                        )
                    )
                } else {
                    onUpdateTransaction(
                        existing.transaction.id,
                        UpdateTransactionInput(
                            accountId = accountId,
                            toAccountId = toAccountId,
                            updateToAccountId = true,
                            categoryId = categoryId,
                            updateCategoryId = true,
                            txType = txType,
                            amount = amount,
                            date = date,
                            time = time,
                            updateTime = true,
                            payee = payee,
                            updatePayee = true,
                            note = note,
                            updateNote = true,
                            paymentType = paymentType,
                            status = status
                        )
                    )
                }
                editingTx = null
                onDismissAddSheet()
            },
            onDelete = editingTx?.let { item ->
                {
                    deletingTx = item
                    editingTx = null
                }
            }
        )
    }

    deletingTx?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete Transaction",
            message = "Delete this ${item.transaction.txType.displayName.lowercase()} of ${CurrencyManager.formatCurrency(item.transaction.amount, item.transaction.currency, false)}?",
            onConfirm = {
                onDeleteTransaction(item.transaction.id)
                deletingTx = null
            },
            onDismiss = { deletingTx = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormModal(
    existing: TransactionWithDetails?,
    initialType: TransactionType = TransactionType.EXPENSE,
    accounts: List<Account>,
    categories: List<Category>,
    knownPayees: List<String> = emptyList(),
    dateFormat: String = "YYYY-MM-DD",
    onDismiss: () -> Unit,
    onSave: (
        accountId: String,
        toAccountId: String?,
        categoryId: String?,
        txType: TransactionType,
        amount: Double,
        date: String,
        time: String?,
        payee: String?,
        note: String?,
        paymentType: PaymentType,
        status: TransactionStatus
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val tx = existing?.transaction
    var txType by remember { mutableStateOf(tx?.txType ?: initialType) }
    var amountStr by remember { mutableStateOf(tx?.amount?.toString() ?: "") }
    var accountId by remember { mutableStateOf(tx?.accountId ?: accounts.firstOrNull()?.id ?: "") }
    var toAccountId by remember { mutableStateOf(tx?.toAccountId ?: accounts.getOrNull(1)?.id ?: "") }
    var categoryId by remember { mutableStateOf(tx?.categoryId) }
    var dateStr by remember { mutableStateOf(tx?.date ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var timeStr by remember { mutableStateOf(tx?.time ?: LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var payee by remember { mutableStateOf(tx?.payee ?: "") }
    var note by remember { mutableStateOf(tx?.note ?: "") }
    var paymentType by remember { mutableStateOf(tx?.paymentType ?: PaymentType.CASH) }
    var status by remember { mutableStateOf(tx?.status ?: TransactionStatus.CLEARED) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val payeeSuggestions = remember(payee, knownPayees) {
        val q = payee.trim()
        if (q.isEmpty()) {
            knownPayees.take(5)
        } else {
            knownPayees.filter { it.contains(q, ignoreCase = true) && !it.equals(q, ignoreCase = true) }.take(5)
        }
    }

    val colors = LocalUrpColors.current
    val activeAccent = when (txType) {
        TransactionType.INCOME -> colors.primary
        TransactionType.EXPENSE -> colors.danger
        TransactionType.TRANSFER -> colors.info
    }
    val activeBg = when (txType) {
        TransactionType.INCOME -> colors.primarySubtle
        TransactionType.EXPENSE -> colors.dangerSubtle
        TransactionType.TRANSFER -> colors.infoSubtle
    }
    val accCurrency = accounts.firstOrNull { it.id == accountId }?.currency ?: "BDT"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UrpModalHeader(
                title = if (existing == null) "New Transaction" else "Edit Transaction",
                subtitle = "Record an expense, income, or account transfer",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconTint = activeAccent,
                iconBg = activeBg,
                onDismiss = onDismiss
            )

            UrpSegmentedSelector(
                options = TransactionType.entries.map { it to it.displayName },
                selected = txType,
                onSelect = { txType = it },
                activeColor = activeAccent
            )

            UrpAmountInputCard(
                label = "Amount",
                value = amountStr,
                onValueChange = { amountStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(accCurrency),
                accentColor = activeAccent
            )

            DropdownSelector(
                label = if (txType == TransactionType.TRANSFER) "From Account" else "Account",
                selectedText = accounts.firstOrNull { it.id == accountId }?.name ?: "Select account",
                options = accounts.map { it.id to "${it.name} (${it.currency})" },
                onSelect = { accountId = it }
            )

            if (txType == TransactionType.TRANSFER) {
                DropdownSelector(
                    label = "To Account",
                    selectedText = accounts.firstOrNull { it.id == toAccountId }?.name ?: "Select destination",
                    options = accounts.filter { it.id != accountId }.map { it.id to "${it.name} (${it.currency})" },
                    onSelect = { toAccountId = it }
                )
            } else {
                val filteredCats = categories.filter {
                    if (txType == TransactionType.INCOME) it.categoryType == CategoryType.INCOME
                    else it.categoryType == CategoryType.EXPENSE
                }
                DropdownSelector(
                    label = "Category",
                    selectedText = filteredCats.firstOrNull { it.id == categoryId }?.name ?: "Uncategorized",
                    options = listOf("" to "Uncategorized") + filteredCats.map { it.id to it.name },
                    onSelect = { categoryId = it.ifBlank { null } }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(DateFormatUtils.formatDate(dateStr, dateFormat), maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.75f).height(52.dp)
                ) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(DateFormatUtils.formatTime12h(timeStr), maxLines = 1)
                }
            }

            OutlinedTextField(
                value = payee,
                onValueChange = { payee = it },
                label = { Text("Payee / Merchant") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (payeeSuggestions.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    payeeSuggestions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { payee = suggestion },
                            label = { Text(suggestion) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            DropdownSelector(
                label = "Payment Method",
                selectedText = paymentType.displayName,
                options = PaymentType.entries.map { it.dbValue to it.displayName },
                onSelect = { paymentType = PaymentType.fromDb(it) }
            )

            UrpModalActionBar(
                saveLabel = if (existing == null) "Add Transaction" else "Update Transaction",
                saveEnabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0.0 && accountId.isNotBlank(),
                onSave = {
                    val amt = amountStr.toDoubleOrNull() ?: return@UrpModalActionBar
                    if (amt <= 0.0 || accountId.isBlank()) return@UrpModalActionBar
                    onSave(
                        accountId,
                        if (txType == TransactionType.TRANSFER) toAccountId.takeIf { it.isNotBlank() } else null,
                        if (txType == TransactionType.TRANSFER) null else categoryId,
                        txType,
                        amt,
                        dateStr,
                        timeStr.takeIf { it.isNotBlank() },
                        payee.takeIf { it.isNotBlank() },
                        note.takeIf { it.isNotBlank() },
                        paymentType,
                        status
                    )
                },
                onDelete = onDelete
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(dateStr) {
            runCatching {
                LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            }.getOrElse { System.currentTimeMillis() }
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dateStr = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val parsedTime = remember(timeStr) {
            runCatching { LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("H:mm")) }
                .getOrElse { LocalTime.now() }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = parsedTime.hour,
            initialMinute = parsedTime.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    timeStr = String.format(java.util.Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    selectedText: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(key)
                        expanded = false
                    }
                )
            }
        }
    }
}
