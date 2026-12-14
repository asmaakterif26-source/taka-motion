package com.example.localization

import com.example.data.local.AppLanguage
import com.example.data.local.TransactionType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

interface AppStrings {
    val appName: String
    val tagline: String
    val skipAnimation: String
    val loadingVault: String
    // Bottom Nav
    val navHome: String
    val navTransactions: String
    val navStatistics: String
    val navSavings: String
    val navProfile: String
    // Greetings & Home
    val goodMorning: String
    val goodAfternoon: String
    val goodEvening: String
    val totalBalance: String
    val totalIncome: String
    val totalExpenses: String
    val todaysTransactions: String
    val monthlySavings: String
    val thisMonth: String
    val addMoney: String
    val addIncome: String
    val addExpense: String
    val todayIncomeLabel: String
    val todayExpenseLabel: String
    val todayNetLabel: String
    val quickAmountLabel: String
    val recentTransactions: String
    val seeAll: String
    val noTxTitle: String
    val noTxHint: String
    val sampleDataBanner: String
    val loadSampleAction: String
    val removeSampleAction: String
    // Transactions & Calendar
    val allTransactions: String
    val searchTransactions: String
    val listTab: String
    val calendarTab: String
    val filterAll: String
    val filterIncome: String
    val filterExpense: String
    val todayLabel: String
    val yesterdayLabel: String
    val dateLabel: String
    val pickDateLabel: String
    val filterByDateLabel: String
    val clearDateFilterLabel: String
    val loadMoreButton: String
    val editTransaction: String
    val newTransaction: String
    val incomeWord: String
    val expenseWord: String
    val delete: String
    val deleteSure: String
    val movedToBinToast: String
    val save: String
    val cancel: String
    val confirmWord: String
    val undoWord: String
    val editWord: String
    val pauseWord: String
    val resumeWord: String
    val pausedLabel: String
    val titleLabel: String
    val amountLabel: String
    val categoryLabel: String
    val noteLabel: String
    val notePlaceholder: String
    val pickNotes: String
    val tapNoteHint: String
    val clear: String
    val notEnoughBalance: String
    val invalidAmountPositive: String
    val invalidAmountLimit: String
    val invalidAmountDecimals: String
    val profitWord: String
    val lossWord: String
    val bestDayLabel: String
    val worstDayLabel: String
    val addTxOnDateButton: String
    val billsDueLabel: String
    val noDayActivity: String
    // Statistics & Profit Graphs
    val monthlyReportTitle: String
    val statsTitle: String
    val netLabel: String
    val rangeWeek: String
    val rangeMonth: String
    val rangeYear: String
    val profitLossTitle: String
    val cumulativeLineLabel: String
    val avgDailyNetLabel: String
    val profitDaysLabel: String
    val lossDaysLabel: String
    val avgPerDay: String
    val topCategory: String
    val whereItWentTitle: String
    val last6MonthsTitle: String
    val noSpendingMonth: String
    val noDataPeriodHint: String
    // Savings
    val savingsTrackerTitle: String
    val goalsLabel: String
    val newGoal: String
    val editGoal: String
    val addDepositShort: String
    val withdrawShort: String
    val addToGoal: String
    val withdrawFromGoal: String
    val withdrawLimitError: String
    val savedAcrossAll: String
    val goalNameLabel: String
    val targetAmountLabel: String
    val ofWord: String
    val leftWord: String
    val completedLabel: String
    val goalCelebrationToast: String
    val goalWithdrawnToast: String
    val noGoalsTitle: String
    val noGoalsHint: String
    // Profile, Security, Effects, Crash Recovery
    val profileTitle: String
    val yourNameLabel: String
    val languageSection: String
    val themeSection: String
    val themeAuto: String
    val themeDark: String
    val themeLight: String
    val pinLockTitle: String
    val pinOn: String
    val pinOff: String
    val pinNote: String
    val turnOn: String
    val turnOff: String
    val changePin: String
    val enterPinTitle: String
    val enterCurrentPinTitle: String
    val createPinTitle: String
    val confirmPinTitle: String
    val wrongPinError: String
    val pinMismatchError: String
    val pinLockedOutMessage: String
    val sampleDataSection: String
    val sampleDataNote: String
    val replayIntro: String
    val replayGuideLabel: String
    val clearAllData: String
    val typeResetInstruction: String
    val typeResetMismatch: String
    val resetButtonLabel: String
    val profilesSectionTitle: String
    val profilesSectionDesc: String
    val switchProfileButton: String
    val addProfileButton: String
    val editProfileTitle: String
    val profileNameLabel: String
    val profileRoleLabel: String
    val profileColorLabel: String
    val profilePinToggleLabel: String
    val profilePinPlaceholder: String
    val profilePinInvalidError: String
    val activeProfileBadge: String
    val pinProtectedBadge: String
    val deleteProfileTitle: String
    val deleteProfileConfirm: String
    val profileSwitchedToast: String
    val profileCreatedToast: String
    val profileDeletedToast: String
    val enterPinForProfileTitle: String
    val profileRolePresets: List<String>
    val localOnlyNote: String
    val versionLine: String
    val backupSectionTitle: String
    val backupSectionNote: String
    val exportCsvButton: String
    val backupJsonButton: String
    val restoreJsonButton: String
    val autoBackupNote: String
    val exportSuccess: String
    val restoreSuccess: String
    val restoreFailed: String
    val motionSettingsTitle: String
    val effectsLevelLabel: String
    val effectsFull: String
    val effectsBalanced: String
    val effectsOff: String
    val soundEffectsLabel: String
    val batterySaverActiveNote: String
    val performanceGuardToast: String
    val crashRecoveryTitle: String
    val crashRecoveryDesc: String
    val goHomeButton: String
    val restoreAutoBackupButton: String
    // Smart Tools Hub + 10 Tools + Guide
    val smartToolsTitle: String
    val searchToolsPlaceholder: String
    val favouritesLabel: String
    val toolCalculator: String
    val toolCalculatorDesc: String
    val useAsExpense: String
    val useAsIncome: String
    val calcHistoryTitle: String
    val toolBudgetPlanner: String
    val toolBudgetPlannerDesc: String
    val totalBudgetLabel: String
    val totalSpentLabel: String
    val setLimitLabel: String
    val nearBudgetBadge: String
    val overBudgetBadge: String
    val toolLoanEmi: String
    val toolLoanEmiDesc: String
    val loanAmountLabel: String
    val yearlyRateLabel: String
    val tenureMonthsLabel: String
    val monthlyEmiLabel: String
    val totalInterestLabel: String
    val totalPayableLabel: String
    val principalWord: String
    val interestWord: String
    val logEmiExpenseButton: String
    val autoScheduleEmiButton: String
    val emiLoggedToast: String
    val emiRuleCreatedToast: String
    val toolBillReminders: String
    val toolBillRemindersDesc: String
    val addBillButton: String
    val billNameLabel: String
    val dueDayLabel: String
    val markPaidButton: String
    val paidStatus: String
    val dueTodayStatus: String
    val overdueStatus: String
    val dueInDaysStatus: String
    val noBillsTitle: String
    val noBillsHint: String
    val billMarkedPaidToast: String
    val toolSavingsGrowth: String
    val toolSavingsGrowthDesc: String
    val estimateBadge: String
    val initialDepositLabel: String
    val monthlyDepositLabel: String
    val yearsLabel: String
    val finalValueLabel: String
    val totalInvestedLabel: String
    val interestEarnedLabel: String
    val yearByYearTitle: String
    val toolCashCounter: String
    val toolCashCounterDesc: String
    val addCashToBalance: String
    val cashAddedToast: String
    val toolDenaPaona: String
    val toolDenaPaonaDesc: String
    val iWillGetLabel: String
    val iHaveToGiveLabel: String
    val addDebtButton: String
    val personNameLabel: String
    val partialPaymentButton: String
    val markSettledButton: String
    val settledLabel: String
    val filterOverdue: String
    val filterSettled: String
    val noDebtsTitle: String
    val noDebtsHint: String
    val toolSavingsChallenge: String
    val toolSavingsChallengeDesc: String
    val challenge30Day: String
    val challenge52Week: String
    val startingAmountLabel: String
    val linkSavingsGoalLabel: String
    val noGoalLink: String
    val challengeCompleteToast: String
    val toolDiscountVatProfit: String
    val toolDiscountVatProfitDesc: String
    val discountTab: String
    val vatTab: String
    val profitTab: String
    val originalPriceLabel: String
    val discountPercentLabel: String
    val finalPriceLabel: String
    val amountSavedLabel: String
    val addVatMode: String
    val removeVatMode: String
    val vatPercentLabel: String
    val baseAmountLabel: String
    val vatAmountLabel: String
    val costPriceLabel: String
    val sellingPriceLabel: String
    val profitAmountLabel: String
    val profitMarginLabel: String
    val logFinalPriceExpense: String
    val logVatExpense: String
    val logProfitIncome: String
    val toolRecurringTx: String
    val toolRecurringTxDesc: String
    val addRuleButton: String
    val runDueNowButton: String
    val reviewAutoAddedButton: String
    val autoAddedTitle: String
    val freqDaily: String
    val freqWeekly: String
    val freqMonthly: String
    val noRecurringTitle: String
    val noRecurringHint: String
    val recurringRanToast: String
    // Guide & Help
    val toolGuide: String
    val toolGuideDesc: String
    val helpButtonDesc: String
    val openThisToolButton: String
    val closeWord: String
    val coachSkip: String
    val coachNext: String
    val coachFinish: String
    val stepOfFormat: String
    // Onboarding
    val dailyTipLabel: String
    val onboardTitle1: String
    val onboardDesc1: String
    val onboardTitle2: String
    val onboardDesc2: String
    val onboardTitle3: String
    val onboardDesc3: String
    val nextButton: String
    val getStartedButton: String
    val setupPinNow: String
    val skipForNow: String
}

private object EnglishStrings : AppStrings {
    override val appName = "TAKA MOTION"
    override val tagline = "Your Money, Your Motion."
    override val skipAnimation = "Skip"
    override val loadingVault = "Loading your wallet"
    override val navHome = "Home"
    override val navTransactions = "Transactions"
    override val navStatistics = "Statistics"
    override val navSavings = "Savings"
    override val navProfile = "Profile"
    override val goodMorning = "Good morning"
    override val goodAfternoon = "Good afternoon"
    override val goodEvening = "Good evening"
    override val totalBalance = "Total Balance"
    override val totalIncome = "Total Income"
    override val totalExpenses = "Total Expenses"
    override val todaysTransactions = "Today's Transactions"
    override val monthlySavings = "Monthly Savings"
    override val thisMonth = "this month"
    override val addMoney = "Add Money"
    override val addIncome = "Add Income"
    override val addExpense = "Add Expense"
    override val todayIncomeLabel = "Today In"
    override val todayExpenseLabel = "Today Out"
    override val todayNetLabel = "Today Net"
    override val quickAmountLabel = "Quick entry:"
    override val recentTransactions = "Recent transactions"
    override val seeAll = "See all"
    override val noTxTitle = "Your wallet starts at ৳0"
    override val noTxHint = "Tap Add Money, Add Income, or Add Expense to record your own money, or load optional sample data."
    override val sampleDataBanner = "Sample data is loaded for preview"
    override val loadSampleAction = "Load Sample Data"
    override val removeSampleAction = "Remove Sample Data"
    override val allTransactions = "Transactions"
    override val searchTransactions = "Search name, note, or date (e.g. 8 Dec, 08/12)"
    override val listTab = "List"
    override val calendarTab = "Calendar"
    override val filterAll = "All"
    override val filterIncome = "Income"
    override val filterExpense = "Expenses"
    override val todayLabel = "Today"
    override val yesterdayLabel = "Yesterday"
    override val dateLabel = "Date"
    override val pickDateLabel = "Pick date"
    override val filterByDateLabel = "By date"
    override val clearDateFilterLabel = "Clear date"
    override val loadMoreButton = "Load more"
    override val editTransaction = "Edit transaction"
    override val newTransaction = "New transaction"
    override val incomeWord = "Income"
    override val expenseWord = "Expense"
    override val delete = "Delete"
    override val deleteSure = "Tap again to delete"
    override val movedToBinToast = "Transaction deleted"
    override val save = "Save"
    override val cancel = "Cancel"
    override val confirmWord = "Confirm"
    override val undoWord = "Undo"
    override val editWord = "Edit"
    override val pauseWord = "Pause"
    override val resumeWord = "Resume"
    override val pausedLabel = "Paused"
    override val titleLabel = "Title"
    override val amountLabel = "Amount"
    override val categoryLabel = "Category"
    override val noteLabel = "Note"
    override val notePlaceholder = "Optional note"
    override val pickNotes = "Pick notes"
    override val tapNoteHint = "Tap a note below to add it"
    override val clear = "Clear"
    override val notEnoughBalance = "Expense exceeds your current wallet balance"
    override val invalidAmountPositive = "Amount must be greater than 0"
    override val invalidAmountLimit = "Amount is too large"
    override val invalidAmountDecimals = "Maximum 2 decimal places allowed"
    override val profitWord = "Profit"
    override val lossWord = "Loss"
    override val bestDayLabel = "Best"
    override val worstDayLabel = "Worst"
    override val addTxOnDateButton = "Add transaction on this date"
    override val billsDueLabel = "Bills due"
    override val noDayActivity = "No transactions recorded on this date"
    override val monthlyReportTitle = "Profit & Reports"
    override val statsTitle = "Statistics"
    override val netLabel = "Net"
    override val rangeWeek = "Week"
    override val rangeMonth = "Month"
    override val rangeYear = "Year"
    override val profitLossTitle = "Profit & Loss Trend"
    override val cumulativeLineLabel = "Cumulative"
    override val avgDailyNetLabel = "Avg daily net"
    override val profitDaysLabel = "Profit days"
    override val lossDaysLabel = "Loss days"
    override val avgPerDay = "Average per day"
    override val topCategory = "Top category"
    override val whereItWentTitle = "Where it went"
    override val last6MonthsTitle = "Last 6 months"
    override val noSpendingMonth = "No spending recorded this month"
    override val noDataPeriodHint = "Add Income or Expense entries to plot your profit and spending graphs."
    override val savingsTrackerTitle = "Savings"
    override val goalsLabel = "Goals"
    override val newGoal = "New goal"
    override val editGoal = "Edit goal"
    override val addDepositShort = "Add"
    override val withdrawShort = "Withdraw"
    override val addToGoal = "Add to goal"
    override val withdrawFromGoal = "Withdraw to wallet"
    override val withdrawLimitError = "Cannot withdraw more than saved amount"
    override val savedAcrossAll = "Saved across all goals"
    override val goalNameLabel = "Goal name"
    override val targetAmountLabel = "Target amount"
    override val ofWord = "of"
    override val leftWord = "left"
    override val completedLabel = "Goal reached"
    override val goalCelebrationToast = "Goal reached 100%! Congratulations!"
    override val goalWithdrawnToast = "Returned to wallet balance"
    override val noGoalsTitle = "No goals yet"
    override val noGoalsHint = "Create a goal and start putting money aside."
    override val profileTitle = "Profile"
    override val yourNameLabel = "Your name"
    override val languageSection = "Language"
    override val themeSection = "Appearance"
    override val themeAuto = "Auto"
    override val themeDark = "Dark"
    override val themeLight = "Light"
    override val pinLockTitle = "PIN lock"
    override val pinOn = "On"
    override val pinOff = "Off"
    override val pinNote = "Locks this app on launch and masks recent-app previews."
    override val turnOn = "Turn on"
    override val turnOff = "Turn off"
    override val changePin = "Change"
    override val enterPinTitle = "Enter PIN"
    override val enterCurrentPinTitle = "Enter current PIN"
    override val createPinTitle = "Create a 4-digit PIN"
    override val confirmPinTitle = "Confirm your PIN"
    override val wrongPinError = "Wrong PIN, try again"
    override val pinMismatchError = "PINs don't match"
    override val pinLockedOutMessage = "Too many attempts. Try again in %d s"
    override val sampleDataSection = "Sample Data"
    override val sampleDataNote = "Start completely clean at ৳0, or load clearly-labelled sample records once to explore."
    override val replayIntro = "Replay intro"
    override val replayGuideLabel = "Replay Coach Guide"
    override val clearAllData = "Reset All Data"
    override val typeResetInstruction = "Type RESET to confirm wiping every transaction, goal, and tool record in this profile."
    override val typeResetMismatch = "Please type RESET in capitals to proceed"
    override val resetButtonLabel = "Reset Everything"
    override val profilesSectionTitle = "Profiles & Users"
    override val profilesSectionDesc = "Multiple people can use this app separately with their own balance, history & optional PIN."
    override val switchProfileButton = "Switch Profile"
    override val addProfileButton = "Add Profile"
    override val editProfileTitle = "Edit Profile"
    override val profileNameLabel = "Profile name"
    override val profileRoleLabel = "Label (optional)"
    override val profileColorLabel = "Avatar color"
    override val profilePinToggleLabel = "Protect this profile with a 4-digit PIN"
    override val profilePinPlaceholder = "4-digit PIN (e.g. 1234)"
    override val profilePinInvalidError = "Enter a valid 4-digit numeric PIN"
    override val activeProfileBadge = "Active"
    override val pinProtectedBadge = "PIN"
    override val deleteProfileTitle = "Delete Profile?"
    override val deleteProfileConfirm = "All transactions, goals, bills, and debts in \"%s\" will be permanently removed. Other profiles stay safe."
    override val profileSwitchedToast = "Switched to %s"
    override val profileCreatedToast = "Profile created: %s"
    override val profileDeletedToast = "Profile deleted"
    override val enterPinForProfileTitle = "Enter PIN for %s"
    override val profileRolePresets = listOf("Personal", "Family", "Business", "Student")
    override val localOnlyNote = "100% offline. All records stay on this device only."
    override val versionLine = "Taka Motion 1.0"
    override val backupSectionTitle = "Export & Backup"
    override val backupSectionNote = "Save your records locally as a CSV spreadsheet or full JSON backup."
    override val exportCsvButton = "Export CSV"
    override val backupJsonButton = "Backup JSON"
    override val restoreJsonButton = "Restore JSON"
    override val autoBackupNote = "Automatic daily local safety backups kept for the last 7 days."
    override val exportSuccess = "File saved successfully"
    override val restoreSuccess = "Backup restored successfully"
    override val restoreFailed = "Could not read backup file"
    override val motionSettingsTitle = "Effects & Sound"
    override val effectsLevelLabel = "Visual Effects"
    override val effectsFull = "Full"
    override val effectsBalanced = "Balanced"
    override val effectsOff = "Off"
    override val soundEffectsLabel = "Subtle sound effects"
    override val batterySaverActiveNote = "System Battery Saver active — heavy effects paused."
    override val performanceGuardToast = "Switched to smooth balanced mode to prevent lag"
    override val crashRecoveryTitle = "Safe Recovery Mode"
    override val crashRecoveryDesc = "The app recovered from an unexpected stop. Your saved data is safe."
    override val goHomeButton = "Continue to Home"
    override val restoreAutoBackupButton = "Restore Auto Backup"
    override val smartToolsTitle = "Smart Tools"
    override val searchToolsPlaceholder = "Search 11 tools & guide..."
    override val favouritesLabel = "Favourites"
    override val toolCalculator = "Calculator"
    override val toolCalculatorDesc = "Parentheses, % & quick account posting"
    override val useAsExpense = "Use as expense"
    override val useAsIncome = "Use as income"
    override val calcHistoryTitle = "Recent calculations"
    override val toolBudgetPlanner = "Budget Planner"
    override val toolBudgetPlannerDesc = "Monthly limits per category"
    override val totalBudgetLabel = "Total budget"
    override val totalSpentLabel = "Total spent"
    override val setLimitLabel = "Monthly limit (৳)"
    override val nearBudgetBadge = "80%+"
    override val overBudgetBadge = "Over"
    override val toolLoanEmi = "Loan EMI"
    override val toolLoanEmiDesc = "EMI split + auto expense & recurring schedule"
    override val loanAmountLabel = "Loan amount (৳)"
    override val yearlyRateLabel = "Yearly rate (%)"
    override val tenureMonthsLabel = "Months"
    override val monthlyEmiLabel = "Monthly EMI"
    override val totalInterestLabel = "Total interest"
    override val totalPayableLabel = "Total payable"
    override val principalWord = "Principal"
    override val interestWord = "Interest"
    override val logEmiExpenseButton = "Log 1 EMI Expense"
    override val autoScheduleEmiButton = "Auto-Pay Monthly EMI"
    override val emiLoggedToast = "Monthly EMI logged to Expenses"
    override val emiRuleCreatedToast = "Monthly EMI recurring rule created"
    override val toolBillReminders = "Bill Reminders"
    override val toolBillRemindersDesc = "Track monthly due dates on Calendar"
    override val addBillButton = "Add bill"
    override val billNameLabel = "Bill name"
    override val dueDayLabel = "Due day of month (1-31)"
    override val markPaidButton = "Mark paid"
    override val paidStatus = "Paid"
    override val dueTodayStatus = "Due today"
    override val overdueStatus = "Overdue"
    override val dueInDaysStatus = "Due in %d days"
    override val noBillsTitle = "No bills scheduled"
    override val noBillsHint = "Add monthly utilities or rent to track due dates."
    override val billMarkedPaidToast = "Marked paid & recorded in Bills"
    override val toolSavingsGrowth = "Savings Growth"
    override val toolSavingsGrowthDesc = "Compound projection estimate over years"
    override val estimateBadge = "Estimate"
    override val initialDepositLabel = "Initial deposit (৳)"
    override val monthlyDepositLabel = "Monthly deposit (৳)"
    override val yearsLabel = "Years"
    override val finalValueLabel = "Final value"
    override val totalInvestedLabel = "Total invested"
    override val interestEarnedLabel = "Interest earned"
    override val yearByYearTitle = "Year-by-year growth"
    override val toolCashCounter = "Cash Counter"
    override val toolCashCounterDesc = "Count physical notes & add to wallet"
    override val addCashToBalance = "Add this cash to my balance"
    override val cashAddedToast = "Cash added to your balance"
    override val toolDenaPaona = "Dena-Paona"
    override val toolDenaPaonaDesc = "Track money owed & lending"
    override val iWillGetLabel = "I will get"
    override val iHaveToGiveLabel = "I have to give"
    override val addDebtButton = "Add record"
    override val personNameLabel = "Person name"
    override val partialPaymentButton = "Pay part"
    override val markSettledButton = "Mark settled"
    override val settledLabel = "Settled"
    override val filterOverdue = "Overdue"
    override val filterSettled = "Settled"
    override val noDebtsTitle = "No Dena-Paona records"
    override val noDebtsHint = "Keep track of money you lent or borrowed."
    override val toolSavingsChallenge = "Savings Challenge"
    override val toolSavingsChallengeDesc = "30-day & 52-week saving grid"
    override val challenge30Day = "30-Day"
    override val challenge52Week = "52-Week"
    override val startingAmountLabel = "Starting amount (৳)"
    override val linkSavingsGoalLabel = "Also deposit to goal"
    override val noGoalLink = "Challenge only"
    override val challengeCompleteToast = "Challenge 100% completed! Amazing!"
    override val toolDiscountVatProfit = "Discount, VAT & Profit"
    override val toolDiscountVatProfitDesc = "Auto-calc & post Price, VAT, or Profit"
    override val discountTab = "Discount"
    override val vatTab = "VAT / Tax"
    override val profitTab = "Profit"
    override val originalPriceLabel = "Original price (৳)"
    override val discountPercentLabel = "Discount (%)"
    override val finalPriceLabel = "Final price"
    override val amountSavedLabel = "You save"
    override val addVatMode = "Add VAT"
    override val removeVatMode = "Remove VAT"
    override val vatPercentLabel = "VAT / Tax (%)"
    override val baseAmountLabel = "Base amount"
    override val vatAmountLabel = "VAT / Tax amount"
    override val costPriceLabel = "Cost price (৳)"
    override val sellingPriceLabel = "Selling price (৳)"
    override val profitAmountLabel = "Profit / Loss"
    override val profitMarginLabel = "Margin"
    override val logFinalPriceExpense = "Log Final Price as Expense"
    override val logVatExpense = "Log VAT as Expense"
    override val logProfitIncome = "Log Profit as Income"
    override val toolRecurringTx = "Recurring"
    override val toolRecurringTxDesc = "Auto-post salary, rent, EMI & fees"
    override val addRuleButton = "New rule"
    override val runDueNowButton = "Run due now"
    override val reviewAutoAddedButton = "Review auto-added"
    override val autoAddedTitle = "Auto-added transactions"
    override val freqDaily = "Daily"
    override val freqWeekly = "Weekly"
    override val freqMonthly = "Monthly"
    override val noRecurringTitle = "No recurring rules"
    override val noRecurringHint = "Set salary, rent, or Loan EMI once and let Taka Motion post automatically."
    override val recurringRanToast = "Posted %d due recurring entries"
    override val toolGuide = "How to Use / Guide"
    override val toolGuideDesc = "7-step accounting habit & every tool manual"
    override val helpButtonDesc = "Help for this screen"
    override val openThisToolButton = "Open this tool"
    override val closeWord = "Close"
    override val coachSkip = "Skip"
    override val coachNext = "Next"
    override val coachFinish = "Got it"
    override val stepOfFormat = "Step %d of %d"
    override val dailyTipLabel = "Daily Money Tip"
    override val onboardTitle1 = "Your Money, Your Motion."
    override val onboardDesc1 = "Track Taka with realistic note animations, calendar profit view, profit graphs, and offline tools."
    override val onboardTitle2 = "Choose Language & Style"
    override val onboardDesc2 = "Switch effortlessly between English and বাংলা, and enjoy Dark or Light glassmorphism."
    override val onboardTitle3 = "100% Offline & Private"
    override val onboardDesc3 = "All data stays on your device. Protect it with a 4-digit PIN lock."
    override val nextButton = "Next"
    override val getStartedButton = "Get Started"
    override val setupPinNow = "Set 4-digit PIN"
    override val skipForNow = "Skip for now"
}

private object BengaliStrings : AppStrings {
    override val appName = "টাকা মোশন"
    override val tagline = "আপনার টাকা, আপনার গতি।"
    override val skipAnimation = "এড়িয়ে যান"
    override val loadingVault = "আপনার ওয়ালেট লোড হচ্ছে"
    override val navHome = "হোম"
    override val navTransactions = "লেনদেন"
    override val navStatistics = "পরিসংখ্যান"
    override val navSavings = "সঞ্চয়"
    override val navProfile = "প্রোফাইল"
    override val goodMorning = "শুভ সকাল"
    override val goodAfternoon = "শুভ অপরাহ্ন"
    override val goodEvening = "শুভ সন্ধ্যা"
    override val totalBalance = "মোট ব্যালেন্স"
    override val totalIncome = "মোট আয়"
    override val totalExpenses = "মোট খরচ"
    override val todaysTransactions = "আজকের লেনদেন"
    override val monthlySavings = "মাসিক সঞ্চয়"
    override val thisMonth = "এই মাসে"
    override val addMoney = "টাকা যোগ করুন"
    override val addIncome = "আয় যোগ"
    override val addExpense = "খরচ যোগ"
    override val todayIncomeLabel = "আজ আয়"
    override val todayExpenseLabel = "আজ খরচ"
    override val todayNetLabel = "আজ নিট"
    override val quickAmountLabel = "দ্রুত এন্ট্রি:"
    override val recentTransactions = "সাম্প্রতিক লেনদেন"
    override val seeAll = "সব দেখুন"
    override val noTxTitle = "আপনার ওয়ালেট শুরু হয়েছে ৳০ থেকে"
    override val noTxHint = "টাকা যোগ, আয় বা খরচ বোতামে ট্যাপ করে নিজের হিসাব লিখুন, অথবা নমুনা ডেটা লোড করুন।"
    override val sampleDataBanner = "দেখার জন্য নমুনা ডেটা লোড আছে"
    override val loadSampleAction = "নমুনা ডেটা লোড"
    override val removeSampleAction = "নমুনা ডেটা মুছুন"
    override val allTransactions = "লেনদেন"
    override val searchTransactions = "নাম, নোট বা তারিখ লিখুন (যেমন ৮ ডিসে, ০৮/১২)"
    override val listTab = "তালিকা"
    override val calendarTab = "ক্যালেন্ডার"
    override val filterAll = "সব"
    override val filterIncome = "আয়"
    override val filterExpense = "খরচ"
    override val todayLabel = "আজ"
    override val yesterdayLabel = "গতকাল"
    override val dateLabel = "তারিখ"
    override val pickDateLabel = "তারিখ বাছুন"
    override val filterByDateLabel = "তারিখ বাছুন"
    override val clearDateFilterLabel = "তারিখ মুছুন"
    override val loadMoreButton = "আরও দেখুন"
    override val editTransaction = "লেনদেন সম্পাদনা"
    override val newTransaction = "নতুন লেনদেন"
    override val incomeWord = "আয়"
    override val expenseWord = "খরচ"
    override val delete = "মুছুন"
    override val deleteSure = "মুছে ফেলতে আবার ট্যাপ করুন"
    override val movedToBinToast = "লেনদেন মুছে ফেলা হয়েছে"
    override val save = "সংরক্ষণ"
    override val cancel = "বাতিল"
    override val confirmWord = "নিশ্চিত"
    override val undoWord = "ফিরিয়ে নিন"
    override val editWord = "সম্পাদনা"
    override val pauseWord = "বিরতি"
    override val resumeWord = "চালু"
    override val pausedLabel = "বিরতিতে"
    override val titleLabel = "শিরোনাম"
    override val amountLabel = "পরিমাণ"
    override val categoryLabel = "ক্যাটাগরি"
    override val noteLabel = "নোট"
    override val notePlaceholder = "ঐচ্ছিক নোট"
    override val pickNotes = "নোট বেছে নিন"
    override val tapNoteHint = "নিচের নোটে ট্যাপ করে যোগ করুন"
    override val clear = "পরিষ্কার"
    override val notEnoughBalance = "ব্যালেন্সের চেয়ে বেশি খরচ লেখা যাবে না"
    override val invalidAmountPositive = "পরিমাণ অবশ্যই ০-এর বেশি হতে হবে"
    override val invalidAmountLimit = "পরিমাণ অনেক বড় হয়ে গেছে"
    override val invalidAmountDecimals = "দশমিকের পর সর্বোচ্চ ২ ঘর লেখা যাবে"
    override val profitWord = "লাভ"
    override val lossWord = "ক্ষতি"
    override val bestDayLabel = "সেরা"
    override val worstDayLabel = "সর্বনিম্ন"
    override val addTxOnDateButton = "এই তারিখে লেনদেন যোগ"
    override val billsDueLabel = "বকেয়া বিল"
    override val noDayActivity = "এই তারিখে কোনো লেনদেন নেই"
    override val monthlyReportTitle = "লাভ-ক্ষতি ও রিপোর্ট"
    override val statsTitle = "পরিসংখ্যান"
    override val netLabel = "নিট"
    override val rangeWeek = "সপ্তাহ"
    override val rangeMonth = "মাস"
    override val rangeYear = "বছর"
    override val profitLossTitle = "লাভ ও ক্ষতির গ্রাফ"
    override val cumulativeLineLabel = "মোট ধারা"
    override val avgDailyNetLabel = "দৈনিক গড় নিট"
    override val profitDaysLabel = "লাভের দিন"
    override val lossDaysLabel = "ক্ষতির দিন"
    override val avgPerDay = "দিনে গড়"
    override val topCategory = "সর্বোচ্চ ক্যাটাগরি"
    override val whereItWentTitle = "কোথায় খরচ হলো"
    override val last6MonthsTitle = "গত ৬ মাস"
    override val noSpendingMonth = "এই মাসে কোনো খরচ নেই"
    override val noDataPeriodHint = "লাভ ও খরচের গ্রাফ দেখতে আয় বা খরচ যোগ করুন।"
    override val savingsTrackerTitle = "সঞ্চয়"
    override val goalsLabel = "লক্ষ্য"
    override val newGoal = "নতুন লক্ষ্য"
    override val editGoal = "লক্ষ্য সম্পাদনা"
    override val addDepositShort = "জমা"
    override val withdrawShort = "উত্তোলন"
    override val addToGoal = "লক্ষ্যে জমা"
    override val withdrawFromGoal = "ওয়ালেটে ফেরত নিন"
    override val withdrawLimitError = "জমানো টাকার চেয়ে বেশি তোলা যাবে না"
    override val savedAcrossAll = "সব লক্ষ্যে মোট জমা"
    override val goalNameLabel = "লক্ষ্যের নাম"
    override val targetAmountLabel = "লক্ষ্যমাত্রা"
    override val ofWord = "/"
    override val leftWord = "বাকি"
    override val completedLabel = "লক্ষ্য পূর্ণ"
    override val goalCelebrationToast = "লক্ষ্য ১০০% পূর্ণ হয়েছে! অভিনন্দন!"
    override val goalWithdrawnToast = "টাকা মূল ব্যালেন্সে ফেরত এসেছে"
    override val noGoalsTitle = "এখনো কোনো লক্ষ্য নেই"
    override val noGoalsHint = "একটি লক্ষ্য তৈরি করে টাকা জমানো শুরু করুন।"
    override val profileTitle = "প্রোফাইল"
    override val yourNameLabel = "আপনার নাম"
    override val languageSection = "ভাষা"
    override val themeSection = "থিম"
    override val themeAuto = "অটো"
    override val themeDark = "ডার্ক"
    override val themeLight = "লাইট"
    override val pinLockTitle = "পিন লক"
    override val pinOn = "চালু"
    override val pinOff = "বন্ধ"
    override val pinNote = "অ্যাপ খোলার সময় পিন চায় এবং রিসেন্ট অ্যাপ প্রিভিউ লুকায়।"
    override val turnOn = "চালু করুন"
    override val turnOff = "বন্ধ করুন"
    override val changePin = "পরিবর্তন"
    override val enterPinTitle = "পিন দিন"
    override val enterCurrentPinTitle = "বর্তমান পিন দিন"
    override val createPinTitle = "৪ সংখ্যার পিন তৈরি করুন"
    override val confirmPinTitle = "পিন নিশ্চিত করুন"
    override val wrongPinError = "ভুল পিন, আবার চেষ্টা করুন"
    override val pinMismatchError = "পিন মিলছে না"
    override val pinLockedOutMessage = "অনেকবার ভুল হয়েছে। %d সেকেন্ড পর চেষ্টা করুন"
    override val sampleDataSection = "নমুনা ডেটা"
    override val sampleDataNote = "৳০ থেকে পরিষ্কারভাবে শুরু করুন, অথবা দেখতে একবার নমুনা ডেটা লোড করুন।"
    override val replayIntro = "ইন্ট্রো আবার দেখুন"
    override val replayGuideLabel = "সহজ গাইড আবার দেখুন"
    override val clearAllData = "সব ডেটা রিসেট"
    override val typeResetInstruction = "এই প্রোফাইলের সব লেনদেন ও তথ্য মুছতে নিচে RESET লিখুন।"
    override val typeResetMismatch = "নিশ্চিত করতে বড় হাতের অক্ষরে RESET লিখুন"
    override val resetButtonLabel = "সব মুছে ফেলুন"
    override val profilesSectionTitle = "একাধিক প্রোফাইল"
    override val profilesSectionDesc = "একই অ্যাপে ভিন্ন ভিন্ন ব্যক্তি আলাদা ব্যালেন্স, হিসাব ও নিজস্ব পিন নিয়ে ব্যবহার করতে পারবেন।"
    override val switchProfileButton = "প্রোফাইল বদলান"
    override val addProfileButton = "নতুন প্রোফাইল"
    override val editProfileTitle = "প্রোফাইল সম্পাদনা"
    override val profileNameLabel = "প্রোফাইলের নাম"
    override val profileRoleLabel = "পরিচয় / ধরন (ঐচ্ছিক)"
    override val profileColorLabel = "অ্যাভাটার রঙ"
    override val profilePinToggleLabel = "এই প্রোফাইলে ৪-সংখ্যার পিন লক দিন"
    override val profilePinPlaceholder = "৪ সংখ্যার পিন (যেমন ১২৩৪)"
    override val profilePinInvalidError = "অনুগ্রহ করে ৪ সংখ্যার পিন দিন"
    override val activeProfileBadge = "চালু"
    override val pinProtectedBadge = "পিন"
    override val deleteProfileTitle = "প্রোফাইল মুছবেন?"
    override val deleteProfileConfirm = "\"%s\" প্রোফাইলের সব লেনদেন, লক্ষ্য, বিল ও দেনা-পাওনা স্থায়ীভাবে মুছে যাবে। অন্য প্রোফাইলগুলো নিরাপদ থাকবে।"
    override val profileSwitchedToast = "%s প্রোফাইলে যাওয়া হয়েছে"
    override val profileCreatedToast = "নতুন প্রোফাইল তৈরি হয়েছে: %s"
    override val profileDeletedToast = "প্রোফাইল মুছে ফেলা হয়েছে"
    override val enterPinForProfileTitle = "%s-এর পিন দিন"
    override val profileRolePresets = listOf("ব্যক্তিগত", "পরিবার", "ব্যবসা", "শিক্ষার্থী")
    override val localOnlyNote = "১০০% অফলাইন। সব তথ্য কেবল এই ফোনেই জমা থাকে।"
    override val versionLine = "টাকা মোশন ১.০"
    override val backupSectionTitle = "এক্সপোর্ট ও ব্যাকআপ"
    override val backupSectionNote = "আপনার তথ্য CSV বা সম্পূর্ণ JSON ব্যাকআপ হিসেবে সংরক্ষণ করুন।"
    override val exportCsvButton = "CSV এক্সপোর্ট"
    override val backupJsonButton = "JSON ব্যাকআপ"
    override val restoreJsonButton = "JSON রিস্টোর"
    override val autoBackupNote = "শেষ ৭ দিনের দৈনিক অটো ব্যাকআপ ফোনের নিরাপদ স্টোরেজে রাখা হয়।"
    override val exportSuccess = "ফাইল সফলভাবে সংরক্ষিত হয়েছে"
    override val restoreSuccess = "ব্যাকআপ সফলভাবে রিস্টোর হয়েছে"
    override val restoreFailed = "ব্যাকআপ ফাইল পড়া যায়নি"
    override val motionSettingsTitle = "ইফেক্ট ও সাউন্ড"
    override val effectsLevelLabel = "ভিজ্যুয়াল ইফেক্ট"
    override val effectsFull = "পূর্ণ"
    override val effectsBalanced = "সুষম"
    override val effectsOff = "বন্ধ"
    override val soundEffectsLabel = "হালকা সাউন্ড ইফেক্ট"
    override val batterySaverActiveNote = "ব্যাটারি সেভার চালু — ভারী ইফেক্ট বন্ধ আছে।"
    override val performanceGuardToast = "অ্যাপ মসৃণ রাখতে সুষম মোড চালু করা হয়েছে"
    override val crashRecoveryTitle = "নিরাপদ রিকভারি মোড"
    override val crashRecoveryDesc = "অপ্রত্যাশিত বন্ধের পর অ্যাপ সুরক্ষিত আছে। আপনার ডেটা নিরাপদ।"
    override val goHomeButton = "হোমে যান"
    override val restoreAutoBackupButton = "অটো ব্যাকআপ রিস্টোর"
    override val smartToolsTitle = "স্মার্ট টুলস"
    override val searchToolsPlaceholder = "১১টি টুল ও গাইড খুঁজুন..."
    override val favouritesLabel = "প্রিয়"
    override val toolCalculator = "ক্যালকুলেটর"
    override val toolCalculatorDesc = "ব্র্যাকেট, % ও সরাসরি হিসাবে যোগ"
    override val useAsExpense = "খরচ হিসেবে যোগ"
    override val useAsIncome = "আয় হিসেবে যোগ"
    override val calcHistoryTitle = "সাম্প্রতিক হিসাব"
    override val toolBudgetPlanner = "বাজেট প্ল্যানার"
    override val toolBudgetPlannerDesc = "প্রতিটি ক্যাটাগরির মাসিক সীমা"
    override val totalBudgetLabel = "মোট বাজেট"
    override val totalSpentLabel = "মোট খরচ"
    override val setLimitLabel = "মাসিক সীমা (৳)"
    override val nearBudgetBadge = "৮০%+"
    override val overBudgetBadge = "অতিক্রান্ত"
    override val toolLoanEmi = "লোন ইএমআই"
    override val toolLoanEmiDesc = "কিস্তি হিসাব + অটো খরচ ও মাসিক নিয়ম"
    override val loanAmountLabel = "ঋণের পরিমাণ (৳)"
    override val yearlyRateLabel = "বার্ষিক সুদ (%)"
    override val tenureMonthsLabel = "মাস"
    override val monthlyEmiLabel = "মাসিক কিস্তি (EMI)"
    override val totalInterestLabel = "মোট সুদ"
    override val totalPayableLabel = "মোট পরিশোধযোগ্য"
    override val principalWord = "আসল"
    override val interestWord = "সুদ"
    override val logEmiExpenseButton = "১ মাসের কিস্তি খরচে যোগ"
    override val autoScheduleEmiButton = "মাসিক অটো-পে চালু"
    override val emiLoggedToast = "মাসিক কিস্তি খরচে যোগ হয়েছে"
    override val emiRuleCreatedToast = "মাসিক ইএমআই অটো নিয়ম তৈরি হয়েছে"
    override val toolBillReminders = "বিল রিমাইন্ডার"
    override val toolBillRemindersDesc = "মাসিক বিল ও ক্যালেন্ডারে তারিখ"
    override val addBillButton = "নতুন বিল"
    override val billNameLabel = "বিলের নাম"
    override val dueDayLabel = "মাসের তারিখ (১-৩১)"
    override val markPaidButton = "পরিশোধিত"
    override val paidStatus = "পরিশোধিত"
    override val dueTodayStatus = "আজ শেষ দিন"
    override val overdueStatus = "মেয়াদোত্তীর্ণ"
    override val dueInDaysStatus = "%d দিন বাকি"
    override val noBillsTitle = "কোনো বিল নেই"
    override val noBillsHint = "মাসিক বিদ্যুৎ, ইন্টারনেট বা ভাড়ার বিল যোগ করুন।"
    override val billMarkedPaidToast = "বিল পরিশোধিত ও খরচে যুক্ত হয়েছে"
    override val toolSavingsGrowth = "সঞ্চয় বৃদ্ধি"
    override val toolSavingsGrowthDesc = "বছরভিত্তিক আনুমানিক চক্রবৃদ্ধি প্রবৃদ্ধি"
    override val estimateBadge = "আনুমানিক"
    override val initialDepositLabel = "প্রাথমিক জমা (৳)"
    override val monthlyDepositLabel = "মাসিক জমা (৳)"
    override val yearsLabel = "বছর"
    override val finalValueLabel = "চূড়ান্ত মূল্য"
    override val totalInvestedLabel = "মোট বিনিয়োগ"
    override val interestEarnedLabel = "অর্জিত মুনাফা"
    override val yearByYearTitle = "বছরভিত্তিক প্রবৃদ্ধি"
    override val toolCashCounter = "নোট গণনা"
    override val toolCashCounterDesc = "হাতে থাকা নোট গুনে ব্যালেন্সে যোগ"
    override val addCashToBalance = "ব্যালেন্সে এই টাকা যোগ করুন"
    override val cashAddedToast = "ব্যালেন্সে টাকা যোগ হয়েছে"
    override val toolDenaPaona = "দেনা-পাওনা"
    override val toolDenaPaonaDesc = "ধার নেওয়া ও দেওয়ার হিসাব"
    override val iWillGetLabel = "আমি পাবো"
    override val iHaveToGiveLabel = "আমাকে দিতে হবে"
    override val addDebtButton = "নতুন হিসাব"
    override val personNameLabel = "ব্যক্তির নাম"
    override val partialPaymentButton = "আংশিক জমা"
    override val markSettledButton = "পরিশোধিত"
    override val settledLabel = "নিষ্পত্তি"
    override val filterOverdue = "বকেয়া"
    override val filterSettled = "নিষ্পত্তি"
    override val noDebtsTitle = "কোনো দেনা-পাওনা নেই"
    override val noDebtsHint = "বন্ধু বা পরিবারের সাথে লেনদেনের হিসাব রাখুন।"
    override val toolSavingsChallenge = "সঞ্চয় চ্যালেঞ্জ"
    override val toolSavingsChallengeDesc = "৩০ দিন ও ৫২ সপ্তাহের গ্রিড"
    override val challenge30Day = "৩০ দিন"
    override val challenge52Week = "৫২ সপ্তাহ"
    override val startingAmountLabel = "শুরুর পরিমাণ (৳)"
    override val linkSavingsGoalLabel = "লক্ষ্যেও জমা দিন"
    override val noGoalLink = "শুধু চ্যালেঞ্জ"
    override val challengeCompleteToast = "চ্যালেঞ্জ ১০০% সম্পন্ন হয়েছে! দারুণ!"
    override val toolDiscountVatProfit = "ছাড়, ভ্যাট ও লাভ"
    override val toolDiscountVatProfitDesc = "স্বয়ংক্রিয় হিসাব ও সরাসরি লেনদেন এন্ট্রি"
    override val discountTab = "ডিসকাউন্ট"
    override val vatTab = "ভ্যাট / কর"
    override val profitTab = "লাভ"
    override val originalPriceLabel = "মূল দাম (৳)"
    override val discountPercentLabel = "ছাড় (%)"
    override val finalPriceLabel = "চূড়ান্ত দাম"
    override val amountSavedLabel = "সাশ্রয় হয়েছে"
    override val addVatMode = "ভ্যাট যোগ"
    override val removeVatMode = "ভ্যাট বাদ"
    override val vatPercentLabel = "ভ্যাট / কর (%)"
    override val baseAmountLabel = "মূল পরিমাণ"
    override val vatAmountLabel = "ভ্যাট পরিমাণ"
    override val costPriceLabel = "ক্রয়মূল্য (৳)"
    override val sellingPriceLabel = "বিক্রয়মূল্য (৳)"
    override val profitAmountLabel = "লাভ / ক্ষতি"
    override val profitMarginLabel = "মার্জিন"
    override val logFinalPriceExpense = "চূড়ান্ত দাম খরচে যোগ"
    override val logVatExpense = "ভ্যাট খরচে যোগ"
    override val logProfitIncome = "লাভ আয়ে যোগ"
    override val toolRecurringTx = "অটো লেনদেন"
    override val toolRecurringTxDesc = "বেতন, ভাড়া ও কিস্তি অটো-পোস্ট"
    override val addRuleButton = "নতুন নিয়ম"
    override val runDueNowButton = "এখনই চালাও"
    override val reviewAutoAddedButton = "অটো-যুক্ত দেখুন"
    override val autoAddedTitle = "স্বয়ংক্রিয়ভাবে যুক্ত লেনদেন"
    override val freqDaily = "দৈনিক"
    override val freqWeekly = "সাপ্তাহিক"
    override val freqMonthly = "মাসিক"
    override val noRecurringTitle = "কোনো অটো নিয়ম নেই"
    override val noRecurringHint = "বেতন, ভাড়া বা ইএমআই নিয়ম সেট করলে সময়মতো স্বয়ংক্রিয়ভাবে যুক্ত হবে।"
    override val recurringRanToast = "%dটি নির্ধারিত লেনদেন যুক্ত হয়েছে"
    override val toolGuide = "ব্যবহার নির্দেশিকা / গাইড"
    override val toolGuideDesc = "দৈনিক হিসাবের ৭ ধাপ ও সব টুলের নিয়ম"
    override val helpButtonDesc = "এই স্ক্রিনের সাহায্য"
    override val openThisToolButton = "টুলটি খুলুন"
    override val closeWord = "বন্ধ"
    override val coachSkip = "বাদ দিন"
    override val coachNext = "পরবর্তী"
    override val coachFinish = "বুঝেছি"
    override val stepOfFormat = "ধাপ %d / %d"
    override val dailyTipLabel = "আজকের টিপস"
    override val onboardTitle1 = "আপনার টাকা, আপনার গতি।"
    override val onboardDesc1 = "জীবন্ত নোট অ্যানিমেশন, ক্যালেন্ডার হিসাব, লাভের গ্রাফ ও অফলাইন টুলে টাকার পূর্ণ নিয়ন্ত্রণ।"
    override val onboardTitle2 = "ভাষা ও থিম বেছে নিন"
    override val onboardDesc2 = "যেকোনো সময় বাংলা ও English পরিবর্তন করুন এবং ডার্ক বা লাইট গ্লাস ডিজাইন উপভোগ করুন।"
    override val onboardTitle3 = "১০০% অফলাইন ও ব্যক্তিগত"
    override val onboardDesc3 = "সব তথ্য কেবল এই ফোনে থাকে। ৪ সংখ্যার পিন লক দিয়ে সুরক্ষিত রাখুন।"
    override val nextButton = "পরবর্তী"
    override val getStartedButton = "শুরু করুন"
    override val setupPinNow = "৪ সংখ্যার পিন সেট করুন"
    override val skipForNow = "এখন নয়"
}

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.BENGALI) BengaliStrings else EnglishStrings

fun timeGreeting(strings: AppStrings): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> strings.goodMorning
        hour < 17 -> strings.goodAfternoon
        else -> strings.goodEvening
    }
}

fun dailyMoneyTip(language: AppLanguage): String {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val enTips = listOf(
        "Pay yourself first: move 10% to a Savings Goal the day salary arrives.",
        "Review your Calendar view every evening to keep green profit days ahead of red loss days.",
        "Track small cash notes—rickshaws and snacks add up faster than big bills.",
        "Keep an Emergency Fund targeting at least 3 months of essential expenses.",
        "Set Recurring rules for salary, rent, or Loan EMI so nothing is forgotten."
    )
    val bnTips = listOf(
        "বেতন পাওয়ার দিনেই অন্তত ১০% কোনো সঞ্চয় লক্ষ্যে আলাদা করে রাখুন।",
        "প্রতিদিন সন্ধ্যায় ক্যালেন্ডার ভিউ দেখে সবুজ লাভ ও লাল খরচের দিনের ভারসাম্য যাচাই করুন।",
        "ছোট নগদ খরচও লিখে রাখুন—ছোট খরচ মিলেই মাস শেষে বড় অঙ্ক হয়।",
        "অন্তত ৩ মাসের জরুরি খরচের সমান একটি ইমার্জেন্সি ফান্ড গড়ে তুলুন।",
        "বেতন, বাসাভাড়া বা ইএমআই অটো লেনদেনে সেট রাখলে হিসাব কখনো বাদ পড়বে না।"
    )
    val list = if (language == AppLanguage.BENGALI) bnTips else enTips
    return list[dayOfYear % list.size]
}

fun formatTaka(amount: Double, language: AppLanguage = AppLanguage.ENGLISH, showDecimals: Boolean = false): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    val pattern = if (showDecimals) "#,##0.00" else "#,##0"
    val sign = if (amount < -0.004) "-" else ""
    val formatted = DecimalFormat(pattern, symbols).format(abs(amount))
    val withSymbol = "${sign}৳$formatted"
    return if (language == AppLanguage.BENGALI) toBengaliDigits(withSymbol) else withSymbol
}

fun formatNumber(amount: Double, language: AppLanguage = AppLanguage.ENGLISH, decimals: Int = 2): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    val pattern = if (decimals <= 0) "#,##0" else "#,##0." + "#".repeat(decimals)
    val sign = if (amount < -0.0001) "-" else ""
    val formatted = sign + DecimalFormat(pattern, symbols).format(abs(amount))
    return if (language == AppLanguage.BENGALI) toBengaliDigits(formatted) else formatted
}

fun toBengaliDigits(input: String): String {
    val map = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return buildString(input.length) {
        for (ch in input) {
            append(map[ch] ?: ch)
        }
    }
}

fun toAsciiDigits(input: String): String {
    val map = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )
    return buildString(input.length) {
        for (ch in input) {
            append(map[ch] ?: ch)
        }
    }
}

fun formatTimestamp(millis: Long, language: AppLanguage): String {
    val locale = if (language == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
    val sdf = SimpleDateFormat("dd MMM", locale)
    val formatted = sdf.format(Date(millis))
    return if (language == AppLanguage.BENGALI) toBengaliDigits(formatted) else formatted
}

fun localizedTransactionType(type: TransactionType, language: AppLanguage): String {
    return if (language == AppLanguage.BENGALI) {
        when (type) {
            TransactionType.INCOME -> "আয়"
            TransactionType.EXPENSE -> "ব্যয়"
            TransactionType.ADD_MONEY -> "টাকা যোগ"
            TransactionType.TRANSFER_OUT -> "খরচ"
            TransactionType.TRANSFER_IN -> "আয়"
        }
    } else {
        when (type) {
            TransactionType.INCOME -> "Income"
            TransactionType.EXPENSE -> "Expense"
            TransactionType.ADD_MONEY -> "Add Money"
            TransactionType.TRANSFER_OUT -> "Expense"
            TransactionType.TRANSFER_IN -> "Income"
        }
    }
}
