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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.SafeMathParser

@Composable
fun CalculatorToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onPushHistory: (expression: String, result: String) -> Unit,
    onClearHistory: () -> Unit,
    onUseAsExpense: (Double) -> Unit,
    onUseAsIncome: (Double) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val lang = uiState.preferences.language

    var expression by remember { mutableStateOf("") }
    val evaluated = remember(expression) { SafeMathParser.evaluate(expression) }
    val previewStr = remember(evaluated, lang) {
        if (evaluated == null) "" else SafeMathParser.formatResult(evaluated).let {
            if (lang == AppLanguage.BENGALI) toBengaliDigits(it) else it
        }
    }
    val validPositiveAmount = evaluated != null && evaluated > 0.0

    fun appendToken(token: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (expression.length >= 40) return
        expression += token
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolCalculator,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        // Glass Display Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                goldGlowBorder = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    val exprDisplay = if (expression.isEmpty()) "0" else {
                        if (lang == AppLanguage.BENGALI) toBengaliDigits(expression) else expression
                    }
                    Text(
                        text = exprDisplay,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMonoFontFamily,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_expression_display")
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (previewStr.isNotEmpty()) "= ৳$previewStr" else "৳0",
                        color = palette.goldPrimary,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_preview_display")
                    )
                }
            }
        }

        // Use as Expense / Income shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        evaluated?.let {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUseAsExpense(it)
                        }
                    },
                    enabled = validPositiveAmount,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.expenseRed.copy(alpha = 0.9f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("calc_use_expense")
                ) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.useAsExpense, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = {
                        evaluated?.let {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUseAsIncome(it)
                        }
                    },
                    enabled = validPositiveAmount,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.incomeGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("calc_use_income")
                ) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.useAsIncome, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Last 5 History Strip
        if (uiState.preferences.calcHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.calcHistoryTitle,
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.clear,
                            color = palette.goldPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onClearHistory() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.preferences.calcHistory.forEach { entry ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable { expression = entry.result }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                val text = "${entry.expression} = ${entry.result}"
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) toBengaliDigits(text) else text,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }
                    }
                }
            }
        }

        // Glass Keypad
        item {
            val rows = listOf(
                listOf("C", "(", ")", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("%", "0", ".", "⌫")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            val isOp = key in listOf("÷", "×", "−", "+", "%", "(", ")")
                            val isClear = key == "C"
                            val bg = when {
                                isClear -> palette.expenseRed.copy(alpha = 0.22f)
                                isOp -> palette.goldGlow
                                else -> palette.glassSurface
                            }
                            val fg = when {
                                isClear -> palette.expenseRed
                                isOp -> palette.goldPrimary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(bg)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        when (key) {
                                            "C" -> expression = ""
                                            "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                            else -> appendToken(key)
                                        }
                                    }
                                    .testTag("calc_key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "⌫") {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        tint = fg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    val label = if (lang == AppLanguage.BENGALI && key.length == 1 && key[0].isDigit()) {
                                        toBengaliDigits(key)
                                    } else key
                                    Text(
                                        text = label,
                                        color = fg,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = OutfitFontFamily
                                    )
                                }
                            }
                        }
                    }
                }

                // Wide Gold "=" Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd)))
                        .clickable {
                            val res = SafeMathParser.evaluate(expression)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val formatted = SafeMathParser.formatResult(res)
                                onPushHistory(expression, formatted)
                                expression = formatted
                            }
                        }
                        .testTag("calc_key_equals"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "=",
                        color = palette.onGold,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }
            }
        }
    }
}
