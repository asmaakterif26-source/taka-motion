package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.localization.AppStrings
import com.example.localization.dailyMoneyTip
import com.example.localization.formatTaka
import com.example.localization.timeGreeting
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.AnimatedTakaCounter
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroTakaScene
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.components.TakaActionTile
import com.example.ui.components.TakaGoldCoin3D
import com.example.ui.components.TransactionRowItem
import com.example.ui.motion.rememberGyroTilt
import com.example.ui.screens.tools.SmartToolRoute
import com.example.ui.screens.tools.buildSmartToolDescriptors
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    motionAllowed: Boolean,
    onQuickAction: (TransactionType) -> Unit,
    onQuickAmountAction: (TransactionType, Double) -> Unit,
    onOpenTransactionEdit: (TransactionEntity) -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onOpenSmartToolsHub: () -> Unit,
    onOpenSmartTool: (SmartToolRoute) -> Unit,
    onOpenHelp: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onLoadSampleData: () -> Unit,
    onRemoveSampleData: () -> Unit,
    onRefresh: () -> Unit,
    onOpenProfileSwitcher: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    val activeColorIndex = uiState.activeProfile?.avatarColorIndex ?: 0
    val density = LocalDensity.current.density

    val tilt by rememberGyroTilt(enabled = motionAllowed)
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val shinePhase = if (motionAllowed) {
        val inf = rememberInfiniteTransition(label = "brand_shine")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "shine_p"
        ).value
    } else 0.5f

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            onRefresh()
            scope.launch {
                delay(650L)
                isRefreshing = false
            }
        },
        indicator = {
            if (isRefreshing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    TakaGoldCoin3D(size = 40.dp, spin = motionAllowed)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: Brand shine badge + Greeting + Name + Help / Language / Theme / Avatar
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.appName.uppercase(),
                            color = palette.goldPrimary.copy(alpha = 0.70f + 0.30f * shinePhase),
                            fontSize = 11.sp,
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = OutfitFontFamily
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenProfileSwitcher)
                                .padding(vertical = 2.dp)
                                .testTag("home_profile_switcher_trigger")
                        ) {
                            Text(
                                text = timeGreeting(strings),
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = uiState.preferences.userName,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = strings.switchProfileButton,
                                    tint = palette.goldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScreenHelpHeaderButton(
                                contentDescription = strings.helpButtonDesc,
                                testTag = "home_help_button",
                                onClick = onOpenHelp
                            )

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { onToggleLanguage() }
                                    .testTag("home_lang_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.ENGLISH) "বাং" else "EN",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { onToggleTheme() }
                                    .testTag("home_theme_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (palette.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "Theme",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            ProfileAvatarBadge(
                                name = uiState.preferences.userName,
                                colorIndex = activeColorIndex,
                                size = 44.dp,
                                cornerRadius = 14.dp,
                                modifier = Modifier
                                    .clickable { onNavigateToProfile() }
                                    .testTag("home_avatar_profile")
                            )
                        }
                    }
                }
            }

            // Optional Sample Data Banner when sample data is currently active
            if (uiState.preferences.isDemoDataLoaded) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, goldGlowBorder = true) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.sampleDataBanner,
                                color = palette.goldPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRemoveSampleData,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.testTag("home_remove_sample_data")
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = palette.expenseRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.removeSampleAction, color = palette.expenseRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Hero Balance Card + Today's In / Out / Net Bar + 3D Banknotes & Gold Coin
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_hero_card")
                        .graphicsLayer {
                            if (motionAllowed) {
                                cameraDistance = 16f * density
                                rotationX = tilt.first
                                rotationY = tilt.second
                            }
                        },
                    cornerRadius = 28.dp,
                    goldGlowBorder = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, top = 18.dp, bottom = 14.dp, end = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = strings.totalBalance,
                                    color = palette.textMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                AnimatedTakaCounter(
                                    targetAmount = uiState.totalBalance,
                                    language = lang,
                                    fontSizeSp = 34,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))

                                val netPositive = uiState.monthlyNet >= 0
                                val netColor = if (netPositive) palette.incomeGreen else palette.expenseRed
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(palette.glassSurfaceElevated)
                                        .border(1.dp, palette.glassBorder, RoundedCornerShape(99.dp))
                                        .padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (netPositive) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                        contentDescription = null,
                                        tint = netColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = (if (netPositive) "+" else "−") +
                                            formatTaka(abs(uiState.monthlyNet), lang) +
                                            " ${strings.thisMonth}",
                                        color = netColor,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HeroTakaScene(language = lang, motionAllowed = motionAllowed)
                        }

                        // Subtle golden shine bar under hero balance
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            palette.goldPrimary.copy(alpha = 0.55f + 0.35f * shinePhase),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        // Today's Profit/Loss 3-pill strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroTodayPill(
                                label = strings.todayIncomeLabel,
                                value = formatTaka(uiState.todaysIncome, lang),
                                color = palette.incomeGreen,
                                modifier = Modifier.weight(1f)
                            )
                            HeroTodayPill(
                                label = strings.todayExpenseLabel,
                                value = formatTaka(uiState.todaysExpense, lang),
                                color = palette.expenseRed,
                                modifier = Modifier.weight(1f)
                            )
                            val tNetPos = uiState.todaysNet >= 0.0
                            HeroTodayPill(
                                label = strings.todayNetLabel,
                                value = (if (tNetPos) "+" else "−") + formatTaka(abs(uiState.todaysNet), lang),
                                color = if (tNetPos) palette.incomeGreen else palette.expenseRed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Strictly 3 Quick Actions (Add Money, Add Income, Add Expense) + Quick Amount Chips
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("home_quick_actions"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TakaActionTile(
                            label = strings.addMoney,
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tag = "action_add_money",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickAction(TransactionType.ADD_MONEY) }
                        )
                        TakaActionTile(
                            label = strings.addIncome,
                            icon = Icons.Rounded.ArrowDownward,
                            tag = "action_add_income",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickAction(TransactionType.INCOME) }
                        )
                        TakaActionTile(
                            label = strings.addExpense,
                            icon = Icons.Rounded.ArrowUpward,
                            tag = "action_add_expense",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickAction(TransactionType.EXPENSE) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.quickAmountLabel,
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        listOf(100.0, 500.0, 1000.0).forEach { quickAmt ->
                            val chipLabel = formatTaka(quickAmt, lang)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(99.dp))
                                    .clickable { onQuickAmountAction(TransactionType.EXPENSE, quickAmt) }
                                    .testTag("quick_chip_${quickAmt.toInt()}")
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = chipLabel,
                                    color = palette.goldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 4 KPI Summary Tiles (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiSummaryTile(
                            label = strings.totalIncome,
                            value = formatTaka(uiState.monthlyIncome, lang),
                            sub = strings.thisMonth,
                            icon = Icons.Rounded.ArrowDownward,
                            accent = palette.incomeGreen,
                            modifier = Modifier.weight(1f)
                        )
                        KpiSummaryTile(
                            label = strings.totalExpenses,
                            value = formatTaka(uiState.monthlyExpenses, lang),
                            sub = strings.thisMonth,
                            icon = Icons.Rounded.ArrowUpward,
                            accent = palette.expenseRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val todayCountStr = if (lang == AppLanguage.BENGALI) {
                            toBengaliDigits(uiState.todaysTransactions.size.toString())
                        } else {
                            uiState.todaysTransactions.size.toString()
                        }
                        KpiSummaryTile(
                            label = strings.todaysTransactions,
                            value = todayCountStr,
                            sub = if (uiState.todaysTransactions.isNotEmpty()) {
                                (if (uiState.todaysNet >= 0) "+" else "−") + formatTaka(abs(uiState.todaysNet), lang)
                            } else "—",
                            icon = Icons.AutoMirrored.Rounded.List,
                            accent = palette.goldPrimary,
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        KpiSummaryTile(
                            label = strings.monthlySavings,
                            value = formatTaka(uiState.monthlySavings, lang),
                            sub = strings.thisMonth,
                            icon = Icons.Rounded.Savings,
                            accent = palette.goldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Smart Tools Horizontal Strip (Starred Favourites sorted first) + "See all"
            item {
                val tools = buildSmartToolDescriptors(strings, uiState)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.smartToolsTitle,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = OutfitFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = strings.seeAll,
                            color = palette.goldPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenSmartToolsHub() }
                                .testTag("home_smart_tools_see_all")
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tools.forEach { tool ->
                            val isFav = tool.route.name in uiState.preferences.favouriteTools
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, if (isFav) palette.goldPrimary else palette.glassBorder, RoundedCornerShape(99.dp))
                                    .clickable { onOpenSmartTool(tool.route) }
                                    .testTag("home_chip_${tool.route.name.lowercase()}")
                                    .padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                if (isFav) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.goldBright, modifier = Modifier.size(13.dp))
                                }
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = tool.title,
                                    tint = palette.goldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tool.title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (tool.alertCount > 0) {
                                    val badge = if (lang == AppLanguage.BENGALI) {
                                        toBengaliDigits(tool.alertCount.toString())
                                    } else {
                                        tool.alertCount.toString()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.expenseRed)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = badge,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Motivational Money Tip
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = palette.goldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.dailyTipLabel, color = palette.goldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(dailyMoneyTip(lang), color = palette.textMuted, fontSize = 12.5.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }

            // Recent Transactions Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recentTransactions,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Text(
                        text = strings.seeAll,
                        color = palette.goldPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToTransactions() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            if (uiState.transactions.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AnimatedMoneyEmptyState(
                            title = strings.noTxTitle,
                            subtitle = strings.noTxHint
                        )
                        if (!uiState.preferences.hasUsedSampleData) {
                            OutlinedButton(
                                onClick = onLoadSampleData,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("home_load_sample_data")
                            ) {
                                Text(strings.loadSampleAction, color = palette.goldPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                items(uiState.transactions.take(5), key = { it.id }) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        language = lang,
                        onClick = { onOpenTransactionEdit(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTodayPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glassSurfaceElevated)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = palette.textMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = color,
            style = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OutfitFontFamily,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun KpiSummaryTile(
    label: String,
    value: String,
    sub: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    valueColor: Color = accent,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    GlassCard(modifier = modifier, cornerRadius = 20.dp) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = value,
                color = valueColor,
                style = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                color = palette.textMuted,
                fontSize = 11.5.sp
            )
        }
    }
}
