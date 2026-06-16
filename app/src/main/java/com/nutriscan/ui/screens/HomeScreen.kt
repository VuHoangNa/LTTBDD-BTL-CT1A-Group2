package com.nutriscan.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nutriscan.data.local.FoodEntryEntity
import com.nutriscan.viewmodel.MainViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val entries by viewModel.allEntries.collectAsState()
    val selectedDateMillis by viewModel.selectedDate.collectAsState()
    val profileManager = viewModel.userProfileManager
    var showMealSelector by remember { androidx.compose.runtime.mutableStateOf(false) }
    
    // We can group entries by meal type
    val breakfastEntries = entries.filter { it.mealType == "Bữa sáng" }
    val lunchEntries = entries.filter { it.mealType == "Bữa trưa" }
    val dinnerEntries = entries.filter { it.mealType == "Bữa tối" }
    val snackEntries = entries.filter { it.mealType == "Bữa phụ" }

    val totalCalories = entries.sumOf { it.calories }.toFloat()
    val totalProtein = entries.sumOf { it.protein }.toFloat()
    val totalCarbs = entries.sumOf { it.carbs }.toFloat()
    val totalFat = entries.sumOf { it.fat }.toFloat()

    val calorieGoal = profileManager.getDailyCalorieGoal()
    val breakfastGoal = profileManager.breakfastGoal
    val lunchGoal = profileManager.lunchGoal
    val dinnerGoal = profileManager.dinnerGoal
    val snackGoal = profileManager.snackGoal

    Scaffold(
        bottomBar = {
            BottomNavBar(navController)
        },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showMealSelector = true },
                shape = CircleShape,
                containerColor = Color(0xFF333333),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Food")
            }
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                HeaderSection(selectedDateMillis) { newDate ->
                    viewModel.setSelectedDate(newDate)
                }
            }
            item {
                CalorieSummary(totalCalories, calorieGoal, totalCarbs, totalProtein, totalFat, profileManager.stepsToday)
            }
            item {
                Text(
                    text = "Các bữa ăn",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                // 2x2 Grid for Meals
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MealCard(
                            modifier = Modifier.weight(1f),
                            title = "Bữa sáng",
                            entries = breakfastEntries,
                            recommended = breakfastGoal,
                            icon = "🥐",
                            navController = navController
                        )
                        MealCard(
                            modifier = Modifier.weight(1f),
                            title = "Bữa trưa",
                            entries = lunchEntries,
                            recommended = lunchGoal,
                            icon = "🍱",
                            navController = navController
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MealCard(
                            modifier = Modifier.weight(1f),
                            title = "Bữa tối",
                            entries = dinnerEntries,
                            recommended = dinnerGoal,
                            icon = "🥗",
                            navController = navController
                        )
                        MealCard(
                            modifier = Modifier.weight(1f),
                            title = "Bữa phụ",
                            entries = snackEntries,
                            recommended = snackGoal,
                            icon = "🍔",
                            navController = navController
                        )
                    }
                }
            }
            
            item {
                ActivitySection(profileManager, viewModel)
            }
            item {
                MeasurementSection(profileManager, viewModel)
            }
            item {
                WaterSection(viewModel)
            }
        }
    }
    
    if (showMealSelector) {
        AlertDialog(
            onDismissRequest = { showMealSelector = false },
            title = { Text("Thêm vào bữa ăn nào?") },
            text = {
                Column {
                    listOf("Bữa sáng", "Bữa trưa", "Bữa tối", "Bữa phụ").forEach { meal ->
                        TextButton(
                            onClick = { 
                                showMealSelector = false
                                navController.navigate("add?mealType=$meal")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(meal, fontSize = 18.sp, color = Color.Black)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMealSelector = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
fun ActivitySection(profileManager: com.nutriscan.data.local.UserProfileManager, viewModel: MainViewModel) {
    val steps = profileManager.stepsToday
    val stepGoal = profileManager.dailyStepGoal
    val progress = (steps.toFloat() / stepGoal).coerceIn(0f, 1f)
    val activeCal by viewModel.activeCaloriesBurned.collectAsState()
    val totalCalBurned = (steps * 0.04).toInt() + activeCal.toInt()
    
    var showActivityDialog by remember { androidx.compose.runtime.mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Hoạt động", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Xem thêm", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.clickable { showActivityDialog = true })
    }
    
    // Main Activity Card
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCA28))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("👟", fontSize = 32.sp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$steps bước", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${String.format("%.1f", steps * 0.0008)} km, $totalCalBurned kcal", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Text("🏃", fontSize = 32.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Progress Bar
            Box(
                modifier = Modifier.fillMaxWidth().height(12.dp).background(Color.White.copy(alpha = 0.3f), CircleShape)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(progress).height(12.dp).background(Color.White, CircleShape)
                )
            }
        }
    }
    
    // Small activity stats
    Row(modifier = Modifier.padding(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(60.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)).clickable { showActivityDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Thêm", color = Color.Gray, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(60.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🔥", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("$totalCalBurned kcal", color = Color.Gray, fontSize = 14.sp)
        }
    }
    
    if (showActivityDialog) {
        AlertDialog(
            onDismissRequest = { showActivityDialog = false },
            title = { Text("Thêm hoạt động") },
            text = {
                Column {
                    listOf(
                        "Đi bộ (30 phút) - 120 kcal" to 120f,
                        "Chạy bộ (1 km) - 60 kcal" to 60f,
                        "Chạy bộ (5 km) - 300 kcal" to 300f,
                        "Chạy bộ (10 km) - 600 kcal" to 600f,
                        "Đạp xe (30 phút) - 150 kcal" to 150f
                    ).forEach { (activity, calories) ->
                        TextButton(
                            onClick = {
                                viewModel.addActiveCalories(calories)
                                showActivityDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(activity, fontSize = 16.sp, color = Color.Black)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showActivityDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
fun MeasurementSection(profileManager: com.nutriscan.data.local.UserProfileManager, viewModel: MainViewModel) {
    var weightState by remember { androidx.compose.runtime.mutableStateOf(profileManager.currentWeightKg) }
    var showMoreStats by remember { androidx.compose.runtime.mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Các số đo", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(
            if (showMoreStats) "Thu gọn" else "Xem thêm", 
            color = Color.Gray, 
            fontSize = 14.sp, 
            modifier = Modifier.clickable { showMoreStats = !showMoreStats }
        )
    }
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF616161))
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Cân nặng", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Mục tiêu: ${profileManager.targetWeightKg} kg", color = Color.LightGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(36.dp).background(Color.Transparent, CircleShape)
                        .border(1.dp, Color.White, CircleShape).clickable { 
                            weightState -= 0.5f 
                            profileManager.currentWeightKg = weightState
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("-", color = Color.White, fontSize = 24.sp)
                }
                Text("${weightState} kg", color = Color.White, fontSize = 32.sp)
                Box(
                    modifier = Modifier.size(36.dp).background(Color.Transparent, CircleShape)
                        .border(1.dp, Color.White, CircleShape).clickable { 
                            weightState += 0.5f 
                            profileManager.currentWeightKg = weightState
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Color.White, fontSize = 24.sp)
                }
            }
        }
    }

    androidx.compose.animation.AnimatedVisibility(visible = showMoreStats) {
        val bodyFat by viewModel.bodyFat.collectAsState()
        val bloodPressure by viewModel.bloodPressure.collectAsState()
        val muscleMass by viewModel.muscleMass.collectAsState()
        val bloodSugar by viewModel.bloodSugar.collectAsState()
        
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            // Tỉ lệ mỡ
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Tỉ lệ mỡ:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.updateBodyFat(bodyFat - 0.5f) }, modifier = Modifier.size(32.dp)) {
                        Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${String.format("%.1f", bodyFat)} %", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { viewModel.updateBodyFat(bodyFat + 0.5f) }, modifier = Modifier.size(32.dp)) {
                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            // Khối cơ
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Khối cơ:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.updateMuscleMass(muscleMass - 0.5f) }, modifier = Modifier.size(32.dp)) {
                        Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${String.format("%.1f", muscleMass)} kg", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { viewModel.updateMuscleMass(muscleMass + 0.5f) }, modifier = Modifier.size(32.dp)) {
                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            // Đường huyết
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Đường huyết:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.updateBloodSugar(bloodSugar - 0.1f) }, modifier = Modifier.size(32.dp)) {
                        Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${String.format("%.1f", bloodSugar)} mmol/L", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { viewModel.updateBloodSugar(bloodSugar + 0.1f) }, modifier = Modifier.size(32.dp)) {
                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            // Huyết áp (không có nút +/- đơn giản vì là 2 số)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Huyết áp:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("$bloodPressure mmHg", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
            }
        }
    }
}

@Composable
fun WaterSection(viewModel: MainViewModel) {
    val waterIntake by viewModel.waterIntake.collectAsState()
    val waterGoal = 2.0f

    Text(
        "Nước uống",
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
    )
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F5FE))
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Nước", color = Color(0xFF0277BD), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Mục tiêu: $waterGoal L", color = Color(0xFF0277BD).copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Text("${String.format("%.2f", waterIntake)} L", color = Color(0xFF0277BD), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Generate 8 glasses based on progress
                val filledGlasses = (waterIntake / 0.25f).toInt()
                repeat(8) { index ->
                    val isFilled = index < filledGlasses
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isFilled) Color(0xFF29B6F6) else Color.White)
                            .clickable { viewModel.addWater(0.25f) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (index == filledGlasses) {
                            Text("+", color = Color(0xFF29B6F6), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderSection(selectedDateMillis: Long, onDateSelected: (Long) -> Unit) {
    var showDatePicker by remember { androidx.compose.runtime.mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    val context = androidx.compose.ui.platform.LocalContext.current

    val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
    val dateStr = sdf.format(java.util.Date(selectedDateMillis))
    
    val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    val weekNumber = cal.get(Calendar.WEEK_OF_YEAR)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Tuần $weekNumber", fontSize = 16.sp, color = Color.Gray)
        IconButton(onClick = { showDatePicker = true }) {
            Icon(Icons.Default.DateRange, contentDescription = "Calendar", tint = Color.Gray)
        }
    }
    Text(
        if (isSameDay(selectedDateMillis, System.currentTimeMillis())) "Hôm nay" else "Ngày $dateStr",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(it)
                    }
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Hủy")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

@Composable
fun CalorieSummary(totalCalories: Float, goal: Float, carbs: Float, protein: Float, fat: Float, steps: Int) {
    val remaining = (goal - totalCalories).coerceAtLeast(0f)
    val progress = (totalCalories / goal).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress)
    
    val calBurned = (steps * 0.04).toInt()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Bạn vẫn có thể ăn ${remaining.toInt()} calo",
            fontSize = 16.sp,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        // Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E0E0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF81C784))
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${totalCalories.toInt()} calo đã ăn", fontSize = 14.sp, color = Color.Gray)
            Text("Mục tiêu: ${goal.toInt()}", fontSize = 14.sp, color = Color.Gray)
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Activity Burn Box on the left
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("$calBurned kcal", color = Color(0xFFE57373), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Macro Circles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MacroCircleWithLabel("Carbs", carbs, 309f, Color(0xFFF06292))
            MacroCircleWithLabel("Protein", protein, 123f, Color(0xFF64B5F6))
            MacroCircleWithLabel("Fat", fat, 82f, Color(0xFFFFB74D))
        }
    }
}

@Composable
fun MacroCircleWithLabel(label: String, amount: Float, goal: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            MacroCircle(progress = (amount / goal).coerceIn(0f, 1f), color = color, size = 80)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${amount.toInt()}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
                Text("/ ${goal.toInt()}g", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, color = color, fontSize = 14.sp)
    }
}

@Composable
fun MacroCircle(progress: Float, color: Color, size: Int = 36) {
    val animatedProgress by animateFloatAsState(targetValue = progress)
    Canvas(modifier = Modifier.size(size.dp)) {
        drawCircle(
            color = Color(0xFFEEEEEE),
            style = Stroke(width = 6.dp.toPx())
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun MealCard(
    modifier: Modifier = Modifier,
    title: String,
    entries: List<FoodEntryEntity>,
    recommended: Int,
    icon: String,
    navController: NavController
) {
    val totalCalories = entries.sumOf { it.calories }.toInt()
    
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { navController.navigate("add?mealType=$title") },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF81C784)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 48.sp)
            }
            
            Column {
                Text("$totalCalories kcal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Khuyến nghị: $recommended kcal", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { navController.navigate("home") }
            ) {
                Icon(Icons.Outlined.List, contentDescription = "Nhật ký")
                Text("Nhật ký", fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(48.dp)) // Space for FAB
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { navController.navigate("profile") }
            ) {
                Icon(Icons.Default.Person, contentDescription = "Hồ sơ")
                Text("Hồ sơ", fontSize = 12.sp)
            }
        }
    }
}
