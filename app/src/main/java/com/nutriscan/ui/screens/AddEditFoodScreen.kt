package com.nutriscan.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.nutriscan.data.remote.OffProduct
import com.nutriscan.data.remote.OffNutriments
import com.nutriscan.viewmodel.AddFoodViewModel
import com.nutriscan.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFoodScreen(
    navController: NavController,
    viewModel: MainViewModel,
    addFoodViewModel: AddFoodViewModel,
    foodId: Int?,
    defaultMealType: String
) {
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by addFoodViewModel.searchResults.collectAsState()
    val isLoading by addFoodViewModel.isLoading.collectAsState()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tất cả", "Thực phẩm", "Món ăn")
    
    var showManualDialog by remember { mutableStateOf(false) }
    
    // For confirmation dialog
    var productToConfirm by remember { mutableStateOf<OffProduct?>(null) }
    
    // Added entries for this meal
    val allEntries by viewModel.allEntries.collectAsState()
    val addedEntries = allEntries.filter { it.mealType == defaultMealType }

    val suggestedFoods = remember {
        listOf(
            OffProduct("1", "Phở bò", null, OffNutriments(350.0, 15.0, 45.0, 10.0)),
            OffProduct("2", "Bún chả", null, OffNutriments(450.0, 20.0, 50.0, 15.0)),
            OffProduct("3", "Bánh mì thịt", null, OffNutriments(300.0, 12.0, 35.0, 12.0)),
            OffProduct("4", "Cơm tấm sườn", null, OffNutriments(550.0, 25.0, 65.0, 20.0)),
            OffProduct("5", "Trà sữa chân trâu", null, OffNutriments(350.0, 2.0, 60.0, 10.0)),
            OffProduct("6", "Gỏi cuốn", null, OffNutriments(150.0, 8.0, 20.0, 3.0)),
            OffProduct("7", "Mì xào hải sản", null, OffNutriments(400.0, 18.0, 50.0, 12.0)),
            OffProduct("8", "Cà phê sữa đá", null, OffNutriments(120.0, 2.0, 15.0, 4.0)),
            OffProduct("9", "Bánh xèo", null, OffNutriments(300.0, 10.0, 30.0, 15.0)),
            OffProduct("10", "Xôi xéo", null, OffNutriments(400.0, 8.0, 60.0, 10.0)),
            OffProduct("11", "Bún riêu cua", null, OffNutriments(320.0, 14.0, 40.0, 8.0)),
            OffProduct("12", "Cháo sườn", null, OffNutriments(250.0, 10.0, 35.0, 5.0)),
            OffProduct("13", "Súp cua", null, OffNutriments(200.0, 12.0, 20.0, 4.0)),
            OffProduct("14", "Bánh cuốn", null, OffNutriments(280.0, 8.0, 40.0, 6.0)),
            OffProduct("15", "Kem tươi", null, OffNutriments(200.0, 4.0, 25.0, 10.0)),
            OffProduct("16", "Salad gà", null, OffNutriments(220.0, 25.0, 10.0, 8.0)),
            OffProduct("17", "Gà rán", null, OffNutriments(500.0, 20.0, 30.0, 25.0)),
            OffProduct("18", "Pizza thập cẩm", null, OffNutriments(260.0, 12.0, 30.0, 10.0)),
            OffProduct("19", "Cơm chiên dương châu", null, OffNutriments(450.0, 15.0, 60.0, 18.0)),
            OffProduct("20", "Bò né", null, OffNutriments(480.0, 30.0, 20.0, 30.0)),
            OffProduct("21", "Lẩu thái", null, OffNutriments(400.0, 25.0, 40.0, 15.0)),
            OffProduct("22", "Mực nướng", null, OffNutriments(150.0, 30.0, 5.0, 2.0)),
            OffProduct("23", "Ốc hương xào me", null, OffNutriments(250.0, 15.0, 20.0, 12.0)),
            OffProduct("24", "Bia (1 lon)", null, OffNutriments(140.0, 1.0, 10.0, 0.0)),
            OffProduct("25", "Nước ép cam", null, OffNutriments(110.0, 1.0, 25.0, 0.0)),
            OffProduct("26", "Sinh tố bơ", null, OffNutriments(300.0, 4.0, 35.0, 15.0)),
            OffProduct("27", "Thịt luộc", null, OffNutriments(280.0, 25.0, 0.0, 20.0)),
            OffProduct("28", "Rau muống xào tỏi", null, OffNutriments(120.0, 3.0, 10.0, 8.0)),
            OffProduct("29", "Trứng ốp la", null, OffNutriments(150.0, 12.0, 1.0, 10.0)),
            OffProduct("30", "Khoai lang luộc", null, OffNutriments(120.0, 2.0, 28.0, 0.0))
        )
    }

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f).height(50.dp),
                        placeholder = { Text("Tìm kiếm") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            addFoodViewModel.searchFood(searchQuery)
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFF5F5F5),
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("📷", fontSize = 24.sp) // Mock barcode scanner
                }
                
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color.Black
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showManualDialog = true },
                icon = { Icon(Icons.Default.Add, "Manual Entry") },
                text = { Text("Thêm thủ công") },
                containerColor = Color(0xFF6B4EFF),
                contentColor = Color.White
            )
        },
        containerColor = Color.White
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                val listToDisplay = if (searchQuery.isNotEmpty()) searchResults else suggestedFoods
                
                // Show added entries
                if (searchQuery.isEmpty() && addedEntries.isNotEmpty()) {
                    item {
                        Text(
                            "Món đã thêm",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp),
                            color = Color(0xFF81C784)
                        )
                    }
                    items(addedEntries) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEEEEEE),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF81C784), modifier = Modifier.padding(12.dp))
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = entry.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                Text(text = "${entry.calories.toInt()} kcal", fontSize = 14.sp, color = Color.Gray)
                            }
                            
                            IconButton(onClick = { viewModel.deleteEntry(entry) }) {
                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                    }
                }
                
                if (searchQuery.isEmpty()) {
                    item {
                        Text(
                            "Đề xuất món ăn",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    }
                }
                
                items(listToDisplay) { product ->
                    val cal = product.nutriments?.energyKcal100g ?: 0.0
                    val protein = product.nutriments?.proteins100g ?: 0.0
                    val carbs = product.nutriments?.carbohydrates100g ?: 0.0
                    val fat = product.nutriments?.fat100g ?: 0.0
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                productToConfirm = product
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEEEEEE),
                            modifier = Modifier.size(48.dp)
                        ) {
                            if (product.imageUrl != null) {
                                AsyncImage(
                                    model = product.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.LightGray, modifier = Modifier.padding(12.dp))
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = product.productName ?: "Unknown", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(text = "${cal.toInt()} kcal", fontSize = 14.sp, color = Color(0xFF81C784))
                        }
                        
                        Text(">", color = Color.LightGray, fontSize = 20.sp)
                    }
                    HorizontalDivider(color = Color(0xFFF5F5F5))
                }
                
                if (searchResults.isEmpty() && searchQuery.isNotEmpty()) {
                    item {
                        Text(
                            text = "Không tìm thấy kết quả. Bạn có thể nhấn 'Thêm thủ công' để tự tạo.",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
    
    if (productToConfirm != null) {
        AlertDialog(
            onDismissRequest = { productToConfirm = null },
            title = { Text("Xác nhận") },
            text = { Text("Bạn có đồng ý thêm '${productToConfirm?.productName}' vào $defaultMealType không?") },
            confirmButton = {
                TextButton(onClick = {
                    val p = productToConfirm
                    if (p != null) {
                        viewModel.addEntry(
                            name = p.productName ?: "Unknown",
                            calories = p.nutriments?.energyKcal100g ?: 0.0,
                            protein = p.nutriments?.proteins100g ?: 0.0,
                            carbs = p.nutriments?.carbohydrates100g ?: 0.0,
                            fat = p.nutriments?.fat100g ?: 0.0,
                            mealType = defaultMealType,
                            imageUrl = p.imageUrl
                        )
                    }
                    productToConfirm = null
                }) {
                    Text("Đồng ý")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToConfirm = null }) {
                    Text("Hủy")
                }
            }
        )
    }
    
    if (showManualDialog) {
        var manualName by remember { mutableStateOf("") }
        var manualCal by remember { mutableStateOf("") }
        var manualProtein by remember { mutableStateOf("") }
        var manualCarbs by remember { mutableStateOf("") }
        var manualFat by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Thêm món thủ công", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = manualName, onValueChange = { manualName = it }, label = { Text("Tên món ăn") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = manualCal, onValueChange = { manualCal = it }, label = { Text("Năng lượng (kcal)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = manualProtein, onValueChange = { manualProtein = it }, label = { Text("Protein (g)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = manualCarbs, onValueChange = { manualCarbs = it }, label = { Text("Carb (g)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = manualFat, onValueChange = { manualFat = it }, label = { Text("Fat (g)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cal = manualCal.toDoubleOrNull() ?: 0.0
                        val p = manualProtein.toDoubleOrNull() ?: 0.0
                        val c = manualCarbs.toDoubleOrNull() ?: 0.0
                        val f = manualFat.toDoubleOrNull() ?: 0.0
                        
                        viewModel.addEntry(
                            name = if (manualName.isBlank()) "Món mới" else manualName,
                            calories = cal,
                            protein = p,
                            carbs = c,
                            fat = f,
                            mealType = defaultMealType,
                            imageUrl = null
                        )
                        showManualDialog = false
                        navController.navigateUp()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B4EFF))
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}
