package ir.hokmdooni.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import ir.hokmdooni.designsystem.HokmIcon
import ir.hokmdooni.designsystem.HokmIconImage
import ir.hokmdooni.designsystem.HokmPalette
import ir.hokmdooni.feature.home.HomeScreen
import ir.hokmdooni.feature.players.PlayersScreen
import ir.hokmdooni.feature.teams.TeamsScreen
import ir.hokmdooni.feature.finance.FinanceScreen
import ir.hokmdooni.feature.trophies.TrophiesScreen
import kotlinx.coroutines.launch
import java.util.UUID

private enum class Tab(val title: String, val icon: HokmIcon) {
    HOME("خانه", HokmIcon.Home),
    GAME("بازی", HokmIcon.Game),
    PLAYERS("بازیکنان", HokmIcon.Players),
    TEAMS("تیم‌ها", HokmIcon.Teams),
    FINANCE("حساب‌وکتاب", HokmIcon.Coin),
    TROPHIES("جام‌ها", HokmIcon.Trophy),
    UPDATE("بروزرسانی", HokmIcon.Update),
    MORE("بیشتر", HokmIcon.More)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HokmdooniApp(
    playerRepository: PlayerRepository,
    teamRepository: TeamRepository,
    financeRepository: FinanceRepository,
    trophyRepository: TrophyRepository
) {
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var teamToOpen by remember { mutableStateOf<Long?>(null) }
    var match by remember { mutableStateOf(HokmMatchState()) }
    var matchAmount by remember { mutableStateOf("0") }
    var matchId by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var celebration by remember { mutableStateOf<Celebration?>(null) }
    val scope = rememberCoroutineScope()
    val teams by teamRepository.teams.collectAsState(initial = emptyList())

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(HokmPalette.Night, HokmPalette.NightDeep))
        )) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                                Box(
                                    Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(HokmPalette.Gold, HokmPalette.Orange))),
                                    contentAlignment = Alignment.Center
                                ) { HokmIconImage(HokmIcon.Crown, 27.dp) }
                                Column {
                                    Text("حکم‌دونی", fontWeight = FontWeight.Black)
                                    Text(selectedTab.title, style = MaterialTheme.typography.labelSmall,
                                        color = HokmPalette.Muted)
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = HokmPalette.Panel) {
                        listOf(Tab.HOME, Tab.GAME, Tab.PLAYERS, Tab.MORE).forEach { tab ->
                            val moreSet = listOf(Tab.MORE, Tab.TEAMS, Tab.FINANCE, Tab.TROPHIES, Tab.UPDATE)
                            NavigationBarItem(
                                selected = if (tab == Tab.MORE) selectedTab in moreSet else selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { HokmIconImage(tab.icon, 26.dp) },
                                label = { Text(tab.title) }
                            )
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
                            onStartGame = {
                                match = HokmMatchState(); matchId = UUID.randomUUID().toString()
                                matchAmount = "0"; selectedTab = Tab.GAME
                            },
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
                                val winningName = if (team == HokmTeam.BLUE) blueName else orangeName
                                celebration = if (next.winner != null) {
                                    Celebration(
                                        id = System.nanoTime(), kind = CelebrationKind.GAME,
                                        teamName = if (next.winner == HokmTeam.BLUE) blueName else orangeName,
                                        blueScore = next.blueScore, orangeScore = next.orangeScore
                                    )
                                } else {
                                    Celebration(
                                        id = System.nanoTime(),
                                        kind = when (type) {
                                            HokmHandType.SINGLE -> CelebrationKind.HAND
                                            HokmHandType.KOT -> CelebrationKind.KOT
                                            HokmHandType.HAKEM_KOT -> CelebrationKind.HAKEM
                                        },
                                        teamName = winningName,
                                        blueScore = next.blueScore, orangeScore = next.orangeScore
                                    )
                                }
                                scope.launch {
                                    val winningId = if (team == HokmTeam.BLUE) blueId else orangeId
                                    val losingId = if (team == HokmTeam.BLUE) orangeId else blueId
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
                            onNewMatch = {
                                match = HokmMatchState(); matchId = UUID.randomUUID().toString(); matchAmount = "0"
                            }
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

            celebration?.let { current ->
                CelebrationOverlay(
                    celebration = current,
                    onDismiss = { celebration = null },
                    onNewMatch = {
                        match = HokmMatchState(); matchId = UUID.randomUUID().toString()
                        matchAmount = "0"; celebration = null
                    }
                )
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
    val validTeams = blueTeam != null && orangeTeam != null && blueTeam.id != orangeTeam.id
    val validAmount = amount.toLongOrNull()?.let { it > 0 } == true

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("ثبت نتیجه بازی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("چهار نفر، دو تیم، یک رقابت دوستانه", color = HokmPalette.Muted,
                    style = MaterialTheme.typography.bodySmall)
            }
            Surface(color = HokmPalette.Gold.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                Text("دست " + (state.handsPlayed + 1), Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    color = HokmPalette.Gold, fontWeight = FontWeight.Bold)
            }
        }
        if (teams.size < 2) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HokmIconImage(HokmIcon.Game, 72.dp)
                    Text("میز هنوز آماده نیست", color = Color.White, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black)
                    Text("اول دو تیم دونفره بساز تا بازی شروع شود.", color = HokmPalette.Muted)
                    Button(onClick = onNewMatch) { Text("آماده‌سازی بازی") }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TeamChoiceCard("تیم آبی", blueTeam?.name ?: "انتخاب تیم", HokmPalette.Blue, Modifier.weight(1f)) { choosingSide = HokmTeam.BLUE }
                TeamChoiceCard("تیم نارنجی", orangeTeam?.name ?: "انتخاب تیم", HokmPalette.Orange, Modifier.weight(1f)) { choosingSide = HokmTeam.ORANGE }
            }
            if (!validTeams) {
                Text("برای دو سمت میز، دو تیم متفاوت انتخاب کن.", color = MaterialTheme.colorScheme.error)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ScorePanel(blueTeam!!.name, state.blueScore, HokmPalette.Blue, Modifier.weight(1f),
                        if (state.overtimeEnabled) 8 else 7)
                    ScorePanel(orangeTeam!!.name, state.orangeScore, HokmPalette.Orange, Modifier.weight(1f),
                        if (state.overtimeEnabled) 8 else 7)
                }
                Surface(color = HokmPalette.PanelRaised, shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            HokmIconImage(HokmIcon.Crown, 22.dp)
                            Text("هدف بازی", color = HokmPalette.Ink, fontWeight = FontWeight.Bold)
                        }
                        Text(if (state.overtimeEnabled) "۸ امتیاز · وقت اضافه" else "۷ امتیاز · " + state.handsPlayed + " دست ثبت‌شده",
                            color = HokmPalette.Muted, style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (state.winner == null) {
                    Surface(color = HokmPalette.Panel, shape = RoundedCornerShape(24.dp), tonalElevation = 2.dp) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("نوع برد این دست", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                HokmHandType.entries.forEach { type ->
                                    HandTypeOption(
                                        type = type,
                                        selected = selectedHandType == type,
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedHandType = type }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = amount,
                                onValueChange = { onAmountChange(it.filter(Char::isDigit)) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("مبلغ کل بازی به تومان") },
                                supportingText = { Text(if (state.handsPlayed == 0) "مبلغ را قبل از دست اول تعیین کن؛ بعداً ثابت می‌ماند." else "مبلغ این بازی ثابت است.") },
                                singleLine = true, enabled = state.handsPlayed == 0
                            )
                            Text("کدام تیم این دست را برد؟", fontWeight = FontWeight.Bold)
                            TeamWinButton(
                                teamName = blueTeam.name,
                                points = selectedHandType.points,
                                accent = HokmPalette.Blue,
                                container = HokmPalette.BlueDeep,
                                enabled = validTeams && validAmount
                            ) {
                                onHandWon(HokmTeam.BLUE, selectedHandType, blueTeam.id, blueTeam.name, orangeTeam.id, orangeTeam.name)
                            }
                            TeamWinButton(
                                teamName = orangeTeam.name,
                                points = selectedHandType.points,
                                accent = HokmPalette.Orange,
                                container = HokmPalette.OrangeDeep,
                                enabled = validTeams && validAmount
                            ) {
                                onHandWon(HokmTeam.ORANGE, selectedHandType, blueTeam.id, blueTeam.name, orangeTeam.id, orangeTeam.name)
                            }
                            Text("تک = ۱  ·  کُت = ۲  ·  حاکم‌کُتی = ۳ امتیاز",
                                color = HokmPalette.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    val winnerName = if (state.winner == HokmTeam.BLUE) blueTeam?.name else orangeTeam?.name
                    VictoryPanel(winnerName ?: "تیم برنده", state.blueScore, state.orangeScore, onNewMatch)
                }
            }
        }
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
private fun TeamChoiceCard(label: String, teamName: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = HokmPalette.Muted)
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
        colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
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
            Text("از " + target + " امتیاز", style = MaterialTheme.typography.labelSmall, color = HokmPalette.Muted)
        }
    }
}

@Composable
private fun VictoryPanel(name: String, blueScore: Int, orangeScore: Int, onNewMatch: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    androidx.compose.animation.AnimatedVisibility(visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.82f)) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
            border = BorderStroke(1.dp, HokmPalette.Gold.copy(alpha = 0.55f))) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HokmIconImage(HokmIcon.Trophy, 92.dp)
                Text("قهرمان میز!", color = HokmPalette.GoldSoft, style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black)
                Text(name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("نتیجه نهایی  " + blueScore + "  ـ  " + orangeScore, color = HokmPalette.Muted)
                Button(onClick = onNewMatch, colors = ButtonDefaults.buttonColors(containerColor = HokmPalette.Gold,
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
            Text("مدیریت میز، حساب‌ها و افتخارات بازی", color = HokmPalette.Muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("تیم‌ها", "ساخت و مدیریت زوج‌ها", HokmIcon.Teams, HokmPalette.Purple, Modifier.weight(1f), onTeams)
            MoreTile("حساب‌وکتاب", "طلب، بدهی و تسویه", HokmIcon.Coin, HokmPalette.Gold, Modifier.weight(1f), onFinance)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("جام‌ها", "کُت، حاکم‌کُت و هویج", HokmIcon.Trophy, HokmPalette.Coral, Modifier.weight(1f), onTrophies)
            MoreTile("بروزرسانی", "دریافت نسخه جدید", HokmIcon.Update, HokmPalette.Blue, Modifier.weight(1f), onUpdate)
        }
        Surface(color = HokmPalette.Panel, shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.5f))) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HokmIconImage(HokmIcon.Game, 52.dp)
                Column {
                    Text("حکم‌دونی؛ دورهمی ادامه دارد", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("اطلاعات بازی‌ها روی همین دستگاه نگهداری می‌شود.", color = HokmPalette.Muted,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun MoreTile(title: String, subtitle: String, icon: HokmIcon, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(142.dp), onClick = onClick, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center) { HokmIconImage(icon, 34.dp) }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.Black)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = HokmPalette.Muted)
            }
        }
    }
}


@Composable
private fun HandTypeOption(
    type: HokmHandType,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = when (type) {
        HokmHandType.SINGLE -> HokmPalette.Gold
        HokmHandType.KOT -> HokmPalette.Orange
        HokmHandType.HAKEM_KOT -> HokmPalette.Purple
    }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1.025f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "hand-type-scale"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = if (selected) 0.34f else 0.13f),
                        HokmPalette.Panel
                    )
                )
            )
            .border(
                BorderStroke(if (selected) 1.6.dp else 1.dp, accent.copy(alpha = if (selected) 0.95f else 0.32f)),
                RoundedCornerShape(14.dp)
            )
            .semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(type.title, fontWeight = FontWeight.Black, color = if (selected) accent else HokmPalette.Ink,
                style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(
                type.points.toString() + " امتیاز",
                color = if (selected) accent.copy(alpha = 0.95f) else HokmPalette.Muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TeamWinButton(
    teamName: String,
    points: Int,
    accent: Color,
    container: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            disabledContainerColor = container.copy(alpha = 0.38f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 5.dp,
            pressedElevation = 1.dp,
            disabledElevation = 0.dp
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = if (enabled) 0.82f else 0.28f)),
        shape = RoundedCornerShape(17.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(10.dp).clip(CircleShape).background(accent)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                teamName + "  ·  " + points + " امتیاز",
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}
