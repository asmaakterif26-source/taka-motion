package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.toBengaliDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.sin

data class BanknoteStyle(
    val denomination: Int,
    val primaryColor: Color,
    val highlightColor: Color,
    val darkColor: Color
)

// Exact 6 banknote color palettes from the Taka Motion reference
val TakaBanknoteSpecs = listOf(
    BanknoteStyle(10, Color(0xFF2F9E6B), Color(0xFF9BE0B4), Color(0xFF17583D)),
    BanknoteStyle(20, Color(0xFFE08A2E), Color(0xFFFFD29A), Color(0xFF8A4A0E)),
    BanknoteStyle(50, Color(0xFFC4476F), Color(0xFFFFB8CF), Color(0xFF6E1F3A)),
    BanknoteStyle(100, Color(0xFF4A63D8), Color(0xFFB9C6FF), Color(0xFF1F2D80)),
    BanknoteStyle(500, Color(0xFF1D9AA8), Color(0xFFA3EEF5), Color(0xFF0A4F59)),
    BanknoteStyle(1000, Color(0xFF8F6A2A), Color(0xFFF0D49A), Color(0xFF4A3010))
)

fun banknoteStyleFor(denomination: Int): BanknoteStyle =
    TakaBanknoteSpecs.firstOrNull { it.denomination == denomination } ?: TakaBanknoteSpecs.last()

/**
 * Illustrative currency-inspired banknote matching the HTML `.note` design:
 * guilloche circles & diagonal lines, inset frame, top-left & bottom-right numerals,
 * golden medallion with ৳ on the right, "TAKA MOTION · DEMO" caption, crease & sheen.
 */
@Composable
fun StylizedTakaBanknote(
    style: BanknoteStyle,
    modifier: Modifier = Modifier,
    language: AppLanguage = AppLanguage.ENGLISH,
    rotationXDeg: Float = 0f,
    rotationYDeg: Float = 0f,
    rotationZDeg: Float = 0f,
    unfoldProgress: Float = 1f,
    creaseAlpha: Float = 0f,
    shimmerPhase: Float = 0.4f,
    elevation: Dp = 10.dp,
    compact: Boolean = false
) {
    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(if (compact) 7.dp else 11.dp)
    val denomText = if (language == AppLanguage.BENGALI) {
        toBengaliDigits(style.denomination.toString())
    } else {
        style.denomination.toString()
    }

    Box(
        modifier = modifier
            .aspectRatio(2.15f)
            .graphicsLayer {
                cameraDistance = 16f * density
                rotationX = rotationXDeg + (1f - unfoldProgress) * 52f
                rotationY = rotationYDeg
                rotationZ = rotationZDeg
                scaleX = 0.25f + 0.75f * unfoldProgress
                scaleY = 0.25f + 0.75f * unfoldProgress
                alpha = unfoldProgress.coerceIn(0f, 1f)
            }
            .shadow(elevation = elevation, shape = shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(style.darkColor, style.primaryColor, style.highlightColor)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.42f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Radial glow near right medallion
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.highlightColor.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.50f),
                    radius = w * 0.45f
                ),
                center = Offset(w * 0.78f, h * 0.50f),
                radius = w * 0.45f
            )

            // Guilloche concentric arcs on left
            val gCenter = Offset(w * 0.24f, h * 0.55f)
            val rings = if (compact) 5 else 9
            for (r in 1..rings) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.13f),
                    radius = w * 0.08f * r,
                    center = gCenter,
                    style = Stroke(width = 1f)
                )
            }

            // Diagonal guilloche lines
            val diagCount = if (compact) 6 else 10
            for (i in 0..diagCount) {
                val x0 = -h + i * (w / diagCount)
                drawLine(
                    color = Color.White.copy(alpha = 0.07f),
                    start = Offset(x0, h),
                    end = Offset(x0 + h * 1.3f, 0f),
                    strokeWidth = 1f
                )
            }

            // Inner frame
            val pad = h * 0.07f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.48f),
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(h * 0.06f, h * 0.06f),
                style = Stroke(width = if (compact) 1f else 1.4f)
            )

            // Center fold crease (shown during opening unfold)
            if (creaseAlpha > 0.01f) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.35f * creaseAlpha),
                    topLeft = Offset(w * 0.49f, 0f),
                    size = Size(w * 0.02f, h)
                )
            }

            // Diagonal sheen sweep
            val sx = ((shimmerPhase % 1.6f) - 0.3f) * w
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent),
                    start = Offset(sx - w * 0.18f, 0f),
                    end = Offset(sx + w * 0.18f, h)
                ),
                size = size
            )
        }

        // Top-left denomination numeral
        Text(
            text = denomText,
            color = Color.White,
            fontSize = if (compact) 11.sp else 20.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = OutfitFontFamily,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = if (compact) 6.dp else 12.dp, top = if (compact) 3.dp else 7.dp)
        )

        // Bottom-left caption
        if (!compact) {
            Text(
                text = "TAKA MOTION",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = OutfitFontFamily,
                letterSpacing = 1.4.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 8.dp)
            )
        }

        // Right-side golden medallion with ৳
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = if (compact) 7.dp else 16.dp)
                .size(if (compact) 18.dp else 38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF3C4), Color(0xFFE2A93A), Color(0xFF8A5A10))
                    )
                )
                .border(
                    width = if (compact) 1.dp else 2.dp,
                    color = Color.White.copy(alpha = 0.45f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "৳",
                color = Color(0xFF6B4306),
                fontSize = if (compact) 10.sp else 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = NotoBengaliFontFamily
            )
        }

        // Bottom-right denomination numeral (full banknotes only; compact cards use top-left + medallion cleanly)
        if (!compact) {
            Text(
                text = denomText,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = OutfitFontFamily,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 6.dp)
            )
        }
    }
}

/**
 * 3D Spinning Layered Gold Taka Coin matching `.coin` in the reference HTML.
 */
@Composable
fun TakaGoldCoin3D(
    size: Dp = 72.dp,
    spin: Boolean = true,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val infiniteTransition = rememberInfiniteTransition(label = "coin_spin")
    val rotY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (spin) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "coin_rot_y"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                cameraDistance = 12f * density
                rotationY = rotY
            },
        contentAlignment = Alignment.Center
    ) {
        // Simulated 3D thickness rim behind the coin face
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = (sin(rotY * PI / 180.0) * -4f).dp)
                .clip(CircleShape)
                .background(Color(0xFF9C6A14))
        )

        // Coin face with metallic gold sweep & double rim
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFFFE9A8),
                            Color(0xFFD79A22),
                            Color(0xFFFFF0BF),
                            Color(0xFFA8700F),
                            Color(0xFFFFE9A8)
                        )
                    )
                )
                .border((size.value * 0.06f).dp, Color(0xFFC98D1C), CircleShape)
                .padding((size.value * 0.07f).dp)
                .border(1.5.dp, Color(0xFFFFF0B4).copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "৳",
                color = Color(0xFF7A4C08),
                fontSize = (size.value * 0.50f).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = NotoBengaliFontFamily
            )
        }
    }
}

@Composable
fun FloatingGoldenParticles(
    modifier: Modifier = Modifier,
    particleCount: Int = 24,
    alphaScale: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until particleCount) {
            val seedX = ((i * 73 + 19) % 100) / 100f
            val seedY = ((i * 41 + 37) % 100) / 100f
            val speed = 0.45f + (i % 4) * 0.22f
            val px = ((seedX + sin((drift * 2 * PI + i).toDouble()).toFloat() * 0.025f) * w)
            val py = (((seedY - drift * speed + 2f) % 1f) * h)
            val radius = (2.0f + (i % 4) * 1.3f)
            val twinkle = 0.2f + 0.55f * ((sin((drift * 6 * PI + i * 1.3).toDouble()) + 1.0) / 2.0).toFloat()

            drawCircle(
                color = GoldBright.copy(alpha = twinkle * alphaScale),
                radius = radius * 2.1f,
                center = Offset(px, py)
            )
        }
    }
}
