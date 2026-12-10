package ir.hokmdooni.feature.teams

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import ir.hokmdooni.core.data.TeamListItem
import ir.hokmdooni.core.data.TeamRepository
import kotlinx.coroutines.launch

@Composable
fun TeamsScreen(
    teamRepository: TeamRepository,
    playerRepository: PlayerRepository,
    openTeamId: Long? = null,
    onOpenTeamHandled: () -> Unit = {}
) {
    val teams by teamRepository.teams.collectAsState(initial = emptyList())
    val players by playerRepository.players.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selectedTeamId by remember { mutableStateOf<Long?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(openTeamId) {
        if (openTeamId != null) {
            selectedTeamId = openTeamId
            onOpenTeamHandled()
        }
    }
    val selectedTeam = teams.firstOrNull { it.id == selectedTeamId }

    if (selectedTeam != null) {
        TeamDetails(team = selectedTeam, onBack = { selectedTeamId = null }, onSave = { name, kot, hakim, carrot, hands, games ->
            scope.launch {
                try {
                    teamRepository.updateTeamStats(selectedTeam.id, name, kot, hakim, carrot, hands, games)
                    selectedTeamId = null
                } catch (e: Exception) { error = e.message ?: "ذخیره تغییرات انجام نشد." }
            }
        }, error = error)
    } else {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("تیم‌های قهرمانی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("${teams.size} تیم · آمار و افتخارات", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { error = null; showCreate = true }, enabled = players.size >= 2,
                    shape = RoundedCornerShape(15.dp)) { Text("ساخت تیم +") }
            }
            if (teams.isEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("🏆", style = MaterialTheme.typography.displayLarge)
                        Text("اولین تیم را بساز", fontWeight = FontWeight.Black)
                        Text("دو بازیکن انتخاب کن و تیم قهرمانی‌ات را بساز.")
                        Button(onClick = { showCreate = true }, enabled = players.size >= 2) { Text("ساخت تیم") }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(teams, key = { it.id }) { team ->
                        TeamStatsCard(team = team, onClick = { selectedTeamId = team.id })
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
}

@Composable
fun TeamStatsCard(team: TeamListItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Brush.linearGradient(listOf(Color(0xFFFFD86B), Color(0xFFE97828))), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center) { Text("🛡️", style = MaterialTheme.typography.headlineSmall) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(team.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text(team.memberNames, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("جزئیات ←", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                TrophyMini("🏆", "کُت", team.kotWins, Modifier.weight(1f))
                TrophyMini("👑", "حاکم‌کُت", team.hakimKotWins, Modifier.weight(1f))
                TrophyMini("🥕", "هویج", team.carrotWins, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("🃏", "دست برده", team.handsWon, Modifier.weight(1f))
                StatPill("🥇", "بازی برده", team.gamesWon, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TrophyMini(icon: String, title: String, count: Int, modifier: Modifier) {
    Column(modifier.background(Color(0xFF33204F), RoundedCornerShape(15.dp)).padding(vertical = 9.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(icon, style = MaterialTheme.typography.titleLarge)
        Text(count.toString(), color = Color(0xFFFFD36B), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
        Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = Color(0xFFE7D8FF))
    }
}

@Composable
private fun StatPill(icon: String, title: String, count: Int, modifier: Modifier) {
    Row(modifier.background(Color(0xFF45235C), RoundedCornerShape(14.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text(icon)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(count.toString(), color = Color(0xFFFFD36B), fontWeight = FontWeight.Black)
            Text(title, color = Color(0xFFE7D8FF), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun TeamDetails(team: TeamListItem, onBack: () -> Unit,
    onSave: (String, Int, Int, Int, Int, Int) -> Unit, error: String?) {
    var name by remember(team.id) { mutableStateOf(team.name) }
    var kot by remember(team.id) { mutableStateOf(team.kotWins.toString()) }
    var hakim by remember(team.id) { mutableStateOf(team.hakimKotWins.toString()) }
    var carrot by remember(team.id) { mutableStateOf(team.carrotWins.toString()) }
    var hands by remember(team.id) { mutableStateOf(team.handsWon.toString()) }
    var games by remember(team.id) { mutableStateOf(team.gamesWon.toString()) }
    Column(Modifier.fillMaxSize().padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("→ بازگشت به تیم‌ها") }
        Text("پرونده تیم", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        TeamStatsCard(team, onClick = {})
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ویرایش نام و آمار", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نام تیم") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatInput("🏆 کُت", kot, { kot = it }, Modifier.weight(1f))
                    StatInput("👑 حاکم‌کُت", hakim, { hakim = it }, Modifier.weight(1f))
                    StatInput("🥕 هویج", carrot, { carrot = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatInput("🃏 دست برده", hands, { hands = it }, Modifier.weight(1f))
                    StatInput("🥇 بازی برده", games, { games = it }, Modifier.weight(1f))
                }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    val values = listOf(kot, hakim, carrot, hands, games).map { it.toIntOrNull() }
                    if (values.all { it != null && it >= 0 } && name.isNotBlank())
                        onSave(name, values[0]!!, values[1]!!, values[2]!!, values[3]!!, values[4]!!)
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) { Text("ذخیره تغییرات") }
            }
        }
    }
}

@Composable
private fun StatInput(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(value, { onChange(it.filter(Char::isDigit)) }, modifier = modifier,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) }, singleLine = true)
}

@Composable
private fun CreateTeamDialog(players: List<PlayerEntity>, error: String?, onDismiss: () -> Unit, onCreate: (String, Long, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<Long?>(null) }
    var second by remember { mutableStateOf<Long?>(null) }
    var slot by remember { mutableIntStateOf(0) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("ساخت تیم جدید") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("نام دلخواه تیم") }, singleLine = true)
            OutlinedButton(onClick = { slot = 1 }, modifier = Modifier.fillMaxWidth()) {
                Text("بازیکن اول: ${players.firstOrNull { it.id == first }?.name ?: "انتخاب کن"}")
            }
            OutlinedButton(onClick = { slot = 2 }, modifier = Modifier.fillMaxWidth()) {
                Text("بازیکن دوم: ${players.firstOrNull { it.id == second }?.name ?: "انتخاب کن"}")
            }
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            if (slot != 0) players.filter { it.id != if (slot == 1) second else first }.forEach { player ->
                TextButton(onClick = { if (slot == 1) first = player.id else second = player.id; slot = 0 }) { Text(player.name) }
            }
        } },
        confirmButton = { Button(enabled = name.isNotBlank() && first != null && second != null,
            onClick = { onCreate(name, first!!, second!!) }) { Text("ذخیره تیم") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}
