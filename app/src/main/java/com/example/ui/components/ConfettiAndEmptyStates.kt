package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSovereign
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen Gold Confetti & Particle Burst played when a savings goal hits 100%.
 */
@Composable
fun GoldConfettiOverlay(
    triggerKey: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 2200, easing = FastOutSlowInEasing))
        onFinished()
    }

    val colors = remember {
        listOf(
            GoldBright,
            GoldSovereign,
            Color(0xFF41D6A0),
            Color(0xFFFFF3C4),
            Color(0xFF5EC3FF)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val cx = size.width * 0.5f
        val cy = size.height * 0.38f
        val count = 54

        for (i in 0 until count) {
            val angle = (i * 137.5) * (PI / 180.0)
            val speed = 260f + (i % 7) * 85f
            val vx = cos(angle).toFloat() * speed
            val vy = sin(angle).toFloat() * speed - 220f
            val gravity = 640f

            val x = cx + vx * p
            val y = cy + vy * p + 0.5f * gravity * p * p
            val alpha = (1f - p * p).coerceIn(0f, 1f)
            val c = colors[i % colors.size].copy(alpha = alpha)

            if (i % 3 == 0) {
                drawCircle(color = c, radius = 6f + (i % 4) * 2f, center = Offset(x, y))
            } else {
                rotate(degrees = p * 540f + i * 25f, pivot = Offset(x, y)) {
                    drawRect(
                        color = c,
                        topLeft = Offset(x - 7f, y - 4f),
                        size = Size(14f, 8f)
                    )
                }
            }
        }
    }
}

/**
 * Friendly animated money empty state with gently bobbing 3D gold coin.
 */
@Composable
fun AnimatedMoneyEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    val inf = rememberInfiniteTransition(label = "empty_bob")
    val bob by inf.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "empty_y"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TakaGoldCoin3D(
            size = 48.dp,
            spin = true,
            modifier = Modifier.offset(y = bob.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = OutfitFontFamily,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = palette.textMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
