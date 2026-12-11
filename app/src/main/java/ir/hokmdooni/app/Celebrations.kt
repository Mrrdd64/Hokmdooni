package ir.hokmdooni.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hokmdooni.designsystem.HokmIcon
import ir.hokmdooni.designsystem.HokmIconImage
import ir.hokmdooni.designsystem.HokmPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

enum class CelebrationKind { HAND, KOT, HAKEM, GAME }

data class Celebration(
    val id: Long,
    val kind: CelebrationKind,
    val teamName: String,
    val blueScore: Int,
    val orangeScore: Int
)

private data class Particle(
    val x: Float, val delay: Float, val size: Float,
    val color: Color, val spin: Float, val phase: Float, val circle: Boolean
)

private fun makeParticles(count: Int, seed: Long): List<Particle> {
    val rnd = Random(seed)
    val colors = listOf(
        HokmPalette.Gold, HokmPalette.Purple, HokmPalette.Orange,
        HokmPalette.Blue, HokmPalette.Mint, HokmPalette.Coral, Color.White
    )
    return List(count) {
        Particle(
            x = rnd.nextFloat(),
            delay = rnd.nextFloat() * 0.35f,
            size = 0.018f + rnd.nextFloat() * 0.016f,
            color = colors[rnd.nextInt(colors.size)],
            spin = 2f + rnd.nextFloat() * 3f,
            phase = rnd.nextFloat() * 6.28f,
            circle = rnd.nextBoolean()
        )
    }
}

@Composable
private fun ConfettiLayer(progress: Float, seed: Long, count: Int) {
    val particles = remember(seed, count) { makeParticles(count, seed) }
    Canvas(Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val t = ((progress - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            val minDimension = size.minDimension
            val y = -size.height * 0.06f + (size.height * 1.12f) * t
            val x = p.x * size.width + sin(t * 6f + p.phase) * size.width * 0.035f
            val particleSize = p.size * minDimension
            rotate(degrees = p.spin * t * 360f, pivot = Offset(x, y)) {
                if (p.circle) {
                    drawCircle(color = p.color, radius = particleSize / 2f, center = Offset(x, y))
                } else {
                    drawRect(color = p.color, topLeft = Offset(x - particleSize / 2f, y - particleSize / 2f),
                        size = Size(particleSize, particleSize * 1.5f))
                }
            }
        }
    }
}

@Composable
private fun RingLayer(progress: Float, color: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        listOf(0f, 0.16f, 0.32f).forEach { d ->
            val t = ((progress - d) / (1f - d)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            drawCircle(
                color = color.copy(alpha = (1f - t) * 0.8f),
                radius = size.minDimension * (0.09f + t * 0.48f),
                center = Offset(cx, cy),
                style = Stroke(width = size.minDimension * 0.018f)
            )
        }
    }
}

@Composable
private fun RotatingRays(color: Color) {
    val transition = rememberInfiniteTransition(label = "rays")
    val rotation by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "rays-rotate"
    )
    val rayColors = remember(color) {
        List(24) { if (it % 2 == 0) color.copy(alpha = 0.32f) else Color.Transparent }
    }
    Canvas(Modifier.fillMaxSize()) {
        val radius = size.minDimension * 0.9f
        rotate(rotation) {
            drawCircle(
                brush = Brush.sweepGradient(rayColors),
                radius = radius,
                center = Offset(size.width / 2f, size.height * 0.4f)
            )
        }
    }
}

@Composable
fun CelebrationOverlay(
    celebration: Celebration,
    onDismiss: () -> Unit,
    onNewMatch: () -> Unit
) {
    val kind = celebration.kind
    val density = LocalDensity.current
    val handTravelPx = with(density) { 130.dp.toPx() }
    val trophyDropPx = with(density) { 620.dp.toPx() }
    val progress = remember(celebration.id) { Animatable(0f) }
    val drop = remember(celebration.id) { Animatable(0f) }
    val banner = remember(celebration.id) { Animatable(0f) }
    val float = remember(celebration.id) { Animatable(0f) }

    LaunchedEffect(celebration.id) {
        progress.snapTo(0f); drop.snapTo(0f); banner.snapTo(0f); float.snapTo(0f)
        when (kind) {
            CelebrationKind.HAND -> {
                float.animateTo(1f, keyframes {
                    durationMillis = 1100
                    0f at 0
                    1.12f at 180
                    0.88f at 330
                    1f at 520
                    1f at 1100
                })
                onDismiss()
            }
            CelebrationKind.KOT -> {
                launch { drop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) }
                launch { progress.animateTo(1f, tween(2800, easing = LinearEasing)) }
                delay(340)
                banner.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow))
                delay(2100)
                onDismiss()
            }
            CelebrationKind.HAKEM -> {
                launch { drop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow)) }
                launch { progress.animateTo(1f, tween(3200, easing = LinearEasing)) }
                delay(460)
                banner.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow))
                delay(2400)
                onDismiss()
            }
            CelebrationKind.GAME -> {
                drop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow))
                launch { progress.animateTo(1f, tween(5000, easing = LinearEasing)) }
                delay(360)
                banner.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
            }
        }
    }

    when (kind) {
        CelebrationKind.HAND -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "+۱",
                    color = HokmPalette.Gold,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    modifier = Modifier.graphicsLayer {
                        translationY = -handTravelPx * float.value
                        alpha = (1f - float.value * 0.82f).coerceIn(0f, 1f)
                        val s = 0.72f + 0.38f * float.value
                        scaleX = s; scaleY = s
                    }
                )
            }
        }

        CelebrationKind.KOT, CelebrationKind.HAKEM -> {
            val isHakem = kind == CelebrationKind.HAKEM
            Box(Modifier.fillMaxSize()) {
                ConfettiLayer(progress.value, celebration.id, if (isHakem) 70 else 34)
                RingLayer(progress.value, if (isHakem) HokmPalette.Purple else HokmPalette.Gold)
                Box(Modifier.align(Alignment.Center).offset(y = (-40).dp)) {
                    HokmIconImage(
                        if (isHakem) HokmIcon.Hakem else HokmIcon.Kot,
                        if (isHakem) 180.dp else 156.dp,
                        modifier = Modifier.graphicsLayer {
                            translationY = -trophyDropPx * (1f - drop.value)
                            rotationZ = -22f * (1f - drop.value)
                            val s = 0.35f + 0.65f * drop.value
                            scaleX = s; scaleY = s
                        }
                    )
                }
                Surface(
                    color = if (isHakem) HokmPalette.PurpleDeep else HokmPalette.Gold,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.align(Alignment.Center).offset(y = 150.dp).graphicsLayer {
                        val s = banner.value
                        scaleX = s; scaleY = s
                        alpha = banner.value
                    }
                ) {
                    Text(
                        if (isHakem) "حاکم‌کُتی!" else "کُت!",
                        modifier = Modifier.padding(horizontal = 34.dp, vertical = 14.dp),
                        color = if (isHakem) Color.White else Color(0xFF4A2C05),
                        fontWeight = FontWeight.Black,
                        fontSize = 34.sp
                    )
                }
            }
        }

        CelebrationKind.GAME -> {
            Box(Modifier.fillMaxSize().background(Color(0xE6120524))) {
                RotatingRays(HokmPalette.Gold)
                ConfettiLayer(progress.value, celebration.id, 90)
                Column(
                    Modifier.fillMaxSize().graphicsLayer {
                        alpha = banner.value
                        scaleX = 0.92f + 0.08f * banner.value
                        scaleY = 0.92f + 0.08f * banner.value
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HokmIconImage(
                        HokmIcon.Trophy, 150.dp,
                        modifier = Modifier.graphicsLayer {
                            val s = 0.3f + 0.7f * drop.value
                            scaleX = s; scaleY = s
                            rotationZ = -20f * (1f - drop.value)
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("قهرمان میز!", color = HokmPalette.GoldSoft, fontWeight = FontWeight.Black, fontSize = 34.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("🏅 ${celebration.teamName}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "نتیجهٔ نهایی ${celebration.blueScore} ـ ${celebration.orangeScore}",
                        color = HokmPalette.Muted, fontSize = 15.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onNewMatch,
                        colors = ButtonDefaults.buttonColors(containerColor = HokmPalette.Gold, contentColor = Color(0xFF51320B)),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("شروع یک بازی تازه", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
