package com.example.ui.screens.tools

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.pow

@Composable
fun LoanEmiToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onLogEmiExpense: (Double) -> Unit = {},
    onAutoScheduleEmi: (Double, String) -> Unit = { _, _ -> },
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val lang = uiState.preferences.language

    var principalText by remember { mutableStateOf("500000") }
    var rateText by remember { mutableStateOf("9.5") }
    var monthsText by remember { mutableStateOf("36") }

    val principal = (principalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val yearlyRate = (rateText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val months = (monthsText.toIntOrNull() ?: 0).coerceIn(1, 480)

    val emi = remember(principal, yearlyRate, months) {
        if (principal <= 0.0 || months <= 0) 0.0
        else if (yearlyRate == 0.0) principal / months
        else {
            val r = (yearlyRate / 12.0) / 100.0
            val factor = (1.0 + r).pow(months)
            principal * r * factor / (factor - 1.0)
        }
    }
    val totalPayable = emi * months
    val totalInterest = (totalPayable - principal).coerceAtLeast(0.0)
    val principalShare = if (totalPayable > 0.0) (principal / totalPayable).toFloat().coerceIn(0f, 1f) else 1f
    val animPrincipal by animateFloatAsState(principalShare, tween(700, easing = FastOutSlowInEasing), label = "emi_bar")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolLoanEmi,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        // Hero EMI Result Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, goldGlowBorder = true) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(strings.monthlyEmiLabel, color = palette.textMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatTaka(emi, lang),
                        color = palette.goldPrimary,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily,
                        modifier = Modifier.testTag("emi_monthly_output")
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.totalInterestLabel, color = palette.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = formatTaka(totalInterest, lang),
                                color = palette.expenseRed,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(strings.totalPayableLabel, color = palette.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = formatTaka(totalPayable, lang),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(palette.expenseRed.copy(alpha = 0.85f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animPrincipal)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(palette.incomeGreen)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.principalWord, color = palette.incomeGreen, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(strings.interestWord, color = palette.expenseRed, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Inputs & Quick Months Chips
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = principalText,
                        onValueChange = { principalText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.loanAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("emi_principal_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(strings.yearlyRateLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("emi_rate_input")
                        )
                        OutlinedTextField(
                            value = monthsText,
                            onValueChange = { monthsText = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text(strings.tenureMonthsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("emi_months_input")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(12, 24, 36, 60, 120).forEach { m ->
                            val active = months == m
                            val lbl = if (lang == AppLanguage.BENGALI) toBengaliDigits("${m}m") else "${m}m"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        if (active) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                        else Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
                                    )
                                    .border(1.dp, if (active) palette.goldButtonEnd else palette.glassBorder, RoundedCornerShape(99.dp))
                                    .clickable { monthsText = m.toString() }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) palette.onGold else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Direct Account Integration Actions for Loan EMI
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (emi > 0.0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLogEmiExpense(emi)
                        }
                    },
                    enabled = emi > 0.0,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.goldPrimary,
                        contentColor = palette.onGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("emi_log_expense_button")
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.logEmiExpenseButton, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center)
                }

                OutlinedButton(
                    onClick = {
                        if (emi > 0.0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAutoScheduleEmi(emi, "${strings.toolLoanEmi} (${months}m)")
                        }
                    },
                    enabled = emi > 0.0,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("emi_auto_schedule_button")
                ) {
                    Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.autoScheduleEmiButton, color = palette.goldPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

private data class GrowthYearPoint(
    val year: Int,
    val invested: Double,
    val totalValue: Double
)

@Composable
fun SavingsGrowthToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language

    var initialText by remember { mutableStateOf("25000") }
    var monthlyText by remember { mutableStateOf("5000") }
    var rateText by remember { mutableStateOf("8.5") }
    var yearsText by remember { mutableStateOf("5") }

    val initial = (initialText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val monthly = (monthlyText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val yearlyRate = (rateText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0)
    val years = (yearsText.toIntOrNull() ?: 1).coerceIn(1, 30)

    val yearlyPoints = remember(initial, monthly, yearlyRate, years) {
        val rMonthly = (yearlyRate / 12.0) / 100.0
        var balance = initial
        var invested = initial
        buildList {
            for (y in 1..years) {
                repeat(12) {
                    balance = balance * (1.0 + rMonthly) + monthly
                    invested += monthly
                }
                add(GrowthYearPoint(year = y, invested = invested, totalValue = balance))
            }
        }
    }

    val finalPoint = yearlyPoints.lastOrNull() ?: GrowthYearPoint(1, initial, initial)
    val interestEarned = (finalPoint.totalValue - finalPoint.invested).coerceAtLeast(0.0)
    val maxVal = finalPoint.totalValue.coerceAtLeast(1.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolSavingsGrowth,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, goldGlowBorder = true) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.finalValueLabel,
                            color = palette.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(palette.goldGlow)
                                .border(1.dp, palette.goldPrimary.copy(alpha = 0.4f), RoundedCornerShape(99.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(strings.estimateBadge, color = palette.goldPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatTaka(finalPoint.totalValue, lang),
                        color = palette.goldPrimary,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily,
                        modifier = Modifier.testTag("growth_final_value")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.totalInvestedLabel, color = palette.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatTaka(finalPoint.invested, lang), color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(strings.interestEarnedLabel, color = palette.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatTaka(interestEarned, lang), color = palette.incomeGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Inputs
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = initialText,
                            onValueChange = { initialText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(strings.initialDepositLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = monthlyText,
                            onValueChange = { monthlyText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(strings.monthlyDepositLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(strings.yearlyRateLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = yearsText,
                            onValueChange = { yearsText = it.filter { ch -> ch.isDigit() }.take(2) },
                            label = { Text(strings.yearsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Animated Year-by-Year Growth Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.yearByYearTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily
                    )
                    yearlyPoints.forEach { pt ->
                        val totalFrac by animateFloatAsState((pt.totalValue / maxVal).toFloat().coerceIn(0.05f, 1f), tween(600), label = "yr_${pt.year}")
                        val invFrac = (pt.invested / pt.totalValue.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                        val yrLabel = if (lang == AppLanguage.BENGALI) toBengaliDigits("${pt.year}Y") else "Y${pt.year}"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = yrLabel,
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(34.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.glassSurfaceElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(totalFrac)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(palette.goldPrimary)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(invFrac)
                                            .fillMaxHeight()
                                            .background(palette.incomeGreen)
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatTaka(pt.totalValue, lang),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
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
