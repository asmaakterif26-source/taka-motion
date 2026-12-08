package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.toBengaliDigits
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.min

/**
 * Reference-matched Note Picker:
 * - Tap miniature ৳10, ৳20, ৳50, ৳100, ৳500, ৳1000 chips to stack them up.
 * - Each tap plays a 3D flying note swoop across the stage before landing in the stack.
 * - Shows stacked piles with ×count gold badge and − decrement button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotePickerPanel(
    language: AppLanguage,
    strings: AppStrings,
    externalAmountResetKey: Int,
    onAmountUpdated: (Double, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    val counts = remember { mutableStateMapOf<Int, Int>() }
    var flyingDenom by remember { mutableStateOf<Int?>(null) }
    var flyTrigger by remember { mutableIntStateOf(0) }
    var lastAddedDenom by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(externalAmountResetKey) {
        if (externalAmountResetKey > 0) {
            counts.clear()
        }
    }

    fun emitTotal() {
        val total = TakaBanknoteSpecs.sumOf { spec ->
            spec.denomination * (counts[spec.denomination] ?: 0)
        }.toDouble()
        onAmountUpdated(total, lastAddedDenom)
    }

    val flyAnim = remember { Animatable(0f) }
    LaunchedEffect(flyTrigger) {
        if (flyTrigger > 0 && flyingDenom != null) {
            flyAnim.snapTo(0f)
            flyAnim.animateTo(1f, animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing))
            flyingDenom = null
        }
    }

    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, shape)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.pickNotes,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = strings.clear,
                color = palette.goldPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        counts.clear()
                        lastAddedDenom = null
                        emitTotal()
                    }
                    .testTag("clear_note_stack_button")
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(Modifier.height(6.dp))

        // Stage with stacked note piles + 3D flying note overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            val activeSpecs = TakaBanknoteSpecs.filter { (counts[it.denomination] ?: 0) > 0 }
            if (activeSpecs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.tapNoteHint,
                        color = palette.textMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeSpecs.forEach { spec ->
                        val c = counts[spec.denomination] ?: 0
                        val visibleLayers = min(c, 6)
                        val countStr = if (language == AppLanguage.BENGALI) toBengaliDigits(c.toString()) else c.toString()

                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height((52 + (visibleLayers - 1) * 6).dp)
                        ) {
                            for (i in 0 until visibleLayers) {
                                StylizedTakaBanknote(
                                    style = spec,
                                    language = language,
                                    compact = true,
                                    modifier = Modifier
                                        .width(78.dp)
                                        .align(Alignment.BottomCenter)
                                        .offset(x = (i * 1).dp, y = (-(i * 6)).dp)
                                        .rotate((i - 2) * 1.4f),
                                    elevation = 4.dp
                                )
                            }

                            // Gold count pill (top-right)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.goldPrimary)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "×$countStr",
                                    color = palette.onGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OutfitFontFamily
                                )
                            }

                            // Minus decrement button (top-left)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(palette.sheetBackground)
                                    .border(1.dp, palette.glassBorder, CircleShape)
                                    .clickable {
                                        val next = (counts[spec.denomination] ?: 0) - 1
                                        if (next <= 0) counts.remove(spec.denomination) else counts[spec.denomination] = next
                                        emitTotal()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "−",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 3D Flying Note Animation on tap
            flyingDenom?.let { denom ->
                val p = flyAnim.value
                val density = LocalDensity.current.density
                val rotY = if (p < 0.4f) -85f + (p / 0.4f) * 85f else if (p < 0.68f) 0f else ((p - 0.68f) / 0.32f) * 18f
                val rotX = if (p < 0.4f) 40f * (1f - p / 0.4f) else 0f
                val sc = if (p < 0.4f) 0.4f + (p / 0.4f) * 0.6f else if (p < 0.68f) 1f else 1f - ((p - 0.68f) / 0.32f) * 0.5f
                val offsetY = if (p > 0.68f) ((p - 0.68f) / 0.32f) * 32f else 0f
                val alpha = if (p < 0.15f) p / 0.15f else if (p > 0.72f) (1f - p) / 0.28f else 1f

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            cameraDistance = 14f * density
                            rotationY = rotY
                            rotationX = rotX
                            scaleX = sc
                            scaleY = sc
                            translationY = offsetY * density
                            this.alpha = alpha.coerceIn(0f, 1f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    StylizedTakaBanknote(
                        style = banknoteStyleFor(denom),
                        language = language,
                        modifier = Modifier.width(176.dp),
                        elevation = 16.dp
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Horizontal Scrollable Miniature Banknote Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TakaBanknoteSpecs.forEach { spec ->
                Box(
                    modifier = Modifier
                        .clickable {
                            counts[spec.denomination] = (counts[spec.denomination] ?: 0) + 1
                            lastAddedDenom = spec.denomination
                            flyingDenom = spec.denomination
                            flyTrigger++
                            emitTotal()
                        }
                        .testTag("note_chip_${spec.denomination}")
                        .padding(vertical = 2.dp)
                ) {
                    StylizedTakaBanknote(
                        style = spec,
                        language = language,
                        compact = true,
                        modifier = Modifier.width(74.dp),
                        elevation = 4.dp
                    )
                }
            }
        }
    }
}
