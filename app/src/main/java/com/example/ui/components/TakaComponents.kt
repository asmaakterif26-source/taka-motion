package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.localization.formatTaka
import com.example.localization.formatTimestamp
import com.example.ui.theme.LocalTakaPalette
import com.example.ui.theme.OutfitFontFamily

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    goldGlowBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTakaPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (goldGlowBorder) {
        Brush.linearGradient(
            colors = listOf(palette.goldGlow.copy(alpha = 0.25f), palette.glassSurface)
        )
    } else {
        Brush.linearGradient(colors = listOf(palette.glassSurface, palette.glassSurface))
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, palette.glassBorder, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content
    )
}

@Composable
fun ScreenHelpHeaderButton(
    contentDescription: String,
    modifier: Modifier = Modifier,
    testTag: String = "screen_help_button",
    onClick: () -> Unit
) {
    val palette = LocalTakaPalette.current
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.glassSurface)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = contentDescription,
                tint = palette.goldPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun AnimatedTakaCounter(
    targetAmount: Double,
    language: AppLanguage,
    fontSizeSp: Int = 34,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val animated by animateFloatAsState(
        targetValue = targetAmount.toFloat(),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "taka_counter"
    )
    Text(
        text = formatTaka(animated.toDouble(), language),
        color = color,
        style = TextStyle(
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun HeroTakaScene(
    language: AppLanguage,
    modifier: Modifier = Modifier,
    motionAllowed: Boolean = true
) {
    val bob1: Float
    val bob2: Float
    if (motionAllowed) {
        val infiniteTransition = rememberInfiniteTransition(label = "hero_scene")
        bob1 = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = -7f,
            animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bob1"
        ).value
        bob2 = infiniteTransition.animateFloat(
            initialValue = -5f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bob2"
        ).value
    } else {
        bob1 = -3f
        bob2 = -1f
    }

    Box(
        modifier = modifier
            .padding(start = 6.dp)
            .size(width = 112.dp, height = 108.dp),
        contentAlignment = Alignment.Center
    ) {
        StylizedTakaBanknote(
            style = banknoteStyleFor(500),
            language = language,
            compact = true,
            modifier = Modifier
                .width(72.dp)
                .offset(x = (-6).dp, y = (-26 + bob1).dp)
                .rotate(-14f),
            elevation = 8.dp
        )
        StylizedTakaBanknote(
            style = banknoteStyleFor(100),
            language = language,
            compact = true,
            modifier = Modifier
                .width(72.dp)
                .offset(x = 4.dp, y = (26 + bob2).dp)
                .rotate(10f),
            elevation = 8.dp
        )
        TakaGoldCoin3D(size = 66.dp, spin = motionAllowed)
    }
}

@Composable
fun TakaActionTile(
    label: String,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalTakaPalette.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, shape)
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.goldGlow, palette.glassSurface)
                    )
                )
                .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.goldPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalTakaPalette.current
    val isPositive = transaction.type == TransactionType.INCOME ||
        transaction.type == TransactionType.ADD_MONEY ||
        transaction.type == TransactionType.TRANSFER_IN
    val isSavings = transaction.category.equals("Savings", ignoreCase = true)

    val amountColor = when {
        isSavings -> palette.goldPrimary
        isPositive -> palette.incomeGreen
        else -> palette.expenseRed
    }

    val badgeColor = categoryColor(transaction.category)
    val icon = categoryIcon(transaction.category, transaction.type)

    val subtitle = buildString {
        if (transaction.note.isNotBlank() && !isSavings) {
            append(transaction.category)
            append(" · ")
        }
        append(formatTimestamp(transaction.timestampMillis, language))
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = transaction.category,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = (if (isPositive) "+" else "−") + formatTaka(transaction.amount, language),
                color = amountColor,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OutfitFontFamily,
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

fun categoryColor(category: String): Color = when (category.lowercase()) {
    "salary", "cash", "savings" -> Color(0xFF1FA87A)
    "freelance", "bank", "transport" -> Color(0xFF2F8FD0)
    "gift" -> Color(0xFFD0558A)
    "mobile", "mobile banking", "shopping" -> Color(0xFF8A5FD0)
    "food", "groceries" -> Color(0xFFE07A3A)
    "bills", "loan emi", "tax & vat" -> Color(0xFFC79A1C)
    "health" -> Color(0xFFD84A68)
    "education" -> Color(0xFF4A6FD0)
    "entertainment", "fun" -> Color(0xFFC9479F)
    "business" -> Color(0xFF1E9B8C)
    "transfer" -> Color(0xFFB8861C)
    else -> Color(0xFF6B7FA8)
}

fun categoryIcon(category: String, type: TransactionType): ImageVector {
    return when (type) {
        TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN -> Icons.Rounded.SwapHoriz
        else -> when (category.lowercase()) {
            "salary", "business" -> Icons.Rounded.Work
            "freelance" -> Icons.Rounded.LaptopMac
            "gift" -> Icons.Rounded.Redeem
            "cash", "add money" -> Icons.Rounded.Payments
            "bank", "bank card", "loan emi" -> Icons.Rounded.AccountBalance
            "mobile", "mobile banking", "mobile wallet" -> Icons.Rounded.PhoneAndroid
            "food", "groceries" -> Icons.Rounded.Restaurant
            "transport" -> Icons.Rounded.DirectionsBus
            "shopping" -> Icons.Rounded.ShoppingBag
            "bills", "tax & vat" -> Icons.Rounded.Bolt
            "health" -> Icons.Rounded.Favorite
            "education" -> Icons.Rounded.MenuBook
            "entertainment", "fun" -> Icons.Rounded.Movie
            "savings" -> Icons.Rounded.Savings
            "transfer" -> Icons.Rounded.SwapHoriz
            else -> Icons.Rounded.MoreHoriz
        }
    }
}

fun savingsIcon(key: String): ImageVector = when (key) {
    "emergency" -> Icons.Rounded.Savings
    else -> Icons.Rounded.AccountBalanceWallet
}
