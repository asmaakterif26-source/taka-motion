package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppLanguage
import com.example.data.local.EffectsLevel
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.ThemeMode
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.UserProfileEntity
import com.example.localization.HelpTopic
import com.example.localization.formatTaka
import com.example.localization.stringsFor
import com.example.ui.components.DeleteProfileConfirmDialog
import com.example.ui.components.FloatingGoldenParticles
import com.example.ui.components.GoldConfettiOverlay
import com.example.ui.components.ProfileEditorDialog
import com.example.ui.components.ProfileSwitcherBottomSheet
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.motion.AnimatedAuroraBackground
import com.example.ui.motion.CircularThemeRevealOverlay
import com.example.ui.motion.MoneyMomentOverlay
import com.example.ui.motion.RememberFpsPerformanceGuard
import com.example.ui.motion.ShimmerSkeletonDashboard
import com.example.ui.motion.SoundEffectsManager
import com.example.ui.motion.TakaHaptics
import com.example.ui.motion.isMotionAllowed
import com.example.ui.motion.particleCountForEffects
import com.example.ui.motion.rememberBatterySaverActive
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OpeningCinemaScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.tools.BillRemindersToolScreen
import com.example.ui.screens.tools.BudgetPlannerToolScreen
import com.example.ui.screens.tools.CalculatorToolScreen
import com.example.ui.screens.tools.CashNoteCounterToolScreen
import com.example.ui.screens.tools.DenaPaonaToolScreen
import com.example.ui.screens.tools.DiscountVatProfitToolScreen
import com.example.ui.screens.tools.FirstRunCoachMarksOverlay
import com.example.ui.screens.tools.GuideToolScreen
import com.example.ui.screens.tools.LoanEmiToolScreen
import com.example.ui.screens.tools.RecurringTransactionsToolScreen
import com.example.ui.screens.tools.SavingsChallengeToolScreen
import com.example.ui.screens.tools.SavingsGrowthToolScreen
import com.example.ui.screens.tools.SmartToolRoute
import com.example.ui.screens.tools.SmartToolsHubScreen
import com.example.ui.screens.tools.TopicHelpBottomSheet
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TakaMotionTheme
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    TRANSACTIONS,
    STATISTICS,
    SAVINGS,
    PROFILE
}

private enum class PinFlowMode {
    NONE,
    CREATE_NEW,
    VERIFY_FOR_CHANGE,
    VERIFY_FOR_DISABLE,
    VERIFY_FOR_RESET,
    VERIFY_FOR_PROFILE_SWITCH
}

private data class NavTabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private data class EditorRequest(
    val existing: TransactionEntity? = null,
    val depositGoal: SavingsGoalEntity? = null,
    val withdrawGoal: SavingsGoalEntity? = null,
    val initialType: TransactionType = TransactionType.EXPENSE,
    val initialAmount: Double? = null,
    val initialTimestampMillis: Long = System.currentTimeMillis()
)

@Composable
fun TakaMotionApp(
    viewModel: TakaViewModel = viewModel(),
    resumeTriggerCount: Int = 0,
    hasCrashRecoveryBanner: Boolean = false,
    onDismissCrashRecovery: () -> Unit = {},
    onPinSecurityChanged: (Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.preferences
    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val haptic = LocalHapticFeedback.current
    val batterySaver = rememberBatterySaverActive()

    var fpsDowngraded by remember { mutableStateOf(false) }
    val motionAllowed = isMotionAllowed(prefs, batterySaver, fpsDowngraded)
    val particleCount = particleCountForEffects(prefs, batterySaver, fpsDowngraded)

    val systemDark = isSystemInDarkTheme()
    val useDark = when (prefs.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var smartToolRoute by remember { mutableStateOf(SmartToolRoute.NONE) }
    var toolOpenedFromHub by remember { mutableStateOf(false) }
    var txFilter by remember { mutableIntStateOf(0) }
    var editorRequest by remember { mutableStateOf<EditorRequest?>(null) }
    var themeRevealTrigger by remember { mutableIntStateOf(0) }
    var activeHelpTopic by remember { mutableStateOf<HelpTopic?>(null) }
    var coachStep by remember { mutableIntStateOf(0) }

    // Multi-profile UI state
    var showProfileSwitcherSheet by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var deletingProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var pendingSwitchProfile by remember { mutableStateOf<UserProfileEntity?>(null) }

    // PIN flow state
    var pinFlowMode by remember { mutableStateOf(PinFlowMode.NONE) }
    var firstPinStep by remember { mutableStateOf<String?>(null) }
    var pinFlowError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun requestSwitchProfile(target: UserProfileEntity) {
        if (target.id == prefs.activeProfileId && !uiState.isAppLocked) {
            showProfileSwitcherSheet = false
            return
        }
        showProfileSwitcherSheet = false
        if (target.pinEnabled && target.pinHash.isNotEmpty()) {
            pendingSwitchProfile = target
            pinFlowError = null
            firstPinStep = null
            pinFlowMode = PinFlowMode.VERIFY_FOR_PROFILE_SWITCH
        } else {
            viewModel.switchProfile(target.id) { ok ->
                if (ok) {
                    TakaHaptics.success(haptic)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(strings.profileSwitchedToast.replace("%s", target.name))
                    }
                }
            }
        }
    }

    LaunchedEffect(prefs.pinEnabled) {
        onPinSecurityChanged(prefs.pinEnabled)
    }

    LaunchedEffect(resumeTriggerCount) {
        if (resumeTriggerCount > 0) {
            viewModel.refreshDashboardData()
        }
    }

    LaunchedEffect(uiState.goalCelebrationTick) {
        if (uiState.goalCelebrationTick > 0) {
            TakaHaptics.success(haptic)
            SoundEffectsManager.playCoinChime(prefs.soundEffectsEnabled)
            snackbarHostState.showSnackbar(strings.goalCelebrationToast)
        }
    }

    RememberFpsPerformanceGuard(
        enabled = prefs.effectsLevel == EffectsLevel.FULL &&
            !uiState.showOpeningCinema &&
            !uiState.isAppLocked &&
            smartToolRoute == SmartToolRoute.NONE &&
            !batterySaver &&
            !fpsDowngraded
    ) {
        fpsDowngraded = true
        viewModel.setEffectsLevel(EffectsLevel.BALANCED)
        coroutineScope.launch { snackbarHostState.showSnackbar(strings.performanceGuardToast) }
    }

    TakaMotionTheme(darkTheme = useDark) {
        val palette = LocalTakaPalette.current

        when {
            uiState.showOpeningCinema -> {
                OpeningCinemaScreen(
                    strings = strings,
                    language = prefs.language,
                    quickSplashMode = uiState.quickSplashMode,
                    effectsLevel = prefs.effectsLevel,
                    onFinished = { viewModel.onOpeningCinemaFinished() }
                )
            }

            pinFlowMode != PinFlowMode.NONE -> {
                BackHandler {
                    pinFlowMode = PinFlowMode.NONE
                    firstPinStep = null
                    pinFlowError = null
                    pendingSwitchProfile = null
                }
                val title = when (pinFlowMode) {
                    PinFlowMode.VERIFY_FOR_CHANGE,
                    PinFlowMode.VERIFY_FOR_DISABLE,
                    PinFlowMode.VERIFY_FOR_RESET -> strings.enterCurrentPinTitle
                    PinFlowMode.VERIFY_FOR_PROFILE_SWITCH -> strings.enterPinForProfileTitle.replace(
                        "%s",
                        pendingSwitchProfile?.name ?: ""
                    )
                    PinFlowMode.CREATE_NEW -> if (firstPinStep == null) strings.createPinTitle else strings.confirmPinTitle
                    PinFlowMode.NONE -> ""
                }
                PinLockScreen(
                    title = title,
                    errorMessage = pinFlowError,
                    language = prefs.language,
                    cancelLabel = strings.cancel,
                    showCancel = true,
                    onCancel = {
                        pinFlowMode = PinFlowMode.NONE
                        firstPinStep = null
                        pinFlowError = null
                        pendingSwitchProfile = null
                    },
                    onPinComplete = { pin ->
                        when (pinFlowMode) {
                            PinFlowMode.VERIFY_FOR_PROFILE_SWITCH -> {
                                val target = pendingSwitchProfile
                                if (target != null && viewModel.verifyProfilePin(target, pin)) {
                                    pinFlowMode = PinFlowMode.NONE
                                    pinFlowError = null
                                    pendingSwitchProfile = null
                                    viewModel.switchProfile(target.id) { ok ->
                                        if (ok) {
                                            TakaHaptics.success(haptic)
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(strings.profileSwitchedToast.replace("%s", target.name))
                                            }
                                        }
                                    }
                                } else {
                                    pinFlowError = strings.wrongPinError
                                }
                            }
                            PinFlowMode.VERIFY_FOR_DISABLE -> {
                                if (viewModel.verifyCurrentPin(pin)) {
                                    viewModel.disablePin()
                                    pinFlowMode = PinFlowMode.NONE
                                    pinFlowError = null
                                } else {
                                    pinFlowError = strings.wrongPinError
                                }
                            }
                            PinFlowMode.VERIFY_FOR_RESET -> {
                                if (viewModel.verifyCurrentPin(pin)) {
                                    viewModel.clearAllData()
                                    pinFlowMode = PinFlowMode.NONE
                                    pinFlowError = null
                                    coroutineScope.launch { snackbarHostState.showSnackbar(strings.delete) }
                                } else {
                                    pinFlowError = strings.wrongPinError
                                }
                            }
                            PinFlowMode.VERIFY_FOR_CHANGE -> {
                                if (viewModel.verifyCurrentPin(pin)) {
                                    pinFlowMode = PinFlowMode.CREATE_NEW
                                    firstPinStep = null
                                    pinFlowError = null
                                } else {
                                    pinFlowError = strings.wrongPinError
                                }
                            }
                            PinFlowMode.CREATE_NEW -> {
                                if (firstPinStep == null) {
                                    firstPinStep = pin
                                    pinFlowError = null
                                } else if (firstPinStep == pin) {
                                    viewModel.setPin(pin)
                                    pinFlowMode = PinFlowMode.NONE
                                    firstPinStep = null
                                    pinFlowError = null
                                    viewModel.completeOnboarding()
                                } else {
                                    firstPinStep = null
                                    pinFlowError = strings.pinMismatchError
                                }
                            }
                            PinFlowMode.NONE -> Unit
                        }
                    }
                )
            }

            uiState.isAppLocked -> {
                PinLockScreen(
                    title = strings.enterPinForProfileTitle.replace("%s", prefs.userName),
                    errorMessage = if (uiState.pinError != null) strings.wrongPinError else null,
                    language = prefs.language,
                    lockoutRemainingSeconds = uiState.pinLockoutRemainingSec,
                    lockoutMessageTemplate = strings.pinLockedOutMessage,
                    secondaryActionLabel = if (uiState.profiles.size > 1) strings.switchProfileButton else null,
                    onSecondaryAction = if (uiState.profiles.size > 1) {
                        { showProfileSwitcherSheet = true }
                    } else null,
                    onPinComplete = { pin -> viewModel.unlockWithPin(pin) }
                )
            }

            !prefs.hasCompletedOnboarding && uiState.isInitialized -> {
                OnboardingScreen(
                    strings = strings,
                    currentLanguage = prefs.language,
                    currentTheme = prefs.themeMode,
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onSelectTheme = { viewModel.setThemeMode(it) },
                    onRequestSetupPin = {
                        pinFlowMode = PinFlowMode.CREATE_NEW
                        firstPinStep = null
                        pinFlowError = null
                    },
                    onFinish = { viewModel.completeOnboarding() }
                )
            }

            else -> {
                fun popSmartTool() {
                    smartToolRoute = if (smartToolRoute != SmartToolRoute.HUB && toolOpenedFromHub) {
                        SmartToolRoute.HUB
                    } else {
                        toolOpenedFromHub = false
                        SmartToolRoute.NONE
                    }
                }

                when {
                    showProfileSwitcherSheet -> BackHandler { showProfileSwitcherSheet = false }
                    activeHelpTopic != null -> BackHandler { activeHelpTopic = null }
                    smartToolRoute != SmartToolRoute.NONE -> BackHandler { popSmartTool() }
                    currentTab != MainTab.HOME -> BackHandler { currentTab = MainTab.HOME }
                }

                // Strictly 5 bottom navigation tabs
                val navItems = listOf(
                    NavTabItem(MainTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
                    NavTabItem(MainTab.TRANSACTIONS, strings.navTransactions, Icons.AutoMirrored.Rounded.FormatListBulleted, Icons.AutoMirrored.Outlined.FormatListBulleted, "nav_transactions"),
                    NavTabItem(MainTab.STATISTICS, strings.navStatistics, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_statistics"),
                    NavTabItem(MainTab.SAVINGS, strings.navSavings, Icons.Rounded.Savings, Icons.Outlined.Savings, "nav_savings"),
                    NavTabItem(MainTab.PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.backgroundStart)
                ) {
                    val useNavigationRail = maxWidth >= 600.dp

                    AnimatedAuroraBackground(motionAllowed = motionAllowed)

                    FloatingGoldenParticles(
                        modifier = Modifier.fillMaxSize(),
                        particleCount = particleCount,
                        alphaScale = if (palette.isDark) 0.35f else 0.25f
                    )

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail) {
                                FloatingPillBottomBar(
                                    items = navItems,
                                    selectedTab = currentTab,
                                    onSelect = {
                                        currentTab = it
                                        smartToolRoute = SmartToolRoute.NONE
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useNavigationRail) {
                                NavigationRail(
                                    containerColor = palette.navBackground,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    navItems.forEach { item ->
                                        val selected = currentTab == item.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                currentTab = item.tab
                                                smartToolRoute = SmartToolRoute.NONE
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = palette.goldPrimary,
                                                selectedTextColor = palette.goldPrimary,
                                                indicatorColor = palette.glassSurfaceElevated,
                                                unselectedIconColor = palette.textMuted,
                                                unselectedTextColor = palette.textMuted
                                            ),
                                            modifier = Modifier.testTag(item.tag)
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 540.dp)
                                ) {
                                    if (!uiState.isInitialized) {
                                        ShimmerSkeletonDashboard()
                                    } else {
                                        AnimatedContent(
                                            targetState = currentTab to smartToolRoute,
                                            transitionSpec = {
                                                fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                                            },
                                            label = "tab_and_tool_transition"
                                        ) { (tab, toolRoute) ->
                                            when (toolRoute) {
                                                SmartToolRoute.HUB -> SmartToolsHubScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { smartToolRoute = SmartToolRoute.NONE },
                                                    onOpenTool = { route ->
                                                        toolOpenedFromHub = true
                                                        smartToolRoute = route
                                                    },
                                                    onToggleFavourite = { viewModel.toggleFavouriteTool(it) },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.SMART_TOOLS_HUB }
                                                )

                                                SmartToolRoute.CALCULATOR -> CalculatorToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onPushHistory = { expr, res -> viewModel.pushCalcHistory(expr, res) },
                                                    onClearHistory = { viewModel.clearCalcHistory() },
                                                    onUseAsExpense = { amt ->
                                                        editorRequest = EditorRequest(initialType = TransactionType.EXPENSE, initialAmount = amt)
                                                    },
                                                    onUseAsIncome = { amt ->
                                                        editorRequest = EditorRequest(initialType = TransactionType.INCOME, initialAmount = amt)
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.CALCULATOR }
                                                )

                                                SmartToolRoute.BUDGET_PLANNER -> BudgetPlannerToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onSaveLimit = { cat, limit -> viewModel.setCategoryBudget(cat, limit) },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.BUDGET_PLANNER }
                                                )

                                                SmartToolRoute.LOAN_EMI -> LoanEmiToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onLogEmiExpense = { emiAmt ->
                                                        viewModel.addTransaction(
                                                            title = strings.toolLoanEmi,
                                                            amount = emiAmt,
                                                            type = TransactionType.EXPENSE,
                                                            category = "Bills",
                                                            note = strings.monthlyEmiLabel
                                                        )
                                                        TakaHaptics.success(haptic)
                                                        SoundEffectsManager.playSuccessTone(prefs.soundEffectsEnabled)
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("${strings.emiLoggedToast} · ${formatTaka(emiAmt, prefs.language)}")
                                                        }
                                                    },
                                                    onAutoScheduleEmi = { emiAmt, title ->
                                                        viewModel.createEmiRecurringRule(emiAmt, title)
                                                        TakaHaptics.success(haptic)
                                                        SoundEffectsManager.playSuccessTone(prefs.soundEffectsEnabled)
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("${strings.emiRuleCreatedToast} · ${formatTaka(emiAmt, prefs.language)}")
                                                        }
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.LOAN_EMI }
                                                )

                                                SmartToolRoute.BILL_REMINDERS -> BillRemindersToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onAddBill = { name, amt, day -> viewModel.addBillReminder(name, amt, day) },
                                                    onMarkPaid = { bill ->
                                                        viewModel.markBillPaid(bill)
                                                        TakaHaptics.success(haptic)
                                                        SoundEffectsManager.playSuccessTone(prefs.soundEffectsEnabled)
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("${strings.billMarkedPaidToast} · ${formatTaka(bill.amount, prefs.language)}")
                                                        }
                                                    },
                                                    onDeleteBill = { id -> viewModel.deleteBillReminder(id) },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.BILL_REMINDERS }
                                                )

                                                SmartToolRoute.SAVINGS_GROWTH -> SavingsGrowthToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.SAVINGS_GROWTH }
                                                )

                                                SmartToolRoute.CASH_COUNTER -> CashNoteCounterToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onAddCashToBalance = { amt, denom ->
                                                        viewModel.addTransaction(
                                                            title = strings.toolCashCounter,
                                                            amount = amt,
                                                            type = TransactionType.ADD_MONEY,
                                                            category = "Cash",
                                                            denominationHint = denom
                                                        )
                                                        SoundEffectsManager.playCoinChime(prefs.soundEffectsEnabled)
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("${strings.cashAddedToast} · ${formatTaka(amt, prefs.language)}")
                                                        }
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.CASH_COUNTER }
                                                )

                                                SmartToolRoute.DENA_PAONA -> DenaPaonaToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onAddDebt = { person, dir, amt, due, note -> viewModel.addDebt(person, dir, amt, due, note) },
                                                    onPartialPay = { debt, pay -> viewModel.addDebtPayment(debt, pay) },
                                                    onSettle = { debt ->
                                                        viewModel.settleDebt(debt)
                                                        TakaHaptics.success(haptic)
                                                    },
                                                    onDeleteDebt = { id -> viewModel.deleteDebt(id) },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.DENA_PAONA }
                                                )

                                                SmartToolRoute.SAVINGS_CHALLENGE -> SavingsChallengeToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onUpdateConfig = { mode, base, gId -> viewModel.updateChallengeConfig(mode, base, gId) },
                                                    onToggleDay = { step, amt ->
                                                        viewModel.toggleChallengeStep(step, amt)
                                                        SoundEffectsManager.playKeyTick(prefs.soundEffectsEnabled)
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.SAVINGS_CHALLENGE }
                                                )

                                                SmartToolRoute.DISCOUNT_VAT_PROFIT -> DiscountVatProfitToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onUseAsExpense = { amt, label ->
                                                        editorRequest = EditorRequest(initialType = TransactionType.EXPENSE, initialAmount = amt)
                                                    },
                                                    onUseAsIncome = { amt, label ->
                                                        editorRequest = EditorRequest(initialType = TransactionType.INCOME, initialAmount = amt)
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.DISCOUNT_VAT_PROFIT }
                                                )

                                                SmartToolRoute.RECURRING_TX -> RecurringTransactionsToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onAddRule = { title, amt, type, cat, freq, next ->
                                                        viewModel.addRecurringRule(title, amt, type, cat, freq, next)
                                                    },
                                                    onTogglePause = { rule -> viewModel.toggleRecurringPause(rule) },
                                                    onDeleteRule = { id -> viewModel.deleteRecurringRule(id) },
                                                    onRunDueNow = {
                                                        viewModel.runDueRecurringNow { count ->
                                                            TakaHaptics.success(haptic)
                                                            val msg = if (count > 0) "${strings.recurringRanToast} ($count)" else strings.recurringRanToast
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        }
                                                    },
                                                    onOpenHelp = { activeHelpTopic = HelpTopic.RECURRING }
                                                )

                                                SmartToolRoute.GUIDE -> GuideToolScreen(
                                                    uiState = uiState,
                                                    strings = strings,
                                                    onBack = { popSmartTool() },
                                                    onOpenTool = { route ->
                                                        toolOpenedFromHub = true
                                                        smartToolRoute = route
                                                    },
                                                    onReplayCoachMarks = {
                                                        smartToolRoute = SmartToolRoute.NONE
                                                        currentTab = MainTab.HOME
                                                        coachStep = 0
                                                        viewModel.setCoachMarksCompleted(false)
                                                    }
                                                )

                                                SmartToolRoute.NONE -> when (tab) {
                                                    MainTab.HOME -> HomeDashboardScreen(
                                                        uiState = uiState,
                                                        strings = strings,
                                                        motionAllowed = motionAllowed,
                                                        onQuickAction = { tType ->
                                                            editorRequest = EditorRequest(initialType = tType)
                                                        },
                                                        onQuickAmountAction = { tType, amt ->
                                                            editorRequest = EditorRequest(initialType = tType, initialAmount = amt)
                                                        },
                                                        onOpenTransactionEdit = { tx ->
                                                            editorRequest = EditorRequest(existing = tx)
                                                        },
                                                        onNavigateToTransactions = {
                                                            txFilter = 0
                                                            currentTab = MainTab.TRANSACTIONS
                                                        },
                                                        onNavigateToProfile = { currentTab = MainTab.PROFILE },
                                                        onOpenSmartToolsHub = {
                                                            toolOpenedFromHub = false
                                                            smartToolRoute = SmartToolRoute.HUB
                                                        },
                                                        onOpenSmartTool = { route ->
                                                            toolOpenedFromHub = false
                                                            smartToolRoute = route
                                                        },
                                                        onOpenHelp = { activeHelpTopic = HelpTopic.HOME },
                                                        onToggleLanguage = {
                                                            val next = if (prefs.language == AppLanguage.ENGLISH) AppLanguage.BENGALI else AppLanguage.ENGLISH
                                                            viewModel.setLanguage(next)
                                                        },
                                                        onToggleTheme = {
                                                            themeRevealTrigger++
                                                            viewModel.setThemeMode(if (useDark) ThemeMode.LIGHT else ThemeMode.DARK)
                                                        },
                                                        onLoadSampleData = { viewModel.loadSampleDataOnce() },
                                                        onRemoveSampleData = { viewModel.clearAllData() },
                                                        onRefresh = { viewModel.refreshDashboardData() },
                                                        onOpenProfileSwitcher = { showProfileSwitcherSheet = true }
                                                    )

                                                    MainTab.TRANSACTIONS -> TransactionsScreen(
                                                        uiState = uiState,
                                                        strings = strings,
                                                        selectedFilter = txFilter,
                                                        onSelectFilter = { txFilter = it },
                                                        onAddNew = { tType ->
                                                            editorRequest = EditorRequest(initialType = tType)
                                                        },
                                                        onAddTransactionOnDate = { dateMillis ->
                                                            editorRequest = EditorRequest(
                                                                initialType = TransactionType.EXPENSE,
                                                                initialTimestampMillis = dateMillis
                                                            )
                                                        },
                                                        onShiftCalendarMonth = { delta -> viewModel.shiftCalendarMonth(delta) },
                                                        onEditTransaction = { tx ->
                                                            editorRequest = EditorRequest(existing = tx)
                                                        },
                                                        onDeleteTransaction = { id ->
                                                            TakaHaptics.delete(haptic)
                                                            viewModel.deleteTransaction(id)
                                                            coroutineScope.launch {
                                                                val res = snackbarHostState.showSnackbar(
                                                                    message = strings.movedToBinToast,
                                                                    actionLabel = strings.undoWord
                                                                )
                                                                if (res == SnackbarResult.ActionPerformed) {
                                                                    viewModel.undoLastAction()
                                                                }
                                                            }
                                                        },
                                                        onOpenHelp = { isCalendar ->
                                                            activeHelpTopic = if (isCalendar) HelpTopic.CALENDAR else HelpTopic.TRANSACTIONS
                                                        }
                                                    )

                                                    MainTab.STATISTICS -> StatisticsScreen(
                                                        uiState = uiState,
                                                        strings = strings,
                                                        onSelectRange = { range -> viewModel.setStatsRange(range) },
                                                        onShiftPeriod = { delta -> viewModel.shiftStatsPeriod(delta) },
                                                        onOpenHelp = { activeHelpTopic = HelpTopic.STATISTICS }
                                                    )

                                                    MainTab.SAVINGS -> SavingsScreen(
                                                        uiState = uiState,
                                                        strings = strings,
                                                        onAddGoal = { name, target, initial, iconKey ->
                                                            viewModel.addSavingsGoal(name, target, initial, iconKey)
                                                        },
                                                        onUpdateGoal = { goal -> viewModel.updateSavingsGoal(goal) },
                                                        onOpenDepositWithPicker = { goal ->
                                                            editorRequest = EditorRequest(depositGoal = goal)
                                                        },
                                                        onOpenWithdrawWithPicker = { goal ->
                                                            editorRequest = EditorRequest(withdrawGoal = goal)
                                                        },
                                                        onDeleteGoal = { id -> viewModel.deleteSavingsGoal(id) },
                                                        onOpenHelp = { activeHelpTopic = HelpTopic.SAVINGS }
                                                    )

                                                    MainTab.PROFILE -> ProfileScreen(
                                                        uiState = uiState,
                                                        strings = strings,
                                                        batterySaverActive = batterySaver,
                                                        onSelectThemeMode = { mode ->
                                                            themeRevealTrigger++
                                                            viewModel.setThemeMode(mode)
                                                        },
                                                        onSelectLanguage = { lang -> viewModel.setLanguage(lang) },
                                                        onStartSetPin = {
                                                            pinFlowMode = PinFlowMode.CREATE_NEW
                                                            firstPinStep = null
                                                            pinFlowError = null
                                                        },
                                                        onRequestChangePin = {
                                                            pinFlowMode = PinFlowMode.VERIFY_FOR_CHANGE
                                                            firstPinStep = null
                                                            pinFlowError = null
                                                        },
                                                        onRequestDisablePin = {
                                                            pinFlowMode = PinFlowMode.VERIFY_FOR_DISABLE
                                                            firstPinStep = null
                                                            pinFlowError = null
                                                        },
                                                        onUpdateUserName = { name -> viewModel.updateUserName(name) },
                                                        onReplayOpening = { viewModel.replayOpeningCinema() },
                                                        onReplayCoachGuide = {
                                                            smartToolRoute = SmartToolRoute.NONE
                                                            currentTab = MainTab.HOME
                                                            coachStep = 0
                                                            viewModel.setCoachMarksCompleted(false)
                                                        },
                                                        onClearAllData = {
                                                            viewModel.clearAllData()
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(strings.delete) }
                                                        },
                                                        onRequestPinThenClearAll = {
                                                            pinFlowMode = PinFlowMode.VERIFY_FOR_RESET
                                                            firstPinStep = null
                                                            pinFlowError = null
                                                        },
                                                        onLoadSampleData = {
                                                            viewModel.loadSampleDataOnce()
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(strings.save) }
                                                        },
                                                        onRemoveSampleData = {
                                                            viewModel.clearAllData()
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(strings.removeSampleAction) }
                                                        },
                                                        onBuildCsv = { viewModel.buildCsvExport() },
                                                        onBuildJsonBackup = { viewModel.buildJsonBackup() },
                                                        onRestoreJsonBackup = { raw -> viewModel.restoreJsonBackup(raw) },
                                                        onRestoreLatestAutoBackup = {
                                                            viewModel.restoreLatestAutoBackup { ok ->
                                                                coroutineScope.launch {
                                                                    snackbarHostState.showSnackbar(if (ok) strings.restoreSuccess else strings.restoreFailed)
                                                                }
                                                            }
                                                        },
                                                        onSetEffectsLevel = { lvl ->
                                                            fpsDowngraded = false
                                                            viewModel.setEffectsLevel(lvl)
                                                        },
                                                        onSetSoundEffects = { viewModel.setSoundEffectsEnabled(it) },
                                                        onOpenHelp = { activeHelpTopic = HelpTopic.PROFILE },
                                                        onShowToast = { msg ->
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        },
                                                        onOpenAddProfile = { showAddProfileDialog = true },
                                                        onSelectProfile = { target -> requestSwitchProfile(target) },
                                                        onEditProfile = { target -> editingProfile = target },
                                                        onDeleteProfile = { target -> deletingProfile = target }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Circular Theme Reveal wave
                    CircularThemeRevealOverlay(
                        triggerKey = themeRevealTrigger,
                        color = palette.goldPrimary,
                        motionAllowed = motionAllowed,
                        onFinished = { themeRevealTrigger = 0 }
                    )

                    // Money Moments Overlay
                    MoneyMomentOverlay(
                        event = uiState.moneyMomentEvent,
                        motionAllowed = motionAllowed,
                        language = prefs.language,
                        onFinished = { viewModel.consumeMoneyMoment() }
                    )

                    // Gold Confetti Burst on Savings Goal or Challenge reaching 100%
                    GoldConfettiOverlay(
                        triggerKey = uiState.goalCelebrationTick,
                        onFinished = { viewModel.consumeGoalCelebration() }
                    )

                    // First-run Coach Marks Tour
                    if (uiState.isInitialized &&
                        prefs.hasCompletedOnboarding &&
                        !prefs.hasCompletedCoachMarks &&
                        !hasCrashRecoveryBanner &&
                        smartToolRoute == SmartToolRoute.NONE &&
                        currentTab == MainTab.HOME
                    ) {
                        FirstRunCoachMarksOverlay(
                            currentStep = coachStep,
                            language = prefs.language,
                            strings = strings,
                            onNext = { coachStep++ },
                            onSkip = { viewModel.setCoachMarksCompleted(true) },
                            onFinish = { viewModel.setCoachMarksCompleted(true) }
                        )
                    }
                }

                // Crash Recovery Dialog if previous session crashed
                if (hasCrashRecoveryBanner) {
                    AlertDialog(
                        onDismissRequest = onDismissCrashRecovery,
                        title = { Text(strings.crashRecoveryTitle, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
                        text = { Text(strings.crashRecoveryDesc, fontSize = 13.5.sp) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    currentTab = MainTab.HOME
                                    smartToolRoute = SmartToolRoute.NONE
                                    onDismissCrashRecovery()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold)
                            ) { Text(strings.goHomeButton, fontWeight = FontWeight.Bold) }
                        },
                        dismissButton = {
                            OutlinedButton(
                                onClick = {
                                    viewModel.restoreLatestAutoBackup { ok ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(if (ok) strings.restoreSuccess else strings.restoreFailed)
                                        }
                                    }
                                    onDismissCrashRecovery()
                                }
                            ) { Text(strings.restoreAutoBackupButton) }
                        }
                    )
                }

                // Topic Help Bottom Sheet triggered by any "?" button
                activeHelpTopic?.let { topic ->
                    TopicHelpBottomSheet(
                        topic = topic,
                        language = prefs.language,
                        strings = strings,
                        onDismiss = { activeHelpTopic = null },
                        onOpenFullGuide = {
                            toolOpenedFromHub = false
                            smartToolRoute = SmartToolRoute.GUIDE
                        }
                    )
                }

                // Transaction / Goal Deposit / Goal Withdraw Bottom Sheet
                editorRequest?.let { req ->
                    TransactionEditorSheet(
                        existingTransaction = req.existing,
                        depositGoal = req.depositGoal,
                        withdrawGoal = req.withdrawGoal,
                        initialType = req.initialType,
                        initialAmount = req.initialAmount,
                        initialTimestampMillis = req.initialTimestampMillis,
                        currentBalance = uiState.totalBalance,
                        language = prefs.language,
                        strings = strings,
                        onDismiss = { editorRequest = null },
                        onShowErrorToast = { msg ->
                            TakaHaptics.warning(haptic)
                            SoundEffectsManager.playWarningTone(prefs.soundEffectsEnabled)
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onSave = { title, amount, type, category, note, denomHint, tsMillis ->
                            val existing = req.existing
                            if (existing != null) {
                                viewModel.updateTransaction(
                                    existing.copy(
                                        title = title,
                                        amount = amount,
                                        type = type,
                                        category = category,
                                        note = note,
                                        denominationHint = denomHint,
                                        timestampMillis = tsMillis
                                    )
                                )
                                SoundEffectsManager.playSuccessTone(prefs.soundEffectsEnabled)
                            } else {
                                viewModel.addTransaction(
                                    title = title,
                                    amount = amount,
                                    type = type,
                                    category = category,
                                    note = note,
                                    denominationHint = denomHint,
                                    timestampMillis = tsMillis
                                )
                                TakaHaptics.success(haptic)
                                val isIncomeLike = type == TransactionType.INCOME || type == TransactionType.ADD_MONEY
                                if (isIncomeLike) {
                                    SoundEffectsManager.playCoinChime(prefs.soundEffectsEnabled)
                                } else {
                                    SoundEffectsManager.playSuccessTone(prefs.soundEffectsEnabled)
                                }
                            }
                            editorRequest = null
                        },
                        onDepositGoal = { goal, amt ->
                            viewModel.depositToGoal(goal, amt)
                            TakaHaptics.success(haptic)
                            SoundEffectsManager.playCoinChime(prefs.soundEffectsEnabled)
                            editorRequest = null
                        },
                        onWithdrawGoal = { goal, amt ->
                            viewModel.withdrawFromGoal(goal, amt)
                            TakaHaptics.success(haptic)
                            SoundEffectsManager.playCoinChime(prefs.soundEffectsEnabled)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("${strings.goalWithdrawnToast} · ${formatTaka(amt, prefs.language)}")
                            }
                            editorRequest = null
                        },
                        onDelete = if (req.existing != null) {
                            { id ->
                                TakaHaptics.delete(haptic)
                                viewModel.deleteTransaction(id)
                                editorRequest = null
                                coroutineScope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = strings.movedToBinToast,
                                        actionLabel = strings.undoWord
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.undoLastAction()
                                    }
                                }
                            }
                        } else null
                    )
                }
            }
        }

        // Global Multi-Profile Sheets & Dialogs (accessible from Home, Profile, and Lock Screen)
        if (showProfileSwitcherSheet) {
            ProfileSwitcherBottomSheet(
                profiles = uiState.profiles,
                activeProfileId = prefs.activeProfileId,
                strings = strings,
                onDismiss = { showProfileSwitcherSheet = false },
                onSelectProfile = { target -> requestSwitchProfile(target) },
                onAddProfile = {
                    showProfileSwitcherSheet = false
                    showAddProfileDialog = true
                },
                onEditProfile = { target ->
                    showProfileSwitcherSheet = false
                    editingProfile = target
                },
                onDeleteProfile = { target ->
                    showProfileSwitcherSheet = false
                    deletingProfile = target
                }
            )
        }

        if (showAddProfileDialog || editingProfile != null) {
            val targetEdit = editingProfile
            ProfileEditorDialog(
                existing = targetEdit,
                strings = strings,
                onDismiss = {
                    showAddProfileDialog = false
                    editingProfile = null
                },
                onConfirm = { name, roleTag, colorIndex, pin ->
                    if (targetEdit == null) {
                        viewModel.createProfile(
                            name = name,
                            roleTag = roleTag,
                            avatarColorIndex = colorIndex,
                            pin = pin
                        ) {
                            TakaHaptics.success(haptic)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(strings.profileCreatedToast.replace("%s", name))
                            }
                        }
                    } else {
                        viewModel.updateProfileDetails(targetEdit.id, name, roleTag, colorIndex)
                        TakaHaptics.success(haptic)
                    }
                    showAddProfileDialog = false
                    editingProfile = null
                }
            )
        }

        deletingProfile?.let { target ->
            DeleteProfileConfirmDialog(
                profile = target,
                strings = strings,
                onDismiss = { deletingProfile = null },
                onConfirmDelete = {
                    deletingProfile = null
                    viewModel.deleteProfile(target.id) { ok ->
                        if (ok) {
                            TakaHaptics.delete(haptic)
                            coroutineScope.launch { snackbarHostState.showSnackbar(strings.profileDeletedToast) }
                        }
                    }
                }
            )
        }
    }
}

/**
 * Floating Pill Bottom Navigation Bar (5 tabs only).
 */
@Composable
private fun FloatingPillBottomBar(
    items: List<NavTabItem>,
    selectedTab: MainTab,
    onSelect: (MainTab) -> Unit
) {
    val palette = LocalTakaPalette.current
    val selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(palette.navBackground)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(26.dp))
                .padding(6.dp)
        ) {
            val tabWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "nav_indicator"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(palette.glassSurfaceElevated, palette.glassSurface)
                            )
                        )
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(20.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    items.forEach { item ->
                        val selected = item.tab == selectedTab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSelect(item.tab) }
                                .padding(horizontal = 2.dp, vertical = 6.dp)
                                .testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (selected) palette.goldPrimary else palette.textMuted,
                                modifier = Modifier.size(if (selected) 22.dp else 20.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                color = if (selected) palette.goldPrimary else palette.textMuted,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
