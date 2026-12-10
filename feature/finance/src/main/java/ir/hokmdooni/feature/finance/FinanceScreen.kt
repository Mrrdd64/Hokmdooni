package ir.hokmdooni.feature.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.hokmdooni.core.data.FinanceRepository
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

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("حساب‌وکتاب تیم‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("موجودی مثبت یعنی طلب؛ موجودی منفی یعنی بدهی.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (balances.isEmpty()) {
            Card { Text("هنوز تسویه‌ای ثبت نشده است. مبلغ بازی پس از پایان بازی به‌صورت خودکار ثبت می‌شود.", Modifier.padding(16.dp)) }
        } else {
            Text("صندوق تیم‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            balances.forEach { balance ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(balance.teamName, fontWeight = FontWeight.Bold)
                        Text("${money.format(balance.balance)} تومان",
                            color = if (balance.balance >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text("تاریخچه تسویه‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (entries.isEmpty()) Text("تراکنشی ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries.distinctBy { it.settlementId }, key = { it.settlementId }) { entry ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.description + " · " + entry.teamName, fontWeight = FontWeight.Bold)
                        Text("طرف حساب: ${entry.counterpartyName}")
                        Text("${money.format(kotlin.math.abs(entry.amount))} تومان",
                            color = if (entry.amount >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        Row {
                            TextButton(onClick = { editing = entry.settlementId; amountText = kotlin.math.abs(entry.amount).toString(); error = null }) { Text("ویرایش مبلغ") }
                            TextButton(onClick = { scope.launch { repository.deleteSettlement(entry.settlementId) } }) { Text("حذف تسویه", color = MaterialTheme.colorScheme.error) }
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
