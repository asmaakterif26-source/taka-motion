package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.localization.AppStrings
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

fun profileAvatarColors(colorIndex: Int, goldStart: Color, goldEnd: Color): Pair<List<Color>, Color> =
    when (colorIndex.coerceIn(0, 5)) {
        0 -> listOf(goldStart, goldEnd) to Color(0xFF1A1200)
        1 -> listOf(Color(0xFF2EE59D), Color(0xFF0E9F6E)) to Color(0xFF032216)
        2 -> listOf(Color(0xFF56CCF2), Color(0xFF2F80ED)) to Color(0xFFFFFFFF)
        3 -> listOf(Color(0xFFB794F6), Color(0xFF6B46C1)) to Color(0xFFFFFFFF)
        4 -> listOf(Color(0xFFFF758C), Color(0xFFD6365C)) to Color(0xFFFFFFFF)
        else -> listOf(Color(0xFF38EF7D), Color(0xFF11998E)) to Color(0xFF04221C)
    }

@Composable
fun ProfileAvatarBadge(
    name: String,
    colorIndex: Int,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    val (colors, textColor) = profileAvatarColors(colorIndex, palette.goldButtonStart, palette.goldButtonEnd)
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "T"
    val fontSp = (size.value * 0.42f).coerceIn(14f, 28f).sp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(colors))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = textColor,
            fontSize = fontSp,
            fontWeight = FontWeight.Bold,
            fontFamily = OutfitFontFamily
        )
    }
}

@Composable
fun ProfileListRowItem(
    profile: UserProfileEntity,
    isActive: Boolean,
    canDelete: Boolean,
    strings: AppStrings,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    val borderColor = if (isActive) palette.goldPrimary.copy(alpha = 0.85f) else palette.glassBorder
    val bgColor = if (isActive) palette.goldPrimary.copy(alpha = 0.12f) else palette.glassSurfaceElevated

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("profile_row_${profile.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatarBadge(
            name = profile.name,
            colorIndex = profile.avatarColorIndex,
            size = 44.dp,
            cornerRadius = 14.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = profile.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = OutfitFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.goldPrimary)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = strings.activeProfileBadge,
                            color = palette.onGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (profile.roleTag.isNotBlank() || profile.pinEnabled) {
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (profile.roleTag.isNotBlank()) {
                        Text(
                            text = profile.roleTag,
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (profile.pinEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = strings.pinProtectedBadge,
                                tint = palette.goldPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = strings.pinProtectedBadge,
                                color = palette.goldPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .size(40.dp)
                .testTag("profile_edit_${profile.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = strings.editProfileTitle,
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        if (canDelete) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("profile_delete_${profile.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = palette.expenseRed,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitcherBottomSheet(
    profiles: List<UserProfileEntity>,
    activeProfileId: Long,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSelectProfile: (UserProfileEntity) -> Unit,
    onAddProfile: () -> Unit,
    onEditProfile: (UserProfileEntity) -> Unit,
    onDeleteProfile: (UserProfileEntity) -> Unit
) {
    val palette = LocalTakaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = strings.profilesSectionTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = strings.profilesSectionDesc,
                    color = palette.textMuted,
                    fontSize = 12.5.sp
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(profiles, key = { it.id }) { profile ->
                    ProfileListRowItem(
                        profile = profile,
                        isActive = profile.id == activeProfileId,
                        canDelete = profiles.size > 1,
                        strings = strings,
                        onSelect = { onSelectProfile(profile) },
                        onEdit = { onEditProfile(profile) },
                        onDelete = { onDeleteProfile(profile) }
                    )
                }
            }

            Button(
                onClick = onAddProfile,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.goldPrimary,
                    contentColor = palette.onGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("switcher_add_profile_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.addProfileButton,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    fontFamily = OutfitFontFamily
                )
            }
        }
    }
}

@Composable
fun ProfileEditorDialog(
    existing: UserProfileEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (name: String, roleTag: String, colorIndex: Int, pin: String?) -> Unit
) {
    val palette = LocalTakaPalette.current
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var roleTag by remember(existing?.id) { mutableStateOf(existing?.roleTag ?: "") }
    var colorIndex by remember(existing?.id) { mutableIntStateOf(existing?.avatarColorIndex ?: 0) }
    var enablePin by remember(existing?.id) { mutableStateOf(false) }
    var pinInput by remember(existing?.id) { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val isCreating = existing == null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetBackground,
        title = {
            Text(
                text = if (isCreating) strings.addProfileButton else strings.editProfileTitle,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatarBadge(
                        name = name.ifBlank { "T" },
                        colorIndex = colorIndex,
                        size = 52.dp,
                        cornerRadius = 16.dp
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 24) name = it },
                        label = { Text(strings.profileNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.goldPrimary,
                            unfocusedBorderColor = palette.glassBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_editor_name_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.profileRoleLabel,
                        color = palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        strings.profileRolePresets.forEach { preset ->
                            val selected = roleTag.equals(preset, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) palette.goldPrimary else palette.glassSurface)
                                    .border(1.dp, if (selected) palette.goldPrimary else palette.glassBorder, RoundedCornerShape(10.dp))
                                    .clickable { roleTag = if (selected) "" else preset }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = preset,
                                    color = if (selected) palette.onGold else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = roleTag,
                        onValueChange = { if (it.length <= 20) roleTag = it },
                        placeholder = { Text(strings.profileRoleLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.goldPrimary,
                            unfocusedBorderColor = palette.glassBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_editor_role_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.profileColorLabel,
                        color = palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        (0..5).forEach { idx ->
                            val (colors, checkColor) = profileAvatarColors(idx, palette.goldButtonStart, palette.goldButtonEnd)
                            val isChosen = colorIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(colors))
                                    .border(
                                        width = if (isChosen) 2.5.dp else 1.dp,
                                        color = if (isChosen) Color.White else palette.glassBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { colorIndex = idx }
                                    .testTag("profile_color_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (isCreating) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.profilePinToggleLabel,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Switch(
                            checked = enablePin,
                            onCheckedChange = {
                                enablePin = it
                                pinError = false
                                if (!it) pinInput = ""
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onGold,
                                checkedTrackColor = palette.goldPrimary
                            ),
                            modifier = Modifier.testTag("profile_editor_pin_switch")
                        )
                    }
                    if (enablePin) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(4)
                                pinInput = digits
                                pinError = false
                            },
                            placeholder = { Text(strings.profilePinPlaceholder) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            isError = pinError,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.goldPrimary,
                                unfocusedBorderColor = palette.glassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_editor_pin_input")
                        )
                        if (pinError) {
                            Text(
                                text = strings.profilePinInvalidError,
                                color = palette.expenseRed,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) return@Button
                    if (isCreating && enablePin && pinInput.length != 4) {
                        pinError = true
                        return@Button
                    }
                    onConfirm(
                        trimmed,
                        roleTag.trim(),
                        colorIndex,
                        if (isCreating && enablePin) pinInput else null
                    )
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.goldPrimary,
                    contentColor = palette.onGold
                ),
                modifier = Modifier.testTag("profile_editor_save_btn")
            ) {
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun DeleteProfileConfirmDialog(
    profile: UserProfileEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val palette = LocalTakaPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetBackground,
        title = {
            Text(
                text = strings.deleteProfileTitle,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = strings.deleteProfileConfirm.replace("%s", profile.name),
                color = palette.textMuted,
                fontSize = 13.5.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.expenseRed,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_delete_profile_btn")
            ) {
                Text(strings.delete, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
