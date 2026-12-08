package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.localization.AppStrings
import com.example.localization.formatTimestamp
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.motion.SwipeableTransactionRow
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.TransactionSearchMatcher
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    selectedFilter: Int,
    onSelectFilter: (Int) -> Unit,
    onAddNew: (TransactionType) -> Unit,
    onAddTransactionOnDate: (Long) -> Unit,
    onShiftCalendarMonth: (Int) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit = {},
    onOpenHelp: (isCalendarMode: Boolean) -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language

    var isCalendarMode by remember { mutableStateOf(false) }
    var rawSearchQuery by remember { mutableStateOf("") }
    var debouncedSearchQuery by remember { mutableStateOf("") }
    var selectedSearchDateMillis by remember { mutableStateOf<Long?>(null) }
    var showSearchDatePicker by remember { mutableStateOf(false) }
    var pageLimit by remember { mutableIntStateOf(50) }

    LaunchedEffect(rawSearchQuery) {
        if (rawSearchQuery.isBlank()) {
            debouncedSearchQuery = ""
        } else {
            delay(250L)
            debouncedSearchQuery = rawSearchQuery
        }
        pageLimit = 50
    }

    LaunchedEffect(selectedFilter, selectedSearchDateMillis) {
        pageLimit = 50
    }

    val filtered = remember(uiState.transactions, debouncedSearchQuery, selectedFilter, selectedSearchDateMillis) {
        uiState.transactions.filter { tx ->
            val matchesFilter = when (selectedFilter) {
                1 -> tx.type == TransactionType.INCOME || tx.type == TransactionType.ADD_MONEY || tx.type == TransactionType.TRANSFER_IN
                2 -> tx.type == TransactionType.EXPENSE || tx.type == TransactionType.TRANSFER_OUT
                else -> true
            }
            val matchesQuery = TransactionSearchMatcher.matches(
                tx = tx,
                rawQuery = debouncedSearchQuery,
                selectedDateMillis = selectedSearchDateMillis
            )
            matchesFilter && matchesQuery
        }
    }

    if (showSearchDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = selectedSearchDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showSearchDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { pickedUtc ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtc
                            }
                            val localCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                set(Calendar.HOUR_OF_DAY, 12)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            selectedSearchDateMillis = localCal.timeInMillis
                        }
                        showSearchDatePicker = false
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showSearchDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    val visibleItems = remember(filtered, pageLimit) {
        filtered.take(pageLimit)
    }

    val groupedByDay = remember(visibleItems, lang) {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        visibleItems.groupBy { dayFmt.format(Date(it.timestampMillis)) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Help ? + Add Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.allTransactions,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OutfitFontFamily,
                modifier = Modifier.weight(1f)
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScreenHelpHeaderButton(
                    contentDescription = strings.helpButtonDesc,
                    testTag = "transactions_help_button",
                    onClick = { onOpenHelp(isCalendarMode) }
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd)))
                        .clickable { onAddNew(TransactionType.EXPENSE) }
                        .testTag("add_transaction_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.newTransaction,
                        tint = palette.onGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // List | Calendar Segmented Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.glassSurface)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(false to strings.listTab, true to strings.calendarTab).forEach { (calMode, label) ->
                val active = isCalendarMode == calMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (active) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                            else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { isCalendarMode = calMode }
                        .testTag(if (calMode) "tx_mode_calendar" else "tx_mode_list")
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) palette.onGold else palette.textMuted,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isCalendarMode) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp)
            ) {
                item {
                    CalendarAccountsView(
                        report = uiState.calendarReport,
                        language = lang,
                        strings = strings,
                        onShiftMonth = onShiftCalendarMonth,
                        onAddTransactionOnDate = onAddTransactionOnDate,
                        onEditTransaction = onEditTransaction
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Filter Chips (All, Income, Expenses)
                item {
                    val filters = listOf(
                        strings.filterAll,
                        strings.filterIncome,
                        strings.filterExpense
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filters.forEachIndexed { idx, label ->
                            val active = selectedFilter == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        if (active) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                        else Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
                                    )
                                    .border(
                                        1.dp,
                                        if (active) palette.goldButtonEnd else palette.glassBorder,
                                        RoundedCornerShape(99.dp)
                                    )
                                    .clickable { onSelectFilter(idx) }
                                    .testTag("filter_chip_$idx")
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) palette.onGold else palette.textMuted,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        // Date Filter Chip beside All/Income/Expenses chips
                        val hasDateFilter = selectedSearchDateMillis != null
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    if (hasDateFilter) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                    else Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
                                )
                                .border(
                                    1.dp,
                                    if (hasDateFilter) palette.goldButtonEnd else palette.glassBorder,
                                    RoundedCornerShape(99.dp)
                                )
                                .clickable {
                                    if (hasDateFilter) selectedSearchDateMillis = null
                                    else showSearchDatePicker = true
                                }
                                .testTag("tx_filter_date_chip")
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = strings.filterByDateLabel,
                                tint = if (hasDateFilter) palette.onGold else palette.goldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = selectedSearchDateMillis?.let { "${strings.dateLabel}: ${formatTimestamp(it, lang)}" }
                                    ?: strings.filterByDateLabel,
                                color = if (hasDateFilter) palette.onGold else palette.goldPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (hasDateFilter) {
                                Spacer(Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.clearDateFilterLabel,
                                    tint = palette.onGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Bilingual Text & Date Search Bar
                item {
                    OutlinedTextField(
                        value = rawSearchQuery,
                        onValueChange = { rawSearchQuery = it },
                        placeholder = {
                            Text(
                                text = strings.searchTransactions,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted)
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (rawSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            rawSearchQuery = ""
                                            debouncedSearchQuery = ""
                                        },
                                        modifier = Modifier.testTag("tx_search_clear_btn")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = strings.clear, tint = palette.textMuted)
                                    }
                                }
                                IconButton(
                                    onClick = { showSearchDatePicker = true },
                                    modifier = Modifier.testTag("tx_search_date_picker_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.CalendarMonth,
                                        contentDescription = strings.pickDateLabel,
                                        tint = if (selectedSearchDateMillis != null) palette.goldPrimary else palette.textMuted
                                    )
                                }
                            }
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
                            .padding(vertical = 2.dp)
                            .testTag("transaction_search_input")
                    )
                }

                if (visibleItems.isEmpty()) {
                    item {
                        AnimatedMoneyEmptyState(
                            title = strings.noTxTitle,
                            subtitle = strings.noTxHint
                        )
                    }
                } else {
                    var runningIdx = 0
                    groupedByDay.forEach { (_, dayItems) ->
                        val dayMillis = dayItems.first().timestampMillis
                        item(key = "header_$dayMillis") {
                            Text(
                                text = formatDayGroupHeader(dayMillis, strings, lang).uppercase(),
                                color = palette.textMuted,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(dayItems, key = { it.id }) { tx ->
                            val idx = runningIdx++
                            SwipeableTransactionRow(
                                transaction = tx,
                                index = idx,
                                language = lang,
                                editLabel = strings.editWord,
                                deleteLabel = strings.delete,
                                onEdit = { onEditTransaction(tx) },
                                onDelete = { onDeleteTransaction(tx.id) }
                            )
                        }
                    }

                    if (filtered.size > visibleItems.size) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(
                                    onClick = { pageLimit += 50 },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("tx_load_more_button")
                                ) {
                                    Text(strings.loadMoreButton, color = palette.goldPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDayGroupHeader(millis: Long, strings: AppStrings, lang: AppLanguage): String {
    val todayCal = Calendar.getInstance()
    val targetCal = Calendar.getInstance().apply { timeInMillis = millis }

    fun sameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    if (sameDay(todayCal, targetCal)) return strings.todayLabel
    val yestCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (sameDay(yestCal, targetCal)) return strings.yesterdayLabel

    val locale = if (lang == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
    val formatted = SimpleDateFormat("EEE, d MMM yyyy", locale).format(Date(millis))
    return if (lang == AppLanguage.BENGALI) toBengaliDigits(formatted) else formatted
}
