package io.github.search4asraful.urpwallet.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.AccountType
import io.github.search4asraful.urpwallet.data.model.CreateAccountInput
import io.github.search4asraful.urpwallet.data.model.UpdateAccountInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpAmountInputCard
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpFullScreenModal
import io.github.search4asraful.urpwallet.ui.components.UrpHeroCard
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles

@Composable
fun AccountsScreen(
    state: WalletUiState,
    onCreateAccount: (CreateAccountInput) -> Unit,
    onUpdateAccount: (String, UpdateAccountInput) -> Unit,
    onDeleteAccount: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Account?>(null) }
    var deleting by remember { mutableStateOf<Account?>(null) }

    val active = state.accounts.filter { !it.isArchived }
    val archived = state.accounts.filter { it.isArchived }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UrpHeroCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Total Net Worth", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            CurrencyManager.formatCurrency(state.netWorth, state.baseCurrency, state.privacyMode),
                            style = UrpTextStyles.amountHero,
                            color = colors.textPrimary
                        )
                    }
                    Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (state.accounts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = "No accounts yet",
                    subtitle = "Add your bank, cash, savings, or credit card accounts."
                )
            }
        } else {
            items(active, key = { it.id }) { acc ->
                AccountRowCard(acc = acc, privacyMode = state.privacyMode, onClick = { editing = acc })
            }
            if (archived.isNotEmpty()) {
                item {
                    Text(
                        "Archived",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(archived, key = { it.id }) { acc ->
                    AccountRowCard(acc = acc, privacyMode = state.privacyMode, onClick = { editing = acc })
                }
            }
        }
    }

    if (showAdd || editing != null) {
        AccountFormModal(
            existing = editing,
            defaultCurrency = state.baseCurrency,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, type, currency, balance, color, isArch ->
                val cur = editing
                val icon = defaultIconForAccountType(type)
                if (cur == null) {
                    onCreateAccount(CreateAccountInput(name = name, accountType = type, currency = currency, balance = balance, color = color, icon = icon))
                } else {
                    onUpdateAccount(cur.id, UpdateAccountInput(name = name, accountType = type, currency = currency, balance = balance, color = color, icon = icon, isArchived = isArch))
                }
                showAdd = false
                editing = null
            },
            onDelete = editing?.let { acc ->
                {
                    deleting = acc
                    editing = null
                }
            }
        )
    }

    deleting?.let { acc ->
        ConfirmDeleteDialog(
            title = "Delete Account",
            message = "Deleting '${acc.name}' will also delete its transactions. Continue?",
            onConfirm = {
                onDeleteAccount(acc.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

private fun defaultIconForAccountType(type: AccountType): String = when (type) {
    AccountType.CASH -> "Wallet"
    AccountType.BANK -> "Landmark"
    AccountType.MFS -> "Smartphone"
    AccountType.CREDIT_CARD -> "CreditCard"
    AccountType.SAVINGS -> "PiggyBank"
    AccountType.INVESTMENT -> "TrendingUp"
    AccountType.CRYPTO -> "Crypto"
    AccountType.LOAN -> "AttachMoney"
}

@Composable
private fun AccountRowCard(acc: Account, privacyMode: Boolean, onClick: () -> Unit) {
    val colors = LocalUrpColors.current
    val accColor = parseHexColor(acc.color, colors.primary)
    val effectiveIcon = if (acc.icon == "Wallet" && acc.accountType != AccountType.CASH) {
        defaultIconForAccountType(acc.accountType)
    } else {
        acc.icon
    }
    UrpCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconForName(effectiveIcon), contentDescription = null, tint = accColor)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        acc.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (acc.isArchived) colors.textMuted else colors.textPrimary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    if (acc.isArchived) {
                        StatusPill("Archived", colors.textMuted, colors.surfaceSubtle)
                    }
                }
                Text("${acc.accountType.displayName} • ${acc.currency}", style = MaterialTheme.typography.labelSmall, color = colors.textMuted, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text(
                CurrencyManager.formatCurrency(acc.balance, acc.currency, privacyMode),
                style = UrpTextStyles.amountMedium,
                color = if (acc.balance < 0) colors.danger else colors.textPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountFormModal(
    existing: Account?,
    defaultCurrency: String,
    onDismiss: () -> Unit,
    onSave: (String, AccountType, String, Double, String, Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var type by remember { mutableStateOf(existing?.accountType ?: AccountType.BANK) }
    var currency by remember { mutableStateOf(existing?.currency ?: defaultCurrency) }
    var balanceStr by remember { mutableStateOf((existing?.balance ?: 0.0).toString()) }
    var color by remember { mutableStateOf(existing?.color ?: "#10B981") }
    var isArchived by remember { mutableStateOf(existing?.isArchived ?: false) }

    val colors = LocalUrpColors.current
    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Account" else "Edit Account",
            subtitle = "Bank, cash, savings, or credit card",
            icon = Icons.Default.AccountBalanceWallet,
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
                label = "Current Balance",
                value = balanceStr,
                onValueChange = { balanceStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = colors.primary,
                allowNegative = true
            )
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Account Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                label = "Account Type",
                selectedText = type.displayName,
                options = AccountType.entries.map { it.dbValue to it.displayName },
                onSelect = { type = AccountType.fromDb(it) }
            )
            DropdownSelector(
                label = "Currency",
                selectedText = currency,
                options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to it.label },
                onSelect = { currency = it }
            )
            if (existing != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Archived", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                    Switch(checked = isArchived, onCheckedChange = { isArchived = it })
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        UrpModalActionBar(
            saveLabel = if (existing == null) "Create Account" else "Update Account",
            saveEnabled = name.isNotBlank(),
            onSave = {
                val bal = balanceStr.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank()) onSave(name.trim(), type, currency, bal, color, isArchived)
            },
            onDelete = onDelete
        )
    }
}
