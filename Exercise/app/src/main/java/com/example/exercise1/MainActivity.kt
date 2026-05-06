package com.example.exercise1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

data class Product(
    val name: String,
    val price: Double,
    val image: Int,
    val description: String
)

data class CartItem(
    val product: Product,
    val quantity: Int
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WatchStoreApp()
        }
    }
}

@Composable
fun WatchStoreApp() {

    val navController = rememberNavController()

    val products = listOf(

        Product(
            "Rolex",
            500.0,
            R.drawable.rolex,
            "Experience premium luxury with Rolex. Crafted using Swiss precision engineering, this elegant watch offers timeless design, durability, and sophisticated styling suitable for formal and premium occasions."
        ),

        Product(
            "Apple Watch",
            300.0,
            R.drawable.apple_watch,
            "Stay connected with Apple Watch featuring fitness tracking, heart-rate monitoring, smart notifications, and a sleek modern design for everyday convenience."
        ),

        Product(
            "Casio",
            120.0,
            R.drawable.casio,
            "Casio sports watch designed for durability and performance. Water resistant with long battery life, perfect for outdoor activities and daily wear."
        ),

        Product(
            "Fossil",
            250.0,
            R.drawable.fossil,
            "Fossil combines modern fashion with classic craftsmanship. Stylish, comfortable, and suitable for both casual and professional environments."
        ),

        Product(
            "Black Classic",
            200.0,
            R.drawable.watch_black,
            "Minimal black dial watch featuring a clean elegant design that perfectly matches both casual and formal outfits."
        ),

        Product(
            "Golden Elite",
            550.0,
            R.drawable.watch_gold,
            "Premium golden luxury watch designed to deliver bold style, sophistication, and a premium look for special occasions."
        )
    )

    val cart = remember {
        mutableStateListOf<CartItem>()
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {

            SplashScreen(navController)
        }

        composable("home") {

            HomeScreen(
                products = products,
                cart = cart,
                navController = navController
            )
        }

        composable("detail/{index}") { backStack ->

            val index =
                backStack.arguments?.getString("index")?.toInt() ?: 0

            DetailScreen(
                product = products[index],
                cart = cart,
                navController = navController
            )
        }

        composable("cart") {

            CartScreen(
                cart = cart,
                navController = navController
            )
        }
    }
}

@Composable
fun SplashScreen(navController: NavHostController) {

    LaunchedEffect(Unit) {

        delay(2500)

        navController.navigate("home") {
            popUpTo("splash") {
                inclusive = true
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // FULL SCREEN BACKGROUND IMAGE
        Image(
            painter = painterResource(R.drawable.banner),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // DARK OVERLAY EFFECT
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        // CENTER CONTENT
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Smart Watch Store",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Luxury Watches Collection",
                color = Color.LightGray,
                fontSize = 16.sp
            )
        }
    }
}
@Composable
fun HomeScreen(
    products: List<Product>,
    cart: MutableList<CartItem>,
    navController: NavHostController
) {

    Column {

        Image(
            painter = painterResource(R.drawable.banner),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Popular Watches",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Box {

                IconButton(
                    onClick = {
                        navController.navigate("cart")
                    }
                ) {
                    Icon(Icons.Default.ShoppingCart, null)
                }

                if (cart.isNotEmpty()) {

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                Color.Red,
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {

                        Text(
                            "${cart.sumOf { it.quantity }}",
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp)
        ) {

            itemsIndexed(products) { index, product ->

                ProductCard(
                    product = product,
                    cart = cart,
                    onClick = {
                        navController.navigate("detail/$index")
                    }
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    cart: MutableList<CartItem>,
    onClick: () -> Unit
) {

    val index =
        cart.indexOfFirst { it.product.name == product.name }

    val quantity =
        if (index >= 0) cart[index].quantity else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .padding(6.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(product.image),
                    contentDescription = null,
                    modifier = Modifier.size(125.dp)
                )
            }

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$${product.price}"
            )

            if (quantity == 0) {

                Button(
                    onClick = {
                        cart.add(
                            CartItem(product, 1)
                        )
                    }
                ) {
                    Text("Add")
                }

            } else {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Button(
                        onClick = {

                            if (quantity > 1) {

                                cart[index] =
                                    cart[index].copy(
                                        quantity = quantity - 1
                                    )

                            } else {

                                cart.removeAt(index)
                            }
                        }
                    ) {
                        Text("-")
                    }

                    Text(
                        "$quantity",
                        modifier = Modifier.padding(8.dp),
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {

                            cart[index] =
                                cart[index].copy(
                                    quantity = quantity + 1
                                )
                        }
                    ) {
                        Text("+")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    product: Product,
    cart: MutableList<CartItem>,
    navController: NavHostController
) {

    var addedMessage by remember {
        mutableStateOf("")
    }

    Column {

        TopAppBar(
            title = {
                Text("Product Details")
            },

            navigationIcon = {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp)
        ) {

            Image(
                painter = painterResource(product.image),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = product.name,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$${product.price}",
                color = Color.Gray,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "⭐ 4.5 (230 reviews)",
                color = Color(0xFFFFA000),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = product.description,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Key Features",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("• Premium build quality")
            Text("• Water resistant")
            Text("• Stylish modern design")
            Text("• 1 year manufacturer warranty")
            Text("• Comfortable premium strap")

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Why choose this watch?",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "This watch combines style, durability, and premium craftsmanship to provide an elegant experience suitable for both everyday use and special occasions."
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {

                    val index =
                        cart.indexOfFirst {
                            it.product.name == product.name
                        }

                    if (index >= 0) {

                        val updated =
                            cart[index].copy(
                                quantity = cart[index].quantity + 1
                            )

                        cart[index] = updated

                        addedMessage =
                            "Added ✓ (Qty: ${updated.quantity})"

                    } else {

                        cart.add(
                            CartItem(product, 1)
                        )

                        addedMessage =
                            "Added ✓ (Qty: 1)"
                    }
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Add to Cart")
            }

            if (addedMessage.isNotEmpty()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = addedMessage,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cart: MutableList<CartItem>,
    navController: NavHostController
) {

    val total =
        cart.sumOf {
            it.product.price * it.quantity
        }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopAppBar(
            title = {
                Text("My Cart")
            },

            navigationIcon = {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(10.dp)
        ) {

            items(cart) { item ->

                val index = cart.indexOf(item)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Image(
                            painter = painterResource(item.product.image),
                            contentDescription = null,
                            modifier = Modifier.size(65.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = item.product.name,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "$${item.product.price}"
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Button(
                                onClick = {

                                    if (item.quantity > 1) {

                                        cart[index] =
                                            item.copy(
                                                quantity = item.quantity - 1
                                            )

                                    } else {

                                        cart.removeAt(index)
                                    }
                                }
                            ) {
                                Text("-")
                            }

                            Text(
                                text = "${item.quantity}",
                                modifier = Modifier.padding(8.dp),
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = {

                                    cart[index] =
                                        item.copy(
                                            quantity = item.quantity + 1
                                        )
                                }
                            ) {
                                Text("+")
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF6750A4))
                .padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "TOTAL",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$${"%.2f".format(total)}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}