package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TakaDao {
    @Query("SELECT * FROM transactions WHERE deletedAtMillis IS NULL ORDER BY timestampMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE deletedAtMillis IS NOT NULL ORDER BY deletedAtMillis DESC")
    fun observeRecycleBinTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE deletedAtMillis IS NULL ORDER BY timestampMillis DESC")
    suspend fun getActiveTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactionsRawOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("UPDATE transactions SET deletedAtMillis = :deletedAtMillis WHERE id = :id")
    suspend fun softDeleteTransaction(id: Long, deletedAtMillis: Long)

    @Query("UPDATE transactions SET deletedAtMillis = NULL WHERE id = :id")
    suspend fun restoreTransactionFromBin(id: Long)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("DELETE FROM transactions WHERE deletedAtMillis IS NOT NULL")
    suspend fun emptyRecycleBin()

    @Query("DELETE FROM transactions WHERE deletedAtMillis IS NOT NULL AND deletedAtMillis < :cutoffMillis")
    suspend fun purgeExpiredRecycleBin(cutoffMillis: Long): Int

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    @Query("SELECT COUNT(*) FROM transactions WHERE deletedAtMillis IS NULL")
    suspend fun getTransactionCount(): Int

    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC")
    suspend fun getSavingsGoalsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(goals: List<SavingsGoalEntity>)

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAllSavingsGoals()

    @Query("SELECT * FROM bill_reminders ORDER BY dueDayOfMonth ASC")
    fun observeBillReminders(): Flow<List<BillReminderEntity>>

    @Query("SELECT * FROM bill_reminders ORDER BY dueDayOfMonth ASC")
    suspend fun getBillRemindersOnce(): List<BillReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminder(bill: BillReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminders(bills: List<BillReminderEntity>)

    @Update
    suspend fun updateBillReminder(bill: BillReminderEntity)

    @Query("DELETE FROM bill_reminders WHERE id = :id")
    suspend fun deleteBillReminderById(id: Long)

    @Query("DELETE FROM bill_reminders")
    suspend fun deleteAllBillReminders()

    // Debts (Dena-Paona)
    @Query("SELECT * FROM debt_records ORDER BY isSettled ASC, dueDateMillis ASC")
    fun observeDebts(): Flow<List<DebtRecordEntity>>

    @Query("SELECT * FROM debt_records ORDER BY isSettled ASC, dueDateMillis ASC")
    suspend fun getDebtsOnce(): List<DebtRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtRecordEntity>)

    @Update
    suspend fun updateDebt(debt: DebtRecordEntity)

    @Query("DELETE FROM debt_records WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    @Query("DELETE FROM debt_records")
    suspend fun deleteAllDebts()

    // Recurring Rules
    @Query("SELECT * FROM recurring_rules ORDER BY isPaused ASC, nextRunMillis ASC")
    fun observeRecurringRules(): Flow<List<RecurringRuleEntity>>

    @Query("SELECT * FROM recurring_rules ORDER BY isPaused ASC, nextRunMillis ASC")
    suspend fun getRecurringRulesOnce(): List<RecurringRuleEntity>

    @Query("SELECT * FROM recurring_rules WHERE isPaused = 0")
    suspend fun getActiveRecurringRules(): List<RecurringRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringRule(rule: RecurringRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringRules(rules: List<RecurringRuleEntity>)

    @Update
    suspend fun updateRecurringRule(rule: RecurringRuleEntity)

    @Query("DELETE FROM recurring_rules WHERE id = :id")
    suspend fun deleteRecurringRuleById(id: Long)

    @Query("DELETE FROM recurring_rules")
    suspend fun deleteAllRecurringRules()

    // Legacy cleanup queries so existing local tables never hold orphaned rows on reset
    @Query("DELETE FROM subscriptions")
    suspend fun deleteAllSubscriptions()

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}
