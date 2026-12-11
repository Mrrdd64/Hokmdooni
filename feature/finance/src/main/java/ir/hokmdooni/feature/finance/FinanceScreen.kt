package ir.hokmdooni.feature.finance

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
import ir.hokmdooni.core.data.FinanceRepository
import ir.hokmdooni.designsystem.HokmIcon
import ir.hokmdooni.designsystem.HokmIconImage
import ir.hokmdooni.designsystem.HokmPalette
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FinanceScreen(repository: FinanceRepository) {
    val balances by repository.balances.collectAsState(initial = emptyList())
    val entries by repository.entries.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<String?>(null) }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val money = remember { NumberFormat.getNumberInstance(Locale("fa", "IR")) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(HokmPalette.Gold, HokmPalette.Orange)), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center) { HokmIconImage(HokmIcon.Coin, 36.dp) }
            Column {
                Text("خزانه‌ی بازی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("حساب شفاف هر تیم و تسویه‌ی هر رقابت", style = MaterialTheme.typography.bodySmall,
                    color = HokmPalette.Muted)
            }
        }
        Surface(color = HokmPalette.Panel, shape = RoundedCornerShape(19.dp),
            border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.5f))) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HokmIconImage(HokmIcon.Coin, 26.dp)
                Text("موجودی مثبت یعنی طلب؛ موجودی منفی یعنی بدهی. تسویه فقط پس از پایان بازی ثبت می‌شود.",
                    color = HokmPalette.Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (balances.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = HokmPalette.PanelRaised), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HokmIconImage(HokmIcon.Coin, 60.dp)
                    Text("صندوق هنوز خالی است", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    Text("بعد از پایان اولین بازی، طلب و بدهی تیم‌ها اینجا ثبت می‌شود.",
                        color = HokmPalette.Muted)
                }
            }
        } else {
            Text("صندوق تیم‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            balances.forEach { balance ->
                Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
                    border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.4f))) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(Modifier.size(38.dp).background(HokmPalette.PanelRaised, CircleShape), contentAlignment = Alignment.Center) {
                                Text(if (balance.balance >= 0) "▲" else "▼",
                                    color = if (balance.balance >= 0) HokmPalette.Mint else HokmPalette.Coral)
                            }
                            Text(balance.teamName, fontWeight = FontWeight.Bold)
                        }
                        Text("${money.format(balance.balance)} تومان",
                            color = if (balance.balance >= 0) HokmPalette.Mint else HokmPalette.Coral,
                            fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        Text("تاریخچه تسویه‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        if (entries.isEmpty()) Text("هنوز تراکنشی ثبت نشده است.", color = HokmPalette.Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(entries, key = { it.settlementId + ":" + it.teamId }) { entry ->
                Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = HokmPalette.Panel),
                    border = BorderStroke(1.dp, HokmPalette.Outline.copy(alpha = 0.4f))) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.description + " · " + entry.teamName, fontWeight = FontWeight.Black)
                        Text("طرف حساب: ${entry.counterpartyName}", color = HokmPalette.Muted,
                            style = MaterialTheme.typography.bodySmall)
                        Text("${money.format(kotlin.math.abs(entry.amount))} تومان",
                            color = if (entry.amount >= 0) HokmPalette.Mint else HokmPalette.Coral, fontWeight = FontWeight.Bold)
                        Row {
                            TextButton(onClick = { editing = entry.settlementId; amountText = kotlin.math.abs(entry.amount).toString(); error = null }) { Text("ویرایش مبلغ") }
                            TextButton(onClick = { scope.launch { repository.deleteSettlement(entry.settlementId) } }) {
                                Text("حذف تسویه", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
    if (editing != null) {
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("ویرایش مبلغ تسویه") },
            text = { Column {
                OutlinedTextField(amountText, { amountText = it.filter(Char::isDigit) }, label = { Text("مبلغ کل بازی (تومان)") })
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            } },
            confirmButton = {
                Button(onClick = {
                    val value = amountText.toLongOrNull()
                    if (value == null || value <= 0) error = "مبلغ معتبر وارد کن."
                    else scope.launch {
                        try { repository.editSettlement(editing!!, value); editing = null }
                        catch (e: Exception) { error = e.message ?: "ویرایش انجام نشد." }
                    }
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("انصراف") } }
        )
    }
}
