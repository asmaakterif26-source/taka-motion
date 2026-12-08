package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.SavingsGoalEntity
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.AnimatedTakaCounter
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

private val GoalRingColors = listOf(
    Color(0xFF41D6A0),
    Color(0xFFEBBC4B),
    Color(0xFF5EC3FF),
    Color(0xFFFF8FB7),
    Color(0xFFC58BFF),
    Color(0xFFFF9A5C)
)

@Composable
fun SavingsScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onAddGoal: (name: String, target: Double, initialSaved: Double, iconKey: String) -> Unit,
    onUpdateGoal: (SavingsGoalEntity) -> Unit,
    onOpenDepositWithPicker: (SavingsGoalEntity) -> Unit,
    onOpenWithdrawWithPicker: (SavingsGoalEntity) -> Unit = {},
    onDeleteGoal: (Long) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val lang = uiState.preferences.language

    var showNewGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(strings.goalsLabel, color = palette.textMuted, fontSize = 12.sp)
                    Text(
                        text = strings.savingsTrackerTitle,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScreenHelpHeaderButton(
                        contentDescription = strings.helpButtonDesc,
                        testTag = "savings_help_button",
                        onClick = onOpenHelp
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd)))
                            .clickable { showNewGoalDialog = true }
                            .testTag("add_savings_goal_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.newGoal,
                            tint = palette.onGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Hero Savings Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                goldGlowBorder = true
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(strings.monthlySavings, color = palette.textMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    AnimatedTakaCounter(
                        targetAmount = uiState.monthlySavings,
                        language = lang,
                        fontSizeSp = 32,
                        color = palette.goldPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${strings.savedAcrossAll}: ${formatTaka(uiState.totalSavedInGoals, lang)}",
                        color = palette.textMuted,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        // Goals Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.goalsLabel,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = OutfitFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = strings.newGoal,
                    color = palette.goldPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showNewGoalDialog = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        if (uiState.savingsGoals.isEmpty()) {
            item {
                AnimatedMoneyEmptyState(
                    title = strings.noGoalsTitle,
                    subtitle = strings.noGoalsHint
                )
            }
        } else {
            itemsIndexed(uiState.savingsGoals, key = { _, g -> g.id }) { idx, goal ->
                val progress = if (goal.targetAmount > 0) {
                    (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                } else 0f
                val animProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(900, easing = FastOutSlowInEasing),
                    label = "goal_ring_${goal.id}"
                )
                val pct = (progress * 100).toInt().coerceIn(0, 100)
                val pctText = if (lang == AppLanguage.BENGALI) toBengaliDigits("$pct%") else "$pct%"
                val ringColor = GoalRingColors[idx % GoalRingColors.size]
                val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)
                val trackColor = palette.glassBorder
                val canWithdraw = goal.savedAmount > 0.0

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("savings_goal_card_${goal.id}"),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 6.dp.toPx())
                                    )
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animProgress,
                                        useCenter = false,
                                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = pctText,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = OutfitFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${formatTaka(goal.savedAmount, lang)} ${strings.ofWord} ${formatTaka(goal.targetAmount, lang)}",
                                    color = palette.textMuted,
                                    fontSize = 12.5.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (remaining <= 0.0) strings.completedLabel else "${formatTaka(remaining, lang)} ${strings.leftWord}",
                                    color = if (remaining <= 0.0) palette.incomeGreen else palette.textMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurfaceElevated)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable { editingGoal = goal }
                                    .testTag("edit_goal_${goal.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = strings.editGoal,
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Deposit & Withdraw Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.goldPrimary.copy(alpha = 0.16f))
                                    .border(1.dp, palette.goldPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable { onOpenDepositWithPicker(goal) }
                                    .testTag("deposit_goal_${goal.id}")
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+ ${strings.addDepositShort}",
                                    color = palette.goldPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (canWithdraw) 1f else 0.4f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurfaceElevated)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable(enabled = canWithdraw) { onOpenWithdrawWithPicker(goal) }
                                    .testTag("withdraw_goal_${goal.id}")
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "− ${strings.withdrawShort}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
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

    if (showNewGoalDialog || editingGoal != null) {
        val targetGoal = editingGoal
        var name by remember(targetGoal) { mutableStateOf(targetGoal?.name ?: "") }
        var targetText by remember(targetGoal) {
            mutableStateOf(targetGoal?.targetAmount?.toLong()?.toString() ?: "")
        }

        AlertDialog(
            onDismissRequest = {
                showNewGoalDialog = false
                editingGoal = null
            },
            title = {
                Text(
                    text = if (targetGoal != null) strings.editGoal else strings.newGoal,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.goalNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("goal_name_input")
                    )
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.targetAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (targetGoal != null) {
                        TextButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDeleteGoal(targetGoal.id)
                                editingGoal = null
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = palette.expenseRed)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.delete, color = palette.expenseRed)
                        }
                    }
                    Button(
                        onClick = {
                            val tg = targetText.toDoubleOrNull() ?: 0.0
                            if (name.isNotBlank() && tg > 0.0) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (targetGoal != null) {
                                    onUpdateGoal(targetGoal.copy(name = name.trim(), targetAmount = tg))
                                    editingGoal = null
                                } else {
                                    onAddGoal(name.trim(), tg, 0.0, "emergency")
                                    showNewGoalDialog = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.goldPrimary,
                            contentColor = palette.onGold
                        ),
                        modifier = Modifier.testTag("confirm_add_goal")
                    ) {
                        Text(strings.save, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNewGoalDialog = false
                        editingGoal = null
                    }
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
