package com.nutriscan.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nutriscan.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController, viewModel: MainViewModel) {
    val totalCount by viewModel.totalCount.collectAsState()
    val averageCalories by viewModel.averageCalories.collectAsState()
    val maxCalories by viewModel.maxCalories.collectAsState()
    val minCalories by viewModel.minCalories.collectAsState()

    val entries by viewModel.allEntries.collectAsState()
    
    // Group calories by Date string (dd/MM/yyyy)
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val dailyCalories = entries.groupBy { 
        sdf.format(Date(it.dateMillis)) 
    }.mapValues { it.value.sumOf { entry -> entry.calories } }

    // Prepare data for last 7 days
    val last7DaysLabels = mutableListOf<String>()
    val last7DaysValues = mutableListOf<Double>()
    
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -6)
    for (i in 0..6) {
        val dateStr = sdf.format(cal.time)
        val shortDateStr = SimpleDateFormat("dd/MM", Locale.getDefault()).format(cal.time)
        last7DaysLabels.add(shortDateStr)
        last7DaysValues.add(dailyCalories[dateStr] ?: 0.0)
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }

    val chartData = last7DaysLabels.zip(last7DaysValues).toMap()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thống kê dinh dưỡng", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        containerColor = Color(0xFFF7F8FA)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Bar Chart Card
            Card(
                modifier = Modifier.fillMaxWidth().height(260.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Năng lượng 7 ngày qua", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (chartData.values.all { it == 0.0 }) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Chưa có dữ liệu", color = Color.Gray)
                        }
                    } else {
                        CustomWeeklyBarChart(
                            data = chartData,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Overview Data
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Lịch sử nạp Kcal", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (dailyCalories.isEmpty()) {
                        Text("Chưa có dữ liệu lịch sử", color = Color.Gray)
                    } else {
                        dailyCalories.entries.sortedByDescending { 
                            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.key)?.time ?: 0L 
                        }.forEachIndexed { index, entry ->
                            StatRow(label = entry.key, value = "${entry.value.toInt()} kcal", icon = "📅")
                            if (index < dailyCalories.size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomWeeklyBarChart(data: Map<String, Double>, modifier: Modifier = Modifier) {
    val labels = data.keys.toList()
    val values = data.values.toList()
    val maxVal = (values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
    
    val barColor = Color(0xFFFFCA28)

    Canvas(modifier = modifier) {
        val barWidth = 24.dp.toPx()
        val spaceBetweenBars = (size.width - (barWidth * labels.size)) / (labels.size + 1)
        
        labels.forEachIndexed { index, label ->
            val value = values[index]
            val barHeight = (value / maxVal * size.height * 0.7).toFloat()
            
            val x = spaceBetweenBars + index * (barWidth + spaceBetweenBars)
            val y = size.height - barHeight - 40.dp.toPx()
            
            // Draw Bar
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawText(
                    label,
                    x + barWidth / 2,
                    size.height - 10.dp.toPx(),
                    paint
                )
                
                if (value > 0) {
                    val valuePaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.BLACK
                        textSize = 10.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    drawText(
                        value.toInt().toString(),
                        x + barWidth / 2,
                        y - 8.dp.toPx(),
                        valuePaint
                    )
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String, icon: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = Color.DarkGray)
        }
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}
