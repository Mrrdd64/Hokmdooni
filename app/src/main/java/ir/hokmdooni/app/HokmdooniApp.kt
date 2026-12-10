package ir.hokmdooni.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
    TEAMS("تیم‌ها", "🤝"), FINANCE("حساب‌وکتاب", "🪙"), TROPHIES("جام‌ها", "🏆"), UPDATE("بروزرسانی", "⬆️"), MORE("بیشتر", "☰")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HokmdooniApp(playerRepository: PlayerRepository, teamRepository: TeamRepository, financeRepository: FinanceRepository, trophyRepository: TrophyRepository) {
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var teamToOpen by remember { mutableStateOf<Long?>(null) }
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
                    listOf(Tab.HOME, Tab.GAME, Tab.PLAYERS, Tab.MORE).forEach { tab ->
                        NavigationBarItem(selected = if (tab == Tab.MORE) selectedTab in listOf(Tab.MORE, Tab.TEAMS, Tab.FINANCE, Tab.TROPHIES, Tab.UPDATE) else selectedTab == tab, onClick = { selectedTab = tab },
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
                                teamRepository.recordHandWon(winningId)
                                val handAwardId = "$matchId-hand-${next.handsPlayed}"
                                if (type == HokmHandType.KOT) trophyRepository.award(handAwardId, winningId, winningName, "KOT", losingId, losingName)
                                if (type == HokmHandType.HAKEM_KOT) trophyRepository.award(handAwardId, winningId, winningName, "HAKEM_KOT", losingId, losingName)
                                if (next.winner != null) {
                                    val winnerId = if (next.winner == HokmTeam.BLUE) blueId else orangeId
                                    val loserId = if (next.winner == HokmTeam.BLUE) orangeId else blueId
                                    val winnerName = if (next.winner == HokmTeam.BLUE) blueName else orangeName
                                    teamRepository.recordGameWon(winnerId)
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
                    Tab.TEAMS -> TeamsScreen(teamRepository, playerRepository, openTeamId = teamToOpen, onOpenTeamHandled = { teamToOpen = null })
                    Tab.FINANCE -> FinanceScreen(financeRepository)
                    Tab.TROPHIES -> TrophiesScreen(trophyRepository, teamRepository, onTeamClick = { teamToOpen = it; selectedTab = Tab.TEAMS })
                    Tab.UPDATE -> ReleaseUpdaterCard()
                    Tab.MORE -> MoreScreen(
                        onTeams = { selectedTab = Tab.TEAMS },
                        onFinance = { selectedTab = Tab.FINANCE },
                        onTrophies = { selectedTab = Tab.TROPHIES },
                        onUpdate = { selectedTab = Tab.UPDATE }
                    )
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
    var celebration by remember { mutableStateOf(CelebrationKind.NONE) }
    var celebrationWinnerName by remember { mutableStateOf("") }
    LaunchedEffect(teams) {
        if (blueTeamId == null) blueTeamId = teams.getOrNull(0)?.id
        if (orangeTeamId == null) orangeTeamId = teams.firstOrNull { it.id != blueTeamId }?.id
        if (blueTeamId != null && teams.none { it.id == blueTeamId }) blueTeamId = teams.getOrNull(0)?.id
        if (orangeTeamId != null && teams.none { it.id == orangeTeamId }) orangeTeamId = teams.firstOrNull { it.id != blueTeamId }?.id
    }
    val blueTeam = teams.firstOrNull { it.id == blueTeamId }
    val orangeTeam = teams.firstOrNull { it.id == orangeTeamId }
    val validTeams = blueTeam != null && orangeTeam != null && blueTeam.id != orangeTeam.id
    val validAmount = amount.toLongOrNull()?.let { it > 0 } == true
    LaunchedEffect(state.winner) {
        if (state.winner != null) {
            celebrationWinnerName = if (state.winner == HokmTeam.BLUE) blueTeam?.name.orEmpty() else orangeTeam?.name.orEmpty()
            celebration = CelebrationKind.MATCH
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("ثبت نتیجه بازی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("چهار نفر، دو تیم، یک رقابت دوستانه", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
            Surface(color = Color(0xFFFFE6B8), shape = RoundedCornerShape(50)) {
                Text("دست " + (state.handsPlayed + 1), Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    color = Color(0xFF70420C), fontWeight = FontWeight.Bold)
            }
        }
        if (teams.size < 2) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF123F35))) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🃏", style = MaterialTheme.typography.displayLarge)
                    Text("میز هنوز آماده نیست", color = Color.White, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black)
                    Text("اول دو تیم دونفره بساز تا بازی شروع شود.", color = Color(0xFFD8EEE4))
                    Button(onClick = onNewMatch) { Text("آماده‌سازی بازی") }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TeamChoiceCard("تیم آبی", blueTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.BLUE }
                TeamChoiceCard("تیم نارنجی", orangeTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.ORANGE }
            }
            if (!validTeams) {
                Text("برای دو سمت میز، دو تیم متفاوت انتخاب کن.", color = MaterialTheme.colorScheme.error)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ScorePanel(blueTeam!!.name, state.blueScore, Color(0xFF3198F2), Modifier.weight(1f),
                        if (state.overtimeEnabled) 8 else 7)
                    ScorePanel(orangeTeam!!.name, state.orangeScore, Color(0xFFFF9348), Modifier.weight(1f),
                        if (state.overtimeEnabled) 8 else 7)
                }
                Surface(color = Color(0xFFF4EBDD), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("🎯  هدف بازی", color = Color(0xFF5C4630), fontWeight = FontWeight.Bold)
                        Text(if (state.overtimeEnabled) "۸ امتیاز · وقت اضافه" else "۷ امتیاز · " + state.handsPlayed + " دست ثبت‌شده",
                            color = Color(0xFF5C4630), style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (state.winner == null) {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), tonalElevation = 2.dp) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("نوع برد این دست", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            HandTypeSelector(selected = selectedHandType, onSelect = { selectedHandType = it })
                            OutlinedTextField(
                                value = amount,
                                onValueChange = { onAmountChange(it.filter(Char::isDigit)) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("مبلغ کل بازی به تومان") },
                                supportingText = { Text(if (state.handsPlayed == 0) "مبلغ را قبل از دست اول تعیین کن؛ بعداً ثابت می‌ماند." else "مبلغ این بازی ثابت است.") },
                                singleLine = true, enabled = state.handsPlayed == 0
                            )
                            Text("کدام تیم این دست را برد؟", fontWeight = FontWeight.Bold)
                            WinnerTeamButton(blueTeam!!.name, Color(0xFF39A9F5), validTeams && validAmount) {
                                celebrationWinnerName = blueTeam!!.name
                                celebration = when (selectedHandType) {
                                    HokmHandType.SINGLE -> CelebrationKind.HAND
                                    HokmHandType.KOT -> CelebrationKind.KOT
                                    HokmHandType.HAKEM_KOT -> CelebrationKind.HAKEM_KOT
                                }
                                onHandWon(HokmTeam.BLUE, selectedHandType, blueTeam!!.id, blueTeam!!.name, orangeTeam!!.id, orangeTeam!!.name)
                            }
                            WinnerTeamButton(orangeTeam!!.name, Color(0xFFFF9748), validTeams && validAmount) {
                                celebrationWinnerName = orangeTeam!!.name
                                celebration = when (selectedHandType) {
                                    HokmHandType.SINGLE -> CelebrationKind.HAND
                                    HokmHandType.KOT -> CelebrationKind.KOT
                                    HokmHandType.HAKEM_KOT -> CelebrationKind.HAKEM_KOT
                                }
                                onHandWon(HokmTeam.ORANGE, selectedHandType, blueTeam!!.id, blueTeam!!.name, orangeTeam!!.id, orangeTeam!!.name)
                            }
                            Text("تک = ۱  ·  کُت = ۲  ·  حاکم‌کُتی = ۳ امتیاز",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    val winnerName = if (state.winner == HokmTeam.BLUE) blueTeam?.name else orangeTeam?.name
                    VictoryPanel(winnerName ?: "تیم برنده", state.blueScore, state.orangeScore, onNewMatch)
                }
            }
        }
    }
    if (celebration != CelebrationKind.NONE) {
        GameCelebrationOverlay(celebration, celebrationWinnerName) { celebration = CelebrationKind.NONE }
    }
    if (choosingSide != null) {
        val side = choosingSide!!
        AlertDialog(
            onDismissRequest = { choosingSide = null },
            title = { Text(if (side == HokmTeam.BLUE) "انتخاب تیم آبی" else "انتخاب تیم نارنجی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    teams.filter { it.id != if (side == HokmTeam.BLUE) orangeTeamId else blueTeamId }.forEach { team ->
                        TextButton(onClick = {
                            if (side == HokmTeam.BLUE) blueTeamId = team.id else orangeTeamId = team.id
                            choosingSide = null
                        }, modifier = Modifier.fillMaxWidth()) { Text(team.name + "  ·  " + team.memberNames) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingSide = null }) { Text("بستن") } }
        )
    }
}

@Composable
private fun GameTable(bluePlayers: List<String>, orangePlayers: List<String>, handsPlayed: Int,
    lastWinner: HokmTeam?, lastPoints: Int) {
    val pulse by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (handsPlayed % 2 == 0) 1f else 1.07f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.45f), label = "card-pulse")
    val cardTilt by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (handsPlayed % 2 == 0) -3f else 3f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.4f), label = "card-tilt")
    Box(Modifier.fillMaxWidth().height(342.dp).clip(RoundedCornerShape(34.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFF17634C), Color(0xFF0B4034), Color(0xFF082F29))))
        .border(2.dp, Color(0xFFC9A96A), RoundedCornerShape(34.dp))) {
        Box(Modifier.fillMaxWidth().padding(12.dp).height(318.dp).border(1.dp, Color(0x66D9BD83), RoundedCornerShape(27.dp)))
        Column(Modifier.align(Alignment.TopCenter).padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PlayerSeat(bluePlayers.getOrNull(0) ?: "بازیکن اول", "آبی", Color(0xFF8ACBFF))
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PlayerSeat(bluePlayers.getOrNull(1) ?: "بازیکن دوم", "آبی", Color(0xFF8ACBFF))
        }
        Column(Modifier.align(Alignment.CenterStart).padding(start = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PlayerSeat(orangePlayers.getOrNull(0) ?: "بازیکن سوم", "نارنجی", Color(0xFFFFB36F))
        }
        Column(Modifier.align(Alignment.CenterEnd).padding(end = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PlayerSeat(orangePlayers.getOrNull(1) ?: "بازیکن چهارم", "نارنجی", Color(0xFFFFB36F))
        }
        Column(Modifier.align(Alignment.Center).graphicsLayer { scaleX = pulse; scaleY = pulse; rotationZ = cardTilt },
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy((-18).dp)) {
                TableCardBack(-13f, 7.dp)
                TableCardBack(0f, 0.dp)
                TableCardBack(13f, 7.dp)
            }
            androidx.compose.animation.AnimatedContent(targetState = handsPlayed,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.7f)) togetherWith
                        (androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically { -it / 3 })
                }, label = "hand-counter") { count ->
                Surface(color = Color(0xCC082B24), shape = RoundedCornerShape(50)) {
                    Text(if (count == 0) "حکم‌دونی" else "دست " + count + " ثبت شد",
                        Modifier.padding(horizontal = 13.dp, vertical = 6.dp), color = Color(0xFFFFE7B2),
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("♠   ♥   ♦   ♣", Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp),
            color = Color(0x55FFFFFF), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PlayerSeat(name: String, team: String, accent: Color) {
    Surface(color = Color(0xDD062F28), shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.7f))) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("●", color = accent, style = MaterialTheme.typography.labelSmall)
            Column {
                Text(name, color = Color.White, style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold, maxLines = 1)
                Text(team, color = accent, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun TableCardBack(rotation: Float, offsetY: androidx.compose.ui.unit.Dp) {
    Surface(Modifier.padding(top = offsetY).size(width = 48.dp, height = 68.dp).graphicsLayer { rotationZ = rotation },
        shape = RoundedCornerShape(8.dp), color = Color(0xFFFCF5E8), shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD5B878))) {
        Box(Modifier.padding(4.dp).border(1.dp, Color(0xFFB88C49), RoundedCornerShape(5.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF194C43), Color(0xFF0B332D))), RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✦", color = Color(0xFFE5C77E), style = MaterialTheme.typography.titleLarge)
                Text("ح", color = Color(0xFFE5C77E), fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun TeamChoiceCard(label: String, teamName: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(teamName, fontWeight = FontWeight.Black, maxLines = 1)
            Text("تغییر تیم  ↻", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ScorePanel(name: String, score: Int, accent: Color, modifier: Modifier = Modifier, target: Int) {
    val animatedScore by androidx.compose.animation.core.animateIntAsState(score,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.55f), label = "score-counter")
    Card(modifier = modifier, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
                Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text(animatedScore.toString(), style = MaterialTheme.typography.displayMedium, color = accent, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(target) { index ->
                    Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50))
                        .background(if (index < score) accent else accent.copy(alpha = 0.15f)))
                }
            }
            Text("از " + target + " امتیاز", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VictoryPanel(name: String, blueScore: Int, orangeScore: Int, onNewMatch: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    androidx.compose.animation.AnimatedVisibility(visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.82f)) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF123F35))) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🏆", style = MaterialTheme.typography.displayLarge)
                Text("قهرمان میز!", color = Color(0xFFFFD98A), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black)
                Text(name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("نتیجه نهایی  " + blueScore + "  ـ  " + orangeScore, color = Color(0xFFD6E9E0))
                Button(onClick = onNewMatch, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC45B),
                    contentColor = Color(0xFF51320B))) { Text("شروع یک بازی تازه", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun MoreScreen(onTeams: () -> Unit, onFinance: () -> Unit, onTrophies: () -> Unit, onUpdate: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("بخش‌های همراه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text("مدیریت میز، حساب‌ها و افتخارات بازی", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("تیم‌ها", "ساخت و مدیریت زوج‌ها", "🤝", Color(0xFF178A70), Modifier.weight(1f), onTeams)
            MoreTile("حساب‌وکتاب", "طلب، بدهی و تسویه", "🪙", Color(0xFFC18A2C), Modifier.weight(1f), onFinance)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("جام‌ها", "کُت، حاکم‌کُت و هویج", "🏆", Color(0xFFB94D70), Modifier.weight(1f), onTrophies)
            MoreTile("بروزرسانی", "دریافت نسخه جدید", "⬆️", Color(0xFF5376C9), Modifier.weight(1f), onUpdate)
        }
        Surface(color = Color(0xFF123F35), shape = RoundedCornerShape(24.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🃏", style = MaterialTheme.typography.displaySmall)
                Column {
                    Text("حکم‌دونی؛ دورهمی ادامه دارد", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("اطلاعات بازی‌ها روی همین دستگاه نگهداری می‌شود.", color = Color(0xFFD8EEE4),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun MoreTile(title: String, subtitle: String, emoji: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(142.dp), onClick = onClick, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) { Text(emoji, style = MaterialTheme.typography.titleLarge) }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.Black)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
