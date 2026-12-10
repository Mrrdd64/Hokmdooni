package ir.hokmdooni.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hokmdooni.core.game.HokmHandType
import kotlinx.coroutines.delay

internal enum class CelebrationKind { NONE, HAND, KOT, HAKEM_KOT, MATCH }

@Composable
internal fun HandTypeSelector(selected: HokmHandType, onSelect: (HokmHandType) -> Unit) {
    val options = listOf(
        Triple(HokmHandType.SINGLE, "تک", "star"),
        Triple(HokmHandType.KOT, "کُت", "trophy"),
        Triple(HokmHandType.HAKEM_KOT, "حاکم‌کُت", "crown")
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        options.forEach { (type, title, icon) ->
            val active = selected == type
            val scale by animateFloatAsState(
                targetValue = if (active) 1.035f else 1f,
                animationSpec = spring(dampingRatio = .62f, stiffness = 420f),
                label = "hand-type-scale"
            )
            val colors = when (type) {
                HokmHandType.SINGLE -> listOf(Color(0xFF42B9E8), Color(0xFF2479B9))
                HokmHandType.KOT -> listOf(Color(0xFFFFC45C), Color(0xFFDA7927))
                HokmHandType.HAKEM_KOT -> listOf(Color(0xFFB18AF4), Color(0xFF6544B5))
            }
            val accent = colors.first()
            Column(
                Modifier.weight(1f).height(132.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .shadow(if (active) 13.dp else 3.dp, RoundedCornerShape(21.dp))
                    .clip(RoundedCornerShape(21.dp))
                    .background(Brush.verticalGradient(colors))
                    .then(
                        if (active) Modifier.border(2.dp, Color.White.copy(alpha = .95f), RoundedCornerShape(21.dp))
                        else Modifier.border(1.dp, Color.White.copy(alpha = .28f), RoundedCornerShape(21.dp))
                    )
                    .clickable { onSelect(type) }
                    .padding(horizontal = 5.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(Modifier.size(42.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = if (active) .25f else .15f)),
                    contentAlignment = Alignment.Center) {
                    IconArtwork(icon, tint = Color.White, size = 25.dp)
                }
                Text(title, color = Color.White, fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text("${type.points} امتیاز", color = Color.White.copy(alpha = .94f),
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                if (active) {
                    Surface(color = Color.White, shape = CircleShape) {
                        Text("انتخاب شد", Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            color = accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                    }
                } else {
                    Text("انتخاب", color = Color.White.copy(alpha = .78f),
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
internal fun WinnerTeamButton(name: String, accent: Color, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(62.dp)
            .shadow(if (enabled) 6.dp else 0.dp, RoundedCornerShape(19.dp))
            .clip(RoundedCornerShape(19.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) .42f else .12f))
    ) {
        Row(
            Modifier.background(
                Brush.horizontalGradient(
                    listOf(
                        accent.copy(alpha = if (enabled) 1f else .45f),
                        accent.copy(red = (accent.red * .72f).coerceIn(0f, 1f),
                            green = (accent.green * .82f).coerceIn(0f, 1f),
                            blue = (accent.blue * .9f).coerceIn(0f, 1f),
                            alpha = if (enabled) 1f else .45f)
                    )
                )
            ).padding(horizontal = 17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(Modifier.size(35.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)),
                    contentAlignment = Alignment.Center) {
                    IconArtwork("team", tint = Color.White, size = 21.dp)
                }
                Text(name, color = Color.White, fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ثبت نتیجه", color = Color.White, fontWeight = FontWeight.Bold)
                IconArtwork("score", tint = Color.White, size = 19.dp)
            }
        }
    }
}

@Composable
internal fun GameCelebrationOverlay(kind: CelebrationKind, teamName: String, onDismiss: () -> Unit) {
    var shown by remember(kind) { mutableStateOf(false) }
    LaunchedEffect(kind) {
        shown = true
        delay(when (kind) {
            CelebrationKind.MATCH -> 4200L
            CelebrationKind.HAND -> 1900L
            CelebrationKind.KOT, CelebrationKind.HAKEM_KOT -> 3000L
            CelebrationKind.NONE -> 0L
        })
        onDismiss()
    }

    val entrance by animateFloatAsState(
        targetValue = if (shown) 1f else .72f,
        animationSpec = spring(dampingRatio = .72f, stiffness = 260f),
        label = "celebration-entrance"
    )
    val particleProgress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(1350),
        label = "celebration-particles"
    )
    val motion = rememberInfiniteTransition(label = "celebration-emblem-motion")
    val emblemScale by motion.animateFloat(
        initialValue = .94f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(720, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emblem-breathe"
    )
    val emblemRotation by motion.animateFloat(
        initialValue = -4f, targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1150, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emblem-sway"
    )
    val ringPulse by motion.animateFloat(
        initialValue = .92f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1050), RepeatMode.Reverse),
        label = "ring-pulse"
    )

    val title = when (kind) {
        CelebrationKind.HAND -> "برد این دست!"
        CelebrationKind.KOT -> "کُت!"
        CelebrationKind.HAKEM_KOT -> "حاکم‌کُت!"
        CelebrationKind.MATCH -> "قهرمان بازی!"
        CelebrationKind.NONE -> ""
    }
    val subtitle = when (kind) {
        CelebrationKind.HAND -> "یک امتیاز ارزشمند برای تیمت"
        CelebrationKind.KOT -> "یک برد درخشان؛ جام کُت مبارکتان!"
        CelebrationKind.HAKEM_KOT -> "پیروزی افسانه‌ای؛ افتخاری ویژه!"
        CelebrationKind.MATCH -> "این رقابت با قهرمانی شما به پایان رسید."
        CelebrationKind.NONE -> ""
    }
    val emblemColor = when (kind) {
        CelebrationKind.HAND -> Color(0xFF54BFEA)
        CelebrationKind.KOT, CelebrationKind.MATCH -> Color(0xFFFFBD4A)
        CelebrationKind.HAKEM_KOT -> Color(0xFFB18AF4)
        CelebrationKind.NONE -> Color.Transparent
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color(0xE8171A35)).clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxWidth(.88f)
                    .graphicsLayer { scaleX = entrance; scaleY = entrance; alpha = entrance }
                    .shadow(26.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFFCF4), Color(0xFFFFE9C8))))
                    .border(1.dp, Color.White.copy(alpha = .9f), RoundedCornerShape(32.dp))
                    .padding(horizontal = 23.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Canvas(Modifier.fillMaxWidth().height(if (kind == CelebrationKind.MATCH) 178.dp else 158.dp)) {
                    val center = Offset(size.width / 2f, size.height * .54f)
                    val palette = listOf(
                        Color(0xFFFF6B81), Color(0xFFFFB943), Color(0xFF59C7F5),
                        Color(0xFF9875E8), Color(0xFF66DDAA), Color(0xFFFFD978)
                    )
                    val count = if (kind == CelebrationKind.MATCH) 54 else 38
                    for (i in 0 until count) {
                        val angle = i * 2.399f
                        val base = 22f + (i % 8) * 7f
                        val radius = base + particleProgress * (if (kind == CelebrationKind.MATCH) 92f else 66f)
                        val alpha = (1f - particleProgress * .56f).coerceIn(.18f, 1f)
                        val x = center.x + kotlin.math.cos(angle) * radius
                        val y = center.y + kotlin.math.sin(angle) * radius * .72f
                        drawCircle(palette[i % palette.size], (2.4f + (i % 4) * .8f), Offset(x, y), alpha = alpha)
                    }

                    val halo = if (kind == CelebrationKind.HAKEM_KOT) Color(0xFFB18AF4) else Color(0xFFFFD16C)
                    drawCircle(halo.copy(alpha = .12f), 62f * ringPulse, center)
                    drawCircle(halo.copy(alpha = .68f), 52f * ringPulse, center, style = Stroke(2.4f))
                    drawCircle(Color.White.copy(alpha = .68f), 43f * ringPulse, center, style = Stroke(1.2f))

                    withTransform({
                        rotate(emblemRotation, center)
                        scale(emblemScale, emblemScale, center)
                    }) {
                        when (kind) {
                            CelebrationKind.HAND -> {
                                val star = Path().apply {
                                    for (i in 0 until 10) {
                                        val angle = (-Math.PI / 2.0 + i * Math.PI / 5.0).toFloat()
                                        val radius = if (i % 2 == 0) 39f else 18f
                                        val x = center.x + kotlin.math.cos(angle) * radius
                                        val y = center.y + kotlin.math.sin(angle) * radius
                                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                                    }
                                    close()
                                }
                                drawPath(star, Color(0xFFFFD66E))
                                drawCircle(Color.White.copy(alpha = .7f), 5f, Offset(center.x - 12f, center.y - 14f))
                            }
                            CelebrationKind.HAKEM_KOT -> {
                                val crown = Path().apply {
                                    moveTo(center.x - 42f, center.y + 20f)
                                    lineTo(center.x - 34f, center.y - 25f)
                                    lineTo(center.x - 12f, center.y - 7f)
                                    lineTo(center.x, center.y - 43f)
                                    lineTo(center.x + 13f, center.y - 7f)
                                    lineTo(center.x + 35f, center.y - 25f)
                                    lineTo(center.x + 43f, center.y + 20f)
                                    close()
                                }
                                drawPath(crown, Brush.linearGradient(listOf(Color(0xFFFFF0A5), Color(0xFFFFB52E)),
                                    start = Offset(center.x - 40f, center.y - 40f), end = Offset(center.x + 40f, center.y + 35f)))
                                drawRoundRect(Color(0xFFFFC447), Offset(center.x - 43f, center.y + 19f),
                                    Size(86f, 12f), CornerRadius(4f))
                                listOf(-34f, 0f, 35f).forEach { dx ->
                                    drawCircle(Color.White, 4f, Offset(center.x + dx, center.y - if (dx == 0f) 36f else 20f))
                                }
                                drawLine(Color.White.copy(alpha = .8f), Offset(center.x - 50f, center.y - 34f),
                                    Offset(center.x - 58f, center.y - 46f), 3f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            }
                            CelebrationKind.KOT, CelebrationKind.MATCH -> {
                                val factor = if (kind == CelebrationKind.MATCH) 1.18f else 1f
                                val cup = Path().apply {
                                    moveTo(center.x - 28f * factor, center.y - 38f * factor)
                                    lineTo(center.x + 28f * factor, center.y - 38f * factor)
                                    lineTo(center.x + 22f * factor, center.y + 3f * factor)
                                    quadraticTo(center.x, center.y + 29f * factor, center.x - 22f * factor, center.y + 3f * factor)
                                    close()
                                }
                                drawPath(cup, Brush.linearGradient(listOf(Color(0xFFFFE58B), Color(0xFFFFA51F)),
                                    start = Offset(center.x - 25f, center.y - 40f), end = Offset(center.x + 25f, center.y + 28f)))
                                val handles = Path().apply {
                                    moveTo(center.x - 27f * factor, center.y - 28f * factor)
                                    cubicTo(center.x - 61f * factor, center.y - 38f * factor, center.x - 53f * factor, center.y + 8f * factor, center.x - 21f * factor, center.y + 8f * factor)
                                    moveTo(center.x + 27f * factor, center.y - 28f * factor)
                                    cubicTo(center.x + 61f * factor, center.y - 38f * factor, center.x + 53f * factor, center.y + 8f * factor, center.x + 21f * factor, center.y + 8f * factor)
                                }
                                drawPath(handles, Color(0xFFDB8A24), style = Stroke(6f))
                                drawLine(Color(0xFFB96B1D), Offset(center.x, center.y + 23f * factor),
                                    Offset(center.x, center.y + 42f * factor), 7f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                drawLine(Color(0xFFB96B1D), Offset(center.x - 23f * factor, center.y + 44f * factor),
                                    Offset(center.x + 23f * factor, center.y + 44f * factor), 7f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                drawLine(Color.White.copy(alpha = .65f), Offset(center.x - 10f, center.y - 30f),
                                    Offset(center.x - 4f, center.y - 7f), 3f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            }
                            CelebrationKind.NONE -> Unit
                        }
                    }
                }

                Text(title, color = Color(0xFF303A58), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black)
                Text(teamName, color = Color(0xFF5C6680), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF68718A), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(3.dp))
                Surface(
                    color = Color(0xFF34405C),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        Modifier.clickable(onClick = onDismiss).padding(horizontal = 25.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ادامه بازی", color = Color.White, fontWeight = FontWeight.Black)
                        IconArtwork("score", tint = Color.White, size = 18.dp)
                    }
                }
            }
        }
    }
}
