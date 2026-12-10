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

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTournament: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "card-float")
    val tilt by transition.animateFloat(
        initialValue = -4f, targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "card-tilt"
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("سلام، آماده‌ای؟ 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("یک دورهمی خوب، با یک دست حکم شروع می‌شود!", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(218.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFF713E), Color(0xFFFF9D45), Color(0xFFEF4F78))))
                    .padding(22.dp)
            ) {
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(0.68f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                        Text("بازی چهارنفره", Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("حکم‌دونی؛\nنوبت توئه!", color = Color.White,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text("دو تیم، چهار بازیکن، تا امتیاز ۷", color = Color.White.copy(alpha = 0.9f))
                    Button(onClick = onStartGame, colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White, contentColor = Color(0xFFDF542C))) {
                        Text("شروع بازی  ←", fontWeight = FontWeight.Bold)
                    }
                }
                Row(Modifier.align(Alignment.CenterEnd).graphicsLayer { rotationZ = tilt },
                    horizontalArrangement = Arrangement.spacedBy((-24).dp)) {
                    PlayingCard("♠", Color(0xFF5542A8), Modifier.padding(top = 22.dp))
                    PlayingCard("♥", Color(0xFFE83F63), Modifier.padding(bottom = 22.dp))
                }
            }
        }
        item {
            Text("همراه بازی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("همه چیز برای یک رقابت دوستانه", color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("بازیکنان", "پروفایل و آمار", "👥", Color(0xFF7057E8), Modifier.weight(1f), onOpenPlayers)
                FeatureTile("تیم‌ها", "زوج‌های بازی", "🤝", Color(0xFF16A58F), Modifier.weight(1f), onOpenTeams)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("حساب‌وکتاب", "طلب و بدهی", "🪙", Color(0xFFE6A32E), Modifier.weight(1f), onOpenFinance)
                FeatureTile("جام مسابقات", "رقابت و قهرمانی", "🏆", Color(0xFFEB5D82), Modifier.weight(1f), onOpenTournament)
            }
        }
        item {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("✨", style = MaterialTheme.typography.headlineMedium)
                    Column {
                        Text("بازی، رفاقت، رقابت", fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("اطلاعات بازی و حساب‌ها در بخش‌های جداگانه مدیریت می‌شوند.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PlayingCard(symbol: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier.size(width = 76.dp, height = 112.dp), shape = RoundedCornerShape(17.dp),
        color = Color.White, shadowElevation = 10.dp) {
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
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center) { Text(emoji) }
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
