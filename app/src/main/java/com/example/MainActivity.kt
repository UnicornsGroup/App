package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigationContainer()
                }
            }
        }
    }
}

@Composable
fun AppNavigationContainer(viewModel: AcademyViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            Screen.Splash -> SplashScreen(
                onNavigateToLogin = { viewModel.currentScreen.value = Screen.Login }
            )
            Screen.Login -> LoginScreen(viewModel = viewModel)
            Screen.MainApp -> MainAppScreen(viewModel = viewModel)
            Screen.Results -> ResultsScreen(
                viewModel = viewModel,
                onBack = { viewModel.currentScreen.value = Screen.MainApp }
            )
            Screen.Fees -> FeesScreen(
                viewModel = viewModel,
                onBack = { viewModel.currentScreen.value = Screen.MainApp }
            )
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN (Premium animation, dark slate)
// ==========================================
@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashGlow")
    val bookYOffset by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BookFloating"
    )

    val scaleProgress by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowScaling"
    )

    var countProgress by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        // Animate simulated loading progress
        val animationTime = 3000L
        val startTime = System.currentTimeMillis()
        while (countProgress < 1f) {
            val elapsed = System.currentTimeMillis() - startTime
            countProgress = (elapsed.toFloat() / animationTime).coerceAtMost(1f)
            kotlinx.coroutines.delay(16)
        }
        onNavigateToLogin()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSplashBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowGreen, Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.4f * scaleProgress
                    ),
                    radius = size.minDimension * 0.4f * scaleProgress,
                    center = center
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated Open Book Vector Cover
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .offset(y = bookYOffset.dp),
                contentAlignment = Alignment.Center
            ) {
                // Realistic open book shadow & backing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pathLeft = Path().apply {
                        moveTo(size.width * 0.1f, size.height * 0.25f)
                        quadraticTo(size.width * 0.3f, size.height * 0.23f, size.width * 0.5f, size.height * 0.32f)
                        lineTo(size.width * 0.5f, size.height * 0.85f)
                        quadraticTo(size.width * 0.3f, size.height * 0.76f, size.width * 0.1f, size.height * 0.78f)
                        close()
                    }
                    val pathRight = Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.32f)
                        quadraticTo(size.width * 0.7f, size.height * 0.23f, size.width * 0.9f, size.height * 0.25f)
                        lineTo(size.width * 0.9f, size.height * 0.78f)
                        quadraticTo(size.width * 0.7f, size.height * 0.76f, size.width * 0.5f, size.height * 0.85f)
                        close()
                    }
                    // Left cover shadow back
                    drawPath(pathLeft, color = PrimaryGreen)
                    // Right sheet stack
                    drawPath(pathRight, color = Color.White)
                    // Spine binding
                    drawLine(
                        color = Color(0xFF394E00),
                        start = Offset(size.width * 0.5f, size.height * 0.28f),
                        end = Offset(size.width * 0.5f, size.height * 0.86f),
                        strokeWidth = 4.dp.toPx()
                    )
                }

                // Decorative academy cap icon floating atop pages
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp, y = -10.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "School Logo",
                        tint = OnPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(42.dp))

            // Text Brand Title
            Text(
                text = "SURAJ ENGLISH ACADEMY",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Palanpur separator decoration
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.width(32.dp).height(1.dp).background(Color.White.copy(alpha = 0.2f)))
                Text(
                    text = "  PALANPUR  ",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 5.sp
                )
                Box(modifier = Modifier.width(32.dp).height(1.dp).background(Color.White.copy(alpha = 0.2f)))
            }

            Spacer(modifier = Modifier.height(80.dp))

            // Footer Loading Animation
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(fullScalarPercent()))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(countProgress)
                        .background(PrimaryContainer, RoundedCornerShape(fullScalarPercent()))
                )
            }
        }
    }
}

// Helper to provide 100% rounding
private fun fullScalarPercent() = 100

// ==========================================
// 2. LOGIN SCREEN (Glassmorphism & Greens)
// ==========================================
@Composable
fun LoginScreen(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val username by viewModel.usernameInput.collectAsState()
    val password by viewModel.passwordInput.collectAsState()
    val isPasswordVisible by viewModel.isPasswordVisible.collectAsState()
    val rememberMe by viewModel.rememberMe.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBF8FE))
            .drawBehind {
                // Atmospheric floating dynamic green gradient blobs
                drawCircle(
                    color = PrimaryGreen.copy(alpha = 0.08f),
                    radius = size.width * 0.4f,
                    center = Offset(0f, size.height * 0.1f)
                )
                drawCircle(
                    color = SecondaryGreen.copy(alpha = 0.08f),
                    radius = size.width * 0.5f,
                    center = Offset(size.width, size.height * 0.9f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Top: Brand Identity Icon container
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PrimaryGreen)
                    .clickable { viewModel.currentScreen.value = Screen.Splash },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Suraj Academy Logo",
                    tint = OnPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Suraj Academy",
                color = PrimaryGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "Learn English. Build Confidence.",
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Glassmorphic Card Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.85f)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Welcome back",
                        color = OnSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter your credentials to access your dashboard",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 24.dp)
                    )

                    // Username textfield
                    Text(
                        text = "Username",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { viewModel.usernameInput.value = it },
                        placeholder = { Text("Enter your username") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = "User", tint = Outline)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OnSurface,
                            unfocusedTextColor = OnSurface,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = OutlineVariant,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedContainerColor = SurfaceContainerLowest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password textfield
                    Text(
                        text = "Password",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.passwordInput.value = it },
                        placeholder = { Text("••••••••") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = "Password", tint = Outline)
                        },
                        trailingIcon = {
                            IconButton(onClick = { viewModel.isPasswordVisible.value = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle obscuring",
                                    tint = Outline
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OnSurface,
                            unfocusedTextColor = OnSurface,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = OutlineVariant,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedContainerColor = SurfaceContainerLowest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            viewModel.handleLogin()
                        })
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Checkbox actions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.rememberMe.value = !rememberMe }
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { viewModel.rememberMe.value = it },
                                colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                            )
                            Text(
                                text = "Remember me",
                                color = OnSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            text = "Forgot password?",
                            color = PrimaryGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    Toast.makeText(context, "Contact security desk for password recovery", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Primary Login trigger button
                    Button(
                        onClick = { viewModel.handleLogin() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("login_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Login ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Arrow Forward",
                                tint = OnPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Divider(color = OutlineVariant.copy(alpha = 0.5f))

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Don't have an account?",
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Admin secondary contact button
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Redirecting to Academy Admin line...", Toast.LENGTH_LONG).show()
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, OutlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = "Contact Key",
                                tint = OnSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Contact Academy Admin",
                                color = OnSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Secure Encryption signature Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Shield Guard",
                    tint = OnSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Secure Student Portal Encryption",
                    color = OnSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}


// ==========================================
// 3. MAIN PORTAL WINDOW (Combines all core tabs)
// ==========================================
@Composable
fun MainAppScreen(viewModel: AcademyViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceContainerLowest,
                tonalElevation = 4.dp,
                modifier = Modifier.height(80.dp)
            ) {
                NavigationBarItem(
                    selected = activeTab == SubTab.Home,
                    onClick = { viewModel.activeTab.value = SubTab.Home },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == SubTab.Home) Icons.Default.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnPrimaryContainer,
                        indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                        unselectedIconColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_home")
                )
                NavigationBarItem(
                    selected = activeTab == SubTab.Attendance,
                    onClick = { viewModel.activeTab.value = SubTab.Attendance },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == SubTab.Attendance) Icons.Default.CalendarToday else Icons.Outlined.CalendarToday,
                            contentDescription = "Attendance"
                        )
                    },
                    label = { Text("Attendance", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnPrimaryContainer,
                        indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                        unselectedIconColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_attendance")
                )
                NavigationBarItem(
                    selected = activeTab == SubTab.Notes,
                    onClick = { viewModel.activeTab.value = SubTab.Notes },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == SubTab.Notes) Icons.Filled.Description else Icons.Outlined.Description,
                            contentDescription = "Notes"
                        )
                    },
                    label = { Text("Notes", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnPrimaryContainer,
                        indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                        unselectedIconColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_notes")
                )
                NavigationBarItem(
                    selected = activeTab == SubTab.Chat,
                    onClick = { viewModel.activeTab.value = SubTab.Chat },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == SubTab.Chat) Icons.Default.Chat else Icons.Outlined.Chat,
                            contentDescription = "Chat"
                        )
                    },
                    label = { Text("Chat", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnPrimaryContainer,
                        indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                        unselectedIconColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_chat")
                )
                NavigationBarItem(
                    selected = activeTab == SubTab.Settings,
                    onClick = { viewModel.activeTab.value = SubTab.Settings },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == SubTab.Settings) Icons.Default.Settings else Icons.Outlined.Settings,
                            contentDescription = "Settings"
                        )
                    },
                    label = { Text("Settings", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnPrimaryContainer,
                        indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                        unselectedIconColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = activeTab, label = "TabTransition") { tab ->
                when (tab) {
                    SubTab.Home -> DashboardTab(viewModel = viewModel)
                    SubTab.Attendance -> AttendanceTab(viewModel = viewModel)
                    SubTab.Notes -> NotesTab(viewModel = viewModel)
                    SubTab.Chat -> ChatTab(viewModel = viewModel)
                    SubTab.Settings -> SettingsTab(viewModel = viewModel)
                }
            }
        }
    }
}

// Common Shared Header Component for Tab views
@Composable
fun SchoolTopBar(title: String, userName: String, onNotificationClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(SurfaceBg)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Elegant image or customized fallback headshot icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(2.dp, PrimaryContainer, CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Student Portrait",
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = userName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                Text(
                    text = "Std. 10 EM",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OnSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = onNotificationClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SurfaceContainerHigh)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = PrimaryGreen,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ==========================================
// 4. STUDENT DASHBOARD (Home Tab layout)
// ==========================================
@Composable
fun DashboardTab(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val studentName by viewModel.loggedInUser.collectAsState()
    val installments by viewModel.paymentInstallments.collectAsState()

    val pendingInstallmentCount = installments.count { !it.isPaid }
    val feesDueText = if (pendingInstallmentCount > 0) "₹${pendingInstallmentCount * 3000}" else "₹0"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Platform TopBar
        SchoolTopBar(
            title = "Suraj Academy",
            userName = studentName,
            onNotificationClick = {
                Toast.makeText(context, "Announcements loaded: Diwali vacation imminent!", Toast.LENGTH_SHORT).show()
            }
        )

        // Attendance Circular card overview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "Attendance Overview",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Great job, $studentName! You've maintained an excellent attendance record this month.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Radial circle drawing for attendance percent (fixed 92%)
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .weight(0.8f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        // Background track
                        drawCircle(
                            color = Color.White.copy(alpha = 0.2f),
                            style = Stroke(width = 8.dp.toPx())
                        )
                        // Progress arc (92% of 360 = 331.2 deg)
                        drawArc(
                            color = PrimaryContainer,
                            startAngle = -90f,
                            sweepAngle = 331.2f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "92%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "PRESENT",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Stats Bento Header Title
        Text(
            text = "Quick Stats",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurface,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Bento Stats row 1 & 2
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Attendance stat
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.activeTab.value = SubTab.Attendance },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.EventAvailable, contentDescription = "Stat present", tint = PrimaryGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Attendance", fontSize = 12.sp, color = OnSurfaceVariant)
                        Text("92%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    }
                }
                // Fees stat (leads to Fees screen)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.currentScreen.value = Screen.Fees },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Payments, contentDescription = "Stat payments", tint = TertiaryAmber)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Fees Due", fontSize = 12.sp, color = OnSurfaceVariant)
                        Text(feesDueText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ErrorRed)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Best Result stat (leads to Results screen)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.currentScreen.value = Screen.Results },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Grade, contentDescription = "Stat grading", tint = SecondaryGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Latest Result", fontSize = 12.sp, color = OnSurfaceVariant)
                        Text("A+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    }
                }
                // Notifications count
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            Toast.makeText(context, "3 New messages from Sarah Johnson", Toast.LENGTH_SHORT).show()
                            viewModel.activeTab.value = SubTab.Chat
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box {
                            Icon(Icons.Default.Notifications, contentDescription = "Stat notices", tint = PrimaryGreen)
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ErrorRed)
                                    .align(Alignment.TopEnd)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Notifications", fontSize = 12.sp, color = OnSurfaceVariant)
                        Text("3 New", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions Grid Title
        Text(
            text = "Quick Actions",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurface,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grid row of 4 visual action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionItem(
                title = "Leave Request",
                icon = Icons.Default.EventBusy,
                onClick = {
                    viewModel.activeTab.value = SubTab.Attendance
                    viewModel.attendanceMode.value = AttendanceViewMode.LeaveRequests
                },
                modifier = Modifier.weight(1f)
            )
            QuickActionItem(
                title = "Online Exam",
                icon = Icons.Default.Quiz,
                onClick = { viewModel.currentScreen.value = Screen.Results },
                modifier = Modifier.weight(1f)
            )
            QuickActionItem(
                title = "View Notes",
                icon = Icons.Default.Description,
                onClick = { viewModel.activeTab.value = SubTab.Notes },
                modifier = Modifier.weight(1f)
            )
            QuickActionItem(
                title = "Chat Teacher",
                icon = Icons.Default.Chat,
                onClick = { viewModel.activeTab.value = SubTab.Chat },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Annual cultural fest visual announcement
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(180.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                            startY = 60f
                        )
                    )
                    // Draw custom auditorium seating illustration behind text
                    .drawBehind {
                        // Soft elegant gradient background
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF2C1E38), Color(0xFF131114)),
                                center = Offset(size.width / 2, size.height / 2),
                                radius = size.width
                            )
                        )
                        // Simple auditorium graphic pillars
                        drawLine(PrimaryGreen.copy(alpha = 0.6f), Offset(100f, 0f), Offset(100f, size.height), strokeWidth = 8f)
                        drawLine(PrimaryGreen.copy(alpha = 0.6f), Offset(size.width - 100f, 0f), Offset(size.width - 100f, size.height), strokeWidth = 8f)
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .background(color = TertiaryAmber, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Important", color = OnPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Annual Cultural Fest 2024",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Registration for extracurricular activities is now open. Don't miss out on the grand event!",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Upcoming class session card bento
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SecondaryContainer),
            border = BorderStroke(1.dp, PrimaryContainer.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "NEXT CLASS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnSecondaryContainer,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Advanced English Grammar",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSecondaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Time icon",
                        tint = OnSecondaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "10:30 AM - 11:45 AM",
                        fontSize = 12.sp,
                        color = OnSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        Toast.makeText(context, "Streaming Class link active at 10:30 AM!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OnSecondaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Join Session", color = SecondaryContainer, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// Custom button modifier wrapper to provide click responses
@Composable
fun QuickActionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh.copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryGreen,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}


// ==========================================
// 5. ATTENDANCE & LEAVE MANAGEMENT TAB
// ==========================================
@Composable
fun AttendanceTab(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val viewMode by viewModel.attendanceMode.collectAsState()
    val leaves by viewModel.leaveRequests.collectAsState()

    var selectedLeaveDate by remember { mutableStateOf("2023-10-18") }
    var selectedReason by remember { mutableStateOf("medical") }
    var detailsInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        // Platform top header
        SchoolTopBar(
            title = "Suraj Academy",
            userName = viewModel.loggedInUser.value,
            onNotificationClick = {
                Toast.makeText(context, "No new schedule updates at this time.", Toast.LENGTH_SHORT).show()
            }
        )

        // Sub tab toggle selection bar (Calendar overview vs Submit leaves)
        TabRow(
            selectedTabIndex = if (viewMode == AttendanceViewMode.StatsAndCalendar) 0 else 1,
            containerColor = SurfaceContainerLowest,
            contentColor = PrimaryGreen
        ) {
            Tab(
                selected = viewMode == AttendanceViewMode.StatsAndCalendar,
                onClick = { viewModel.attendanceMode.value = AttendanceViewMode.StatsAndCalendar },
                text = { Text("Stats & Calendar", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = viewMode == AttendanceViewMode.LeaveRequests,
                onClick = { viewModel.attendanceMode.value = AttendanceViewMode.LeaveRequests },
                text = { Text("Leave Requests", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (viewMode == AttendanceViewMode.StatsAndCalendar) {
                // Calendar Overview panel layout
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Overall card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Overall Attendance", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("Academic Session 2023-24", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(color = PrimaryContainer, shape = RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Good Standing", color = OnPrimaryContainer, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                                    Canvas(modifier = Modifier.size(72.dp)) {
                                        drawCircle(Color.White.copy(alpha = 0.15f), style = Stroke(width = 6.dp.toPx()))
                                        drawArc(
                                            color = PrimaryContainer,
                                            startAngle = -90f,
                                            sweepAngle = 331.2f,
                                            useCenter = false,
                                            style = Stroke(width = 6.dp.toPx())
                                        )
                                    }
                                    Text("92%", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Bento grid layout details
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatsMiniCard(title = "Present", value = "178 Days", colorCircle = SecondaryGreen, modifier = Modifier.weight(1f))
                            StatsMiniCard(title = "Absent", value = "12 Days", colorCircle = ErrorRed, modifier = Modifier.weight(1f))
                            StatsMiniCard(title = "Leave", value = "04 Days", colorCircle = Outline, modifier = Modifier.weight(1f))
                            StatsMiniCard(title = "Holiday", value = "22 Days", colorCircle = TertiaryAmber, modifier = Modifier.weight(1f))
                        }
                    }

                    // October Monthly calendar view
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("October 2023", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                                        Text("Monthly report summary", fontSize = 11.sp, color = OnSurfaceVariant)
                                    }
                                    Row {
                                        IconButton(onClick = {}) { Icon(Icons.Default.ChevronLeft, contentDescription = "Prev month") }
                                        IconButton(onClick = {}) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Calendar day names
                                val days = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    days.forEach {
                                        Text(it, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Sample row grid items of date numbers with dot highlights beneath
                                GridCalendarSample()

                                Spacer(modifier = Modifier.height(14.dp))

                                Divider(color = OutlineVariant.copy(alpha = 0.4f))

                                Spacer(modifier = Modifier.height(10.dp))

                                // Legends
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    LegendIndicator("Present", SecondaryGreen)
                                    LegendIndicator("Absent", ErrorRed)
                                    LegendIndicator("Leave", Outline)
                                    LegendIndicator("Holiday", TertiaryAmber)
                                }
                            }
                        }
                    }

                    // Schedule notice board cards
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ErrorContainer.copy(alpha = 0.3f))
                        ) {
                            Row(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Event, contentDescription = "Event icon", tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Upcoming: Diwali Vacation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnErrorContainer)
                                    Text("Academy will remain closed from Oct 24th to Oct 30th for festive holidays.", fontSize = 11.sp, color = OnErrorContainer.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }

                // Inline floating submit button leading to card toggle
                FloatingActionButton(
                    onClick = { viewModel.attendanceMode.value = AttendanceViewMode.LeaveRequests },
                    containerColor = PrimaryGreen,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add requests", tint = Color.White)
                }

            } else {
                // Leave Requests form layout
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Request Header
                    item {
                        Text(
                            text = "Leave Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "Request absence and track your leave status.",
                            fontSize = 13.sp,
                            color = OnSurfaceVariant
                        )
                    }

                    // Form container
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Submit Request", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = OnSurface)

                                Spacer(modifier = Modifier.height(14.dp))

                                // Date picker simulation
                                Text("Leave Date", fontSize = 12.sp, color = OnSurfaceVariant, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = selectedLeaveDate,
                                    onValueChange = { selectedLeaveDate = it },
                                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = "Leave Calendar") },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SurfaceBg, unfocusedContainerColor = SurfaceBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 12.dp)
                                )

                                // Reason selector outline
                                Text("Reason for Leave", fontSize = 12.sp, color = OnSurfaceVariant, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = selectedReason,
                                    onValueChange = { selectedReason = it },
                                    placeholder = { Text("Select a reason (medical, personal, family)") },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SurfaceBg, unfocusedContainerColor = SurfaceBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 12.dp)
                                )

                                // Details area
                                Text("Additional Details", fontSize = 12.sp, color = OnSurfaceVariant, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = detailsInput,
                                    onValueChange = { detailsInput = it },
                                    placeholder = { Text("Briefly explain your absence...") },
                                    maxLines = 4,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SurfaceBg, unfocusedContainerColor = SurfaceBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .padding(top = 4.dp, bottom = 16.dp)
                                )

                                Button(
                                    onClick = {
                                        if (detailsInput.isNotBlank()) {
                                            viewModel.submitLeaveRequest(selectedLeaveDate, selectedReason, detailsInput)
                                            detailsInput = ""
                                            Toast.makeText(context, "Leave Request Submitted Successfully!", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Please write additional details", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Submit Request", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Historic previous entries
                    item {
                        Text(
                            text = "Previous Requests",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // Render list entries from db
                    items(leaves) { request ->
                        HistoricRequestCard(request = request)
                    }

                    // Policy summary indicators bento
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, contentDescription = "Policy", tint = PrimaryGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Leave Policy", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Students are allowed up to 5 days of absence per semester without grade penalty.", fontSize = 11.sp, color = OnSurfaceVariant)
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
fun StatsMiniCard(title: String, value: String, colorCircle: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colorCircle))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, fontSize = 10.sp, color = OnSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun GridCalendarSample() {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sample rows representing month dates
        Row(modifier = Modifier.fillMaxWidth()) {
            CalendarDayItem("24", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("25", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("26", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("27", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("28", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("29", isMuted = true, modifier = Modifier.weight(1f))
            CalendarDayItem("1", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            CalendarDayItem("2", colorDot = TertiaryAmber, modifier = Modifier.weight(1f))
            CalendarDayItem("3", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
            CalendarDayItem("4", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
            CalendarDayItem("5", colorDot = ErrorRed, modifier = Modifier.weight(1f))
            CalendarDayItem("6", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
            CalendarDayItem("7", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
            CalendarDayItem("8", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            CalendarDayItem("9", colorDot = SecondaryGreen, modifier = Modifier.weight(1f))
            CalendarDayItem("10", colorDot = Outline, modifier = Modifier.weight(1f))
            CalendarDayItem("11", colorDot = SecondaryGreen, isActiveCircle = true, modifier = Modifier.weight(1f))
            CalendarDayItem("12", modifier = Modifier.weight(1f))
            CalendarDayItem("13", modifier = Modifier.weight(1f))
            CalendarDayItem("14", modifier = Modifier.weight(1f))
            CalendarDayItem("15", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CalendarDayItem(
    digit: String,
    isMuted: Boolean = false,
    colorDot: Color? = null,
    isActiveCircle: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.height(44.dp)
    ) {
        if (isActiveCircle) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, PrimaryGreen, CircleShape)
                    .background(PrimaryContainer.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(digit, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
            }
        } else {
            Text(
                text = digit,
                fontSize = 12.sp,
                color = if (isMuted) OnSurfaceVariant.copy(alpha = 0.3f) else OnSurface,
                fontWeight = if (isMuted) FontWeight.Normal else FontWeight.Medium
            )
        }
        if (colorDot != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(colorDot)
            )
        }
    }
}

@Composable
fun LegendIndicator(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 9.sp, color = OnSurfaceVariant, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HistoricRequestCard(request: LeaveRequest) {
    // Beautiful item cards representing leave request entries
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.dateStr,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = OnSurface
                )
                Text(
                    text = request.details,
                    fontSize = 11.sp,
                    color = OnSurfaceVariant,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val statusBg = when (request.status) {
                "Approved" -> SecondaryContainer
                "Rejected" -> ErrorContainer
                else -> TertiaryContainer.copy(alpha = 0.2f)
            }
            val statusColor = when (request.status) {
                "Approved" -> OnSecondaryContainer
                "Rejected" -> OnErrorContainer
                else -> TertiaryAmber
            }
            Box(
                modifier = Modifier
                    .background(statusBg, RoundedCornerShape(fullScalarPercent()))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(request.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}


// ==========================================
// 6. NOTES LIBRARY TAB
// ==========================================
@Composable
fun NotesTab(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val searchVal by viewModel.searchInput.collectAsState()
    val activeFilter by viewModel.selectedFilter.collectAsState()

    // Mock PDF library resources
    val engMediumNotes = listOf(
        MockNoteItem("Advanced Algebra Mastery", "Complete module covering quadratic equations and arithmetic progression with solved examples.", "Math"),
        MockNoteItem("Biology: Life Processes", "Visual guides and summarized concepts for digestion, respiration, and excretion systems.", "Science"),
        MockNoteItem("Chemical Reactions", "Balancing equations and study of redox reactions simplified for quick revision.", "Chemistry"),
        MockNoteItem("English Prose Analysis", "In-depth summary of all main prose chapters with character sketches and themes.", "English")
    )

    val gujMediumNotes = listOf(
        MockNoteItem("ગણિત: પાયાના ખ્યાલો", "સમીકરણો અને ભૂમિતિના મહત્વના પ્રશ્નોનું સરળ રીતે નિરૂપણ અને ઉકેલો.", "Math"),
        MockNoteItem("વિજ્ઞાન: બોર્ડ રિવિઝન", "તમામ મુખ્ય પ્રકરણોનું સંક્ષિપ્ત પુનરાવર્તન અને મહત્વના ડાયાગ્રામ્સની યાદી.", "Science")
    )

    val filteredEng = engMediumNotes.filter {
        it.title.contains(searchVal, ignoreCase = true) || it.desc.contains(searchVal, ignoreCase = true)
    }
    val filteredGuj = gujMediumNotes.filter {
        it.title.contains(searchVal, ignoreCase = true) || it.desc.contains(searchVal, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Topbar header
        item {
            SchoolTopBar(
                title = "Suraj Academy",
                userName = viewModel.loggedInUser.value,
                onNotificationClick = {
                    Toast.makeText(context, "Notes database updated for 2024 board specs!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Featured book collection hero banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(260.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // Stunning macro study space illustration render
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF1D2611), Color(0xFF0C0F07))
                                )
                            )
                            // Draw glowing abstract geometries representing digital tables
                            drawCircle(
                                color = PrimaryContainer.copy(alpha = 0.12f),
                                radius = size.width * 0.4f,
                                center = Offset(size.width * 0.8f, size.height * 0.4f)
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(PrimaryContainer, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("Featured Collection", color = OnPrimaryContainer, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Master English Literature",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Comprehensive revision notes for the 2024 board exams. English Medium & Gujarati Medium available.",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    Toast.makeText(context, "Opening instant PDF preview...", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play icon", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Quick Preview", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    Toast.makeText(context, "Saved to local cache directory successfully", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text("Save to My Files", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter rows
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                     value = searchVal,
                     onValueChange = { viewModel.searchInput.value = it },
                     placeholder = { Text("Search for subjects, chapters...") },
                     leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                     shape = RoundedCornerShape(26.dp),
                     colors = OutlinedTextFieldDefaults.colors(
                         focusedContainerColor = SurfaceContainerHigh,
                         unfocusedContainerColor = SurfaceContainerHigh,
                         focusedTextColor = OnSurface,
                         unfocusedTextColor = OnSurface,
                         focusedBorderColor = PrimaryGreen,
                         unfocusedBorderColor = Color.Transparent
                     ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable category filters
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filtersList = listOf("All Standards", "Std.10 EM", "Std.10 GM", "Std.12 Science")
                    items(filtersList) { filterVal ->
                        val isSelected = filterVal == activeFilter
                        FilterPill(
                            label = filterVal,
                            isSelected = isSelected,
                            onClick = { viewModel.selectedFilter.value = filterVal }
                        )
                    }
                }
            }
        }

        // English Medium collection
        if (activeFilter == "All Standards" || activeFilter == "Std.10 EM") {
            item {
                Text(
                    text = "Std. 10 English Medium",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredEng) { item ->
                        NotesCard(note = item, isGuj = false)
                    }
                }
            }
        }

        // Gujarati Medium collection
        if (activeFilter == "All Standards" || activeFilter == "Std.10 GM") {
            item {
                Text(
                    text = "Std. 10 Gujarati Medium",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredGuj) { item ->
                        NotesCard(note = item, isGuj = true)
                    }
                }
            }
        }
    }
}

data class MockNoteItem(val title: String, val desc: String, val subject: String)

@Composable
fun FilterPill(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) PrimaryGreen else SurfaceContainerHigh,
                RoundedCornerShape(fullScalarPercent())
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else OnSurfaceVariant
        )
    }
}

@Composable
fun NotesCard(note: MockNoteItem, isGuj: Boolean) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .width(260.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
    ) {
        Column {
            // Textured illustration placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .drawBehind {
                        // Drawing professional board geometry or workbook theme background
                        if (isGuj) {
                            // Chalkboard green look
                            drawRect(Color(0xFF2C3E2D))
                            // Simple geometric math lines
                            drawLine(Color.White.copy(alpha = 0.2f), Offset(10f, 10f), Offset(size.width, size.height), strokeWidth = 2f)
                            drawLine(Color.White.copy(alpha = 0.2f), Offset(10f, size.height - 20f), Offset(size.width, 20f), strokeWidth = 2f)
                        } else {
                            // Modern minimalist graph sheet white/green accents
                            drawRect(Color(0xFFEFECE9))
                            val gridSpacing = 40f
                            for (x in 0..(size.width / gridSpacing).toInt()) {
                                drawLine(PrimaryGreen.copy(alpha = 0.1f), Offset(x * gridSpacing, 0f), Offset(x * gridSpacing, size.height))
                            }
                            for (y in 0..(size.height / gridSpacing).toInt()) {
                                drawLine(PrimaryGreen.copy(alpha = 0.1f), Offset(0f, y * gridSpacing), Offset(size.width, y * gridSpacing))
                            }
                        }
                    }
            ) {
                // Left-top floating PDF symbol red badge
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "PDF badge",
                        tint = ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = note.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = note.desc,
                    fontSize = 11.sp,
                    color = OnSurfaceVariant,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Loading instant preview: ${note.title}", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, OutlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, contentDescription = "View", modifier = Modifier.size(12.dp), tint = OnSurface)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("View", fontSize = 10.sp, color = OnSurface, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            Toast.makeText(context, "Beginning background PDF download...", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(34.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Download, contentDescription = "Download", modifier = Modifier.size(12.dp), tint = OnPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download", fontSize = 10.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 7. DIRECT TEACHER CHAT TAB
// ==========================================
@Composable
fun ChatTab(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val messages by viewModel.chatMessages.collectAsState()
    var inputMessageText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        // Teacher direct dialogue header panel active indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(SurfaceContainerLowest)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.activeTab.value = SubTab.Home }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryGreen)
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Sarah Portrait", tint = PrimaryGreen)
                    }
                    // Green dot online Indicator
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SecondaryGreen)
                            .border(1.5.dp, Color.White, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text("Sarah Johnson", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Text("Active now", fontSize = 11.sp, color = SecondaryGreen, fontWeight = FontWeight.SemiBold)
                }
            }

            Row {
                IconButton(onClick = {}) { Icon(Icons.Default.VideoCall, contentDescription = "Video", tint = PrimaryGreen) }
                IconButton(onClick = {}) { Icon(Icons.Default.Call, contentDescription = "Call", tint = PrimaryGreen) }
            }
        }

        // Thread Canvas list
        Box(modifier = Modifier.weight(1.2f)) {
            val listState = rememberScrollState()
            LaunchedEffect(messages.size) {
                listState.scrollTo(listState.maxValue)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(listState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Today Separator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                        shape = RoundedCornerShape(fullScalarPercent())
                    ) {
                        Text(
                            "Today",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }

                // Messages lists mapper
                messages.forEach { msg ->
                    val isStudent = msg.sender == "Student"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isStudent) Alignment.End else Alignment.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isStudent) 16.dp else 4.dp,
                                bottomEnd = if (isStudent) 4.dp else 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isStudent) PrimaryGreen else SurfaceContainerHigh.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.content,
                                    fontSize = 13.sp,
                                    color = if (isStudent) Color.White else OnSurface,
                                    lineHeight = 18.sp
                                )

                                if (msg.hasAttachment) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                Toast.makeText(context, "Downloading PDF: ${msg.attachmentName}", Toast.LENGTH_SHORT).show()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(TertiaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Description, contentDescription = "PDF File Icon", tint = OnTertiaryContainer, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(msg.attachmentName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(msg.attachmentSize + " • PDF", fontSize = 9.sp, color = OnSurfaceVariant)
                                            }
                                            Icon(Icons.Default.Download, contentDescription = "PDF Download button", tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = msg.timeStr,
                                fontSize = 9.sp,
                                color = OnSurfaceVariant
                            )
                            if (isStudent) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Read receipt",
                                    tint = SecondaryGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // typing indicator simulated
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text(
                        text = "Sarah is typing",
                        fontSize = 11.sp,
                        color = OnSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(Outline))
                    Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(Outline))
                    Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(Outline))
                }
            }
        }

        // Circular dynamic edit trigger input Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                IconButton(onClick = {}) { Icon(Icons.Default.Add, contentDescription = "Add attachments", tint = OnSurfaceVariant) }

                TextField(
                    value = inputMessageText,
                    onValueChange = { inputMessageText = it },
                    placeholder = { Text("Type your message...", fontSize = 13.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {}) { Icon(Icons.Default.Mood, contentDescription = "Emojis", tint = OnSurfaceVariant) }
                IconButton(onClick = {}) { Icon(Icons.Default.AttachFile, contentDescription = "Attach file", tint = OnSurfaceVariant) }

                IconButton(
                    onClick = {
                        if (inputMessageText.isNotBlank()) {
                            viewModel.sendChatMessage(inputMessageText)
                            inputMessageText = ""
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}


// ==========================================
// 8. SETTINGS TAB (Profile, Logout, Results & Fees access)
// ==========================================
@Composable
fun SettingsTab(viewModel: AcademyViewModel) {
    val context = LocalContext.current
    val studentName by viewModel.loggedInUser.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .verticalScroll(rememberScrollState())
    ) {
        SchoolTopBar(
            title = "Suraj Academy",
            userName = studentName,
            onNotificationClick = {
                Toast.makeText(context, "No alerts active", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Large user profile overview card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, PrimaryContainer, CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryGreen, modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(studentName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                Text("Universal Profile ID: SA-2023-9912", fontSize = 12.sp, color = OnSurfaceVariant)

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .background(SecondaryContainer, RoundedCornerShape(fullScalarPercent()))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text("Class Representative", color = OnSecondaryContainer, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Actions navigation items bento
        Text(
            text = "Academics & Finances",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
        ) {
            Column {
                SettingsNavigationItem(
                    label = "Academic Performance Results",
                    icon = Icons.Default.Grade,
                    onClick = { viewModel.currentScreen.value = Screen.Results }
                )
                Divider(color = OutlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsNavigationItem(
                    label = "School Fees Management",
                    icon = Icons.Default.Payments,
                    onClick = { viewModel.currentScreen.value = Screen.Fees }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Extra choices
        Text(
            text = "System Actions",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
        ) {
            Column {
                SettingsNavigationItem(
                    label = "Reset System Defaults",
                    icon = Icons.Default.Sync,
                    onClick = {
                        Toast.makeText(context, "System state validated successfully!", Toast.LENGTH_SHORT).show()
                    }
                )
                Divider(color = OutlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsNavigationItem(
                    label = "App Terms of Service",
                    icon = Icons.Default.Info,
                    onClick = {
                        Toast.makeText(context, "Suraj Academy Digital Portal v1.0", Toast.LENGTH_SHORT).show()
                    }
                )
                Divider(color = OutlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsNavigationItem(
                    label = "Logout",
                    icon = Icons.Default.Logout,
                    textColor = ErrorRed,
                    onClick = {
                        viewModel.currentScreen.value = Screen.Login
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun SettingsNavigationItem(
    label: String,
    icon: ImageVector,
    textColor: Color = OnSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, tint = if (textColor == ErrorRed) ErrorRed else PrimaryGreen)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Navigate detail", tint = Outline)
    }
}


// ==========================================
// 9. SCHOOL RESULTS SCREEN (A+ Hero overview page)
// ==========================================
@Composable
fun ResultsScreen(viewModel: AcademyViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = SurfaceBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go back to dashboard", tint = PrimaryGreen)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Student Results", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
            }

            // High impact overall score hero panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(fullScalarPercent()))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text("LATEST RESULT", color = OnPrimaryContainer, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Advanced English Proficiency", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = OnPrimaryContainer)

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("OVERALL SCORE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnPrimaryContainer.copy(alpha = 0.7f))
                            Text("94%", fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = OnPrimaryContainer)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("ACADEMY RANK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnPrimaryContainer.copy(alpha = 0.7f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MilitaryTech, contentDescription = "Rank badge medal", tint = TertiaryAmber, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("2nd Place", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnPrimaryContainer)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Minimal animated SVG Canvas performance trend micro spark-chart
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, contentDescription = "Trend up", tint = PrimaryGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Performance Trend", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            ) {
                                val pathSpark = Path().apply {
                                    moveTo(0f, size.height * 0.8f)
                                    cubicTo(
                                        size.width * 0.25f, size.height * 0.7f,
                                        size.width * 0.5f, size.height * 0.3f,
                                        size.width * 0.75f, size.height * 0.4f
                                    )
                                    lineTo(size.width, size.height * 0.15f)
                                }
                                drawPath(
                                    path = pathSpark,
                                    color = PrimaryGreen,
                                    style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                                drawCircle(PrimaryGreen, radius = 4.dp.toPx(), center = Offset(size.width, size.height * 0.15f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Jan", fontSize = 9.sp, color = OnSurfaceVariant)
                                Text("Feb", fontSize = 9.sp, color = OnSurfaceVariant)
                                Text("Mar", fontSize = 9.sp, color = OnSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Test lists
            Text(
                text = "Recent Test History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Test cards items
            TestHistoryItem(title = "Verbal Reasoning Quiz", dateStr = "24 Oct 2023", score = 88, topper = "A. Sharma", rank = "5th")
            TestHistoryItem(title = "Grammar Fundamentals", dateStr = "12 Oct 2023", score = 96, topper = "You (Aryan Patel)", rank = "1st")
            TestHistoryItem(title = "Pronunciation Lab", dateStr = "05 Oct 2023", score = 82, topper = "R. Kent", rank = "12th")

            Spacer(modifier = Modifier.height(24.dp))

            // Download CTA
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = {
                        Toast.makeText(context, "Beginning local report synthesis card PDF...", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF document logo", tint = OnPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download Detailed Report (PDF)", color = OnPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun TestHistoryItem(title: String, dateStr: String, score: Int, topper: String, rank: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Text(dateStr, fontSize = 11.sp, color = OnSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .background(SecondaryContainer, RoundedCornerShape(fullScalarPercent()))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("VERIFIED", color = OnSecondaryContainer, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Score", fontSize = 12.sp, color = OnSurfaceVariant)
                Text("$score/100", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Score horizontal line segment
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(SurfaceContainerHigh, RoundedCornerShape(fullScalarPercent()))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(score / 100f)
                        .background(PrimaryGreen, RoundedCornerShape(fullScalarPercent()))
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("RANK", fontSize = 9.sp, color = OnSurfaceVariant, fontWeight = FontWeight.Bold)
                    Text(rank, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("TOPPER", fontSize = 9.sp, color = OnSurfaceVariant, fontWeight = FontWeight.Bold)
                    Text(topper, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                }
            }
        }
    }
}


// ==========================================
// 10. SCHOOL FEES SCREEN (80% Paid donut schedule)
// ==========================================
@Composable
fun FeesScreen(viewModel: AcademyViewModel, onBack: () -> Unit) {
    val installments by viewModel.paymentInstallments.collectAsState()

    // Calculate dynamic state
    val totalAmount = installments.sumOf { it.amount }
    val paidAmount = installments.filter { it.isPaid }.sumOf { it.amount }
    val dueAmount = totalAmount - paidAmount
    val percentPaid = if (totalAmount > 0) ((paidAmount.toFloat() / totalAmount) * 100).toInt() else 0

    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = SurfaceBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go back to dashboard", tint = PrimaryGreen)
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Clean header matches screenshots
                Text("Fees Management", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
            }

            // Radial progress display card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(140.dp)) {
                            // Donut Track grey layer
                            drawCircle(
                                color = SurfaceContainerHigh,
                                style = Stroke(width = 10.dp.toPx())
                            )
                            // Animated Sweep arc based on dynamically computed paid percentage
                            drawArc(
                                color = PrimaryGreen,
                                startAngle = -90f,
                                sweepAngle = (percentPaid / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$percentPaid%", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryGreen)
                            Text("Paid", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("₹$paidAmount / ₹$totalAmount Paid", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Text("Academic Year 2023-24", fontSize = 12.sp, color = OnSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bento stats grids
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Balance due
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = "stat", tint = ErrorRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Balance Due", fontSize = 11.sp, color = OnSurfaceVariant)
                        Text("₹$dueAmount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ErrorRed)
                    }
                }
                // Receipts generated
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = "stat", tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Receipts", fontSize = 11.sp, color = OnSurfaceVariant)
                        val genCount = installments.count { it.isPaid }
                        Text("$genCount Generated", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    }
                }
                // Next due
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = "stat", tint = TertiaryAmber, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Next Due", fontSize = 11.sp, color = OnSurfaceVariant)
                        val dueDate = if (dueAmount > 0) "15 Nov" else "None"
                        Text(dueDate, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Installments breakdown schedule list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Payment Schedule", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                TextButton(onClick = {
                    Toast.makeText(context, "Statement synthesized. Saving to downloads...", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.Download, contentDescription = "Download Statement", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Statement", fontSize = 12.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Show list details
            installments.forEach { installment ->
                InstallmentCardItem(
                    installment = installment,
                    onPayClicked = { id ->
                        viewModel.payInstallment(id)
                        Toast.makeText(context, "Payment Processed successfully! Receipt active.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun InstallmentCardItem(installment: PaymentInstallment, onPayClicked: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        border = if (installment.isPaid) {
            BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.5f))
        } else {
            BorderStroke(1.5.dp, ErrorContainer) // Highlight due installment elegantly
        }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular status icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (installment.isPaid) SecondaryContainer else ErrorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (installment.isPaid) Icons.Default.CheckCircle else Icons.Default.PriorityHigh,
                        contentDescription = "Installment status logo",
                        tint = if (installment.isPaid) OnSecondaryContainer else ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(installment.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Text(installment.dueDateStr, fontSize = 11.sp, color = if (installment.isPaid) OnSurfaceVariant else ErrorRed)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("₹${installment.amount}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (installment.isPaid) SecondaryGreen else ErrorRed)
                if (installment.isPaid) {
                    Box(
                        modifier = Modifier
                            .background(SecondaryContainer.copy(alpha = 0.3f), RoundedCornerShape(fullScalarPercent()))
                            .padding(horizontal = 8.dp, vertical = 1.dp)
                    ) {
                        Text("PAID", color = SecondaryGreen, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Button(
                        onClick = { onPayClicked(installment.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                        shape = RoundedCornerShape(fullScalarPercent()),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Pay Now", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
