package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.BUDGET_CATEGORIES
import com.example.data.local.BillReminderEntity
import com.example.data.local.DataIntegrityReport
import com.example.data.local.DebtDirection
import com.example.data.local.DebtRecordEntity
import com.example.data.local.EffectsLevel
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RepeatFrequency
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TakaDatabase
import com.example.data.local.TakaRepository
import com.example.data.local.ThemeMode
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserProfileEntity
import com.example.localization.toBengaliDigits
import com.example.utils.BackupSerializer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class TakaUiState(
    val isInitialized: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val profiles: List<UserProfileEntity> = emptyList(),
    val activeProfile: UserProfileEntity? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val recycleBinTransactions: List<TransactionEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val billReminders: List<BillReminderEntity> = emptyList(),
    val debts: List<DebtRecordEntity> = emptyList(),
    val recurringRules: List<RecurringRuleEntity> = emptyList(),
    val autoAddedRecurring: List<TransactionEntity> = emptyList(),
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val monthlyNet: Double = 0.0,
    val monthlySavings: Double = 0.0,
    val totalSavedInGoals: Double = 0.0,
    val todaysTransactions: List<TransactionEntity> = emptyList(),
    val todaysIncome: Double = 0.0,
    val todaysExpense: Double = 0.0,
    val todaysNet: Double = 0.0,
    // Smart Tools alerts & budgets
    val categorySpentThisMonth: Map<String, Double> = emptyMap(),
    val overBudgetCount: Int = 0,
    val billsAlertCount: Int = 0,
    val overdueDebtsCount: Int = 0,
    // Calendar Accounts View
    val calendarMonthOffset: Int = 0,
    val calendarReport: CalendarMonthReport = CalendarMonthReport(),
    // Statistics & Profit Graphs
    val statsRange: StatsRange = StatsRange.MONTH,
    val statsRangeOffset: Int = 0,
    val statsPeriodTitle: String = "",
    val statsPeriodIncome: Double = 0.0,
    val statsPeriodExpenses: Double = 0.0,
    val statsPeriodNet: Double = 0.0,
    val statsAvgPerDay: Double = 0.0,
    val statsTopCategory: String? = null,
    val statsProfitBars: List<ProfitBarPoint> = emptyList(),
    val statsProfitHighlights: ProfitHighlights = ProfitHighlights(),
    val statsCategoryBreakdown: List<CategorySpendSlice> = emptyList(),
    val statsLast6Months: List<SixMonthFlowPoint> = emptyList(),
    // App overlays & events
    val showOpeningCinema: Boolean = true,
    val quickSplashMode: Boolean = false,
    val isAppLocked: Boolean = false,
    val pinError: String? = null,
    val pinLockoutRemainingSec: Int = 0,
    val goalCelebrationTick: Int = 0,
    val moneyMomentEvent: MoneyMomentEvent? = null,
    val undoBannerText: String? = null,
    val lastIntegrityReport: DataIntegrityReport? = null
)

class TakaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TakaRepository

    private val calendarMonthOffsetFlow = MutableStateFlow(0)
    private val statsRangeFlow = MutableStateFlow(StatsRange.MONTH)
    private val statsRangeOffsetFlow = MutableStateFlow(0)
    private val showOpeningCinemaFlow = MutableStateFlow(true)
    private val quickSplashModeFlow = MutableStateFlow(false)
    private val isAppLockedFlow = MutableStateFlow(false)
    private val pinErrorFlow = MutableStateFlow<String?>(null)
    private val pinLockoutUntilFlow = MutableStateFlow(0L)
    private val isInitializedFlow = MutableStateFlow(false)
    private val goalCelebrationTickFlow = MutableStateFlow(0)
    private val autoAddedRecurringFlow = MutableStateFlow<List<TransactionEntity>>(emptyList())
    private val moneyMomentFlow = MutableStateFlow<MoneyMomentEvent?>(null)
    private val undoSnapshotFlow = MutableStateFlow<Pair<UndoSnapshot, String>?>(null)
    private val integrityReportFlow = MutableStateFlow<DataIntegrityReport?>(null)

    private var undoTimerJob: Job? = null

    init {
        val db = TakaDatabase.getInstance(application)
        val prefs = UserPreferencesRepository(application)
        repository = TakaRepository(db.takaDao(), prefs)

        viewModelScope.launch {
            val initialPrefs = repository.preferences.first()
            quickSplashModeFlow.value = initialPrefs.hasSeenOpeningIntro
            if (initialPrefs.pinEnabled) {
                isAppLockedFlow.value = true
                pinLockoutUntilFlow.value = initialPrefs.pinLockoutUntilMillis
            }
            repository.ensureInitialized()
            val autoAdded = repository.processDueRecurringRules()
            autoAddedRecurringFlow.value = autoAdded
            isInitializedFlow.value = true
            repository.performDailyAutoBackupIfNeeded(getApplication())
        }
    }

    private data class CoreDataBundle(
        val profiles: List<UserProfileEntity>,
        val txs: List<TransactionEntity>,
        val binTxs: List<TransactionEntity>,
        val goals: List<SavingsGoalEntity>,
        val bills: List<BillReminderEntity>,
        val debts: List<DebtRecordEntity>,
        val rules: List<RecurringRuleEntity>,
        val prefs: UserPreferences
    )

    private data class UiOverlayBundle(
        val calendarOffset: Int,
        val statsRange: StatsRange,
        val statsOffset: Int,
        val showCinema: Boolean,
        val quickSplash: Boolean,
        val isLocked: Boolean,
        val pinErr: String?,
        val pinLockoutUntil: Long,
        val initialized: Boolean,
        val goalTick: Int,
        val autoAdded: List<TransactionEntity>,
        val moment: MoneyMomentEvent?,
        val undoText: String?,
        val integrityReport: DataIntegrityReport?
    )

    private val coreDataFlow = combine(
        repository.profiles,
        repository.transactions,
        repository.recycleBinTransactions,
        repository.savingsGoals,
        repository.billReminders,
        repository.debts,
        repository.recurringRules,
        repository.preferences
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CoreDataBundle(
            profiles = arr[0] as List<UserProfileEntity>,
            txs = arr[1] as List<TransactionEntity>,
            binTxs = arr[2] as List<TransactionEntity>,
            goals = arr[3] as List<SavingsGoalEntity>,
            bills = arr[4] as List<BillReminderEntity>,
            debts = arr[5] as List<DebtRecordEntity>,
            rules = arr[6] as List<RecurringRuleEntity>,
            prefs = arr[7] as UserPreferences
        )
    }

    private val overlayFlow = combine(
        calendarMonthOffsetFlow,
        statsRangeFlow,
        statsRangeOffsetFlow,
        showOpeningCinemaFlow,
        quickSplashModeFlow,
        isAppLockedFlow,
        pinErrorFlow,
        pinLockoutUntilFlow,
        isInitializedFlow,
        goalCelebrationTickFlow,
        autoAddedRecurringFlow,
        moneyMomentFlow,
        undoSnapshotFlow,
        integrityReportFlow
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        UiOverlayBundle(
            calendarOffset = arr[0] as Int,
            statsRange = arr[1] as StatsRange,
            statsOffset = arr[2] as Int,
            showCinema = arr[3] as Boolean,
            quickSplash = arr[4] as Boolean,
            isLocked = arr[5] as Boolean,
            pinErr = arr[6] as String?,
            pinLockoutUntil = arr[7] as Long,
            initialized = arr[8] as Boolean,
            goalTick = arr[9] as Int,
            autoAdded = arr[10] as List<TransactionEntity>,
            moment = arr[11] as MoneyMomentEvent?,
            undoText = (arr[12] as Pair<UndoSnapshot, String>?)?.second,
            integrityReport = arr[13] as DataIntegrityReport?
        )
    }

    val uiState: StateFlow<TakaUiState> = combine(coreDataFlow, overlayFlow) { core, ui ->
        val txs = core.txs
        val goals = core.goals
        val bills = core.bills
        val debts = core.debts
        val rules = core.rules
        val prefs = core.prefs

        // ADD_MONEY funds the wallet balance, whereas INCOME counts as true earned profit/income.
        val walletInTypes = setOf(TransactionType.INCOME, TransactionType.ADD_MONEY, TransactionType.TRANSFER_IN)
        val profitIncomeTypes = setOf(TransactionType.INCOME, TransactionType.TRANSFER_IN)
        val expenseTypes = setOf(TransactionType.EXPENSE, TransactionType.TRANSFER_OUT)

        val totalIn = txs.filter { it.type in walletInTypes }.sumOf { it.amount }
        val totalOut = txs.filter { it.type in expenseTypes }.sumOf { it.amount }
        val totalBalance = (totalIn - totalOut).coerceAtLeast(0.0)

        val monthStart = TakaRepository.startOfMonthMillis()
        val curMonthTxs = txs.filter { it.timestampMillis >= monthStart }
        val monthlyIncome = curMonthTxs.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
        val monthlyExpenses = curMonthTxs.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
        val monthlySavings = curMonthTxs.filter { it.category.equals("Savings", ignoreCase = true) && it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
            .takeIf { it > 0 } ?: (monthlyIncome - monthlyExpenses).coerceAtLeast(0.0)

        val todayStart = TakaRepository.startOfTodayMillis()
        val todaysTxs = txs.filter { it.timestampMillis >= todayStart }
        val todaysIncome = todaysTxs.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
        val todaysExpense = todaysTxs.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
        val todaysNet = todaysIncome - todaysExpense
        val totalGoalsSaved = goals.sumOf { it.savedAmount }

        // Budgets
        val curMonthExpList = curMonthTxs.filter { it.type == TransactionType.EXPENSE && !it.category.equals("Savings", ignoreCase = true) }
        val categorySpentMap = BUDGET_CATEGORIES.associateWith { cat ->
            curMonthExpList.filter { it.category.equals(cat, ignoreCase = true) }.sumOf { it.amount }
        }
        val overBudgetCount = BUDGET_CATEGORIES.count { cat ->
            val limit = prefs.categoryBudgets[cat] ?: 0.0
            val spent = categorySpentMap[cat] ?: 0.0
            limit > 0.0 && spent > limit
        }

        // Bills & Debts Alerts
        val nowCal = Calendar.getInstance()
        val nowMillis = System.currentTimeMillis()
        val currentYm = TakaRepository.currentYearMonth()
        val todayDom = nowCal.get(Calendar.DAY_OF_MONTH)
        val maxMonthDom = nowCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val billsAlertCount = bills.count { bill ->
            if (bill.lastPaidYearMonth == currentYm) false
            else (bill.dueDayOfMonth.coerceAtMost(maxMonthDom) - todayDom) <= 3
        }
        val overdueDebtsCount = debts.count { !it.isSettled && it.dueDateMillis < nowMillis }

        // Calendar Month Report
        val calendarReport = buildCalendarMonthReport(
            txs = txs,
            bills = bills,
            monthOffset = ui.calendarOffset,
            language = prefs.language,
            profitIncomeTypes = profitIncomeTypes,
            expenseTypes = expenseTypes
        )

        // Statistics & Profit Graphs (Week / Month / Year — always <= 62 points)
        val statsSummary = buildStatsSummary(
            txs = txs,
            range = ui.statsRange,
            offset = ui.statsOffset,
            language = prefs.language,
            profitIncomeTypes = profitIncomeTypes,
            expenseTypes = expenseTypes
        )
        val last6Months = buildLast6Months(txs, 0, prefs.language, profitIncomeTypes, expenseTypes)

        val effectiveLockoutUntil = maxOf(ui.pinLockoutUntil, prefs.pinLockoutUntilMillis)
        val lockoutSec = ((effectiveLockoutUntil - nowMillis) / 1000L).toInt().coerceAtLeast(0)

        val activeProfile = core.profiles.firstOrNull { it.id == prefs.activeProfileId } ?: core.profiles.firstOrNull()

        TakaUiState(
            isInitialized = ui.initialized,
            preferences = prefs,
            profiles = core.profiles,
            activeProfile = activeProfile,
            transactions = txs,
            recycleBinTransactions = core.binTxs,
            savingsGoals = goals,
            billReminders = bills,
            debts = debts,
            recurringRules = rules,
            autoAddedRecurring = ui.autoAdded,
            totalBalance = totalBalance,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            monthlyNet = monthlyIncome - monthlyExpenses,
            monthlySavings = monthlySavings,
            totalSavedInGoals = totalGoalsSaved,
            todaysTransactions = todaysTxs,
            todaysIncome = todaysIncome,
            todaysExpense = todaysExpense,
            todaysNet = todaysNet,
            categorySpentThisMonth = categorySpentMap,
            overBudgetCount = overBudgetCount,
            billsAlertCount = billsAlertCount,
            overdueDebtsCount = overdueDebtsCount,
            calendarMonthOffset = ui.calendarOffset,
            calendarReport = calendarReport,
            statsRange = ui.statsRange,
            statsRangeOffset = ui.statsOffset,
            statsPeriodTitle = statsSummary.title,
            statsPeriodIncome = statsSummary.income,
            statsPeriodExpenses = statsSummary.expense,
            statsPeriodNet = statsSummary.net,
            statsAvgPerDay = statsSummary.avgPerDay,
            statsTopCategory = statsSummary.topCategory,
            statsProfitBars = statsSummary.bars,
            statsProfitHighlights = statsSummary.highlights,
            statsCategoryBreakdown = statsSummary.categoryBreakdown,
            statsLast6Months = last6Months,
            showOpeningCinema = ui.showCinema,
            quickSplashMode = ui.quickSplash,
            isAppLocked = ui.isLocked && prefs.pinEnabled,
            pinError = ui.pinErr,
            pinLockoutRemainingSec = lockoutSec,
            goalCelebrationTick = ui.goalTick,
            moneyMomentEvent = ui.moment,
            undoBannerText = ui.undoText,
            lastIntegrityReport = ui.integrityReport
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TakaUiState()
    )

    fun onOpeningCinemaFinished() {
        showOpeningCinemaFlow.value = false
        viewModelScope.launch { repository.markOpeningIntroSeen() }
        if (uiState.value.preferences.pinEnabled) {
            isAppLockedFlow.value = true
        }
    }

    fun replayOpeningCinema() {
        quickSplashModeFlow.value = false
        showOpeningCinemaFlow.value = true
    }

    fun completeOnboarding() { viewModelScope.launch { repository.completeOnboarding() } }
    fun setCoachMarksCompleted(completed: Boolean) { viewModelScope.launch { repository.setCoachMarksCompleted(completed) } }

    fun refreshDashboardData() {
        viewModelScope.launch {
            val auto = repository.processDueRecurringRules()
            if (auto.isNotEmpty()) autoAddedRecurringFlow.value = auto
            repository.performDailyAutoBackupIfNeeded(getApplication())
        }
    }

    fun runDueRecurringNow(onDone: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val auto = repository.processDueRecurringRules()
            if (auto.isNotEmpty()) autoAddedRecurringFlow.value = auto
            onDone(auto.size)
        }
    }

    fun shiftCalendarMonth(delta: Int) {
        calendarMonthOffsetFlow.value = (calendarMonthOffsetFlow.value + delta).coerceAtMost(0)
    }

    fun setStatsRange(range: StatsRange) {
        statsRangeFlow.value = range
        statsRangeOffsetFlow.value = 0
    }

    fun shiftStatsPeriod(delta: Int) {
        statsRangeOffsetFlow.value = (statsRangeOffsetFlow.value + delta).coerceAtMost(0)
    }

    fun unlockWithPin(enteredPin: String) {
        val prefs = uiState.value.preferences
        val now = System.currentTimeMillis()
        val lockoutUntil = maxOf(pinLockoutUntilFlow.value, prefs.pinLockoutUntilMillis)
        if (now < lockoutUntil) {
            pinLockoutUntilFlow.value = lockoutUntil
            return
        }
        if (repository.verifyPin(enteredPin, prefs.pinHash)) {
            pinErrorFlow.value = null
            pinLockoutUntilFlow.value = 0L
            isAppLockedFlow.value = false
            viewModelScope.launch { repository.resetPinAttempts() }
        } else {
            pinErrorFlow.value = "wrong_pin"
            viewModelScope.launch {
                val until = repository.recordFailedPinAttempt()
                pinLockoutUntilFlow.value = until
            }
        }
    }

    fun verifyCurrentPin(enteredPin: String): Boolean =
        repository.verifyPin(enteredPin, uiState.value.preferences.pinHash)

    private fun pushUndo(snapshot: UndoSnapshot, label: String) {
        undoTimerJob?.cancel()
        undoSnapshotFlow.value = snapshot to label
        undoTimerJob = viewModelScope.launch {
            delay(10_000L)
            undoSnapshotFlow.value = null
        }
    }

    fun undoLastAction() {
        val current = undoSnapshotFlow.value ?: return
        undoTimerJob?.cancel()
        undoSnapshotFlow.value = null
        viewModelScope.launch {
            when (val snap = current.first) {
                is UndoSnapshot.DeletedTransaction -> repository.restoreTransactionFromBin(snap.tx.id)
                is UndoSnapshot.AddedTransaction -> repository.deleteTransaction(snap.txId)
                is UndoSnapshot.UpdatedTransaction -> repository.updateTransaction(snap.previous)
                is UndoSnapshot.AddedGoal -> repository.deleteSavingsGoal(snap.goalId)
                is UndoSnapshot.UpdatedGoal -> {
                    repository.updateSavingsGoal(snap.previous)
                    snap.addedTxId?.let { repository.deleteTransaction(it) }
                }
                is UndoSnapshot.PaidBill -> {
                    repository.deleteBillReminder(snap.previousBill.id)
                    repository.addBillReminder(snap.previousBill.name, snap.previousBill.amount, snap.previousBill.dueDayOfMonth)
                    repository.deleteTransaction(snap.addedTxId)
                }
                is UndoSnapshot.AddedDebt -> repository.deleteDebt(snap.debtId)
                is UndoSnapshot.UpdatedDebt -> {
                    repository.deleteDebt(snap.previous.id)
                    repository.addDebt(snap.previous.personName, snap.previous.direction, snap.previous.totalAmount, snap.previous.dueDateMillis, snap.previous.note)
                }
                is UndoSnapshot.AddedRecurringRule -> repository.deleteRecurringRule(snap.ruleId)
            }
        }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        note: String = "",
        counterparty: String = "",
        denominationHint: Int? = null,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val id = repository.addTransaction(title, amount, type, category, note, counterparty, denominationHint, timestampMillis)
            val isIn = type == TransactionType.INCOME || type == TransactionType.ADD_MONEY || type == TransactionType.TRANSFER_IN
            moneyMomentFlow.value = MoneyMomentEvent(
                id = System.nanoTime(),
                kind = if (isIn) MoneyMomentKind.INCOME_COINS else MoneyMomentKind.EXPENSE_NOTES,
                denomination = denominationHint ?: 500
            )
            pushUndo(UndoSnapshot.AddedTransaction(id), title)
        }
    }

    fun consumeMoneyMoment() { moneyMomentFlow.value = null }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            val prev = uiState.value.transactions.firstOrNull { it.id == transaction.id }
            repository.updateTransaction(transaction)
            prev?.let { pushUndo(UndoSnapshot.UpdatedTransaction(it), transaction.title) }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            val prev = uiState.value.transactions.firstOrNull { it.id == id }
            repository.deleteTransaction(id)
            prev?.let { pushUndo(UndoSnapshot.DeletedTransaction(it), it.title) }
        }
    }

    fun restoreFromRecycleBin(id: Long) {
        viewModelScope.launch { repository.restoreTransactionFromBin(id) }
    }

    fun permanentlyDeleteFromBin(id: Long) {
        viewModelScope.launch { repository.permanentlyDeleteTransaction(id) }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch { repository.emptyRecycleBin() }
    }

    // Savings Goals
    fun addSavingsGoal(name: String, targetAmount: Double, initialSaved: Double, iconKey: String) {
        viewModelScope.launch { repository.addSavingsGoal(name, targetAmount, initialSaved, iconKey) }
    }

    fun updateSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch { repository.updateSavingsGoal(goal) }
    }

    fun depositToGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            val reachedFull = repository.depositToSavingsGoal(goal, amount)
            if (reachedFull) goalCelebrationTickFlow.value += 1
        }
    }

    fun withdrawFromGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            if (repository.withdrawFromSavingsGoal(goal, amount)) {
                moneyMomentFlow.value = MoneyMomentEvent(
                    id = System.nanoTime(),
                    kind = MoneyMomentKind.INCOME_COINS,
                    denomination = 500
                )
            }
        }
    }

    fun consumeGoalCelebration() { goalCelebrationTickFlow.value = 0 }
    fun deleteSavingsGoal(id: Long) { viewModelScope.launch { repository.deleteSavingsGoal(id) } }

    // Smart Tools Actions
    fun addBillReminder(name: String, amount: Double, dueDay: Int) {
        viewModelScope.launch { repository.addBillReminder(name, amount, dueDay) }
    }
    fun markBillPaid(bill: BillReminderEntity) { viewModelScope.launch { repository.markBillPaid(bill) } }
    fun deleteBillReminder(id: Long) { viewModelScope.launch { repository.deleteBillReminder(id) } }
    fun setCategoryBudget(category: String, limit: Double) { viewModelScope.launch { repository.setCategoryBudget(category, limit) } }
    fun pushCalcHistory(expression: String, result: String) { viewModelScope.launch { repository.pushCalcHistory(expression, result) } }
    fun clearCalcHistory() { viewModelScope.launch { repository.clearCalcHistory() } }
    fun toggleFavouriteTool(toolName: String) { viewModelScope.launch { repository.toggleFavouriteTool(toolName) } }

    fun addDebt(person: String, dir: DebtDirection, amount: Double, dueMillis: Long, note: String) {
        viewModelScope.launch { repository.addDebt(person, dir, amount, dueMillis, note) }
    }
    fun addDebtPayment(debt: DebtRecordEntity, payment: Double) {
        viewModelScope.launch { repository.addDebtPayment(debt, payment) }
    }
    fun settleDebt(debt: DebtRecordEntity) { viewModelScope.launch { repository.settleDebt(debt) } }
    fun deleteDebt(id: Long) { viewModelScope.launch { repository.deleteDebt(id) } }

    fun updateChallengeConfig(mode: String, base: Double, linkedGoalId: Long) {
        viewModelScope.launch { repository.updateChallengeConfig(mode, base, linkedGoalId) }
    }

    fun toggleChallengeStep(step: Int, amount: Double) {
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            val totalCells = if (prefs.challengeMode == "52_WEEK") 52 else 30
            val current = prefs.challengeCompletedDays.toMutableSet()
            val added = if (step in current) {
                current.remove(step); false
            } else {
                current.add(step); true
            }
            repository.setChallengeCompletedDays(current)
            if (added) {
                if (prefs.challengeLinkedGoalId > 0L) {
                    val goal = uiState.value.savingsGoals.firstOrNull { it.id == prefs.challengeLinkedGoalId }
                    if (goal != null) repository.depositToSavingsGoal(goal, amount)
                }
                if (current.count { it in 1..totalCells } == totalCells) {
                    goalCelebrationTickFlow.value += 1
                }
            }
        }
    }

    fun addRecurringRule(title: String, amount: Double, type: TransactionType, category: String, freq: RepeatFrequency, nextMillis: Long) {
        viewModelScope.launch { repository.addRecurringRule(title, amount, type, category, freq, nextMillis) }
    }

    fun createEmiRecurringRule(amount: Double, title: String) {
        val nextMonth = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        viewModelScope.launch {
            repository.addRecurringRule(
                title = title,
                amount = amount,
                type = TransactionType.EXPENSE,
                category = "Bills",
                frequency = RepeatFrequency.MONTHLY,
                nextRunMillis = nextMonth
            )
        }
    }

    fun toggleRecurringPause(rule: RecurringRuleEntity) {
        viewModelScope.launch { repository.updateRecurringRule(rule.copy(isPaused = !rule.isPaused)) }
    }
    fun deleteRecurringRule(id: Long) { viewModelScope.launch { repository.deleteRecurringRule(id) } }

    // Motion & Effects
    fun setEffectsLevel(level: EffectsLevel) { viewModelScope.launch { repository.setEffectsLevel(level) } }
    fun setReduceMotion(reduce: Boolean) {
        setEffectsLevel(if (reduce) EffectsLevel.OFF else EffectsLevel.FULL)
    }
    fun setSoundEffectsEnabled(enabled: Boolean) { viewModelScope.launch { repository.setSoundEffectsEnabled(enabled) } }

    // Export / Backup / Restore / Integrity
    fun buildCsvExport(): String = BackupSerializer.toCsv(uiState.value.transactions)
    fun buildJsonBackup(): String {
        val state = uiState.value
        return BackupSerializer.toJson(
            transactions = state.transactions + state.recycleBinTransactions,
            goals = state.savingsGoals,
            bills = state.billReminders,
            debts = state.debts,
            recurringRules = state.recurringRules,
            prefs = state.preferences
        )
    }

    fun restoreJsonBackup(rawJson: String): Boolean {
        val payload = BackupSerializer.fromJson(rawJson) ?: return false
        viewModelScope.launch { repository.restoreFromBackup(payload) }
        return true
    }

    fun restoreLatestAutoBackup(onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.restoreLatestAutoBackup(getApplication())
            onResult(ok)
        }
    }

    fun checkAndRepairData(onResult: (DataIntegrityReport) -> Unit = {}) {
        viewModelScope.launch {
            val report = repository.checkAndRepairData()
            integrityReportFlow.value = report
            onResult(report)
        }
    }

    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { repository.setThemeMode(mode) } }
    fun setLanguage(language: AppLanguage) { viewModelScope.launch { repository.setLanguage(language) } }
    fun setPin(pin: String) { viewModelScope.launch { repository.setPin(pin) } }
    fun disablePin() {
        viewModelScope.launch {
            repository.disablePin()
            isAppLockedFlow.value = false
            pinLockoutUntilFlow.value = 0L
        }
    }
    fun updateUserName(name: String) { viewModelScope.launch { repository.updateUserName(name) } }
    fun clearAllData() { viewModelScope.launch { repository.clearAllData() } }
    fun loadSampleDataOnce() { viewModelScope.launch { repository.loadSampleDataOnce() } }

    // Multi-Profile Actions
    fun createProfile(
        name: String,
        roleTag: String = "",
        avatarColorIndex: Int = 0,
        pin: String? = null,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createProfile(
                name = name,
                roleTag = roleTag,
                avatarColorIndex = avatarColorIndex,
                pin = pin,
                switchImmediately = true
            )
            undoTimerJob?.cancel()
            undoSnapshotFlow.value = null
            autoAddedRecurringFlow.value = emptyList()
            isAppLockedFlow.value = false
            pinErrorFlow.value = null
            pinLockoutUntilFlow.value = 0L
            onCreated(id)
        }
    }

    fun switchProfile(profileId: Long, onSwitched: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.switchProfile(profileId)
            if (ok) {
                undoTimerJob?.cancel()
                undoSnapshotFlow.value = null
                calendarMonthOffsetFlow.value = 0
                statsRangeOffsetFlow.value = 0
                isAppLockedFlow.value = false
                pinErrorFlow.value = null
                pinLockoutUntilFlow.value = 0L
                val auto = repository.processDueRecurringRules()
                autoAddedRecurringFlow.value = auto
            }
            onSwitched(ok)
        }
    }

    fun updateProfileDetails(profileId: Long, name: String, roleTag: String, avatarColorIndex: Int) {
        viewModelScope.launch {
            repository.updateProfileDetails(profileId, name, roleTag, avatarColorIndex)
        }
    }

    fun deleteProfile(profileId: Long, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.deleteProfile(profileId)
            if (ok) {
                undoTimerJob?.cancel()
                undoSnapshotFlow.value = null
                isAppLockedFlow.value = false
                pinErrorFlow.value = null
            }
            onResult(ok)
        }
    }

    fun verifyProfilePin(profile: UserProfileEntity, enteredPin: String): Boolean =
        repository.verifyProfilePin(profile, enteredPin)

    private data class ComputedStatsSummary(
        val title: String,
        val income: Double,
        val expense: Double,
        val net: Double,
        val avgPerDay: Double,
        val topCategory: String?,
        val bars: List<ProfitBarPoint>,
        val highlights: ProfitHighlights,
        val categoryBreakdown: List<CategorySpendSlice>
    )

    private fun buildStatsSummary(
        txs: List<TransactionEntity>,
        range: StatsRange,
        offset: Int,
        language: AppLanguage,
        profitIncomeTypes: Set<TransactionType>,
        expenseTypes: Set<TransactionType>
    ): ComputedStatsSummary {
        val locale = if (language == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
        val nowCal = Calendar.getInstance()
        val bars = mutableListOf<ProfitBarPoint>()
        var periodStartMillis = 0L
        var periodEndMillis = 0L
        val title: String
        val elapsedDaysForAvg: Int

        when (range) {
            StatsRange.WEEK -> {
                val endCal = (nowCal.clone() as Calendar).apply {
                    add(Calendar.WEEK_OF_YEAR, offset)
                    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
                }
                val startCal = (endCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -6)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                periodStartMillis = startCal.timeInMillis
                periodEndMillis = endCal.timeInMillis + 1L
                val titleFmt = SimpleDateFormat("dd MMM", locale)
                val rawTitle = "${titleFmt.format(startCal.time)} – ${titleFmt.format(endCal.time)}"
                title = if (language == AppLanguage.BENGALI) toBengaliDigits(rawTitle) else rawTitle
                elapsedDaysForAvg = 7

                val dayLabelFmt = SimpleDateFormat("EEE", locale)
                val fullFmt = SimpleDateFormat("dd MMM", locale)
                var runningNet = 0.0
                for (i in 0 until 7) {
                    val dCal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }
                    val dStart = dCal.timeInMillis
                    val dEnd = dStart + 86_400_000L
                    val inDay = txs.filter { it.timestampMillis in dStart until dEnd }
                    val inc = inDay.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
                    val exp = inDay.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
                    val net = inc - exp
                    runningNet += net
                    val isToday = dCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                        dCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
                    val detailRaw = fullFmt.format(dCal.time)
                    bars.add(
                        ProfitBarPoint(
                            label = dayLabelFmt.format(dCal.time),
                            detailDateLabel = if (language == AppLanguage.BENGALI) toBengaliDigits(detailRaw) else detailRaw,
                            income = inc,
                            expense = exp,
                            net = net,
                            cumulativeNet = runningNet,
                            isToday = isToday
                        )
                    )
                }
            }

            StatsRange.MONTH -> {
                val monthCal = (nowCal.clone() as Calendar).apply {
                    add(Calendar.MONTH, offset)
                    set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                periodStartMillis = monthCal.timeInMillis
                val endCal = (monthCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                periodEndMillis = endCal.timeInMillis
                val rawTitle = SimpleDateFormat("MMMM yyyy", locale).format(monthCal.time)
                title = if (language == AppLanguage.BENGALI) toBengaliDigits(rawTitle) else rawTitle

                val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val todayDom = nowCal.get(Calendar.DAY_OF_MONTH)
                val isCurrentMonth = offset == 0
                elapsedDaysForAvg = if (isCurrentMonth) todayDom.coerceAtLeast(1) else daysInMonth

                val incBuckets = DoubleArray(daysInMonth)
                val expBuckets = DoubleArray(daysInMonth)
                val txCal = Calendar.getInstance()
                for (tx in txs) {
                    if (tx.timestampMillis in periodStartMillis until periodEndMillis) {
                        txCal.timeInMillis = tx.timestampMillis
                        val d = txCal.get(Calendar.DAY_OF_MONTH) - 1
                        if (d in 0 until daysInMonth) {
                            if (tx.type in profitIncomeTypes) incBuckets[d] += tx.amount
                            else if (tx.type in expenseTypes && !tx.category.equals("Savings", ignoreCase = true)) expBuckets[d] += tx.amount
                        }
                    }
                }
                val shortMonth = SimpleDateFormat("MMM", locale).format(monthCal.time)
                var runningNet = 0.0
                for (d in 0 until daysInMonth) {
                    val dom = d + 1
                    val net = incBuckets[d] - expBuckets[d]
                    runningNet += net
                    val domStr = if (language == AppLanguage.BENGALI) toBengaliDigits(dom.toString()) else dom.toString()
                    bars.add(
                        ProfitBarPoint(
                            label = domStr,
                            detailDateLabel = "$domStr $shortMonth",
                            income = incBuckets[d],
                            expense = expBuckets[d],
                            net = net,
                            cumulativeNet = runningNet,
                            isToday = isCurrentMonth && dom == todayDom
                        )
                    )
                }
            }

            StatsRange.YEAR -> {
                val yearCal = (nowCal.clone() as Calendar).apply {
                    add(Calendar.YEAR, offset)
                    set(Calendar.MONTH, Calendar.JANUARY)
                    set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                periodStartMillis = yearCal.timeInMillis
                val endCal = (yearCal.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
                periodEndMillis = endCal.timeInMillis
                val rawTitle = yearCal.get(Calendar.YEAR).toString()
                title = if (language == AppLanguage.BENGALI) toBengaliDigits(rawTitle) else rawTitle
                elapsedDaysForAvg = if (offset == 0) nowCal.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1) else 365

                val monthFmt = SimpleDateFormat("MMM", locale)
                val fullMonthFmt = SimpleDateFormat("MMMM yyyy", locale)
                var runningNet = 0.0
                for (m in 0 until 12) {
                    val mStartCal = (yearCal.clone() as Calendar).apply { set(Calendar.MONTH, m) }
                    val mStart = mStartCal.timeInMillis
                    val mEnd = (mStartCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
                    val inMonth = txs.filter { it.timestampMillis in mStart until mEnd }
                    val inc = inMonth.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
                    val exp = inMonth.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
                    val net = inc - exp
                    runningNet += net
                    val detailRaw = fullMonthFmt.format(mStartCal.time)
                    bars.add(
                        ProfitBarPoint(
                            label = monthFmt.format(mStartCal.time),
                            detailDateLabel = if (language == AppLanguage.BENGALI) toBengaliDigits(detailRaw) else detailRaw,
                            income = inc,
                            expense = exp,
                            net = net,
                            cumulativeNet = runningNet,
                            isToday = offset == 0 && m == nowCal.get(Calendar.MONTH)
                        )
                    )
                }
            }
        }

        val periodTxs = txs.filter { it.timestampMillis in periodStartMillis until periodEndMillis }
        val periodIncome = periodTxs.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
        val periodExpList = periodTxs.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }
        val periodExpense = periodExpList.sumOf { it.amount }
        val periodNet = periodIncome - periodExpense
        val catBreakdown = buildCategoryBreakdown(periodExpList)

        val activeBars = bars.filter { it.income > 0 || it.expense > 0 }
        val bestBar = activeBars.maxByOrNull { it.net }
        val worstBar = activeBars.minByOrNull { it.net }
        val highlights = ProfitHighlights(
            totalNet = periodNet,
            bestLabel = bestBar?.detailDateLabel,
            bestNet = bestBar?.net ?: 0.0,
            worstLabel = worstBar?.detailDateLabel,
            worstNet = worstBar?.net ?: 0.0,
            avgDailyNet = periodNet / elapsedDaysForAvg.coerceAtLeast(1),
            profitDays = activeBars.count { it.net > 0.0 },
            lossDays = activeBars.count { it.net < 0.0 }
        )

        return ComputedStatsSummary(
            title = title,
            income = periodIncome,
            expense = periodExpense,
            net = periodNet,
            avgPerDay = periodExpense / elapsedDaysForAvg.coerceAtLeast(1),
            topCategory = catBreakdown.firstOrNull()?.category,
            bars = bars.take(62),
            highlights = highlights,
            categoryBreakdown = catBreakdown
        )
    }

    private fun buildCalendarMonthReport(
        txs: List<TransactionEntity>,
        bills: List<BillReminderEntity>,
        monthOffset: Int,
        language: AppLanguage,
        profitIncomeTypes: Set<TransactionType>,
        expenseTypes: Set<TransactionType>
    ): CalendarMonthReport {
        val locale = if (language == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
        val nowCal = Calendar.getInstance()
        val monthCal = (nowCal.clone() as Calendar).apply {
            add(Calendar.MONTH, monthOffset)
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val rawTitle = SimpleDateFormat("MMMM yyyy", locale).format(monthCal.time)
        val title = if (language == AppLanguage.BENGALI) toBengaliDigits(rawTitle) else rawTitle
        val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstColOffset = (monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val monthStart = monthCal.timeInMillis
        val monthEnd = (monthCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis

        val monthTxs = txs.filter { it.timestampMillis in monthStart until monthEnd }
        val groupedByDay = Array(daysInMonth) { mutableListOf<TransactionEntity>() }
        val txCal = Calendar.getInstance()
        for (tx in monthTxs) {
            txCal.timeInMillis = tx.timestampMillis
            val idx = txCal.get(Calendar.DAY_OF_MONTH) - 1
            if (idx in 0 until daysInMonth) groupedByDay[idx].add(tx)
        }

        val todayDom = if (monthOffset == 0) nowCal.get(Calendar.DAY_OF_MONTH) else null
        val days = (1..daysInMonth).map { dom ->
            val dayTxs = groupedByDay[dom - 1]
            val dayInc = dayTxs.filter { it.type in profitIncomeTypes }.sumOf { it.amount }
            val dayExp = dayTxs.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
            val dayCal = (monthCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, dom)
                set(Calendar.HOUR_OF_DAY, 12)
            }
            val dueHere = bills.filter { it.dueDayOfMonth.coerceAtMost(daysInMonth) == dom }
            CalendarDaySummary(
                dayOfMonth = dom,
                timestampMillis = dayCal.timeInMillis,
                income = dayInc,
                expense = dayExp,
                net = dayInc - dayExp,
                billsDue = dueHere,
                transactions = dayTxs
            )
        }

        val activeDays = days.filter { it.income > 0 || it.expense > 0 }
        val best = activeDays.maxByOrNull { it.net }
        val worst = activeDays.minByOrNull { it.net }
        val monthInc = days.sumOf { it.income }
        val monthExp = days.sumOf { it.expense }

        return CalendarMonthReport(
            monthOffset = monthOffset,
            monthTitle = title,
            firstDayColumnOffset = firstColOffset,
            daysInMonth = daysInMonth,
            todayDayOfMonth = todayDom,
            monthIncome = monthInc,
            monthExpenses = monthExp,
            monthNet = monthInc - monthExp,
            bestDay = best?.dayOfMonth,
            bestNet = best?.net ?: 0.0,
            worstDay = worst?.dayOfMonth,
            worstNet = worst?.net ?: 0.0,
            days = days
        )
    }

    private fun buildLast6Months(
        txs: List<TransactionEntity>,
        baseOffset: Int,
        lang: AppLanguage,
        incomeTypes: Set<TransactionType>,
        expenseTypes: Set<TransactionType>
    ): List<SixMonthFlowPoint> {
        val locale = if (lang == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
        val fmt = SimpleDateFormat("MMM", locale)
        val list = mutableListOf<SixMonthFlowPoint>()
        for (i in 5 downTo 0) {
            val c = Calendar.getInstance().apply {
                add(Calendar.MONTH, baseOffset - i)
                set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val start = c.timeInMillis
            val label = fmt.format(c.time)
            c.add(Calendar.MONTH, 1)
            val end = c.timeInMillis
            val inMonth = txs.filter { it.timestampMillis in start until end }
            val inc = inMonth.filter { it.type in incomeTypes }.sumOf { it.amount }
            val exp = inMonth.filter { it.type in expenseTypes && !it.category.equals("Savings", ignoreCase = true) }.sumOf { it.amount }
            list.add(SixMonthFlowPoint(monthLabel = label, income = inc, expense = exp))
        }
        return list
    }

    private fun buildCategoryBreakdown(expenses: List<TransactionEntity>): List<CategorySpendSlice> {
        val total = expenses.sumOf { it.amount }
        if (total <= 0.0) return emptyList()
        return expenses.groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CategorySpendSlice(category = cat, amount = sum, fraction = (sum / total).toFloat().coerceIn(0f, 1f))
            }
            .sortedByDescending { it.amount }
    }
}
