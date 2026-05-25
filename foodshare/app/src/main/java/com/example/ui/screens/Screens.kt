@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.viewmodel.FoodShareViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Translation Utility
fun getTranslatedText(key: String, lang: String): String {
    val dict = mapOf(
        "English" to mapOf(
            "app_tagline" to "Share Food. Save Lives.",
            "reduce_waste" to "Reduce Food Waste",
            "donate" to "Donate Food",
            "find" to "Find Food",
            "volunteer" to "Volunteer",
            "emergency" to "Emergency Request",
            "meals" to "Meals Served",
            "saved" to "Total Food Saved",
            "active" to "Active Donations",
            "carbon" to "CO₂ Reduction",
            "nearbyNGO" to "Nearby NGO Suggestions",
            "ai_score" to "Standard Food Safety Analysis",
            "points" to "My Rescue Points",
            "settings" to "Settings & Language",
            "profile" to "My Profile",
            "notifications" to "Notifications Centre"
        ),
        "Tamil" to mapOf(
            "app_tagline" to "உணவைப் பகிர்ந்து கொள்ளுங்கள். உயிர்களைக் காப்பாற்றுங்கள்.",
            "reduce_waste" to "உணவு வீணாவதை குறையுங்கள்",
            "donate" to "உணவை தானம் செய்யுங்கள்",
            "find" to "உணவு தேடுங்கள்",
            "volunteer" to "தன்னார்வ சேவை",
            "emergency" to "அவசர உணவு தேவை",
            "meals" to "வழங்கப்பட்ட உணவுகள்",
            "saved" to "சேமிக்கப்பட்ட உணவு",
            "active" to "செயலில் இருக்கும் உணவுகள்",
            "carbon" to "கரிம உமிழ்வு சேமிப்பு",
            "nearbyNGO" to "அருகிலுள்ள NGOக்கள்",
            "ai_score" to "நிலையான உணவு பாதுகாப்பு பகுப்பாய்வு",
            "points" to "எனது உதவி புள்ளிகள்",
            "settings" to "அமைப்புகள் & மொழி",
            "profile" to "எனது சுயவிவரம்",
            "notifications" to "அறிவிப்பு பலகை"
        ),
        "Hindi" to mapOf(
            "app_tagline" to "भोजन दान करें। जीवन बचाएं।",
            "reduce_waste" to "भोजन की बर्बादी रोकें",
            "donate" to "भोजन दान करें",
            "find" to "भोजन खोजें",
            "volunteer" to "स्वयंसेवक बनें",
            "emergency" to "आपातकालीन अनुरोध",
            "meals" to "परोसा गया भोजन",
            "saved" to "कुल बचाया भोजन",
            "active" to "सक्रिय भोजन उपलब्ध",
            "carbon" to "कार्बन उत्सर्जन बचत",
            "nearbyNGO" to "अगल-बगल के एनजीओ",
            "ai_score" to "मानक खाद्य सुरक्षा विश्लेषण",
            "points" to "मेरे रेस्क्यू पॉइंट्स",
            "settings" to "सेटिंग्स और भाषा",
            "profile" to "प्रोफाइल विवरण",
            "notifications" to "सूचनाएं"
        )
    )
    return dict[lang]?.get(key) ?: dict["English"]?.get(key) ?: key
}

// Global Main Container implementing a custom state-based router to support deep linking and easy flow swapping
@Composable
fun FoodShareApp(viewModel: FoodShareViewModel) {
    var currentScreen by remember { mutableStateOf<String>("splash") }
    var selectedFoodIdForDetail by remember { mutableStateOf<String>("") }
    
    val currentUser by viewModel.currentUser.collectAsState()
    val lang = viewModel.currentLanguage.value

    var showChatAssistant by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(350)) togetherWith fadeOut(animationSpec = tween(350))
            },
            label = "screen_routing"
        ) { screen ->
            when (screen) {
                "splash" -> SplashScreen {
                    currentScreen = "onboarding"
                }
                "onboarding" -> OnboardingScreen(
                    onSkip = { currentScreen = "login" },
                    onComplete = { currentScreen = "login" }
                )
                "login" -> LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { currentScreen = "register" },
                    onLoginSuccess = { currentScreen = "home" }
                )
                "register" -> RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { currentScreen = "login" },
                    onRegisterSuccess = { currentScreen = "home" }
                )
                "home" -> HomeDashboard(
                    viewModel = viewModel,
                    onNavigate = { route -> currentScreen = route },
                    onSelectFoodDetail = { id ->
                        selectedFoodIdForDetail = id
                        currentScreen = "food_detail"
                    },
                    onTriggerAICopilot = { showChatAssistant = true }
                )
                "donate" -> DonateFoodScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" },
                    onSuccess = { currentScreen = "home" }
                )
                "listings" -> FoodListingsScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" },
                    onSelectDetail = { id ->
                        selectedFoodIdForDetail = id
                        currentScreen = "food_detail"
                    }
                )
                "food_detail" -> FoodDetailsScreen(
                    viewModel = viewModel,
                    foodId = selectedFoodIdForDetail,
                    onBack = { currentScreen = "listings" }
                )
                "search" -> FoodSearchScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" },
                    onSelectDetail = { id ->
                        selectedFoodIdForDetail = id
                        currentScreen = "food_detail"
                    }
                )
                "volunteer" -> VolunteerDashboardScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" }
                )
                "emergency" -> EmergencyRequestScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" },
                    onSuccess = { currentScreen = "home" }
                )
                "notifications" -> NotificationsScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" }
                )
                "analytics" -> AnalyticsScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" }
                )
                "profile" -> ProfileScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" },
                    onLogout = { currentScreen = "login" }
                )
                "settings" -> SettingsScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" }
                )
                "admin" -> AdminDashboardScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "home" }
                )
            }
        }
    }
}

// --------------------------------------------------
// 1. SPLASH SCREEN
// --------------------------------------------------
@Composable
fun SplashScreen(onComplete: () -> Unit) {
    val scale = remember { Animatable(0f) }
    
    LaunchedEffect(key1 = true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        delay(2600)
        onComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyPrimary, Color(0xFF031427))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale.value)
                    .background(OrangeSecondary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VolunteerActivism,
                    contentDescription = "FoodShare",
                    tint = Color.White,
                    modifier = Modifier.size(70.dp)
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "FoodShare",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Share Food. Save Lives.",
                color = OrangeSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = OrangeSecondary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// --------------------------------------------------
// 2. ONBOARDING SCREEN
// --------------------------------------------------
@Composable
fun OnboardingScreen(onSkip: () -> Unit, onComplete: () -> Unit) {
    var currentPage by remember { mutableStateOf(0) }
    
    val onboardingData = listOf(
        Triple(
            "Reduce Food Waste",
            "Donate excess food instead of throwing it away. Connect hoteliers, hosts, and households with rescuers.",
            Icons.Default.DeleteSweep
        ),
        Triple(
            "Help Needy People",
            "Instantly dispatch fresh nourishment to NGO shelters, orphanages, and disaster camps in real-time.",
            Icons.Default.Restaurant
        ),
        Triple(
            "Become a Volunteer",
            "Deliver food packages from suppliers to receivers, earn volunteer stars, and power community carbon offsets.",
            Icons.Default.DeliveryDining
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onSkip) {
                Text("Skip", color = NavyPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(NavyPrimary.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = onboardingData[currentPage].third,
                    contentDescription = null,
                    tint = OrangeSecondary,
                    modifier = Modifier.size(80.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = onboardingData[currentPage].first,
                color = NavyPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = onboardingData[currentPage].second,
                color = Color.Gray,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Indicator block
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            onboardingData.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(height = 8.dp, width = if (index == currentPage) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (index == currentPage) OrangeSecondary else NavyPrimary.copy(alpha = 0.3f))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (currentPage < 2) {
                    currentPage++
                } else {
                    onComplete()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_next_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                if (currentPage == 2) "Get Started" else "Continue",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// --------------------------------------------------
// 3. LOGIN SCREEN
// --------------------------------------------------
@Composable
fun LoginScreen(
    viewModel: FoodShareViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Donor") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Brand Highlight
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(NavyPrimary, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.VolunteerActivism,
                contentDescription = null,
                tint = OrangeSecondary,
                modifier = Modifier.size(50.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Welcome to FoodShare",
            color = NavyPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Share Food. Save Lives.",
            color = Color.Gray,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Role Selector Carousel (Donor, Receiver, Volunteer, Admin)
        Text(
            text = "Choose Your Role",
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary,
            modifier = Modifier.align(Alignment.Start),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val roles = listOf("Donor", "Receiver", "Volunteer", "Admin")
            roles.forEach { role ->
                val isSelected = selectedRole == role
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NavyPrimary else Color.White)
                        .border(1.dp, if (isSelected) NavyPrimary else Color.LightGray, RoundedCornerShape(12.dp))
                        .clickable { selectedRole = role }
                        .padding(vertical = 12.dp)
                        .testTag("role_tab_$role"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = role,
                        color = if (isSelected) Color.White else NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Username / Email input
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password input
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { /* Simulated */ }) {
                Text("Forgot Password?", color = OrangeSecondary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val emailToUse = email.ifEmpty { "user@foodshare.org" }
                viewModel.login(emailToUse, selectedRole) {
                    onLoginSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("login_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Login", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Or Sign In With", color = Color.Gray, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(12.dp))

        // Google SignIn
        OutlinedButton(
            onClick = {
                viewModel.login("google.user@gmail.com", selectedRole) {
                    onLoginSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("google_login_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(NavyPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("G", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sign in with Google", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Text("Don't have an account? ")
            Text(
                "Register Now",
                color = OrangeSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
    }
}

// --------------------------------------------------
// 4. REGISTER SCREEN
// --------------------------------------------------
@Composable
fun RegisterScreen(
    viewModel: FoodShareViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Donor") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Create Account",
            color = NavyPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Join FoodShare and save excess food.",
            color = Color.Gray,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Role Select
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val roles = listOf("Donor", "Receiver", "Volunteer")
            roles.forEach { role ->
                val isSelected = selectedRole == role
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NavyPrimary else Color.White)
                        .border(1.dp, if (isSelected) NavyPrimary else Color.LightGray, RoundedCornerShape(12.dp))
                        .clickable { selectedRole = role }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        role,
                        color = if (isSelected) Color.White else NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name / Organization") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_name"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_email"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_phone"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                val finalName = name.ifEmpty { "Global donor" }
                val finalEmail = email.ifEmpty { "donor@foodshare.org" }
                viewModel.register(finalName, finalEmail, phone, selectedRole) {
                    onRegisterSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("register_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Sign Up", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already registered? ")
            Text(
                "Login Here",
                color = OrangeSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}

// --------------------------------------------------
// 5. HOME DASHBOARD
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboard(
    viewModel: FoodShareViewModel,
    onNavigate: (String) -> Unit,
    onSelectFoodDetail: (String) -> Unit,
    onTriggerAICopilot: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val listings by viewModel.allListings.collectAsState()
    val emergencyRequests by viewModel.allEmergencyRequests.collectAsState()
    val claims by viewModel.allClaims.collectAsState()
    
    val lang = viewModel.currentLanguage.value
    
    // Core counter statistics
    val totalFoodSavedKg = listings.filter { it.status == "Delivered" }.size * 25 + 145 // Base seed offset
    val totalMealsDistributed = listings.filter { it.status == "Delivered" }.size * 10 + 380
    val activeCount = listings.filter { it.status == "Available" }.size
    
    // Carbon emission offset: 1kg saved food ~= 2.5kg CO2 offset
    val co2Offset = (totalFoodSavedKg * 2.5).roundToInt()

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrangeSecondary, selectedTextColor = NavyPrimary, indicatorColor = PrimaryContainerLight)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("listings") },
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null) },
                    label = { Text("Explore") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrangeSecondary)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("search") },
                    icon = { Icon(Icons.Default.Map, contentDescription = null) },
                    label = { Text("Maps") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrangeSecondary)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("profile") },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrangeSecondary)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Sleek Material 3 white background header matching the design exactly
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WELCOME BACK",
                        color = NavyPrimary.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "FoodShare",
                        color = NavyPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentUser?.role == "Admin") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(OrangeSecondary)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clickable { onNavigate("admin") }
                        ) {
                            Text("ADMIN", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    
                    IconButton(
                        onClick = { onNavigate("notifications") },
                        modifier = Modifier
                            .size(36.dp)
                            .background(LightBackground, CircleShape)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = NavyPrimary, modifier = Modifier.size(20.dp))
                    }
                    
                    // Dynamic user-initials avatar
                    val nameStr = currentUser?.name ?: "Guest Rescuer"
                    val initials = remember(nameStr) {
                        val parts = nameStr.trim().split("\\s+".toRegex())
                        if (parts.size >= 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
                            "${parts[0].take(1).uppercase()}${parts[1].take(1).uppercase()}"
                        } else if (parts.isNotEmpty() && parts[0].isNotEmpty()) {
                            parts[0].take(2).uppercase()
                        } else {
                            "JD"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(OrangeSecondary, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Impact Dashboard Navy Blue Card
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .drawBehind {
                        // Ambient floating orange glassmorphic blur circle
                        val diameter = if (size.width < size.height) size.width else size.height
                        drawCircle(
                            color = OrangeSecondary.copy(alpha = 0.12f),
                            radius = diameter * 0.55f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 1.05f, size.height * 1.05f)
                        )
                    }
                    .background(NavyPrimary, RoundedCornerShape(28.dp))
                    .padding(22.dp)
            ) {
                Column {
                    Text(
                        text = "Total Food Saved",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format("%,d", totalFoodSavedKg),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "kg",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(18.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = "MEALS DISTRIBUTED",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = String.format("%,d", totalMealsDistributed),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // Thin vertical divider line representing Tailwind's w-[1px]
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .width(1.dp)
                                .background(Color.White.copy(alpha = 0.2f))
                        )
                        
                        Spacer(modifier = Modifier.width(20.dp))
                        
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = "CO₂ REDUCED",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "${co2Offset}kg",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                // Urgent Emergency Alerts Box inside Dashboard
                val activeEmergency = emergencyRequests.firstOrNull { it.status == "Active" }
                if (activeEmergency != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate("emergency") },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = Color.Red, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("URGENT EMERGENCY ALERT", color = Color.Red, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                Text("${activeEmergency.requesterName} requests food for ${activeEmergency.peopleCount} people!", color = NavyPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Tap to assist or route delivery.", color = Color.DarkGray, fontSize = 12.sp)
                            }
                            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))

                // Quick Actions Bento Layout Section
                Text("QUICK ACTIONS", fontWeight = FontWeight.Black, color = NavyPrimary.copy(alpha = 0.8f), fontSize = 12.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left widget: Donate Food (accent primary color)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .clickable { onNavigate("donate") }
                            .testTag("action_donate"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = OrangeSecondary),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Donate\nFood",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 22.sp
                            )
                        }
                    }
                    
                    // Right widgets: Find Food & Volunteer stacked
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Find Food card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable { onNavigate("listings") }
                                .testTag("action_find"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.05f)),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Find Food",
                                    color = NavyPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Explore nearby listings",
                                    color = NavyPrimary.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                        
                        // Volunteer card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable { onNavigate("volunteer") }
                                .testTag("action_volunteer"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.05f)),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Volunteer",
                                    color = NavyPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Pickups & tracking",
                                    color = NavyPrimary.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Row 3: Emergency crisis requests
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clickable { onNavigate("emergency") }
                        .testTag("action_emergency"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    border = BorderStroke(1.dp, Color(0xFFFFB74D).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Emergency,
                                contentDescription = "Crisis",
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Emergency Crisis Center",
                                    color = Color(0xFFE65100),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Request or route critical food aids",
                                    color = NavyPrimary.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = null,
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Premium Feature: Verified Local Support NGOs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Verified Food Centers", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val ngos = listOf(
                        Pair("Hope Shelter (Orphanage)", "Egmore • Verified"),
                        Pair("Grace Care Foundation", "Nungambakkam"),
                        Pair("Chennai Community Feast", "T. Nagar")
                    )
                    items(ngos) { ngo ->
                        Card(
                            modifier = Modifier.width(220.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.05f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(0xFFE8F5E9), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = SuccessGreen)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(ngo.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyPrimary)
                                    Text(ngo.second, fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Active Available listings List
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Donations Nearby ($activeCount)", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
                    TextButton(onClick = { onNavigate("listings") }) {
                        Text("View All", color = OrangeSecondary, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                val availableListings = listings.filter { it.status == "Available" }
                if (availableListings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                            Text("No active excess food listings found.", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                } else {
                    availableListings.forEach { list ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onSelectFoodDetail(list.foodId) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Food type dot indicators
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(
                                            if (list.foodType == "Veg") SuccessGreen else Color.Red,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .border(2.dp, Color.White, RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(list.foodName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyPrimary)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Scale, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(list.quantity, fontSize = 12.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(list.expiryTime, fontSize = 12.sp, color = OrangeSecondary, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(list.pickupAddress, fontSize = 11.sp, color = Color.DarkGray)
                                    
                                    // Sleek Dynamic Expiry progress bar from Design
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 8.dp)
                                    ) {
                                        LinearProgressIndicator(
                                            progress = { 0.75f },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(4.dp)
                                                .clip(CircleShape),
                                            color = OrangeSecondary,
                                            trackColor = NavyPrimary.copy(alpha = 0.05f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Exp ${list.expiryTime}",
                                            fontSize = 9.sp,
                                            color = NavyPrimary.copy(alpha = 0.5f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PrimaryContainerLight)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text("${list.safetyScore}% Safe", color = NavyPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Analytics Shortcut Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("analytics") },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = OrangeSecondary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Monthly Impact Report", color = OrangeSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Your actions are keeping CO₂ down!", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("Tap to trace carbon footprint reduction metrics.", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// --------------------------------------------------
// 6. DONATE FOOD SCREEN
// --------------------------------------------------
@Composable
fun DonateFoodScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var foodName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var foodType by remember { mutableStateOf("Veg") }
    var cookedTime by remember { mutableStateOf("1 hour ago") }
    var expiryHours by remember { mutableStateOf(4f) }
    var pickupAddress by remember { mutableStateOf("") }
    var contactNo by remember { mutableStateOf("") }
    
    val isAILoading by viewModel.isAILoading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Donate Excess Food", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        if (isAILoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = OrangeSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Analyzing food quality and safety metrics...", fontWeight = FontWeight.Bold, color = NavyPrimary)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightBackground)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text("Food Details", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("What are you donating? e.g. Paneer Biryani") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("donate_food_name"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short description (e.g. prepared for wedding banquet)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity e.g. 20 packets") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("donate_qty"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Food Type", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (foodType == "Veg") SuccessGreen else Color.LightGray)
                                    .clickable { foodType = "Veg" }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Veg", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (foodType == "Non-Veg") Color.Red else Color.LightGray)
                                    .clickable { foodType = "Non-Veg" }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Non-Veg", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = cookedTime,
                    onValueChange = { cookedTime = it },
                    label = { Text("Cooked Time (e.g. 1 hour ago)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Expiry slider (Countdown)
                Text(
                    text = "Estimated expiry in: ${expiryHours.roundToInt()} hours",
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    fontSize = 14.sp
                )
                Slider(
                    value = expiryHours,
                    onValueChange = { expiryHours = it },
                    valueRange = 1f..12f,
                    colors = SliderDefaults.colors(thumbColor = OrangeSecondary, activeTrackColor = NavyPrimary)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Logistics Location", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = pickupAddress,
                    onValueChange = { pickupAddress = it },
                    label = { Text("Pick Up Address") },
                    leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contactNo,
                    onValueChange = { contactNo = it },
                    label = { Text("Contact Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Simulated Map Pin Indicator
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PrimaryContainerLight)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Simulated GPS Pin Linked", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyPrimary)
                            Text("Coordinates: 13.0827° N, 80.2707° E (Chennai)", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val finalFood = foodName.ifEmpty { "Mixed Meals" }
                        val finalQty = quantity.ifEmpty { "10 Packets" }
                        val finalAddr = pickupAddress.ifEmpty { "12 Anna Salai, Chennai" }
                        val finalPhone = contactNo.ifEmpty { "+1 555-5555" }

                        viewModel.createListing(
                            foodName = finalFood,
                            description = description,
                            quantity = finalQty,
                            foodType = foodType,
                            cookedTime = cookedTime,
                            expiryHours = expiryHours.roundToInt(),
                            pickupAddress = finalAddr,
                            latitude = 13.0827,
                            longitude = 80.2707,
                            contactNumber = finalPhone
                        ) {
                            onSuccess()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_donation"),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Analyze & Submit Donation", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// --------------------------------------------------
// 7. FOOD LISTINGS EXPLORE SCREEN
// --------------------------------------------------
@Composable
fun FoodListingsScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit,
    onSelectDetail: (String) -> Unit
) {
    val listings by viewModel.allListings.collectAsState()
    var searchFilter by remember { mutableStateOf("") }
    var vegFilterOnly by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Food Rescues", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Search Input
            OutlinedTextField(
                value = searchFilter,
                onValueChange = { searchFilter = it },
                placeholder = { Text("Search by name or address...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Tags Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = vegFilterOnly,
                    onClick = { vegFilterOnly = !vegFilterOnly },
                    label = { Text("Veg Only") }
                )
                FilterChip(
                    selected = !vegFilterOnly,
                    onClick = { vegFilterOnly = false },
                    label = { Text("All Food") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Listings List
            val filtered = listings.filter {
                val matchesSearch = it.foodName.lowercase().contains(searchFilter.lowercase()) ||
                                      it.pickupAddress.lowercase().contains(searchFilter.lowercase())
                val matchesVeg = if (vegFilterOnly) it.foodType == "Veg" else true
                matchesSearch && matchesVeg
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No matching food results.", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filtered) { item ->
                        val isAvailable = item.status == "Available"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { onSelectDetail(item.foodId) },
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(
                                                    if (item.foodType == "Veg") SuccessGreen else Color.Red,
                                                    RoundedCornerShape(2.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(item.foodName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when (item.status) {
                                                    "Available" -> SuccessGreen.copy(alpha = 0.15f)
                                                    "Claimed" -> OrangeSecondary.copy(alpha = 0.15f)
                                                    else -> Color.LightGray
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            item.status,
                                            color = when (item.status) {
                                                "Available" -> SuccessGreen
                                                "Claimed" -> OrangeSecondary
                                                else -> Color.DarkGray
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(item.description, color = Color.Gray, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Scale, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(item.quantity, fontSize = 12.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(14.dp), tint = OrangeSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(item.expiryTime, fontSize = 12.sp, color = OrangeSecondary, fontWeight = FontWeight.SemiBold)
                                    }

                                    Text(
                                        "AI Score: ${item.safetyScore}%",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = NavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// 8. FOOD DETAILS SCREEN & QR HANDOVER
// --------------------------------------------------
@Composable
fun FoodDetailsScreen(
    viewModel: FoodShareViewModel,
    foodId: String,
    onBack: () -> Unit
) {
    val listings by viewModel.allListings.collectAsState()
    val claims by viewModel.allClaims.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    
    val item = listings.firstOrNull { it.foodId == foodId }
    val claim = claims.firstOrNull { it.foodId == foodId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rescue Coordination Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Food item not found.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightBackground)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Header card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(if (item.foodType == "Veg") SuccessGreen else Color.Red, RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.foodName, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = NavyPrimary)
                        }
                        
                        Text("Listed by: ${item.donorName}", color = OrangeSecondary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(item.description, fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column {
                                Text("Quantity", fontSize = 11.sp, color = Color.Gray)
                                Text(item.quantity, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            }
                            Column {
                                Text("Cooked Time", fontSize = 11.sp, color = Color.Gray)
                                Text(item.cookedTime, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            }
                            Column {
                                Text("Expiry Clock", fontSize = 11.sp, color = Color.Gray)
                                Text(item.expiryTime, fontWeight = FontWeight.Bold, color = OrangeSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Premium Rescue Countdown Timer
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0E5))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = OrangeSecondary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            val timeRemaining = if (item.status == "Delivered") "Closed Successfully" else if (item.status == "Expired") "Expired" else "Rescue active • Count Down 3h : 42m"
                            Text("Food Rescue Timer Countdown", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = OrangeSecondary)
                            Text(timeRemaining, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = NavyPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Food Safety Score Report
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Safety & Quality Score", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(OrangeSecondary)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("${item.safetyScore}% Safe", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Divider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = OrangeSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Freshness Estimate: ${item.freshnessEstimate}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = OrangeSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recommendation: ${item.distributionRec}", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Address Block
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Logistics Pickup Details", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.pickupAddress, fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Contact: ${item.contactNumber}", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action controls depending on login session
                when {
                    item.status == "Available" && currentUser?.role == "Receiver" -> {
                        Button(
                            onClick = {
                                viewModel.claimFood(item.foodId)
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("claim_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeSecondary),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Claim Excess Food Rescue", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    item.status == "Claimed" && currentUser?.role == "Volunteer" -> {
                        Button(
                            onClick = {
                                if (claim != null) {
                                    viewModel.acceptPickupTask(claim.claimId)
                                    onBack()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Accept Delivery Route Task", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    (item.status == "Claimed" || item.status == "Pickup Accepted" || item.status == "Picked Up") && claim != null -> {
                        // QR Code Hands-Shake Verification Panel
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = NavyPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Verification QR Security Code", fontWeight = FontWeight.Bold, color = NavyPrimary)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    claim.verificationQrCode,
                                    color = OrangeSecondary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Show this QR to the receiver to complete the rescue handover.", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// --------------------------------------------------
// 9. FOOD SEARCH & MAP SCREEN
// --------------------------------------------------
@Composable
fun FoodSearchScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit,
    onSelectDetail: (String) -> Unit
) {
    val listings by viewModel.allListings.collectAsState()
    var selectedPin by remember { mutableStateOf<FoodListing?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Food Listings Map", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
        ) {
            // Simulated GPS Map canvas
            AndroidGoogleMapSimulation(
                listings = listings,
                onPinClick = { selectedPin = it }
            )

            // Pin details bubble if active selected
            if (selectedPin != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(selectedPin!!.foodName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary)
                                Text("Listed in ${selectedPin!!.pickupAddress}", fontSize = 12.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Quantity: ${selectedPin!!.quantity} • Expiry: ${selectedPin!!.expiryTime}", color = OrangeSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column {
                                Button(
                                    onClick = { onSelectDetail(selectedPin!!.foodId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Open")
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                TextButton(onClick = { selectedPin = null }) {
                                    Text("Close", color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simulated GPS maps drawing representation using pure Canvas & compose overlays
@Composable
fun AndroidGoogleMapSimulation(
    listings: List<FoodListing>,
    onPinClick: (FoodListing) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD)) // Nice sea representation
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Render Chennai grid outline & shoreline
            drawRect(
                color = Color(0xFFF1F8E9), // Land
                size = size
            )

            // Shoreline
            drawRect(
                color = Color(0xFFBBDEFB),
                topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.82f, 0f),
                size = androidx.compose.ui.geometry.Size(canvasWidth * 0.18f, canvasHeight)
            )

            // Grid roads
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(0f, canvasHeight * 0.3f),
                end = androidx.compose.ui.geometry.Offset(canvasWidth, canvasHeight * 0.3f),
                strokeWidth = 12f
            )
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(0f, canvasHeight * 0.65f),
                end = androidx.compose.ui.geometry.Offset(canvasWidth, canvasHeight * 0.65f),
                strokeWidth = 12f
            )
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(canvasWidth * 0.4f, 0f),
                end = androidx.compose.ui.geometry.Offset(canvasWidth * 0.4f, canvasHeight),
                strokeWidth = 12f
            )
        }

        // Drop interactable PINs of Food listings
        listings.forEachIndexed { idx, listing ->
            val simulatedX = when (idx) {
                0 -> 0.25f
                1 -> 0.45f
                2 -> 0.65f
                else -> 0.15f
            }
            val simulatedY = when (idx) {
                0 -> 0.22f
                1 -> 0.48f
                2 -> 0.70f
                else -> 0.58f
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val xPos = maxWidth * simulatedX
                    val yPos = maxHeight * simulatedY

                    Box(
                        modifier = Modifier
                            .offset(x = xPos, y = yPos)
                            .clip(CircleShape)
                            .background(if (listing.status == "Available") SuccessGreen else Color.LightGray)
                            .clickable { onPinClick(listing) }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// 10. VOLUNTEER DASHBOARD & STARS SYSTEM
// --------------------------------------------------
@Composable
fun VolunteerDashboardScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit
) {
    val claims by viewModel.allClaims.collectAsState()
    val listings by viewModel.allListings.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rescuer Deliveries & Rewards", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Volunteer score display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SuccessGreen)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Stars, contentDescription = null, tint = AccentGold, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("My Impact Star Rewards", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text("${currentUser?.points ?: 0} points", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Text("Level: ${if ((currentUser?.points ?: 0) >= 1000) "Food Hero" else "Active Rescuer"}", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Assigned Delivery Routes", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Unassigned or assigned claims matching this volunteer
            val activeClaims = claims.filter { 
                it.volunteerId == currentUser?.uid || it.volunteerId.isEmpty()
            }

            if (activeClaims.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No active packages ready for dispatch.", color = Color.Gray)
                }
            } else {
                activeClaims.forEach { claim ->
                    val list = listings.firstOrNull { it.foodId == claim.foodId }
                    if (list != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(list.foodName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(PrimaryContainerLight)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(claim.status, color = NavyPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Pick up Address: ${list.pickupAddress}", fontSize = 12.sp, color = Color.Gray)
                                Text("Deliver to NGO: ${claim.receiverName}", fontSize = 12.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(16.dp))

                                when (claim.status) {
                                    "Claimed" -> {
                                        Button(
                                            onClick = { viewModel.acceptPickupTask(claim.claimId) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                                        ) {
                                            Text("Accept Delivery Request")
                                        }
                                    }
                                    "Pickup Accepted" -> {
                                        Button(
                                            onClick = { viewModel.markPickupComplete(claim.claimId) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = OrangeSecondary)
                                        ) {
                                            Text("Verify Package Picked Up")
                                        }
                                    }
                                    "Picked Up" -> {
                                        Button(
                                            onClick = { viewModel.markDeliveryComplete(claim.claimId) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                        ) {
                                            Text("Verified Delivery Complete Handover")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --------------------------------------------------
// 11. EMERGENCY FOOD REQUEST SCREEN
// --------------------------------------------------
@Composable
fun EmergencyRequestScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var peopleCount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Crisis Request", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CrisisAlert, contentDescription = null, tint = Color.Red, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Crisis Request signals all close premium donors & volunteers immediately.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = peopleCount,
                onValueChange = { peopleCount = it },
                label = { Text("Number of people needing Food") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emg_people_count"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Crisis Situation / Dietary requirements") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("GPS Venue Location / NGO Office") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Primary Rescuer Callback") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val count = peopleCount.toIntOrNull() ?: 25
                    val desc = description.ifEmpty { "Urgent meal support" }
                    val finalContact = contactInfo.ifEmpty { "+1 555-8888" }

                    viewModel.raiseEmergency(
                        peopleCount = count,
                        description = desc,
                        latitude = 13.0827,
                        longitude = 80.2707,
                        contactNumber = finalContact
                    ) {
                        onSuccess()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_emergency"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Broadcast Emergency Alert", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// --------------------------------------------------
// 12. NOTIFICATIONS SCREEN
// --------------------------------------------------
@Composable
fun NotificationsScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit
) {
    val alerts by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications Alert Panel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            if (alerts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No alerts found.", color = Color.Gray)
                }
            } else {
                LazyColumn {
                    items(alerts) { alert ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(OrangeSecondary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(alert.title, fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(alert.body, color = Color.DarkGray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// 13. ANALYTICS & IMPACT GRAPH SCREEN
// --------------------------------------------------
@Composable
fun AnalyticsScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit
) {
    val listings by viewModel.allListings.collectAsState()
    val receiverClaims = listings.filter { it.status == "Delivered" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Impact Dashboard Analysis", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Ecological Savings Analysis", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Carbon emission reduction Chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monthly Offset (Kg CO₂ Offset)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Simple graphical bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val offsets = listOf(110, 180, 290, 480)
                        val months = listOf("Feb", "Mar", "Apr", "May")
                        for (i in offsets.indices) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .height((offsets[i] / 4).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(OrangeSecondary)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(months[i], fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Top Donors Leaderboard", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val donors = listOf(
                        Triple("Hotel Royal Plaza", "1250 Points", "Gold Donor"),
                        Triple("Catering Chef Salim", "950 Points", "Silver Donor"),
                        Triple("Marina Feast Group", "410 Points", "Bronze Donor")
                    )
                    donors.forEachIndexed { idx, valSet ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(PrimaryContainerLight, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(valSet.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyPrimary)
                                    Text(valSet.third, fontSize = 10.sp, color = OrangeSecondary)
                                }
                            }
                            Text(valSet.second, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        }
                        if (idx < 2) Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --------------------------------------------------
// 14. PROFILE SCREEN & ROLE TRANSITIONS MODE
// --------------------------------------------------
@Composable
fun ProfileScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val users by viewModel.users.collectAsState()
    
    val currentPoints = currentUser?.points ?: 0
    val badgeStr = when {
        currentPoints < 250 -> "Bronze Rescue Recruiter"
        currentPoints < 600 -> "Silver Saver"
        currentPoints < 1000 -> "Gold Guardian"
        else -> "Food Hero"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Verification Info", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Card
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(OrangeSecondary.copy(alpha = 0.15f), CircleShape)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = OrangeSecondary,
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(currentUser?.name ?: "Rescue Ally", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 20.sp)
            Text(currentUser?.email ?: "rescuer@environment.org", color = Color.Gray, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(24.dp))

            // Points reward block
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Cumulative Score Points", fontSize = 11.sp, color = Color.Gray)
                    Text("$currentPoints PTS", fontWeight = FontWeight.Black, fontSize = 28.sp, color = OrangeSecondary)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryContainerLight)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(badgeStr, color = NavyPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick shortcut swap sessions roles to guide test flow
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0E5)),
                border = BorderStroke(1.dp, OrangeSecondary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Role perspective (Debug flow simulator)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = OrangeSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val debugRoles = listOf("Donor", "Receiver", "Volunteer", "Admin")
                        debugRoles.forEach { r ->
                            val isCurrent = currentUser?.role == r
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) OrangeSecondary else Color.White)
                                    .clickable { viewModel.login("role_swap@gmail.com", r) {} }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(r, color = if (isCurrent) Color.White else NavyPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onLogout() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Logout Session")
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --------------------------------------------------
// 15. SETTINGS SCREEN
// --------------------------------------------------
@Composable
fun SettingsScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit
) {
    var lang by viewModel.currentLanguage
    var isDark by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Languages", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Active")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            Text("Localization Language", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Lang options English, Tamil, Hindi
            val options = listOf("English", "Tamil", "Hindi")
            options.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { lang = item }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item, fontSize = 16.sp, fontWeight = if (lang == item) FontWeight.Bold else FontWeight.Normal)
                    if (lang == item) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = OrangeSecondary)
                    }
                }
                Divider()
            }

            Spacer(modifier = Modifier.height(30.dp))
            Text("Aesthetic Style Settings", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark Theme Support Override", fontSize = 16.sp)
                Switch(
                    checked = isDark,
                    onCheckedChange = { 
                        isDark = it
                        viewModel.darkModeOverride.value = it
                    }
                )
            }
        }
    }
}

// --------------------------------------------------
// 16. ADMIN DASHBOARD SCREEN
// --------------------------------------------------
@Composable
fun AdminDashboardScreen(
    viewModel: FoodShareViewModel,
    onBack: () -> Unit
) {
    val users by viewModel.users.collectAsState()
    val claims by viewModel.allClaims.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel Control", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("NGO & Restaurant Verification Panel", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    users.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Role: ${user.role} • ${user.email}", fontSize = 11.sp, color = Color.Gray)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("VERIFIED", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                }
                            }
                        }
                        Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("System Audits claims logs", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            claims.forEach { claim ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Claim ID: ${claim.claimId}", color = Color.Gray, fontSize = 11.sp)
                        Text("Target Package: ${claim.foodId}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyPrimary)
                        Text("Receiver: ${claim.receiverName} • Status: ${claim.status}", fontSize = 12.sp, color = OrangeSecondary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --------------------------------------------------
// EXTRA DIALOG: CHAT HELP DESK PANEL
// --------------------------------------------------
@Composable
fun ChatAssistantDialog(
    viewModel: FoodShareViewModel,
    onClose: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    var inputQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onClose) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(OrangeSecondary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("FoodShare Help Desk", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 15.sp)
                            Text("System Guidelines Support", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Scroll message area
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp)
                ) {
                    items(messages) { msg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp, 
                                            topEnd = 16.dp, 
                                            bottomStart = if (msg.isUser) 16.dp else 2.dp, 
                                            bottomEnd = if (msg.isUser) 2.dp else 16.dp
                                        )
                                    )
                                    .background(if (msg.isUser) PrimaryContainerLight else SecondaryContainerLight)
                                    .padding(12.dp)
                                    .widthIn(max = 240.dp)
                            ) {
                                Text(
                                    msg.text,
                                    fontSize = 13.sp,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }

                // Input bar selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = { inputQuery = it },
                        placeholder = { Text("Ask about waste reduction...", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputQuery.isNotEmpty()) {
                                val str = inputQuery
                                inputQuery = ""
                                viewModel.sendChatMessage(str)
                                scope.launch {
                                    delay(400)
                                    listState.animateScrollToItem(messages.size)
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = NavyPrimary)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}
