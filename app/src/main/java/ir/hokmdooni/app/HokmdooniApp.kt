package ir.hokmdooni.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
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

private enum class Tab(val title: String, val glyph: String) {
    HOME("خانه", "home"), GAME("بازی", "score"), PLAYERS("بازیکنان", "people"),
    TEAMS("تیم‌ها", "team"), FINANCE("حساب‌وکتاب", "wallet"), TROPHIES("جام‌ها", "trophy"),
    UPDATE("بروزرسانی", "update"), MORE("بیشتر", "grid")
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
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { CandyTopBar(selectedTab.title) },
            bottomBar = {
                CandyNavigationBar(selectedTab = selectedTab, onSelect = { selectedTab = it })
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
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF7651C8))) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconArtwork("trophy", tint = Color(0xFFFFD98A), size = 48.dp)
                    Text("بازی هنوز آماده نیست", color = Color.White, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black)
                    Text("اول دو تیم دونفره بساز تا بازی شروع شود.", color = Color(0xFFF3E8FF))
                    Button(onClick = onNewMatch) { Text("آماده‌سازی بازی") }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TeamChoiceCard("تیم آبی", blueTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.BLUE }
                TeamChoiceCard("تیم نارنجی", orangeTeam?.name ?: "انتخاب تیم", Modifier.weight(1f)) { choosingSide = HokmTeam.ORANGE }
            }
            if (!validTeams) {
                Text("برای رقابت، دو تیم متفاوت انتخاب کن.", color = MaterialTheme.colorScheme.error)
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
private fun TeamChoiceCard(label: String, teamName: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(94.dp).border(1.5.dp, Color.White, RoundedCornerShape(22.dp)),
        onClick = onClick, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE6F2)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 1.dp)) {
        Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF9C5C91), fontWeight = FontWeight.Bold)
            Text(teamName, fontWeight = FontWeight.Black, color = Color(0xFF49305F), maxLines = 1)
            Text("✦ تغییر تیم", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9B55D7), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ScorePanel(name: String, score: Int, accent: Color, modifier: Modifier = Modifier, target: Int) {
    val animatedScore by androidx.compose.animation.core.animateIntAsState(score,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.42f, stiffness = 330f),
        label = "candy-score-counter")
    val end = Color(red = (accent.red * .62f).coerceIn(0f, 1f),
        green = (accent.green * .70f).coerceIn(0f, 1f), blue = (accent.blue * .78f).coerceIn(0f, 1f))
    Card(modifier = modifier.height(150.dp).border(2.dp, Color.White, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(accent, end))).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(color = Color.White.copy(alpha = .22f), shape = CircleShape) {
                Text(name, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = Color.White,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, maxLines = 1)
            }
            Text(animatedScore.toString(), color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(target) { index ->
                    Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(50))
                        .background(if (index < score) Color.White else Color.White.copy(alpha = .24f)))
                }
            }
            Text("از $target امتیاز", color = Color.White.copy(alpha = .95f),
                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VictoryPanel(name: String, blueScore: Int, orangeScore: Int, onNewMatch: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    androidx.compose.animation.AnimatedVisibility(visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.72f)) {
        Card(shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)) {
            Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(
                listOf(Color(0xFFFFD86B), Color(0xFFFFA34B), Color(0xFFEF6C9D))))
                .border(3.dp, Color.White, RoundedCornerShape(32.dp)).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("🏆", style = MaterialTheme.typography.displayLarge)
                Text("قهرمان بازی!", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text(name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Surface(color = Color.White.copy(alpha = .22f), shape = CircleShape) {
                    Text("نتیجه نهایی  $blueScore  ـ  $orangeScore",
                        Modifier.padding(horizontal = 15.dp, vertical = 7.dp), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onNewMatch, shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF75408E)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)) {
                    Text("شروع یک بازی تازه", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun MoreScreen(onTeams: () -> Unit, onFinance: () -> Unit, onTrophies: () -> Unit, onUpdate: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("بخش‌های همراه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text("مدیریت تیم‌ها، حساب‌ها و افتخارات بازی", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("تیم‌ها", "ساخت و مدیریت زوج‌ها", "team", Color(0xFF178A70), Modifier.weight(1f), onTeams)
            MoreTile("حساب‌وکتاب", "طلب، بدهی و تسویه", "wallet", Color(0xFFC18A2C), Modifier.weight(1f), onFinance)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreTile("جام‌ها", "کُت، حاکم‌کُت و هویج", "trophy", Color(0xFFB94D70), Modifier.weight(1f), onTrophies)
            MoreTile("بروزرسانی", "دریافت نسخه جدید", "update", Color(0xFF5376C9), Modifier.weight(1f), onUpdate)
        }
        Surface(color = Color(0xFF7651C8), shape = RoundedCornerShape(24.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconArtwork("crown", tint = Color(0xFFFFD98A), size = 42.dp)
                Column {
                    Text("حکم‌دونی؛ دورهمی ادامه دارد", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("اطلاعات بازی‌ها روی همین دستگاه نگهداری می‌شود.", color = Color(0xFFF3E8FF),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun MoreTile(title: String, subtitle: String, icon: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(142.dp), onClick = onClick, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) { IconArtwork(icon, tint = accent, size = 24.dp) }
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

@Composable
private fun CandyTopBar(title: String) {
    Box(Modifier.fillMaxWidth().height(64.dp)
        .background(Brush.horizontalGradient(listOf(Color(0xFF9B55E8), Color(0xFF6D63D9), Color(0xFF42A9E8))))) {
        Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("حکم‌دونی", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                Text(title, color = Color.White.copy(alpha = .88f), style = MaterialTheme.typography.labelSmall)
            }
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = .20f))
                .border(1.5.dp, Color.White.copy(alpha = .85f), CircleShape), contentAlignment = Alignment.Center) {
                IconArtwork("crown", tint = Color.White, size = 25.dp)
            }
        }
    }
}

@Composable
private fun CandyNavigationBar(selectedTab: Tab, onSelect: (Tab) -> Unit) {
    val tabs = listOf(Tab.HOME, Tab.GAME, Tab.PLAYERS, Tab.MORE)
    Surface(color = Color.White, shadowElevation = 14.dp,
        shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            tabs.forEach { tab ->
                val selected = if (tab == Tab.MORE) {
                    selectedTab in listOf(Tab.MORE, Tab.TEAMS, Tab.FINANCE, Tab.TROPHIES, Tab.UPDATE)
                } else selectedTab == tab
                val scale by animateFloatAsState(if (selected) 1.04f else 1f,
                    spring(dampingRatio = .55f, stiffness = 420f), label = "nav-bounce-${tab.name}")
                Column(
                    Modifier.weight(1f).graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) Brush.verticalGradient(listOf(Color(0xFFB36AF2), Color(0xFF7955D9)))
                            else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)))
                        .clickable { onSelect(tab) }.padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconArtwork(tab.glyph, tint = if (selected) Color.White else Color(0xFF9875A4), size = 23.dp)
                    Text(tab.title, maxLines = 1, color = if (selected) Color.White else Color(0xFF9875A4),
                        style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Black else FontWeight.Medium)
                }
            }
        }
    }
}
