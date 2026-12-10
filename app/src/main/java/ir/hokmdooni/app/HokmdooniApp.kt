package ir.hokmdooni.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.PlayerRepository
import ir.hokmdooni.core.data.TeamListItem
import ir.hokmdooni.core.data.TeamRepository
import ir.hokmdooni.core.data.FinanceRepository
import ir.hokmdooni.core.data.TrophyRepository
import ir.hokmdooni.core.game.HokmHandType
import ir.hokmdooni.core.game.HokmMatchState
import ir.hokmdooni.core.game.HokmRules
import ir.hokmdooni.core.game.HokmTeam
import ir.hokmdooni.core.game.recordHand
import ir.hokmdooni.feature.home.HomeScreen
import ir.hokmdooni.feature.players.PlayersScreen
import ir.hokmdooni.feature.teams.TeamsScreen
import ir.hokmdooni.feature.finance.FinanceScreen
import ir.hokmdooni.feature.trophies.TrophiesScreen
import kotlinx.coroutines.launch
import java.util.UUID

private enum class Tab(val title: String, val icon: String) {
    HOME("خانه", "🏠"), GAME("بازی", "🃏"), PLAYERS("بازیکنان", "👥"),
    TEAMS("تیم‌ها", "🤝"), FINANCE("حساب‌وکتاب", "🪙"), TROPHIES("جام‌ها", "🏆"), UPDATE("بروزرسانی", "⬆️")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HokmdooniApp(playerRepository: PlayerRepository, teamRepository: TeamRepository, financeRepository: FinanceRepository, trophyRepository: TrophyRepository) {
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var match by remember { mutableStateOf(HokmMatchState()) }
    var matchAmount by remember { mutableStateOf("0") }
    var matchId by remember { mutableStateOf(UUID.randomUUID().toString()) }
    val scope = rememberCoroutineScope()
    val teams by teamRepository.teams.collectAsState(initial = emptyList())
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("حکم‌دونی", fontWeight = FontWeight.Black)
                        Text(selectedTab.title, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                })
            },
            bottomBar = {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(selected = selectedTab == tab, onClick = { selectedTab = tab },
                            icon = { Text(tab.icon) }, label = { Text(tab.title) })
                    }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 12.dp),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "main-navigation"
            ) { tab ->
                when (tab) {
                    Tab.HOME -> HomeScreen(
                        onStartGame = { match = HokmMatchState(); matchId = UUID.randomUUID().toString(); matchAmount = "0"; selectedTab = Tab.GAME },
                        onOpenPlayers = { selectedTab = Tab.PLAYERS },
                        onOpenTeams = { selectedTab = Tab.TEAMS },
                        onOpenFinance = { selectedTab = Tab.FINANCE },
                        onOpenTournament = { selectedTab = Tab.TROPHIES }
                    )
                    Tab.GAME -> GameScreen(
                        state = match,
                        teams = teams,
                        amount = matchAmount,
                        onAmountChange = { matchAmount = it },
                        onHandWon = { team, type, blueId, blueName, orangeId, orangeName ->
                            val next = match.recordHand(team, type, HokmRules())
                            match = next
                            scope.launch {
                                val winningId = if (team == HokmTeam.BLUE) blueId else orangeId
                                val losingId = if (team == HokmTeam.BLUE) orangeId else blueId
                                val winningName = if (team == HokmTeam.BLUE) blueName else orangeName
                                val losingName = if (team == HokmTeam.BLUE) orangeName else blueName
                                val handAwardId = "$matchId-hand-${next.handsPlayed}"
                                if (type == HokmHandType.KOT) trophyRepository.award(handAwardId, winningId, winningName, "KOT", losingId, losingName)
                                if (type == HokmHandType.HAKEM_KOT) trophyRepository.award(handAwardId, winningId, winningName, "HAKEM_KOT", losingId, losingName)
                                if (next.winner != null) {
                                    val winnerId = if (next.winner == HokmTeam.BLUE) blueId else orangeId
                                    val loserId = if (next.winner == HokmTeam.BLUE) orangeId else blueId
                                    val winnerName = if (next.winner == HokmTeam.BLUE) blueName else orangeName
                                    val loserName = if (next.winner == HokmTeam.BLUE) orangeName else blueName
                                    if ((next.blueScore == 7 && next.orangeScore == 0) || (next.orangeScore == 7 && next.blueScore == 0)) {
                                        trophyRepository.award("$matchId-carrot", loserId, loserName, "CARROT", winnerId, winnerName)
                                    }
                                    matchAmount.toLongOrNull()?.takeIf { it > 0 }?.let {
                                        financeRepository.settleMatch(matchId, winnerId, winnerName, loserId, loserName, it)
                                    }
                                }
                            }
                        },
                        onNewMatch = { match = HokmMatchState(); matchId = UUID.randomUUID().toString(); matchAmount = "0" }
                    )
                    Tab.PLAYERS -> PlayersScreen(playerRepository)
                    Tab.TEAMS -> TeamsScreen(teamRepository, playerRepository)
                    Tab.FINANCE -> FinanceScreen(financeRepository)
                    Tab.TROPHIES -> TrophiesScreen(trophyRepository)
                    Tab.UPDATE -> ReleaseUpdaterCard()
                }
            }
        }
    }
}

@Composable
private fun GameScreen(
    state: HokmMatchState,
    teams: List<TeamListItem>,
    amount: String,
    onAmountChange: (String) -> Unit,
    onHandWon: (HokmTeam, HokmHandType, Long, String, Long, String) -> Unit,
    onNewMatch: () -> Unit
) {
    var selectedHandType by remember { mutableStateOf(HokmHandType.SINGLE) }
    var blueTeamId by remember { mutableStateOf<Long?>(null) }
    var orangeTeamId by remember { mutableStateOf<Long?>(null) }
    var choosingSide by remember { mutableStateOf<HokmTeam?>(null) }
    LaunchedEffect(teams) {
        if (blueTeamId == null) blueTeamId = teams.getOrNull(0)?.id
        if (orangeTeamId == null) orangeTeamId = teams.firstOrNull { it.id != blueTeamId }?.id
        if (blueTeamId != null && teams.none { it.id == blueTeamId }) blueTeamId = teams.getOrNull(0)?.id
        if (orangeTeamId != null && teams.none { it.id == orangeTeamId }) orangeTeamId = teams.firstOrNull { it.id != blueTeamId }?.id
    }
    val blueTeam = teams.firstOrNull { it.id == blueTeamId }
    val orangeTeam = teams.firstOrNull { it.id == orangeTeamId }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (teams.size < 2) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("برای شروع بازی، دو تیم بساز.", fontWeight = FontWeight.Bold)
                    Text("هر تیم باید نام دلخواه و دو بازیکن داشته باشد.")
                    Button(onClick = onNewMatch) { Text("آماده‌سازی بازی") }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TeamChoiceCard("تیم اول", blueTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.BLUE }
                TeamChoiceCard("تیم دوم", orangeTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.ORANGE }
            }
            if (blueTeam != null && orangeTeam != null && blueTeam.id == orangeTeam.id) {
                Text("برای دو طرف بازی باید دو تیم متفاوت انتخاب کنی.", color = MaterialTheme.colorScheme.error)
            } else {
                Card(shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("امتیاز بازی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { onAmountChange(it.filter(Char::isDigit)) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("مبلغ کل بازی به تومان") },
                            supportingText = { Text(if (state.handsPlayed == 0) "مبلغ را پیش از شروع دست اول تعیین کن؛ بعد از آن ثابت می‌ماند." else "مبلغ بازی پس از شروع قابل تغییر نیست.") },
                            singleLine = true,
                            enabled = state.handsPlayed == 0
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ScorePanel(blueTeam?.name ?: "تیم اول", state.blueScore, "🔵", Modifier.weight(1f))
                            ScorePanel(orangeTeam?.name ?: "تیم دوم", state.orangeScore, "🟠", Modifier.weight(1f))
                        }
                        Text(
                            if (state.overtimeEnabled) "وقت اضافه: هدف ۸ امتیاز • نتیجه مساوی ۶–۶ شد"
                            else "هدف: ۷ امتیاز • دست‌های ثبت‌شده: ${state.handsPlayed}",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (state.winner == null) {
                    Text("نوع برد این دست را انتخاب کن", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HokmHandType.entries.forEach { type ->
                            FilterChip(selected = selectedHandType == type, onClick = { selectedHandType = type },
                                label = { Text("${type.title} · ${type.points}") })
                        }
                    }
                    Text("کدام تیم برنده شد؟", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(onClick = { onHandWon(HokmTeam.BLUE, selectedHandType, blueTeam!!.id, blueTeam.name, orangeTeam!!.id, orangeTeam.name) }, modifier = Modifier.fillMaxWidth(),
                        enabled = blueTeam != null && orangeTeam != null && blueTeam.id != orangeTeam.id && amount.toLongOrNull() != null && amount.toLong() > 0,
                        shape = RoundedCornerShape(18.dp)) {
                        Text("${blueTeam?.name ?: "تیم اول"} · ${selectedHandType.points} امتیاز", Modifier.padding(vertical = 7.dp))
                    }
                    Button(onClick = { onHandWon(HokmTeam.ORANGE, selectedHandType, blueTeam!!.id, blueTeam.name, orangeTeam!!.id, orangeTeam.name) }, modifier = Modifier.fillMaxWidth(),
                        enabled = blueTeam != null && orangeTeam != null && blueTeam.id != orangeTeam.id,
                        shape = RoundedCornerShape(18.dp)) {
                        Text("${orangeTeam?.name ?: "تیم دوم"} · ${selectedHandType.points} امتیاز", Modifier.padding(vertical = 7.dp))
                    }
                    Text("تک = ۱ امتیاز  •  کُت = ۲ امتیاز  •  حاکم‌کُتی = ۳ امتیاز",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } else {
                    val winnerName = if (state.winner == HokmTeam.BLUE) blueTeam?.name else orangeTeam?.name
                    PlaceholderScreen("${winnerName ?: "تیم برنده"} قهرمان شد! 🎉",
                        "بازی با نتیجه ${state.blueScore} به ${state.orangeScore} تمام شد.", "🏆")
                    Button(onClick = onNewMatch, modifier = Modifier.fillMaxWidth()) { Text("شروع بازی جدید") }
                }
            }
        }
    }

    if (choosingSide != null) {
        val side = choosingSide!!
        AlertDialog(
            onDismissRequest = { choosingSide = null },
            title = { Text(if (side == HokmTeam.BLUE) "انتخاب تیم اول" else "انتخاب تیم دوم") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    teams.filter { it.id != if (side == HokmTeam.BLUE) orangeTeamId else blueTeamId }.forEach { team ->
                        TextButton(onClick = {
                            if (side == HokmTeam.BLUE) blueTeamId = team.id else orangeTeamId = team.id
                            choosingSide = null
                        }, modifier = Modifier.fillMaxWidth()) { Text(team.name) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingSide = null }) { Text("بستن") } }
        )
    }
}

@Composable
private fun TeamChoiceCard(label: String, teamName: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(teamName, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("تغییر تیم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ScorePanel(name: String, score: Int, emoji: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(score.toString(), style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, emoji: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, style = MaterialTheme.typography.displayLarge)
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
