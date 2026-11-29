package io.github.search4asraful.urpwallet.data.repository

import android.content.ContentValues
import android.database.Cursor
import io.github.search4asraful.urpwallet.data.db.WalletDbHelper
import io.github.search4asraful.urpwallet.data.model.Account
import io.github.search4asraful.urpwallet.data.model.AccountType
import io.github.search4asraful.urpwallet.data.model.CreateAccountInput
import io.github.search4asraful.urpwallet.data.model.UpdateAccountInput
import java.time.Instant
import java.util.UUID

class AccountRepository(private val dbHelper: WalletDbHelper) {

    fun mapAccount(c: Cursor): Account = Account(
        id = c.getString(c.getColumnIndexOrThrow("id")),
        name = c.getString(c.getColumnIndexOrThrow("name")),
        accountType = AccountType.fromDb(c.getString(c.getColumnIndexOrThrow("type"))),
        currency = c.getString(c.getColumnIndexOrThrow("currency")),
        balance = c.getDouble(c.getColumnIndexOrThrow("balance")),
        color = c.getString(c.getColumnIndexOrThrow("color")),
        icon = c.getString(c.getColumnIndexOrThrow("icon")),
        isArchived = c.getInt(c.getColumnIndexOrThrow("is_archived")) != 0,
        createdAt = c.getString(c.getColumnIndexOrThrow("created_at")),
        updatedAt = c.getString(c.getColumnIndexOrThrow("updated_at"))
    )

    fun createAccount(input: CreateAccountInput): Account {
        require(input.name.isNotBlank()) { "Account name cannot be empty" }
        val db = dbHelper.writableDatabase
        val id = input.id ?: "acc_${UUID.randomUUID().toString().take(8)}"
        val now = Instant.now().toString()
        val cv = ContentValues().apply {
            put("id", id)
            put("name", input.name.trim())
            put("type", input.accountType.dbValue)
            put("currency", input.currency ?: "BDT")
            put("balance", input.balance ?: 0.0)
            put("color", input.color ?: "#10B981")
            put("icon", input.icon ?: "Wallet")
            put("is_archived", 0)
            put("created_at", now)
            put("updated_at", now)
        }
        db.insertOrThrow("accounts", null, cv)
        return getAccount(id)
    }

    fun getAccount(id: String): Account {
        val db = dbHelper.readableDatabase
        return db.rawQuery(
            "SELECT id, name, type, currency, balance, color, icon, is_archived, created_at, updated_at FROM accounts WHERE id = ?",
            arrayOf(id)
        ).use { c ->
            if (!c.moveToFirst()) throw NoSuchElementException("Account not found: $id")
            mapAccount(c)
        }
    }

    fun listAccounts(includeArchived: Boolean = false): List<Account> {
        val db = dbHelper.readableDatabase
        val sql = if (includeArchived) {
            "SELECT id, name, type, currency, balance, color, icon, is_archived, created_at, updated_at FROM accounts ORDER BY is_archived ASC, name ASC"
        } else {
            "SELECT id, name, type, currency, balance, color, icon, is_archived, created_at, updated_at FROM accounts WHERE is_archived = 0 ORDER BY name ASC"
        }
        return db.rawQuery(sql, null).use { c ->
            buildList {
                while (c.moveToNext()) add(mapAccount(c))
            }
        }
    }

    fun updateAccount(id: String, input: UpdateAccountInput): Account {
        val current = getAccount(id)
        val db = dbHelper.writableDatabase
        val now = Instant.now().toString()
        val cv = ContentValues().apply {
            put("name", input.name?.trim() ?: current.name)
            put("type", (input.accountType ?: current.accountType).dbValue)
            put("currency", input.currency ?: current.currency)
            put("balance", input.balance ?: current.balance)
            put("color", input.color ?: current.color)
            put("icon", input.icon ?: current.icon)
            put("is_archived", if (input.isArchived ?: current.isArchived) 1 else 0)
            put("updated_at", now)
        }
        db.update("accounts", cv, "id = ?", arrayOf(id))
        return getAccount(id)
    }

    fun deleteAccount(id: String) {
        val db = dbHelper.writableDatabase
        val rows = db.delete("accounts", "id = ?", arrayOf(id))
        if (rows == 0) throw NoSuchElementException("Account not found: $id")
    }

    fun adjustAccountBalance(id: String, delta: Double): Double {
        val db = dbHelper.writableDatabase
        val now = Instant.now().toString()
        db.execSQL(
            "UPDATE accounts SET balance = balance + ?, updated_at = ? WHERE id = ?",
            arrayOf(delta, now, id)
        )
        return getAccount(id).balance
    }
}
