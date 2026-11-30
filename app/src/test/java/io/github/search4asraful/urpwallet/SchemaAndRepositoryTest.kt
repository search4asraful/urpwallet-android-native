package io.github.search4asraful.urpwallet

import androidx.test.core.app.ApplicationProvider
import io.github.search4asraful.urpwallet.data.db.WalletDbHelper
import io.github.search4asraful.urpwallet.data.model.AccountType
import io.github.search4asraful.urpwallet.data.model.BillFrequency
import io.github.search4asraful.urpwallet.data.model.CreateAccountInput
import io.github.search4asraful.urpwallet.data.model.CreateBillInput
import io.github.search4asraful.urpwallet.data.model.CreateBudgetInput
import io.github.search4asraful.urpwallet.data.model.CreateDebtInput
import io.github.search4asraful.urpwallet.data.model.CreateGoalInput
import io.github.search4asraful.urpwallet.data.model.CreateShoppingItemInput
import io.github.search4asraful.urpwallet.data.model.CreateTagInput
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.DebtStatus
import io.github.search4asraful.urpwallet.data.model.DebtType
import io.github.search4asraful.urpwallet.data.model.GoalStatus
import io.github.search4asraful.urpwallet.data.model.ShoppingPriority
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.UpdateTransactionInput
import io.github.search4asraful.urpwallet.data.repository.AccountRepository
import io.github.search4asraful.urpwallet.data.repository.BillRepository
import io.github.search4asraful.urpwallet.data.repository.BudgetRepository
import io.github.search4asraful.urpwallet.data.repository.CategoryRepository
import io.github.search4asraful.urpwallet.data.repository.DebtRepository
import io.github.search4asraful.urpwallet.data.repository.ExportImportRepository
import io.github.search4asraful.urpwallet.data.repository.GoalRepository
import io.github.search4asraful.urpwallet.data.repository.SettingsRepository
import io.github.search4asraful.urpwallet.data.repository.ShoppingRepository
import io.github.search4asraful.urpwallet.data.repository.TagRepository
import io.github.search4asraful.urpwallet.data.repository.TransactionRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SchemaAndRepositoryTest {

    private lateinit var dbHelper: WalletDbHelper
    private lateinit var accountRepo: AccountRepository
    private lateinit var categoryRepo: CategoryRepository
    private lateinit var txRepo: TransactionRepository
    private lateinit var budgetRepo: BudgetRepository
    private lateinit var billRepo: BillRepository
    private lateinit var debtRepo: DebtRepository
    private lateinit var settingsRepo: SettingsRepository
    private lateinit var tagRepo: TagRepository
    private lateinit var goalRepo: GoalRepository
    private lateinit var shoppingRepo: ShoppingRepository
    private lateinit var exportImportRepo: ExportImportRepository

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        dbHelper = WalletDbHelper(ctx, dbName = "test_wallet.db")
        accountRepo = AccountRepository(dbHelper)
        categoryRepo = CategoryRepository(dbHelper)
        txRepo = TransactionRepository(dbHelper)
        budgetRepo = BudgetRepository(dbHelper)
        billRepo = BillRepository(dbHelper, txRepo)
        debtRepo = DebtRepository(dbHelper, txRepo)
        settingsRepo = SettingsRepository(dbHelper)
        tagRepo = TagRepository(dbHelper)
        goalRepo = GoalRepository(dbHelper)
        shoppingRepo = ShoppingRepository(dbHelper)
        exportImportRepo = ExportImportRepository(
            dbHelper, accountRepo, categoryRepo, txRepo, budgetRepo, billRepo, debtRepo, settingsRepo,
            tagRepo, goalRepo, shoppingRepo
        )
    }

    @After
    fun teardown() {
        dbHelper.close()
    }

    @Test
    fun testInitialSeedAndMigrations() {
        val categories = categoryRepo.listCategories()
        assertEquals(14, categories.size)
        assertEquals("BDT", settingsRepo.getSetting("base_currency"))
        assertEquals("dark", settingsRepo.getSetting("theme"))

        val versions = dbHelper.readableDatabase.rawQuery("SELECT version FROM schema_migrations ORDER BY version", null).use { c ->
            buildList { while (c.moveToNext()) add(c.getInt(0)) }
        }
        assertEquals(listOf(1, 2, 3, 4, 5, 6), versions)
    }

    @Test
    fun testTransactionBalanceLifecycle() {
        val checking = accountRepo.createAccount(CreateAccountInput(name = "Checking", accountType = AccountType.BANK, balance = 1000.0, currency = "USD"))
        val savings = accountRepo.createAccount(CreateAccountInput(name = "Savings", accountType = AccountType.SAVINGS, balance = 500.0, currency = "USD"))

        val exp = txRepo.createTransaction(CreateTransactionInput(accountId = checking.id, categoryId = "cat_groceries", txType = TransactionType.EXPENSE, amount = 200.0, date = "2026-11-15"))
        assertEquals(800.0, accountRepo.getAccount(checking.id).balance, 0.01)

        // Update expense amount from 200 -> 150
        txRepo.updateTransaction(exp.transaction.id, UpdateTransactionInput(amount = 150.0))
        assertEquals(850.0, accountRepo.getAccount(checking.id).balance, 0.01)

        // Transfer 300 from checking to savings
        val trf = txRepo.createTransaction(CreateTransactionInput(accountId = checking.id, toAccountId = savings.id, txType = TransactionType.TRANSFER, amount = 300.0, date = "2026-11-16"))
        assertEquals(550.0, accountRepo.getAccount(checking.id).balance, 0.01)
        assertEquals(800.0, accountRepo.getAccount(savings.id).balance, 0.01)

        // Delete transfer -> balances restored
        txRepo.deleteTransaction(trf.transaction.id)
        assertEquals(850.0, accountRepo.getAccount(checking.id).balance, 0.01)
        assertEquals(500.0, accountRepo.getAccount(savings.id).balance, 0.01)
    }

    @Test
    fun testBudgetsBillsDebtsAndDesktopJsonCompatibility() {
        val acc = accountRepo.createAccount(CreateAccountInput(name = "Wallet", accountType = AccountType.CASH, balance = 1000.0, currency = "BDT"))
        txRepo.createTransaction(CreateTransactionInput(accountId = acc.id, categoryId = "cat_food_drinks", txType = TransactionType.EXPENSE, amount = 120.0, date = "2026-11-10"))

        budgetRepo.createBudget(CreateBudgetInput(name = "Dining", amount = 400.0, categoryIds = listOf("cat_food_drinks"), startDate = "2026-11-01", endDate = "2026-11-30"))
        val progress = budgetRepo.listBudgetsWithProgress("BDT")
        assertEquals(1, progress.size)
        assertEquals(120.0, progress[0].spent, 0.01)
        assertEquals(280.0, progress[0].remaining, 0.01)

        val bill = billRepo.createBill(CreateBillInput(name = "Fiber", amount = 50.0, accountId = acc.id, frequency = BillFrequency.MONTHLY, nextDate = "2026-11-01", nextTime = "08:30"))
        val recordedBillTx = billRepo.executeBillPayment(bill.id)
        assertEquals("2026-11-01", recordedBillTx.transaction.date)
        assertEquals("08:30", recordedBillTx.transaction.time)
        assertEquals("2026-12-01", billRepo.getBill(bill.id).nextDate)

        // Multi-overdue settlement records each occurrence with its respective scheduled date/time
        val dailyBill = billRepo.createBill(CreateBillInput(name = "Coffee", amount = 10.0, accountId = acc.id, frequency = BillFrequency.DAILY, nextDate = "2026-11-28", nextTime = "09:15"))
        val settledOverdue = billRepo.settleAllDueOccurrences(
            dailyBill.id,
            nowDate = java.time.LocalDate.of(2026, 11, 30),
            nowTime = java.time.LocalTime.of(10, 0)
        )
        assertEquals(3, settledOverdue.size)
        assertEquals(listOf("2026-11-28", "2026-11-29", "2026-11-30"), settledOverdue.map { it.transaction.date })
        assertTrue(settledOverdue.all { it.transaction.time == "09:15" })
        assertEquals("2026-12-01", billRepo.getBill(dailyBill.id).nextDate)

        // Notification grouping by name with date range
        val (notifTitle, notifBody) = io.github.search4asraful.urpwallet.sync.UrpNotificationHelper.formatAutoRecordedSummary(settledOverdue)
        assertTrue(notifTitle.contains("Coffee") && notifTitle.contains("3"))
        assertTrue(notifBody.contains("Coffee ×3") && notifBody.contains("28 Nov 2026 – 30 Nov 2026"))

        val debt = debtRepo.createDebt(CreateDebtInput(debtType = DebtType.DEBT_I_OWE, personName = "Alex", amount = 100.0, currency = "BDT", accountId = acc.id))
        // Borrowing 100 into acc increases balance, then repaying 100 decreases it back
        val settled = debtRepo.recordDebtPayment(debt.id, 100.0, acc.id)
        assertEquals(DebtStatus.SETTLED, settled.status)
        assertEquals(acc.id, settled.accountId)
        assertEquals("BDT", settled.currency)

        val lentDebt = debtRepo.createDebt(CreateDebtInput(debtType = DebtType.LOAN_OWED_TO_ME, personName = "Sam", amount = 40.0, currency = "BDT", accountId = acc.id))
        assertEquals(acc.id, lentDebt.accountId)
        val txsAfterLent = txRepo.listTransactions()
        assertTrue(txsAfterLent.any { it.transaction.txType == TransactionType.EXPENSE && it.transaction.payee == "Sam" && it.transaction.amount == 40.0 })
        assertTrue(txsAfterLent.any { it.transaction.txType == TransactionType.INCOME && it.transaction.payee == "Alex" && it.transaction.amount == 100.0 })

        // Verify JSON backup matches Rust tuple format [["key","value"]]
        val exportedJson = exportImportRepo.exportFullBackupJson()
        assertTrue(Regex("""\[\s*"base_currency",\s*"BDT"\s*\]""").containsMatchIn(exportedJson))

        // Clear and re-import
        dbHelper.resetAndSeedDemoData(dbHelper.writableDatabase)
        exportImportRepo.importFullBackupJson(exportedJson)
        assertEquals(1, accountRepo.listAccounts().size)
        assertEquals(2, debtRepo.listDebts().size)
    }

    @Test
    fun testTagsWarrantyGoalsAndShoppingList() {
        val acc = accountRepo.createAccount(CreateAccountInput(name = "Cash", accountType = AccountType.CASH, balance = 5000.0, currency = "BDT"))
        val t1 = tagRepo.createTag(CreateTagInput(name = "Electronics", color = "#6366F1"))
        val t2 = tagRepo.createTag(CreateTagInput(name = "Work", color = "#10B981"))

        val tx = txRepo.createTransaction(
            CreateTransactionInput(
                accountId = acc.id,
                categoryId = "cat_shopping",
                txType = TransactionType.EXPENSE,
                amount = 1500.0,
                date = "2026-11-20",
                warrantyInMonth = 24,
                tagIds = listOf(t1.id, t2.id)
            )
        )
        assertEquals(24, tx.transaction.warrantyInMonth)
        assertEquals(listOf(t1.id, t2.id), tx.transaction.tagIds)

        val counts = tagRepo.listTagsWithCounts().toMap()
        assertEquals(1L, counts[t1])
        assertEquals(1L, counts[t2])

        // Deleting a tag strips it from transactions
        tagRepo.deleteTag(t1.id)
        val afterDelete = txRepo.getTransaction(tx.transaction.id)
        assertEquals(listOf(t2.id), afterDelete.transaction.tagIds)

        // Goals lifecycle
        val goal = goalRepo.createGoal(CreateGoalInput(name = "Monitor", targetAmount = 1000.0, currentAmount = 400.0, currency = "BDT"))
        assertEquals(GoalStatus.ACTIVE, goal.status)
        val funded = goalRepo.addContribution(goal.id, 600.0)
        assertEquals(1000.0, funded.currentAmount, 0.01)
        assertEquals(GoalStatus.COMPLETED, funded.status)

        // Shopping list lifecycle
        val item1 = shoppingRepo.createItem(CreateShoppingItemInput(title = "Milk", quantity = "2 L", estimatedPrice = 180.0, priority = ShoppingPriority.HIGH))
        val item2 = shoppingRepo.createItem(CreateShoppingItemInput(title = "Bread", priority = ShoppingPriority.LOW))
        assertEquals(2, shoppingRepo.listItems().size)
        val toggled = shoppingRepo.toggleChecked(item1.id)
        assertTrue(toggled.isChecked)
        val cleared = shoppingRepo.clearChecked()
        assertEquals(1, cleared)
        assertEquals(listOf(item2.id), shoppingRepo.listItems().map { it.id })
    }
}
