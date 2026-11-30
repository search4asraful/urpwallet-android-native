package io.github.search4asraful.urpwallet.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Serializable
enum class AccountType(val dbValue: String, val displayName: String) {
    @SerialName("cash") CASH("cash", "Cash"),
    @SerialName("bank") BANK("bank", "Bank"),
    @SerialName("mfs") MFS("mfs", "Mobile Banking (MFS)"),
    @SerialName("credit_card") CREDIT_CARD("credit_card", "Credit Card"),
    @SerialName("savings") SAVINGS("savings", "Savings"),
    @SerialName("investment") INVESTMENT("investment", "Investment"),
    @SerialName("crypto") CRYPTO("crypto", "Crypto"),
    @SerialName("loan") LOAN("loan", "Loan");

    companion object {
        fun fromDb(value: String): AccountType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown account type: $value")
    }
}

@Serializable
data class Account(
    val id: String,
    val name: String,
    @SerialName("account_type") val accountType: AccountType,
    val currency: String = "BDT",
    val balance: Double = 0.0,
    val color: String = "#10B981",
    val icon: String = "Wallet",
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)

data class CreateAccountInput(
    val id: String? = null,
    val name: String,
    val accountType: AccountType,
    val currency: String? = null,
    val balance: Double? = null,
    val color: String? = null,
    val icon: String? = null
)

data class UpdateAccountInput(
    val name: String? = null,
    val accountType: AccountType? = null,
    val currency: String? = null,
    val balance: Double? = null,
    val color: String? = null,
    val icon: String? = null,
    val isArchived: Boolean? = null
)

@Serializable
enum class CategoryType(val dbValue: String, val displayName: String) {
    @SerialName("expense") EXPENSE("expense", "Expense"),
    @SerialName("income") INCOME("income", "Income");

    companion object {
        fun fromDb(value: String): CategoryType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown category type: $value")
    }
}

@Serializable
data class Category(
    val id: String,
    val name: String,
    @SerialName("category_type") val categoryType: CategoryType,
    val icon: String = "CircleDollarSign",
    val color: String = "#64748B",
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("created_at") val createdAt: String
)

data class CreateCategoryInput(
    val id: String? = null,
    val name: String,
    val categoryType: CategoryType,
    val icon: String? = null,
    val color: String? = null,
    val parentId: String? = null
)

data class UpdateCategoryInput(
    val name: String? = null,
    val categoryType: CategoryType? = null,
    val icon: String? = null,
    val color: String? = null,
    val parentId: String? = null,
    val updateParentId: Boolean = false
)

@Serializable
enum class TransactionType(val dbValue: String, val displayName: String) {
    @SerialName("expense") EXPENSE("expense", "Expense"),
    @SerialName("income") INCOME("income", "Income"),
    @SerialName("transfer") TRANSFER("transfer", "Transfer");

    companion object {
        fun fromDb(value: String): TransactionType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown transaction type: $value")
    }
}

@Serializable
enum class TransactionStatus(val dbValue: String, val displayName: String) {
    @SerialName("cleared") CLEARED("cleared", "Cleared"),
    @SerialName("pending") PENDING("pending", "Pending");

    companion object {
        fun fromDb(value: String): TransactionStatus =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown transaction status: $value")
    }
}

@Serializable
enum class PaymentType(val dbValue: String, val displayName: String) {
    @SerialName("cash") CASH("cash", "Cash"),
    @SerialName("debit_card") DEBIT_CARD("debit_card", "Debit Card"),
    @SerialName("credit_card") CREDIT_CARD("credit_card", "Credit Card"),
    @SerialName("transfer") TRANSFER("transfer", "Transfer"),
    @SerialName("voucher") VOUCHER("voucher", "Voucher"),
    @SerialName("mobile_payment") MOBILE_PAYMENT("mobile_payment", "Mobile Payment");

    companion object {
        fun fromDb(value: String): PaymentType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown payment type: $value")
    }
}

@Serializable
data class Transaction(
    val id: String,
    @SerialName("account_id") val accountId: String,
    @SerialName("to_account_id") val toAccountId: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("tx_type") val txType: TransactionType,
    val amount: Double,
    val currency: String = "BDT",
    val date: String,
    val time: String? = null,
    val payee: String? = null,
    val note: String? = null,
    val status: TransactionStatus = TransactionStatus.CLEARED,
    @SerialName("payment_type") val paymentType: PaymentType = PaymentType.CASH,
    @SerialName("created_at") val createdAt: String
) {
    fun localDateTime(): LocalDateTime? {
        val parsedDate = runCatching { LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
            ?: return null
        val timeStr = time ?: "00:00"
        val parsedTime = runCatching { LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("H:mm")) }
            .recoverCatching { LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("H:mm:ss")) }
            .getOrElse { LocalTime.MIDNIGHT }
        return LocalDateTime.of(parsedDate, parsedTime)
    }
}

data class TransactionWithDetails(
    val transaction: Transaction,
    val categoryName: String? = null,
    val categoryIcon: String? = null,
    val categoryColor: String? = null,
    val accountName: String? = null,
    val accountColor: String? = null,
    val accountIcon: String? = null,
    val accountCurrency: String? = null,
    val toAccountName: String? = null,
    val toAccountCurrency: String? = null
)

data class CreateTransactionInput(
    val id: String? = null,
    val accountId: String,
    val toAccountId: String? = null,
    val categoryId: String? = null,
    val txType: TransactionType,
    val amount: Double,
    val currency: String? = null,
    val date: String? = null,
    val time: String? = null,
    val payee: String? = null,
    val note: String? = null,
    val status: TransactionStatus? = null,
    val paymentType: PaymentType? = null
)

data class UpdateTransactionInput(
    val accountId: String? = null,
    val toAccountId: String? = null,
    val updateToAccountId: Boolean = false,
    val categoryId: String? = null,
    val updateCategoryId: Boolean = false,
    val txType: TransactionType? = null,
    val amount: Double? = null,
    val currency: String? = null,
    val date: String? = null,
    val time: String? = null,
    val updateTime: Boolean = false,
    val payee: String? = null,
    val updatePayee: Boolean = false,
    val note: String? = null,
    val updateNote: Boolean = false,
    val status: TransactionStatus? = null,
    val paymentType: PaymentType? = null
)

data class TransactionFilter(
    val txType: TransactionType? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val search: String? = null,
    val limit: Int? = null,
    val offset: Int? = null
)

@Serializable
enum class BudgetPeriod(val dbValue: String, val displayName: String) {
    @SerialName("monthly") MONTHLY("monthly", "Monthly"),
    @SerialName("weekly") WEEKLY("weekly", "Weekly"),
    @SerialName("one_time") ONE_TIME("one_time", "One Time");

    companion object {
        fun fromDb(value: String): BudgetPeriod =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown budget period: $value")
    }
}

@Serializable
data class Budget(
    val id: String,
    val name: String,
    val amount: Double,
    val currency: String? = null,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("category_ids") val categoryIds: List<String> = emptyList(),
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("created_at") val createdAt: String
)

data class BudgetWithProgress(
    val budget: Budget,
    val spent: Double,
    val remaining: Double,
    val spentPercentage: Double,
    val categoryName: String? = null,
    val categoryColor: String? = null,
    val categoryIcon: String? = null
)

data class CreateBudgetInput(
    val id: String? = null,
    val name: String,
    val amount: Double,
    val currency: String? = null,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val categoryId: String? = null,
    val categoryIds: List<String> = emptyList(),
    val startDate: String,
    val endDate: String
)

data class UpdateBudgetInput(
    val name: String? = null,
    val amount: Double? = null,
    val currency: String? = null,
    val period: BudgetPeriod? = null,
    val categoryId: String? = null,
    val updateCategoryId: Boolean = false,
    val categoryIds: List<String>? = null,
    val startDate: String? = null,
    val endDate: String? = null
)

@Serializable
enum class BillFrequency(val dbValue: String, val displayName: String) {
    @SerialName("daily") DAILY("daily", "Daily"),
    @SerialName("weekly") WEEKLY("weekly", "Weekly"),
    @SerialName("monthly") MONTHLY("monthly", "Monthly"),
    @SerialName("yearly") YEARLY("yearly", "Yearly");

    companion object {
        fun fromDb(value: String): BillFrequency =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown bill frequency: $value")
    }
}

@Serializable
data class BillSubscription(
    val id: String,
    val name: String,
    val amount: Double,
    val currency: String? = null,
    @SerialName("bill_type") val billType: TransactionType = TransactionType.EXPENSE,
    @SerialName("account_id") val accountId: String,
    @SerialName("category_id") val categoryId: String? = null,
    val payee: String? = null,
    val frequency: BillFrequency = BillFrequency.MONTHLY,
    @SerialName("next_date") val nextDate: String,
    @SerialName("next_time") val nextTime: String? = null,
    @SerialName("auto_record") val autoRecord: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String
)

data class BillWithDetails(
    val bill: BillSubscription,
    val accountName: String? = null,
    val accountCurrency: String? = null,
    val categoryName: String? = null,
    val categoryColor: String? = null,
    val categoryIcon: String? = null
)

data class CreateBillInput(
    val id: String? = null,
    val name: String,
    val amount: Double,
    val currency: String? = null,
    val billType: TransactionType = TransactionType.EXPENSE,
    val accountId: String,
    val categoryId: String? = null,
    val payee: String? = null,
    val frequency: BillFrequency = BillFrequency.MONTHLY,
    val nextDate: String,
    val nextTime: String? = null,
    val autoRecord: Boolean = false,
    val isActive: Boolean = true
)

data class UpdateBillInput(
    val name: String? = null,
    val amount: Double? = null,
    val currency: String? = null,
    val billType: TransactionType? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
    val updateCategoryId: Boolean = false,
    val payee: String? = null,
    val updatePayee: Boolean = false,
    val frequency: BillFrequency? = null,
    val nextDate: String? = null,
    val nextTime: String? = null,
    val updateNextTime: Boolean = false,
    val autoRecord: Boolean? = null,
    val isActive: Boolean? = null
)

@Serializable
enum class DebtType(val dbValue: String, val displayName: String) {
    @SerialName("debt_i_owe") DEBT_I_OWE("debt_i_owe", "Debt I Owe"),
    @SerialName("loan_owed_to_me") LOAN_OWED_TO_ME("loan_owed_to_me", "Loan Owed to Me");

    companion object {
        fun fromDb(value: String): DebtType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown debt type: $value")
    }
}

@Serializable
enum class DebtStatus(val dbValue: String, val displayName: String) {
    @SerialName("active") ACTIVE("active", "Active"),
    @SerialName("settled") SETTLED("settled", "Settled");

    companion object {
        fun fromDb(value: String): DebtStatus =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown debt status: $value")
    }
}

@Serializable
data class Debt(
    val id: String,
    @SerialName("debt_type") val debtType: DebtType,
    @SerialName("person_name") val personName: String,
    val amount: Double,
    val currency: String? = null,
    @SerialName("account_id") val accountId: String? = null,
    @SerialName("settled_amount") val settledAmount: Double = 0.0,
    @SerialName("due_date") val dueDate: String? = null,
    val notes: String? = null,
    val status: DebtStatus = DebtStatus.ACTIVE,
    @SerialName("created_at") val createdAt: String
)

data class CreateDebtInput(
    val id: String? = null,
    val debtType: DebtType,
    val personName: String,
    val amount: Double,
    val currency: String? = null,
    val accountId: String? = null,
    val settledAmount: Double = 0.0,
    val dueDate: String? = null,
    val notes: String? = null
)

data class UpdateDebtInput(
    val debtType: DebtType? = null,
    val personName: String? = null,
    val amount: Double? = null,
    val currency: String? = null,
    val accountId: String? = null,
    val updateAccountId: Boolean = false,
    val settledAmount: Double? = null,
    val dueDate: String? = null,
    val updateDueDate: Boolean = false,
    val notes: String? = null,
    val updateNotes: Boolean = false,
    val status: DebtStatus? = null
)

/**
 * Serializes List<Pair<String, String>> as [["key", "value"], ...] to match Rust's Vec<(String, String)>.
 */
object SettingsTupleListSerializer : KSerializer<List<Pair<String, String>>> {
    private val delegate = ListSerializer(ListSerializer(String.serializer()))
    @OptIn(ExperimentalSerializationApi::class)
    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: List<Pair<String, String>>) {
        delegate.serialize(encoder, value.map { listOf(it.first, it.second) })
    }

    override fun deserialize(decoder: Decoder): List<Pair<String, String>> {
        return delegate.deserialize(decoder).mapNotNull { pair ->
            if (pair.size >= 2) pair[0] to pair[1] else null
        }
    }
}

@Serializable
data class FullBackupData(
    @SerialName("exported_at") val exportedAt: String,
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    @SerialName("bills_subscriptions") val billsSubscriptions: List<BillSubscription> = emptyList(),
    val debts: List<Debt> = emptyList(),
    @Serializable(with = SettingsTupleListSerializer::class)
    val settings: List<Pair<String, String>> = emptyList()
)
