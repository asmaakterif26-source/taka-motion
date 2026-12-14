package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TakaDao {
    // Multi-Profile Management
    @Query("SELECT * FROM user_profiles ORDER BY createdAtMillis ASC, id ASC")
    fun observeProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY createdAtMillis ASC, id ASC")
    suspend fun getProfilesOnce(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    // Transactions (scoped by profileId)
    @Query("SELECT * FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NULL ORDER BY timestampMillis DESC")
    fun observeTransactions(profileId: Long = 1L): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NOT NULL ORDER BY deletedAtMillis DESC")
    fun observeRecycleBinTransactions(profileId: Long = 1L): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NULL ORDER BY timestampMillis DESC")
    suspend fun getActiveTransactionsOnce(profileId: Long = 1L): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE profileId = :profileId")
    suspend fun getAllTransactionsRawOnce(profileId: Long = 1L): List<TransactionEntity>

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

    @Query("DELETE FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NOT NULL")
    suspend fun emptyRecycleBin(profileId: Long = 1L)

    @Query("DELETE FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NOT NULL AND deletedAtMillis < :cutoffMillis")
    suspend fun purgeExpiredRecycleBin(cutoffMillis: Long, profileId: Long = 1L): Int

    @Query("DELETE FROM transactions WHERE profileId = :profileId")
    suspend fun deleteAllTransactionsForProfile(profileId: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    @Query("SELECT COUNT(*) FROM transactions WHERE profileId = :profileId AND deletedAtMillis IS NULL")
    suspend fun getTransactionCount(profileId: Long = 1L): Int

    // Savings Goals (scoped by profileId)
    @Query("SELECT * FROM savings_goals WHERE profileId = :profileId ORDER BY createdAtMillis DESC")
    fun observeSavingsGoals(profileId: Long = 1L): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE profileId = :profileId ORDER BY createdAtMillis DESC")
    suspend fun getSavingsGoalsOnce(profileId: Long = 1L): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(goals: List<SavingsGoalEntity>)

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: Long)

    @Query("DELETE FROM savings_goals WHERE profileId = :profileId")
    suspend fun deleteAllSavingsGoalsForProfile(profileId: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAllSavingsGoals()

    // Bill Reminders (scoped by profileId)
    @Query("SELECT * FROM bill_reminders WHERE profileId = :profileId ORDER BY dueDayOfMonth ASC")
    fun observeBillReminders(profileId: Long = 1L): Flow<List<BillReminderEntity>>

    @Query("SELECT * FROM bill_reminders WHERE profileId = :profileId ORDER BY dueDayOfMonth ASC")
    suspend fun getBillRemindersOnce(profileId: Long = 1L): List<BillReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminder(bill: BillReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminders(bills: List<BillReminderEntity>)

    @Update
    suspend fun updateBillReminder(bill: BillReminderEntity)

    @Query("DELETE FROM bill_reminders WHERE id = :id")
    suspend fun deleteBillReminderById(id: Long)

    @Query("DELETE FROM bill_reminders WHERE profileId = :profileId")
    suspend fun deleteAllBillRemindersForProfile(profileId: Long)

    @Query("DELETE FROM bill_reminders")
    suspend fun deleteAllBillReminders()

    // Debts (Dena-Paona, scoped by profileId)
    @Query("SELECT * FROM debt_records WHERE profileId = :profileId ORDER BY isSettled ASC, dueDateMillis ASC")
    fun observeDebts(profileId: Long = 1L): Flow<List<DebtRecordEntity>>

    @Query("SELECT * FROM debt_records WHERE profileId = :profileId ORDER BY isSettled ASC, dueDateMillis ASC")
    suspend fun getDebtsOnce(profileId: Long = 1L): List<DebtRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtRecordEntity>)

    @Update
    suspend fun updateDebt(debt: DebtRecordEntity)

    @Query("DELETE FROM debt_records WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    @Query("DELETE FROM debt_records WHERE profileId = :profileId")
    suspend fun deleteAllDebtsForProfile(profileId: Long)

    @Query("DELETE FROM debt_records")
    suspend fun deleteAllDebts()

    // Recurring Rules (scoped by profileId)
    @Query("SELECT * FROM recurring_rules WHERE profileId = :profileId ORDER BY isPaused ASC, nextRunMillis ASC")
    fun observeRecurringRules(profileId: Long = 1L): Flow<List<RecurringRuleEntity>>

    @Query("SELECT * FROM recurring_rules WHERE profileId = :profileId ORDER BY isPaused ASC, nextRunMillis ASC")
    suspend fun getRecurringRulesOnce(profileId: Long = 1L): List<RecurringRuleEntity>

    @Query("SELECT * FROM recurring_rules WHERE profileId = :profileId AND isPaused = 0")
    suspend fun getActiveRecurringRules(profileId: Long = 1L): List<RecurringRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringRule(rule: RecurringRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringRules(rules: List<RecurringRuleEntity>)

    @Update
    suspend fun updateRecurringRule(rule: RecurringRuleEntity)

    @Query("DELETE FROM recurring_rules WHERE id = :id")
    suspend fun deleteRecurringRuleById(id: Long)

    @Query("DELETE FROM recurring_rules WHERE profileId = :profileId")
    suspend fun deleteAllRecurringRulesForProfile(profileId: Long)

    @Query("DELETE FROM recurring_rules")
    suspend fun deleteAllRecurringRules()

    // Legacy cleanup queries so existing local tables never hold orphaned rows on reset
    @Query("DELETE FROM subscriptions")
    suspend fun deleteAllSubscriptions()

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}
