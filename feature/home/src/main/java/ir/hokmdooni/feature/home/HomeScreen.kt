package ir.hokmdooni.feature.home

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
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

private val Ink = Color(0xFF49305F)
private val CandyPink = Color(0xFFFF5D9E)
private val CandyPurple = Color(0xFF9A5BEE)
private val CandyBlue = Color(0xFF4BBDF2)
private val CandyYellow = Color(0xFFFFC943)
private val CandyMint = Color(0xFF48D5B0)
private val CandyCream = Color(0xFFFFF3FB)

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTournament: () -> Unit
) {
    val ambient = rememberInfiniteTransition(label = "candy-home-ambient")
    val floatY by ambient.animateFloat(
        -7f, 7f,
        infiniteRepeatable(tween(1450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero-float"
    )
    val floatRotation by ambient.animateFloat(
        -5f, 5f,
        infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero-rotation"
    )
    val shimmer by ambient.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "hero-shimmer"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CandyCream),
        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CandyIconBubble("crown", listOf(CandyYellow, Color(0xFFFF8C47)), 52)
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("حکم‌دونی", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        Text("دورهمی، رقابت، قهرمانی!", color = Color(0xFF9A719A), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 5.dp,
                    border = BorderStroke(1.dp, CandyPink.copy(alpha = .28f))
                ) {
                    Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        CandyIconBubble("person", listOf(CandyBlue, CandyPurple), 30)
                        Column {
                            Text("پروفایل محلی", color = Ink, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                            Text("روی این دستگاه", color = Color(0xFF9A719A), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item {
            Box(
                Modifier.fillMaxWidth().height(258.dp)
                    .shadow(13.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF8C4FE4), Color(0xFF5C62D9), Color(0xFF319DDE))))
                    .border(2.dp, Color.White.copy(alpha = .85f), RoundedCornerShape(32.dp))
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(Color.White.copy(alpha = .10f), 118f, Offset(size.width * .93f, size.height * .08f))
                    drawCircle(Color(0xFFFFD75D).copy(alpha = .18f), 82f, Offset(size.width * .06f, size.height * .98f))
                    drawCircle(Color.White.copy(alpha = .09f), 46f, Offset(size.width * .64f, size.height * .94f))
                    val shineX = size.width * shimmer
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .15f), Color.Transparent)),
                        Offset(shineX - 70f, 0f), Size(140f, size.height),
                        CornerRadius(70f)
                    )
                    for (i in 0 until 9) {
                        val x = size.width * ((i * 37 % 100) / 100f)
                        val y = size.height * ((i * 53 % 100) / 100f)
                        drawCircle(Color.White.copy(alpha = .42f), if (i % 3 == 0) 3.5f else 2f, Offset(x, y))
                    }
                }
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 9.dp).size(145.dp)
                    .graphicsLayer { translationY = floatY; rotationZ = floatRotation }) {
                    CandyTrophy(Modifier.fillMaxSize())
                }
                Column(
                    Modifier.align(Alignment.CenterStart).fillMaxWidth(.70f).padding(start = 18.dp, top = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Surface(color = Color.White.copy(alpha = .22f), shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = .35f))) {
                        Text("✦  رقابت چهارنفره", Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                    }
                    Text("وقتشه\nقهرمان بشی!", color = Color.White, fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.headlineLarge, lineHeight = MaterialTheme.typography.headlineLarge.lineHeight)
                    Text("چهار بازیکن، دو تیم، یک افتخار", color = Color(0xFFF4E8FF), style = MaterialTheme.typography.bodySmall)
                    CandyActionButton("شروع بازی", "arrow", listOf(Color(0xFFFFE36D), Color(0xFFFFA52E)), Ink, onStartGame)
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("باشگاه حکم‌دونی", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text("همراهان، تیم‌ها و افتخاراتت را مدیریت کن", color = Color(0xFF9A719A), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                CandyFeatureTile("بازیکنان", "پروفایل همراهان", "people", listOf(Color(0xFF54C9F5), Color(0xFF328FE8)), Modifier.weight(1f), onOpenPlayers)
                CandyFeatureTile("تیم‌ها", "زوج‌های قهرمانی", "team", listOf(Color(0xFFB17AF5), Color(0xFF8150D8)), Modifier.weight(1f), onOpenTeams)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                CandyFeatureTile("حساب‌وکتاب", "صندوق و تسویه", "wallet", listOf(Color(0xFFFFC64F), Color(0xFFF18B38)), Modifier.weight(1f), onOpenFinance)
                CandyFeatureTile("تالار افتخارات", "جام‌ها و رکوردها", "trophy", listOf(Color(0xFFFF79A8), Color(0xFFE64E83)), Modifier.weight(1f), onOpenTournament)
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 5.dp,
                border = BorderStroke(1.5.dp, Color(0xFFFFCBE2))
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CandyIconBubble("star", listOf(CandyYellow, Color(0xFFFF9E38)), 48)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("هر دست، یک خاطره؛ هر برد، یک افتخار", color = Ink, fontWeight = FontWeight.Black)
                        Text("بازی‌ها، تیم‌ها و حساب‌ها روی همین دستگاه نگهداری می‌شوند.",
                            color = Color(0xFF9A719A), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun CandyActionButton(
    title: String, icon: String, colors: List<Color>, textColor: Color, onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) .94f else 1f,
        animationSpec = spring(dampingRatio = .42f, stiffness = 520f),
        label = "candy-button-press"
    )
    Box(
        Modifier.height(49.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(7.dp, RoundedCornerShape(19.dp))
            .clip(RoundedCornerShape(19.dp))
            .background(Brush.verticalGradient(colors))
            .border(2.dp, Color.White.copy(alpha = .9f), RoundedCornerShape(19.dp))
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(Color.White.copy(alpha = .20f), Offset(5f, 3f),
                Size(size.width - 10f, size.height * .28f), CornerRadius(15f))
            drawRoundRect(Color.Black.copy(alpha = .08f), Offset(3f, size.height - 7f),
                Size(size.width - 6f, 5f), CornerRadius(4f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = textColor, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            HomeIcon(icon, textColor, Modifier.size(19.dp))
        }
    }
}

@Composable
private fun CandyFeatureTile(
    title: String, subtitle: String, icon: String, colors: List<Color>, modifier: Modifier, onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .965f else 1f,
        spring(dampingRatio = .48f, stiffness = 500f), label = "feature-press")
    Column(
        modifier.height(145.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(7.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(Brush.verticalGradient(colors))
            .border(2.dp, Color.White.copy(alpha = .9f), RoundedCornerShape(25.dp))
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box {
            Canvas(Modifier.fillMaxWidth().height(55.dp)) {
                drawCircle(Color.White.copy(alpha = .13f), 34f, Offset(size.width - 12f, 8f))
                drawCircle(Color.White.copy(alpha = .12f), 20f, Offset(size.width - 42f, 37f))
            }
            CandyIconBubble(icon, listOf(Color.White.copy(alpha = .96f), Color.White.copy(alpha = .70f)), 48, Ink)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = Color.White.copy(alpha = .90f), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CandyIconBubble(icon: String, colors: List<Color>, bubbleSize: Int, tint: Color = Color.White) {
    Box(
        Modifier.size(bubbleSize.dp).shadow(5.dp, CircleShape).clip(CircleShape)
            .background(Brush.verticalGradient(colors))
            .border(1.5.dp, Color.White.copy(alpha = .9f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = .25f), size.minDimension * .34f, Offset(size.width * .30f, size.height * .23f))
        }
        HomeIcon(icon, tint, Modifier.size((bubbleSize * .53f).dp))
    }
}

@Composable
private fun CandyTrophy(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "trophy-pulse").animateFloat(
        .96f, 1.045f, infiniteRepeatable(tween(850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "trophy-pulse"
    )
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        withTransform({
            scale(pulse, pulse, c)
            rotate(-7f, c)
        }) {
            drawCircle(Color.White.copy(alpha = .16f), size.minDimension * .48f, c)
            drawCircle(Color(0xFFFFE17A).copy(alpha = .55f), size.minDimension * .40f, c, style = Stroke(3.dp.toPx()))
            val s = size.minDimension / 150f
            val cup = Path().apply {
                moveTo(c.x - 26f*s, c.y - 30f*s)
                lineTo(c.x + 26f*s, c.y - 30f*s)
                lineTo(c.x + 21f*s, c.y + 7f*s)
                quadraticTo(c.x, c.y + 30f*s, c.x - 21f*s, c.y + 7f*s)
                close()
            }
            drawPath(cup, Brush.linearGradient(listOf(Color(0xFFFFFFC2), Color(0xFFFFD43B), Color(0xFFE98B19)),
                Offset(c.x - 28f*s, c.y - 30f*s), Offset(c.x + 25f*s, c.y + 30f*s)))
            val handles = Path().apply {
                moveTo(c.x - 25f*s, c.y - 20f*s)
                cubicTo(c.x - 58f*s, c.y - 35f*s, c.x - 54f*s, c.y + 12f*s, c.x - 20f*s, c.y + 10f*s)
                moveTo(c.x + 25f*s, c.y - 20f*s)
                cubicTo(c.x + 58f*s, c.y - 35f*s, c.x + 54f*s, c.y + 12f*s, c.x + 20f*s, c.y + 10f*s)
            }
            drawPath(handles, Color(0xFFFFD95C), style = Stroke(8f*s))
            drawLine(Color(0xFFFFD95C), Offset(c.x, c.y + 25f*s), Offset(c.x, c.y + 43f*s), 8f*s)
            drawLine(Color(0xFFFFD95C), Offset(c.x - 24f*s, c.y + 45f*s), Offset(c.x + 24f*s, c.y + 45f*s), 8f*s)
            drawLine(Color.White.copy(alpha = .85f), Offset(c.x - 12f*s, c.y - 23f*s), Offset(c.x - 6f*s, c.y - 4f*s), 4f*s)
            listOf(Offset(c.x - 45f*s, c.y - 40f*s), Offset(c.x + 47f*s, c.y - 32f*s),
                Offset(c.x + 39f*s, c.y + 47f*s)).forEach { drawCircle(Color(0xFFFFF1A3), 4f*s, it) }
        }
    }
}

@Composable
private fun HomeIcon(kind: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        scale(sx, sy, pivot = Offset.Zero) {
            val stroke = 2.2f
            fun line(a: Offset, b: Offset) = drawLine(tint, a, b, stroke, cap = StrokeCap.Round)
            fun circle(x: Float, y: Float, r: Float) = drawCircle(tint, r, Offset(x, y), style = Stroke(stroke))
            when (kind) {
                "crown" -> {
                    val p = Path().apply { moveTo(3f, 7f); lineTo(8f, 11f); lineTo(12f, 4f); lineTo(16f, 11f); lineTo(21f, 7f); lineTo(19f, 18f); lineTo(5f, 18f); close() }
                    drawPath(p, tint); line(Offset(5f, 21f), Offset(19f, 21f))
                }
                "person" -> { circle(12f, 8f, 3.2f); drawArc(tint, 200f, 140f, false, Offset(4f, 12f), Size(16f, 12f), style = Stroke(stroke)) }
                "people", "team" -> {
                    circle(9f, 8f, 3f); circle(17f, 9f, 2.4f)
                    drawArc(tint, 195f, 150f, false, Offset(2f, 12f), Size(14f, 11f), style = Stroke(stroke))
                    drawArc(tint, 195f, 145f, false, Offset(12f, 13f), Size(10f, 9f), style = Stroke(stroke))
                }
                "wallet" -> {
                    drawRoundRect(tint, Offset(3f, 6f), Size(18f, 14f), CornerRadius(3f), style = Stroke(stroke))
                    drawRoundRect(tint, Offset(14f, 11f), Size(8f, 6f), CornerRadius(2f), style = Stroke(stroke))
                    circle(17f, 14f, .8f)
                }
                "trophy" -> {
                    val p = Path().apply { moveTo(7f, 4f); lineTo(17f, 4f); lineTo(16f, 11f); quadraticTo(12f, 17f, 8f, 11f); close() }
                    drawPath(p, tint); line(Offset(7f, 6f), Offset(4f, 6f)); line(Offset(4f, 6f), Offset(4f, 9f))
                    line(Offset(4f, 9f), Offset(8f, 13f)); line(Offset(17f, 6f), Offset(20f, 6f))
                    line(Offset(20f, 6f), Offset(20f, 9f)); line(Offset(20f, 9f), Offset(16f, 13f))
                    line(Offset(12f, 15f), Offset(12f, 20f)); line(Offset(8f, 21f), Offset(16f, 21f))
                }
                "star" -> {
                    val p = Path()
                    for (i in 0 until 10) {
                        val a = -Math.PI / 2 + i * Math.PI / 5
                        val r = if (i % 2 == 0) 10.0 else 4.5
                        val x = (12 + kotlin.math.cos(a) * r).toFloat()
                        val y = (12 + kotlin.math.sin(a) * r).toFloat()
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close(); drawPath(p, tint)
                }
                "arrow" -> {
                    line(Offset(4f, 12f), Offset(20f, 12f))
                    line(Offset(14f, 6f), Offset(20f, 12f)); line(Offset(14f, 18f), Offset(20f, 12f))
                }
            }
        }
    }
}
