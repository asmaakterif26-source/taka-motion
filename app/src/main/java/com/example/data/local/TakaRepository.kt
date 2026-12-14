package com.example.data.local

import android.content.Context
import com.example.utils.BackupPayload
import com.example.utils.BackupSerializer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class DataIntegrityReport(
    val activeTransactionCount: Int,
    val recycleBinCount: Int,
    val repairedCount: Int,
    val purgedBinCount: Int,
    val computedBalance: Double,
    val isHealthy: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class TakaRepository(
    private val dao: TakaDao,
    private val prefsRepo: UserPreferencesRepository
) {
    val profiles: Flow<List<UserProfileEntity>> = dao.observeProfiles()
    val preferences: Flow<UserPreferences> = prefsRepo.preferencesFlow

    private val activeProfileIdFlow: Flow<Long> = prefsRepo.preferencesFlow
        .map { it.activeProfileId }
        .distinctUntilChanged()

    val transactions: Flow<List<TransactionEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeTransactions(pid)
    }
    val recycleBinTransactions: Flow<List<TransactionEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeRecycleBinTransactions(pid)
    }
    val savingsGoals: Flow<List<SavingsGoalEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeSavingsGoals(pid)
    }
    val billReminders: Flow<List<BillReminderEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeBillReminders(pid)
    }
    val debts: Flow<List<DebtRecordEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeDebts(pid)
    }
    val recurringRules: Flow<List<RecurringRuleEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        dao.observeRecurringRules(pid)
    }

    private suspend fun currentProfileId(): Long =
        prefsRepo.preferencesFlow.first().activeProfileId.coerceAtLeast(1L)

    /** Never auto-seeds fake data; ensures default profile exists cleanly at ৳0. */
    suspend fun ensureInitialized() {
        val prefs = prefsRepo.preferencesFlow.first()
        if (!prefs.hasSeededInitialData) {
            prefsRepo.markSeeded(isDemo = false)
        }
        val existingProfiles = dao.getProfilesOnce()
        if (existingProfiles.isEmpty()) {
            val defaultProfile = UserProfileEntity(
                id = 1L,
                name = prefs.userName.ifBlank { "My Wallet" },
                roleTag = "",
                avatarColorIndex = 0,
                pinEnabled = prefs.pinEnabled,
                pinHash = prefs.pinHash
            )
            dao.insertProfile(defaultProfile)
            prefsRepo.setActiveProfile(
                profileId = 1L,
                profileName = defaultProfile.name,
                pinEnabled = defaultProfile.pinEnabled,
                pinHash = defaultProfile.pinHash
            )
        } else {
            val active = existingProfiles.firstOrNull { it.id == prefs.activeProfileId }
            if (active == null) {
                val fallback = existingProfiles.first()
                prefsRepo.setActiveProfile(
                    profileId = fallback.id,
                    profileName = fallback.name,
                    pinEnabled = fallback.pinEnabled,
                    pinHash = fallback.pinHash
                )
            } else if (active.id == 1L && prefs.pinEnabled && !active.pinEnabled && prefs.pinHash.isNotEmpty()) {
                // Preserve pre-upgrade PIN on Profile 1
                dao.updateProfile(active.copy(name = prefs.userName.ifBlank { active.name }, pinEnabled = true, pinHash = prefs.pinHash))
            }
        }
        purgeExpiredRecycleBin()
    }

    suspend fun createProfile(
        name: String,
        roleTag: String = "",
        avatarColorIndex: Int = 0,
        pin: String? = null,
        switchImmediately: Boolean = true
    ): Long {
        ensureInitialized()
        val cleanName = name.trim().ifEmpty { "Profile" }
        val cleanRole = roleTag.trim()
        val cleanPin = pin?.trim().orEmpty()
        val hasPin = cleanPin.length == 4 && cleanPin.all { it.isDigit() }
        val pinHash = if (hasPin) prefsRepo.hashPinForProfile(cleanPin) else ""
        val newId = dao.insertProfile(
            UserProfileEntity(
                name = cleanName,
                roleTag = cleanRole,
                avatarColorIndex = avatarColorIndex.coerceIn(0, 5),
                pinEnabled = hasPin,
                pinHash = pinHash
            )
        )
        if (switchImmediately) {
            prefsRepo.setActiveProfile(
                profileId = newId,
                profileName = cleanName,
                pinEnabled = hasPin,
                pinHash = pinHash
            )
        }
        return newId
    }

    suspend fun switchProfile(profileId: Long): Boolean {
        val target = dao.getProfileById(profileId) ?: return false
        prefsRepo.setActiveProfile(
            profileId = target.id,
            profileName = target.name,
            pinEnabled = target.pinEnabled,
            pinHash = target.pinHash
        )
        return true
    }

    suspend fun updateProfileDetails(
        profileId: Long,
        name: String,
        roleTag: String,
        avatarColorIndex: Int
    ) {
        val existing = dao.getProfileById(profileId) ?: return
        val cleanName = name.trim().ifEmpty { existing.name }
        val updated = existing.copy(
            name = cleanName,
            roleTag = roleTag.trim(),
            avatarColorIndex = avatarColorIndex.coerceIn(0, 5)
        )
        dao.updateProfile(updated)
        if (currentProfileId() == profileId) {
            prefsRepo.updateUserName(cleanName)
        }
    }

    suspend fun deleteProfile(profileId: Long): Boolean {
        val all = dao.getProfilesOnce()
        if (all.size <= 1) return false
        if (all.none { it.id == profileId }) return false

        dao.deleteAllTransactionsForProfile(profileId)
        dao.deleteAllSavingsGoalsForProfile(profileId)
        dao.deleteAllBillRemindersForProfile(profileId)
        dao.deleteAllDebtsForProfile(profileId)
        dao.deleteAllRecurringRulesForProfile(profileId)
        dao.deleteProfileById(profileId)
        prefsRepo.clearScopedProfileData(profileId)

        if (currentProfileId() == profileId) {
            val next = dao.getProfilesOnce().firstOrNull()
            if (next != null) {
                prefsRepo.setActiveProfile(
                    profileId = next.id,
                    profileName = next.name,
                    pinEnabled = next.pinEnabled,
                    pinHash = next.pinHash
                )
            }
        }
        return true
    }

    fun verifyProfilePin(profile: UserProfileEntity, enteredPin: String): Boolean {
        if (!profile.pinEnabled || profile.pinHash.isEmpty()) return true
        return prefsRepo.verifyPin(enteredPin, profile.pinHash)
    }

    /** Optional clearly-labelled sample data loadable once by explicit user action (for active profile only). */
    suspend fun loadSampleDataOnce() {
        val pid = currentProfileId()
        dao.deleteAllTransactionsForProfile(pid)
        dao.deleteAllSavingsGoalsForProfile(pid)
        dao.deleteAllBillRemindersForProfile(pid)
        dao.deleteAllDebtsForProfile(pid)
        dao.deleteAllRecurringRulesForProfile(pid)
        seedSampleDataInternal(pid)
        prefsRepo.setDemoLoaded(true)
    }

    suspend fun clearAllData() {
        val pid = currentProfileId()
        dao.deleteAllTransactionsForProfile(pid)
        dao.deleteAllSavingsGoalsForProfile(pid)
        dao.deleteAllBillRemindersForProfile(pid)
        dao.deleteAllDebtsForProfile(pid)
        dao.deleteAllRecurringRulesForProfile(pid)
        if (pid == 1L) {
            dao.deleteAllSubscriptions()
            dao.clearChatMessages()
        }
        prefsRepo.setDemoLoaded(false)
    }

    suspend fun restoreFromBackup(payload: BackupPayload) {
        val pid = currentProfileId()
        dao.deleteAllTransactionsForProfile(pid)
        dao.deleteAllSavingsGoalsForProfile(pid)
        dao.deleteAllBillRemindersForProfile(pid)
        dao.deleteAllDebtsForProfile(pid)
        dao.deleteAllRecurringRulesForProfile(pid)
        if (payload.transactions.isNotEmpty()) dao.insertTransactions(payload.transactions.map { it.copy(profileId = pid) })
        if (payload.goals.isNotEmpty()) dao.insertSavingsGoals(payload.goals.map { it.copy(profileId = pid) })
        if (payload.bills.isNotEmpty()) dao.insertBillReminders(payload.bills.map { it.copy(profileId = pid) })
        if (payload.debts.isNotEmpty()) dao.insertDebts(payload.debts.map { it.copy(profileId = pid) })
        if (payload.recurringRules.isNotEmpty()) dao.insertRecurringRules(payload.recurringRules.map { it.copy(profileId = pid) })
        if (payload.categoryBudgets.isNotEmpty()) prefsRepo.replaceCategoryBudgets(payload.categoryBudgets)
        if (payload.favouriteTools.isNotEmpty()) prefsRepo.setFavouriteTools(payload.favouriteTools)
        payload.userName?.let { updateUserName(it) }
        payload.language?.let { prefsRepo.setLanguage(it) }
        payload.themeMode?.let { prefsRepo.setThemeMode(it) }
        payload.effectsLevel?.let { prefsRepo.setEffectsLevel(it) }
        prefsRepo.setDemoLoaded(false)
    }

    /** Automatic daily encrypted/private app-storage backup, retaining latest 7 files per active profile. */
    suspend fun performDailyAutoBackupIfNeeded(context: Context, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val prefs = prefsRepo.preferencesFlow.first()
        val pid = prefs.activeProfileId.coerceAtLeast(1L)
        if (nowMillis - prefs.lastAutoBackupMillis < 24L * 3_600_000L) return false
        val txs = dao.getAllTransactionsRawOnce(pid)
        val goals = dao.getSavingsGoalsOnce(pid)
        val bills = dao.getBillRemindersOnce(pid)
        val debts = dao.getDebtsOnce(pid)
        val rules = dao.getRecurringRulesOnce(pid)
        if (txs.isEmpty() && goals.isEmpty() && bills.isEmpty() && debts.isEmpty() && rules.isEmpty()) {
            return false
        }
        return runCatching {
            val dir = File(context.filesDir, "auto_backups/profile_$pid").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
            val file = File(dir, "taka_motion_auto_$stamp.json")
            val json = BackupSerializer.toJson(txs, goals, bills, debts, rules, prefs)
            file.writeText(json)
            val existing = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
                ?.sortedByDescending { it.lastModified() }
                .orEmpty()
            existing.drop(7).forEach { it.delete() }
            prefsRepo.setLastAutoBackupMillis(nowMillis)
            true
        }.getOrDefault(false)
    }

    suspend fun restoreLatestAutoBackup(context: Context): Boolean {
        val pid = currentProfileId()
        val profileDir = File(context.filesDir, "auto_backups/profile_$pid")
        val legacyDir = File(context.filesDir, "auto_backups")
        val latest = profileDir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.maxByOrNull { it.lastModified() }
            ?: (if (pid == 1L) {
                legacyDir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
                    ?.maxByOrNull { it.lastModified() }
            } else null)
            ?: return false
        val raw = runCatching { latest.readText() }.getOrNull() ?: return false
        val payload = BackupSerializer.fromJson(raw) ?: return false
        restoreFromBackup(payload)
        return true
    }

    /** Verifies math & data integrity across active profile tables and repairs malformed entries. */
    suspend fun checkAndRepairData(): DataIntegrityReport {
        val pid = currentProfileId()
        val all = dao.getAllTransactionsRawOnce(pid)
        var repaired = 0
        for (tx in all) {
            if (!tx.amount.isFinite() || tx.amount <= 0.0 || tx.title.isBlank()) {
                dao.deleteTransactionById(tx.id)
                repaired++
            }
        }
        val purged = purgeExpiredRecycleBin()
        val active = dao.getActiveTransactionsOnce(pid)
        val bin = dao.getAllTransactionsRawOnce(pid).count { it.deletedAtMillis != null }
        val balance = active.sumOf { tx ->
            when (tx.type) {
                TransactionType.ADD_MONEY, TransactionType.INCOME, TransactionType.TRANSFER_IN -> tx.amount
                TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> -tx.amount
            }
        }
        return DataIntegrityReport(
            activeTransactionCount = active.size,
            recycleBinCount = bin,
            repairedCount = repaired,
            purgedBinCount = purged,
            computedBalance = balance,
            isHealthy = true
        )
    }

    /** Executes due recurring transaction rules for the active profile up to [nowMillis]. */
    suspend fun processDueRecurringRules(nowMillis: Long = System.currentTimeMillis()): List<TransactionEntity> {
        val pid = currentProfileId()
        val activeRules = dao.getActiveRecurringRules(pid)
        val autoAdded = mutableListOf<TransactionEntity>()
        for (rule in activeRules) {
            var nextRun = rule.nextRunMillis
            var cycles = 0
            while (nextRun <= nowMillis && cycles < 6) {
                val tx = TransactionEntity(
                    title = rule.title,
                    amount = rule.amount,
                    type = rule.type,
                    category = rule.category,
                    note = "Auto recurring (${rule.frequency.name.lowercase()})",
                    referenceCode = "TM-REC${Random.nextInt(1000, 9999)}",
                    denominationHint = nearestDenomination(rule.amount),
                    timestampMillis = nextRun,
                    profileId = pid
                )
                val insertedId = dao.insertTransaction(tx)
                autoAdded += tx.copy(id = insertedId)
                nextRun = advanceMillis(nextRun, rule.frequency)
                cycles++
            }
            if (cycles > 0) {
                dao.updateRecurringRule(rule.copy(nextRunMillis = nextRun))
            }
        }
        return autoAdded
    }

    private fun advanceMillis(fromMillis: Long, frequency: RepeatFrequency): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = fromMillis }
        when (frequency) {
            RepeatFrequency.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            RepeatFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            RepeatFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
        }
        return cal.timeInMillis
    }

    suspend fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        note: String = "",
        counterparty: String = "",
        denominationHint: Int? = null,
        timestampMillis: Long = System.currentTimeMillis()
    ): Long {
        val pid = currentProfileId()
        val prefix = if (type == TransactionType.ADD_MONEY) "TM-ADD" else "TM-"
        val ref = "$prefix${Random.nextInt(100000, 999999)}"
        return dao.insertTransaction(
            TransactionEntity(
                title = title.trim(),
                amount = amount,
                type = type,
                category = category,
                note = note.trim(),
                counterparty = counterparty.trim(),
                referenceCode = ref,
                denominationHint = denominationHint ?: nearestDenomination(amount),
                timestampMillis = timestampMillis,
                profileId = pid
            )
        )
    }

    suspend fun updateTransaction(transaction: TransactionEntity) = dao.updateTransaction(transaction)

    suspend fun deleteTransaction(id: Long, nowMillis: Long = System.currentTimeMillis()) {
        dao.softDeleteTransaction(id, nowMillis)
        purgeExpiredRecycleBin(nowMillis)
    }

    suspend fun restoreTransactionFromBin(id: Long) = dao.restoreTransactionFromBin(id)

    suspend fun permanentlyDeleteTransaction(id: Long) = dao.deleteTransactionById(id)

    suspend fun emptyRecycleBin() = dao.emptyRecycleBin(currentProfileId())

    suspend fun purgeExpiredRecycleBin(nowMillis: Long = System.currentTimeMillis()): Int {
        val cutoff = nowMillis - 30L * 86_400_000L
        return dao.purgeExpiredRecycleBin(cutoff, currentProfileId())
    }

    suspend fun addSavingsGoal(name: String, targetAmount: Double, initialSaved: Double, iconKey: String): Long {
        val pid = currentProfileId()
        return dao.insertSavingsGoal(
            SavingsGoalEntity(name = name, targetAmount = targetAmount, savedAmount = initialSaved, iconKey = iconKey, profileId = pid)
        )
    }

    /** Returns true if this deposit caused the goal to reach 100% for the first time. */
    suspend fun depositToSavingsGoal(goal: SavingsGoalEntity, amount: Double): Boolean {
        val wasComplete = goal.savedAmount >= goal.targetAmount
        val newSaved = (goal.savedAmount + amount).coerceAtMost(goal.targetAmount * 3)
        val isNowComplete = newSaved >= goal.targetAmount
        dao.updateSavingsGoal(goal.copy(savedAmount = newSaved))
        addTransaction(
            title = goal.name,
            amount = amount,
            type = TransactionType.EXPENSE,
            category = "Savings",
            note = "Goal contribution",
            denominationHint = nearestDenomination(amount)
        )
        return !wasComplete && isNowComplete
    }

    /** Withdraws from a Goal and returns funds to active Wallet Balance without inflating Income/Profit. */
    suspend fun withdrawFromSavingsGoal(goal: SavingsGoalEntity, amount: Double): Boolean {
        val safeWithdraw = amount.coerceIn(0.0, goal.savedAmount)
        if (safeWithdraw <= 0.0) return false
        dao.updateSavingsGoal(goal.copy(savedAmount = (goal.savedAmount - safeWithdraw).coerceAtLeast(0.0)))
        addTransaction(
            title = goal.name,
            amount = safeWithdraw,
            type = TransactionType.ADD_MONEY,
            category = "Savings",
            note = "Goal withdrawal",
            denominationHint = nearestDenomination(safeWithdraw)
        )
        return true
    }

    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = dao.updateSavingsGoal(goal)

    suspend fun deleteSavingsGoal(id: Long) = dao.deleteSavingsGoalById(id)

    suspend fun addBillReminder(name: String, amount: Double, dueDay: Int): Long {
        val pid = currentProfileId()
        return dao.insertBillReminder(
            BillReminderEntity(name = name, amount = amount, dueDayOfMonth = dueDay.coerceIn(1, 31), profileId = pid)
        )
    }

    suspend fun markBillPaid(bill: BillReminderEntity): Long {
        val ym = currentYearMonth()
        if (bill.lastPaidYearMonth == ym) return 0L
        dao.updateBillReminder(bill.copy(lastPaidYearMonth = ym))
        return addTransaction(
            title = bill.name,
            amount = bill.amount,
            type = TransactionType.EXPENSE,
            category = "Bills",
            note = "Bill reminder paid",
            denominationHint = nearestDenomination(bill.amount)
        )
    }

    suspend fun deleteBillReminder(id: Long) = dao.deleteBillReminderById(id)

    // Debts (Dena-Paona)
    suspend fun addDebt(person: String, dir: DebtDirection, amount: Double, dueMillis: Long, note: String): Long {
        val pid = currentProfileId()
        return dao.insertDebt(
            DebtRecordEntity(
                personName = person,
                direction = dir,
                totalAmount = amount,
                dueDateMillis = dueMillis,
                note = note,
                profileId = pid
            )
        )
    }

    suspend fun addDebtPayment(debt: DebtRecordEntity, payment: Double) {
        val nextPaid = (debt.paidAmount + payment).coerceAtMost(debt.totalAmount)
        val settled = nextPaid >= debt.totalAmount - 0.01
        dao.updateDebt(debt.copy(paidAmount = nextPaid, isSettled = settled))
    }

    suspend fun settleDebt(debt: DebtRecordEntity) {
        dao.updateDebt(debt.copy(paidAmount = debt.totalAmount, isSettled = true))
    }

    suspend fun deleteDebt(id: Long) = dao.deleteDebtById(id)

    // Recurring Rules
    suspend fun addRecurringRule(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        frequency: RepeatFrequency,
        nextRunMillis: Long
    ): Long {
        val pid = currentProfileId()
        return dao.insertRecurringRule(
            RecurringRuleEntity(
                title = title,
                amount = amount,
                type = type,
                category = category,
                frequency = frequency,
                nextRunMillis = nextRunMillis,
                profileId = pid
            )
        )
    }

    suspend fun updateRecurringRule(rule: RecurringRuleEntity) = dao.updateRecurringRule(rule)

    suspend fun deleteRecurringRule(id: Long) = dao.deleteRecurringRuleById(id)

    // Preferences Pass-throughs (syncing name & PIN with active profile)
    suspend fun setCategoryBudget(category: String, limit: Double) = prefsRepo.setCategoryBudget(category, limit)
    suspend fun pushCalcHistory(expression: String, result: String) = prefsRepo.pushCalcHistory(CalcHistoryEntry(expression, result))
    suspend fun clearCalcHistory() = prefsRepo.clearCalcHistory()
    suspend fun toggleFavouriteTool(toolName: String) = prefsRepo.toggleFavouriteTool(toolName)
    suspend fun updateChallengeConfig(mode: String, base: Double, goalId: Long) = prefsRepo.updateChallengeConfig(mode, base, goalId)
    suspend fun setChallengeCompletedDays(days: Set<Int>) = prefsRepo.setChallengeCompletedDays(days)
    suspend fun setEffectsLevel(level: EffectsLevel) = prefsRepo.setEffectsLevel(level)
    suspend fun setSoundEffectsEnabled(enabled: Boolean) = prefsRepo.setSoundEffectsEnabled(enabled)
    suspend fun completeOnboarding() = prefsRepo.completeOnboarding()
    suspend fun markOpeningIntroSeen() = prefsRepo.markOpeningIntroSeen()
    suspend fun setCoachMarksCompleted(completed: Boolean) = prefsRepo.setCoachMarksCompleted(completed)
    suspend fun setThemeMode(mode: ThemeMode) = prefsRepo.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = prefsRepo.setLanguage(language)

    suspend fun setPin(pin: String) {
        prefsRepo.setPin(pin)
        val pid = currentProfileId()
        val active = dao.getProfileById(pid)
        if (active != null) {
            dao.updateProfile(active.copy(pinEnabled = true, pinHash = prefsRepo.hashPinForProfile(pin)))
        }
    }

    suspend fun disablePin() {
        prefsRepo.disablePin()
        val pid = currentProfileId()
        val active = dao.getProfileById(pid)
        if (active != null) {
            dao.updateProfile(active.copy(pinEnabled = false, pinHash = ""))
        }
    }

    suspend fun recordFailedPinAttempt(): Long = prefsRepo.recordFailedPinAttempt()
    suspend fun resetPinAttempts() = prefsRepo.resetPinAttempts()

    suspend fun updateUserName(name: String) {
        val clean = name.trim().ifEmpty { "My Wallet" }
        prefsRepo.updateUserName(clean)
        val pid = currentProfileId()
        val active = dao.getProfileById(pid)
        if (active != null && active.name != clean) {
            dao.updateProfile(active.copy(name = clean))
        }
    }

    fun verifyPin(pin: String, storedHash: String): Boolean = prefsRepo.verifyPin(pin, storedHash)

    private suspend fun seedSampleDataInternal(profileId: Long) {
        val now = Calendar.getInstance()
        val todayMillis = System.currentTimeMillis()
        val day = 86_400_000L
        val seedTxs = mutableListOf<TransactionEntity>()

        fun dateDaysAgo(daysAgo: Int, hour: Int = 11): Long {
            val cal = (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 15)
            }
            return cal.timeInMillis.coerceAtMost(todayMillis)
        }

        // Clearly-labelled sample transactions covering Income, Add Money, Expense, Profit & Loss days
        seedTxs += TransactionEntity(
            title = "Opening Wallet Fund (Sample)",
            amount = 15000.0,
            type = TransactionType.ADD_MONEY,
            category = "Other",
            note = "Sample data",
            referenceCode = "TM-SMP01",
            denominationHint = 1000,
            timestampMillis = dateDaysAgo(25, 9)
        )
        seedTxs += TransactionEntity(
            title = "Monthly Salary (Sample)",
            amount = 48000.0,
            type = TransactionType.INCOME,
            category = "Salary",
            note = "Sample data",
            referenceCode = "TM-SMP02",
            denominationHint = 1000,
            timestampMillis = dateDaysAgo(18, 10)
        )
        seedTxs += TransactionEntity(
            title = "Freelance Design (Sample)",
            amount = 9500.0,
            type = TransactionType.INCOME,
            category = "Freelance",
            note = "Sample data",
            referenceCode = "TM-SMP03",
            denominationHint = 1000,
            timestampMillis = dateDaysAgo(5, 14)
        )
        seedTxs += TransactionEntity(
            title = "Grocery & Dining (Sample)",
            amount = 2400.0,
            type = TransactionType.EXPENSE,
            category = "Food",
            note = "Sample data",
            referenceCode = "TM-SMP04",
            denominationHint = 500,
            timestampMillis = dateDaysAgo(4, 18)
        )
        seedTxs += TransactionEntity(
            title = "House Rent (Sample)",
            amount = 14000.0,
            type = TransactionType.EXPENSE,
            category = "Bills",
            note = "Sample data",
            referenceCode = "TM-SMP05",
            denominationHint = 1000,
            timestampMillis = dateDaysAgo(3, 11)
        )
        seedTxs += TransactionEntity(
            title = "Shop Profit (Sample)",
            amount = 3200.0,
            type = TransactionType.INCOME,
            category = "Business",
            note = "Sample data",
            referenceCode = "TM-SMP06",
            denominationHint = 1000,
            timestampMillis = todayMillis - 3_600_000L
        )
        seedTxs += TransactionEntity(
            title = "Lunch & Rickshaw (Sample)",
            amount = 480.0,
            type = TransactionType.EXPENSE,
            category = "Food",
            note = "Sample data",
            referenceCode = "TM-SMP07",
            denominationHint = 500,
            timestampMillis = todayMillis - 1_800_000L
        )
        dao.insertTransactions(seedTxs.map { it.copy(profileId = profileId) })

        dao.insertSavingsGoals(
            listOf(
                SavingsGoalEntity(
                    name = "Emergency Fund (Sample)",
                    targetAmount = 50000.0,
                    savedAmount = 12000.0,
                    iconKey = "emergency",
                    createdAtMillis = todayMillis - 15 * day,
                    profileId = profileId
                )
            )
        )
        dao.insertBillReminders(
            listOf(
                BillReminderEntity(
                    name = "Home Wi-Fi (Sample)",
                    amount = 1200.0,
                    dueDayOfMonth = ((now.get(Calendar.DAY_OF_MONTH) + 2).coerceAtMost(28)),
                    lastPaidYearMonth = "",
                    profileId = profileId
                )
            )
        )
        dao.insertDebts(
            listOf(
                DebtRecordEntity(
                    personName = "Rahim Mia (Sample)",
                    direction = DebtDirection.TO_RECEIVE,
                    totalAmount = 2500.0,
                    paidAmount = 500.0,
                    dueDateMillis = todayMillis + 5 * day,
                    note = "Sample entry",
                    profileId = profileId
                )
            )
        )
        dao.insertRecurringRules(
            listOf(
                RecurringRuleEntity(
                    title = "Monthly Salary (Sample)",
                    amount = 48000.0,
                    type = TransactionType.INCOME,
                    category = "Salary",
                    frequency = RepeatFrequency.MONTHLY,
                    nextRunMillis = todayMillis + 25 * day,
                    profileId = profileId
                )
            )
        )
    }

    private fun nearestDenomination(amount: Double): Int? {
        val notes = listOf(1000, 500, 100, 50, 20, 10)
        return notes.firstOrNull { amount >= it }
    }

    companion object {
        fun currentYearMonth(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

        fun startOfTodayMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        fun startOfMonthMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
    }
}
