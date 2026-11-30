package io.github.search4asraful.urpwallet.ui.screens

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.CreateShoppingItemInput
import io.github.search4asraful.urpwallet.data.model.ShoppingItem
import io.github.search4asraful.urpwallet.data.model.ShoppingPriority
import io.github.search4asraful.urpwallet.data.model.UpdateShoppingItemInput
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
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.evaluateAmountExpression
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles

private enum class ShoppingFilter(val label: String) {
    ALL("All"),
    TO_BUY("To Buy"),
    DONE("Done")
}

@Composable
fun ShoppingListScreen(
    state: WalletUiState,
    onCreateItem: (CreateShoppingItemInput) -> Unit,
    onUpdateItem: (String, UpdateShoppingItemInput) -> Unit,
    onToggleChecked: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearChecked: () -> Unit
) {
    val colors = LocalUrpColors.current
    var quickTitle by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ShoppingFilter.ALL) }
    var showAddModal by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ShoppingItem?>(null) }
    var deleting by remember { mutableStateOf<ShoppingItem?>(null) }

    val toBuyItems = state.shoppingItems.filter { !it.isChecked }
    val doneItems = state.shoppingItems.filter { it.isChecked }
    val estimatedRemaining = toBuyItems.sumOf { item ->
        val price = item.estimatedPrice ?: 0.0
        val curr = item.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
        CurrencyManager.convertCurrency(price, curr, state.baseCurrency)
    }

    val displayed = when (filter) {
        ShoppingFilter.ALL -> state.shoppingItems
        ShoppingFilter.TO_BUY -> toBuyItems
        ShoppingFilter.DONE -> doneItems
    }

    fun submitQuickAdd() {
        val trimmed = quickTitle.trim()
        if (trimmed.isNotEmpty()) {
            onCreateItem(CreateShoppingItemInput(title = trimmed, currency = state.baseCurrency))
            quickTitle = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UrpHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Estimated Remaining", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        Text(
                            CurrencyManager.formatCurrency(estimatedRemaining, state.baseCurrency, state.privacyMode),
                            style = UrpTextStyles.amountHero,
                            color = colors.primary
                        )
                        Text(
                            "${toBuyItems.size} to buy • ${doneItems.size} completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (doneItems.isNotEmpty()) {
                            FilledTonalIconButton(onClick = onClearChecked) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear done")
                            }
                        }
                        Button(onClick = { showAddModal = true }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quickTitle,
                    onValueChange = { quickTitle = it },
                    placeholder = { Text("Quick add item...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitQuickAdd() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = { if (quickTitle.isNotBlank()) submitQuickAdd() else showAddModal = true },
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add item")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShoppingFilter.entries.forEach { f ->
                    val selected = filter == f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) colors.primarySubtle else colors.surface)
                            .border(
                                1.dp,
                                if (selected) colors.primary.copy(alpha = 0.45f) else colors.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { filter = f },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            f.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.primary else colors.textSecondary
                        )
                    }
                }
            }
        }

        if (displayed.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = if (filter == ShoppingFilter.DONE) "No completed items" else "Shopping list is empty",
                    subtitle = "Type above to quickly add items or tap New for quantity & price."
                )
            }
        } else {
            items(displayed, key = { it.id }) { item ->
                val priorityColor = when (item.priority) {
                    ShoppingPriority.HIGH -> colors.danger
                    ShoppingPriority.NORMAL -> colors.info
                    ShoppingPriority.LOW -> colors.textMuted
                }
                val priorityBg = when (item.priority) {
                    ShoppingPriority.HIGH -> colors.dangerSubtle
                    ShoppingPriority.NORMAL -> colors.infoSubtle
                    ShoppingPriority.LOW -> colors.surfaceHover
                }
                val curr = item.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency

                UrpCard(onClick = { editing = item }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (item.isChecked) colors.primary else Color.Transparent)
                                .border(
                                    1.8.dp,
                                    if (item.isChecked) colors.primary else colors.textMuted,
                                    CircleShape
                                )
                                .clickable { onToggleChecked(item.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isChecked) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (item.isChecked) colors.textMuted else colors.textPrimary,
                                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (item.priority == ShoppingPriority.HIGH && !item.isChecked) {
                                    StatusPill(item.priority.displayName, priorityColor, priorityBg)
                                }
                            }
                            val meta = buildList {
                                item.quantity?.takeIf { it.isNotBlank() }?.let { add(it) }
                                item.category?.takeIf { it.isNotBlank() }?.let { add(it) }
                                item.note?.takeIf { it.isNotBlank() }?.let { add(it) }
                            }
                            if (meta.isNotEmpty()) {
                                Text(
                                    meta.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        item.estimatedPrice?.let { price ->
                            Spacer(Modifier.width(8.dp))
                            Text(
                                CurrencyManager.formatCurrency(price, curr, state.privacyMode),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.isChecked) colors.textMuted else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddModal || editing != null) {
        ShoppingItemFormModal(
            existing = editing,
            baseCurrency = state.baseCurrency,
            onDismiss = {
                showAddModal = false
                editing = null
            },
            onSave = { title, quantity, price, category, note, priority, isChecked ->
                val cur = editing
                if (cur == null) {
                    onCreateItem(
                        CreateShoppingItemInput(
                            title = title,
                            quantity = quantity,
                            estimatedPrice = price,
                            currency = state.baseCurrency,
                            category = category,
                            note = note,
                            priority = priority
                        )
                    )
                } else {
                    onUpdateItem(
                        cur.id,
                        UpdateShoppingItemInput(
                            title = title,
                            quantity = quantity,
                            updateQuantity = true,
                            estimatedPrice = price,
                            updateEstimatedPrice = true,
                            category = category,
                            updateCategory = true,
                            note = note,
                            updateNote = true,
                            priority = priority,
                            isChecked = isChecked
                        )
                    )
                }
                showAddModal = false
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
            title = "Delete Item",
            message = "Remove \"${item.title}\" from your shopping list?",
            onConfirm = {
                onDeleteItem(item.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun ShoppingItemFormModal(
    existing: ShoppingItem?,
    baseCurrency: String,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        quantity: String?,
        price: Double?,
        category: String?,
        note: String?,
        priority: ShoppingPriority,
        isChecked: Boolean
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val colors = LocalUrpColors.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var quantity by remember { mutableStateOf(existing?.quantity ?: "") }
    var priceStr by remember { mutableStateOf(existing?.estimatedPrice?.toString() ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var priority by remember { mutableStateOf(existing?.priority ?: ShoppingPriority.NORMAL) }
    var isChecked by remember { mutableStateOf(existing?.isChecked ?: false) }

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Shopping Item" else "Edit Shopping Item",
            subtitle = "Plan what you need to buy",
            icon = Icons.Default.ShoppingCart,
            iconTint = colors.primary,
            iconBg = colors.primarySubtle,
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Item Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity (e.g. 2 kg)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Group / Aisle") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            UrpAmountInputCard(
                label = "Estimated Price (optional)",
                value = priceStr,
                onValueChange = { priceStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(existing?.currency ?: baseCurrency),
                accentColor = colors.primary
            )

            Text("Priority", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            UrpSegmentedSelector(
                options = ShoppingPriority.entries.map { it to it.displayName },
                selected = priority,
                onSelect = { priority = it },
                activeColor = when (priority) {
                    ShoppingPriority.HIGH -> colors.danger
                    ShoppingPriority.NORMAL -> colors.primary
                    ShoppingPriority.LOW -> colors.info
                }
            )

            if (existing != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isChecked = !isChecked }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isChecked, onCheckedChange = { isChecked = it })
                    Text("Mark as bought / completed", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))
        val parsedPrice = evaluateAmountExpression(priceStr)?.toDoubleOrNull()
        UrpModalActionBar(
            saveLabel = if (existing == null) "Add Item" else "Update Item",
            saveEnabled = title.isNotBlank(),
            onSave = {
                if (title.isNotBlank()) {
                    onSave(
                        title.trim(),
                        quantity.trim().takeIf { it.isNotEmpty() },
                        parsedPrice?.takeIf { it >= 0.0 },
                        category.trim().takeIf { it.isNotEmpty() },
                        note.trim().takeIf { it.isNotEmpty() },
                        priority,
                        isChecked
                    )
                }
            },
            onDelete = onDelete
        )
    }
}
