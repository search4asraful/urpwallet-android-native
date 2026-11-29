package io.github.search4asraful.urpwallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.Category
import io.github.search4asraful.urpwallet.data.model.CategoryType
import io.github.search4asraful.urpwallet.data.model.CreateCategoryInput
import io.github.search4asraful.urpwallet.data.model.UpdateCategoryInput
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.EmptyStateCard
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors

private val CATEGORY_COLORS = listOf(
    "#10B981", "#3B82F6", "#8B5CF6", "#F59E0B",
    "#F43F5E", "#06B6D4", "#EC4899", "#14B8A6",
    "#6366F1", "#64748B"
)

private val CATEGORY_ICONS = listOf(
    "ShoppingBag", "Utensils", "Shirt", "Home", "Car",
    "Fuel", "Film", "Wifi", "Activity", "Landmark",
    "Briefcase", "Laptop", "TrendingUp", "Gift", "Wallet"
)

@Composable
fun CategoriesScreen(
    state: WalletUiState,
    onCreateCategory: (CreateCategoryInput) -> Unit,
    onUpdateCategory: (String, UpdateCategoryInput) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    var filterType by remember { mutableStateOf<CategoryType?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Pair<Category, Long>?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }

    val displayed = state.categoryCounts.filter { (cat, _) ->
        filterType == null || cat.categoryType == filterType
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterType == null, onClick = { filterType = null }, label = { Text("All") })
                    CategoryType.entries.forEach { t ->
                        FilterChip(
                            selected = filterType == t,
                            onClick = { filterType = if (filterType == t) null else t },
                            label = { Text(t.displayName) }
                        )
                    }
                }
                Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (displayed.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Category,
                    title = "No categories",
                    subtitle = "Create categories to organize your income and expenses."
                )
            }
        } else {
            items(displayed, key = { it.first.id }) { (cat, txCount) ->
                val catColor = parseHexColor(cat.color, colors.primary)
                UrpCard(onClick = { editing = cat to txCount }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(catColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconForName(cat.icon), contentDescription = null, tint = catColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                cat.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text("$txCount transactions", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                        StatusPill(
                            text = cat.categoryType.displayName,
                            textColor = if (cat.categoryType == CategoryType.INCOME) colors.primary else colors.danger,
                            backgroundColor = if (cat.categoryType == CategoryType.INCOME) colors.primarySubtle else colors.dangerSubtle
                        )
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        val editPair = editing
        CategoryFormModal(
            existing = editPair?.first,
            txCount = editPair?.second ?: 0L,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, type, icon, color ->
                if (editPair == null) {
                    onCreateCategory(CreateCategoryInput(name = name, categoryType = type, icon = icon, color = color))
                } else {
                    onUpdateCategory(
                        editPair.first.id,
                        UpdateCategoryInput(name = name, categoryType = type, icon = icon, color = color)
                    )
                }
                showAdd = false
                editing = null
            },
            onDelete = editPair?.takeIf { it.second == 0L }?.let { (cat, _) ->
                {
                    deleting = cat
                    editing = null
                }
            }
        )
    }

    deleting?.let { cat ->
        ConfirmDeleteDialog(
            title = "Delete Category",
            message = "Delete category '${cat.name}'?",
            onConfirm = {
                onDeleteCategory(cat.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryFormModal(
    existing: Category?,
    txCount: Long,
    onDismiss: () -> Unit,
    onSave: (String, CategoryType, String, String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = LocalUrpColors.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var type by remember { mutableStateOf(existing?.categoryType ?: CategoryType.EXPENSE) }
    var selectedColor by remember { mutableStateOf(existing?.color ?: CATEGORY_COLORS.first()) }
    var selectedIcon by remember { mutableStateOf(existing?.icon ?: CATEGORY_ICONS.first()) }

    val catTint = parseHexColor(selectedColor, colors.primary)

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
                title = if (existing == null) "New Category" else "Edit Category",
                subtitle = "Customize name, type, color & icon",
                icon = iconForName(selectedIcon),
                iconTint = catTint,
                iconBg = catTint.copy(alpha = 0.16f),
                onDismiss = onDismiss
            )

            UrpSegmentedSelector(
                options = CategoryType.entries.map { it to it.displayName },
                selected = type,
                onSelect = { type = it },
                activeColor = if (type == CategoryType.INCOME) colors.primary else colors.danger
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Category Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Color", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CATEGORY_COLORS.forEach { hex ->
                    val c = parseHexColor(hex)
                    val isSel = selectedColor.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(
                                if (isSel) Modifier.border(3.dp, colors.textPrimary, CircleShape) else Modifier
                            )
                            .clickable { selectedColor = hex }
                    )
                }
            }

            Text("Icon", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activeColor = parseHexColor(selectedColor, colors.primary)
                CATEGORY_ICONS.forEach { iconName ->
                    val isSel = selectedIcon == iconName
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) activeColor.copy(alpha = 0.2f) else colors.surfaceSubtle)
                            .border(
                                width = if (isSel) 1.5.dp else 1.dp,
                                color = if (isSel) activeColor else colors.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedIcon = iconName },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            iconForName(iconName),
                            contentDescription = iconName,
                            tint = if (isSel) activeColor else colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (existing != null && txCount > 0L) {
                Text(
                    "Note: This category has $txCount linked transactions and cannot be deleted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }

            UrpModalActionBar(
                saveLabel = if (existing == null) "Create Category" else "Update Category",
                saveEnabled = name.isNotBlank(),
                onSave = {
                    if (name.isNotBlank()) onSave(name.trim(), type, selectedIcon, selectedColor)
                },
                onDelete = onDelete
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
