package com.example.ui

import com.example.data.local.BillReminderEntity
import com.example.data.local.DebtRecordEntity
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity

enum class StatsRange {
    WEEK,
    MONTH,
    YEAR
}

data class DailyBarPoint(
    val dayNumber: Int,
    val amount: Double,
    val isToday: Boolean
)

data class ProfitBarPoint(
    val label: String,
    val detailDateLabel: String,
    val income: Double,
    val expense: Double,
    val net: Double,
    val cumulativeNet: Double,
    val isToday: Boolean
)

data class ProfitHighlights(
    val totalNet: Double = 0.0,
    val bestLabel: String? = null,
    val bestNet: Double = 0.0,
    val worstLabel: String? = null,
    val worstNet: Double = 0.0,
    val avgDailyNet: Double = 0.0,
    val profitDays: Int = 0,
    val lossDays: Int = 0
)

data class CalendarDaySummary(
    val dayOfMonth: Int,
    val timestampMillis: Long,
    val income: Double,
    val expense: Double,
    val net: Double,
    val billsDue: List<BillReminderEntity>,
    val transactions: List<TransactionEntity>
)

data class CalendarMonthReport(
    val monthOffset: Int = 0,
    val monthTitle: String = "",
    val firstDayColumnOffset: Int = 0,
    val daysInMonth: Int = 30,
    val todayDayOfMonth: Int? = null,
    val monthIncome: Double = 0.0,
    val monthExpenses: Double = 0.0,
    val monthNet: Double = 0.0,
    val bestDay: Int? = null,
    val bestNet: Double = 0.0,
    val worstDay: Int? = null,
    val worstNet: Double = 0.0,
    val days: List<CalendarDaySummary> = emptyList()
)

data class SixMonthFlowPoint(
    val monthLabel: String,
    val income: Double,
    val expense: Double
)

data class CategorySpendSlice(
    val category: String,
    val amount: Double,
    val fraction: Float
)

enum class MoneyMomentKind {
    INCOME_COINS,
    EXPENSE_NOTES
}

data class MoneyMomentEvent(
    val id: Long,
    val kind: MoneyMomentKind,
    val denomination: Int = 500
)

sealed interface UndoSnapshot {
    data class DeletedTransaction(val tx: TransactionEntity) : UndoSnapshot
    data class AddedTransaction(val txId: Long) : UndoSnapshot
    data class UpdatedTransaction(val previous: TransactionEntity) : UndoSnapshot
    data class AddedGoal(val goalId: Long) : UndoSnapshot
    data class UpdatedGoal(val previous: SavingsGoalEntity, val addedTxId: Long?) : UndoSnapshot
    data class PaidBill(val previousBill: BillReminderEntity, val addedTxId: Long) : UndoSnapshot
    data class AddedDebt(val debtId: Long) : UndoSnapshot
    data class UpdatedDebt(val previous: DebtRecordEntity) : UndoSnapshot
    data class AddedRecurringRule(val ruleId: Long) : UndoSnapshot
}
