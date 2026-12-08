package com.example.ui.motion

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.PowerManager
import android.view.Choreographer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.AppLanguage
import com.example.data.local.EffectsLevel
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.ui.MoneyMomentEvent
import com.example.ui.MoneyMomentKind
import com.example.ui.components.StylizedTakaBanknote
import com.example.ui.components.TakaGoldCoin3D
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.banknoteStyleFor
import com.example.ui.theme.LocalTakaPalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object TakaHaptics {
    fun success(haptic: HapticFeedback) = haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    fun warning(haptic: HapticFeedback) = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    fun delete(haptic: HapticFeedback) = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
}

@Composable
fun rememberBatterySaverActive(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        }.getOrDefault(false)
    }
}

fun isMotionAllowed(
    prefs: UserPreferences,
    batterySaver: Boolean,
    fpsDowngraded: Boolean = false
): Boolean = prefs.effectsLevel != EffectsLevel.OFF && !batterySaver && !fpsDowngraded

fun particleCountForEffects(
    prefs: UserPreferences,
    batterySaver: Boolean,
    fpsDowngraded: Boolean
): Int = when {
    prefs.effectsLevel == EffectsLevel.OFF || batterySaver -> 0
    fpsDowngraded || prefs.effectsLevel == EffectsLevel.BALANCED -> 8
    else -> 20
}

/**
 * Monitors UI frame timing via Choreographer. If sustained average frame duration drops below
 * ~45 FPS (> 22.2ms average) across a 3-second window while foregrounded, triggers auto-downgrade once.
 */
@Composable
fun RememberFpsPerformanceGuard(
    enabled: Boolean,
    onAutoDowngrade: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(enabled, isResumed) {
        if (!enabled || !isResumed) {
            return@DisposableEffect onDispose {}
        }
        val choreographer = runCatching { Choreographer.getInstance() }.getOrNull()
            ?: return@DisposableEffect onDispose {}

        var windowStartNs = 0L
        var lastFrameNs = 0L
        var frameCount = 0
        var totalDeltaNs = 0L
        var active = true

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!active) return
                if (lastFrameNs == 0L) {
                    lastFrameNs = frameTimeNanos
                    windowStartNs = frameTimeNanos
                } else {
                    val dt = frameTimeNanos - lastFrameNs
                    lastFrameNs = frameTimeNanos
                    // Ignore long idle pauses between frames (> 180ms)
                    if (dt in 1L..180_000_000L) {
                        totalDeltaNs += dt
                        frameCount++
                    }
                    if (frameTimeNanos - windowStartNs >= 3_000_000_000L) {
                        val avgMs = if (frameCount > 0) (totalDeltaNs / frameCount) / 1_000_000.0 else 16.0
                        if (frameCount >= 20 && avgMs > 22.2) {
                            active = false
                            onAutoDowngrade()
                            return
                        }
                        windowStartNs = frameTimeNanos
                        totalDeltaNs = 0L
                        frameCount = 0
                    }
                }
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)
        onDispose {
            active = false
            choreographer.removeFrameCallback(callback)
        }
    }
}

/**
 * Animated navy + subtle gold aurora background behind Home & Dashboard.
 */
@Composable
fun AnimatedAuroraBackground(
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalTakaPalette.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) isResumed = true
            else if (event == Lifecycle.Event.ON_PAUSE) isResumed = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val phase = if (motionAllowed && isResumed) {
        val inf = rememberInfiniteTransition(label = "aurora")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "aurora_phase"
        ).value
    } else {
        0.5f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val topX = w * (0.5f + 0.16f * sin(phase))
        val topY = -h * 0.04f + h * 0.04f * cos(phase)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.backgroundGlowTop, Color.Transparent),
                center = Offset(topX, topY),
                radius = size.maxDimension * 0.68f
            ),
            center = Offset(topX, topY),
            radius = size.maxDimension * 0.68f
        )

        val goldX = w * (0.85f + 0.12f * cos(phase * 0.8f))
        val goldY = h * (0.88f + 0.06f * sin(phase * 0.7f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.goldGlow, Color.Transparent),
                center = Offset(goldX, goldY),
                radius = size.maxDimension * 0.56f
            ),
            center = Offset(goldX, goldY),
            radius = size.maxDimension * 0.56f
        )
    }
}

/**
 * Reads device orientation via accelerometer cleanly (zero permissions needed)
 * and clamps tilt to +/- 6 degrees for the Hero Balance Card holographic tilt.
 */
@Composable
fun rememberGyroTilt(enabled: Boolean): State<Pair<Float, Float>> {
    val context = LocalContext.current
    val tiltState = remember { mutableStateOf(0f to 0f) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            tiltState.value = 0f to 0f
            return@DisposableEffect onDispose { }
        }
        val sm = runCatching { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }.getOrNull()
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || sensor == null) {
            return@DisposableEffect onDispose { }
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ax = event.values.getOrNull(0) ?: 0f
                val ay = event.values.getOrNull(1) ?: 0f
                val pitch = ((ay - 4.5f) * 0.8f).coerceIn(-6f, 6f)
                val roll = (-ax * 0.8f).coerceIn(-6f, 6f)
                tiltState.value = pitch to roll
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching { sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI) }
        onDispose { runCatching { sm.unregisterListener(listener) } }
    }
    return tiltState
}

@Composable
fun MoneyMomentOverlay(
    event: MoneyMomentEvent?,
    motionAllowed: Boolean,
    language: AppLanguage,
    onFinished: () -> Unit
) {
    if (event == null || !motionAllowed) {
        LaunchedEffect(event?.id) { if (event != null) onFinished() }
        return
    }

    val anim = remember(event.id) { Animatable(0f) }
    LaunchedEffect(event.id) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(1350, easing = FastOutSlowInEasing))
        onFinished()
    }

    val p = anim.value
    val density = LocalDensity.current.density

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (event.kind == MoneyMomentKind.INCOME_COINS) {
            for (i in 0..4) {
                val xOff = ((i - 2) * 44f)
                val yOff = 180f - p * (360f + i * 35f)
                val alpha = (1f - p * 0.95f).coerceIn(0f, 1f)
                TakaGoldCoin3D(
                    size = 34.dp,
                    spin = true,
                    modifier = Modifier.graphicsLayer {
                        translationX = xOff * density
                        translationY = yOff * density
                        this.alpha = alpha
                    }
                )
            }
        } else {
            val style = banknoteStyleFor(event.denomination)
            for (i in 0..2) {
                val xOff = ((i - 1) * 58f) + p * ((i - 1) * 30f)
                val yOff = 120f - p * (320f + i * 25f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                StylizedTakaBanknote(
                    style = style,
                    language = language,
                    compact = true,
                    modifier = Modifier
                        .width(86.dp)
                        .graphicsLayer {
                            translationX = xOff * density
                            translationY = yOff * density
                            rotationZ = -18f + i * 18f + p * 22f
                            this.alpha = alpha
                        },
                    elevation = 8.dp
                )
            }
        }
    }
}

@Composable
fun CircularThemeRevealOverlay(
    triggerKey: Int,
    color: Color,
    motionAllowed: Boolean,
    onFinished: () -> Unit
) {
    if (triggerKey <= 0 || !motionAllowed) return
    val anim = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        onFinished()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = anim.value
        val maxR = size.maxDimension * 1.15f
        val alpha = (0.38f * (1f - p)).coerceIn(0f, 1f)
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = maxR * p,
            center = Offset(size.width * 0.85f, size.height * 0.1f)
        )
    }
}

@Composable
fun ShimmerSkeletonDashboard(modifier: Modifier = Modifier) {
    val palette = LocalTakaPalette.current
    val inf = rememberInfiniteTransition(label = "shimmer")
    val alpha by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(palette.glassSurface.copy(alpha = alpha))
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.glassSurface.copy(alpha = alpha))
                )
            }
        }
        repeat(4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.glassSurface.copy(alpha = alpha))
            )
        }
    }
}

@Composable
fun SwipeableTransactionRow(
    transaction: TransactionEntity,
    index: Int,
    language: AppLanguage,
    editLabel: String,
    deleteLabel: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalTakaPalette.current
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var showContextMenu by remember { mutableStateOf(false) }

    val entryProgress = remember(transaction.id) { Animatable(0f) }
    LaunchedEffect(transaction.id) {
        kotlinx.coroutines.delay((index.coerceAtMost(8) * 30L))
        entryProgress.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entryProgress.value
                translationY = (1f - entryProgress.value) * 18f
            }
    ) {
        if (kotlin.math.abs(offsetX.value) > 4f) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        when {
                            offsetX.value > 20f -> palette.goldPrimary.copy(alpha = 0.24f)
                            offsetX.value < -20f -> palette.expenseRed.copy(alpha = 0.25f)
                            else -> Color.Transparent
                        }
                    )
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (offsetX.value > 4f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Edit, contentDescription = editLabel, tint = palette.goldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(editLabel, color = palette.goldPrimary)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (offsetX.value < -4f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(deleteLabel, color = palette.expenseRed)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = deleteLabel, tint = palette.expenseRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offsetX.snapTo((offsetX.value + delta).coerceIn(-210f, 210f))
                        }
                    },
                    onDragStopped = {
                        scope.launch {
                            when {
                                offsetX.value <= -130f -> {
                                    offsetX.animateTo(0f, tween(180))
                                    onDelete()
                                }
                                offsetX.value >= 130f -> {
                                    offsetX.animateTo(0f, tween(180))
                                    onEdit()
                                }
                                else -> offsetX.animateTo(0f, tween(220))
                            }
                        }
                    }
                )
                .pointerInput(transaction.id) {
                    detectTapGestures(
                        onLongPress = { showContextMenu = true },
                        onTap = { onEdit() }
                    )
                }
        ) {
            TransactionRowItem(
                transaction = transaction,
                language = language,
                onClick = onEdit
            )

            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text(editLabel) },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                    onClick = {
                        showContextMenu = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text(deleteLabel, color = palette.expenseRed) },
                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.expenseRed) },
                    onClick = {
                        showContextMenu = false
                        onDelete()
                    }
                )
            }
        }
    }
}
