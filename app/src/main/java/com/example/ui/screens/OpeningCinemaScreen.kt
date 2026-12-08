package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.EffectsLevel
import com.example.localization.AppStrings
import com.example.ui.components.FloatingGoldenParticles
import com.example.ui.components.StylizedTakaBanknote
import com.example.ui.components.TakaBanknoteSpecs
import com.example.ui.components.TakaGoldCoin3D
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSovereign
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun OpeningCinemaScreen(
    strings: AppStrings,
    language: AppLanguage,
    quickSplashMode: Boolean = false,
    effectsLevel: EffectsLevel = EffectsLevel.FULL,
    onFinished: () -> Unit
) {
    if (quickSplashMode) {
        val alphaAnim = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            alphaAnim.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            delay(820)
            onFinished()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0B1735), Color(0xFF040814)),
                        radius = 1600f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (effectsLevel != EffectsLevel.OFF) {
                FloatingGoldenParticles(
                    modifier = Modifier.fillMaxSize(),
                    particleCount = if (effectsLevel == EffectsLevel.FULL) 16 else 6,
                    alphaScale = alphaAnim.value * 0.65f
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val s = 0.88f + 0.12f * alphaAnim.value
                    scaleX = s
                    scaleY = s
                    alpha = alphaAnim.value
                }
            ) {
                TakaGoldCoin3D(size = 82.dp, spin = effectsLevel != EffectsLevel.OFF)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "TAKA MOTION",
                    color = GoldBright,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = OutfitFontFamily,
                    letterSpacing = 5.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.tagline,
                    color = Color(0xFFD8CFAE),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = OutfitFontFamily
                )
            }
        }
        return
    }

    val masterTimeline = remember { Animatable(0f) }
    var progressValue by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current.density

    LaunchedEffect(Unit) {
        val job = launch {
            masterTimeline.animateTo(
                targetValue = 11.4f,
                animationSpec = tween(durationMillis = 11400, easing = LinearEasing)
            )
        }
        while (job.isActive) {
            progressValue = (masterTimeline.value / 11.4f).coerceIn(0f, 1f)
            delay(16)
        }
        progressValue = 1f
        delay(260)
        onFinished()
    }

    val t = masterTimeline.value
    val glowAlpha = (t / 1.4f).coerceIn(0f, 1f) * (if (t > 10.8f) (11.4f - t) / 0.6f else 1f)

    val takaAlpha = when {
        t < 0.65f -> 0f
        t < 1.35f -> (t - 0.65f) / 0.7f
        t < 2.25f -> 1f
        t < 2.7f -> (2.7f - t) / 0.45f
        else -> 0f
    }.coerceIn(0f, 1f)

    val ringPhase = ((t - 7.6f) / 2.15f).coerceIn(0f, 1f)
    val ringRotX = if (ringPhase <= 0.28f) (ringPhase / 0.28f) * 58f else if (ringPhase < 0.78f) 58f else 58f - ((ringPhase - 0.78f) / 0.22f) * 24f
    val ringRotZ = ringPhase * ringPhase * 860f
    val ringScale = if (ringPhase <= 0.78f) 1f + (ringPhase / 0.78f) * 0.14f else (1.14f * (1f - (ringPhase - 0.78f) / 0.22f)).coerceAtLeast(0.03f)
    val ringAlpha = if (ringPhase > 0.78f) (1f - (ringPhase - 0.78f) / 0.22f).coerceIn(0f, 1f) else 1f

    val logoPhase = ((t - 9.25f) / 0.9f).coerceIn(0f, 1f)
    val particleCount = when (effectsLevel) {
        EffectsLevel.FULL -> 28
        EffectsLevel.BALANCED -> 12
        EffectsLevel.OFF -> 0
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0B1735), Color(0xFF040814)),
                    radius = 1800f
                )
            )
    ) {
        val ringRadiusDp = min(88f, maxWidth.value * 0.24f)
        val cardWidthDp = min(224f, maxWidth.value * 0.58f)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.47f)
            val pulse = if (t in 9.3f..10.2f) 1.35f else 1f
            val r = size.minDimension * 0.56f * (0.25f + 0.75f * glowAlpha) * pulse
            if (glowAlpha > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x6BFFDC78).copy(alpha = 0.45f * glowAlpha),
                            GoldSovereign.copy(alpha = 0.14f * glowAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r
                    ),
                    center = center,
                    radius = r
                )
            }
        }

        if (particleCount > 0) {
            FloatingGoldenParticles(
                modifier = Modifier.fillMaxSize(),
                particleCount = particleCount,
                alphaScale = glowAlpha
            )
        }

        if (takaAlpha > 0.01f) {
            val scaleIn = FastOutSlowInEasing.transform(((t - 0.65f) / 0.9f).coerceIn(0f, 1f))
            val swayRotY = sin((t - 0.65f) * 3.1f) * 38f
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-24).dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        scaleX = 0.35f + 0.65f * scaleIn
                        scaleY = 0.35f + 0.65f * scaleIn
                        rotationX = -8f
                        rotationY = swayRotY
                        alpha = takaAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                for (layer in 0 until 14) {
                    val k = layer / 13f
                    val layerColor = Color(
                        red = (110 + k * 145).toInt() / 255f,
                        green = (70 + k * 160).toInt() / 255f,
                        blue = (8 + k * 120).toInt() / 255f
                    )
                    val zShift = (layer - 7) * 1.4f
                    Text(
                        text = "৳",
                        fontSize = 148.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NotoBengaliFontFamily,
                        color = layerColor,
                        modifier = Modifier.offset(x = (sin(swayRotY * PI / 180.0) * zShift).dp)
                    )
                }
            }
        }

        if (t >= 2.4f && t <= 9.8f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-24).dp)
                    .graphicsLayer {
                        cameraDistance = 18f * density
                        rotationX = ringRotX
                        rotationZ = ringRotZ
                        scaleX = ringScale
                        scaleY = ringScale
                        alpha = ringAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                TakaBanknoteSpecs.forEachIndexed { index, spec ->
                    val startSec = 2.45f + index * 0.85f
                    if (t >= startSec) {
                        val p = ((t - startSec) / 1.15f).coerceIn(0f, 1f)
                        val angle = (index / 6.0) * 2.0 * PI
                        val targetX = (ringRadiusDp * sin(angle)).toFloat()
                        val targetY = (-ringRadiusDp * cos(angle)).toFloat()

                        val dockT = ((p - 0.62f) / 0.38f).coerceIn(0f, 1f)
                        val easeDock = FastOutSlowInEasing.transform(dockT)
                        val curX = targetX * easeDock
                        val curY = targetY * easeDock + (if (p in 0.28f..0.62f) -16f * sin(((p - 0.28f) / 0.34f) * PI).toFloat() else 0f)
                        val curScale = (0.18f + 0.82f * (p / 0.27f).coerceIn(0f, 1f)) * (1f - 0.64f * easeDock)
                        val curRotY = if (p < 0.65f) (p / 0.65f) * 360f else 0f
                        val unfold = (p / 0.32f).coerceIn(0f, 1f)
                        val crease = (1f - (p / 0.45f).coerceIn(0f, 1f))

                        StylizedTakaBanknote(
                            style = spec,
                            language = language,
                            modifier = Modifier
                                .width(cardWidthDp.dp)
                                .offset {
                                    IntOffset(
                                        x = (curX * density).roundToInt(),
                                        y = (curY * density).roundToInt()
                                    )
                                }
                                .graphicsLayer {
                                    scaleX = curScale
                                    scaleY = curScale
                                },
                            rotationYDeg = curRotY,
                            unfoldProgress = unfold,
                            creaseAlpha = crease,
                            shimmerPhase = (t * 0.85f + index * 0.2f) % 1.6f,
                            elevation = 14.dp
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = logoPhase > 0.04f,
            enter = fadeIn(tween(450)),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-24).dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val s = 0.55f + 0.45f * FastOutSlowInEasing.transform(logoPhase)
                    scaleX = s
                    scaleY = s
                    alpha = logoPhase
                }
            ) {
                TakaGoldCoin3D(size = 96.dp, spin = effectsLevel != EffectsLevel.OFF)
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "TAKA MOTION",
                    color = GoldBright,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = OutfitFontFamily,
                    letterSpacing = 6.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.tagline,
                    color = Color(0xFFD8CFAE),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = OutfitFontFamily
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 14.dp, end = 16.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(99.dp))
                .clickable { onFinished() }
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = strings.skipAnimation,
                color = Color(0xFFE9E2C8),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
                .width(185.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.loadingVault.uppercase(),
                color = Color(0xFF9A9170),
                fontSize = 10.sp,
                letterSpacing = 1.6.sp,
                fontFamily = OutfitFontFamily
            )
            Spacer(Modifier.height(9.dp))
            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = GoldBright,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}
