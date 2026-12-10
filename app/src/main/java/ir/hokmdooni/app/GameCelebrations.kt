package ir.hokmdooni.app

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hokmdooni.core.game.HokmHandType
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

internal enum class CelebrationKind { NONE, HAND, KOT, HAKEM_KOT, MATCH }

private val CandyInk = Color(0xFF49305F)
private val CandyPink = Color(0xFFFF5D9E)
private val CandyGold = Color(0xFFFFC943)
private val CandyBlue = Color(0xFF4BBDF2)
private val CandyPurple = Color(0xFF9A5BEE)

@Composable
internal fun HandTypeSelector(selected: HokmHandType, onSelect: (HokmHandType) -> Unit) {
    val options = listOf(
        Triple(HokmHandType.SINGLE, "تک", "★"),
        Triple(HokmHandType.KOT, "کُت", "🏆"),
        Triple(HokmHandType.HAKEM_KOT, "حاکم‌کُت", "♛")
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        options.forEach { (type, title, symbol) ->
            val active = selected == type
            val colors = when (type) {
                HokmHandType.SINGLE -> listOf(Color(0xFF65D6FF), Color(0xFF2688E8))
                HokmHandType.KOT -> listOf(Color(0xFFFFD96B), Color(0xFFF18B2F))
                HokmHandType.HAKEM_KOT -> listOf(Color(0xFFC49AFF), Color(0xFF8150D8))
            }
            val scale by animateFloatAsState(
                if (active) 1.045f else 1f,
                spring(dampingRatio = .42f, stiffness = 390f),
                label = "candy-hand-select"
            )
            val source = remember { MutableInteractionSource() }
            val pressed by source.collectIsPressedAsState()
            val pressScale by animateFloatAsState(if (pressed) .94f else 1f,
                spring(dampingRatio = .38f, stiffness = 560f), label = "hand-press")
            Column(
                Modifier.weight(1f).height(137.dp)
                    .graphicsLayer { scaleX = scale * pressScale; scaleY = scale * pressScale }
                    .shadow(if (active) 11.dp else 5.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(colors))
                    .border(if (active) 3.dp else 1.5.dp, Color.White.copy(alpha = if (active) 1f else .68f), RoundedCornerShape(24.dp))
                    .clickable(interactionSource = source, indication = null) { onSelect(type) }
                    .padding(horizontal = 4.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(Modifier.fillMaxWidth().height(9.dp)) {
                    drawRoundRect(Color.White.copy(alpha = .30f), Offset(2f, 0f), Size(size.width - 4f, size.height * .65f), CornerRadius(8f))
                }
                Box(Modifier.size(42.dp).shadow(3.dp, CircleShape).clip(CircleShape)
                    .background(Color.White.copy(alpha = .24f)).border(1.dp, Color.White.copy(alpha = .7f), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(symbol, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                }
                Text(title, color = Color.White, fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text("${type.points} امتیاز", color = Color.White.copy(alpha = .96f),
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Surface(color = if (active) Color.White else Color.White.copy(alpha = .18f), shape = CircleShape) {
                    Text(if (active) "انتخاب شد" else "انتخاب",
                        Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        color = if (active) colors.last() else Color.White,
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
internal fun WinnerTeamButton(name: String, accent: Color, enabled: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) .965f else 1f,
        spring(dampingRatio = .40f, stiffness = 520f), label = "winner-button-press")
    val end = Color(
        red = (accent.red * .72f).coerceIn(0f, 1f),
        green = (accent.green * .78f).coerceIn(0f, 1f),
        blue = (accent.blue * .84f).coerceIn(0f, 1f),
        alpha = if (enabled) 1f else .48f
    )
    Box(
        Modifier.fillMaxWidth().height(64.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (enabled) 8.dp else 0.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = if (enabled) 1f else .5f), end)))
            .border(2.dp, Color.White.copy(alpha = .85f), RoundedCornerShape(22.dp))
            .clickable(enabled = enabled, interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(Color.White.copy(alpha = .22f), Offset(5f, 3f),
                Size(size.width - 10f, size.height * .25f), CornerRadius(18f))
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = .24f)),
                    contentAlignment = Alignment.Center) {
                    Text("★", color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                Text(name, color = Color.White, fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            Text("ثبت برد  ›", color = Color.White, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
internal fun GameCelebrationOverlay(kind: CelebrationKind, teamName: String, onDismiss: () -> Unit) {
    var shown by remember(kind) { mutableStateOf(false) }
    LaunchedEffect(kind) {
        shown = true
        delay(when (kind) {
            CelebrationKind.MATCH -> 4800L
            CelebrationKind.HAND -> 2100L
            CelebrationKind.KOT, CelebrationKind.HAKEM_KOT -> 3400L
            CelebrationKind.NONE -> 0L
        })
        onDismiss()
    }

    val entrance by animateFloatAsState(if (shown) 1f else .68f,
        spring(dampingRatio = .48f, stiffness = 250f), label = "candy-celebration-enter")
    val particles by animateFloatAsState(if (shown) 1f else 0f, tween(1550), label = "candy-particles")
    val motion = rememberInfiniteTransition(label = "candy-victory-motion")
    val emblemScale by motion.animateFloat(.92f, 1.09f,
        infiniteRepeatable(tween(640, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "emblem-bounce")
    val emblemTurn by motion.animateFloat(-5f, 5f,
        infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "emblem-sway")
    val glow by motion.animateFloat(.86f, 1.16f,
        infiniteRepeatable(tween(780), RepeatMode.Reverse), label = "victory-glow")

    val title = when (kind) {
        CelebrationKind.HAND -> "این دست مال شماست!"
        CelebrationKind.KOT -> "کُتِ تماشایی!"
        CelebrationKind.HAKEM_KOT -> "حاکم‌کُت افسانه‌ای!"
        CelebrationKind.MATCH -> "قهرمانِ قهرمان‌ها!"
        CelebrationKind.NONE -> ""
    }
    val subtitle = when (kind) {
        CelebrationKind.HAND -> "یک امتیاز شیرین برای تیمت"
        CelebrationKind.KOT -> "دو امتیاز درخشان به دست آوردی!"
        CelebrationKind.HAKEM_KOT -> "سه امتیاز طلایی؛ چه بردی!"
        CelebrationKind.MATCH -> "این جام برای شماست؛ مبارک قهرمان!"
        CelebrationKind.NONE -> ""
    }
    val accent = when (kind) {
        CelebrationKind.HAND -> CandyBlue
        CelebrationKind.KOT -> CandyPink
        CelebrationKind.HAKEM_KOT, CelebrationKind.MATCH -> CandyGold
        CelebrationKind.NONE -> Color.Transparent
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xD9271748)).clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val palette = listOf(CandyPink, CandyGold, CandyBlue, CandyPurple, Color(0xFF55D8AC), Color.White)
                val count = if (kind == CelebrationKind.MATCH) 76 else 52
                for (i in 0 until count) {
                    val angle = i * 2.399f
                    val distance = (18f + (i % 9) * 5f) + particles * (if (kind == CelebrationKind.MATCH) 210f else 145f)
                    val x = size.width * .5f + cos(angle) * distance
                    val y = size.height * .43f + sin(angle) * distance * .78f + particles * (i % 7) * 7f
                    val alpha = (1f - particles * .62f).coerceIn(.18f, 1f)
                    if (i % 3 == 0) drawCircle(palette[i % palette.size], 4f + (i % 3), Offset(x, y), alpha = alpha)
                    else drawRoundRect(palette[i % palette.size].copy(alpha = alpha),
                        Offset(x, y), Size(5f + i % 4, 9f + i % 5), CornerRadius(3f))
                }
            }
            Column(
                Modifier.fillMaxWidth(.88f).graphicsLayer { scaleX = entrance; scaleY = entrance; alpha = entrance }
                    .shadow(25.dp, RoundedCornerShape(34.dp)).clip(RoundedCornerShape(34.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE9F5), Color(0xFFFFF1D1))))
                    .border(3.dp, Color.White, RoundedCornerShape(34.dp))
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(color = accent.copy(alpha = .16f), shape = CircleShape,
                    border = BorderStroke(1.dp, accent.copy(alpha = .38f))) {
                    Text(if (kind == CelebrationKind.MATCH) "✦  جشن قهرمانی  ✦" else "✦  آفرین!  ✦",
                        Modifier.padding(horizontal = 15.dp, vertical = 6.dp),
                        color = CandyInk, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                }
                Canvas(Modifier.fillMaxWidth().height(if (kind == CelebrationKind.MATCH) 190.dp else 165.dp)) {
                    val center = Offset(size.width / 2f, size.height * .52f)
                    drawCircle(accent.copy(alpha = .15f), 72f * glow, center)
                    drawCircle(accent.copy(alpha = .48f), 61f * glow, center, style = Stroke(3f))
                    drawCircle(Color.White.copy(alpha = .95f), 49f * glow, center, style = Stroke(2f))
                    withTransform({
                        rotate(emblemTurn, center)
                        scale(emblemScale, emblemScale, center)
                    }) {
                        when (kind) {
                            CelebrationKind.HAND -> drawCandyStar(center, 43f)
                            CelebrationKind.KOT, CelebrationKind.MATCH -> drawCandyCup(center, if (kind == CelebrationKind.MATCH) 1.18f else 1f)
                            CelebrationKind.HAKEM_KOT -> drawCandyCrown(center)
                            CelebrationKind.NONE -> Unit
                        }
                    }
                    for (i in 0 until 8) {
                        val angle = i * (Math.PI.toFloat() / 4f)
                        val point = Offset(center.x + cos(angle) * 76f * glow, center.y + sin(angle) * 66f * glow)
                        drawCircle(Color.White, if (i % 2 == 0) 4f else 2.5f, point)
                    }
                }
                Text(title, color = CandyInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text(teamName, color = Color(0xFF7E4B91), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black, maxLines = 1)
                Text(subtitle, color = Color(0xFF8F7198), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.fillMaxWidth().height(52.dp).shadow(6.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFD96B), Color(0xFFFFA52E))))
                        .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ادامه بازی  ✨", color = CandyInk, fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCandyStar(center: Offset, radius: Float) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-Math.PI / 2.0 + i * Math.PI / 5.0).toFloat()
        val r = if (i % 2 == 0) radius else radius * .48f
        val point = Offset(center.x + cos(angle) * r, center.y + sin(angle) * r)
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, Brush.linearGradient(listOf(Color(0xFFFFFFB6), CandyGold, Color(0xFFFF8B32)),
        Offset(center.x - radius, center.y - radius), Offset(center.x + radius, center.y + radius)))
    drawCircle(Color.White.copy(alpha = .9f), 6f, Offset(center.x - 12f, center.y - 15f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCandyCup(center: Offset, factor: Float) {
    val s = factor
    val cup = Path().apply {
        moveTo(center.x - 30f*s, center.y - 37f*s)
        lineTo(center.x + 30f*s, center.y - 37f*s)
        lineTo(center.x + 23f*s, center.y + 5f*s)
        quadraticTo(center.x, center.y + 32f*s, center.x - 23f*s, center.y + 5f*s)
        close()
    }
    drawPath(cup, Brush.linearGradient(listOf(Color(0xFFFFFFC5), Color(0xFFFFD344), Color(0xFFE88B1B)),
        Offset(center.x - 32f*s, center.y - 40f*s), Offset(center.x + 30f*s, center.y + 35f*s)))
    val handles = Path().apply {
        moveTo(center.x - 29f*s, center.y - 25f*s)
        cubicTo(center.x - 65f*s, center.y - 40f*s, center.x - 58f*s, center.y + 15f*s, center.x - 22f*s, center.y + 12f*s)
        moveTo(center.x + 29f*s, center.y - 25f*s)
        cubicTo(center.x + 65f*s, center.y - 40f*s, center.x + 58f*s, center.y + 15f*s, center.x + 22f*s, center.y + 12f*s)
    }
    drawPath(handles, Color(0xFFFFB62F), style = Stroke(8f*s))
    drawLine(Color(0xFFD98221), Offset(center.x, center.y + 27f*s), Offset(center.x, center.y + 47f*s), 8f*s)
    drawLine(Color(0xFFD98221), Offset(center.x - 25f*s, center.y + 49f*s), Offset(center.x + 25f*s, center.y + 49f*s), 8f*s)
    drawLine(Color.White.copy(alpha = .95f), Offset(center.x - 12f*s, center.y - 27f*s),
        Offset(center.x - 5f*s, center.y - 7f*s), 4f*s, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCandyCrown(center: Offset) {
    val path = Path().apply {
        moveTo(center.x - 45f, center.y + 23f)
        lineTo(center.x - 37f, center.y - 25f)
        lineTo(center.x - 13f, center.y - 8f)
        lineTo(center.x, center.y - 47f)
        lineTo(center.x + 14f, center.y - 8f)
        lineTo(center.x + 38f, center.y - 25f)
        lineTo(center.x + 46f, center.y + 23f)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(Color(0xFFFFFFBE), Color(0xFFFFD447), Color(0xFFED9222)),
        Offset(center.x - 45f, center.y - 47f), Offset(center.x + 45f, center.y + 25f)))
    drawRoundRect(Color(0xFFFFB82E), Offset(center.x - 47f, center.y + 19f), Size(94f, 13f), CornerRadius(5f))
    listOf(-37f, 0f, 38f).forEachIndexed { index, x ->
        drawCircle(if (index == 1) Color.White else Color(0xFFFFF2A5), 5f, Offset(center.x + x, center.y - if (index == 1) 40f else 19f))
    }
}
