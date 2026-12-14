package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.toBengaliDigits
import com.example.ui.components.FloatingGoldenParticles
import com.example.ui.components.TakaGoldCoin3D
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@Composable
fun PinLockScreen(
    title: String,
    errorMessage: String?,
    language: AppLanguage = AppLanguage.ENGLISH,
    lockoutRemainingSeconds: Int = 0,
    lockoutMessageTemplate: String = "Too many attempts. Try again in %ds.",
    cancelLabel: String = "Cancel",
    showCancel: Boolean = false,
    onCancel: () -> Unit = {},
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onPinComplete: (String) -> Unit
) {
    val palette = LocalTakaPalette.current
    var enteredPin by remember { mutableStateOf("") }
    var liveLockoutSec by remember(lockoutRemainingSeconds) { mutableIntStateOf(lockoutRemainingSeconds) }

    LaunchedEffect(lockoutRemainingSeconds) {
        liveLockoutSec = lockoutRemainingSeconds
        while (liveLockoutSec > 0) {
            delay(1000L)
            liveLockoutSec = (liveLockoutSec - 1).coerceAtLeast(0)
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            enteredPin = ""
        }
    }

    val isLockedOut = liveLockoutSec > 0
    val displayError = if (isLockedOut) {
        val secStr = if (language == AppLanguage.BENGALI) toBengaliDigits(liveLockoutSec.toString()) else liveLockoutSec.toString()
        lockoutMessageTemplate.replace("%d", secStr)
    } else {
        errorMessage ?: ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(palette.backgroundGlowTop, palette.backgroundStart),
                    radius = 1600f
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FloatingGoldenParticles(modifier = Modifier.fillMaxSize(), particleCount = 12, alphaScale = 0.4f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TakaGoldCoin3D(size = 56.dp, spin = true)
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OutfitFontFamily,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = displayError,
                color = palette.expenseRed,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("pin_error_text")
            )
            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(if (filled) palette.goldPrimary else Color.Transparent)
                            .border(2.dp, palette.goldPrimary, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(if (isLockedOut) 0.45f else 1f)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "DEL")
                )

                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(72.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(palette.glassSurface)
                                        .border(1.dp, palette.glassBorder, CircleShape)
                                        .clickable(enabled = !isLockedOut) {
                                            if (key == "DEL") {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            } else if (enteredPin.length < 4) {
                                                val updated = enteredPin + key
                                                enteredPin = updated
                                                if (updated.length == 4) {
                                                    onPinComplete(updated)
                                                    enteredPin = ""
                                                }
                                            }
                                        }
                                        .testTag("pin_key_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = palette.goldPrimary
                                        )
                                    } else {
                                        val label = if (language == AppLanguage.BENGALI) toBengaliDigits(key) else key
                                        Text(
                                            text = label,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = OutfitFontFamily
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCancel) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = onCancel) {
                        Text(cancelLabel, color = palette.goldPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (!secondaryActionLabel.isNullOrBlank() && onSecondaryAction != null) {
                    Spacer(Modifier.height(2.dp))
                    TextButton(
                        onClick = onSecondaryAction,
                        modifier = Modifier.testTag("pin_switch_profile_btn")
                    ) {
                        Text(secondaryActionLabel, color = palette.goldPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
