package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.TransactionEntity
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.toBengaliDigits
import com.example.ui.CalendarDaySummary
import com.example.ui.CalendarMonthReport
import com.example.ui.components.GlassCard
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarAccountsView(
    report: CalendarMonthReport,
    language: AppLanguage,
    strings: AppStrings,
    onShiftMonth: (Int) -> Unit,
    onAddTransactionOnDate: (Long) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit
) {
    val palette = LocalTakaPalette.current
    var selectedDay by remember(report.monthOffset) { mutableStateOf<CalendarDaySummary?>(null) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val weekdays = if (language == AppLanguage.BENGALI) {
        listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(report.monthOffset) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        if (dragAccum > 90f) onShiftMonth(-1)
                        else if (dragAccum < -90f && report.monthOffset < 0) onShiftMonth(1)
                        dragAccum = 0f
                    }
                )
            },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Month Navigator (< Month Year >)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                    .clickable { onShiftMonth(-1) }
                    .testTag("calendar_prev_month"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = MaterialTheme.colorScheme.onSurface)
            }

            Text(
                text = report.monthTitle,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OutfitFontFamily
            )

            val canNext = report.monthOffset < 0
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (canNext) 1f else 0.35f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                    .clickable(enabled = canNext) { onShiftMonth(1) }
                    .testTag("calendar_next_month"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        // Month Totals + Best/Worst Day Summary Card
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalendarSummaryPill(
                        label = strings.filterIncome,
                        value = formatTaka(report.monthIncome, language),
                        color = palette.incomeGreen,
                        modifier = Modifier.weight(1f)
                    )
                    CalendarSummaryPill(
                        label = strings.filterExpense,
                        value = formatTaka(report.monthExpenses, language),
                        color = palette.expenseRed,
                        modifier = Modifier.weight(1f)
                    )
                    val netPos = report.monthNet >= 0.0
                    CalendarSummaryPill(
                        label = strings.netLabel,
                        value = (if (netPos) "+" else "−") + formatTaka(abs(report.monthNet), language),
                        color = if (netPos) palette.incomeGreen else palette.expenseRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (report.bestDay != null || report.worstDay != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        report.bestDay?.let { bd ->
                            val bdStr = if (language == AppLanguage.BENGALI) toBengaliDigits(bd.toString()) else bd.toString()
                            Text(
                                text = "${strings.bestDayLabel} $bdStr: +${formatTaka(abs(report.bestNet), language)}",
                                color = palette.incomeGreen,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        report.worstDay?.let { wd ->
                            val wdStr = if (language == AppLanguage.BENGALI) toBengaliDigits(wd.toString()) else wd.toString()
                            val prefix = if (report.worstNet < 0) "−" else "+"
                            Text(
                                text = "${strings.worstDayLabel} $wdStr: $prefix${formatTaka(abs(report.worstNet), language)}",
                                color = if (report.worstNet < 0) palette.expenseRed else palette.textMuted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Weekday Header
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { dayName ->
                Text(
                    text = dayName,
                    color = palette.textMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7-Column Calendar Grid
        val totalSlots = report.firstDayColumnOffset + report.daysInMonth
        val rows = (totalSlots + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (c in 0 until 7) {
                        val slot = r * 7 + c
                        val dayIndex = slot - report.firstDayColumnOffset
                        if (dayIndex in report.days.indices) {
                            val daySummary = report.days[dayIndex]
                            val isToday = report.todayDayOfMonth == daySummary.dayOfMonth
                            val hasActivity = daySummary.income > 0 || daySummary.expense > 0
                            val isProfit = daySummary.net >= 0.0
                            val bgColor = when {
                                !hasActivity -> palette.glassSurface
                                isProfit -> palette.incomeGreen.copy(alpha = 0.16f)
                                else -> palette.expenseRed.copy(alpha = 0.16f)
                            }
                            val borderColor = when {
                                isToday -> palette.goldPrimary
                                hasActivity && isProfit -> palette.incomeGreen.copy(alpha = 0.45f)
                                hasActivity -> palette.expenseRed.copy(alpha = 0.45f)
                                else -> palette.glassBorder
                            }
                            val domText = if (language == AppLanguage.BENGALI) {
                                toBengaliDigits(daySummary.dayOfMonth.toString())
                            } else {
                                daySummary.dayOfMonth.toString()
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.78f)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgColor)
                                    .border(if (isToday) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
                                    .clickable { selectedDay = daySummary }
                                    .testTag("calendar_day_${daySummary.dayOfMonth}")
                                    .padding(horizontal = 3.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = domText,
                                        color = if (isToday) palette.goldPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    if (daySummary.billsDue.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(palette.warningAmber)
                                        )
                                    }
                                }

                                if (hasActivity) {
                                    Text(
                                        text = compactDayNet(daySummary.net, language),
                                        color = if (isProfit) palette.incomeGreen else palette.expenseRed,
                                        style = TextStyle(
                                            fontSize = 8.5.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                } else {
                                    Spacer(Modifier.height(10.dp))
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(0.78f).heightIn(min = 52.dp))
                        }
                    }
                }
            }
        }
    }

    selectedDay?.let { day ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedDay = null },
            sheetState = sheetState,
            containerColor = palette.sheetBackground
        ) {
            val domStr = if (language == AppLanguage.BENGALI) toBengaliDigits(day.dayOfMonth.toString()) else day.dayOfMonth.toString()
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "$domStr ${report.monthTitle}",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalendarSummaryPill(strings.filterIncome, formatTaka(day.income, language), palette.incomeGreen, Modifier.weight(1f))
                        CalendarSummaryPill(strings.filterExpense, formatTaka(day.expense, language), palette.expenseRed, Modifier.weight(1f))
                        val netPos = day.net >= 0.0
                        CalendarSummaryPill(
                            label = if (netPos) strings.profitWord else strings.lossWord,
                            value = (if (netPos) "+" else "−") + formatTaka(abs(day.net), language),
                            color = if (netPos) palette.incomeGreen else palette.expenseRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (day.billsDue.isNotEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp, goldGlowBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = palette.warningAmber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${strings.billsDueLabel}: ${day.billsDue.joinToString { "${it.name} (${formatTaka(it.amount, language)})" }}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                if (day.transactions.isEmpty()) {
                    item {
                        Text(
                            text = strings.noDayActivity,
                            color = palette.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(day.transactions.size) { idx ->
                        val tx = day.transactions[idx]
                        TransactionRowItem(
                            transaction = tx,
                            language = language,
                            onClick = {
                                selectedDay = null
                                onEditTransaction(tx)
                            }
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            val millis = day.timestampMillis
                            selectedDay = null
                            onAddTransactionOnDate(millis)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("calendar_add_on_day_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addTxOnDateButton, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarSummaryPill(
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
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Text(label, color = palette.textMuted, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = value,
            color = color,
            style = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun compactDayNet(net: Double, lang: AppLanguage): String {
    val prefix = if (net >= 0) "+" else "−"
    val absVal = abs(net)
    val short = when {
        absVal >= 100000 -> String.format("%.0fL", absVal / 100000.0)
        absVal >= 1000 -> String.format("%.1fk", absVal / 1000.0).replace(".0k", "k")
        else -> absVal.toInt().toString()
    }
    val raw = "$prefix$short"
    return if (lang == AppLanguage.BENGALI) toBengaliDigits(raw) else raw
}
