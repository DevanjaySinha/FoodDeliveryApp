package com.example.fooddeliveryapp.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fooddeliveryapp.model.Food
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var cartCount by remember { mutableIntStateOf(0) }
    
    // Using a state list for favorites so the UI updates reactively
    val favoriteFoods = remember { mutableStateListOf<Food>() }
    
    val allFoods = remember {
        listOf(
            Food("Double Cheese Burger", "₹199", "Burger"),
            Food("Pepperoni Pizza", "₹299", "Pizza"),
            Food("Club Sandwich", "₹149", "Sandwich"),
            Food("Masala French Fries", "₹99", "Snacks"),
            Food("Vanilla Cold Coffee", "₹120", "Drinks"),
            Food("Steamed Momos", "₹180", "Momos"),
            Food("Veggie Delight Pizza", "₹249", "Pizza"),
            Food("Coca-Cola", "₹69", "Drinks"),
            Food("Vanilla IceCream", "₹89", "Desserts"),
            Food("Chicken Burger", "₹220", "Burger")
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when(selectedTab) {
                            0 -> "Foodie"
                            1 -> "Favorites"
                            else -> "My Profile"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 && cartCount > 0) {
                ExtendedFloatingActionButton(
                    onClick = { 
                        scope.launch {
                            snackbarHostState.showSnackbar("Proceeding to checkout...")
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.ShoppingCart, "Cart")
                    Spacer(Modifier.width(8.dp))
                    Text("Checkout ($cartCount)")
                }
            }
        },
        bottomBar = {
            BottomBar(
                selectedItem = selectedTab,
                onItemSelected = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Crossfade(targetState = selectedTab, label = "TabTransition") { tabIndex ->
                when (tabIndex) {
                    0 -> {
                        // --- HOME TAB ---
                        val filteredFoods = remember(searchQuery, selectedCategory) {
                            allFoods.filter { food ->
                                val matchesSearch = food.name.contains(searchQuery, ignoreCase = true)
                                val matchesCategory = if (selectedCategory == "All") true 
                                                     else food.category.equals(selectedCategory, ignoreCase = true)
                                matchesSearch && matchesCategory
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            item {
                                Text(
                                    "Find the best food\naround you",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 32.sp
                                    ),
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    leadingIcon = { Icon(Icons.Default.Search, null) },
                                    placeholder = { Text("Search delicious food...") },
                                    shape = MaterialTheme.shapes.medium,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                CategoryRow(
                                    selectedCategory = selectedCategory,
                                    onCategorySelected = { selectedCategory = it }
                                )

                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Text(
                                    "Recommended for you",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }

                            if (filteredFoods.isEmpty()) {
                                item {
                                    Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                                        Text("No food found for \"$searchQuery\"", color = Color.Gray)
                                    }
                                }
                            } else {
                                items(filteredFoods) { food ->
                                    FoodCard(
                                        food = food,
                                        isFavorite = favoriteFoods.any { it.name == food.name },
                                        onAddClick = {
                                            cartCount++
                                            scope.launch { snackbarHostState.showSnackbar("Added ${food.name} to cart") }
                                        },
                                        onFavoriteClick = {
                                            if (favoriteFoods.any { it.name == food.name }) {
                                                favoriteFoods.removeAll { it.name == food.name }
                                            } else {
                                                favoriteFoods.add(food)
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                    }
                    1 -> {
                        // --- FAVORITES TAB ---
                        if (favoriteFoods.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp),
                                    tint = Color.LightGray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No Favorites Yet", style = MaterialTheme.typography.titleLarge)
                                Text("Tap the heart on any food to save it!", color = Color.Gray)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                items(favoriteFoods) { food ->
                                    FoodCard(
                                        food = food,
                                        isFavorite = true,
                                        onAddClick = {
                                            cartCount++
                                            scope.launch { snackbarHostState.showSnackbar("Added ${food.name} to cart") }
                                        },
                                        onFavoriteClick = { favoriteFoods.removeAll { it.name == food.name } }
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                    }
                    2 -> {
                        // --- PROFILE TAB ---
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("John Doe", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text("Premium Member", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                                
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                            
                            items(listOf(
                                "My Orders" to Icons.AutoMirrored.Filled.ListAlt,
                                "Addresses" to Icons.Default.LocationOn,
                                "Payments" to Icons.Default.Payment,
                                "Notifications" to Icons.Default.Notifications,
                                "Settings" to Icons.Default.Settings
                            )) { (title, icon) ->
                                ProfileMenuItem(title, icon)
                            }
                            
                            item {
                                Spacer(modifier = Modifier.height(32.dp))
                                Button(
                                    onClick = { },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f), contentColor = Color.Red),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Logout")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuItem(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        onClick = { /* Handle click */ },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(text, style = MaterialTheme.typography.bodyLarge)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
