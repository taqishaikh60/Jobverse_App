package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.*
import com.example.ui.viewmodel.HunermandViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController, viewModel: HunermandViewModel) {
    val splashTarget by viewModel.splashTarget.collectAsState()
    var triggerFadeIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        triggerFadeIn = true
        delay(2200) // Beautiful cinematic entry pause
        val target = splashTarget ?: "landing"
        navController.navigate(target) {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Purple40, PurpleGrey40)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = triggerFadeIn,
            enter = fadeIn(animationSpec = tween(1200))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Interactive App Logo Icon Group
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        .border(2.dp, Pink80, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Handyman,
                        contentDescription = "App Logo",
                        tint = Pink80,
                        modifier = Modifier.size(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "HUNERMAND",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                        color = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "LOCAL EXPERT MARKETPLACE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = Pink80
                    )
                )

                Spacer(modifier = Modifier.height(40.dp))

                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Pink80,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}

@Composable
fun LandingScreen(navController: NavController, viewModel: HunermandViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightSlate)
    ) {
        // Gradient Top Accent Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Purple40, Purple40.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Welcome Top Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.HomeRepairService,
                        contentDescription = null,
                        tint = Pink80,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Jobverse App",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Department of Software Engineering Quest Nawabshah",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = LightSlate.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // Beautiful Descriptive Graphic Card representing Hunermand
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Engineering,
                        contentDescription = "Workers",
                        tint = Purple40,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Pristine Local Connections",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepSienna
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Instantly connect with credible electricians, plumbers, masons, painters, tailors, or carpenters in Jamshoro, Hyderabad, Karachi, and surrounding areas of Sindh.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            lineHeight = 22.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Options Tray (Guest Browsing vs Secure Logins)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { navController.navigate("cnic_entry") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign In / Sign Up",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.selectExpertCategory("All")
                            navController.navigate("experts_home")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Purple40)
                    ) {
                        Icon(imageVector = Icons.Filled.People, contentDescription = null, tint = Purple40)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Find Experts", color = Purple40, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.selectJobCategory("All")
                            navController.navigate("jobs_home")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Purple40)
                    ) {
                        Icon(imageVector = Icons.Filled.WorkOutline, contentDescription = null, tint = Purple40)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Find Jobs", color = Purple40, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }


            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CnicEntryScreen(navController: NavController, viewModel: HunermandViewModel) {
    var cnicInput by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.clearAuthErrorMessage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Identity Verification", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Filled.Badge,
                contentDescription = "CNIC",
                tint = Purple40,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Enter Your CNIC",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepSienna
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "We use Pakistani CNIC system to verify identity and build a trusted service circle.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = cnicInput,
                onValueChange = { input ->
                    // Automated CNIC Formatting helper (13 numbers + 2 dashes: XXXXX-XXXXXXX-X)
                    val clean = input.replace("-", "").filter { it.isDigit() }
                    val formatted = when {
                        clean.length <= 5 -> clean
                        clean.length <= 12 -> "${clean.substring(0, 5)}-${clean.substring(5)}"
                        else -> "${clean.substring(0, 5)}-${clean.substring(5, 12)}-${clean.substring(12, minOf(clean.length, 13))}"
                    }
                    if (clean.length <= 13) {
                        cnicInput = formatted
                    }
                },
                label = { Text("CNIC Number") },
                placeholder = { Text("11111-1111111-1") },
                leadingIcon = { Icon(imageVector = Icons.Filled.CreditCard, contentDescription = null, tint = Purple40) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = authError ?: "",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    viewModel.verifyCnic(
                        cnic = cnicInput,
                        onUserExists = {
                            navController.navigate("password_entry")
                        },
                        onNewUser = {
                            navController.navigate("register_personal")
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Verify CNIC", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(navController: NavController, viewModel: HunermandViewModel) {
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val regCnicVal by viewModel.regCnic.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Password", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Password",
                tint = Purple40,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepSienna
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sign in to account for CNIC: $regCnicVal",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Enter Password") },
                leadingIcon = { Icon(imageVector = Icons.Filled.VpnKey, contentDescription = null, tint = Purple40) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle text eye")
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = authError ?: "",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    viewModel.performSignIn(
                        password = passwordInput,
                        onCompleted = { homeRoute ->
                            navController.navigate(homeRoute) {
                                popUpTo("landing") { inclusive = true }
                            }
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Login Securely", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(imageVector = Icons.Filled.LockOpen, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPersonalScreen(navController: NavController, viewModel: HunermandViewModel) {
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New User Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = "Contact Info",
                tint = Purple40,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Personal Profile",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepSienna
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Provide your correct name and mobile contact so hiring experts or employers can reach you instantly.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Purple40) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it.filter { ch -> ch.isDigit() } },
                label = { Text("Contact Phone / WhatsApp") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Phone, contentDescription = null, tint = Purple40) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("03XXXXXXXXX") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            if (localError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = localError ?: "",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    if (nameInput.trim().length < 3) {
                        localError = "Full Name must be at least 3 letters."
                        return@Button
                    }
                    if (phoneInput.trim().length < 11) {
                        localError = "Please enter a valid 11-digit mobile phone."
                        return@Button
                    }
                    localError = null
                    viewModel.regName.value = nameInput.trim()
                    viewModel.regPhone.value = phoneInput.trim()
                    navController.navigate("register_password_role")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPasswordRoleScreen(navController: NavController, viewModel: HunermandViewModel) {
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("Zaroratmand") } // "Zaroratmand" or "Hunermand"
    var localError by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Password & Role", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Setup Security & Purpose",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepSienna
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password Input Box
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Choose a Password") },
                leadingIcon = { Icon(imageVector = Icons.Filled.VpnKey, contentDescription = null, tint = Purple40) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle password visually")
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Confirm Password Input Box
            OutlinedTextField(
                value = confirmPasswordInput,
                onValueChange = { confirmPasswordInput = it },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(imageVector = Icons.Filled.LockClock, contentDescription = null, tint = Purple40) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Beautiful Descriptive Role Selection Title
            Text(
                text = "Select Registration Role",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DeepSienna),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Zaroratmand Selector Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedRole = "Zaroratmand" },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedRole == "Zaroratmand") Purple80.copy(alpha = 0.3f) else Color.White
                ),
                border = BorderStroke(
                    width = if (selectedRole == "Zaroratmand") 2.dp else 1.dp,
                    color = if (selectedRole == "Zaroratmand") Purple40 else CardOutline
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Handshake,
                        contentDescription = "Client Role",
                        tint = Purple40,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Client (Buyer / Employer)", fontWeight = FontWeight.Bold, color = DeepSienna)
                        Text(text = "I want to post real-time jobs and hire skilled local experts.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hunermand Selector Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedRole = "Hunermand" },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedRole == "Hunermand") Purple80.copy(alpha = 0.3f) else Color.White
                ),
                border = BorderStroke(
                    width = if (selectedRole == "Hunermand") 2.dp else 1.dp,
                    color = if (selectedRole == "Hunermand") Purple40 else CardOutline
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Construction,
                        contentDescription = "Expert Role",
                        tint = Purple40,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Expert (Skilled Professional)", fontWeight = FontWeight.Bold, color = DeepSienna)
                        Text(text = "I have services to offer (e.g. Electrician, Tailor, Carpenter).", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            if (localError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = localError ?: "",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    if (passwordInput.length < 4) {
                        localError = "Password must be at least 4 characters."
                        return@Button
                    }
                    if (passwordInput != confirmPasswordInput) {
                        localError = "Passwords do not match."
                        return@Button
                    }
                    localError = null
                    viewModel.regPassword.value = passwordInput
                    viewModel.regRole.value = selectedRole

                    if (selectedRole == "Zaroratmand") {
                        viewModel.performRegisterZaroratmand {
                            navController.navigate("experts_home") {
                                popUpTo("landing") { inclusive = true }
                            }
                        }
                    } else {
                        navController.navigate("register_expert_specific")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                val buttonText = if (selectedRole == "Zaroratmand") "Complete Registration" else "Continue to Expert Details"
                Text(text = buttonText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterExpertSpecificScreen(navController: NavController, viewModel: HunermandViewModel) {
    var selectedSkill by remember { mutableStateOf("Plumber") }
    var experienceInput by remember { mutableStateOf("3") }
    var selectedLocation by remember { mutableStateOf("Jamshoro") }
    var bioInput by remember { mutableStateOf("") }
    var certificationsInput by remember { mutableStateOf("") }

    val keySkills = listOf("Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
    val SindhLocations = listOf("Jamshoro", "Hyderabad", "Karachi", "Matiari", "Hala", "Sakrand", "Nawabshah", "Mirpurkhas", "Sukkur", "Larkana")

    var skillExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expert Skills Form", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Showcase Your Skills",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepSienna
                ),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "We display this on your public card for buyers looking to book services.",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Dropdown Selected Skill
            ExposedDropdownMenuBox(
                expanded = skillExpanded,
                onExpandedChange = { skillExpanded = !skillExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = selectedSkill,
                    onValueChange = {},
                    label = { Text("Specialty Service Category") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Construction, contentDescription = null, tint = Purple40) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = skillExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = skillExpanded,
                    onDismissRequest = { skillExpanded = false }
                ) {
                    keySkills.forEach { skill ->
                        DropdownMenuItem(
                            text = { Text(skill) },
                            onClick = {
                                selectedSkill = skill
                                skillExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Experience input
            OutlinedTextField(
                value = experienceInput,
                onValueChange = { experienceInput = it.filter { ch -> ch.isDigit() } },
                label = { Text("Years of Experience") },
                leadingIcon = { Icon(imageVector = Icons.Filled.WorkspacePremium, contentDescription = null, tint = Purple40) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown Selected City/Location
            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = !locationExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = selectedLocation,
                    onValueChange = {},
                    label = { Text("Operative City / Region") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = Purple40) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = locationExpanded,
                    onDismissRequest = { locationExpanded = false }
                ) {
                    SindhLocations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                selectedLocation = loc
                                locationExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bio / Description
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Describe Your Expertise / Bio") },
                placeholder = { Text("e.g., Expert in commercial bathroom design and drainage maintenance.") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Notes, contentDescription = null, tint = Purple40) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Certifications Reference
            OutlinedTextField(
                value = certificationsInput,
                onValueChange = { certificationsInput = it },
                label = { Text("Certifications / Training Info") },
                placeholder = { Text("e.g., GC CS Technical Institute Diploma 2020") },
                leadingIcon = { Icon(imageVector = Icons.Filled.CardMembership, contentDescription = null, tint = Purple40) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    viewModel.regExpertSkills.value = selectedSkill
                    viewModel.regExpertExperience.value = experienceInput.ifBlank { "1" }
                    viewModel.regExpertLocation.value = selectedLocation
                    viewModel.regExpertBio.value = bioInput
                    viewModel.regExpertCertifications.value = certificationsInput

                    viewModel.performRegisterHunermand {
                        navController.navigate("jobs_home") {
                            popUpTo("landing") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Launch Partner Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(imageVector = Icons.Filled.Verified, contentDescription = null)
            }
        }
    }
}
