package com.example.ui.screens.tools

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.BUDGET_CATEGORIES
import com.example.data.local.BillReminderEntity
import com.example.data.local.TakaRepository
import com.example.data.local.TransactionType
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.GlassCard
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import java.util.Calendar

private val WarningOrange = Color(0xFFF59E0B)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetPlannerToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onSaveLimit: (category: String, limit: Double) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val lang = uiState.preferences.language
    val budgets = uiState.preferences.categoryBudgets
    val spentMap = uiState.categorySpentThisMonth

    val totalBudget = BUDGET_CATEGORIES.sumOf { budgets[it] ?: 0.0 }
    val totalSpent = BUDGET_CATEGORIES.sumOf { spentMap[it] ?: 0.0 }
    val remaining = (totalBudget - totalSpent).coerceAtLeast(0.0)

    var editingCategory by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolBudgetPlanner,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        // Overall Summary Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, goldGlowBorder = true) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.totalBudgetLabel, color = palette.textMuted, fontSize = 12.sp)
                            Text(
                                text = formatTaka(totalBudget, lang),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.totalSpentLabel, color = palette.textMuted, fontSize = 12.sp)
                            Text(
                                text = formatTaka(totalSpent, lang),
                                color = if (totalSpent > totalBudget && totalBudget > 0) palette.expenseRed else palette.goldPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(strings.leftWord.replaceFirstChar { it.uppercase() }, color = palette.textMuted, fontSize = 12.sp)
                            Text(
                                text = formatTaka(remaining, lang),
                                color = palette.incomeGreen,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                        }
                    }

                    val overallRatio = if (totalBudget > 0) (totalSpent / totalBudget).toFloat().coerceIn(0f, 1f) else 0f
                    val animOverall by animateFloatAsState(overallRatio, tween(700, easing = FastOutSlowInEasing), label = "overall_budget")
                    val barColor = when {
                        totalBudget > 0 && totalSpent > totalBudget -> palette.expenseRed
                        overallRatio >= 0.8f -> WarningOrange
                        else -> palette.incomeGreen
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(palette.glassSurfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animOverall)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }

        // Category Cards
        items(BUDGET_CATEGORIES, key = { it }) { cat ->
            val limit = budgets[cat] ?: 0.0
            val spent = spentMap[cat] ?: 0.0
            val ratio = if (limit > 0.0) (spent / limit).toFloat() else 0f
            val clampedRatio by animateFloatAsState(ratio.coerceIn(0f, 1f), tween(650), label = "cat_bar_$cat")
            val isOver = limit > 0.0 && spent > limit
            val isWarn = !isOver && ratio >= 0.8f
            val statusColor = when {
                isOver -> palette.expenseRed
                isWarn -> WarningOrange
                else -> categoryColor(cat)
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_cat_$cat"),
                cornerRadius = 20.dp,
                onClick = { editingCategory = cat }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(categoryColor(cat)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIcon(cat, TransactionType.EXPENSE),
                                contentDescription = cat,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (isOver) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(palette.expenseRed.copy(alpha = 0.2f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = strings.overBudgetBadge,
                                            color = palette.expenseRed,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else if (isWarn) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(WarningOrange.copy(alpha = 0.2f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = strings.nearBudgetBadge,
                                            color = WarningOrange,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${formatTaka(spent, lang)} / ${formatTaka(limit, lang)}",
                                color = palette.textMuted,
                                fontSize = 12.5.sp
                            )
                        }

                        Spacer(Modifier.width(8.dp))
                        val pctInt = (ratio * 100).toInt()
                        val pctText = if (lang == AppLanguage.BENGALI) toBengaliDigits("$pctInt%") else "$pctInt%"
                        Text(
                            text = pctText,
                            color = statusColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(palette.glassSurfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clampedRatio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(statusColor)
                        )
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        var limitText by remember(cat) {
            mutableStateOf((budgets[cat] ?: 0.0).toInt().toString())
        }
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text("$cat · ${strings.setLimitLabel}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { ch -> ch.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("budget_limit_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = limitText.toDoubleOrNull() ?: 0.0
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSaveLimit(cat, v)
                        editingCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold)
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillRemindersToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onAddBill: (name: String, amount: Double, dueDay: Int) -> Unit,
    onMarkPaid: (BillReminderEntity) -> Unit,
    onDeleteBill: (Long) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val lang = uiState.preferences.language

    var showAddDialog by remember { mutableStateOf(false) }

    val nowCal = Calendar.getInstance()
    val currentYm = TakaRepository.currentYearMonth()
    val todayDom = nowCal.get(Calendar.DAY_OF_MONTH)
    val maxMonthDom = nowCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val sortedBills = remember(uiState.billReminders, currentYm) {
        uiState.billReminders.sortedWith(
            compareBy<BillReminderEntity> { it.lastPaidYearMonth == currentYm }
                .thenBy { it.dueDayOfMonth }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolBillReminders,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc,
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd)))
                            .clickable { showAddDialog = true }
                            .testTag("add_bill_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = strings.addBillButton, tint = palette.onGold)
                    }
                }
            )
        }

        if (sortedBills.isEmpty()) {
            item {
                AnimatedMoneyEmptyState(
                    title = strings.noBillsTitle,
                    subtitle = strings.noBillsHint
                )
            }
        } else {
            items(sortedBills, key = { it.id }) { bill ->
                val isPaid = bill.lastPaidYearMonth == currentYm
                val effectiveDue = bill.dueDayOfMonth.coerceAtMost(maxMonthDom)
                val diff = effectiveDue - todayDom

                val (statusText, statusColor) = when {
                    isPaid -> strings.paidStatus to palette.incomeGreen
                    diff < 0 -> strings.overdueStatus to palette.expenseRed
                    diff == 0 -> strings.dueTodayStatus to WarningOrange
                    else -> {
                        val txt = strings.dueInDaysStatus.replace("%d", diff.toString())
                        val formatted = if (lang == AppLanguage.BENGALI) toBengaliDigits(txt) else txt
                        val col = if (diff <= 3) palette.goldPrimary else palette.textMuted
                        formatted to col
                    }
                }

                val dayStr = if (lang == AppLanguage.BENGALI) toBengaliDigits(bill.dueDayOfMonth.toString()) else bill.dueDayOfMonth.toString()

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_card_${bill.id}"),
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.name,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = formatTaka(bill.amount, lang),
                                    color = palette.goldPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(statusColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$statusText · #$dayStr",
                                        color = statusColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (!isPaid) {
                            Spacer(Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onMarkPaid(bill)
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("mark_bill_paid_${bill.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.incomeGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.markPaidButton, color = palette.incomeGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDeleteBill(bill.id)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = palette.textMuted)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var dueDay by remember { mutableStateOf("10") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addBillButton, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.billNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("bill_name_input")
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.amountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("bill_amount_input")
                    )
                    OutlinedTextField(
                        value = dueDay,
                        onValueChange = { dueDay = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(strings.dueDayLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("bill_due_day_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        val day = (dueDay.toIntOrNull() ?: 1).coerceIn(1, 31)
                        if (name.isNotBlank() && amt > 0.0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAddBill(name.trim(), amt, day)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    modifier = Modifier.testTag("confirm_add_bill")
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
