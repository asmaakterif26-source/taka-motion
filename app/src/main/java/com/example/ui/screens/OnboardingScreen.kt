package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.ThemeMode
import com.example.localization.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.StylizedTakaBanknote
import com.example.ui.components.TakaGoldCoin3D
import com.example.ui.components.banknoteStyleFor
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

@Composable
fun OnboardingScreen(
    strings: AppStrings,
    currentLanguage: AppLanguage,
    currentTheme: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onRequestSetupPin: () -> Unit,
    onFinish: () -> Unit
) {
    val palette = LocalTakaPalette.current
    var step by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundGlowTop, palette.backgroundStart))
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onFinish, modifier = Modifier.testTag("onboard_skip")) {
                    Text(strings.skipForNow, color = palette.textMuted, fontWeight = FontWeight.SemiBold)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                AnimatedContent(targetState = step, label = "onboard_step") { cur ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 28.dp,
                        goldGlowBorder = true
                    ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (cur) {
                            0 -> {
                                TakaGoldCoin3D(size = 84.dp, spin = true)
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(100, 500, 1000).forEach { denom ->
                                        StylizedTakaBanknote(
                                            style = banknoteStyleFor(denom),
                                            language = currentLanguage,
                                            compact = true,
                                            modifier = Modifier.width(74.dp),
                                            elevation = 6.dp
                                        )
                                    }
                                }
                                Spacer(Modifier.height(20.dp))
                                Text(strings.onboardTitle1, color = palette.goldPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(10.dp))
                                Text(strings.onboardDesc1, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                            }

                            1 -> {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(56.dp))
                                Spacer(Modifier.height(16.dp))
                                Text(strings.onboardTitle2, color = palette.goldPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(strings.onboardDesc2, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(18.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(AppLanguage.ENGLISH to "English", AppLanguage.BENGALI to "বাংলা").forEach { (l, lbl) ->
                                        val sel = currentLanguage == l
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (sel) palette.goldPrimary else palette.glassSurfaceElevated)
                                                .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                                                .clickable { onSelectLanguage(l) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) { Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        ThemeMode.AUTO to strings.themeAuto,
                                        ThemeMode.DARK to strings.themeDark,
                                        ThemeMode.LIGHT to strings.themeLight
                                    ).forEach { (t, lbl) ->
                                        val sel = currentTheme == t
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (sel) palette.goldPrimary else palette.glassSurfaceElevated)
                                                .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                                                .clickable { onSelectTheme(t) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) { Text(lbl, color = if (sel) palette.onGold else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                    }
                                }
                            }

                            else -> {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.goldPrimary, modifier = Modifier.size(56.dp))
                                Spacer(Modifier.height(16.dp))
                                Text(strings.onboardTitle3, color = palette.goldPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(strings.onboardDesc3, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(18.dp))
                                OutlinedButton(
                                    onClick = onRequestSetupPin,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("onboard_setup_pin")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.setupPinNow, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .size(width = if (step == i) 24.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(if (step == i) palette.goldPrimary else palette.glassBorder)
                        )
                    }
                }

                Button(
                    onClick = { if (step < 2) step++ else onFinish() },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.goldPrimary, contentColor = palette.onGold),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboard_next")
                ) {
                    Text(
                        text = if (step < 2) strings.nextButton else strings.getStartedButton,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
