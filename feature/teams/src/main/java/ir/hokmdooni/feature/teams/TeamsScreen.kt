package ir.hokmdooni.feature.teams

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import ir.hokmdooni.core.data.TeamListItem
import ir.hokmdooni.core.data.TeamRepository
import kotlinx.coroutines.launch

@Composable
fun TeamsScreen(teamRepository: TeamRepository, playerRepository: PlayerRepository) {
    val teams by teamRepository.teams.collectAsState(initial = emptyList())
    val players by playerRepository.players.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(Color(0xFF69D8B8), Color(0xFF247C6B))), RoundedCornerShape(17.dp)),
                    contentAlignment = Alignment.Center) { Text("🛡️", style = MaterialTheme.typography.headlineMedium) }
                Column {
                    Text("تیم‌های قهرمانی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("${teams.size} تیم · هر تیم دو بازیکن", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Button(onClick = { error = null; showCreate = true }, enabled = players.size >= 2,
                shape = RoundedCornerShape(15.dp)) { Text("ساخت تیم +") }
        }
        Surface(color = Color(0xFF1B2942), shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF354A67))) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🤝", style = MaterialTheme.typography.headlineMedium)
                Column {
                    Text("دو نفر، یک تیم", fontWeight = FontWeight.Bold)
                    Text("هر بازیکن فقط می‌تواند عضو یک تیم باشد.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (players.size < 2) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF263753)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎭  اول بازیکن‌ها را معرفی کن", fontWeight = FontWeight.Black)
                    Text("برای ساخت تیم، ابتدا حداقل دو بازیکن ثبت کن؛ بعد نام تیم و دو عضو را انتخاب کن.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (teams.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF263753)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🏅", style = MaterialTheme.typography.displayMedium)
                    Text("اولین تیم را بساز", fontWeight = FontWeight.Black)
                    Text("یک نام انتخاب کن و دو بازیکن را کنار هم قرار بده.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { showCreate = true }) { Text("ساخت اولین تیم") }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(teams, key = { it.id }) { team ->
                    TeamCard(team) { scope.launch { teamRepository.deleteTeam(team.id) } }
                }
            }
        }
    }
    if (showCreate) {
        CreateTeamDialog(players, error,
            onDismiss = { showCreate = false; error = null },
            onCreate = { name, p1, p2 -> scope.launch {
                try { teamRepository.createTeam(name, p1, p2); showCreate = false; error = null }
                catch (e: Exception) { error = e.message ?: "ساخت تیم انجام نشد." }
            } })
    }
}

@Composable
private fun CreateTeamDialog(players: List<PlayerEntity>, error: String?, onDismiss: () -> Unit, onCreate: (String, Long, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<Long?>(null) }
    var second by remember { mutableStateOf<Long?>(null) }
    var slot by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ساخت تیم جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("نام دلخواه تیم") },
                    placeholder = { Text("مثلاً شاهین، باران، رفقا...") }, singleLine = true)
                OutlinedButton(onClick = { slot = 1 }, modifier = Modifier.fillMaxWidth()) {
                    Text("بازیکن اول: ${players.firstOrNull { it.id == first }?.name ?: "انتخاب کن"}")
                }
                OutlinedButton(onClick = { slot = 2 }, modifier = Modifier.fillMaxWidth()) {
                    Text("بازیکن دوم: ${players.firstOrNull { it.id == second }?.name ?: "انتخاب کن"}")
                }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
                if (slot != 0) {
                    Text(if (slot == 1) "انتخاب بازیکن اول" else "انتخاب بازیکن دوم", fontWeight = FontWeight.Bold)
                    players.filter { it.id != if (slot == 1) second else first }.forEach { player ->
                        TextButton(onClick = { if (slot == 1) first = player.id else second = player.id; slot = 0 }) { Text(player.name) }
                    }
                }
            }
        },
        confirmButton = { Button(enabled = name.trim().isNotEmpty() && first != null && second != null,
            onClick = { onCreate(name, first!!, second!!) }) { Text("ذخیره تیم") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun TeamCard(team: TeamListItem, onDelete: () -> Unit) {
    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2942)),
        border = BorderStroke(1.dp, Color(0xFF354A67)), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(50.dp).background(Brush.linearGradient(listOf(Color(0xFF3B9C86), Color(0xFF205D55))), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center) { Text("🤝", style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(team.name, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                Text(team.memberNames, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDelete) { Text("حذف", color = MaterialTheme.colorScheme.error) }
        }
    }
}
