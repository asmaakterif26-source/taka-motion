package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.TransactionType
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.toBengaliDigits
import com.example.ui.CategorySpendSlice
import com.example.ui.ProfitBarPoint
import com.example.ui.StatsRange
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.abs
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatisticsScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onSelectRange: (StatsRange) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Help ?
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.monthlyReportTitle, color = palette.textMuted, fontSize = 12.sp)
                    Text(
                        text = strings.statsTitle,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }
                ScreenHelpHeaderButton(
                    contentDescription = strings.helpButtonDesc,
                    testTag = "stats_help_button",
                    onClick = onOpenHelp
                )
            }
        }

        // Week | Month | Year Segmented Switch
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    StatsRange.WEEK to strings.rangeWeek,
                    StatsRange.MONTH to strings.rangeMonth,
                    StatsRange.YEAR to strings.rangeYear
                ).forEach { (range, label) ->
                    val active = uiState.statsRange == range
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { onSelectRange(range) }
                            .testTag("stats_range_${range.name.lowercase()}")
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) palette.onGold else palette.textMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Period Navigator (< Title >)
        item {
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
                        .clickable { onShiftPeriod(-1) }
                        .testTag("stats_prev_month"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous", tint = MaterialTheme.colorScheme.onSurface)
                }

                Text(
                    text = uiState.statsPeriodTitle,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = OutfitFontFamily
                )

                val canGoNext = uiState.statsRangeOffset < 0
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .alpha(if (canGoNext) 1f else 0.35f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                        .clickable(enabled = canGoNext) { onShiftPeriod(1) }
                        .testTag("stats_next_month"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // 3-Column Income / Expenses / Net Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TriStatBox(
                    label = strings.filterIncome,
                    value = formatTaka(uiState.statsPeriodIncome, lang),
                    valueColor = palette.incomeGreen,
                    modifier = Modifier.weight(1f)
                )
                TriStatBox(
                    label = strings.filterExpense,
                    value = formatTaka(uiState.statsPeriodExpenses, lang),
                    valueColor = palette.expenseRed,
                    modifier = Modifier.weight(1f)
                )
                val netColor = if (uiState.statsPeriodNet >= 0) palette.incomeGreen else palette.expenseRed
                val netPrefix = if (uiState.statsPeriodNet < 0) "−" else "+"
                TriStatBox(
                    label = strings.netLabel,
                    value = netPrefix + formatTaka(abs(uiState.statsPeriodNet), lang),
                    valueColor = netColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Profit & Loss Diverging Bar Chart + Cumulative Profit Line
        item {
            var selectedBar by remember(uiState.statsRange, uiState.statsRangeOffset) {
                mutableStateOf<ProfitBarPoint?>(null)
            }
            val bars = uiState.statsProfitBars

            GlassCard(modifier = Modifier.fillMaxWidth().testTag("stats_profit_chart")) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.profitLossTitle,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LegendDot(palette.incomeGreen, strings.profitWord)
                            LegendDot(palette.expenseRed, strings.lossWord)
                            LegendDot(palette.goldBright, strings.cumulativeLineLabel)
                        }
                    }

                    selectedBar?.let { b ->
                        val netPos = b.net >= 0
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.glassSurfaceElevated)
                                .border(1.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = b.detailDateLabel,
                                color = palette.goldPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "+${formatTaka(b.income, lang)} / −${formatTaka(b.expense, lang)} | ${if (netPos) "+" else "−"}${formatTaka(abs(b.net), lang)}",
                                color = if (netPos) palette.incomeGreen else palette.expenseRed,
                                style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                                textAlign = TextAlign.End,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val hasAnyData = bars.any { it.income > 0.0 || it.expense > 0.0 }
                    if (!hasAnyData) {
                        Text(
                            text = strings.noDataPeriodHint,
                            color = palette.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 22.dp)
                        )
                    } else {
                        val maxAbsBar = max(1.0, bars.maxOfOrNull { abs(it.net) } ?: 1.0)
                        val maxAbsCum = max(1.0, bars.maxOfOrNull { abs(it.cumulativeNet) } ?: 1.0)
                        val incomeGreen = palette.incomeGreen
                        val expenseRed = palette.expenseRed
                        val goldLine = palette.goldBright
                        val gridColor = palette.glassBorder
                        val zeroColor = palette.textMuted.copy(alpha = 0.55f)

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .pointerInput(bars) {
                                    detectTapGestures { offset ->
                                        if (bars.isNotEmpty() && size.width > 0) {
                                            val idx = ((offset.x / size.width) * bars.size).toInt().coerceIn(0, bars.lastIndex)
                                            selectedBar = if (selectedBar == bars[idx]) null else bars[idx]
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val midY = h * 0.5f
                            val halfH = h * 0.44f

                            // Graph-paper subtle gold horizontal gridlines + zero baseline
                            for (step in listOf(-1f, -0.5f, 0.5f, 1f)) {
                                val y = midY - step * halfH
                                drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                            }
                            drawLine(zeroColor, Offset(0f, midY), Offset(w, midY), strokeWidth = 1.6f)

                            val count = bars.size.coerceAtLeast(1)
                            val slotW = w / count
                            val barW = (slotW * 0.62f).coerceIn(3f, 26f)
                            val linePath = Path()

                            bars.forEachIndexed { idx, pt ->
                                val cx = slotW * idx + slotW / 2f
                                val barFrac = (abs(pt.net) / maxAbsBar).toFloat().coerceIn(0f, 1f)
                                val barH = (halfH * barFrac).coerceAtLeast(if (pt.net != 0.0) 3f else 0f)
                                val isSel = selectedBar == pt

                                if (pt.net > 0.0) {
                                    drawRoundRect(
                                        color = if (isSel) goldLine else incomeGreen,
                                        topLeft = Offset(cx - barW / 2f, midY - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(3f, 3f)
                                    )
                                } else if (pt.net < 0.0) {
                                    drawRoundRect(
                                        color = if (isSel) goldLine else expenseRed,
                                        topLeft = Offset(cx - barW / 2f, midY),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(3f, 3f)
                                    )
                                }

                                val cumFrac = (pt.cumulativeNet / maxAbsCum).toFloat().coerceIn(-1f, 1f)
                                val cumY = midY - cumFrac * halfH
                                if (idx == 0) linePath.moveTo(cx, cumY) else linePath.lineTo(cx, cumY)
                            }

                            drawPath(
                                path = linePath,
                                color = goldLine,
                                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val labelIndices = when {
                                bars.size <= 7 -> bars.indices.toList()
                                bars.size <= 12 -> bars.indices.filter { it % 2 == 0 || it == bars.lastIndex }
                                else -> listOf(0, 4, 9, 14, 19, 24, bars.lastIndex).distinct().filter { it in bars.indices }
                            }
                            labelIndices.forEach { idx ->
                                Text(
                                    text = bars[idx].label,
                                    color = palette.textMuted,
                                    fontSize = 9.5.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${strings.avgPerDay}: ${formatTaka(uiState.statsAvgPerDay, lang)}",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        uiState.statsTopCategory?.let { top ->
                            Text(
                                text = "${strings.topCategory}: $top",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Profit Highlights Card
        item {
            val h = uiState.statsProfitHighlights
            GlassCard(modifier = Modifier.fillMaxWidth().testTag("stats_highlights_card")) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val avgPos = h.avgDailyNet >= 0.0
                        HighlightStatCell(
                            label = strings.avgDailyNetLabel,
                            value = (if (avgPos) "+" else "−") + formatTaka(abs(h.avgDailyNet), lang),
                            color = if (avgPos) palette.incomeGreen else palette.expenseRed,
                            modifier = Modifier.weight(1f)
                        )
                        val pStr = if (lang == AppLanguage.BENGALI) toBengaliDigits("${h.profitDays}") else "${h.profitDays}"
                        val lStr = if (lang == AppLanguage.BENGALI) toBengaliDigits("${h.lossDays}") else "${h.lossDays}"
                        HighlightStatCell(
                            label = "${strings.profitDaysLabel} / ${strings.lossDaysLabel}",
                            value = "$pStr / $lStr",
                            color = palette.goldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (h.bestLabel != null || h.worstLabel != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            h.bestLabel?.let { bLbl ->
                                HighlightStatCell(
                                    label = "${strings.bestDayLabel} ($bLbl)",
                                    value = (if (h.bestNet >= 0) "+" else "−") + formatTaka(abs(h.bestNet), lang),
                                    color = palette.incomeGreen,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            h.worstLabel?.let { wLbl ->
                                HighlightStatCell(
                                    label = "${strings.worstDayLabel} ($wLbl)",
                                    value = (if (h.worstNet >= 0) "+" else "−") + formatTaka(abs(h.worstNet), lang),
                                    color = if (h.worstNet < 0) palette.expenseRed else palette.textMuted,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Where It Went (Category Donut + Breakdown Bars)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.whereItWentTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily
                    )
                    Spacer(Modifier.height(12.dp))

                    if (uiState.statsCategoryBreakdown.isEmpty()) {
                        Text(
                            text = strings.noSpendingMonth,
                            color = palette.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        CategoryDonutChart(
                            slices = uiState.statsCategoryBreakdown,
                            totalAmount = uiState.statsPeriodExpenses,
                            language = lang
                        )
                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            uiState.statsCategoryBreakdown.forEach { slice ->
                                val cColor = categoryColor(slice.category)
                                val pct = (slice.fraction * 100).toInt()
                                val pctText = if (lang == AppLanguage.BENGALI) toBengaliDigits("$pct%") else "$pct%"
                                val animW by animateFloatAsState(
                                    targetValue = slice.fraction,
                                    animationSpec = tween(750, easing = FastOutSlowInEasing),
                                    label = "cat_${slice.category}"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(cColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(slice.category, TransactionType.EXPENSE),
                                            contentDescription = slice.category,
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    Spacer(Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${slice.category} · $pctText",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            Text(
                                                text = formatTaka(slice.amount, lang),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                style = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, fontFeatureSettings = "tnum"),
                                                maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.height(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(palette.glassBorder)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(animW)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(cColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Last 6 Months Grouped Income vs Expense Chart
        item {
            var selectedMonthBar by remember { mutableStateOf<com.example.ui.SixMonthFlowPoint?>(null) }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.last6MonthsTitle,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = OutfitFontFamily
                        )
                        selectedMonthBar?.let { m ->
                            Text(
                                text = "${m.monthLabel}: +${formatTaka(m.income, lang)} / −${formatTaka(m.expense, lang)}",
                                color = palette.goldPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    val months = uiState.statsLast6Months
                    val maxVal = max(1.0, months.maxOfOrNull { max(it.income, it.expense) } ?: 1.0)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        months.forEach { m ->
                            val incFrac = (m.income / maxVal).toFloat().coerceIn(0f, 1f)
                            val expFrac = (m.expense / maxVal).toFloat().coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMonthBar = if (selectedMonthBar == m) null else m },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.height(114.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(12.dp)
                                            .height((112f * incFrac).coerceAtLeast(if (m.income > 0) 4f else 2f).dp)
                                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                            .background(palette.incomeGreen)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(12.dp)
                                            .height((112f * expFrac).coerceAtLeast(if (m.expense > 0) 4f else 2f).dp)
                                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                            .background(palette.expenseRed)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = m.monthLabel,
                                    color = if (selectedMonthBar == m) palette.goldPrimary else palette.textMuted,
                                    fontSize = 10.sp,
                                    fontWeight = if (selectedMonthBar == m) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(
    slices: List<CategorySpendSlice>,
    totalAmount: Double,
    language: AppLanguage
) {
    val palette = LocalTakaPalette.current
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(172.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                val strokeW = 18.dp.toPx()
                slices.forEach { slice ->
                    val sweep = (slice.fraction * 360f).coerceAtLeast(2f)
                    drawArc(
                        color = categoryColor(slice.category),
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Text(
                text = formatTaka(totalAmount, language),
                color = MaterialTheme.colorScheme.onSurface,
                style = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, fontFeatureSettings = "tnum"),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(104.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val palette = LocalTakaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(Modifier.width(3.dp))
        Text(label, color = palette.textMuted, fontSize = 10.sp)
    }
}

@Composable
private fun HighlightStatCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    Column(modifier = modifier.padding(end = 6.dp)) {
        Text(label, color = palette.textMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = value,
            color = color,
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TriStatBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    GlassCard(modifier = modifier, cornerRadius = 16.dp) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
            Text(
                text = label,
                color = palette.textMuted,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                color = valueColor,
                style = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
