package io.github.search4asraful.urpwallet

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.ui.MainViewModel
import io.github.search4asraful.urpwallet.ui.components.PinLockOverlay
import io.github.search4asraful.urpwallet.ui.screens.AccountsScreen
import io.github.search4asraful.urpwallet.ui.screens.BillsScreen
import io.github.search4asraful.urpwallet.ui.screens.BudgetsScreen
import io.github.search4asraful.urpwallet.ui.screens.CategoriesScreen
import io.github.search4asraful.urpwallet.ui.screens.DashboardScreen
import io.github.search4asraful.urpwallet.ui.screens.DebtsScreen
import io.github.search4asraful.urpwallet.ui.screens.ReportsScreen
import io.github.search4asraful.urpwallet.ui.screens.SettingsScreen
import io.github.search4asraful.urpwallet.ui.screens.TransactionFormModal
import io.github.search4asraful.urpwallet.ui.screens.TransactionsScreen
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpWalletTheme

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalUrpColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    // 0:Dash, 1:Tx, 2:Budgets, 3:Bills, 4:Accounts, 5:Debts, 6:Reports, 7:Settings, 8:Categories
    var activeTab by remember { mutableIntStateOf(0) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showQuickAddTx by remember { mutableStateOf(false) }
    var quickAddInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }

    LaunchedEffect(state.toast) {
        state.toast?.let { t ->
            snackbarHostState.showSnackbar(t.message)
            viewModel.dismissToast()
        }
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
        else -> "Categories"
    }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = colors.primary,
        selectedTextColor = colors.primary,
        indicatorColor = colors.primarySubtle,
        unselectedIconColor = colors.textMuted,
        unselectedTextColor = colors.textMuted
    )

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
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (activeTab == 0) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "UrpWallet Logo",
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Text(
                                tabTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }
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
        floatingActionButton = {
            if (activeTab == 0 || activeTab == 1) {
                FloatingActionButton(
                    onClick = {
                        quickAddInitialType = TransactionType.EXPENSE
                        showQuickAddTx = true
                    },
                    containerColor = colors.primary,
                    contentColor = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        colors = navItemColors,
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        colors = navItemColors,
                        icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                        label = { Text("Ledger") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        colors = navItemColors,
                        icon = { Icon(Icons.Default.TrackChanges, contentDescription = null) },
                        label = { Text("Budgets") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 6,
                        onClick = { activeTab = 6 },
                        colors = navItemColors,
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text("Reports") }
                    )
                    NavigationBarItem(
                        selected = activeTab in listOf(3, 4, 5, 7, 8),
                        onClick = { showMoreSheet = true },
                        colors = navItemColors,
                        icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
                        label = { Text("More") }
                    )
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
                    onNavigateToTransactions = { activeTab = 1 },
                    onNavigateToBills = { activeTab = 3 },
                    onNavigateToBudgets = { activeTab = 2 },
                    onPayBill = viewModel::payBillNow,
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
                    onPayBill = viewModel::payBillNow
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
                    onBackupNowGDrive = viewModel::triggerGDriveBackupNow,
                    onRefreshGDriveBackups = viewModel::refreshGDriveBackups,
                    onRestoreGDrive = viewModel::restoreGDriveBackup,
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
            }
        }
    }

    if (showQuickAddTx && activeTab == 0) {
        val knownPayees = remember(state.transactions) {
            state.transactions.mapNotNull { it.transaction.payee?.trim()?.takeIf { p -> p.isNotEmpty() } }
                .distinct()
                .sorted()
        }
        TransactionFormModal(
            existing = null,
            initialType = quickAddInitialType,
            accounts = state.accounts.filter { !it.isArchived },
            categories = state.categories,
            knownPayees = knownPayees,
            dateFormat = state.dateFormat,
            onDismiss = { showQuickAddTx = false },
            onSave = { accountId, toAccountId, categoryId, txType, amount, date, time, payee, note, paymentType, status ->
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
                        status = status
                    )
                )
                showQuickAddTx = false
            }
        )
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
                Text(
                    "More",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                Surface(onClick = { activeTab = 4; showMoreSheet = false }, color = Color.Transparent) {
                    ListItem(
                        headlineContent = { Text("Accounts & Balances", fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("Manage bank, cash, savings & credit accounts") },
                        leadingContent = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = colors.primary) }
                    )
                }
                Surface(onClick = { activeTab = 3; showMoreSheet = false }, color = Color.Transparent) {
                    ListItem(
                        headlineContent = { Text("Bills & Subscriptions", fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("Recurring payments & due reminders") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = colors.info) }
                    )
                }
                Surface(onClick = { activeTab = 5; showMoreSheet = false }, color = Color.Transparent) {
                    ListItem(
                        headlineContent = { Text("Debts & Loans", fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("Track money owed & repayments") },
                        leadingContent = { Icon(Icons.Default.Handshake, contentDescription = null, tint = colors.warning) }
                    )
                }
                Surface(onClick = { activeTab = 8; showMoreSheet = false }, color = Color.Transparent) {
                    ListItem(
                        headlineContent = { Text("Categories", fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("Create, edit & customize income/expense categories") },
                        leadingContent = { Icon(Icons.Default.Category, contentDescription = null, tint = colors.accent) }
                    )
                }
                Surface(onClick = { activeTab = 7; showMoreSheet = false }, color = Color.Transparent) {
                    ListItem(
                        headlineContent = { Text("Settings, Themes & Backup", fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("PIN lock, Google Drive sync, JSON/CSV/.db") },
                        leadingContent = { Icon(Icons.Default.Settings, contentDescription = null, tint = colors.purple) }
                    )
                }
            }
        }
    }
}
