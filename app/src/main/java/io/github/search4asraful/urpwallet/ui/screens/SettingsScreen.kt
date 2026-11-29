package io.github.search4asraful.urpwallet.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.SystemUpdate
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.ui.WalletUiState
import io.github.search4asraful.urpwallet.ui.components.StatusPill
import io.github.search4asraful.urpwallet.ui.components.UrpCard
import io.github.search4asraful.urpwallet.ui.components.UrpModalActionBar
import io.github.search4asraful.urpwallet.ui.components.UrpModalHeader
import io.github.search4asraful.urpwallet.ui.components.UrpPinDialer
import io.github.search4asraful.urpwallet.ui.components.UrpSegmentedSelector
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.colorsForMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: WalletUiState,
    onSetTheme: (Int) -> Unit,
    onSetCurrency: (String) -> Unit,
    onSetDateFormat: (String) -> Unit,
    onSetPin: (String) -> Unit,
    onDisablePin: (String) -> Unit,
    onSetScreenSecurity: (Boolean) -> Unit,
    onSetAutoLockOnBackground: (Boolean) -> Unit,
    onSetAutoLockDelay: (String) -> Unit,
    onExportJson: (android.content.Context, android.net.Uri) -> Unit,
    onImportJson: (android.content.Context, android.net.Uri) -> Unit,
    onExportCsv: (android.content.Context, android.net.Uri) -> Unit,
    onExportDb: (android.content.Context, android.net.Uri) -> Unit,
    onImportDb: (android.content.Context, android.net.Uri) -> Unit,
    onSaveGDrive: (String, String, Boolean, String, Int) -> Unit,
    onBackupNowGDrive: () -> Unit,
    onRefreshGDriveBackups: () -> Unit,
    onRestoreGDrive: (String) -> Unit,
    onDisconnectGDrive: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onDismissUpdateDialog: () -> Unit,
    onResetDemo: () -> Unit
) {
    val colors = LocalUrpColors.current
    val context = LocalContext.current

    var showPinDialog by remember { mutableStateOf(false) }
    var showGDriveSheet by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { onExportJson(context, it) }
    }
    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { onImportJson(context, it) }
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { onExportCsv(context, it) }
    }
    val exportDbLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        uri?.let { onExportDb(context, it) }
    }
    val importDbLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { onImportDb(context, it) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. APPEARANCE
        item {
            SettingsGroupTitle("Appearance")
            Spacer(Modifier.height(8.dp))
            UrpCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsIconBadge(Icons.Default.Palette, colors.primary, colors.primarySubtle)
                    Column {
                        Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Tap a theme to preview & apply", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                Spacer(Modifier.height(14.dp))
                val themeRows = listOf(
                    listOf(0 to "Light", 1 to "Dark Obsidian"),
                    listOf(2 to "Midnight OLED", 3 to "Emerald Forest")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    themeRows.forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { (id, label) ->
                                val preview = colorsForMode(id)
                                val selected = state.themeMode == id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(preview.background)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) colors.primary else colors.border,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSetTheme(id) }
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(preview.primary))
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(preview.accent))
                                        }
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFF1F5F9), modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                    // Mini UI surface preview bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(18.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(preview.surface)
                                            .border(1.dp, preview.border, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.55f)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(preview.textSecondary.copy(alpha = 0.6f))
                                        )
                                    }
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = preview.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. GENERAL
        item {
            SettingsGroupTitle("General")
            Spacer(Modifier.height(8.dp))
            UrpCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsIconBadge(Icons.Default.CurrencyExchange, colors.info, colors.infoSubtle)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Base Currency", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Used for net worth, budgets & reports", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                DropdownSelector(
                    label = "Currency",
                    selectedText = CurrencyManager.SUPPORTED_CURRENCIES.firstOrNull { it.code == state.baseCurrency }?.label ?: state.baseCurrency,
                    options = CurrencyManager.SUPPORTED_CURRENCIES.map { it.code to it.label },
                    onSelect = onSetCurrency
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.border)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsIconBadge(Icons.Default.CalendarToday, colors.purple, colors.surfaceSubtle)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Date Format", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Display format across ledger and bills", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                DropdownSelector(
                    label = "Format",
                    selectedText = state.dateFormat,
                    options = listOf("YYYY-MM-DD" to "YYYY-MM-DD", "DD/MM/YYYY" to "DD/MM/YYYY", "MM/DD/YYYY" to "MM/DD/YYYY"),
                    onSelect = onSetDateFormat
                )
            }
        }

        // 3. SECURITY
        item {
            SettingsGroupTitle("Security")
            Spacer(Modifier.height(8.dp))
            UrpCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsIconBadge(Icons.Default.Lock, colors.primary, colors.primarySubtle)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Master PIN Lock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            StatusPill(
                                text = if (state.pinEnabled) "Active (Argon2id)" else "Disabled",
                                textColor = if (state.pinEnabled) colors.primary else colors.textMuted,
                                backgroundColor = if (state.pinEnabled) colors.primarySubtle else colors.surfaceSubtle
                            )
                        }
                    }
                    FilledTonalButton(onClick = { showPinDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Text(if (state.pinEnabled) "Disable" else "Enable", fontWeight = FontWeight.SemiBold)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Block Screenshots & Recents", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("Prevents screenshots, screen recording & app-switcher previews", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                    Switch(
                        checked = state.screenSecurityEnabled,
                        onCheckedChange = onSetScreenSecurity
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Auto-Lock on Background", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("Locks UrpWallet immediately when you leave the app (requires PIN)", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                    Switch(
                        checked = state.autoLockOnBackground,
                        enabled = state.pinEnabled,
                        onCheckedChange = onSetAutoLockOnBackground
                    )
                }
                if (state.pinEnabled && state.autoLockOnBackground) {
                    Spacer(Modifier.height(12.dp))
                    UrpSegmentedSelector(
                        options = listOf(
                            "instant" to "Instantly",
                            "1m" to "1m",
                            "3m" to "3m",
                            "5m" to "5m"
                        ),
                        selected = state.autoLockDelay,
                        onSelect = onSetAutoLockDelay
                    )
                }
            }
        }

        // 4. CLOUD & DATA PORTABILITY
        item {
            SettingsGroupTitle("Cloud & Data")
            Spacer(Modifier.height(8.dp))
            UrpCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsIconBadge(Icons.Default.CloudUpload, colors.info, colors.infoSubtle)
                        Column {
                            Text("Google Drive Sync", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(
                                if (state.gdriveSettings.accessToken.isNotBlank()) "Connected (${state.gdriveSettings.userEmail.ifBlank { "OAuth" }})" else "Automated encrypted-ledger backups",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }
                    FilledTonalButton(onClick = { showGDriveSheet = true }, shape = RoundedCornerShape(12.dp)) {
                        Text("Setup")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.border)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsIconBadge(Icons.Default.Storage, colors.purple, colors.surfaceSubtle)
                    Column {
                        Text("Local Backups & Portability", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Compatible with urpwallet Desktop", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportJsonLauncher.launch("urpwallet_backup.json") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportDbLauncher.launch("wallet.db") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export .db")
                    }
                    OutlinedButton(
                        onClick = { importDbLauncher.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import .db")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { exportCsvLauncher.launch("urpwallet_transactions.csv") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export Transactions CSV")
                }
            }
        }

        // 5. UPDATES
        item {
            SettingsGroupTitle("Updates")
            Spacer(Modifier.height(8.dp))
            UrpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsIconBadge(Icons.Default.SystemUpdate, colors.primary, colors.primarySubtle)
                        Column {
                            Text("App Updates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(
                                state.updateResult?.message ?: "Current version v0.1.7 • GitHub Releases",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onCheckForUpdates,
                        enabled = !state.isCheckingUpdate,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (state.isCheckingUpdate) "Checking..." else "Check", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 6. DANGER ZONE
        item {
            SettingsGroupTitle("Danger Zone")
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.dangerSubtle.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsIconBadge(Icons.Default.RestartAlt, colors.danger, colors.dangerSubtle)
                        Column {
                            Text("Reset & Demo Data", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text("Wipes current ledger and loads sample data", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                        }
                    }
                    Button(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Footer
        item {
            Text(
                "UrpWallet v0.1.7 • Local-first & Private",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }

    state.updateResult?.takeIf { it.isUpdateAvailable }?.let { upd ->
        AlertDialog(
            onDismissRequest = onDismissUpdateDialog,
            containerColor = colors.surface,
            title = { Text("Update Available: v${upd.latestVersion}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("A new release of UrpWallet is available (current: v${upd.currentVersion}).", color = colors.textSecondary)
                    if (upd.releaseNotes.isNotBlank()) {
                        Text(upd.releaseNotes, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upd.downloadUrl)))
                    }
                    onDismissUpdateDialog()
                }) { Text("Download") }
            },
            dismissButton = {
                TextButton(onClick = onDismissUpdateDialog) { Text("Later") }
            }
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showPinDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                UrpModalHeader(
                    title = if (state.pinEnabled) "Disable Master PIN" else "Set Master PIN",
                    subtitle = if (state.pinEnabled) "Enter your 4-digit PIN to disable lock" else "Choose a 4-digit numeric PIN",
                    icon = Icons.Default.Lock,
                    iconTint = colors.primary,
                    iconBg = colors.primarySubtle,
                    onDismiss = { showPinDialog = false }
                )
                UrpPinDialer(
                    pin = pinInput,
                    onPinChange = { pinInput = it },
                    onPinComplete = { completed ->
                        if (state.pinEnabled) onDisablePin(completed) else onSetPin(completed)
                        showPinDialog = false
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.surface,
            title = { Text("Reset Ledger?") },
            text = { Text("This will replace all current accounts, transactions, budgets, bills, and debts with sample demo data.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemo()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showGDriveSheet) {
        GDriveConfigSheet(
            state = state,
            onDismiss = { showGDriveSheet = false },
            onSave = onSaveGDrive,
            onBackupNow = onBackupNowGDrive,
            onRefreshBackups = onRefreshGDriveBackups,
            onRestore = onRestoreGDrive,
            onDisconnect = onDisconnectGDrive
        )
    }
}

@Composable
private fun SettingsGroupTitle(text: String) {
    val colors = LocalUrpColors.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = colors.textMuted,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color, bg: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GDriveConfigSheet(
    state: WalletUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean, String, Int) -> Unit,
    onBackupNow: () -> Unit,
    onRefreshBackups: () -> Unit,
    onRestore: (String) -> Unit,
    onDisconnect: () -> Unit
) {
    val colors = LocalUrpColors.current
    val g = state.gdriveSettings
    var clientId by remember { mutableStateOf(g.clientId) }
    var clientSecret by remember { mutableStateOf(g.clientSecret) }
    var autoBackup by remember { mutableStateOf(g.autoBackup) }
    var frequency by remember { mutableStateOf(g.frequency) }
    var retention by remember { mutableStateOf(g.retentionCount.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UrpModalHeader(
                title = "Google Drive Sync",
                subtitle = "Automated ledger snapshot backups",
                icon = Icons.Default.CloudUpload,
                iconTint = colors.info,
                iconBg = colors.infoSubtle,
                onDismiss = onDismiss
            )
            OutlinedTextField(value = clientId, onValueChange = { clientId = it }, label = { Text("OAuth Client ID") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = clientSecret, onValueChange = { clientSecret = it }, label = { Text("OAuth Client Secret (optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Auto Backup (WorkManager)")
                Switch(checked = autoBackup, onCheckedChange = { autoBackup = it })
            }
            DropdownSelector(
                label = "Frequency",
                selectedText = frequency,
                options = listOf("hourly" to "Hourly", "daily" to "Daily", "weekly" to "Weekly"),
                onSelect = { frequency = it }
            )
            OutlinedTextField(
                value = retention,
                onValueChange = { retention = it },
                label = { Text("Retention Count") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(clientId, clientSecret, autoBackup, frequency, retention.toIntOrNull() ?: 10) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save Settings", fontWeight = FontWeight.SemiBold) }

            if (g.accessToken.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onBackupNow, enabled = !state.isSyncing, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Backup Now") }
                    OutlinedButton(onClick = onRefreshBackups, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("List Backups") }
                }
                state.gdriveBackups.forEach { file ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(file.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { onRestore(file.id) }) { Text("Restore") }
                    }
                }
                TextButton(onClick = onDisconnect, modifier = Modifier.fillMaxWidth()) { Text("Disconnect") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
