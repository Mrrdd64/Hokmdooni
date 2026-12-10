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
import ir.hokmdooni.core.game.HokmHandType
import ir.hokmdooni.core.game.HokmMatchState
import ir.hokmdooni.core.game.HokmRules
import ir.hokmdooni.core.game.HokmTeam
import ir.hokmdooni.core.game.recordHand
import ir.hokmdooni.feature.home.HomeScreen
import ir.hokmdooni.feature.players.PlayersScreen

private enum class Tab(val title: String, val icon: String) {
    HOME("خانه", "🏠"), GAME("بازی", "🃏"), PLAYERS("بازیکنان", "👥"),
    MORE("بیشتر", "☰"), UPDATE("بروزرسانی", "⬆️")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HokmdooniApp(playerRepository: PlayerRepository) {
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var match by remember { mutableStateOf(HokmMatchState()) }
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
                        onStartGame = { match = HokmMatchState(); selectedTab = Tab.GAME },
                        onOpenPlayers = { selectedTab = Tab.PLAYERS },
                        onOpenTeams = { selectedTab = Tab.MORE },
                        onOpenFinance = { selectedTab = Tab.MORE },
                        onOpenTournament = { selectedTab = Tab.MORE }
                    )
                    Tab.GAME -> GameScreen(match,
                        onHandWon = { team, type -> match = match.recordHand(team, type, HokmRules()) },
                        onNewMatch = { match = HokmMatchState() })
                    Tab.PLAYERS -> PlayersScreen(playerRepository)
                    Tab.MORE -> MoreScreen()
                    Tab.UPDATE -> ReleaseUpdaterCard()
                }
            }
        }
    }
}

@Composable
private fun GameScreen(
    state: HokmMatchState,
    onHandWon: (HokmTeam, HokmHandType) -> Unit,
    onNewMatch: () -> Unit
) {
    var selectedHandType by remember { mutableStateOf(HokmHandType.SINGLE) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("امتیاز بازی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ScorePanel("تیم آبی", state.blueScore, "🔵", Modifier.weight(1f))
                    ScorePanel("تیم نارنجی", state.orangeScore, "🟠", Modifier.weight(1f))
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
            Text("نوع برد این دست را انتخاب کن", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HokmHandType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedHandType == type,
                        onClick = { selectedHandType = type },
                        label = { Text("${type.title} · ${type.points}") }
                    )
                }
            }
            Text("کدام تیم برنده شد؟", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold)
            Button(onClick = { onHandWon(HokmTeam.BLUE, selectedHandType) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text("🔵  تیم آبی · ${selectedHandType.points} امتیاز", Modifier.padding(vertical = 7.dp))
            }
            Button(onClick = { onHandWon(HokmTeam.ORANGE, selectedHandType) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text("🟠  تیم نارنجی · ${selectedHandType.points} امتیاز", Modifier.padding(vertical = 7.dp))
            }
            Text("تک = ۱ امتیاز  •  کُت = ۲ امتیاز  •  حاکم‌کُتی = ۳ امتیاز",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        } else {
            PlaceholderScreen(
                if (state.winner == HokmTeam.BLUE) "تیم آبی قهرمان شد! 🎉" else "تیم نارنجی قهرمان شد! 🎉",
                "بازی با نتیجه ${state.blueScore} به ${state.orangeScore} تمام شد.", "🏆")
            Button(onClick = onNewMatch, modifier = Modifier.fillMaxWidth()) { Text("شروع بازی جدید") }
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
            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(score.toString(), style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun MoreScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("بخش‌های حکم‌دونی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        MoreRow("🤝", "تیم‌ها", "ساخت زوج‌ها و ترکیب تیم‌ها")
        MoreRow("🪙", "حساب‌وکتاب", "ثبت مبالغ، طلب و بدهی")
        MoreRow("🏆", "جام مسابقات", "جدول و رقابت‌های گروهی و حذفی")
        MoreRow("📚", "تاریخچه", "بازی‌ها و نتایج قبلی")
    }
}

@Composable
private fun MoreRow(icon: String, title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(icon, style = MaterialTheme.typography.headlineMedium)
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, emoji: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, style = MaterialTheme.typography.displayLarge)
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
