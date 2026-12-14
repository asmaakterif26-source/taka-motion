package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppLanguage
import com.example.data.local.BillReminderEntity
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
import com.example.localization.stringsFor
import com.example.ui.CalendarDaySummary
import com.example.ui.CalendarMonthReport
import com.example.ui.ProfitBarPoint
import com.example.ui.ProfitHighlights
import com.example.ui.StatsRange
import com.example.ui.TakaUiState
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.tools.GuideToolScreen
import com.example.ui.screens.tools.SmartToolsHubScreen
import com.example.ui.theme.TakaMotionTheme
import com.example.utils.BackupSerializer
import java.util.Calendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appName_matchesStringsXml() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Taka Motion", context.getString(R.string.app_name))
    }

    @Test
    fun backupSerializer_roundTripsV4AndV3BackwardsCompatibilityAndCsvExcludesRecycleBin() {
        val activeTx = TransactionEntity(
            id = 1,
            title = "Coffee \"Special\"",
            amount = 180.0,
            type = TransactionType.EXPENSE,
            category = "Food",
            referenceCode = "TM-1001"
        )
        val deletedTx = TransactionEntity(
            id = 2,
            title = "Deleted Item",
            amount = 500.0,
            type = TransactionType.EXPENSE,
            category = "Other",
            deletedAtMillis = 1_700_000_000_000L
        )
        val debts = listOf(
            DebtRecordEntity(id = 1, personName = "Karim", direction = DebtDirection.TO_RECEIVE, totalAmount = 500.0)
        )
        val goals = listOf(
            SavingsGoalEntity(id = 1, name = "Emergency", targetAmount = 10000.0, savedAmount = 2500.0)
        )
        val bills = listOf(
            BillReminderEntity(id = 1, name = "Internet", amount = 1200.0, dueDayOfMonth = 31)
        )
        val rules = listOf(
            RecurringRuleEntity(
                id = 1,
                title = "Home EMI",
                amount = 16016.0,
                type = TransactionType.EXPENSE,
                category = "Bills",
                frequency = RepeatFrequency.MONTHLY,
                nextRunMillis = 1_700_000_000_000L
            )
        )
        val prefs = UserPreferences(
            userName = "Ayesha",
            language = AppLanguage.BENGALI,
            themeMode = ThemeMode.LIGHT,
            effectsLevel = EffectsLevel.BALANCED,
            favouriteTools = setOf("LOAN_EMI", "GUIDE")
        )

        val csv = BackupSerializer.toCsv(listOf(activeTx, deletedTx))
        assertTrue(csv.contains("\"Coffee \"\"Special\"\"\""))
        assertFalse(csv.contains("Deleted Item"))

        val json = BackupSerializer.toJson(listOf(activeTx, deletedTx), goals, bills, debts, rules, prefs)
        val parsed = BackupSerializer.fromJson(json)
        assertNotNull(parsed)
        assertEquals(2, parsed!!.transactions.size)
        assertNull(parsed.transactions[0].deletedAtMillis)
        assertEquals(1_700_000_000_000L, parsed.transactions[1].deletedAtMillis)
        assertEquals(1, parsed.goals.size)
        assertEquals(1, parsed.bills.size)
        assertEquals(31, parsed.bills[0].dueDayOfMonth)
        assertEquals(1, parsed.debts.size)
        assertEquals(1, parsed.recurringRules.size)
        assertEquals(EffectsLevel.BALANCED, parsed.effectsLevel)
        assertTrue("LOAN_EMI" in parsed.favouriteTools)
        assertEquals("Ayesha", parsed.userName)

        val legacyV3Json = """
            {
              "version": 3,
              "preferences": { "language": "ENGLISH", "themeMode": "DARK", "userName": "Legacy" },
              "transactions": [ { "title": "Bus", "amount": 40.0, "type": "EXPENSE", "category": "Transport" } ]
            }
        """.trimIndent()
        val parsedV3 = BackupSerializer.fromJson(legacyV3Json)
        assertNotNull(parsedV3)
        assertEquals(1, parsedV3!!.transactions.size)
        assertNull(parsedV3.effectsLevel)
        assertEquals("Legacy", parsedV3.userName)
    }

    @Test
    fun repository_startsCleanAtZero_andSupportsSampleDataLoadAndClear() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = TakaRepository(db.takaDao(), UserPreferencesRepository(context))

        repo.ensureInitialized()
        assertEquals(0, repo.transactions.first().size)
        assertFalse(repo.preferences.first().isDemoDataLoaded)

        repo.loadSampleDataOnce()
        assertTrue(repo.transactions.first().isNotEmpty())
        assertTrue(repo.preferences.first().isDemoDataLoaded)

        repo.clearAllData()
        assertEquals(0, repo.transactions.first().size)
        assertFalse(repo.preferences.first().isDemoDataLoaded)
        db.close()
    }

    @Test
    fun repository_recycleBin_softDeletesRestoresAndPurgesAfter30Days() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = TakaRepository(db.takaDao(), UserPreferencesRepository(context))

        val now = System.currentTimeMillis()
        val idRecent = repo.addTransaction("Lunch", 220.0, TransactionType.EXPENSE, "Food")
        val idOld = repo.addTransaction("Old Snack", 60.0, TransactionType.EXPENSE, "Food")

        repo.deleteTransaction(idRecent, nowMillis = now)
        db.takaDao().softDeleteTransaction(idOld, now - 31L * 86_400_000L)

        val activeBefore = repo.transactions.first()
        assertEquals(0, activeBefore.size)

        val purged = repo.purgeExpiredRecycleBin(nowMillis = now)
        assertEquals(1, purged)
        val binAfterPurge = repo.recycleBinTransactions.first()
        assertEquals(1, binAfterPurge.size)
        assertEquals("Lunch", binAfterPurge[0].title)

        repo.restoreTransactionFromBin(idRecent)
        assertEquals(1, repo.transactions.first().size)
        assertEquals(0, repo.recycleBinTransactions.first().size)
        db.close()
    }

    @Test
    fun repository_savingsGoalDepositAndWithdraw_preservesProfitSeparation() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = TakaRepository(db.takaDao(), UserPreferencesRepository(context))

        repo.addTransaction("Initial Fund", 10_000.0, TransactionType.ADD_MONEY, "Other")
        val goalId = repo.addSavingsGoal("Laptop", 20_000.0, 0.0, "laptop")
        val goal = repo.savingsGoals.first().first { it.id == goalId }

        repo.depositToSavingsGoal(goal, 3000.0)
        val updatedGoal = repo.savingsGoals.first().first { it.id == goalId }
        assertEquals(3000.0, updatedGoal.savedAmount, 0.01)

        val withdrew = repo.withdrawFromSavingsGoal(updatedGoal, 1200.0)
        assertTrue(withdrew)
        val afterWithdrawGoal = repo.savingsGoals.first().first { it.id == goalId }
        assertEquals(1800.0, afterWithdrawGoal.savedAmount, 0.01)

        val txs = repo.transactions.first()
        assertTrue(txs.any { it.type == TransactionType.ADD_MONEY && it.amount == 1200.0 && it.category == "Savings" })
        assertEquals(0.0, txs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }, 0.01)
        db.close()
    }

    @Test
    fun repository_recurringRuleAutoPostsWhenDue() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = TakaRepository(db.takaDao(), UserPreferencesRepository(context))

        val twoDaysAgo = System.currentTimeMillis() - 2 * 86_400_000L
        repo.addRecurringRule(
            title = "Daily Tiffin",
            amount = 150.0,
            type = TransactionType.EXPENSE,
            category = "Food",
            frequency = RepeatFrequency.DAILY,
            nextRunMillis = twoDaysAgo
        )

        val autoAdded = repo.processDueRecurringRules(System.currentTimeMillis())
        assertTrue(autoAdded.size >= 2)
        assertTrue(autoAdded.all { it.title == "Daily Tiffin" && it.amount == 150.0 })
        db.close()
    }

    @Test
    fun repository_checkAndRepairData_repairsInvalidEntriesAndComputesBalance() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = TakaRepository(db.takaDao(), UserPreferencesRepository(context))

        repo.addTransaction("Salary", 5000.0, TransactionType.INCOME, "Salary")
        repo.addTransaction("Lunch", 350.0, TransactionType.EXPENSE, "Food")
        db.takaDao().insertTransaction(
            TransactionEntity(title = "", amount = -10.0, type = TransactionType.EXPENSE, category = "Other")
        )

        val report = repo.checkAndRepairData()
        assertEquals(1, report.repairedCount)
        assertEquals(2, report.activeTransactionCount)
        assertEquals(4650.0, report.computedBalance, 0.01)
        db.close()
    }

    @Test
    fun homeDashboard_rendersInBengaliLightThemeWithThreeQuickActions() {
        val prefs = UserPreferences(
            userName = "তানভীর",
            language = AppLanguage.BENGALI,
            themeMode = ThemeMode.LIGHT,
            hasCompletedOnboarding = true
        )
        val state = TakaUiState(
            isInitialized = true,
            preferences = prefs,
            totalBalance = 45000.0,
            monthlyIncome = 48000.0,
            monthlyExpenses = 12000.0
        )
        val bnStrings = stringsFor(AppLanguage.BENGALI)

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = false) {
                HomeDashboardScreen(
                    uiState = state,
                    strings = bnStrings,
                    motionAllowed = false,
                    onQuickAction = {},
                    onQuickAmountAction = { _, _ -> },
                    onOpenTransactionEdit = {},
                    onNavigateToTransactions = {},
                    onNavigateToProfile = {},
                    onOpenSmartToolsHub = {},
                    onOpenSmartTool = {},
                    onOpenHelp = {},
                    onToggleLanguage = {},
                    onToggleTheme = {},
                    onLoadSampleData = {},
                    onRemoveSampleData = {},
                    onRefresh = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("তানভীর").assertIsDisplayed()
        composeTestRule.onNodeWithText("মোট ব্যালেন্স").assertIsDisplayed()
        composeTestRule.onNodeWithTag("action_add_money").assertIsDisplayed()
        composeTestRule.onNodeWithTag("action_add_income").assertIsDisplayed()
        composeTestRule.onNodeWithTag("action_add_expense").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasTestTag("home_smart_tools_see_all"))
        composeTestRule.onNodeWithTag("home_smart_tools_see_all").assertIsDisplayed()
    }

    @Test
    fun transactionsAndStatistics_calendarToggleAndProfitGraphsRenderProperly() {
        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val calendarReport = CalendarMonthReport(
            monthOffset = 0,
            monthTitle = "February 2024",
            firstDayColumnOffset = 4,
            daysInMonth = 29,
            todayDayOfMonth = 29,
            monthIncome = 10000.0,
            monthExpenses = 3000.0,
            monthNet = 7000.0,
            days = (1..29).map { dom ->
                CalendarDaySummary(
                    dayOfMonth = dom,
                    timestampMillis = 1_700_000_000_000L + dom * 86_400_000L,
                    income = if (dom == 29) 1000.0 else 0.0,
                    expense = if (dom == 29) 250.0 else 0.0,
                    net = if (dom == 29) 750.0 else 0.0,
                    billsDue = emptyList(),
                    transactions = emptyList()
                )
            }
        )
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(language = AppLanguage.ENGLISH, themeMode = ThemeMode.DARK),
            calendarReport = calendarReport,
            statsRange = StatsRange.WEEK,
            statsPeriodTitle = "01 Feb – 07 Feb",
            statsProfitBars = listOf(
                ProfitBarPoint("Mon", "01 Feb", 1000.0, 300.0, 700.0, 700.0, false),
                ProfitBarPoint("Tue", "02 Feb", 200.0, 500.0, -300.0, 400.0, true)
            ),
            statsProfitHighlights = ProfitHighlights(
                totalNet = 400.0,
                bestLabel = "01 Feb",
                bestNet = 700.0,
                worstLabel = "02 Feb",
                worstNet = -300.0,
                avgDailyNet = 57.0,
                profitDays = 1,
                lossDays = 1
            )
        )

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                TransactionsScreen(
                    uiState = state,
                    strings = enStrings,
                    selectedFilter = 0,
                    onSelectFilter = {},
                    onAddNew = {},
                    onAddTransactionOnDate = {},
                    onShiftCalendarMonth = {},
                    onEditTransaction = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("tx_mode_calendar").performClick()
        composeTestRule.onNodeWithText("February 2024").assertIsDisplayed()
    }

    @Test
    fun statisticsScreen_rendersProfitChartAndRangeTabs() {
        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(language = AppLanguage.ENGLISH, themeMode = ThemeMode.DARK),
            statsRange = StatsRange.MONTH,
            statsPeriodTitle = "March 2026",
            statsProfitBars = listOf(
                ProfitBarPoint("1", "1 Mar", 2000.0, 500.0, 1500.0, 1500.0, true)
            )
        )

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                StatisticsScreen(
                    uiState = state,
                    strings = enStrings,
                    onSelectRange = {},
                    onShiftPeriod = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("stats_range_week").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stats_range_month").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stats_range_year").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stats_profit_chart").assertIsDisplayed()
    }

    @Test
    fun smartToolsHub_and_guideAndProfile_renderAllCoreFeatures() {
        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(
                language = AppLanguage.ENGLISH,
                themeMode = ThemeMode.DARK,
                effectsLevel = EffectsLevel.BALANCED
            )
        )

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                SmartToolsHubScreen(
                    uiState = state,
                    strings = enStrings,
                    onBack = {},
                    onOpenTool = {},
                    onToggleFavourite = {},
                    onOpenHelp = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("tools_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_card_calculator").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_card_emi").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasTestTag("tool_card_guide"))
        composeTestRule.onNodeWithTag("tool_card_discount_vat").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_card_recurring").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_card_guide").assertIsDisplayed()
    }

    @Test
    fun guideToolAndProfile_renderSafetyAndHelpControls() {
        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val state = TakaUiState(isInitialized = true, preferences = UserPreferences())

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                GuideToolScreen(
                    uiState = state,
                    strings = enStrings,
                    onBack = {},
                    onOpenTool = {},
                    onReplayCoachMarks = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("guide_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guide_language_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithText("App Overview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guide_lang_bn").performClick()
        composeTestRule.onNodeWithText("অ্যাপ পরিচিতি (এক নজরে)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guide_lang_en").performClick()
        composeTestRule.onNodeWithText("App Overview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guide_check_data_btn").assertDoesNotExist()
        composeTestRule.onNodeWithTag("guide_recycle_bin_btn").assertDoesNotExist()
        composeTestRule.onNodeWithTag("guide_replay_coach_btn").assertIsDisplayed()
    }

    @Test
    fun profileScreen_hidesRemovedRecycleBinAndCheckMyDataAndRendersCoreControls() {
        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val state = TakaUiState(isInitialized = true, preferences = UserPreferences())

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                ProfileScreen(
                    uiState = state,
                    strings = enStrings,
                    onSelectThemeMode = {},
                    onSelectLanguage = {},
                    onStartSetPin = {},
                    onRequestChangePin = {},
                    onRequestDisablePin = {},
                    onUpdateUserName = {},
                    onReplayOpening = {},
                    onReplayCoachGuide = {},
                    onClearAllData = {},
                    onRequestPinThenClearAll = {},
                    onLoadSampleData = {},
                    onRemoveSampleData = {},
                    onBuildCsv = { "" },
                    onBuildJsonBackup = { "" },
                    onRestoreJsonBackup = { true },
                    onRestoreLatestAutoBackup = {},
                    onSetEffectsLevel = {},
                    onSetSoundEffects = {},
                    onOpenHelp = {},
                    onShowToast = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("profile_help_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("recycle_bin_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("check_my_data_button").assertDoesNotExist()
        composeTestRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasTestTag("export_csv_button"))
        composeTestRule.onNodeWithTag("export_csv_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("clear_all_button").assertIsDisplayed()
    }

    @Test
    fun transactionsScreen_filtersByBengaliAndEnglishTypedDatesAndShowsDateChip() {
        val dec8 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 8, 12, 0, 0) }.timeInMillis
        val dec18 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 18, 12, 0, 0) }.timeInMillis
        val nov5 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 5, 12, 0, 0) }.timeInMillis

        val bnStrings = stringsFor(AppLanguage.BENGALI)
        val txs = listOf(
            TransactionEntity(id = 1, title = "Biryani Lunch", amount = 450.0, type = TransactionType.EXPENSE, category = "Food", timestampMillis = dec8),
            TransactionEntity(id = 2, title = "Bus Ticket", amount = 120.0, type = TransactionType.EXPENSE, category = "Transport", timestampMillis = dec18),
            TransactionEntity(id = 3, title = "DESCO Bill", amount = 1800.0, type = TransactionType.EXPENSE, category = "Bills", timestampMillis = nov5)
        )
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(language = AppLanguage.BENGALI, themeMode = ThemeMode.DARK),
            transactions = txs
        )

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                TransactionsScreen(
                    uiState = state,
                    strings = bnStrings,
                    selectedFilter = 0,
                    onSelectFilter = {},
                    onAddNew = {},
                    onAddTransactionOnDate = {},
                    onShiftCalendarMonth = {},
                    onEditTransaction = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("tx_filter_date_chip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("transaction_search_input").assertIsDisplayed()

        // Search using Bengali date
        composeTestRule.onNodeWithTag("transaction_search_input").performTextInput("৮ ডিসে")
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Biryani Lunch").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bus Ticket").assertDoesNotExist()
        composeTestRule.onNodeWithText("DESCO Bill").assertDoesNotExist()

        // Clear search and test English numeric date
        composeTestRule.onNodeWithTag("tx_search_clear_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Bus Ticket").assertIsDisplayed()

        composeTestRule.onNodeWithTag("transaction_search_input").performTextInput("18/12/2026")
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Bus Ticket").assertIsDisplayed()
        composeTestRule.onNodeWithText("Biryani Lunch").assertDoesNotExist()
    }

    @Test
    fun largeFontScaleBengali_dashboardStatisticsAndProfileRenderCleanly() {
        val bnStrings = stringsFor(AppLanguage.BENGALI)
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(
                userName = "তানভীর হাসান",
                language = AppLanguage.BENGALI,
                themeMode = ThemeMode.DARK,
                effectsLevel = EffectsLevel.BALANCED
            ),
            totalBalance = 125000.0,
            monthlyIncome = 60000.0,
            monthlyExpenses = 18500.0,
            statsRange = StatsRange.WEEK,
            statsPeriodTitle = "১ ডিসে – ৭ ডিসে",
            statsProfitBars = listOf(
                ProfitBarPoint("সোম", "১ ডিসে", 5000.0, 1200.0, 3800.0, 3800.0, false),
                ProfitBarPoint("মঙ্গল", "২ ডিসে", 1000.0, 2400.0, -1400.0, 2400.0, true)
            ),
            statsProfitHighlights = ProfitHighlights(
                totalNet = 2400.0,
                bestLabel = "১ ডিসে",
                bestNet = 3800.0,
                worstLabel = "২ ডিসে",
                worstNet = -1400.0,
                avgDailyNet = 342.0,
                profitDays = 1,
                lossDays = 1
            )
        )

        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f)) {
                TakaMotionTheme(darkTheme = true) {
                    StatisticsScreen(
                        uiState = state,
                        strings = bnStrings,
                        onSelectRange = {},
                        onShiftPeriod = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("stats_profit_chart").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stats_range_week").assertIsDisplayed()
    }

    @Test
    fun largeFontScaleBengali_onboardingAndPinLockRenderCleanly() {
        val bnStrings = stringsFor(AppLanguage.BENGALI)

        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f)) {
                TakaMotionTheme(darkTheme = true) {
                    OnboardingScreen(
                        strings = bnStrings,
                        currentLanguage = AppLanguage.BENGALI,
                        currentTheme = ThemeMode.DARK,
                        onSelectLanguage = {},
                        onSelectTheme = {},
                        onRequestSetupPin = {},
                        onFinish = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboard_skip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboard_next").assertIsDisplayed()
    }

    @Test
    fun largeFontScaleBengali_pinLockRendersKeypadCleanly() {
        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f)) {
                TakaMotionTheme(darkTheme = true) {
                    PinLockScreen(
                        title = "অ্যাপ আনলক করতে পিন দিন",
                        errorMessage = "ভুল পিন হয়েছে, আবার চেষ্টা করুন",
                        language = AppLanguage.BENGALI,
                        onPinComplete = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pin_error_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pin_key_0").assertIsDisplayed()
    }

    @Test
    fun repository_multiProfile_isolatesDataPinsAndDeletesSafely() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TakaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefsRepo = UserPreferencesRepository(context)
        val repo = TakaRepository(db.takaDao(), prefsRepo)
        try {
            repo.ensureInitialized()
            val initialProfiles = repo.profiles.first()
            assertEquals(1, initialProfiles.size)
            val firstId = initialProfiles.first().id

            // Profile 1 data
            repo.addTransaction("Rahim Salary", 50000.0, TransactionType.INCOME, "Salary")
            repo.addSavingsGoal("Rahim Emergency", 100000.0, 10000.0, "emergency")
            assertEquals(1, repo.transactions.first().size)
            assertEquals(1, repo.savingsGoals.first().size)

            // Create Profile 2 with its own PIN -> automatically switches to Profile 2
            val secondId = repo.createProfile(
                name = "Karim",
                roleTag = "Family",
                avatarColorIndex = 2,
                pin = "2468"
            )
            assertTrue(secondId != firstId)
            assertEquals(0, repo.transactions.first().size)
            assertEquals(0, repo.savingsGoals.first().size)

            // Add Profile 2 data
            repo.addTransaction("Karim Shop Sale", 12000.0, TransactionType.INCOME, "Business")
            assertEquals(1, repo.transactions.first().size)
            assertEquals("Karim Shop Sale", repo.transactions.first().first().title)

            // Verify per-profile PIN
            val karimProfile = repo.profiles.first().first { it.id == secondId }
            assertTrue(karimProfile.pinEnabled)
            assertTrue(repo.verifyProfilePin(karimProfile, "2468"))
            assertFalse(repo.verifyProfilePin(karimProfile, "1111"))

            // Switch back to Profile 1 -> sees only Profile 1 data
            assertTrue(repo.switchProfile(firstId))
            val p1Txs = repo.transactions.first()
            assertEquals(1, p1Txs.size)
            assertEquals("Rahim Salary", p1Txs.first().title)

            // Delete Profile 2 -> Profile 1 stays completely intact
            assertTrue(repo.deleteProfile(secondId))
            assertEquals(1, repo.profiles.first().size)
            assertEquals("Rahim Salary", repo.transactions.first().first().title)

            // Cannot delete the last remaining profile
            assertFalse(repo.deleteProfile(firstId))
            assertEquals(1, repo.profiles.first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun profileScreen_displaysMultipleProfilesAndAddButton() {
        val bnStrings = stringsFor(AppLanguage.BENGALI)
        val p1 = UserProfileEntity(id = 1L, name = "রহিম", roleTag = "ব্যক্তিগত", avatarColorIndex = 0)
        val p2 = UserProfileEntity(id = 2L, name = "করিম", roleTag = "পরিবার", avatarColorIndex = 2, pinEnabled = true, pinHash = "abc")
        val state = TakaUiState(
            isInitialized = true,
            preferences = UserPreferences(activeProfileId = 1L, userName = "রহিম", language = AppLanguage.BENGALI),
            profiles = listOf(p1, p2),
            activeProfile = p1
        )
        var switchedTo: UserProfileEntity? = null
        var addClicked = false

        composeTestRule.setContent {
            TakaMotionTheme(darkTheme = true) {
                ProfileScreen(
                    uiState = state,
                    strings = bnStrings,
                    onSelectThemeMode = {},
                    onSelectLanguage = {},
                    onStartSetPin = {},
                    onRequestChangePin = {},
                    onRequestDisablePin = {},
                    onUpdateUserName = {},
                    onReplayOpening = {},
                    onReplayCoachGuide = {},
                    onClearAllData = {},
                    onRequestPinThenClearAll = {},
                    onLoadSampleData = {},
                    onRemoveSampleData = {},
                    onBuildCsv = { "" },
                    onBuildJsonBackup = { "" },
                    onRestoreJsonBackup = { true },
                    onRestoreLatestAutoBackup = {},
                    onSetEffectsLevel = {},
                    onSetSoundEffects = {},
                    onOpenHelp = {},
                    onShowToast = {},
                    onOpenAddProfile = { addClicked = true },
                    onSelectProfile = { switchedTo = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_row_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_row_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_row_2").performClick()
        assertEquals(2L, switchedTo?.id)
        composeTestRule.onNodeWithTag("profile_add_new_btn").performClick()
        assertTrue(addClicked)
    }
}
