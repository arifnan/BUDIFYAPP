package my.project.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import my.project.data.model.ChartDataPoint
import my.project.data.model.ChartSummary
import my.project.data.model.PieChartDataPoint
import my.project.ui.IconMapper
import my.project.ui.viewmodel.ChartType
import my.project.ui.viewmodel.ChartViewModel
import my.project.ui.viewmodel.LineChartRange
import java.text.NumberFormat
import java.util.*
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(
    viewModel: ChartViewModel,
    onNavigateBack: () -> Unit
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedChartType by viewModel.selectedChartType.collectAsState()
    val selectedRange by viewModel.selectedLineChartRange.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analisis Statistik") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Tampilkan dropdown filter hanya di tab "Tren"
                    if (selectedChartType == ChartType.LINE) {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Filter Waktu")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                val ranges = mapOf(
                                    "Mingguan" to LineChartRange.WEEKLY,
                                    "Tahunan" to LineChartRange.YEARLY
                                )
                                ranges.forEach { (title, range) ->
                                    DropdownMenuItem(
                                        text = { Text(title) },
                                        onClick = {
                                            viewModel.selectLineChartRange(range)
                                            showMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            ChartTypeTabs(
                selectedType = selectedChartType,
                onTypeSelected = { viewModel.selectChartType(it) }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else {
                    when (selectedChartType) {
                        ChartType.LINE -> LineChartContent(viewModel)
                        ChartType.PIE -> PieChartContent(viewModel)
                    }
                }
            }
        }
    }
}

// ... (Composable ChartTypeTabs, LineChart, PieChart, generateColors tetap sama)

@Composable
fun LineChartContent(viewModel: ChartViewModel) {
    val lineChartData by viewModel.lineChartData.collectAsState()
    val summary by viewModel.lineChartSummary.collectAsState()
    val selectedRange by viewModel.selectedLineChartRange.collectAsState()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (lineChartData.isNotEmpty()) {
            LineChart(data = lineChartData)
            Spacer(modifier = Modifier.height(24.dp))
            summary?.let {
                LineChartSummaryCard(summary = it, range = selectedRange)
            }
        } else {
            Text("Tidak ada data pengeluaran pada rentang waktu ini.")
        }
    }
}

@Composable
fun PieChartContent(viewModel: ChartViewModel) {
    val pieChartData by viewModel.pieChartData.collectAsState()

    if (pieChartData.isNotEmpty()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PieChart(data = pieChartData)
        }
    } else {
        Text("Tidak ada pengeluaran hari ini.")
    }
}


// --- CARD RINGKASAN BARU UNTUK GRAFIK GARIS ---
@Composable
fun LineChartSummaryCard(summary: ChartSummary, range: LineChartRange) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }
    val period = when(range) {
        LineChartRange.WEEKLY -> "Minggu Ini"
        LineChartRange.MONTHLY -> "Bulan Ini"
        LineChartRange.YEARLY -> "Tahun Ini"
    }
    val avgLabel = when(range) {
        LineChartRange.WEEKLY -> "Harian"
        LineChartRange.MONTHLY -> "Harian"
        LineChartRange.YEARLY -> "Bulanan"
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Ringkasan ${period}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            SummaryRow("Total Pemasukan", formatter.format(summary.totalIncome))
            SummaryRow("Total Pengeluaran", formatter.format(summary.totalExpense))
            SummaryRow("Rata-rata Pengeluaran (${avgLabel})", formatter.format(summary.averageExpense))
        }
    }
}

// --- CARD RINGKASAN BARU UNTUK DIAGRAM PIE ---
@Composable
fun PieChartSummaryCard(data: List<PieChartDataPoint>) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Rincian Pengeluaran Hari Ini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(data) { item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = IconMapper.getIcon(item.icon ?: "label"),
                            contentDescription = item.categoryName,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(item.categoryName, modifier = Modifier.weight(1f))
                        Text(formatter.format(item.total), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ChartTypeTabs(selectedType: ChartType, onTypeSelected: (ChartType) -> Unit) {
    val types = listOf("Tren" to ChartType.LINE, "Hari Ini" to ChartType.PIE)
    TabRow(selectedTabIndex = types.indexOfFirst { it.second == selectedType }) {
        types.forEach { (title, type) ->
            Tab(
                selected = selectedType == type,
                onClick = { onTypeSelected(type) },
                text = { Text(title) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineChartRangeFilters(selectedRange: LineChartRange, onRangeSelected: (LineChartRange) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LineChartRange.values().forEach { range ->
            FilterChip(
                selected = selectedRange == range,
                onClick = { onRangeSelected(range) },
                label = { Text(range.name.replaceFirstChar { it.titlecase() }) }
            )
        }
    }
}


@OptIn(ExperimentalTextApi::class)
@Composable
fun PieChart(data: List<PieChartDataPoint>) {
    val total = data.sumOf { it.total }
    val colors = remember { generateColors(data.size) }
    val textMeasurer = rememberTextMeasurer()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Gambar Pie Chart
        Canvas(modifier = Modifier.size(250.dp)) {
            var startAngle = -90f
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            data.forEachIndexed { index, dataPoint ->
                val percentage = if (total > 0) (dataPoint.total / total * 100) else 0.0
                val sweepAngle = (percentage / 100 * 360).toFloat()

                drawArc(
                    color = colors[index],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    size = Size(size.width, size.height)
                )

                if (percentage > 4.0) {
                    val angle = Math.toRadians((startAngle + sweepAngle / 2).toDouble())
                    val labelX = center.x + (radius / 1.6f * kotlin.math.cos(angle)).toFloat()
                    val labelY = center.y + (radius / 1.6f * kotlin.math.sin(angle)).toFloat()

                    drawText(
                        textMeasurer = textMeasurer,
                        text = String.format("%.0f%%", percentage),
                        topLeft = Offset(labelX - 12.sp.toPx(), labelY - 8.sp.toPx()),
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    )
                }

                startAngle += sweepAngle
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scrollable Legend
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 250.dp)
                .padding(horizontal = 8.dp)
        ) {
            itemsIndexed(data) { index, item ->
                val percentage = if (total > 0) item.total / total * 100 else 0.0
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(colors[index], RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = item.categoryName, modifier = Modifier.weight(1f))
                    Text(
                        text = String.format("%.0f%%", percentage),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}



private fun generateColors(count: Int): List<Color> {
    return List(count) {
        Color(
            red = Random.nextFloat(),
            green = Random.nextFloat(),
            blue = Random.nextFloat(),
            alpha = 0.8f
        )
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun LineChart(data: List<ChartDataPoint>) {
    val textMeasurer = rememberTextMeasurer()
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))

    val maxValue = data.maxOfOrNull { it.total } ?: 0.0
    val yAxisLabels = (0..4).map {
        formatter.format(maxValue / 4 * it)
    }

    Canvas(modifier = Modifier.fillMaxWidth().height(300.dp)) {
        val padding = 20.dp.toPx()
        val yAxisWidth = 60.dp.toPx()
        val xAxisHeight = 30.dp.toPx()

        val chartWidth = size.width - yAxisWidth - padding
        val chartHeight = size.height - xAxisHeight - padding

        // Draw Y-Axis labels and lines
        yAxisLabels.forEachIndexed { index, label ->
            val y = chartHeight - (chartHeight / (yAxisLabels.size - 1) * index)
            drawLine(
                color = Color.LightGray,
                start = Offset(yAxisWidth, y + padding),
                end = Offset(size.width, y + padding),
                strokeWidth = 1.dp.toPx()
            )
            drawText(
                textMeasurer = textMeasurer,
                text = label,
                topLeft = Offset(0f, y + padding - 8.sp.toPx()),
                style = TextStyle(fontSize = 12.sp, textAlign = TextAlign.End)
            )
        }

        // Draw X-Axis labels
        data.forEachIndexed { index, dataPoint ->
            val x = yAxisWidth + (chartWidth / (data.size - 1) * index)
            drawText(
                textMeasurer = textMeasurer,
                text = dataPoint.label,
                topLeft = Offset(x - 10.sp.toPx(), chartHeight + padding + 5.dp.toPx()),
                style = TextStyle(fontSize = 12.sp)
            )
        }

        // Draw line chart path
        val path = Path()
        data.forEachIndexed { index, dataPoint ->
            val x = yAxisWidth + (chartWidth / (data.size - 1) * index)
            val y = chartHeight - (dataPoint.total / maxValue * chartHeight).toFloat() + padding

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            // Draw points
            drawCircle(color = Color.Blue, radius = 4.dp.toPx(), center = Offset(x, y))
        }
        drawPath(path = path, color = Color.Blue, style = Stroke(width = 2.dp.toPx()))
    }
}
