package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.BillFrequency
import io.github.search4asraful.urpwallet.data.model.BillWithDetails
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CreateBillInput
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.UpdateBillInput
import io.github.search4asraful.urpwallet.data.repository.BillRepository
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.ConfirmPayBillDialog
import io.github.search4asraful.urpwallet.ui.components.ConfirmSettleOverdueDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerDialog
import io.github.search4asraful.urpwallet.ui.components.UrpDatePickerField
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.UrpTimePickerDialog
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun BillsScreen(
    state: WalletUiState,
    onCreateBill: (CreateBillInput) -> Unit,
    onUpdateBill: (String, UpdateBillInput) -> Unit,
    onDeleteBill: (String) -> Unit,
    onPayBill: (String) -> Unit,
    onSettleOverdue: (String) -> Unit = onPayBill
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
                val billCurr = b.currency?.takeIf { it.isNotBlank() } ?: item.accountCurrency ?: state.baseCurrency
                val dueOccurrences = remember(b) {
                    if (b.isActive) BillRepository.computeDueOccurrences(b) else emptyList()
                }
                val isOverdue = b.isActive && b.nextDate < today
                val isDueToday = b.isActive && b.nextDate == today
                val timeLabel = b.nextTime?.takeIf { it.isNotBlank() }?.let { " • ${DateFormatUtils.formatTime12h(it)}" } ?: ""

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
                                    dueOccurrences.size > 1 -> StatusPill("${dueOccurrences.size} Overdue", colors.danger, colors.dangerSubtle)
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
                                "Next: ${DateFormatUtils.formatDate(b.nextDate, state.dateFormat)}$timeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                CurrencyManager.formatCurrency(b.amount, billCurr, state.privacyMode),
                                style = UrpTextStyles.amountMedium,
                                color = if (b.billType == TransactionType.INCOME) colors.primary else colors.textPrimary
                            )
                            if (b.isActive) {
                                FilledTonalButton(
                                    onClick = { paying = item },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        if (dueOccurrences.size > 1) "Settle (${dueOccurrences.size})" else "Pay Now",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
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
            baseCurrency = state.baseCurrency,
            dateFormat = state.dateFormat,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, amount, currency, billType, accountId, categoryId, payee, freq, nextDate, nextTime, autoRec, active ->
                val cur = editing
                if (cur == null) {
                    onCreateBill(CreateBillInput(name = name, amount = amount, currency = currency, billType = billType, accountId = accountId, categoryId = categoryId, payee = payee, frequency = freq, nextDate = nextDate, nextTime = nextTime, autoRecord = autoRec, isActive = active))
                } else {
                    onUpdateBill(cur.bill.id, UpdateBillInput(name = name, amount = amount, currency = currency, billType = billType, accountId = accountId, categoryId = categoryId, updateCategoryId = true, payee = payee, updatePayee = true, frequency = freq, nextDate = nextDate, nextTime = nextTime, updateNextTime = true, autoRecord = autoRec, isActive = active))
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
        val billCurr = item.bill.currency?.takeIf { it.isNotBlank() } ?: item.accountCurrency ?: state.baseCurrency
        val dueDates = remember(item.bill) { BillRepository.computeDueOccurrences(item.bill) }
        if (dueDates.size > 1) {
            val nextAfter = BillRepository.calculateNextDate(dueDates.last(), item.bill.frequency)
            ConfirmSettleOverdueDialog(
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
                    paying = null
                },
                onDismiss = { paying = null }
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
                    paying = null
                },
                onDismiss = { paying = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillFormModal(
    existing: BillWithDetails?,
    accounts: List<Account>,
    categories: List<Category>,
    baseCurrency: String = "BDT",
    dateFormat: String = "YYYY-MM-DD",
    onDismiss: () -> Unit,
    onSave: (String, Double, String, TransactionType, String, String?, String?, BillFrequency, String, String?, Boolean, Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val b = existing?.bill
    var name by remember { mutableStateOf(b?.name ?: "") }
    var amountStr by remember { mutableStateOf(b?.amount?.toString() ?: "") }
    var billType by remember { mutableStateOf(b?.billType ?: TransactionType.EXPENSE) }
    var accountId by remember { mutableStateOf(b?.accountId ?: accounts.firstOrNull()?.id ?: "") }
    val selectedAccount = accounts.firstOrNull { it.id == accountId }
    val accountCurrency = selectedAccount?.currency ?: baseCurrency
    var currency by remember { mutableStateOf(b?.currency?.takeIf { it.isNotBlank() } ?: accountCurrency) }
    val showCurrencyField = accountCurrency != baseCurrency
    val effectiveCurrency = if (showCurrencyField) currency else accountCurrency
    var categoryId by remember { mutableStateOf(b?.categoryId) }
    var payee by remember { mutableStateOf(b?.payee ?: "") }
    var freq by remember { mutableStateOf(b?.frequency ?: BillFrequency.MONTHLY) }
    var nextDate by remember { mutableStateOf(b?.nextDate ?: LocalDate.now().toString()) }
    var nextTime by remember {
        mutableStateOf(
            b?.nextTime?.takeIf { it.isNotBlank() }
                ?: LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        )
    }
    var autoRecord by remember { mutableStateOf(b?.autoRecord ?: false) }
    var isActive by remember { mutableStateOf(b?.isActive ?: true) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val colors = LocalUrpColors.current
    val activeAccent = if (billType == TransactionType.INCOME) colors.primary else colors.info
    val activeBg = if (billType == TransactionType.INCOME) colors.primarySubtle else colors.infoSubtle
    val parsedNextDate = remember(nextDate) {
        runCatching { LocalDate.parse(nextDate, DateTimeFormatter.ISO_LOCAL_DATE) }
            .getOrElse { LocalDate.now() }
    }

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
                currencySymbol = CurrencyManager.getCurrencySymbol(effectiveCurrency),
                accentColor = activeAccent
            )
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Bill Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                label = "Account",
                selectedText = selectedAccount?.let { "${it.name} (${it.currency})" } ?: "Select account",
                options = accounts.map { it.id to "${it.name} (${it.currency})" },
                onSelect = { newId ->
                    accountId = newId
                    val newAccCurr = accounts.firstOrNull { it.id == newId }?.currency ?: baseCurrency
                    currency = newAccCurr
                }
            )
            if (showCurrencyField) {
                DropdownSelector(
                    label = "Currency",
                    selectedText = currency,
                    options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to it.label },
                    onSelect = { currency = it }
                )
            }
            DropdownSelector(
                label = "Category",
                selectedText = categories.firstOrNull { it.id == categoryId }?.name ?: "None",
                options = listOf("" to "None") + categories.map { it.id to it.name },
                onSelect = { categoryId = it.ifBlank { null } }
            )

            Text(
                "Frequency & Schedule",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary
            )
            UrpSegmentedSelector(
                options = BillFrequency.entries.map { it to it.displayName },
                selected = freq,
                onSelect = { freq = it },
                activeColor = activeAccent
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceSubtle,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (freq) {
                        BillFrequency.DAILY -> {
                            Text(
                                "Daily Time",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp), tint = activeAccent)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    DateFormatUtils.formatTime12h(nextTime),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("Change", style = MaterialTheme.typography.labelSmall, color = activeAccent)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showDatePicker = true }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Starts / Next Date", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                Text(
                                    DateFormatUtils.formatDate(nextDate, dateFormat),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = activeAccent
                                )
                            }
                        }

                        BillFrequency.WEEKLY -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Repeat Every Week On",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                ScheduleTimePill(
                                    time24 = nextTime,
                                    accent = activeAccent,
                                    onClick = { showTimePicker = true }
                                )
                            }
                            val selectedDay = parsedNextDate.dayOfWeek
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DayOfWeek.entries.forEach { day ->
                                    val isSelected = day == selectedDay
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) activeAccent else colors.surface)
                                            .border(
                                                1.dp,
                                                if (isSelected) activeAccent else colors.border,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                val todayDate = LocalDate.now()
                                                nextDate = todayDate.with(TemporalAdjusters.nextOrSame(day))
                                                    .format(DateTimeFormatter.ISO_LOCAL_DATE)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showDatePicker = true }
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Next Occurrence", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                Text(
                                    DateFormatUtils.formatDate(nextDate, dateFormat),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = activeAccent
                                )
                            }
                        }

                        BillFrequency.MONTHLY -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Monthly Calendar",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                ScheduleTimePill(
                                    time24 = nextTime,
                                    accent = activeAccent,
                                    onClick = { showTimePicker = true }
                                )
                            }
                            InlineMonthlyCalendar(
                                selectedDate = parsedNextDate,
                                accentColor = activeAccent,
                                onSelectDate = { picked ->
                                    nextDate = picked.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                }
                            )
                        }

                        BillFrequency.YEARLY -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Yearly Schedule",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                ScheduleTimePill(
                                    time24 = nextTime,
                                    accent = activeAccent,
                                    onClick = { showTimePicker = true }
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val updated = parsedNextDate.withYear((parsedNextDate.year - 1).coerceAtLeast(1970))
                                        nextDate = updated.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    }
                                ) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Year", tint = colors.textPrimary)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Year", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text(
                                        parsedNextDate.year.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = activeAccent
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val updated = parsedNextDate.withYear((parsedNextDate.year + 1).coerceAtMost(2100))
                                        nextDate = updated.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    }
                                ) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Year", tint = colors.textPrimary)
                                }
                            }
                            UrpDatePickerField(
                                label = "Date",
                                isoDate = nextDate,
                                dateFormat = dateFormat,
                                onDateSelected = { nextDate = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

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
                    onSave(name.trim(), amt, effectiveCurrency, billType, accountId, categoryId, payee.takeIf { it.isNotBlank() }, freq, nextDate, nextTime, autoRecord, isActive)
                }
            },
            onDelete = onDelete
        )
    }

    if (showTimePicker) {
        UrpTimePickerDialog(
            initialTime = nextTime,
            onDismiss = { showTimePicker = false },
            onConfirm = { picked ->
                nextTime = picked
                showTimePicker = false
            }
        )
    }

    if (showDatePicker) {
        UrpDatePickerDialog(
            initialIsoDate = nextDate,
            dateFormat = dateFormat,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                nextDate = picked
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun ScheduleTimePill(
    time24: String,
    accent: Color,
    onClick: () -> Unit
) {
    val colors = LocalUrpColors.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp), tint = accent)
        Text(
            text = DateFormatUtils.formatTime12h(time24),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun InlineMonthlyCalendar(
    selectedDate: LocalDate,
    accentColor: Color,
    onSelectDate: (LocalDate) -> Unit
) {
    val colors = LocalUrpColors.current
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    var displayedMonth by remember(selectedDate.year, selectedDate.monthValue) {
        mutableStateOf(YearMonth.from(selectedDate))
    }
    val today = remember { LocalDate.now() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = colors.textPrimary)
            }
            Text(
                text = "${displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${displayedMonth.year}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            IconButton(
                onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = colors.textPrimary)
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
        }

        val firstDayOffset = displayedMonth.atDay(1).dayOfWeek.value % 7
        val totalDays = displayedMonth.lengthOfMonth()
        val totalCells = ((firstDayOffset + totalDays + 6) / 7) * 7
        for (rowStart in 0 until totalCells step 7) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIdx = rowStart + col
                    val dayNum = cellIdx - firstDayOffset + 1
                    if (dayNum in 1..totalDays) {
                        val cellDate = displayedMonth.atDay(dayNum)
                        val isSelected = cellDate == selectedDate
                        val isToday = cellDate == today
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .padding(1.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) accentColor else Color.Transparent)
                                .then(
                                    if (!isSelected && isToday) Modifier.border(1.dp, accentColor, CircleShape)
                                    else Modifier
                                )
                                .clickable { onSelectDate(cellDate) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) onPrimary else colors.textPrimary
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f).height(34.dp))
                    }
                }
            }
        }
    }
}
