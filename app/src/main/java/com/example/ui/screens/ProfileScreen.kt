package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.RestorePage
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.EffectsLevel
import com.example.data.local.ThemeMode
import com.example.data.local.UserProfileEntity
import com.example.localization.AppStrings
import com.example.ui.TakaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.ProfileListRowItem
import com.example.ui.components.ScreenHelpHeaderButton
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

@Composable
fun ProfileScreen(
    uiState: TakaUiState,
    strings: AppStrings,
    batterySaverActive: Boolean = false,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onStartSetPin: () -> Unit,
    onRequestChangePin: () -> Unit,
    onRequestDisablePin: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    onReplayOpening: () -> Unit,
    onReplayCoachGuide: () -> Unit,
    onClearAllData: () -> Unit,
    onRequestPinThenClearAll: () -> Unit,
    onLoadSampleData: () -> Unit,
    onRemoveSampleData: () -> Unit,
    onBuildCsv: () -> String,
    onBuildJsonBackup: () -> String,
    onRestoreJsonBackup: (String) -> Boolean,
    onRestoreLatestAutoBackup: () -> Unit,
    onSetEffectsLevel: (EffectsLevel) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onOpenHelp: () -> Unit,
    onShowToast: (String) -> Unit,
    onOpenAddProfile: () -> Unit = {},
    onSelectProfile: (UserProfileEntity) -> Unit = {},
    onEditProfile: (UserProfileEntity) -> Unit = {},
    onDeleteProfile: (UserProfileEntity) -> Unit = {}
) {
    val palette = LocalTakaPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = uiState.preferences
    val activeColorIndex = uiState.activeProfile?.avatarColorIndex ?: 0

    var nameInput by remember(prefs.userName) { mutableStateOf(prefs.userName) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onBuildCsv().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onShowToast(strings.exportSuccess)
            }
        }
    }

    val jsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onBuildJsonBackup().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onShowToast(strings.exportSuccess)
            }
        }
    }

    val jsonRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (content != null && onRestoreJsonBackup(content)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onShowToast(strings.restoreSuccess)
            } else {
                onShowToast(strings.restoreFailed)
            }
        }
    }

    LaunchedEffect(nameInput) {
        if (nameInput != prefs.userName && nameInput.isNotBlank()) {
            onUpdateUserName(nameInput)
        }
    }

    val avatarInitial = nameInput.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.profileTitle,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily
                )
                ScreenHelpHeaderButton(
                    contentDescription = strings.helpButtonDesc,
                    testTag = "profile_help_button",
                    onClick = onOpenHelp
                )
            }
        }

        // Active Profile Avatar + Editable Name
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatarBadge(
                        name = nameInput.ifBlank { "?" },
                        colorIndex = activeColorIndex,
                        size = 62.dp,
                        cornerRadius = 20.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 24) nameInput = it },
                        placeholder = { Text(strings.yourNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.goldPrimary,
                            unfocusedBorderColor = palette.glassBorder,
                            focusedContainerColor = palette.glassSurface,
                            unfocusedContainerColor = palette.glassSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_name_input")
                    )
                }
            }
        }

        // Multi-Profile / Users Management Card
        item {
            val profilesToShow = uiState.profiles.ifEmpty {
                listOf(
                    UserProfileEntity(
                        id = prefs.activeProfileId,
                        name = prefs.userName,
                        avatarColorIndex = activeColorIndex,
                        pinEnabled = prefs.pinEnabled,
                        pinHash = prefs.pinHash
                    )
                )
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = strings.profilesSectionTitle,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OutfitFontFamily
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = strings.profilesSectionDesc,
                                color = palette.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    profilesToShow.forEach { profile ->
                        ProfileListRowItem(
                            profile = profile,
                            isActive = profile.id == prefs.activeProfileId,
                            canDelete = profilesToShow.size > 1,
                            strings = strings,
                            onSelect = { onSelectProfile(profile) },
                            onEdit = { onEditProfile(profile) },
                            onDelete = { onDeleteProfile(profile) }
                        )
                    }

                    Button(
                        onClick = onOpenAddProfile,
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.goldPrimary,
                            contentColor = palette.onGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_add_new_btn")
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.addProfileButton,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            fontFamily = OutfitFontFamily
                        )
                    }
                }
            }
        }

        // Language, Appearance (Auto / Dark / Light), PIN Lock
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.languageSection,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        SegmentedControlRow(
                            options = listOf(AppLanguage.ENGLISH to "English", AppLanguage.BENGALI to "বাংলা"),
                            selected = prefs.language,
                            onSelect = onSelectLanguage
                        )
                    }

                    HorizontalDivider(color = palette.glassBorder)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.themeSection,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        SegmentedControlRow(
                            options = listOf(
                                ThemeMode.AUTO to strings.themeAuto,
                                ThemeMode.DARK to strings.themeDark,
                                ThemeMode.LIGHT to strings.themeLight
                            ),
                            selected = prefs.themeMode,
                            onSelect = onSelectThemeMode
                        )
                    }

                    HorizontalDivider(color = palette.glassBorder)

                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            text = "${strings.pinLockTitle} · ${if (prefs.pinEnabled) strings.pinOn else strings.pinOff}",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = strings.pinNote,
                            color = palette.textMuted,
                            fontSize = 12.5.sp
                        )
                        Spacer(Modifier.height(12.dp))

                        if (prefs.pinEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRequestChangePin,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).testTag("change_pin_button")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.changePin, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = onRequestDisablePin,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).testTag("disable_pin_button")
                                ) {
                                    Text(strings.turnOff, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        } else {
                            Button(
                                onClick = onStartSetPin,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.goldPrimary,
                                    contentColor = palette.onGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enable_pin_button")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.turnOn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Sample Data, Tour & Safe Reset Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.sampleDataSection,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (prefs.isDemoDataLoaded) strings.sampleDataNote else strings.localOnlyNote,
                        color = palette.textMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))

                    if (prefs.isDemoDataLoaded) {
                        OutlinedButton(
                            onClick = onRemoveSampleData,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("remove_demo_button")
                        ) {
                            Text(strings.removeSampleAction, color = palette.expenseRed, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onLoadSampleData,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("load_demo_button")
                        ) {
                            Text(strings.loadSampleAction, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReplayOpening,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp).testTag("replay_intro_button")
                        ) {
                            Text(strings.replayIntro, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2, textAlign = TextAlign.Center)
                        }
                        OutlinedButton(
                            onClick = onReplayCoachGuide,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp).testTag("replay_coach_button")
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.replayGuideLabel, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2, textAlign = TextAlign.Center)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("clear_all_button")
                    ) {
                        Text(
                            text = strings.clearAllData,
                            color = palette.expenseRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Export CSV & JSON Backup / Restore Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.backupSectionTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(strings.backupSectionNote, color = palette.textMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(strings.autoBackupNote, color = palette.goldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { csvLauncher.launch("taka_motion_transactions.csv") },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp).testTag("export_csv_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.exportCsvButton, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center)
                        }
                        OutlinedButton(
                            onClick = { jsonBackupLauncher.launch("taka_motion_backup.json") },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp).testTag("backup_json_button")
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.backupJsonButton, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { jsonRestoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("restore_json_button")
                    ) {
                        Icon(Icons.Rounded.RestorePage, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.restoreJsonButton, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRestoreLatestAutoBackup,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("restore_auto_backup_button")
                    ) {
                        Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.restoreAutoBackupButton, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Visual Effects & Sound Settings
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.motionSettingsTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = OutfitFontFamily
                    )
                    if (batterySaverActive) {
                        Text(strings.batterySaverActiveNote, color = palette.goldPrimary, fontSize = 12.sp)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.effectsLevelLabel,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.5.sp
                        )
                        SegmentedControlRow(
                            options = listOf(
                                EffectsLevel.FULL to strings.effectsFull,
                                EffectsLevel.BALANCED to strings.effectsBalanced,
                                EffectsLevel.OFF to strings.effectsOff
                            ),
                            selected = prefs.effectsLevel,
                            onSelect = onSetEffectsLevel
                        )
                    }
                    ProfileSwitchRow(
                        label = strings.soundEffectsLabel,
                        checked = prefs.soundEffectsEnabled,
                        onCheckedChange = onSetSoundEffects,
                        tag = "switch_sound_effects"
                    )
                }
            }
        }

        item {
            Text(
                text = "${strings.versionLine} · ${strings.tagline}",
                color = palette.textMuted,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }
    }

    if (showClearConfirm) {
        var resetTyped by remember { mutableStateOf("") }
        var mismatchErr by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.clearAllData, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.typeResetInstruction, fontSize = 13.sp)
                    OutlinedTextField(
                        value = resetTyped,
                        onValueChange = {
                            resetTyped = it
                            mismatchErr = false
                        },
                        placeholder = { Text("RESET") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("confirm_reset_input")
                    )
                    if (mismatchErr) {
                        Text(strings.typeResetMismatch, color = palette.expenseRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetTyped.trim() != "RESET") {
                            mismatchErr = true
                        } else {
                            showClearConfirm = false
                            if (prefs.pinEnabled) {
                                onRequestPinThenClearAll()
                            } else {
                                onClearAllData()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.expenseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(strings.resetButtonLabel, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun <T> SegmentedControlRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalTakaPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) {
                            Brush.linearGradient(listOf(palette.goldButtonStart, palette.goldButtonEnd))
                        } else {
                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { onSelect(value) }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = label,
                    color = if (isSelected) palette.onGold else palette.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProfileSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val palette = LocalTakaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.5.sp,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onGold,
                checkedTrackColor = palette.goldPrimary
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
