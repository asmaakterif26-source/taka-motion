package com.example.ui.screens.tools

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.DebtDirection
import com.example.data.local.DebtRecordEntity
import com.example.localization.AppStrings
import com.example.localization.formatTaka
import com.example.localization.formatTimestamp
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.AnimatedMoneyEmptyState
import com.example.ui.components.AnimatedTakaCounter
import com.example.ui.components.GlassCard
import com.example.ui.components.StylizedTakaBanknote
import com.example.ui.components.TakaBanknoteSpecs
import com.example.ui.components.banknoteStyleFor
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

// 6. Cash Note Counter
@Composable
fun CashNoteCounterToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onAddCashToBalance: (Double, Int) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    val counts = remember { mutableStateMapOf<Int, Int>().apply { TakaBanknoteSpecs.forEach { put(it.denomination, 0) } } }

    val totalCash = TakaBanknoteSpecs.sumOf { spec -> spec.denomination * (counts[spec.denomination] ?: 0).toDouble() }
    val dominantDenom = TakaBanknoteSpecs.maxByOrNull { counts[it.denomination] ?: 0 }?.denomination ?: 500

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ToolScreenTopBar(
            title = strings.toolCashCounter,
            onBack = onBack,
            onHelp = onOpenHelp,
            helpContentDescription = strings.helpButtonDesc,
            trailing = {
                TextButton(onClick = { TakaBanknoteSpecs.forEach { counts[it.denomination] = 0 } }) {
                    Text(strings.clear, color = palette.goldPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            goldGlowBorder = true
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(strings.totalBalance, color = palette.textMuted, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                AnimatedTakaCounter(targetAmount = totalCash, language = lang, fontSizeSp = 32)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (totalCash > 0.0) {
                            onAddCashToBalance(totalCash, dominantDenom)
                            TakaBanknoteSpecs.forEach { counts[it.denomination] = 0 }
                        }
                    },
                    enabled = totalCash > 0.0,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    modifier = Modifier.fillMaxWidth().testTag("cash_counter_add_btn")
                ) {
                    Text(strings.addCashToBalance, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(TakaBanknoteSpecs.reversed(), key = { it.denomination }) { spec ->
                val qty = counts[spec.denomination] ?: 0
                val lineTotal = qty * spec.denomination.toDouble()
                val qtyStr = if (lang == AppLanguage.BENGALI) toBengaliDigits(qty.toString()) else qty.toString()

                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("cash_row_${spec.denomination}"),
                    cornerRadius = 20.dp,
                    onClick = { counts[spec.denomination] = qty + 1 }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(86.dp).height(46.dp), contentAlignment = Alignment.CenterStart) {
                            val stackLayers = qty.coerceIn(1, 3)
                            for (layer in 0 until stackLayers) {
                                StylizedTakaBanknote(
                                    style = banknoteStyleFor(spec.denomination),
                                    language = lang,
                                    compact = true,
                                    modifier = Modifier
                                        .width(74.dp)
                                        .offset(x = (layer * 4).dp, y = (-layer * 2).dp),
                                    elevation = 4.dp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatTaka(spec.denomination.toDouble(), lang),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFamily = OutfitFontFamily
                            )
                            Text(
                                text = formatTaka(lineTotal, lang),
                                color = palette.goldPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurfaceElevated)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable { if (qty > 0) counts[spec.denomination] = qty - 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = qtyStr,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd)))
                                    .clickable { counts[spec.denomination] = qty + 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = palette.onGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 7. Dena-Paona (Debt Tracker)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DenaPaonaToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onAddDebt: (String, DebtDirection, Double, Long, String) -> Unit,
    onPartialPay: (DebtRecordEntity, Double) -> Unit,
    onSettle: (DebtRecordEntity) -> Unit,
    onDeleteDebt: (Long) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val lang = uiState.preferences.language
    val now = System.currentTimeMillis()
    var filterIdx by remember { mutableIntStateOf(0) } // 0=All, 1=Receive, 2=Give, 3=Overdue, 4=Settled
    var showAddDialog by remember { mutableStateOf(false) }
    var partialTarget by remember { mutableStateOf<DebtRecordEntity?>(null) }

    val totalGet = uiState.debts.filter { !it.isSettled && it.direction == DebtDirection.TO_RECEIVE }
        .sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0.0) }
    val totalGive = uiState.debts.filter { !it.isSettled && it.direction == DebtDirection.TO_GIVE }
        .sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0.0) }

    val filteredDebts = remember(uiState.debts, filterIdx) {
        uiState.debts.filter { d ->
            when (filterIdx) {
                1 -> !d.isSettled && d.direction == DebtDirection.TO_RECEIVE
                2 -> !d.isSettled && d.direction == DebtDirection.TO_GIVE
                3 -> !d.isSettled && d.dueDateMillis < now
                4 -> d.isSettled
                else -> !d.isSettled
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ToolScreenTopBar(
            title = strings.toolDenaPaona,
            onBack = onBack,
            onHelp = onOpenHelp,
            helpContentDescription = strings.helpButtonDesc,
            trailing = {
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_debt_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addDebtButton, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.iWillGetLabel, color = palette.textMuted, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatTaka(totalGet, lang),
                        color = palette.incomeGreen,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }
            }
            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.iHaveToGiveLabel, color = palette.textMuted, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatTaka(totalGive, lang),
                        color = palette.expenseRed,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        val tabs = listOf(strings.filterAll, strings.iWillGetLabel, strings.iHaveToGiveLabel, strings.filterOverdue, strings.filterSettled)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = filterIdx == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (active) palette.goldPrimary else palette.glassSurface)
                        .border(1.dp, if (active) palette.goldPrimary else palette.glassBorder, RoundedCornerShape(99.dp))
                        .clickable { filterIdx = idx }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) palette.onGold else palette.textMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filteredDebts.isEmpty()) {
            AnimatedMoneyEmptyState(title = strings.noDebtsTitle, subtitle = strings.noDebtsHint)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredDebts, key = { it.id }) { debt ->
                    val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0.0)
                    val isOverdue = !debt.isSettled && debt.dueDateMillis < now
                    val accent = if (debt.direction == DebtDirection.TO_RECEIVE) palette.incomeGreen else palette.expenseRed

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = debt.personName,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = OutfitFontFamily
                                        )
                                        if (isOverdue) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(palette.expenseRed.copy(alpha = 0.18f))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(strings.overdueStatus, color = palette.expenseRed, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else if (debt.isSettled) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(palette.incomeGreen.copy(alpha = 0.18f))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(strings.settledLabel, color = palette.incomeGreen, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    val sub = buildString {
                                        append(if (debt.direction == DebtDirection.TO_RECEIVE) strings.iWillGetLabel else strings.iHaveToGiveLabel)
                                        append(" · ")
                                        append(formatTimestamp(debt.dueDateMillis, lang))
                                        if (debt.note.isNotBlank()) append(" · ${debt.note}")
                                    }
                                    Text(sub, color = palette.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatTaka(remaining, lang),
                                        color = accent,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = OutfitFontFamily
                                    )
                                    if (debt.paidAmount > 0 && !debt.isSettled) {
                                        Text(
                                            text = "${formatTaka(debt.paidAmount, lang)} / ${formatTaka(debt.totalAmount, lang)}",
                                            color = palette.textMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!debt.isSettled) {
                                    OutlinedButton(
                                        onClick = { partialTarget = debt },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                                    ) {
                                        Text(strings.partialPaymentButton, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center)
                                    }
                                    Button(
                                        onClick = { onSettle(debt) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.incomeGreen, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.markSettledButton, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.Center)
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                IconButton(onClick = { onDeleteDebt(debt.id) }) {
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
        var person by remember { mutableStateOf("") }
        var amtText by remember { mutableStateOf("") }
        var noteText by remember { mutableStateOf("") }
        var daysUntilDue by remember { mutableStateOf("7") }
        var direction by remember { mutableStateOf(DebtDirection.TO_RECEIVE) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addDebtButton, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(DebtDirection.TO_RECEIVE to strings.iWillGetLabel, DebtDirection.TO_GIVE to strings.iHaveToGiveLabel).forEach { (dir, lbl) ->
                            val sel = direction == dir
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) palette.goldPrimary else palette.glassSurface)
                                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable { direction = dir }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedTextField(value = person, onValueChange = { person = it }, label = { Text(strings.personNameLabel) }, singleLine = true)
                    OutlinedTextField(value = amtText, onValueChange = { amtText = it }, label = { Text(strings.amountLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = daysUntilDue, onValueChange = { daysUntilDue = it.filter { c -> c.isDigit() } }, label = { Text("Days due") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text(strings.noteLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amtText.toDoubleOrNull() ?: 0.0
                        val days = daysUntilDue.toLongOrNull() ?: 7L
                        if (person.isNotBlank() && amt > 0) {
                            onAddDebt(person.trim(), direction, amt, System.currentTimeMillis() + days * 86_400_000L, noteText.trim())
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold)
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
        )
    }

    partialTarget?.let { debt ->
        var partText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { partialTarget = null },
            title = { Text("${strings.partialPaymentButton} · ${debt.personName}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = partText,
                    onValueChange = { partText = it },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = partText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            onPartialPay(debt, amt)
                            partialTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold)
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { partialTarget = null }) { Text(strings.cancel) } }
        )
    }
}

// 8. Savings Challenge (30-Day & 52-Week Grid)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavingsChallengeToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onUpdateConfig: (String, Double, Long) -> Unit,
    onToggleDay: (Int, Double) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val prefs = uiState.preferences
    val lang = prefs.language
    val totalCells = if (prefs.challengeMode == "52_WEEK") 52 else 30
    val baseAmount = prefs.challengeBaseAmount.coerceAtLeast(10.0)
    val doneSet = prefs.challengeCompletedDays

    var baseInput by remember(baseAmount) { mutableStateOf(baseAmount.toInt().toString()) }

    val totalTarget = (1..totalCells).sumOf { it * baseAmount }
    val totalSaved = doneSet.filter { it in 1..totalCells }.sumOf { it * baseAmount }
    val progress = (doneSet.count { it in 1..totalCells }.toFloat() / totalCells.toFloat()).coerceIn(0f, 1f)
    val animProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(550), label = "chal_ring")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolScreenTopBar(
                title = strings.toolSavingsChallenge,
                onBack = onBack,
                onHelp = onOpenHelp,
                helpContentDescription = strings.helpButtonDesc
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("30_DAY" to strings.challenge30Day, "52_WEEK" to strings.challenge52Week).forEach { (mode, lbl) ->
                    val sel = prefs.challengeMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) palette.goldPrimary else palette.glassSurface)
                            .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                            .clickable { onUpdateConfig(mode, baseAmount, prefs.challengeLinkedGoalId) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, goldGlowBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { animProgress },
                            color = palette.goldBright,
                            trackColor = palette.glassBorder,
                            strokeWidth = 7.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        val pctText = "${(progress * 100).toInt()}%"
                        Text(
                            text = if (lang == AppLanguage.BENGALI) toBengaliDigits(pctText) else pctText,
                            color = palette.goldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.savedAcrossAll, color = palette.textMuted, fontSize = 12.sp)
                        Text(
                            text = formatTaka(totalSaved, lang),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily
                        )
                        Text(
                            text = "${strings.ofWord} ${formatTaka(totalTarget, lang)}",
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = baseInput,
                            onValueChange = {
                                baseInput = it.filter { c -> c.isDigit() }
                                baseInput.toDoubleOrNull()?.takeIf { v -> v >= 5 }?.let { valid ->
                                    onUpdateConfig(prefs.challengeMode, valid, prefs.challengeLinkedGoalId)
                                }
                            },
                            label = { Text(strings.startingAmountLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.savingsGoals.isNotEmpty()) {
                        Text(strings.linkSavingsGoalLabel, color = palette.textMuted, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val noLinkSel = prefs.challengeLinkedGoalId == 0L
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (noLinkSel) palette.goldPrimary else palette.glassSurfaceElevated)
                                    .clickable { onUpdateConfig(prefs.challengeMode, baseAmount, 0L) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(strings.noGoalLink, color = if (noLinkSel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            uiState.savingsGoals.forEach { goal ->
                                val sel = prefs.challengeLinkedGoalId == goal.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (sel) palette.goldPrimary else palette.glassSurfaceElevated)
                                        .clickable { onUpdateConfig(prefs.challengeMode, baseAmount, goal.id) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(goal.name, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (step in 1..totalCells) {
                    val done = step in doneSet
                    val cellAmount = step * baseAmount
                    val numTxt = if (lang == AppLanguage.BENGALI) toBengaliDigits(step.toString()) else step.toString()

                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (done) Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                                else Brush.linearGradient(listOf(palette.glassSurface, palette.glassSurface))
                            )
                            .border(1.dp, if (done) palette.goldBright else palette.glassBorder, RoundedCornerShape(14.dp))
                            .clickable { onToggleDay(step, cellAmount) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "#$numTxt",
                                color = if (done) palette.onGold else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatTaka(cellAmount, lang),
                                color = if (done) palette.onGold else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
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
