package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CategoryType
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.PaymentType
import io.github.search4asraful.urpwallet.data.model.Tag
import io.github.search4asraful.urpwallet.data.model.TagStatus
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
import io.github.search4asraful.urpwallet.ui.components.UrpAmountDialer
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerDialog
import io.github.search4asraful.urpwallet.ui.components.UrpDateRangeDialog
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.UrpTimePickerDialog
import io.github.search4asraful.urpwallet.ui.components.evaluateAmountExpression
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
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
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    val hasDateRange = state.txFilter.startDate != null || state.txFilter.endDate != null

    val pageSizes = remember { listOf(25, 50, 100, 500) }
    var pageSize by remember { mutableStateOf(25) }
    var currentPage by remember(state.txFilter) { mutableStateOf(1) }
    val totalItems = state.filteredTransactions.size
    val totalPages = ((totalItems + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(1, totalPages)
    if (safePage != currentPage) currentPage = safePage

    val pagedTransactions = remember(state.filteredTransactions, safePage, pageSize) {
        state.filteredTransactions.drop((safePage - 1) * pageSize).take(pageSize)
    }

    val grouped = remember(pagedTransactions) {
        pagedTransactions.groupBy { it.transaction.date }
    }
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val yesterdayStr = remember { LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact Search Pill + Calendar Date Interval Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                "Search payee, note, category...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                onFilterChange(state.txFilter.copy(search = it.takeIf { s -> s.isNotBlank() }))
                            },
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary),
                            singleLine = true,
                            cursorBrush = SolidColor(colors.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = colors.textMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    searchQuery = ""
                                    onFilterChange(state.txFilter.copy(search = null))
                                }
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (hasDateRange) colors.primarySubtle else colors.surface)
                        .border(
                            1.dp,
                            if (hasDateRange) colors.primary.copy(alpha = 0.4f) else colors.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { showDateRangePicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = "Filter by date range",
                        tint = if (hasDateRange) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (hasDateRange) {
                val rangeLabel = buildString {
                    val s = state.txFilter.startDate?.let { DateFormatUtils.formatDate(it, state.dateFormat) }
                    val e = state.txFilter.endDate?.let { DateFormatUtils.formatDate(it, state.dateFormat) }
                    if (s != null && e != null && s != e) append("$s – $e")
                    else append(s ?: e ?: "")
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.primarySubtle)
                        .border(1.dp, colors.primary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable {
                            onFilterChange(state.txFilter.copy(startDate = null, endDate = null))
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                    Text(
                        rangeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Icon(Icons.Default.Close, contentDescription = "Clear date range", tint = colors.primary, modifier = Modifier.size(14.dp))
                }
            }

            // Compact Type Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterOptions: List<Pair<TransactionType?, String>> = listOf(
                    null to "All",
                    TransactionType.EXPENSE to "Expense",
                    TransactionType.INCOME to "Income",
                    TransactionType.TRANSFER to "Transfer"
                )
                filterOptions.forEach { (typeVal, label) ->
                    val selected = state.txFilter.txType == typeVal
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) colors.primarySubtle else colors.surface)
                            .border(
                                1.dp,
                                if (selected) colors.primary.copy(alpha = 0.4f) else colors.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onFilterChange(
                                    state.txFilter.copy(
                                        txType = if (typeVal != null && selected) null else typeVal
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.primary else colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (selectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.dangerSubtle)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${selectedIds.size} selected",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.danger
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.clickable {
                                selectedIds = emptySet()
                                selectionMode = false
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable {
                                if (selectedIds.isNotEmpty()) {
                                    showBulkDeleteConfirm = true
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = colors.danger, modifier = Modifier.size(16.dp))
                            Text("Delete", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.danger)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 0.dp)
                        )
                    }
                    items(txsForDate, key = { it.transaction.id }) { item ->
                        val tx = item.transaction
                        val iconTint = parseHexColor(item.categoryColor, colors.primary)
                        UrpCard(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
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
                                    Box(
                                        modifier = Modifier.size(34.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Checkbox(
                                            checked = selectedIds.contains(tx.id),
                                            onCheckedChange = { checked ->
                                                selectedIds = if (checked) selectedIds + tx.id else selectedIds - tx.id
                                                if (selectedIds.isEmpty()) selectionMode = false
                                            }
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(iconTint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (tx.txType == TransactionType.TRANSFER) Icons.Default.SwapHoriz else iconForName(item.categoryIcon),
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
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
                                    if (tx.tagIds.isNotEmpty() || tx.warrantyInMonth > 0) {
                                        val tagMap = state.tags.associateBy { it.id }
                                        val tagNames = tx.tagIds.mapNotNull { tagMap[it]?.name }
                                        val extra = buildList {
                                            if (tagNames.isNotEmpty()) add(tagNames.joinToString(", ") { "#$it" })
                                            if (tx.warrantyInMonth > 0) add("${tx.warrantyInMonth}m warranty")
                                        }
                                        if (extra.isNotEmpty()) {
                                            Text(
                                                extra.joinToString(" • "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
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
        }

        if (totalItems > 0) {
            var showPageSizeMenu by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .border(width = 1.dp, color = colors.border, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable { showPageSizeMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$pageSize / page",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select page size",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showPageSizeMenu,
                        onDismissRequest = { showPageSizeMenu = false }
                    ) {
                        pageSizes.forEach { size ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "$size per page",
                                        fontWeight = if (pageSize == size) FontWeight.Bold else FontWeight.Normal,
                                        color = if (pageSize == size) colors.primary else colors.textPrimary
                                    )
                                },
                                onClick = {
                                    pageSize = size
                                    currentPage = 1
                                    showPageSizeMenu = false
                                }
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                            .clickable(enabled = safePage > 1) { currentPage = safePage - 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous page",
                            tint = if (safePage > 1) colors.textPrimary else colors.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "$safePage / $totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                            .clickable(enabled = safePage < totalPages) { currentPage = safePage + 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next page",
                            tint = if (safePage < totalPages) colors.textPrimary else colors.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showBulkDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Delete Transactions",
            message = "Delete ${selectedIds.size} selected transaction${if (selectedIds.size == 1) "" else "s"}?",
            onConfirm = {
                onDeleteBulk(selectedIds.toList())
                selectedIds = emptySet()
                selectionMode = false
                showBulkDeleteConfirm = false
            },
            onDismiss = { showBulkDeleteConfirm = false }
        )
    }

    if (showDateRangePicker) {
        UrpDateRangeDialog(
            initialStartDate = state.txFilter.startDate,
            initialEndDate = state.txFilter.endDate,
            dateFormat = state.dateFormat,
            onDismiss = { showDateRangePicker = false },
            onApply = { startIso, endIso ->
                onFilterChange(state.txFilter.copy(startDate = startIso, endDate = endIso))
                showDateRangePicker = false
            }
        )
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
            tags = state.tags,
            knownPayees = knownPayees,
            dateFormat = state.dateFormat,
            onDismiss = {
                editingTx = null
                onDismissAddSheet()
            },
            onSave = { accountId, toAccountId, categoryId, txType, amount, date, time, payee, note, paymentType, status, warrantyInMonth, tagIds ->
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
                            status = status,
                            warrantyInMonth = warrantyInMonth,
                            tagIds = tagIds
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
                            status = status,
                            warrantyInMonth = warrantyInMonth,
                            tagIds = tagIds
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormModal(
    existing: TransactionWithDetails?,
    initialType: TransactionType = TransactionType.EXPENSE,
    accounts: List<Account>,
    categories: List<Category>,
    tags: List<Tag> = emptyList(),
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
        status: TransactionStatus,
        warrantyInMonth: Int,
        tagIds: List<String>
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
    var warrantyStr by remember { mutableStateOf(if ((tx?.warrantyInMonth ?: 0) > 0) tx!!.warrantyInMonth.toString() else "") }
    var selectedTagIds by remember { mutableStateOf(tx?.tagIds ?: emptyList()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var payeeFocused by remember { mutableStateOf(false) }

    val payeeSuggestions = remember(payee, knownPayees) {
        val q = payee.trim()
        if (q.isEmpty()) {
            emptyList()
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

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Transaction" else "Edit Transaction",
            subtitle = "Record income, expense or transfer",
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            iconTint = activeAccent,
            iconBg = activeBg,
            onDismiss = onDismiss
        )
        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { payeeFocused = it.isFocused }
            )
            if (payeeFocused && payeeSuggestions.isNotEmpty()) {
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

            if (txType == TransactionType.EXPENSE) {
                val warrantyPresets = listOf(0, 3, 6, 12, 24, 36, 60)
                val initialMonths = warrantyStr.toIntOrNull() ?: 0
                var useCustomWarranty by remember { mutableStateOf(initialMonths > 0 && !warrantyPresets.contains(initialMonths)) }
                val warrantyDisplay = when {
                    useCustomWarranty -> "Custom ($initialMonths months)"
                    initialMonths == 0 -> "No Warranty"
                    initialMonths == 12 -> "12 Months (1 Year)"
                    initialMonths == 24 -> "24 Months (2 Years)"
                    initialMonths == 36 -> "36 Months (3 Years)"
                    initialMonths == 60 -> "60 Months (5 Years)"
                    else -> "$initialMonths Months"
                }
                val warrantyOptions = listOf(
                    "0" to "No Warranty",
                    "3" to "3 Months",
                    "6" to "6 Months",
                    "12" to "12 Months (1 Year)",
                    "24" to "24 Months (2 Years)",
                    "36" to "36 Months (3 Years)",
                    "60" to "60 Months (5 Years)",
                    "custom" to "Custom Months..."
                )
                DropdownSelector(
                    label = "Warranty",
                    selectedText = warrantyDisplay,
                    options = warrantyOptions,
                    onSelect = { sel ->
                        if (sel == "custom") {
                            useCustomWarranty = true
                        } else {
                            useCustomWarranty = false
                            warrantyStr = if (sel == "0") "" else sel
                        }
                    }
                )
                if (useCustomWarranty) {
                    OutlinedTextField(
                        value = warrantyStr,
                        onValueChange = { v -> warrantyStr = v.filter { it.isDigit() } },
                        label = { Text("Custom Warranty (Months)") },
                        placeholder = { Text("e.g. 18") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            val availableTags = tags.filter { it.status == TagStatus.ACTIVE || selectedTagIds.contains(it.id) }
            var tagsExpanded by remember { mutableStateOf(false) }
            val selectedTagNames = availableTags.filter { selectedTagIds.contains(it.id) }.map { it.name }
            ExposedDropdownMenuBox(
                expanded = tagsExpanded,
                onExpandedChange = { tagsExpanded = !tagsExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if (selectedTagNames.isEmpty()) "None selected" else selectedTagNames.joinToString(", "),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tags") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tagsExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = tagsExpanded,
                    onDismissRequest = { tagsExpanded = false }
                ) {
                    if (availableTags.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No tags available", color = colors.textMuted) },
                            onClick = { tagsExpanded = false }
                        )
                    } else {
                        availableTags.forEach { tag ->
                            val isSelected = selectedTagIds.contains(tag.id)
                            val dotColor = parseHexColor(tag.color, colors.primary)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = null
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Text(
                                            tag.name,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = colors.textPrimary
                                        )
                                    }
                                },
                                onClick = {
                                    selectedTagIds = if (isSelected) {
                                        selectedTagIds - tag.id
                                    } else {
                                        selectedTagIds + tag.id
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        val resolvedAmount = evaluateAmountExpression(amountStr)?.toDoubleOrNull() ?: 0.0
        UrpModalActionBar(
            saveLabel = if (existing == null) "Add Transaction" else "Update Transaction",
            saveEnabled = resolvedAmount > 0.0 && accountId.isNotBlank(),
            onSave = {
                val amt = evaluateAmountExpression(amountStr)?.toDoubleOrNull() ?: return@UrpModalActionBar
                if (amt <= 0.0 || accountId.isBlank()) return@UrpModalActionBar
                val warranty = if (txType == TransactionType.EXPENSE) (warrantyStr.toIntOrNull() ?: 0).coerceAtLeast(0) else 0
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
                    status,
                    warranty,
                    selectedTagIds
                )
            },
            onDelete = onDelete
        )
    }

    if (showDatePicker) {
        UrpDatePickerDialog(
            initialIsoDate = dateStr,
            dateFormat = dateFormat,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                dateStr = picked
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        UrpTimePickerDialog(
            initialTime = timeStr,
            onDismiss = { showTimePicker = false },
            onConfirm = { picked ->
                timeStr = picked
                showTimePicker = false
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
