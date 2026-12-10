package ir.hokmdooni.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Cream = Color(0xFFFFF5E5)
private val Navy = Color(0xFF293653)
private val Coral = Color(0xFFFF7185)
private val Orange = Color(0xFFFFB84D)
private val Sky = Color(0xFF51BCEB)
private val Purple = Color(0xFF9170E6)
private val Mint = Color(0xFF4DB99A)

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTournament: () -> Unit
) {
    val motion = rememberInfiniteTransition(label = "home-motion")
    val emblemFloat by motion.animateFloat(
        -5f, 6f, infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emblem-float"
    )
    val emblemTurn by motion.animateFloat(
        -3f, 3f, infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emblem-turn"
    )
    val playPulse by motion.animateFloat(
        1f, 1.025f, infiniteRepeatable(tween(1250, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play-pulse"
    )

    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    Box(
                        Modifier.size(52.dp).shadow(8.dp, RoundedCornerShape(17.dp))
                            .background(Brush.linearGradient(listOf(Orange, Coral)), RoundedCornerShape(17.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        HomeIcon("crown", Color.White, Modifier.size(31.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("حکم‌دونی", color = Navy, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black)
                        Text("باشگاه دورهمی‌های به‌یادماندنی", color = Navy.copy(alpha = .62f),
                            style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Purple.copy(alpha = .22f))
                ) {
                    Row(
                        Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            Modifier.size(31.dp).background(Brush.linearGradient(listOf(Sky, Purple)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            HomeIcon("person", Color.White, Modifier.size(19.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("پروفایل محلی", color = Navy, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium)
                            Text("روی این دستگاه", color = Navy.copy(alpha = .58f),
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item {
            Box(
                Modifier.fillMaxWidth().height(254.dp)
                    .shadow(15.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6653B9), Color(0xFF423C91), Color(0xFF203D69)),
                            start = Offset.Zero,
                            end = Offset(900f, 650f)
                        )
                    )
            ) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-58).dp)
                    .size(190.dp).background(Color.White.copy(alpha = .07f), CircleShape))
                Box(Modifier.align(Alignment.BottomStart).offset(x = (-48).dp, y = 55.dp)
                    .size(170.dp).background(Orange.copy(alpha = .12f), CircleShape))
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                    .size(150.dp).graphicsLayer {
                        translationY = emblemFloat
                        rotationZ = emblemTurn
                    }) {
                    HomeEmblem(Modifier.fillMaxSize())
                }
                Column(
                    Modifier.align(Alignment.CenterStart).fillMaxWidth(.68f)
                        .padding(start = 19.dp, top = 17.dp, bottom = 17.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(color = Color.White.copy(alpha = .15f), shape = CircleShape) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HomeIcon("spark", Color(0xFFFFD98A), Modifier.size(15.dp))
                            Text("رقابت چهارنفره", color = Color.White, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Text("آماده‌ای\nقهرمان شوی؟", color = Color.White,
                        style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    Text("چهار بازیکن، دو تیم، یک افتخار", color = Color(0xFFE7E5FF),
                        style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onStartGame,
                        modifier = Modifier.height(50.dp).graphicsLayer {
                            scaleX = playPulse
                            scaleY = playPulse
                        },
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Navy),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 7.dp, pressedElevation = 1.dp),
                        contentPadding = PaddingValues(horizontal = 19.dp, vertical = 9.dp)
                    ) {
                        Text("شروع بازی", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(9.dp))
                        HomeIcon("arrow", Navy, Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("باشگاه حکم‌دونی", color = Navy, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black)
                Text("همراهان، تیم‌ها و افتخاراتت را مدیریت کن",
                    color = Navy.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                FeatureTile("بازیکنان", "پروفایل همراهان", "people", Sky, Modifier.weight(1f), onOpenPlayers)
                FeatureTile("تیم‌ها", "زوج‌های قهرمانی", "team", Purple, Modifier.weight(1f), onOpenTeams)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                FeatureTile("حساب‌وکتاب", "صندوق و تسویه", "wallet", Orange, Modifier.weight(1f), onOpenFinance)
                FeatureTile("تالار افتخارات", "جام‌ها و رکوردها", "trophy", Coral, Modifier.weight(1f), onOpenTournament)
            }
        }
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, Color(0xFFFFD8A1))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(46.dp)
                            .background(Brush.linearGradient(listOf(Orange, Coral)), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        HomeIcon("star", Color.White, Modifier.size(25.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("هر دست، یک خاطره؛ هر برد، یک افتخار", color = Navy, fontWeight = FontWeight.Black)
                        Text("بازی‌ها، تیم‌ها و حساب‌ها روی همین دستگاه نگهداری می‌شوند.",
                            color = Navy.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    icon: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(142.dp),
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = .3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                Modifier.size(47.dp).shadow(4.dp, RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = .68f))),
                        RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                HomeIcon(icon, Color.White, Modifier.size(25.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = Navy.copy(alpha = .6f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun HomeEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color.White.copy(alpha = .08f), size.minDimension * .47f, c)
        drawCircle(Color(0xFFFFD98A).copy(alpha = .48f), size.minDimension * .40f, c, style = Stroke(1.7.dp.toPx()))
        drawCircle(Color.White.copy(alpha = .32f), size.minDimension * .32f, c, style = Stroke(1.dp.toPx()))
        val s = size.minDimension / 150f
        rotate(-5f, c) {
            val cup = Path().apply {
                moveTo(c.x - 25f*s, c.y - 27f*s)
                lineTo(c.x + 25f*s, c.y - 27f*s)
                lineTo(c.x + 20f*s, c.y + 7f*s)
                quadraticTo(c.x, c.y + 28f*s, c.x - 20f*s, c.y + 7f*s)
                close()
            }
            drawPath(cup, Brush.linearGradient(listOf(Color(0xFFFFEAA0), Color(0xFFFFA92E)),
                start = Offset(c.x - 25f*s, c.y - 30f*s), end = Offset(c.x + 25f*s, c.y + 25f*s)))
            val handles = Path().apply {
                moveTo(c.x - 25f*s, c.y - 20f*s)
                cubicTo(c.x - 55f*s, c.y - 30f*s, c.x - 49f*s, c.y + 8f*s, c.x - 19f*s, c.y + 8f*s)
                moveTo(c.x + 25f*s, c.y - 20f*s)
                cubicTo(c.x + 55f*s, c.y - 30f*s, c.x + 49f*s, c.y + 8f*s, c.x + 19f*s, c.y + 8f*s)
            }
            drawPath(handles, Color(0xFFFFD978), style = Stroke(5f*s))
            drawLine(Color(0xFFFFD978), Offset(c.x, c.y + 24f*s), Offset(c.x, c.y + 39f*s), 6f*s)
            drawLine(Color(0xFFFFD978), Offset(c.x - 20f*s, c.y + 42f*s), Offset(c.x + 20f*s, c.y + 42f*s), 6f*s)
        }
        listOf(Offset(c.x - 48f*s, c.y - 37f*s), Offset(c.x + 47f*s, c.y - 43f*s),
            Offset(c.x + 43f*s, c.y + 42f*s)).forEach {
            drawCircle(Color(0xFFFFD98A), 3f*s, it)
        }
    }
}

@Composable
private fun HomeIcon(kind: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        androidx.compose.ui.graphics.drawscope.scale(sx, sy, pivot = Offset.Zero) {
            val stroke = 2f
            fun line(a: Offset, b: Offset) = drawLine(tint, a, b, stroke, cap = StrokeCap.Round)
            fun circle(x: Float, y: Float, r: Float) = drawCircle(tint, r, Offset(x, y), style = Stroke(stroke))
            when (kind) {
                "crown" -> {
                    val p = Path().apply {
                        moveTo(3f, 7f); lineTo(8f, 11f); lineTo(12f, 4f); lineTo(16f, 11f)
                        lineTo(21f, 7f); lineTo(19f, 18f); lineTo(5f, 18f); close()
                    }
                    drawPath(p, tint)
                    line(Offset(5f, 21f), Offset(19f, 21f))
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
                    val p = Path().apply {
                        moveTo(7f, 4f); lineTo(17f, 4f); lineTo(16f, 11f); quadraticTo(12f, 17f, 8f, 11f); close()
                    }
                    drawPath(p, tint)
                    line(Offset(7f, 6f), Offset(4f, 6f)); line(Offset(4f, 6f), Offset(4f, 9f))
                    line(Offset(4f, 9f), Offset(8f, 13f)); line(Offset(17f, 6f), Offset(20f, 6f))
                    line(Offset(20f, 6f), Offset(20f, 9f)); line(Offset(20f, 9f), Offset(16f, 13f))
                    line(Offset(12f, 15f), Offset(12f, 20f)); line(Offset(8f, 21f), Offset(16f, 21f))
                }
                "star", "spark" -> {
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
