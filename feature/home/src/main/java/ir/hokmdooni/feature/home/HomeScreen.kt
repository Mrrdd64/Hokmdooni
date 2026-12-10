package ir.hokmdooni.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Gold = Color(0xFFFFC857)
private val Blue = Color(0xFFD34BFF)
private val Coral = Color(0xFFFF8B24)
private val Mint = Color(0xFFFFA82E)

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTournament: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "hero-cards")
    val tilt by transition.animateFloat(
        initialValue = -7f, targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "card-tilt"
    )
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = -8f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "mascot-bob"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(54.dp).clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(Gold, Color(0xFFE99B37)))),
                    contentAlignment = Alignment.Center
                ) { Text("♛", color = Color(0xFF3A2810), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black) }
                Column {
                    Text("سلام قهرمان! 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("میز حکم آماده‌ی رقابت توست", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(238.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF4A126A), Color(0xFF2A0A48), Color(0xFF18052F))))
            ) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = 22.dp, y = (-25).dp).size(170.dp)
                    .clip(CircleShape).background(Color(0x18FFFFFF)))
                Box(Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = 28.dp).size(120.dp)
                    .clip(CircleShape).background(Color(0x16FFC857)))
                Column(
                    Modifier.align(Alignment.CenterStart).fillMaxWidth(0.69f).padding(start = 20.dp, top = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Surface(color = Color(0x33FFC857), shape = CircleShape) {
                        Text("♠  بازی چهارنفره", Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("وقتشه\\nقهرمان بشی!", color = Color.White,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text("دو تیم، چهار بازیکن، یک جام طلایی", color = Color(0xFFD6E2F2),
                        style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onStartGame,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF34230A)),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                    ) { Text("شروع بازی  ←", fontWeight = FontWeight.Black) }
                }
                Column(
                    Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).graphicsLayer {
                        rotationZ = tilt
                        translationY = bob
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("👑", style = MaterialTheme.typography.displayLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy((-24).dp)) {
                        PlayingCard("♠", Blue, Modifier.padding(top = 18.dp))
                        PlayingCard("♥", Coral, Modifier.padding(bottom = 8.dp))
                    }
                    Surface(color = Color(0xFF542071), shape = CircleShape) {
                        Text("LV. 01", Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Gold, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("باشگاه حکم‌دونی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text("همه‌چیز برای یک رقابت دوستانه", color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                }
                Text("✦ ✦ ✦", color = Gold, fontWeight = FontWeight.Black)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("بازیکنان", "پروفایل و همراهان", "🧑‍🤝‍🧑", Blue, Modifier.weight(1f), onOpenPlayers)
                FeatureTile("تیم‌ها", "زوج‌های قهرمانی", "🛡️", Mint, Modifier.weight(1f), onOpenTeams)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("حساب‌وکتاب", "صندوق و تسویه", "🪙", Gold, Modifier.weight(1f), onOpenFinance)
                FeatureTile("تالار افتخارات", "جام‌ها و رکوردها", "🏆", Coral, Modifier.weight(1f), onOpenTournament)
            }
        }
        item {
            Surface(
                color = Color(0xFF2A1048),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF70438C))
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🎖️", style = MaterialTheme.typography.headlineLarge)
                    Column {
                        Text("هر دست، یک خاطره؛ هر برد، یک افتخار", fontWeight = FontWeight.Bold)
                        Text("بازی‌ها، تیم‌ها و حساب‌ها روی همین دستگاه نگهداری می‌شوند.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayingCard(symbol: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier.size(width = 66.dp, height = 94.dp),
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFFFFFBF2),
        shadowElevation = 12.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD98A))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, color = color, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun FeatureTile(
    title: String, subtitle: String, emoji: String, accent: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2942)),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) { Text(emoji, style = MaterialTheme.typography.titleLarge) }
            Text(title, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
