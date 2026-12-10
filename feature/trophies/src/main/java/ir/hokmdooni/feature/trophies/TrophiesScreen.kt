package ir.hokmdooni.feature.trophies

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.TrophyAwardEntity
import ir.hokmdooni.core.data.TrophyRepository
import kotlinx.coroutines.launch

private val trophyTypes = listOf("KOT" to "جام کُت", "HAKEM_KOT" to "جام حاکم‌کُت", "CARROT" to "جام هویج")
private fun trophyTitle(type: String) = trophyTypes.firstOrNull { it.first == type }?.second ?: "جام نامشخص"

@Composable
fun TrophiesScreen(repository: TrophyRepository) {
    val awards by repository.awards.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<TrophyAwardEntity?>(null) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("جام‌ها و افتخارات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        trophyTypes.forEach { (type, title) ->
            val count = awards.count { it.type == type }
            Card {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text("$count", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                }
            }
        }
        Text("تاریخچه جام‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (awards.isEmpty()) Text("هنوز جامی ثبت نشده است.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(awards, key = { it.id }) { award ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(trophyTitle(award.type), fontWeight = FontWeight.Bold)
                            Text("برنده: ${award.teamName}")
                            Text("حریف: ${award.opponentName}", style = MaterialTheme.typography.bodySmall)
                        }
                        Column {
                            TextButton(onClick = { editing = award }) { Text("ویرایش") }
                            TextButton(onClick = { scope.launch { repository.delete(award.id) } }) {
                                Text("حذف", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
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
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected == type, onClick = { selected = type })
                        Text(title)
                    }
                }
            } },
            confirmButton = {
                Button(onClick = { scope.launch { repository.edit(award.copy(type = selected, teamName = winnerName.trim(), opponentName = opponentName.trim())); editing = null } }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("انصراف") } }
        )
    }
}
