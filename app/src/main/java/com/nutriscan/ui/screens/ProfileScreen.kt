package com.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.navigation.NavController
import com.nutriscan.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: MainViewModel) {
    val profileManager = viewModel.userProfileManager
    var showEditDialog by remember { mutableStateOf(false) }

    // Read values dynamically
    val name = profileManager.name
    val age = profileManager.age
    val height = profileManager.heightCm
    val weight = profileManager.currentWeightKg
    val targetWeight = profileManager.targetWeightKg
    val bmi = profileManager.getBmi()
    val calorieGoal = profileManager.getDailyCalorieGoal()
    val stepGoal = profileManager.dailyStepGoal

    val bmiCategory = when {
        bmi < 18.5f -> "Thiếu cân"
        bmi < 25f -> "Bình thường"
        bmi < 30f -> "Thừa cân"
        else -> "Béo phì"
    }

    if (showEditDialog) {
        EditProfileDialog(profileManager, onDismiss = { showEditDialog = false })
    }
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.Gray)
                }
            }
        },
        bottomBar = {
            BottomNavBar(navController)
        },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add") },
                shape = CircleShape,
                containerColor = Color(0xFF333333),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Food")
            }
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Hồ sơ",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            // User Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color(0xFFFFC107), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👱", fontSize = 48.sp)
                }
                Spacer(modifier = Modifier.width(24.dp))
                Column {
                    Text(name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👦 $age tuổi", color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("📏 ${height.toInt()} cm", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }

            // Goal Section
            Text(
                "Mục tiêu",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val weightDiff = weight - targetWeight
                    val titleText = if (weightDiff > 0) "Cần giảm ${String.format("%.1f", weightDiff)} kg" else "Đã đạt mục tiêu!"
                    Text(titleText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Tiếp tục cố gắng nhé!", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Progress Bar
                    val initialWeight = weight + 5f // Dummy initial for visual
                    val progress = ((initialWeight - weight) / (initialWeight - targetWeight)).coerceIn(0.01f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color(0xFFE0E0E0), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(8.dp)
                                .background(Color(0xFF81C784), CircleShape)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${weight} kg ▼", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${targetWeight} kg", fontSize = 14.sp)
                    }
                }
            }
            
            var weightState by remember { mutableStateOf(weight) }
            var heightState by remember { mutableStateOf(height) }
            var expanded by remember { mutableStateOf(false) }

            val bodyFat by viewModel.bodyFat.collectAsState()
            val bloodPressure by viewModel.bloodPressure.collectAsState()
            val muscleMass by viewModel.muscleMass.collectAsState()
            
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("• Mục tiêu: ${if (weightState > targetWeight) "Giảm cân" else "Giữ/Tăng cân"}", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp))
                
                // Cân nặng
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("• Cân nặng:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { 
                            weightState -= 0.5f
                            profileManager.currentWeightKg = weightState
                        }, modifier = Modifier.size(32.dp)) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("${weightState} kg", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { 
                            weightState += 0.5f
                            profileManager.currentWeightKg = weightState
                        }, modifier = Modifier.size(32.dp)) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                // Chiều cao
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("• Chiều cao:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { 
                            heightState -= 1f
                            profileManager.heightCm = heightState
                        }, modifier = Modifier.size(32.dp)) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("${heightState.toInt()} cm", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { 
                            heightState += 1f
                            profileManager.heightCm = heightState
                        }, modifier = Modifier.size(32.dp)) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                val currentBmi = weightState / ((heightState / 100f) * (heightState / 100f))
                Text("• BMI: ${String.format("%.1f", currentBmi)}", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp))
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = if (expanded) "Thu gọn ▴" else "Xem thêm ▾",
                    color = Color(0xFF0277BD),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { expanded = !expanded }.padding(vertical = 8.dp)
                )
                
                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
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
                        
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text("Huyết áp:", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text("$bloodPressure mmHg", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                        }
                    }
                }
            }
            
            // Analysis Section
            Text(
                "Phân tích",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalysisCard(
                    title = "Năng lượng",
                    icon = "🔥",
                    bgColor = Color(0xFFFFCA26),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("statistics") }
                )
                Spacer(modifier = Modifier.width(16.dp))
                AnalysisCard(
                    title = "Chế độ ăn",
                    icon = "🍖",
                    bgColor = Color(0xFFF48FB1),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("statistics") }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalysisCard(
                    title = "Nước uống",
                    icon = "💧",
                    bgColor = Color(0xFF29B6F6),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("statistics") }
                )
                Spacer(modifier = Modifier.width(16.dp))
                AnalysisCard(
                    title = "Hoạt động",
                    icon = "🏃",
                    bgColor = Color(0xFF26A69A),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("statistics") }
                )
            }
            
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun AnalysisCard(title: String, icon: String, bgColor: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(bgColor, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 40.sp)
        }
        if (title.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.Gray, fontSize = 14.sp)
        }
    }
}

@Composable
fun EditProfileDialog(profileManager: com.nutriscan.data.local.UserProfileManager, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(profileManager.name) }
    var age by remember { mutableStateOf(profileManager.age.toString()) }
    var height by remember { mutableStateOf(profileManager.heightCm.toString()) }
    var weight by remember { mutableStateOf(profileManager.currentWeightKg.toString()) }
    var targetWeight by remember { mutableStateOf(profileManager.targetWeightKg.toString()) }
    var stepGoal by remember { mutableStateOf(profileManager.dailyStepGoal.toString()) }
    var calGoal by remember { mutableStateOf(profileManager.manualCalorieGoal.takeIf { it > 0 }?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh sửa Hồ sơ") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên") })
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Tuổi") })
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Chiều cao (cm)") })
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Cân nặng hiện tại (kg)") })
                OutlinedTextField(value = targetWeight, onValueChange = { targetWeight = it }, label = { Text("Cân nặng mục tiêu (kg)") })
                OutlinedTextField(value = stepGoal, onValueChange = { stepGoal = it }, label = { Text("Mục tiêu bước chân") })
                OutlinedTextField(value = calGoal, onValueChange = { calGoal = it }, label = { Text("Mục tiêu Calo (để trống sẽ tự tính)") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                profileManager.name = name
                age.toIntOrNull()?.let { profileManager.age = it }
                height.toFloatOrNull()?.let { profileManager.heightCm = it }
                weight.toFloatOrNull()?.let { profileManager.currentWeightKg = it }
                targetWeight.toFloatOrNull()?.let { profileManager.targetWeightKg = it }
                stepGoal.toIntOrNull()?.let { profileManager.dailyStepGoal = it }
                profileManager.manualCalorieGoal = calGoal.toFloatOrNull() ?: 0f
                onDismiss()
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
