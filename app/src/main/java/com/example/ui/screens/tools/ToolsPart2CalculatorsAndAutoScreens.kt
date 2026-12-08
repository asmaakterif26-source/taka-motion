package com.example.ui.screens.tools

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.BUDGET_CATEGORIES
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RepeatFrequency
import com.example.data.local.TransactionType
import com.example.localization.AppStrings
import com.example.localization.formatNumber
import com.example.localization.formatTaka
import com.example.localization.formatTimestamp
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

// 9. Discount, VAT and Profit Calculator (Auto-Calculates & Logs to Accounts)
@Composable
fun DiscountVatProfitToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onUseAsExpense: (Double, String) -> Unit,
    onUseAsIncome: (Double, String) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    var tab by remember { mutableIntStateOf(0) } // 0=Discount, 1=VAT, 2=Profit

    var originalPrice by remember { mutableStateOf("2500") }
    var discountPct by remember { mutableStateOf("15") }

    var vatInputAmt by remember { mutableStateOf("1000") }
    var vatPct by remember { mutableStateOf("15") }
    var addVat by remember { mutableStateOf(true) }

    var costPrice by remember { mutableStateOf("800") }
    var sellPrice by remember { mutableStateOf("1200") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolDiscountVatProfit,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(strings.discountTab, strings.vatTab, strings.profitTab).forEachIndexed { idx, lbl ->
                    val sel = tab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) palette.goldPrimary else palette.glassSurface)
                            .clickable { tab = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, goldGlowBorder = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (tab) {
                        0 -> {
                            val orig = originalPrice.toDoubleOrNull() ?: 0.0
                            val disc = (discountPct.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
                            val saved = orig * (disc / 100.0)
                            val finalAmt = orig - saved

                            OutlinedTextField(
                                value = originalPrice,
                                onValueChange = { originalPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.originalPriceLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("discount_orig_input")
                            )
                            OutlinedTextField(
                                value = discountPct,
                                onValueChange = { discountPct = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.discountPercentLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("discount_pct_input")
                            )

                            Text("${strings.finalPriceLabel}: ${formatTaka(finalAmt, lang, true)}", color = palette.goldPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily)
                            Text("${strings.amountSavedLabel}: ${formatTaka(saved, lang, true)}", color = palette.incomeGreen, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

                            Button(
                                onClick = { if (finalAmt > 0) onUseAsExpense(finalAmt, strings.discountTab) },
                                enabled = finalAmt > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("discount_log_expense")
                            ) { Text(strings.logFinalPriceExpense, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center) }
                        }

                        1 -> {
                            val amt = vatInputAmt.toDoubleOrNull() ?: 0.0
                            val pct = (vatPct.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                            val baseAmt = if (addVat) amt else amt / (1.0 + pct / 100.0)
                            val vatAmt = if (addVat) amt * (pct / 100.0) else amt - baseAmt
                            val totalAmt = if (addVat) amt + vatAmt else amt

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(true to strings.addVatMode, false to strings.removeVatMode).forEach { (isAdd, lbl) ->
                                    val sel = addVat == isAdd
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (sel) palette.goldPrimary else palette.glassSurfaceElevated)
                                            .clickable { addVat = isAdd }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lbl,
                                            color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = vatInputAmt,
                                onValueChange = { vatInputAmt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.amountLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("vat_amt_input")
                            )
                            OutlinedTextField(
                                value = vatPct,
                                onValueChange = { vatPct = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.vatPercentLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("vat_pct_input")
                            )

                            Text("${strings.finalPriceLabel}: ${formatTaka(totalAmt, lang, true)}", color = palette.goldPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily)
                            Text("${strings.baseAmountLabel}: ${formatTaka(baseAmt, lang, true)} · ${strings.vatAmountLabel}: ${formatTaka(vatAmt, lang, true)}", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)

                            Button(
                                onClick = { if (totalAmt > 0) onUseAsExpense(totalAmt, strings.vatTab) },
                                enabled = totalAmt > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vat_log_total_expense")
                            ) { Text(strings.logFinalPriceExpense, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center) }

                            OutlinedButton(
                                onClick = { if (vatAmt > 0) onUseAsExpense(vatAmt, strings.vatAmountLabel) },
                                enabled = vatAmt > 0,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vat_log_only_expense")
                            ) { Text("${strings.logVatExpense} (${formatTaka(vatAmt, lang, true)})", fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center) }
                        }

                        else -> {
                            val cost = costPrice.toDoubleOrNull() ?: 0.0
                            val sell = sellPrice.toDoubleOrNull() ?: 0.0
                            val profit = sell - cost
                            val margin = if (sell > 0.0) (profit / sell) * 100.0 else 0.0

                            OutlinedTextField(
                                value = costPrice,
                                onValueChange = { costPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.costPriceLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("profit_cost_input")
                            )
                            OutlinedTextField(
                                value = sellPrice,
                                onValueChange = { sellPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(strings.sellingPriceLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("profit_sell_input")
                            )

                            Text(
                                text = "${strings.profitAmountLabel}: ${formatTaka(profit, lang, true)}",
                                color = if (profit >= 0) palette.incomeGreen else palette.expenseRed,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                            Text(
                                text = "${strings.profitMarginLabel}: ${formatNumber(margin, lang, 1)}%",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Button(
                                onClick = { if (profit > 0) onUseAsIncome(profit, strings.profitTab) },
                                enabled = profit > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.incomeGreen, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profit_log_income")
                            ) { Text(strings.logProfitIncome, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center) }
                        }
                    }
                }
            }
        }
    }
}

// 10. Recurring Transactions (Auto-Accounting Engine)
@Composable
fun RecurringTransactionsToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onAddRule: (String, Double, TransactionType, String, RepeatFrequency, Long) -> Unit,
    onTogglePause: (RecurringRuleEntity) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onRunDueNow: () -> Unit = {},
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    var showAddDialog by remember { mutableStateOf(false) }
    var showAutoReview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ToolScreenTopBar(
            title = strings.toolRecurringTx,
            onBack = onBack,
            onHelp = onOpenHelp,
            helpContentDescription = strings.helpButtonDesc,
            trailing = {
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_recurring_rule_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addRuleButton, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRunDueNow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("recurring_run_due_now")
            ) {
                Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.runDueNowButton, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, maxLines = 2, textAlign = TextAlign.Center)
            }
            if (uiState.autoAddedRecurring.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showAutoReview = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("recurring_review_auto_added")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${strings.reviewAutoAddedButton} (${uiState.autoAddedRecurring.size})", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, maxLines = 2, textAlign = TextAlign.Center)
                }
            }
        }

        if (uiState.recurringRules.isEmpty()) {
            AnimatedMoneyEmptyState(title = strings.noRecurringTitle, subtitle = strings.noRecurringHint)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.recurringRules, key = { it.id }) { rule ->
                    val freqLabel = when (rule.frequency) {
                        RepeatFrequency.DAILY -> strings.freqDaily
                        RepeatFrequency.WEEKLY -> strings.freqWeekly
                        RepeatFrequency.MONTHLY -> strings.freqMonthly
                    }
                    val amountColor = if (rule.type == TransactionType.INCOME) palette.incomeGreen else palette.expenseRed

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rule.title,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = OutfitFontFamily
                                    )
                                    Text(
                                        text = "$freqLabel · ${rule.category} · ${formatTimestamp(rule.nextRunMillis, lang)}",
                                        color = palette.textMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = formatTaka(rule.amount, lang),
                                    color = amountColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onTogglePause(rule) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (rule.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (rule.isPaused) strings.resumeWord else strings.pauseWord, fontSize = 12.sp)
                                }
                                IconButton(onClick = { onDeleteRule(rule.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = palette.expenseRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amtText by remember { mutableStateOf("") }
        var txType by remember { mutableStateOf(TransactionType.EXPENSE) }
        var freq by remember { mutableStateOf(RepeatFrequency.MONTHLY) }
        var category by remember { mutableStateOf("Bills") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addRuleButton, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(TransactionType.EXPENSE to strings.expenseWord, TransactionType.INCOME to strings.incomeWord).forEach { (t, lbl) ->
                            val sel = txType == t
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) palette.goldPrimary else palette.glassSurface)
                                    .clickable {
                                        txType = t
                                        category = if (t == TransactionType.INCOME) "Salary" else "Bills"
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.titleLabel) }, singleLine = true)
                    OutlinedTextField(value = amtText, onValueChange = { amtText = it }, label = { Text(strings.amountLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            RepeatFrequency.DAILY to strings.freqDaily,
                            RepeatFrequency.WEEKLY to strings.freqWeekly,
                            RepeatFrequency.MONTHLY to strings.freqMonthly
                        ).forEach { (f, lbl) ->
                            val sel = freq == f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) palette.goldPrimary else palette.glassSurface)
                                    .clickable { freq = f }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val cats = if (txType == TransactionType.INCOME) listOf("Salary", "Freelance", "Tuition", "Other") else BUDGET_CATEGORIES
                        cats.forEach { c ->
                            val sel = category == c
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (sel) palette.goldPrimary else palette.glassSurface)
                                    .clickable { category = c }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) { Text(c, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontSize = 11.5.sp) }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amtText.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            val delayMs = when (freq) {
                                RepeatFrequency.DAILY -> 86_400_000L
                                RepeatFrequency.WEEKLY -> 7L * 86_400_000L
                                RepeatFrequency.MONTHLY -> 30L * 86_400_000L
                            }
                            onAddRule(title.trim(), amt, txType, category, freq, System.currentTimeMillis() + delayMs)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold)
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showAutoReview) {
        AlertDialog(
            onDismissRequest = { showAutoReview = false },
            title = { Text(strings.autoAddedTitle, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.autoAddedRecurring.forEach { tx ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tx.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).padding(end = 8.dp))
                            Text(formatTaka(tx.amount, lang), color = palette.goldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAutoReview = false }) { Text(strings.confirmWord) } }
        )
    }
}
