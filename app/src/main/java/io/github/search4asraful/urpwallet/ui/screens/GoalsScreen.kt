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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.data.model.CreateGoalInput
import io.github.search4asraful.urpwallet.data.model.Goal
import io.github.search4asraful.urpwallet.data.model.GoalStatus
import io.github.search4asraful.urpwallet.data.model.UpdateGoalInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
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
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.components.evaluateAmountExpression
import io.github.search4asraful.urpwallet.ui.components.iconForName
import io.github.search4asraful.urpwallet.ui.components.parseHexColor
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import kotlin.math.roundToInt

private val GOAL_COLORS = listOf(
    "#10B981", "#3B82F6", "#8B5CF6", "#F59E0B",
    "#EC4899", "#06B6D4", "#14B8A6", "#6366F1"
)

private val GOAL_ICONS = listOf(
    "Flag", "PiggyBank", "Laptop", "Home", "Car",
    "Gift", "GraduationCap", "Heart", "TrendingUp", "Wallet"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    state: WalletUiState,
    onCreateGoal: (CreateGoalInput) -> Unit,
    onUpdateGoal: (String, UpdateGoalInput) -> Unit,
    onAddContribution: (String, Double) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    var filterStatus by remember { mutableStateOf<GoalStatus?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Goal?>(null) }
    var contributing by remember { mutableStateOf<Goal?>(null) }
    var deleting by remember { mutableStateOf<Goal?>(null) }

    val displayed = state.goals.filter { filterStatus == null || it.status == filterStatus }

    val totalSaved = state.goals.sumOf { g ->
        val gCurr = g.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
        CurrencyManager.convertCurrency(g.currentAmount, gCurr, state.baseCurrency)
    }
    val totalTarget = state.goals.sumOf { g ->
        val gCurr = g.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
        CurrencyManager.convertCurrency(g.targetAmount, gCurr, state.baseCurrency)
    }
    val overallProgress = if (totalTarget > 0.0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f
    val overallPct = (overallProgress * 100f).roundToInt()
    val activeCount = state.goals.count { it.status == GoalStatus.ACTIVE }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UrpHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Savings Goals", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                            Text(
                                CurrencyManager.formatCurrency(totalSaved, state.baseCurrency, state.privacyMode),
                                style = UrpTextStyles.amountHero,
                                color = colors.primary
                            )
                            Text(
                                "of ${CurrencyManager.formatCurrency(totalTarget, state.baseCurrency, state.privacyMode)} • $overallPct% overall ($activeCount active)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                        Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    UrpProgressBar(progress = overallProgress, color = colors.primary)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val options = listOf<Pair<GoalStatus?, String>>(
                    null to "All",
                    GoalStatus.ACTIVE to "Active",
                    GoalStatus.COMPLETED to "Done",
                    GoalStatus.PAUSED to "Paused"
                )
                options.forEach { (st, label) ->
                    val selected = filterStatus == st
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
                            .clickable { filterStatus = st },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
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
                    icon = Icons.Default.Flag,
                    title = "No savings goals",
                    subtitle = "Set targets for emergencies, gadgets, travel, or milestones."
                )
            }
        } else {
            items(displayed, key = { it.id }) { goal ->
                val gCurr = goal.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
                val accent = parseHexColor(goal.color, colors.primary)
                val progress = if (goal.targetAmount > 0.0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                val pct = (progress * 100f).roundToInt()
                val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
                val statusColor = when (goal.status) {
                    GoalStatus.ACTIVE -> colors.primary
                    GoalStatus.COMPLETED -> colors.info
                    GoalStatus.PAUSED -> colors.warning
                }
                val statusBg = when (goal.status) {
                    GoalStatus.ACTIVE -> colors.primarySubtle
                    GoalStatus.COMPLETED -> colors.infoSubtle
                    GoalStatus.PAUSED -> colors.warningSubtle
                }

                UrpCard(onClick = { editing = goal }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    iconForName(goal.icon),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        goal.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusPill(goal.status.displayName, statusColor, statusBg)
                                }
                                Text(
                                    buildString {
                                        append("$pct% funded")
                                        goal.deadline?.let { append(" • Target ${DateFormatUtils.formatDate(it, state.dateFormat)}") }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (goal.status != GoalStatus.COMPLETED) {
                                Spacer(Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = { contributing = goal },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Fund", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        UrpProgressBar(progress = progress, color = accent)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${CurrencyManager.formatCurrency(goal.currentAmount, gCurr, state.privacyMode)} / ${CurrencyManager.formatCurrency(goal.targetAmount, gCurr, state.privacyMode)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                if (remaining > 0.0) {
                                    "${CurrencyManager.formatCurrency(remaining, gCurr, state.privacyMode)} left"
                                } else {
                                    "Goal reached!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (remaining > 0.0) colors.textMuted else colors.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        goal.note?.takeIf { it.isNotBlank() }?.let { note ->
                            Text(
                                note,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        GoalFormModal(
            existing = editing,
            baseCurrency = state.baseCurrency,
            dateFormat = state.dateFormat,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, targetAmount, currentAmount, currency, deadline, color, icon, status, note ->
                val cur = editing
                if (cur == null) {
                    onCreateGoal(
                        CreateGoalInput(
                            name = name,
                            targetAmount = targetAmount,
                            currentAmount = currentAmount,
                            currency = currency,
                            deadline = deadline,
                            color = color,
                            icon = icon,
                            note = note,
                            status = status
                        )
                    )
                } else {
                    onUpdateGoal(
                        cur.id,
                        UpdateGoalInput(
                            name = name,
                            targetAmount = targetAmount,
                            currentAmount = currentAmount,
                            currency = currency,
                            updateCurrency = true,
                            deadline = deadline,
                            updateDeadline = true,
                            color = color,
                            icon = icon,
                            note = note,
                            updateNote = true,
                            status = status
                        )
                    )
                }
                showAdd = false
                editing = null
            },
            onDelete = editing?.let { g ->
                {
                    deleting = g
                    editing = null
                }
            }
        )
    }

    contributing?.let { goal ->
        val gCurr = goal.currency?.takeIf { it.isNotBlank() } ?: state.baseCurrency
        var amtStr by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { contributing = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add Funds to ${goal.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                UrpAmountInputCard(
                    label = "Contribution Amount",
                    value = amtStr,
                    onValueChange = { amtStr = it },
                    currencySymbol = CurrencyManager.getCurrencySymbol(gCurr),
                    accentColor = parseHexColor(goal.color, colors.primary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { contributing = null },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    val resolved = evaluateAmountExpression(amtStr)?.toDoubleOrNull() ?: 0.0
                    Button(
                        onClick = {
                            if (resolved > 0.0) {
                                onAddContribution(goal.id, resolved)
                                contributing = null
                            }
                        },
                        enabled = resolved > 0.0,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Funds")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    deleting?.let { goal ->
        ConfirmDeleteDialog(
            title = "Delete Goal",
            message = "Delete goal \"${goal.name}\"?",
            onConfirm = {
                onDeleteGoal(goal.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalFormModal(
    existing: Goal?,
    baseCurrency: String,
    dateFormat: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        currency: String?,
        deadline: String?,
        color: String,
        icon: String,
        status: GoalStatus,
        note: String?
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val colors = LocalUrpColors.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var targetStr by remember { mutableStateOf(existing?.targetAmount?.toString() ?: "") }
    var currentStr by remember { mutableStateOf(existing?.currentAmount?.toString() ?: "0") }
    var currency by remember { mutableStateOf(existing?.currency ?: baseCurrency) }
    var deadline by remember { mutableStateOf(existing?.deadline ?: "") }
    var color by remember { mutableStateOf(existing?.color ?: GOAL_COLORS.first()) }
    var icon by remember { mutableStateOf(existing?.icon ?: GOAL_ICONS.first()) }
    var status by remember { mutableStateOf(existing?.status ?: GoalStatus.ACTIVE) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    val accent = parseHexColor(color, colors.primary)

    UrpFullScreenModal(onDismiss = onDismiss) {
        UrpModalHeader(
            title = if (existing == null) "New Goal" else "Edit Goal",
            subtitle = "Track savings towards a target",
            icon = iconForName(icon),
            iconTint = accent,
            iconBg = accent.copy(alpha = 0.16f),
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
                value = name,
                onValueChange = { name = it },
                label = { Text("Goal Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            UrpAmountInputCard(
                label = "Target Amount",
                value = targetStr,
                onValueChange = { targetStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = accent
            )

            UrpAmountInputCard(
                label = "Current Saved",
                value = currentStr,
                onValueChange = { currentStr = it },
                currencySymbol = CurrencyManager.getCurrencySymbol(currency),
                accentColor = colors.primary
            )

            DropdownSelector(
                label = "Currency",
                selectedText = currency,
                options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to "${it.code} (${it.symbol})" },
                onSelect = { currency = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UrpDatePickerField(
                    label = "Target Date (optional)",
                    isoDate = deadline,
                    dateFormat = dateFormat,
                    onDateSelected = { deadline = it },
                    modifier = Modifier.weight(1f)
                )
                if (deadline.isNotBlank()) {
                    OutlinedButton(
                        onClick = { deadline = "" },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear")
                    }
                }
            }

            if (existing != null) {
                Text("Status", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                UrpSegmentedSelector(
                    options = GoalStatus.entries.map { it to it.displayName },
                    selected = status,
                    onSelect = { status = it },
                    activeColor = accent
                )
            }

            Text("Icon", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GOAL_ICONS.forEach { ic ->
                    val selected = icon == ic
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) accent.copy(alpha = 0.16f) else colors.surfaceHover)
                            .then(
                                if (selected) Modifier.border(1.5.dp, accent, RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .clickable { icon = ic },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            iconForName(ic),
                            contentDescription = ic,
                            tint = if (selected) accent else colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text("Color", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GOAL_COLORS.forEach { hex ->
                    val swatch = parseHexColor(hex, colors.primary)
                    val isSelected = color.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .then(
                                if (isSelected) Modifier.border(2.dp, colors.textPrimary, CircleShape)
                                else Modifier
                            )
                            .clickable { color = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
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
        val resolvedTarget = evaluateAmountExpression(targetStr)?.toDoubleOrNull() ?: 0.0
        val resolvedCurrent = (evaluateAmountExpression(currentStr)?.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        UrpModalActionBar(
            saveLabel = if (existing == null) "Create Goal" else "Update Goal",
            saveEnabled = name.isNotBlank() && resolvedTarget > 0.0,
            onSave = {
                if (name.isNotBlank() && resolvedTarget > 0.0) {
                    onSave(
                        name.trim(),
                        resolvedTarget,
                        resolvedCurrent,
                        currency.takeIf { it.isNotBlank() },
                        deadline.takeIf { it.isNotBlank() },
                        color,
                        icon,
                        status,
                        note.trim().takeIf { it.isNotEmpty() }
                    )
                }
            },
            onDelete = onDelete
        )
    }
}
