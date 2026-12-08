package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.TakaRepository
import com.example.localization.AppStrings
import com.example.localization.formatTimestamp
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private const val MAX_TX_AMOUNT = 999_999_999.99

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    existingTransaction: TransactionEntity?,
    depositGoal: SavingsGoalEntity?,
    withdrawGoal: SavingsGoalEntity? = null,
    initialType: TransactionType,
    initialAmount: Double? = null,
    initialTimestampMillis: Long = System.currentTimeMillis(),
    currentBalance: Double,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onShowErrorToast: (String) -> Unit,
    onSave: (
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        note: String,
        denominationHint: Int?,
        timestampMillis: Long
    ) -> Unit,
    onDepositGoal: (SavingsGoalEntity, Double) -> Unit,
    onWithdrawGoal: (SavingsGoalEntity, Double) -> Unit = { _, _ -> },
    onDelete: ((Long) -> Unit)?
) {
    val palette = LocalTakaPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isGoalDeposit = depositGoal != null
    val isGoalWithdraw = withdrawGoal != null
    val normalizedInitialType = when (initialType) {
        TransactionType.TRANSFER_IN -> TransactionType.INCOME
        TransactionType.TRANSFER_OUT -> TransactionType.EXPENSE
        else -> initialType
    }

    var selectedType by remember(existingTransaction, initialType) {
        mutableStateOf(
            when (val t = existingTransaction?.type ?: normalizedInitialType) {
                TransactionType.TRANSFER_IN -> TransactionType.INCOME
                TransactionType.TRANSFER_OUT -> TransactionType.EXPENSE
                else -> t
            }
        )
    }

    val isGenericNew = !isGoalDeposit && !isGoalWithdraw && existingTransaction == null &&
        (selectedType == TransactionType.INCOME || selectedType == TransactionType.EXPENSE)

    var amountText by remember(existingTransaction, initialType, initialAmount) {
        val raw = existingTransaction?.amount ?: initialAmount
        mutableStateOf(
            when {
                raw == null || raw <= 0.0 -> ""
                raw % 1.0 == 0.0 -> raw.toLong().toString()
                else -> String.format("%.2f", raw)
            }
        )
    }
    var category by remember(existingTransaction, initialType) {
        mutableStateOf(existingTransaction?.category ?: defaultCategoryFor(normalizedInitialType))
    }
    var note by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.note ?: "")
    }
    var selectedDenom by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.denominationHint)
    }
    var chosenTimestampMillis by remember(existingTransaction, initialTimestampMillis) {
        mutableLongStateOf(existingTransaction?.timestampMillis ?: initialTimestampMillis)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var pickerResetKey by remember { mutableIntStateOf(0) }
    var deleteArmed by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val categories = when (selectedType) {
        TransactionType.INCOME -> listOf("Salary", "Business", "Freelance", "Gift", "Other")
        TransactionType.ADD_MONEY -> listOf("Cash", "Bank", "Mobile banking", "Other")
        TransactionType.EXPENSE -> listOf("Food", "Transport", "Shopping", "Bills", "Health", "Education", "Entertainment", "Other")
        else -> listOf("Other")
    }

    val sheetTitle = when {
        isGoalDeposit -> "${strings.addToGoal}: ${depositGoal!!.name}"
        isGoalWithdraw -> "${strings.withdrawFromGoal}: ${withdrawGoal!!.name}"
        existingTransaction != null -> strings.editTransaction
        selectedType == TransactionType.ADD_MONEY -> strings.addMoney
        selectedType == TransactionType.INCOME -> strings.addIncome
        selectedType == TransactionType.EXPENSE -> strings.addExpense
        else -> strings.newTransaction
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = chosenTimestampMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { pickedUtc ->
                            val utcCal = Calendar.getInstance().apply { timeInMillis = pickedUtc }
                            val localCal = Calendar.getInstance().apply {
                                timeInMillis = chosenTimestampMillis
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            chosenTimestampMillis = localCal.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = sheetTitle,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OutfitFontFamily
            )

            // Income / Expense Segmented Switch for generic new entry
            if (isGenericNew) {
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
                        TransactionType.INCOME to strings.incomeWord,
                        TransactionType.EXPENSE to strings.expenseWord
                    ).forEach { (tType, label) ->
                        val active = selectedType == tType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    selectedType = tType
                                    category = defaultCategoryFor(tType)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) palette.onGold else palette.textMuted,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Big Gold ৳ Amount Input Box (supports up to 2 decimal places)
            Column {
                Text(
                    text = strings.amountLabel,
                    color = palette.textMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "৳",
                        color = palette.goldPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = amountText,
                        onValueChange = { next ->
                            val clean = sanitizeDecimalInput(next)
                            amountText = clean
                            pickerResetKey++
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        cursorBrush = SolidColor(palette.goldPrimary),
                        decorationBox = { inner ->
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    color = palette.textMuted.copy(alpha = 0.5f),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                            }
                            inner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tx_amount_input")
                    )
                }
            }

            // Interactive Note Picker Panel
            NotePickerPanel(
                language = language,
                strings = strings,
                externalAmountResetKey = pickerResetKey,
                onAmountUpdated = { total, lastDenom ->
                    amountText = if (total > 0) total.toLong().toString() else ""
                    selectedDenom = lastDenom
                }
            )

            // Date selector chips for backdated or same-day entries
            if (!isGoalDeposit && !isGoalWithdraw) {
                val todayStart = TakaRepository.startOfTodayMillis()
                val yesterdayMid = todayStart - 43_200_000L
                val isTodaySelected = chosenTimestampMillis >= todayStart
                val isYesterdaySelected = chosenTimestampMillis in (todayStart - 86_400_000L) until todayStart
                Column {
                    Text(
                        text = "${strings.dateLabel}: ${formatTimestamp(chosenTimestampMillis, language)}",
                        color = palette.textMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(strings.todayLabel, isTodaySelected) {
                                chosenTimestampMillis = System.currentTimeMillis()
                            },
                            Triple(strings.yesterdayLabel, isYesterdaySelected) {
                                chosenTimestampMillis = yesterdayMid
                            }
                        ).forEach { (label, active, onTap) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) palette.goldPrimary else palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable { onTap() }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) palette.onGold else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.glassSurface)
                                .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = strings.pickDateLabel,
                                color = palette.goldPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Category Pills (hidden for Goal Deposit / Withdraw)
            if (!isGoalDeposit && !isGoalWithdraw) {
                Column {
                    Text(
                        text = strings.categoryLabel,
                        color = palette.textMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val active = category == cat
                            val cColor = categoryColor(cat)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (active) cColor else palette.glassSurface)
                                    .border(1.dp, if (active) cColor else palette.glassBorder, RoundedCornerShape(99.dp))
                                    .clickable { category = cat }
                                    .padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat, selectedType),
                                    contentDescription = cat,
                                    tint = if (active) Color.White else cColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = cat,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (!isGoalDeposit && !isGoalWithdraw) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteLabel) },
                    placeholder = { Text(strings.notePlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tx_title_input")
                )
            }

            // Primary Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existingTransaction != null && onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            if (!deleteArmed) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                deleteArmed = true
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDelete(existingTransaction.id)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("tx_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = palette.expenseRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (deleteArmed) strings.deleteSure else strings.delete,
                            color = palette.expenseRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        val amt = amountText.toDoubleOrNull()
                        val hasTooManyDecimals = amountText.contains('.') && amountText.substringAfter('.').length > 2
                        when {
                            hasTooManyDecimals -> onShowErrorToast(strings.invalidAmountDecimals)
                            amt == null || !amt.isFinite() || amt <= 0.0 -> onShowErrorToast(strings.invalidAmountPositive)
                            amt > MAX_TX_AMOUNT -> onShowErrorToast(strings.invalidAmountLimit)
                            isGoalDeposit -> {
                                if (amt > currentBalance) {
                                    onShowErrorToast(strings.notEnoughBalance)
                                } else {
                                    isSubmitting = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDepositGoal(depositGoal!!, amt)
                                    scope.launch { delay(400); isSubmitting = false }
                                }
                            }
                            isGoalWithdraw -> {
                                if (amt > withdrawGoal!!.savedAmount) {
                                    onShowErrorToast(strings.withdrawLimitError)
                                } else {
                                    isSubmitting = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onWithdrawGoal(withdrawGoal, amt)
                                    scope.launch { delay(400); isSubmitting = false }
                                }
                            }
                            else -> {
                                isSubmitting = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val finalTitle = note.trim().ifEmpty { category }
                                onSave(finalTitle, amt, selectedType, category, note.trim(), selectedDenom, chosenTimestampMillis)
                                scope.launch { delay(400); isSubmitting = false }
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.goldPrimary,
                        contentColor = palette.onGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("tx_save_button")
                ) {
                    Icon(
                        imageVector = if (isGoalDeposit || isGoalWithdraw) Icons.Rounded.Savings else Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isGoalDeposit -> strings.addToGoal
                            isGoalWithdraw -> strings.withdrawFromGoal
                            else -> strings.save
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun sanitizeDecimalInput(raw: String): String {
    val sb = StringBuilder()
    var seenDot = false
    var decimals = 0
    for (ch in raw) {
        when {
            ch.isDigit() -> {
                if (seenDot) {
                    if (decimals < 2) {
                        sb.append(ch)
                        decimals++
                    }
                } else {
                    if (sb.length < 9) sb.append(ch)
                }
            }
            ch == '.' && !seenDot -> {
                seenDot = true
                if (sb.isEmpty()) sb.append('0')
                sb.append('.')
            }
        }
    }
    return sb.toString()
}

private fun defaultCategoryFor(type: TransactionType): String = when (type) {
    TransactionType.INCOME -> "Salary"
    TransactionType.ADD_MONEY -> "Cash"
    TransactionType.EXPENSE -> "Food"
    else -> "Other"
}
