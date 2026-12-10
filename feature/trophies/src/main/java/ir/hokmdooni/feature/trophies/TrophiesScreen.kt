package ir.hokmdooni.feature.trophies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.TrophyAwardEntity
import ir.hokmdooni.core.data.TrophyRepository
import kotlinx.coroutines.launch

private val trophyTypes = listOf("KOT" to "جام کُت", "HAKEM_KOT" to "جام حاکم‌کُت", "CARROT" to "جام هویج")
private fun trophyTitle(type: String) = trophyTypes.firstOrNull { it.first == type }?.second ?: "جام نامشخص"
private fun trophyEmoji(type: String) = when (type) {
    "KOT" -> "🏆"
    "HAKEM_KOT" -> "👑"
    "CARROT" -> "🥕"
    else -> "🎖️"
}

@Composable
fun TrophiesScreen(repository: TrophyRepository) {
    val awards by repository.awards.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<TrophyAwardEntity?>(null) }
    val shine = rememberInfiniteTransition(label = "trophy-shine")
    val trophyScale by shine.animateFloat(
        initialValue = 0.96f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "trophy-scale"
    )

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(58.dp).graphicsLayer { scaleX = trophyScale; scaleY = trophyScale }
                    .background(Brush.linearGradient(listOf(Color(0xFFFFE6A3), Color(0xFFB77A25))), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("🏆", style = MaterialTheme.typography.headlineLarge) }
            Column {
                Text("تالار افتخارات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("هر جام، داستان یک برد بزرگ است", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            trophyTypes.forEach { (type, title) ->
                val count = awards.count { it.type == type }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2942)),
                    border = BorderStroke(1.dp, Color(0xFF536681))
                ) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(trophyEmoji(type), style = MaterialTheme.typography.titleLarge)
                        Text(count.toString(), style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFFC857), fontWeight = FontWeight.Black)
                        Text(title, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ویترین جام‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Surface(color = Color(0xFF60491D), shape = CircleShape) {
                Text("${awards.size} افتخار", Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    color = Color(0xFFFFE3A0), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
        if (awards.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2942)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("🏆", style = MaterialTheme.typography.displayLarge)
                    Text("اولین جام منتظر قهرمانشه!", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    Text("با ثبت کُت، حاکم‌کُت یا نتیجه‌ی هویج، افتخارت اینجا نمایش داده می‌شود.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(awards, key = { it.id }) { award ->
                    TrophyAwardCard(
                        award = award,
                        onEdit = { editing = award },
                        onDelete = { scope.launch { repository.delete(award.id) } }
                    )
                }
            }
        }
    }

    editing?.let { award ->
        var selected by remember(award) { mutableStateOf(award.type) }
        var winnerName by remember(award) { mutableStateOf(award.teamName) }
        var opponentName by remember(award) { mutableStateOf(award.opponentName) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("ویرایش جام") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(winnerName, { winnerName = it }, label = { Text("تیم دریافت‌کننده جام") }, singleLine = true)
                OutlinedTextField(opponentName, { opponentName = it }, label = { Text("تیم مقابل") }, singleLine = true)
                trophyTypes.forEach { (type, title) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected == type, onClick = { selected = type })
                        Text(title)
                    }
                }
            } },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        repository.edit(award.copy(type = selected, teamName = winnerName.trim(), opponentName = opponentName.trim()))
                        editing = null
                    }
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun TrophyAwardCard(award: TrophyAwardEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    var visible by remember(award.id) { mutableStateOf(false) }
    LaunchedEffect(award.id) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(350)) + scaleIn(initialScale = 0.88f, animationSpec = tween(420)) +
            slideInVertically(initialOffsetY = { it / 4 }, animationSpec = tween(420))
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2942)),
            border = BorderStroke(1.dp, Color(0xFF3B506D))
        ) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(54.dp).background(
                        Brush.linearGradient(listOf(Color(0xFFFFE6A3), Color(0xFFB77A25))), RoundedCornerShape(17.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) { Text(trophyEmoji(award.type), style = MaterialTheme.typography.headlineMedium) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(trophyTitle(award.type), fontWeight = FontWeight.Black, color = Color(0xFFFFD477))
                    Text("قهرمان: ${award.teamName}", fontWeight = FontWeight.Bold)
                    Text("حریف: ${award.opponentName}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column {
                    TextButton(onClick = onEdit) { Text("ویرایش") }
                    TextButton(onClick = onDelete) { Text("حذف", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
