package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    INCOME,
    EXPENSE,
    ADD_MONEY,
    TRANSFER_OUT,
    TRANSFER_IN
}

enum class DebtDirection {
    TO_RECEIVE,
    TO_GIVE
}

enum class BillingCycle {
    MONTHLY,
    YEARLY
}

enum class RepeatFrequency {
    DAILY,
    WEEKLY,
    MONTHLY
}

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val roleTag: String = "",
    val avatarColorIndex: Int = 0,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val note: String = "",
    val counterparty: String = "",
    val referenceCode: String = "",
    val denominationHint: Int? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
    val deletedAtMillis: Long? = null,
    val profileId: Long = 1L
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val iconKey: String = "emergency",
    val deadlineMillis: Long = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val profileId: Long = 1L
)

@Entity(tableName = "bill_reminders")
data class BillReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val amount: Double,
    val dueDayOfMonth: Int,
    val lastPaidYearMonth: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val profileId: Long = 1L
)

@Entity(tableName = "debt_records")
data class DebtRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val personName: String,
    val direction: DebtDirection,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val dueDateMillis: Long = System.currentTimeMillis() + 14L * 86_400_000L,
    val note: String = "",
    val isSettled: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val profileId: Long = 1L
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val price: Double,
    val cycle: BillingCycle = BillingCycle.MONTHLY,
    val nextBillingMillis: Long = System.currentTimeMillis() + 7L * 86_400_000L,
    val category: String = "Bills",
    val isPaused: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_rules")
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "Bills",
    val frequency: RepeatFrequency = RepeatFrequency.MONTHLY,
    val nextRunMillis: Long = System.currentTimeMillis() + 86_400_000L,
    val isPaused: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val profileId: Long = 1L
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val isUser: Boolean,
    val text: String,
    val richCardType: String = "",
    val richCardPayload: String = "",
    val pendingActionType: String = "",
    val pendingActionJson: String = "",
    val actionResolved: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)
