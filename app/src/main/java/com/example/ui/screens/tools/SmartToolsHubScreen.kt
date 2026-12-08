package com.example.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

enum class SmartToolRoute {
    NONE,
    HUB,
    CALCULATOR,
    BUDGET_PLANNER,
    LOAN_EMI,
    BILL_REMINDERS,
    SAVINGS_GROWTH,
    CASH_COUNTER,
    DENA_PAONA,
    SAVINGS_CHALLENGE,
    DISCOUNT_VAT_PROFIT,
    RECURRING_TX,
    GUIDE
}

data class SmartToolDescriptor(
    val route: SmartToolRoute,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val alertCount: Int = 0,
    val tag: String
)

fun buildSmartToolDescriptors(
    strings: AppStrings,
    uiState: TakaUiState
): List<SmartToolDescriptor> {
    val raw = listOf(
        SmartToolDescriptor(
            route = SmartToolRoute.CALCULATOR,
            title = strings.toolCalculator,
            description = strings.toolCalculatorDesc,
            icon = Icons.Rounded.Calculate,
            tag = "tool_card_calculator"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.BUDGET_PLANNER,
            title = strings.toolBudgetPlanner,
            description = strings.toolBudgetPlannerDesc,
            icon = Icons.Rounded.PieChart,
            alertCount = uiState.overBudgetCount,
            tag = "tool_card_budget"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.LOAN_EMI,
            title = strings.toolLoanEmi,
            description = strings.toolLoanEmiDesc,
            icon = Icons.Rounded.AccountBalance,
            tag = "tool_card_emi"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.BILL_REMINDERS,
            title = strings.toolBillReminders,
            description = strings.toolBillRemindersDesc,
            icon = Icons.Rounded.NotificationsActive,
            alertCount = uiState.billsAlertCount,
            tag = "tool_card_bills"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.SAVINGS_GROWTH,
            title = strings.toolSavingsGrowth,
            description = strings.toolSavingsGrowthDesc,
            icon = Icons.Rounded.TrendingUp,
            tag = "tool_card_growth"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.CASH_COUNTER,
            title = strings.toolCashCounter,
            description = strings.toolCashCounterDesc,
            icon = Icons.Rounded.Payments,
            tag = "tool_card_cash_counter"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.DENA_PAONA,
            title = strings.toolDenaPaona,
            description = strings.toolDenaPaonaDesc,
            icon = Icons.Rounded.Handshake,
            alertCount = uiState.overdueDebtsCount,
            tag = "tool_card_dena_paona"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.SAVINGS_CHALLENGE,
            title = strings.toolSavingsChallenge,
            description = strings.toolSavingsChallengeDesc,
            icon = Icons.Rounded.EmojiEvents,
            tag = "tool_card_savings_challenge"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.DISCOUNT_VAT_PROFIT,
            title = strings.toolDiscountVatProfit,
            description = strings.toolDiscountVatProfitDesc,
            icon = Icons.Rounded.Percent,
            tag = "tool_card_discount_vat"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.RECURRING_TX,
            title = strings.toolRecurringTx,
            description = strings.toolRecurringTxDesc,
            icon = Icons.Rounded.AutoMode,
            alertCount = uiState.autoAddedRecurring.size,
            tag = "tool_card_recurring"
        ),
        SmartToolDescriptor(
            route = SmartToolRoute.GUIDE,
            title = strings.toolGuide,
            description = strings.toolGuideDesc,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            tag = "tool_card_guide"
        )
    )
    return sortToolsWithFavourites(raw, uiState.preferences.favouriteTools)
}

fun sortToolsWithFavourites(
    tools: List<SmartToolDescriptor>,
    favourites: Set<String>
): List<SmartToolDescriptor> {
    if (favourites.isEmpty()) return tools
    val fav = tools.filter { it.route.name in favourites }
    val rest = tools.filterNot { it.route.name in favourites }
    return fav + rest
}

@Composable
fun ToolScreenTopBar(
    title: String,
    onBack: () -> Unit,
    onHelp: (() -> Unit)? = null,
    helpContentDescription: String = "Help",
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalTakaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.glassSurface)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                .clickable(onClick = onBack)
                .testTag("tool_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OutfitFontFamily,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (onHelp != null || trailing != null) {
            Spacer(Modifier.width(8.dp))
        }
        if (onHelp != null) {
            ScreenHelpHeaderButton(
                contentDescription = helpContentDescription,
                testTag = "tool_help_button",
                onClick = onHelp
            )
        }
        if (trailing != null) {
            if (onHelp != null) Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}

@Composable
fun SmartToolsHubScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenTool: (SmartToolRoute) -> Unit,
    onToggleFavourite: (String) -> Unit = {},
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    var rawQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(rawQuery) {
        if (rawQuery.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(300)
            debouncedQuery = rawQuery
        }
    }
    val allTools = buildSmartToolDescriptors(strings, uiState)
    val tools = remember(allTools, debouncedQuery) {
        val q = debouncedQuery.trim().lowercase()
        if (q.isEmpty()) allTools
        else allTools.filter {
            it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ToolScreenTopBar(
            title = strings.smartToolsTitle,
            onBack = onBack,
            onHelp = onOpenHelp,
            helpContentDescription = strings.helpButtonDesc
        )

        OutlinedTextField(
            value = rawQuery,
            onValueChange = { rawQuery = it },
            placeholder = { Text(strings.searchToolsPlaceholder, fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.goldPrimary,
                unfocusedBorderColor = palette.glassBorder,
                focusedContainerColor = palette.glassSurface,
                unfocusedContainerColor = palette.glassSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("tools_search_input")
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 108.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tools, key = { it.route.name }) { tool ->
                val isFav = tool.route.name in uiState.preferences.favouriteTools
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 166.dp)
                        .testTag(tool.tag),
                    cornerRadius = 22.dp,
                    goldGlowBorder = isFav,
                    onClick = { onOpenTool(tool.route) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(palette.goldGlow, palette.glassSurface)
                                        )
                                    )
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = tool.title,
                                    tint = palette.goldPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (tool.alertCount > 0) {
                                    val badgeNum = if (lang == AppLanguage.BENGALI) {
                                        toBengaliDigits(tool.alertCount.toString())
                                    } else {
                                        tool.alertCount.toString()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.expenseRed)
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = badgeNum,
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.width(2.dp))
                                }

                                IconButton(
                                    onClick = { onToggleFavourite(tool.route.name) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("fav_${tool.route.name.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = strings.favouritesLabel,
                                        tint = if (isFav) palette.goldBright else palette.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Column {
                            Text(
                                text = tool.title,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.5.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = tool.description,
                                color = palette.textMuted,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
