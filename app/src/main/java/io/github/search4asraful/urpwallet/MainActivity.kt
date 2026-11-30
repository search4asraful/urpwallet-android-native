package io.github.search4asraful.urpwallet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.TransactionWithDetails
import io.github.search4asraful.urpwallet.data.model.UpdateTransactionInput
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.ui.MainViewModel
import io.github.search4asraful.urpwallet.ui.components.ConfirmDeleteDialog
import io.github.search4asraful.urpwallet.ui.components.PinLockOverlay
import io.github.search4asraful.urpwallet.ui.components.UrpModalHost
import io.github.search4asraful.urpwallet.ui.screens.AccountsScreen
import io.github.search4asraful.urpwallet.ui.screens.BillsScreen
import io.github.search4asraful.urpwallet.ui.screens.BudgetsScreen
import io.github.search4asraful.urpwallet.ui.screens.CategoriesScreen
import io.github.search4asraful.urpwallet.ui.screens.DashboardScreen
import io.github.search4asraful.urpwallet.ui.screens.DebtsScreen
import io.github.search4asraful.urpwallet.ui.screens.GoalsScreen
import io.github.search4asraful.urpwallet.ui.screens.ReportsScreen
import io.github.search4asraful.urpwallet.ui.screens.SettingsScreen
import io.github.search4asraful.urpwallet.ui.screens.ShoppingListScreen
import io.github.search4asraful.urpwallet.ui.screens.TagsScreen
import io.github.search4asraful.urpwallet.ui.screens.TransactionFormModal
import io.github.search4asraful.urpwallet.ui.screens.TransactionsScreen
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpWalletTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsState()
            LaunchedEffect(state.screenSecurityEnabled) {
                if (state.screenSecurityEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            UrpWalletTheme(themeMode = state.themeMode) {
                if (state.isLocked) {
                    val canBiometric = remember {
                        BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                            BiometricManager.BIOMETRIC_SUCCESS
                    }
                    PinLockOverlay(
                        pinError = state.pinError,
                        lockoutRemainingSec = state.pinLockoutRemainingSec,
                        onUnlock = viewModel::unlockWithPin,
                        onBiometricClick = if (canBiometric) {
                            { showBiometricPrompt() }
                        } else null
                    )
                } else {
                    MainAppShell(viewModel = viewModel)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            viewModel.onAppBackgrounded()
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    viewModel.unlockWithBiometric()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock UrpWallet")
            .setSubtitle("Authenticate using your biometric credential")
            .setNegativeButtonText("Use PIN")
            .build()
        prompt.authenticate(info)
    }
}

private data class DrawerNavItem(
    val id: Int,
    val label: String,
    val icon: ImageVector,
    val iconColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalUrpColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // 0:Dash, 1:Tx, 2:Budgets, 3:Bills, 4:Accounts, 5:Debts, 6:Reports, 7:Settings, 8:Categories
    var activeTab by remember { mutableIntStateOf(0) }
    var showQuickAddTx by remember { mutableStateOf(false) }
    var quickAddInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingDashboardTx by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var deletingDashboardTx by remember { mutableStateOf<TransactionWithDetails?>(null) }

    LaunchedEffect(state.toast) {
        state.toast?.let { t ->
            snackbarHostState.showSnackbar(t.message)
            viewModel.dismissToast()
        }
    }

    val navItems = remember {
        listOf(
            DrawerNavItem(0, "Home", Icons.Default.Dashboard, Color(0xFF10B981)),
            DrawerNavItem(1, "Ledger", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF3B82F6)),
            DrawerNavItem(4, "Accounts", Icons.Default.AccountBalanceWallet, Color(0xFF06B6D4)),
            DrawerNavItem(2, "Budgets", Icons.Default.TrackChanges, Color(0xFFF59E0B)),
            DrawerNavItem(3, "Bills & Subscriptions", Icons.Default.EventRepeat, Color(0xFF8B5CF6)),
            DrawerNavItem(5, "Debts & Loans", Icons.Default.Handshake, Color(0xFFEC4899)),
            DrawerNavItem(10, "Goals", Icons.Default.Flag, Color(0xFF14B8A6)),
            DrawerNavItem(11, "Shopping List", Icons.Default.ShoppingCart, Color(0xFFF97316)),
            DrawerNavItem(6, "Reports", Icons.Default.BarChart, Color(0xFF6366F1)),
            DrawerNavItem(8, "Categories", Icons.Default.Category, Color(0xFFF43F5E)),
            DrawerNavItem(9, "Tags", Icons.AutoMirrored.Filled.Label, Color(0xFF22C55E)),
            DrawerNavItem(7, "Settings", Icons.Default.Settings, Color(0xFF64748B))
        )
    }

    val tabTitle = when (activeTab) {
        0 -> "UrpWallet"
        1 -> "Transactions"
        2 -> "Budgets"
        3 -> "Bills & Subscriptions"
        4 -> "Accounts"
        5 -> "Debts & Loans"
        6 -> "Reports"
        7 -> "Settings"
        8 -> "Categories"
        9 -> "Tags"
        10 -> "Goals"
        11 -> "Shopping List"
        else -> "UrpWallet"
    }

    UrpModalHost {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            val uriHandler = LocalUriHandler.current
            ModalDrawerSheet(
                drawerContainerColor = colors.surface,
                drawerContentColor = colors.textPrimary,
                modifier = Modifier.width(276.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "UrpWallet",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("UrpWallet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text("Local-first Finance Tracker", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = colors.border)
                        navItems.forEach { item ->
                            val selected = activeTab == item.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) item.iconColor.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable {
                                        activeTab = item.id
                                        scope.launch { drawerState.close() }
                                    }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(item.iconColor.copy(alpha = if (selected) 0.22f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconColor,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.textPrimary else colors.textSecondary
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = colors.border)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Created by Asraful",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                        Text(
                            text = "github.com/search4asraful",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable {
                                runCatching { uriHandler.openUri("https://github.com/search4asraful") }
                            }
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = colors.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = colors.surfaceHover,
                        contentColor = colors.textPrimary
                    )
                }
            },
            topBar = {
                Column {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Open menu", tint = colors.textPrimary)
                            }
                        },
                        title = {
                            Text(
                                tabTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface),
                        actions = {
                            IconButton(onClick = viewModel::togglePrivacyMode) {
                                Icon(
                                    imageVector = if (state.privacyMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle privacy mode",
                                    tint = if (state.privacyMode) colors.primary else colors.textSecondary
                                )
                            }
                            if (state.pinEnabled) {
                                IconButton(onClick = viewModel::lockApp) {
                                    Icon(Icons.Default.Lock, contentDescription = "Lock app", tint = colors.textSecondary)
                                }
                            }
                        }
                    )
                    HorizontalDivider(thickness = 1.dp, color = colors.border)
                }
            },
            floatingActionButtonPosition = FabPosition.Center,
            floatingActionButton = {
                if (activeTab == 0 || activeTab == 1) {
                    FloatingActionButton(
                        onClick = {
                            quickAddInitialType = TransactionType.EXPENSE
                            showQuickAddTx = true
                        },
                        containerColor = colors.primary,
                        contentColor = Color(0xFFF1F5F9),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                when (activeTab) {
                    0 -> DashboardScreen(
                        state = state,
                        onQuickAddTransaction = { type ->
                            quickAddInitialType = type
                            showQuickAddTx = true
                        },
                        onEditTransaction = { item -> editingDashboardTx = item },
                        onNavigateToTransactions = { activeTab = 1 },
                        onNavigateToBills = { activeTab = 3 },
                        onNavigateToBudgets = { activeTab = 2 },
                        onPayBill = viewModel::payBillNow,
                        onSettleOverdue = viewModel::settleBillOverdue,
                        onSeedDemo = viewModel::resetAndSeedDemoData
                    )
                    1 -> TransactionsScreen(
                        state = state,
                        onFilterChange = viewModel::updateTxFilter,
                        onCreateTransaction = viewModel::createTransaction,
                        onUpdateTransaction = viewModel::updateTransaction,
                        onDeleteTransaction = viewModel::deleteTransaction,
                        onDeleteBulk = viewModel::deleteTransactionsBulk,
                        showAddSheet = showQuickAddTx,
                        initialTxType = quickAddInitialType,
                        onDismissAddSheet = { showQuickAddTx = false }
                    )
                    2 -> BudgetsScreen(
                        state = state,
                        onCreateBudget = viewModel::createBudget,
                        onUpdateBudget = viewModel::updateBudget,
                        onDeleteBudget = viewModel::deleteBudget
                    )
                    3 -> BillsScreen(
                        state = state,
                        onCreateBill = viewModel::createBill,
                        onUpdateBill = viewModel::updateBill,
                        onDeleteBill = viewModel::deleteBill,
                        onPayBill = viewModel::payBillNow,
                        onSettleOverdue = viewModel::settleBillOverdue
                    )
                    4 -> AccountsScreen(
                        state = state,
                        onCreateAccount = viewModel::createAccount,
                        onUpdateAccount = viewModel::updateAccount,
                        onDeleteAccount = viewModel::deleteAccount
                    )
                    5 -> DebtsScreen(
                        state = state,
                        onCreateDebt = viewModel::createDebt,
                        onUpdateDebt = viewModel::updateDebt,
                        onDeleteDebt = viewModel::deleteDebt,
                        onRecordPayment = viewModel::recordDebtPayment
                    )
                    6 -> ReportsScreen(
                        state = state,
                        onMonthChange = viewModel::setReportMonth
                    )
                    7 -> SettingsScreen(
                        state = state,
                        onSetTheme = viewModel::setThemeMode,
                        onSetCurrency = viewModel::setBaseCurrency,
                        onSetDateFormat = viewModel::setDateFormat,
                        onSetPin = viewModel::setMasterPin,
                        onDisablePin = viewModel::disableMasterPin,
                        onSetScreenSecurity = viewModel::setScreenSecurity,
                        onSetAutoLockOnBackground = viewModel::setAutoLockOnBackground,
                        onSetAutoLockDelay = viewModel::setAutoLockDelay,
                        onExportJson = viewModel::exportJsonToUri,
                        onImportJson = viewModel::importJsonFromUri,
                        onExportCsv = viewModel::exportCsvToUri,
                        onExportDb = viewModel::exportDbToUri,
                        onImportDb = viewModel::importDbFromUri,
                        onSaveGDrive = viewModel::saveGDriveConfig,
                        onCompleteGDriveOAuth = viewModel::completeGDriveOAuth,
                        onBackupNowGDrive = viewModel::triggerGDriveBackupNow,
                        onRefreshGDriveBackups = viewModel::refreshGDriveBackups,
                        onRestoreGDrive = viewModel::restoreGDriveBackup,
                        onDeleteGDrive = viewModel::deleteGDriveBackup,
                        onDisconnectGDrive = viewModel::disconnectGDrive,
                        onCheckForUpdates = viewModel::checkForUpdates,
                        onDismissUpdateDialog = viewModel::dismissUpdateDialog,
                        onResetDemo = viewModel::resetAndSeedDemoData
                    )
                    8 -> CategoriesScreen(
                        state = state,
                        onCreateCategory = viewModel::createCategory,
                        onUpdateCategory = viewModel::updateCategory,
                        onDeleteCategory = viewModel::deleteCategory
                    )
                    9 -> TagsScreen(
                        state = state,
                        onCreateTag = viewModel::createTag,
                        onUpdateTag = viewModel::updateTag,
                        onDeleteTag = viewModel::deleteTag
                    )
                    10 -> GoalsScreen(
                        state = state,
                        onCreateGoal = viewModel::createGoal,
                        onUpdateGoal = viewModel::updateGoal,
                        onAddContribution = viewModel::addGoalContribution,
                        onDeleteGoal = viewModel::deleteGoal
                    )
                    11 -> ShoppingListScreen(
                        state = state,
                        onCreateItem = viewModel::createShoppingItem,
                        onUpdateItem = viewModel::updateShoppingItem,
                        onToggleChecked = viewModel::toggleShoppingItem,
                        onDeleteItem = viewModel::deleteShoppingItem,
                        onClearChecked = viewModel::clearCheckedShoppingItems
                    )
                }
            }
        }
    }

    if (activeTab == 0 && (showQuickAddTx || editingDashboardTx != null)) {
        val knownPayees = remember(state.transactions) {
            state.transactions.mapNotNull { it.transaction.payee?.trim()?.takeIf { p -> p.isNotEmpty() } }
                .distinct()
                .sorted()
        }
        TransactionFormModal(
            existing = editingDashboardTx,
            initialType = quickAddInitialType,
            accounts = state.accounts.filter { !it.isArchived },
            categories = state.categories,
            tags = state.tags,
            knownPayees = knownPayees,
            dateFormat = state.dateFormat,
            onDismiss = {
                showQuickAddTx = false
                editingDashboardTx = null
            },
            onSave = { accountId, toAccountId, categoryId, txType, amount, date, time, payee, note, paymentType, status, warrantyInMonth, tagIds ->
                val cur = editingDashboardTx
                if (cur == null) {
                    viewModel.createTransaction(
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
                    viewModel.updateTransaction(
                        cur.transaction.id,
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
                showQuickAddTx = false
                editingDashboardTx = null
            },
            onDelete = editingDashboardTx?.let { item ->
                {
                    deletingDashboardTx = item
                    editingDashboardTx = null
                }
            }
        )
    }

    deletingDashboardTx?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete Transaction",
            message = "Delete this ${item.transaction.txType.displayName.lowercase()} of ${CurrencyManager.formatCurrency(item.transaction.amount, item.transaction.currency, false)}?",
            onConfirm = {
                viewModel.deleteTransaction(item.transaction.id)
                deletingDashboardTx = null
            },
            onDismiss = { deletingDashboardTx = null }
        )
    }
    }
}
