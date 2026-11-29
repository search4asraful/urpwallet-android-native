package io.github.search4asraful.urpwallet.data.repository

import android.content.ContentValues
import android.database.Cursor
import io.github.search4asraful.urpwallet.data.db.WalletDbHelper
import io.github.search4asraful.urpwallet.data.model.BillFrequency
import io.github.search4asraful.urpwallet.data.model.BillSubscription
import io.github.search4asraful.urpwallet.data.model.BillWithDetails
import io.github.search4asraful.urpwallet.data.model.CreateBillInput
import io.github.search4asraful.urpwallet.data.model.CreateTransactionInput
import io.github.search4asraful.urpwallet.data.model.TransactionType
import io.github.search4asraful.urpwallet.data.model.TransactionWithDetails
import io.github.search4asraful.urpwallet.data.model.UpdateBillInput
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

class BillRepository(
    private val dbHelper: WalletDbHelper,
    private val transactionRepository: TransactionRepository
) {

    fun mapBill(c: Cursor): BillSubscription {
        val catIdx = c.getColumnIndexOrThrow("category_id")
        val payeeIdx = c.getColumnIndexOrThrow("payee")
        return BillSubscription(
            id = c.getString(c.getColumnIndexOrThrow("id")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            amount = c.getDouble(c.getColumnIndexOrThrow("amount")),
            billType = TransactionType.fromDb(c.getString(c.getColumnIndexOrThrow("type"))),
            accountId = c.getString(c.getColumnIndexOrThrow("account_id")),
            categoryId = if (c.isNull(catIdx)) null else c.getString(catIdx),
            payee = if (c.isNull(payeeIdx)) null else c.getString(payeeIdx),
            frequency = BillFrequency.fromDb(c.getString(c.getColumnIndexOrThrow("frequency"))),
            nextDate = c.getString(c.getColumnIndexOrThrow("next_date")),
            autoRecord = c.getInt(c.getColumnIndexOrThrow("auto_record")) != 0,
            isActive = c.getInt(c.getColumnIndexOrThrow("is_active")) != 0,
            createdAt = c.getString(c.getColumnIndexOrThrow("created_at"))
        )
    }

    fun createBill(input: CreateBillInput): BillSubscription {
        require(input.name.isNotBlank()) { "Bill name cannot be empty" }
        require(input.amount > 0.0) { "Bill amount must be greater than zero" }
        val db = dbHelper.writableDatabase
        val id = input.id ?: "plan_${UUID.randomUUID().toString().take(8)}"
        val now = Instant.now().toString()
        val cv = ContentValues().apply {
            put("id", id)
            put("name", input.name.trim())
            put("amount", input.amount)
            put("type", input.billType.dbValue)
            put("account_id", input.accountId)
            put("category_id", input.categoryId)
            put("payee", input.payee)
            put("frequency", input.frequency.dbValue)
            put("next_date", input.nextDate)
            put("auto_record", if (input.autoRecord) 1 else 0)
            put("is_active", if (input.isActive) 1 else 0)
            put("created_at", now)
        }
        db.insertOrThrow("bills_subscriptions", null, cv)
        return getBill(id)
    }

    fun getBill(id: String): BillSubscription {
        val db = dbHelper.readableDatabase
        return db.rawQuery(
            """
            SELECT id, name, amount, type, account_id, category_id, payee, frequency, next_date, auto_record, is_active, created_at
            FROM bills_subscriptions WHERE id = ?
            """.trimIndent(),
            arrayOf(id)
        ).use { c ->
            if (!c.moveToFirst()) throw NoSuchElementException("Bill not found: $id")
            mapBill(c)
        }
    }

    fun listBills(activeOnly: Boolean = false): List<BillWithDetails> {
        val db = dbHelper.readableDatabase
        val where = if (activeOnly) "WHERE b.is_active = 1" else ""
        val sql = """
            SELECT b.id, b.name, b.amount, b.type, b.account_id, b.category_id, b.payee,
                   b.frequency, b.next_date, b.auto_record, b.is_active, b.created_at,
                   a.name AS account_name,
                   c.name AS category_name, c.color AS category_color, c.icon AS category_icon
            FROM bills_subscriptions b
            LEFT JOIN accounts a ON b.account_id = a.id
            LEFT JOIN categories c ON b.category_id = c.id
            $where
            ORDER BY b.is_active DESC, b.next_date ASC
        """.trimIndent()
        return db.rawQuery(sql, null).use { c ->
            fun optStr(col: String): String? {
                val idx = c.getColumnIndex(col)
                return if (idx < 0 || c.isNull(idx)) null else c.getString(idx)
            }
            buildList {
                while (c.moveToNext()) {
                    add(
                        BillWithDetails(
                            bill = mapBill(c),
                            accountName = optStr("account_name"),
                            categoryName = optStr("category_name"),
                            categoryColor = optStr("category_color"),
                            categoryIcon = optStr("category_icon")
                        )
                    )
                }
            }
        }
    }

    fun updateBill(id: String, input: UpdateBillInput): BillSubscription {
        val current = getBill(id)
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", input.name?.trim() ?: current.name)
            put("amount", input.amount ?: current.amount)
            put("type", (input.billType ?: current.billType).dbValue)
            put("account_id", input.accountId ?: current.accountId)
            put("category_id", if (input.updateCategoryId) input.categoryId else current.categoryId)
            put("payee", if (input.updatePayee) input.payee else current.payee)
            put("frequency", (input.frequency ?: current.frequency).dbValue)
            put("next_date", input.nextDate ?: current.nextDate)
            put("auto_record", if (input.autoRecord ?: current.autoRecord) 1 else 0)
            put("is_active", if (input.isActive ?: current.isActive) 1 else 0)
        }
        db.update("bills_subscriptions", cv, "id = ?", arrayOf(id))
        return getBill(id)
    }

    fun deleteBill(id: String) {
        val db = dbHelper.writableDatabase
        val rows = db.delete("bills_subscriptions", "id = ?", arrayOf(id))
        if (rows == 0) throw NoSuchElementException("Bill not found: $id")
    }

    fun calculateNextDate(currentDateStr: String, freq: BillFrequency): String {
        val parsed = runCatching { LocalDate.parse(currentDateStr, DateTimeFormatter.ISO_LOCAL_DATE) }
            .getOrElse { LocalDate.now(ZoneOffset.UTC) }
        val next = when (freq) {
            BillFrequency.DAILY -> parsed.plusDays(1)
            BillFrequency.WEEKLY -> parsed.plusWeeks(1)
            BillFrequency.MONTHLY -> parsed.plusMonths(1)
            BillFrequency.YEARLY -> parsed.plusYears(1)
        }
        return next.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun executeBillPayment(id: String): TransactionWithDetails {
        val db = dbHelper.writableDatabase
        lateinit var tx: TransactionWithDetails
        db.beginTransaction()
        try {
            val bill = getBill(id)
            val today = LocalDate.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val currentTime = LocalTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("HH:mm"))
            val payeeName = bill.payee ?: bill.name
            val note = "Recurring: ${bill.name}"

            tx = transactionRepository.createTransaction(
                CreateTransactionInput(
                    accountId = bill.accountId,
                    categoryId = bill.categoryId,
                    txType = bill.billType,
                    amount = bill.amount,
                    date = today,
                    time = currentTime,
                    payee = payeeName,
                    note = note
                )
            )

            val nextDateStr = calculateNextDate(bill.nextDate, bill.frequency)
            db.execSQL(
                "UPDATE bills_subscriptions SET next_date = ? WHERE id = ?",
                arrayOf(nextDateStr, id)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return tx
    }

    /** Records all active auto-record bills whose nextDate is on or before today (local date). */
    fun processDueAutoBillsDetailed(): List<TransactionWithDetails> {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dueBills = listBills(activeOnly = true)
            .filter { it.bill.autoRecord && it.bill.nextDate <= today }
        val recorded = mutableListOf<TransactionWithDetails>()
        for (item in dueBills) {
            runCatching {
                recorded.add(executeBillPayment(item.bill.id))
            }
        }
        return recorded
    }

    fun processDueAutoBills(): Int = processDueAutoBillsDetailed().size
}
