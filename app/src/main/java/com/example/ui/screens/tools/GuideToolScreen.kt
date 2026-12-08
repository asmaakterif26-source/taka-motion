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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.GuideContent
import com.example.localization.HelpTopic
import com.example.localization.stringsFor
import com.example.localization.toBengaliDigits
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@Composable
fun GuideToolScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenTool: (SmartToolRoute) -> Unit,
    onReplayCoachMarks: () -> Unit
) {
    val palette = LocalTakaPalette.current
    var guideLanguage by remember(uiState.preferences.language) {
        mutableStateOf(uiState.preferences.language)
    }
    val activeStrings = remember(guideLanguage) { stringsFor(guideLanguage) }
    val bn = guideLanguage == AppLanguage.BENGALI

    var rawQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(rawQuery) {
        if (rawQuery.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(300)
            debouncedQuery = rawQuery
        }
    }

    var filterIdx by remember { mutableIntStateOf(0) } // 0=All, 1=Calculators, 2=Planning, 3=Core
    val filterLabels = if (bn) {
        listOf("সব", "হিসাব", "পরিকল্পনা ও অটো", "মূল স্ক্রিন")
    } else {
        listOf("All", "Calculators", "Planning & Auto", "Core Screens")
    }

    val allEntries = remember(guideLanguage) { GuideContent.allEntries(guideLanguage) }
    val filteredEntries = remember(allEntries, debouncedQuery, filterIdx) {
        val q = debouncedQuery.trim().lowercase()
        allEntries.filter { entry ->
            val catOk = when (filterIdx) {
                1 -> entry.topic in setOf(
                    HelpTopic.CALCULATOR,
                    HelpTopic.LOAN_EMI,
                    HelpTopic.SAVINGS_GROWTH,
                    HelpTopic.CASH_COUNTER,
                    HelpTopic.DISCOUNT_VAT_PROFIT
                )
                2 -> entry.topic in setOf(
                    HelpTopic.BUDGET_PLANNER,
                    HelpTopic.BILL_REMINDERS,
                    HelpTopic.DENA_PAONA,
                    HelpTopic.SAVINGS_CHALLENGE,
                    HelpTopic.RECURRING
                )
                3 -> entry.topic == HelpTopic.HOME
                else -> true
            }
            val qOk = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.whatItDoes.lowercase().contains(q) ||
                entry.whenToUse.lowercase().contains(q) ||
                entry.exampleText.lowercase().contains(q)
            catOk && qOk
        }
    }

    val overview = remember(guideLanguage) { GuideContent.overviewBullets(guideLanguage) }
    val habits = remember(guideLanguage) { GuideContent.dailyHabitSteps(guideLanguage) }
    val mistakes = remember(guideLanguage) { GuideContent.mistakesAndFixes(guideLanguage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ToolScreenTopBar(
            title = activeStrings.toolGuide,
            onBack = onBack,
            trailing = {
                GuideLanguagePill(
                    selected = guideLanguage,
                    onSelect = { guideLanguage = it },
                    modifier = Modifier.testTag("guide_language_toggle")
                )
            }
        )

        OutlinedTextField(
            value = rawQuery,
            onValueChange = { rawQuery = it },
            placeholder = { Text(if (bn) "গাইড বা টুল খুঁজুন..." else "Search guide topics & tools...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted) },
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
                .padding(bottom = 8.dp)
                .testTag("guide_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterLabels.forEachIndexed { idx, lbl ->
                val sel = filterIdx == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (sel) palette.goldPrimary else palette.glassSurface)
                        .border(1.dp, if (sel) palette.goldPrimary else palette.glassBorder, RoundedCornerShape(99.dp))
                        .clickable { filterIdx = idx }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = lbl,
                        color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Guided Tour Replay Button
            item {
                OutlinedButton(
                    onClick = onReplayCoachMarks,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("guide_replay_coach_btn")
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(activeStrings.replayGuideLabel, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (debouncedQuery.isBlank() && filterIdx == 0) {
                // Part A: Overview
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, goldGlowBorder = true) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (bn) "অ্যাপ পরিচিতি (এক নজরে)" else "App Overview",
                                color = palette.goldPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                            overview.forEach { (title, desc) ->
                                Column {
                                    Text("• $title", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                    Text(desc, color = palette.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }

                // Part B: 7-Step Daily Habit
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (bn) "দৈনিক ব্যবহারের ৭ ধাপ" else "7-Step Daily Money Habit",
                                color = palette.incomeGreen,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                            habits.forEach { step ->
                                val num = if (bn) toBengaliDigits(step.stepNumber.toString()) else step.stepNumber.toString()
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(palette.goldGlow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(num, color = palette.goldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(step.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                        Text(step.detail, color = palette.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Part D: Common Mistakes & Fixes
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (bn) "সাধারণ ভুল ও সমাধান" else "Common Mistakes & Fixes",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                            mistakes.forEach { mf ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.glassSurfaceElevated)
                                        .padding(10.dp)
                                ) {
                                    Text(mf.problem, color = palette.expenseRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(2.dp))
                                    Text(mf.solution, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Tool Cards Directory with deep links
            items(filteredEntries, key = { "${it.topic.name}_${it.title}" }) { entry ->
                val targetRoute = routeForTopic(entry.topic)
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = entry.title,
                            color = palette.goldPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OutfitFontFamily
                        )
                        Text(entry.whatItDoes, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = (if (bn) "কখন ব্যবহার করবেন: " else "When to use: ") + entry.whenToUse,
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                        entry.howToUseSteps.forEachIndexed { idx, s ->
                            val idxStr = if (bn) toBengaliDigits("${idx + 1}.") else "${idx + 1}."
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.incomeGreen, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("$idxStr $s", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.5.sp)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.goldGlow)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(entry.exampleText, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        }

                        if (targetRoute != SmartToolRoute.NONE) {
                            OutlinedButton(
                                onClick = { onOpenTool(targetRoute) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guide_open_${targetRoute.name.lowercase()}")
                            ) {
                                Text(activeStrings.openThisToolButton, color = palette.goldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun routeForTopic(topic: HelpTopic): SmartToolRoute = when (topic) {
    HelpTopic.CALCULATOR -> SmartToolRoute.CALCULATOR
    HelpTopic.BUDGET_PLANNER -> SmartToolRoute.BUDGET_PLANNER
    HelpTopic.LOAN_EMI -> SmartToolRoute.LOAN_EMI
    HelpTopic.BILL_REMINDERS -> SmartToolRoute.BILL_REMINDERS
    HelpTopic.SAVINGS_GROWTH -> SmartToolRoute.SAVINGS_GROWTH
    HelpTopic.CASH_COUNTER -> SmartToolRoute.CASH_COUNTER
    HelpTopic.DENA_PAONA -> SmartToolRoute.DENA_PAONA
    HelpTopic.SAVINGS_CHALLENGE -> SmartToolRoute.SAVINGS_CHALLENGE
    HelpTopic.DISCOUNT_VAT_PROFIT -> SmartToolRoute.DISCOUNT_VAT_PROFIT
    HelpTopic.RECURRING -> SmartToolRoute.RECURRING_TX
    else -> SmartToolRoute.NONE
}

@Composable
fun GuideLanguagePill(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            AppLanguage.ENGLISH to "EN",
            AppLanguage.BENGALI to "বাংলা"
        ).forEach { (langOption, label) ->
            val active = selected == langOption
            val optionTag = if (langOption == AppLanguage.ENGLISH) "guide_lang_en" else "guide_lang_bn"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) palette.goldPrimary else Color.Transparent)
                    .clickable { onSelect(langOption) }
                    .testTag(optionTag)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (active) palette.onGold else MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicHelpBottomSheet(
    topic: HelpTopic,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onOpenFullGuide: () -> Unit
) {
    val palette = LocalTakaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sheetLang by remember(topic, language) { mutableStateOf(language) }
    val activeStrings = remember(sheetLang) { stringsFor(sheetLang) }
    val entry = remember(topic, sheetLang) { GuideContent.helpEntryFor(topic, sheetLang) }
    val bn = sheetLang == AppLanguage.BENGALI

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.title,
                    color = palette.goldPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                GuideLanguagePill(
                    selected = sheetLang,
                    onSelect = { sheetLang = it },
                    modifier = Modifier.testTag("help_sheet_language_toggle")
                )
            }
            Text(
                text = entry.whatItDoes,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = (if (bn) "কখন ব্যবহার করবেন: " else "When to use: ") + entry.whenToUse,
                color = palette.textMuted,
                fontSize = 12.5.sp
            )
            entry.howToUseSteps.forEachIndexed { idx, s ->
                val idxStr = if (bn) toBengaliDigits("${idx + 1}.") else "${idx + 1}."
                Text("$idxStr $s", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.goldGlow)
                    .padding(12.dp)
            ) {
                Text(entry.exampleText, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(activeStrings.closeWord, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onOpenFullGuide()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    modifier = Modifier.weight(1f).testTag("help_open_full_guide")
                ) {
                    Text(activeStrings.toolGuide, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FirstRunCoachMarksOverlay(
    currentStep: Int,
    language: AppLanguage,
    strings: AppStrings,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onFinish: () -> Unit
) {
    val palette = LocalTakaPalette.current
    var coachLang by remember(language) { mutableStateOf(language) }
    val activeStrings = remember(coachLang) { stringsFor(coachLang) }
    val steps = remember(coachLang) { GuideContent.coachMarkSteps(coachLang) }
    val safeIdx = currentStep.coerceIn(0, steps.lastIndex)
    val step = steps[safeIdx]
    val isLast = safeIdx == steps.lastIndex

    val stepLabelRaw = activeStrings.stepOfFormat
        .replaceFirst("%d", (safeIdx + 1).toString())
        .replaceFirst("%d", steps.size.toString())
    val stepLabel = if (coachLang == AppLanguage.BENGALI) toBengaliDigits(stepLabelRaw) else stepLabelRaw

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(enabled = true, onClick = {})
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("coach_marks_overlay"),
            cornerRadius = 24.dp,
            goldGlowBorder = true
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stepLabel,
                        color = palette.goldPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    GuideLanguagePill(
                        selected = coachLang,
                        onSelect = { coachLang = it },
                        modifier = Modifier.testTag("coach_language_toggle")
                    )
                }
                Text(
                    text = step.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily
                )
                Text(
                    text = step.body,
                    color = palette.textMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("coach_skip_button")
                    ) {
                        Text(activeStrings.coachSkip, color = palette.textMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { if (isLast) onFinish() else onNext() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                        modifier = Modifier.testTag("coach_next_button")
                    ) {
                        Text(
                            text = if (isLast) activeStrings.coachFinish else activeStrings.coachNext,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
