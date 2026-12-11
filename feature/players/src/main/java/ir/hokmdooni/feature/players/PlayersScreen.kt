package ir.hokmdooni.feature.players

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.PlayerEntity
import ir.hokmdooni.core.data.PlayerRepository
import ir.hokmdooni.designsystem.HokmIcon
import ir.hokmdooni.designsystem.HokmIconImage
import ir.hokmdooni.designsystem.HokmPalette
import kotlinx.coroutines.launch

@Composable
fun PlayersScreen(repository: PlayerRepository) {
    val players by repository.players.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var playerName by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(Color(0xFF76C4FF), Color(0xFF3477C5))), RoundedCornerShape(17.dp)),
                    contentAlignment = Alignment.Center) { HokmIconImage(HokmIcon.Players, 36.dp) }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("باشگاه بازیکنان", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("${players.size} بازیکن ثبت‌شده", style = MaterialTheme.typography.bodySmall,
                        color = HokmPalette.Muted)
                }
            }
            Button(onClick = { showAddDialog = true }, shape = RoundedCornerShape(15.dp)) { Text("افزودن +") }
        }

        Surface(color = HokmPalette.Panel, shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.5f))) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HokmIconImage(HokmIcon.Teams, 32.dp)
                Column {
                    Text("ترکیب تیم‌های قهرمانی", fontWeight = FontWeight.Bold)
                    Text("بازیکنان را ثبت کن تا بتوانی زوج‌های دونفره بسازی.",
                        color = HokmPalette.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (players.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = HokmPalette.PanelRaised)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    HokmIconImage(HokmIcon.Players, 64.dp)
                    Text("جای قهرمان‌ها خالیه!", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    Text("اسم دوستانت را اضافه کن تا برای ساخت تیم و ثبت بازی آماده باشند.",
                        color = HokmPalette.Muted)
                    Button(onClick = { showAddDialog = true }) { Text("ثبت اولین بازیکن") }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(players, key = { it.id }) { player ->
                    PlayerRow(player) { scope.launch { repository.removePlayer(player.id) } }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("بازیکن جدید") },
            text = {
                OutlinedTextField(playerName, { playerName = it }, label = { Text("نام بازیکن") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(enabled = playerName.trim().isNotEmpty() && playerName.trim().length <= 40, onClick = {
                    val value = playerName
                    scope.launch { repository.addPlayer(value); playerName = ""; showAddDialog = false }
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false; playerName = "" }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun PlayerRow(player: PlayerEntity, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
        border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).background(Brush.linearGradient(listOf(HokmPalette.Blue, HokmPalette.BlueDeep)), CircleShape),
                contentAlignment = Alignment.Center) {
                Text(player.name.trim().take(1), color = Color.White, fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.weight(1f)) {
                Text(player.name, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                Text("عضو باشگاه حکم‌دونی", style = MaterialTheme.typography.labelSmall,
                    color = HokmPalette.Muted)
            }
            TextButton(onClick = onDelete) { Text("حذف", color = MaterialTheme.colorScheme.error) }
        }
    }
}
