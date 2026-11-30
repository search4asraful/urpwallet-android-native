package io.github.search4asraful.urpwallet.data.repository

import android.content.ContentValues
import io.github.search4asraful.urpwallet.data.db.WalletDbHelper
import io.github.search4asraful.urpwallet.data.model.FullBackupData
import io.github.search4asraful.urpwallet.data.model.Transaction
import io.github.search4asraful.urpwallet.data.model.TransactionFilter
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

class ExportImportRepository(
    private val dbHelper: WalletDbHelper,
    private val accountRepo: AccountRepository,
    private val categoryRepo: CategoryRepository,
    private val transactionRepo: TransactionRepository,
    private val budgetRepo: BudgetRepository,
    private val billRepo: BillRepository,
    private val debtRepo: DebtRepository,
    private val settingsRepo: SettingsRepository,
    private val tagRepo: TagRepository = TagRepository(dbHelper),
    private val goalRepo: GoalRepository = GoalRepository(dbHelper),
    private val shoppingRepo: ShoppingRepository = ShoppingRepository(dbHelper)
) {
    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        allowTrailingComma = true
    }

    fun exportFullBackup(): FullBackupData {
        val db = dbHelper.readableDatabase
        val accounts = accountRepo.listAccounts(includeArchived = true)
        val categories = categoryRepo.listCategories(null)
        val tags = tagRepo.listTags(null)

        val transactions = db.rawQuery(
            """
            SELECT id, account_id, to_account_id, category_id, type, amount, currency,
                   date, time, payee, note, status, payment_type, warranty_in_month, tag_ids, created_at
            FROM transactions ORDER BY date DESC, time DESC, created_at DESC
            """.trimIndent(),
            null
        ).use { c ->
            buildList<Transaction> {
                while (c.moveToNext()) add(transactionRepo.mapTransaction(c))
            }
        }

        val budgets = budgetRepo.listBudgets()
        val bills = billRepo.listBills(activeOnly = false).map { it.bill }
        val debts = debtRepo.listDebts(activeOnly = false)
        val goals = goalRepo.listGoals(null)
        val shoppingList = shoppingRepo.listItems()
        val settings = settingsRepo.getAllSettings()

        return FullBackupData(
            exportedAt = Instant.now().toString(),
            accounts = accounts,
            categories = categories,
            transactions = transactions,
            tags = tags,
            budgets = budgets,
            billsSubscriptions = bills,
            debts = debts,
            goals = goals,
            shoppingList = shoppingList,
            settings = settings
        )
    }

    fun exportFullBackupJson(): String = json.encodeToString(exportFullBackup())

    fun importFullBackupJson(rawJson: String) {
        val backup = json.decodeFromString<FullBackupData>(rawJson)
        importFullBackup(backup)
    }

    fun importFullBackup(backup: FullBackupData) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM transactions")
            db.execSQL("DELETE FROM tags")
            db.execSQL("DELETE FROM budgets")
            db.execSQL("DELETE FROM bills_subscriptions")
            db.execSQL("DELETE FROM debts")
            db.execSQL("DELETE FROM goals")
            db.execSQL("DELETE FROM shopping_items")
            db.execSQL("DELETE FROM accounts")
            db.execSQL("DELETE FROM categories")

            backup.categories.forEach { c ->
                val cv = ContentValues().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("type", c.categoryType.dbValue)
                    put("icon", c.icon)
                    put("color", c.color)
                    put("parent_id", c.parentId)
                    put("created_at", c.createdAt)
                }
                db.insertOrThrow("categories", null, cv)
            }

            backup.accounts.forEach { a ->
                val cv = ContentValues().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("type", a.accountType.dbValue)
                    put("currency", a.currency)
                    put("balance", a.balance)
                    put("color", a.color)
                    put("icon", a.icon)
                    put("is_archived", if (a.isArchived) 1 else 0)
                    put("created_at", a.createdAt)
                    put("updated_at", a.updatedAt)
                }
                db.insertOrThrow("accounts", null, cv)
            }

            backup.transactions.forEach { t ->
                val cv = ContentValues().apply {
                    put("id", t.id)
                    put("account_id", t.accountId)
                    put("to_account_id", t.toAccountId)
                    put("category_id", t.categoryId)
                    put("type", t.txType.dbValue)
                    put("amount", t.amount)
                    put("currency", t.currency)
                    put("date", t.date)
                    put("time", t.time)
                    put("payee", t.payee)
                    put("note", t.note)
                    put("status", t.status.dbValue)
                    put("payment_type", t.paymentType.dbValue)
                    put("warranty_in_month", t.warrantyInMonth.coerceAtLeast(0))
                    put("tag_ids", Json.encodeToString(t.tagIds))
                    put("created_at", t.createdAt)
                }
                db.insertOrThrow("transactions", null, cv)
            }

            backup.tags.forEach { tag ->
                val cv = ContentValues().apply {
                    put("id", tag.id)
                    put("name", tag.name)
                    put("color", tag.color)
                    put("note", tag.note)
                    put("status", tag.status.dbValue)
                    put("created_at", tag.createdAt)
                }
                db.insertOrThrow("tags", null, cv)
            }

            backup.budgets.forEach { b ->
                val cv = ContentValues().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("amount", b.amount)
                    put("currency", b.currency)
                    put("period", b.period.dbValue)
                    put("category_id", b.categoryId)
                    put("category_ids", Json.encodeToString(b.categoryIds))
                    put("start_date", b.startDate)
                    put("end_date", b.endDate)
                    put("created_at", b.createdAt)
                }
                db.insertOrThrow("budgets", null, cv)
            }

            backup.billsSubscriptions.forEach { b ->
                val cv = ContentValues().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("amount", b.amount)
                    put("currency", b.currency)
                    put("type", b.billType.dbValue)
                    put("account_id", b.accountId)
                    put("category_id", b.categoryId)
                    put("payee", b.payee)
                    put("frequency", b.frequency.dbValue)
                    put("next_date", b.nextDate)
                    put("next_time", b.nextTime)
                    put("auto_record", if (b.autoRecord) 1 else 0)
                    put("is_active", if (b.isActive) 1 else 0)
                    put("created_at", b.createdAt)
                }
                db.insertOrThrow("bills_subscriptions", null, cv)
            }

            backup.debts.forEach { d ->
                val cv = ContentValues().apply {
                    put("id", d.id)
                    put("type", d.debtType.dbValue)
                    put("person_name", d.personName)
                    put("amount", d.amount)
                    put("currency", d.currency)
                    put("account_id", d.accountId)
                    put("settled_amount", d.settledAmount)
                    put("due_date", d.dueDate)
                    put("notes", d.notes)
                    put("status", d.status.dbValue)
                    put("created_at", d.createdAt)
                }
                db.insertOrThrow("debts", null, cv)
            }

            backup.goals.forEach { g ->
                val cv = ContentValues().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("target_amount", g.targetAmount)
                    put("current_amount", g.currentAmount)
                    put("currency", g.currency)
                    put("deadline", g.deadline)
                    put("color", g.color)
                    put("icon", g.icon)
                    put("note", g.note)
                    put("status", g.status.dbValue)
                    put("created_at", g.createdAt)
                    put("updated_at", g.updatedAt)
                }
                db.insertOrThrow("goals", null, cv)
            }

            backup.shoppingList.forEach { s ->
                val cv = ContentValues().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("quantity", s.quantity)
                    if (s.estimatedPrice != null) put("estimated_price", s.estimatedPrice) else putNull("estimated_price")
                    put("currency", s.currency)
                    put("category", s.category)
                    put("note", s.note)
                    put("is_checked", if (s.isChecked) 1 else 0)
                    put("priority", s.priority.dbValue)
                    put("created_at", s.createdAt)
                    put("updated_at", s.updatedAt)
                }
                db.insertOrThrow("shopping_items", null, cv)
            }

            backup.settings.forEach { (k, v) ->
                val cv = ContentValues().apply {
                    put("key", k)
                    put("value", v)
                }
                db.insertWithOnConflict("settings", null, cv, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun exportTransactionsCsv(): String {
        val transactions = transactionRepo.listTransactions(TransactionFilter(limit = 1_000_000))
        val sb = StringBuilder()
        sb.appendLine("id,date,time,type,amount,currency,account,to_account,category,payee,note,payment_type,status")
        for (item in transactions) {
            val tx = item.transaction
            val fields = listOf(
                tx.id,
                tx.date,
                tx.time ?: "",
                tx.txType.dbValue,
                tx.amount.toString(),
                tx.currency,
                item.accountName ?: tx.accountId,
                item.toAccountName ?: "",
                item.categoryName ?: "",
                tx.payee ?: "",
                tx.note ?: "",
                tx.paymentType.dbValue,
                tx.status.dbValue
            )
            sb.appendLine(fields.joinToString(",") { escapeCsv(it) })
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
