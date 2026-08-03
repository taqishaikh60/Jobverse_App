package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.model.Job
import com.example.data.model.User
import com.example.ui.theme.*
import com.example.ui.viewmodel.HunermandViewModel

// Static avatar utilities
val AVATAR_COLORS = listOf(
    Color(0xFF00796B), // Deep Teal
    Color(0xFFE64A19), // Deep Orange
    Color(0xFF303F9F), // Indigo
    Color(0xFFC2185B), // Pink
    Color(0xFF388E3C), // Green
    Color(0xFF512DA8)  // Deep Purple
)

val AVATAR_LABELS = listOf("HM", "BA", "WA", "ZA", "KK", "FW")

@Composable
fun AvatarCircle(avatarId: Int, size: Int = 50, borderT: Int = 1) {
    val index = avatarId.coerceIn(0, 5)
    val color = AVATAR_COLORS[index]
    val label = AVATAR_LABELS[index]

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
            .padding(1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = (size / 3).sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertsHomeScreen(navController: NavController, viewModel: HunermandViewModel) {
    val experts by viewModel.expertsList.collectAsState()
    val searchQuery by viewModel.expertSearchQuery.collectAsState()
    val selectedCategory by viewModel.selectedExpertCategory.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedExpertForDetail by remember { mutableStateOf<User?>(null) }
    val categories = listOf("All", "Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Jobverse Experts", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        currentUser?.let {
                            AvatarCircle(avatarId = it.profileImageId, size = 32)
                        } ?: Icon(imageVector = Icons.Filled.AccountCircle, contentDescription = "Profile", tint = Purple40)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            HunermandBottomNavigation(
                currentRoute = "experts",
                onNavigate = { route ->
                    if (route == "experts") return@HunermandBottomNavigation
                    if (route == "jobs") {
                        viewModel.selectJobCategory("All")
                        navController.navigate("jobs_home")
                    } else if (route == "profile") {
                        navController.navigate("profile")
                    }
                }
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Elegant Welcome Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Find Skilled Help",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DeepSienna
                    )
                    Text(
                        text = currentUser?.let { "Assisting ${it.name} (${it.role})" } ?: "Guest Mode - Browse Services",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                // Small badge highlighting Sindh/Jamshoro Area
                Card(
                    colors = CardDefaults.cardColors(containerColor = Purple80.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = Purple40, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Sindh", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Purple40)
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateExpertSearch(it) },
                placeholder = { Text("Search by skill, name, or location...") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Purple40) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateExpertSearch("") }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Horizontal Categories Scroll
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectExpertCategory(cat) },
                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Purple40,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = DeepSienna
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) Color.Transparent else CardOutline,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            // Experts Recycler
            if (experts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PersonSearch,
                            contentDescription = "No Experts Found",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No experts match the filters.",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = "Try clearing search or picking another category.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(experts) { expert ->
                        ExpertItemCard(expert = expert) {
                            selectedExpertForDetail = expert
                        }
                    }
                }
            }
        }

        // Details Modal Popup Dialog
        selectedExpertForDetail?.let { expert ->
            AlertDialog(
                onDismissRequest = { selectedExpertForDetail = null },
                confirmButton = {
                    TextButton(onClick = { selectedExpertForDetail = null }) {
                        Text("Close", color = Purple40, fontWeight = FontWeight.Bold)
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(avatarId = expert.profileImageId, size = 42)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = expert.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DeepSienna)
                            Text(text = expert.skills ?: "Expert", fontSize = 13.sp, color = Purple40, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Divider()

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Rating: ${expert.rating} / 5.0", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.WorkHistory, contentDescription = null, tint = Purple40, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "${expert.experience} Years Experience", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Works in: ${expert.location ?: "Jamshoro"}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(text = "About Professional:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepSienna)
                        Text(
                            text = expert.bio ?: "Certified expert available for instant local service requests.",
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(text = "Certifications / Training:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepSienna)
                        Text(
                            text = expert.certifications ?: "Verified Local Expert Practitioner",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Direct Communications",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Purple40)
                        )

                        if (currentUser == null) {
                            // Guest mode warning
                            Card(
                                colors = CardDefaults.cardColors(containerColor = OrangeAccent.copy(alpha = 0.15f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = OrangeAccent)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Please register and log in to contact professionals.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OrangeAccent
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Dialer INTENT
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${expert.phone}"))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open dialer.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple40)
                                ) {
                                    Icon(imageVector = Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                // Whatsapp INTENT
                                Button(
                                    onClick = {
                                        try {
                                            val number = expert.phone.trimStart('0')
                                            val waUrl = "https://wa.me/92$number"
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open WhatsApp.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1.2f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                                ) {
                                    Icon(imageVector = Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                // SMS INTENT
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${expert.phone}"))
                                            intent.putExtra("sms_body", "Asalaam-o-Alaikum, I found your profile on Jobverse App. Are you available for a project?")
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open messaging.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepSienna)
                                ) {
                                    Icon(imageVector = Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SMS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ExpertItemCard(expert: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarCircle(avatarId = expert.profileImageId, size = 54)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = expert.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = DeepSienna,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "${expert.rating}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepSienna)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = expert.skills ?: "Professional Expert",
                    color = Purple40,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.WorkOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${expert.experience} yrs", fontSize = 12.sp, color = Color.Gray)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = expert.location ?: "Jamshoro", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsHomeScreen(navController: NavController, viewModel: HunermandViewModel) {
    val jobs by viewModel.openJobsList.collectAsState()
    val searchQuery by viewModel.jobSearchQuery.collectAsState()
    val selectedCategory by viewModel.selectedJobCategory.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedJobDetail by remember { mutableStateOf<Job?>(null) }
    val categories = listOf("All", "Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Local Jobs", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        currentUser?.let {
                            AvatarCircle(avatarId = it.profileImageId, size = 32)
                        } ?: Icon(imageVector = Icons.Filled.AccountCircle, contentDescription = null, tint = Purple40)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            // Zaroratmand can post a job instantly. Hunermand can too if they need secondary help!
            currentUser?.let {
                FloatingActionButton(
                    onClick = { navController.navigate("post_job") },
                    containerColor = Purple40,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Post New Job")
                }
            }
        },
        bottomBar = {
            HunermandBottomNavigation(
                currentRoute = "jobs",
                onNavigate = { route ->
                    if (route == "jobs") return@HunermandBottomNavigation
                    if (route == "experts") {
                        viewModel.selectExpertCategory("All")
                        navController.navigate("experts_home")
                    } else if (route == "profile") {
                        navController.navigate("profile")
                    }
                }
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Elegant Welcome Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Real-Time Project Listing",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DeepSienna
                    )
                    Text(
                        text = currentUser?.let { "Reviewing listings as: ${it.role}" } ?: "Guest Mode - Browse Opportunities",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Card(colors = CardDefaults.cardColors(containerColor = Purple80.copy(alpha = 0.2f))) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, tint = Purple40, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Live", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Purple40)
                    }
                }
            }

            // Search text box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateJobSearch(it) },
                placeholder = { Text("Search jobs by task description, budget, or area...") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Purple40) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateJobSearch("") }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple40,
                    unfocusedBorderColor = CardOutline,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Category scrolling chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectJobCategory(cat) },
                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Purple40,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = DeepSienna
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) Color.Transparent else CardOutline,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            // List elements
            if (jobs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPasteOff,
                            contentDescription = "No jobs posted",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No open jobs posted yet.",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = "Switch roles or click '+' to publish a custom job.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(jobs) { job ->
                        JobItemCard(job = job) {
                            selectedJobDetail = job
                        }
                    }
                }
            }
        }

        // Job Details modal
        selectedJobDetail?.let { job ->
            AlertDialog(
                onDismissRequest = { selectedJobDetail = null },
                confirmButton = {
                    TextButton(onClick = { selectedJobDetail = null }) {
                        Text("Close", color = Purple40, fontWeight = FontWeight.Bold)
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Work, contentDescription = null, tint = Purple40, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Job Details", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DeepSienna)
                        }
                        Text(text = "Category: ${job.category}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Purple40)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Divider()

                        Text(text = job.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = DeepSienna))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Location: ${job.location}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Payments, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Estimated Budget: ${job.budget}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.PersonOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Posted by: ${job.postedByUserName}", fontSize = 13.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(text = "Description of Work:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepSienna)
                        Text(text = job.description, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Interested in this job?",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Purple40)
                        )

                        if (currentUser == null) {
                            Card(colors = CardDefaults.cardColors(containerColor = OrangeAccent.copy(alpha = 0.15f))) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = OrangeAccent)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Log in to view phone details and call employers.", fontSize = 12.sp, color = OrangeAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${job.contactPhone}"))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open dialer.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple40)
                                ) {
                                    Icon(imageVector = Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call Client", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val waUrl = "https://wa.me/92${job.contactPhone.trimStart('0')}"
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open WhatsApp.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1.2f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                                ) {
                                    Icon(imageVector = Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun JobItemCard(job: Job, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Purple40.copy(alpha = 0.12f))
                ) {
                    Text(
                        text = job.category,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Purple40,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = job.budget,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = job.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DeepSienna,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = job.description,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = job.location, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                }

                Text(
                    text = "Posted by: ${job.postedByUserName}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobScreen(navController: NavController, viewModel: HunermandViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Plumber") }
    var location by remember { mutableStateOf("Jamshoro") }
    var budget by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(currentUser?.phone ?: "") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
    val locations = listOf("Jamshoro", "Hyderabad", "Karachi", "Matiari", "Hala", "Sakrand", "Nawabshah", "Mirpurkhas", "Sukkur", "Larkana")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publish Job Project", fontWeight = FontWeight.Bold) },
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
                text = "What expert service do you need?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DeepSienna),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Job Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Job / Task Title") },
                placeholder = { Text("e.g. Toilet Flush leakage repair and bathroom styling") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Title, contentDescription = null, tint = Purple40) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dropdown Selected Skill
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = selectedCategory,
                    onValueChange = {},
                    label = { Text("What skill is required?") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Construction, contentDescription = null, tint = Purple40) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dropdown Selected Location
            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = !locationExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = location,
                    onValueChange = {},
                    label = { Text("Location of Work") },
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
                    locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                location = loc
                                locationExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Budget
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it },
                    label = { Text("Budget (Rs.)") },
                    placeholder = { Text("e.g. 1500 / Negotiable") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Payments, contentDescription = null, tint = Purple40) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                // Mobile
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact Phone") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Phone, contentDescription = null, tint = Purple40) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Task explanation descriptions
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Task Instructions / Details") },
                placeholder = { Text("Summarize the issue so local professionals understand perfectly...") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Notes, contentDescription = null, tint = Purple40) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(12.dp)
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

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    if (title.isBlank()) {
                        localError = "Please write a brief job title."
                        return@Button
                    }
                    if (desc.isBlank() || desc.length < 10) {
                        localError = "Please explain the task instructions (min 10 characters)."
                        return@Button
                    }
                    if (phone.isBlank()) {
                        localError = "Please provide your active contact phone."
                        return@Button
                    }
                    localError = null

                    viewModel.performPostJob(
                        title = title.trim(),
                        category = selectedCategory,
                        location = location,
                        budget = budget.ifBlank { "Negotiable" },
                        desc = desc.trim(),
                        phone = phone.trim()
                    ) {
                        Toast.makeText(context, "Job Published Successfully!", Toast.LENGTH_LONG).show()
                        navController.navigateUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish to Marketplace", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(imageVector = Icons.Filled.Publish, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: HunermandViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val myPostedOriginalJobs by viewModel.myPostedJobs.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var changeAvatarDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Smart Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Row { Icon(Icons.Filled.Edit, null); Spacer(Modifier.width(8.dp)); Text("Edit Details") } },
                            onClick = {
                                showMenu = false
                                navController.navigate("edit_profile")
                            }
                        )
                        DropdownMenuItem(
                            text = { Row { Icon(Icons.Filled.Logout, null, tint = Color.Red); Spacer(Modifier.width(8.dp)); Text("Sign Out", color = Color.Red) } },
                            onClick = {
                                showMenu = false
                                viewModel.performSignOut {
                                    navController.navigate("landing") {
                                        popUpTo("landing") { inclusive = true }
                                    }
                                }
                            }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Row { Icon(Icons.Filled.DeleteForever, null, tint = Color.Red); Spacer(Modifier.width(8.dp)); Text("Delete Account", color = Color.Red) } },
                            onClick = {
                                showMenu = false
                                viewModel.performDeleteAccount {
                                    navController.navigate("landing") {
                                        popUpTo("landing") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            HunermandBottomNavigation(
                currentRoute = "profile",
                onNavigate = { route ->
                    if (route == "profile") return@HunermandBottomNavigation
                    if (route == "experts") {
                        viewModel.selectExpertCategory("All")
                        navController.navigate("experts_home")
                    } else if (route == "jobs") {
                        viewModel.selectJobCategory("All")
                        navController.navigate("jobs_home")
                    }
                }
            )
        },
        containerColor = LightSlate
    ) { innerPadding ->
        currentUser?.let { user ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Interactive profile avatar trigger
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clickable { changeAvatarDialog = true },
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            AvatarCircle(avatarId = user.profileImageId, size = 90)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Purple40)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoCamera,
                                    contentDescription = "Change avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = user.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = DeepSienna
                        )

                        Text(
                            text = "CNIC: ${user.cnic}",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (user.role == "Hunermand") Purple40.copy(alpha = 0.12f) else OrangeAccent.copy(alpha = 0.12f)
                            )
                        ) {
                            Text(
                                text = user.role.uppercase(),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                color = if (user.role == "Hunermand") Purple40 else OrangeAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Divider()

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Filled.LocalPhone, contentDescription = null, tint = Purple40, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Phone Number", fontSize = 11.sp, color = Color.Gray)
                                Text(text = user.phone, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            if (user.role == "Hunermand") {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Filled.Stars, contentDescription = null, tint = StarGold, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Worker Rating", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "${user.rating} / 5.0", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // If Hunermand, show Specialty service highlights
                if (user.role == "Hunermand") {
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Expert Service Highlights",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DeepSienna
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Specialty Service", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = user.skills ?: "Expert", fontWeight = FontWeight.Bold, color = Purple40)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Experience", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "${user.experience} Years", fontWeight = FontWeight.Bold, color = DeepSienna)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Serving Region", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = user.location ?: "Jamshoro", fontWeight = FontWeight.Bold, color = DeepSienna)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(text = "Expert Professional Bio", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = user.bio ?: "Certified expert available for instant local service requests.",
                                fontSize = 13.sp,
                                color = Color.DarkGray,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Certifications & Training Info", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = user.certifications ?: "Verified practitioner on Hunermand",
                                fontSize = 13.sp,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // User's own posted jobs with delete option!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardOutline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "My Posted Job Requests (${myPostedOriginalJobs.size})",
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSienna,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (myPostedOriginalJobs.isEmpty()) {
                            Text(
                                text = "You haven't published any home assistance jobs yet.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        } else {
                            myPostedOriginalJobs.forEach { job ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(LightSlate, RoundedCornerShape(10.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = job.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = DeepSienna,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(text = "Category: ${job.category} | ${job.budget}", fontSize = 11.sp, color = Purple40, fontWeight = FontWeight.Bold)
                                        Text(text = job.location, fontSize = 10.sp, color = Color.Gray)
                                    }

                                    // DELETE Button
                                    IconButton(onClick = { viewModel.performDeleteJob(job.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete Job",
                                            tint = Color.Red,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("User Profile Loading...", fontWeight = FontWeight.Bold)
        }

        // Beautiful Avatar selector popup
        if (changeAvatarDialog) {
            AlertDialog(
                onDismissRequest = { changeAvatarDialog = false },
                title = { Text("Choose Profile Avatar", fontWeight = FontWeight.Bold, color = DeepSienna) },
                confirmButton = {
                    TextButton(onClick = { changeAvatarDialog = false }) {
                        Text("Save", color = Purple40, fontWeight = FontWeight.ExtraBold)
                    }
                },
                text = {
                    Column {
                        Text("Select a color palette representing you on the marketplace:", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (0..5).forEach { id ->
                                Box(
                                    modifier = Modifier
                                        .size(45.dp)
                                        .clip(CircleShape)
                                        .background(AVATAR_COLORS[id])
                                        .clickable {
                                            viewModel.updateAvatar(id)
                                        }
                                        .border(
                                            width = if (currentUser?.profileImageId == id) 3.dp else 0.dp,
                                            color = if (currentUser?.profileImageId == id) Pink80 else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = AVATAR_LABELS[id],
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: HunermandViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val context = LocalContext.current

    currentUser?.let { user ->
        var name by remember { mutableStateOf(user.name) }
        var phone by remember { mutableStateOf(user.phone) }
        var skills by remember { mutableStateOf(user.skills ?: "Plumber") }
        var experience by remember { mutableStateOf(user.experience?.toString() ?: "1") }
        var location by remember { mutableStateOf(user.location ?: "Jamshoro") }
        var bio by remember { mutableStateOf(user.bio ?: "") }
        var certifications by remember { mutableStateOf(user.certifications ?: "") }

        var skillsExpanded by remember { mutableStateOf(false) }
        var locationExpanded by remember { mutableStateOf(false) }

        val skillsList = listOf("Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
        val locationsList = listOf("Jamshoro", "Hyderabad", "Karachi", "Matiari", "Hala", "Sakrand", "Nawabshah", "Mirpurkhas", "Sukkur", "Larkana")

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Update Profile Info", fontWeight = FontWeight.Bold) },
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
                AvatarCircle(avatarId = user.profileImageId, size = 64)

                Spacer(modifier = Modifier.height(20.dp))

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Purple40) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Mobile
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    leadingIcon = { Icon(imageVector = Icons.Filled.Phone, contentDescription = null, tint = Purple40) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (user.role == "Hunermand") {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Dropdown Selected Skill
                    ExposedDropdownMenuBox(
                        expanded = skillsExpanded,
                        onExpandedChange = { skillsExpanded = !skillsExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = skills,
                            onValueChange = {},
                            label = { Text("Specialty Service Skill") },
                            leadingIcon = { Icon(imageVector = Icons.Filled.Construction, contentDescription = null, tint = Purple40) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = skillsExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = skillsExpanded,
                            onDismissRequest = { skillsExpanded = false }
                        ) {
                            skillsList.forEach { skill ->
                                DropdownMenuItem(
                                    text = { Text(skill) },
                                    onClick = {
                                        skills = skill
                                        skillsExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Experience
                    OutlinedTextField(
                        value = experience,
                        onValueChange = { experience = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Years of Experience") },
                        leadingIcon = { Icon(imageVector = Icons.Filled.WorkspacePremium, contentDescription = null, tint = Purple40) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dropdown Selected Location
                    ExposedDropdownMenuBox(
                        expanded = locationExpanded,
                        onExpandedChange = { locationExpanded = !locationExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = location,
                            onValueChange = {},
                            label = { Text("Serving City / District") },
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
                            locationsList.forEach { loc ->
                                DropdownMenuItem(
                                    text = { Text(loc) },
                                    onClick = {
                                        location = loc
                                        locationExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bio
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Specialist Description / Bio") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Certifications
                    OutlinedTextField(
                        value = certifications,
                        onValueChange = { certifications = it },
                        label = { Text("Certifications Reference") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank()) {
                            Toast.makeText(context, "Please fill required details.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.updateProfile(
                            name = name,
                            phone = phone,
                            skills = if (user.role == "Hunermand") skills else null,
                            experience = if (user.role == "Hunermand") experience else null,
                            location = if (user.role == "Hunermand") location else null,
                            bio = if (user.role == "Hunermand") bio else null,
                            certifications = if (user.role == "Hunermand") certifications else null,
                            profileImageId = user.profileImageId
                        ) {
                            Toast.makeText(context, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show()
                            navController.navigateUp()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Modifications", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun HunermandBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentRoute == "experts",
            onClick = { onNavigate("experts") },
            icon = { Icon(imageVector = Icons.Filled.People, contentDescription = "Experts Navigation Icon") },
            label = { Text("Experts", fontWeight = FontWeight.SemiBold) }
        )

        NavigationBarItem(
            selected = currentRoute == "jobs",
            onClick = { onNavigate("jobs") },
            icon = { Icon(imageVector = Icons.Filled.Work, contentDescription = "Jobs Navigation Icon") },
            label = { Text("Jobs", fontWeight = FontWeight.SemiBold) }
        )

        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { onNavigate("profile") },
            icon = { Icon(imageVector = Icons.Filled.Person, contentDescription = "Profile Navigation Icon") },
            label = { Text("Profile", fontWeight = FontWeight.SemiBold) }
        )
    }
}
