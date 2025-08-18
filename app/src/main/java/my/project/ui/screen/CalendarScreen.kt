package my.project.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.pager.*
import kotlinx.coroutines.launch
import my.project.data.model.CalendarDaySummary
import my.project.data.model.Transaction
import my.project.ui.theme.DangerRed
import my.project.ui.theme.SuccessGreen
import my.project.ui.viewmodel.CalendarViewModel
import my.project.ui.viewmodel.CalendarViewModelFactory
import java.text.NumberFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalPagerApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(LocalContext.current)),
    onAddTransactionClick: () -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val monthlySummary by viewModel.monthlySummary.collectAsState()
    val dailyTransactions by viewModel.selectedDateTransactions.collectAsState()
    val isDetailLoading by viewModel.isDetailLoading.collectAsState()

    val months = remember {
        List(60) { offset -> YearMonth.now().minusMonths(30).plusMonths(offset.toLong()) }
    }
    val pagerState = rememberPagerState(initialPage = 30)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        viewModel.fetchMonthlySummary(months[pagerState.currentPage])
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        val currentMonthData = months[pagerState.currentPage]

        CalendarHeader(
            month = currentMonthData,
            onPreviousMonth = {
                if (pagerState.currentPage > 0) {
                    coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
            },
            onNextMonth = {
                if (pagerState.currentPage < months.lastIndex) {
                    coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))

        val currentMonthSummary = monthlySummary.filter { it.key.startsWith(currentMonthData.toString()) }
        val totalIncome = currentMonthSummary.values.sumOf { it.totalIncome }
        val totalExpense = currentMonthSummary.values.sumOf { it.totalExpense }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            SummaryBox("Pemasukan", "Rp${formatCurrency(totalIncome)}", SuccessGreen)
            SummaryBox("Pengeluaran", "Rp${formatCurrency(totalExpense)}", DangerRed)
        }
        Spacer(modifier = Modifier.height(12.dp))

        HorizontalPager(state = pagerState, count = months.size, modifier = Modifier.fillMaxWidth()) { page ->
            val month = months[page]
            val days = generateMonthDates(month)

            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    DayOfWeek.values().forEach {
                        Text(
                            text = it.getDisplayName(TextStyle.SHORT, Locale("id", "ID")),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                days.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (day in week) {
                            val isFromCurrentMonth = day?.month == month.month
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            selectedDate == day -> MaterialTheme.colorScheme.primary
                                            day != null && monthlySummary.containsKey(day.toString()) -> Color(
                                                0x8A172458
                                            )

                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = day != null, onClick = {
                                        if (isFromCurrentMonth) {
                                            viewModel.selectDate(day!!)
                                        } else {
                                            coroutineScope.launch {
                                                val targetPage =
                                                    if (day!!.isBefore(month.atDay(1))) {
                                                        pagerState.currentPage - 1
                                                    } else {
                                                        pagerState.currentPage + 1
                                                    }
                                                if (targetPage in months.indices) {
                                                    pagerState.animateScrollToPage(targetPage)
                                                }
                                            }
                                        }
                                    }),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day?.dayOfMonth?.toString() ?: "",
                                    color = when {
                                        selectedDate == day -> MaterialTheme.colorScheme.onPrimary
                                        isFromCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedDate != null) {
        ModalBottomSheet(onDismissRequest = { viewModel.clearSelectedDate() }) {
            DaySummarySheet(
                date = selectedDate!!,
                transactions = dailyTransactions,
                isLoading = isDetailLoading,
                onAddTransaction = onAddTransactionClick
            )
        }
    }
}

@Composable
fun DaySummarySheet(
    date: LocalDate,
    transactions: List<Transaction>,
    isLoading: Boolean,
    onAddTransaction: () -> Unit
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }
    val dailyIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val dailyExpense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
    val total = dailyIncome - dailyExpense

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
    ) {
        item {
            // --- PERBAIKAN TATA LETAK DI SINI ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale("id", "ID"))),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f) // Ambil semua sisa ruang
                )
                Text(
                    text = formatter.format(total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (total >= 0) SuccessGreen else DangerRed
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            // --- AKHIR PERBAIKAN TATA LETAK ---
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (transactions.isEmpty()) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada transaksi")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onAddTransaction) { Text("Tambah Transaksi") }
                }
            }
        } else {
            items(transactions) { trx ->
                TransactionRowItem(trx)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun TransactionRowItem(trx: Transaction) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Anda bisa tambahkan Ikon di sini nanti
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trx.category?.name ?: trx.note ?: "Pemasukan",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Uang tunai", // Ganti dengan sumber dana jika ada
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Text(
                text = (if (trx.type == "expense") "-Rp" else "+Rp") + formatCurrency(trx.amount),
                color = if (trx.type == "income") SuccessGreen else DangerRed,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CalendarHeader(month: YearMonth, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
        }
        Text(
            text = "${month.month.getDisplayName(TextStyle.FULL, Locale("id", "ID"))} ${month.year}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onNextMonth) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
        }
    }
}

@Composable
fun SummaryBox(title: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

fun formatCurrency(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value)
}

fun generateMonthDates(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val lastDay = month.atEndOfMonth()
    val startOffset = (firstDay.dayOfWeek.value % 7) // Minggu sebagai awal (0)

    val days = mutableListOf<LocalDate?>()
    repeat(startOffset) { days.add(null) }
    (1..lastDay.dayOfMonth).forEach { days.add(month.atDay(it)) }
    while (days.size % 7 != 0) { days.add(null) }

    return days
}