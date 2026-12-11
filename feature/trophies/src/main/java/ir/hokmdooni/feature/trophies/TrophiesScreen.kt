package ir.hokmdooni.feature.trophies

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.TrophyRepository
import ir.hokmdooni.core.data.TeamRepository
import ir.hokmdooni.designsystem.HokmIcon
import ir.hokmdooni.designsystem.HokmIconImage
import ir.hokmdooni.designsystem.HokmPalette
import ir.hokmdooni.feature.teams.TeamStatsCard

@Composable
fun TrophiesScreen(repository: TrophyRepository, teamRepository: TeamRepository, onTeamClick: (Long) -> Unit) {
    val awards by repository.awards.collectAsState(initial = emptyList())
    val teams by teamRepository.teams.collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("تالار افتخارات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("آمار هر تیم، جام‌ها و بردهای ثبت‌شده", color = HokmPalette.Muted)
        if (teams.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HokmIconImage(HokmIcon.Trophy, 64.dp)
                    Text("هنوز تیمی ساخته نشده", fontWeight = FontWeight.Bold)
                    Text("ابتدا در بخش تیم‌ها، تیم‌های دونفره بساز.")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(teams, key = { "team-${it.id}" }) { team ->
                    TeamStatsCard(team = team, onClick = { onTeamClick(team.id) })
                }
                item {
                    Text("آخرین افتخارات", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
                }
                if (awards.isEmpty()) {
                    item { Text("هنوز جامی ثبت نشده است.", color = HokmPalette.Muted) }
                } else {
                    items(awards.take(30), key = { "award-${it.id}" }) { award ->
                        Card(colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel)) {
                            Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                HokmIconImage(
                                    when (award.type) {
                                        "KOT" -> HokmIcon.Trophy
                                        "HAKEM_KOT" -> HokmIcon.Hakem
                                        "CARROT" -> HokmIcon.Carrot
                                        else -> HokmIcon.Crown
                                    }, 38.dp
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(when (award.type) { "KOT" -> "جام کُت"; "HAKEM_KOT" -> "جام حاکم‌کُت"; "CARROT" -> "جام هویج"; else -> "جام" },
                                        fontWeight = FontWeight.Bold)
                                    Text(award.teamName + " · مقابل " + award.opponentName,
                                        color = HokmPalette.Muted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
