package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

// --- Theme Colors ---
val PrimaryBlue = Color(0xFF1E3A8A)
val SecondaryBlue = Color(0xFF3B82F6)
val BackgroundGray = Color(0xFFF8FAFC)
val CardBorderGray = Color(0xFFE2E8F0)
val AccentGold = Color(0xFFD97706)
val PresentGreen = Color(0xFF10B981)
val AbsentRed = Color(0xFFEF4444)

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object Main : Screen()
}

@Composable
fun SchoolAppContent(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

    LaunchedEffect(currentUser) {
        currentScreen = if (currentUser != null) {
            Screen.Main
        } else {
            Screen.Login
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                is Screen.Login -> LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { currentScreen = Screen.Register }
                )
                is Screen.Register -> RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { currentScreen = Screen.Login }
                )
                is Screen.Main -> MainDashboardScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}

// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(
    viewModel: SchoolViewModel,
    onNavigateToRegister: () -> Unit
) {
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // School Emblem / Mascot Representation
            SchoolHeaderWidget()

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Student / Staff Portal",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = userId,
                        onValueChange = { userId = it },
                        label = { Text("User ID") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User Icon", tint = PrimaryBlue) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryBlue,
                            focusedLabelColor = SecondaryBlue
                        )
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock Icon", tint = PrimaryBlue) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Password",
                                    tint = PrimaryBlue
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryBlue,
                            focusedLabelColor = SecondaryBlue
                        )
                    )

                    if (loginError != null) {
                        Text(
                            text = loginError ?: "",
                            color = AbsentRed,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.login(userId, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Sign In", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                    ) {
                        Text("Create New Account", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Quick Testing Credentials Panel
            QuickCredentialsHelper(
                onFill = { u, p ->
                    userId = u
                    password = p
                }
            )
        }
    }
}

// --- REGISTER SCREEN ---
@Composable
fun RegisterScreen(
    viewModel: SchoolViewModel,
    onNavigateToLogin: () -> Unit
) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("student") } // "teacher", "student", "parent"
    var classOrDesignation by remember { mutableStateOf("") }
    var childStudentId by remember { mutableStateOf("") }
    
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val registrationSuccess by viewModel.registrationSuccess.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SchoolHeaderWidget()
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Register Portal Account",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Role Selector
                        Text("I am a:", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 14.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("student", "parent", "teacher").forEach { role ->
                                val isSelected = selectedRole == role
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedRole = role },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = role.replaceFirstChar { it.uppercase() },
                                            color = if (isSelected) Color.White else Color.DarkGray,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedTextField(
                            value = userId,
                            onValueChange = { userId = it.replace(" ", "") },
                            label = { Text("Desired User ID (No Spaces)") },
                            leadingIcon = { Icon(Icons.Default.Fingerprint, contentDescription = null, tint = PrimaryBlue) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (selectedRole == "teacher") {
                            OutlinedTextField(
                                value = classOrDesignation,
                                onValueChange = { classOrDesignation = it },
                                label = { Text("Designation (e.g., Science Head)") },
                                leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = PrimaryBlue) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (selectedRole == "student") {
                            OutlinedTextField(
                                value = classOrDesignation,
                                onValueChange = { classOrDesignation = it },
                                label = { Text("Class (e.g., Class 10)") },
                                leadingIcon = { Icon(Icons.Default.Class, contentDescription = null, tint = PrimaryBlue) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (selectedRole == "parent") {
                            OutlinedTextField(
                                value = childStudentId,
                                onValueChange = { childStudentId = it },
                                label = { Text("Child's Student ID (e.g., student1)") },
                                leadingIcon = { Icon(Icons.Default.ChildCare, contentDescription = null, tint = PrimaryBlue) },
                                singleLine = true,
                                placeholder = { Text("Connect to student account") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (loginError != null) {
                            Text(
                                text = loginError ?: "",
                                color = AbsentRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                viewModel.register(
                                    userId = userId,
                                    passwordText = password,
                                    name = name,
                                    role = selectedRole,
                                    classOrDesignation = classOrDesignation,
                                    childId = childStudentId
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Sign Up & Login", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = onNavigateToLogin,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Have an account? Sign In", color = SecondaryBlue, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// --- MAIN DASHBOARD SCREEN ---
@Composable
fun MainDashboardScreen(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val attendanceList by viewModel.attendance.collectAsStateWithLifecycle()
    val resultsList by viewModel.results.collectAsStateWithLifecycle()
    val eventsList by viewModel.events.collectAsStateWithLifecycle()
    val videosList by viewModel.videos.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()

    val currentRole = currentUser?.role ?: "student"
    val userName = currentUser?.name ?: "School Member"

    Scaffold(
        topBar = {
            SchoolTopAppBar(
                role = currentRole,
                userName = userName,
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val items = listOf(
                    Triple(0, "Notices", Icons.Default.Announcement),
                    Triple(1, "Attendance", Icons.Default.CheckCircle),
                    Triple(2, "Results", Icons.Default.AssignmentTurnedIn),
                    Triple(3, "Calendar", Icons.Default.CalendarToday),
                    Triple(4, "Videos", Icons.Default.PlayCircle)
                )

                items.forEach { (index, title, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        icon = { Icon(icon, contentDescription = title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryBlue,
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = PrimaryBlue,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFFEFF6FF)
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundGray)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "TabContent"
            ) { tab ->
                when (tab) {
                    0 -> NoticesTab(viewModel, notices, currentRole, userName)
                    1 -> AttendanceTab(viewModel, attendanceList, students, currentRole, currentUser)
                    2 -> ResultsTab(viewModel, resultsList, students, currentRole, currentUser)
                    3 -> CalendarTab(viewModel, eventsList, currentRole)
                    4 -> VideosTab(viewModel, videosList, currentRole, userName)
                }
            }
        }
    }
}

// --- GENERAL APP BAR ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolTopAppBar(role: String, userName: String, onLogout: () -> Unit) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "Shree Ganesh School",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = when (role) {
                        "teacher" -> "Teacher: $userName"
                        "parent" -> "Parent: $userName"
                        else -> "Student: $userName"
                    },
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }
        },
        actions = {
            IconButton(onClick = onLogout, modifier = Modifier.testTag("logout_button")) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
    )
}

// --- 1. NOTICES TAB ---
@Composable
fun NoticesTab(
    viewModel: SchoolViewModel,
    notices: List<Notice>,
    role: String,
    userName: String
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "School Notice Board",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )

                if (role == "teacher") {
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("upload_notice_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Notice", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (notices.isEmpty()) {
                EmptyStateWidget(
                    icon = Icons.Default.Announcement,
                    message = "No notices uploaded yet",
                    detail = "Check back later for school notices."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notices) { notice ->
                        NoticeCard(notice = notice, deletable = role == "teacher") {
                            viewModel.deleteNotice(notice)
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Publish New Notice",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Notice Title") },
                            modifier = Modifier.fillMaxWidth().testTag("notice_title_input")
                        )

                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text("Details & Announcement text") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("notice_desc_input"),
                            maxLines = 5
                        )

                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showAddDialog = false }) {
                                Text("Cancel", color = Color.DarkGray)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (title.isNotBlank() && desc.isNotBlank()) {
                                        viewModel.addNotice(title, desc, userName)
                                        title = ""
                                        desc = ""
                                        showAddDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.testTag("notice_submit_btn")
                            ) {
                                Text("Post Notice")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoticeCard(notice: Notice, deletable: Boolean, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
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
                            .size(36.dp)
                            .background(Color(0xFFFEF3C7), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(0.8f) // save space for action buttons
                    )
                }

                if (deletable) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete notice", tint = AbsentRed)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = notice.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = Color(0xFFF1F5F9))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By: ${notice.authorName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = notice.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

// --- 2. ATTENDANCE TAB ---
@Composable
fun AttendanceTab(
    viewModel: SchoolViewModel,
    attendanceList: List<Attendance>,
    students: List<User>,
    role: String,
    currentUser: User?
) {
    var showRecordDialog by remember { mutableStateOf(false) }
    var selectedStudentId by remember { mutableStateOf("") }
    var selectedStudentName by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("") }
    var isPresent by remember { mutableStateOf(true) }

    // Seed/Set default select options
    LaunchedEffect(students) {
        if (students.isNotEmpty()) {
            selectedStudentId = students[0].userId
            selectedStudentName = students[0].name
        }
        val defDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        selectedDate = defDate
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Attendance Board",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            if (role == "teacher") {
                Button(
                    onClick = { showRecordDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("record_attendance_btn")
                ) {
                    Icon(Icons.Default.AddTask, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Mark Attendance")
                }
            } else {
                // Quick self-check-in button for Student/Teacher themselves to record dynamic attendance for today!
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val todayPresent = attendanceList.any { it.userId == currentUser?.userId && it.date == todayStr }
                
                Button(
                    onClick = {
                        currentUser?.let { user ->
                            viewModel.addAttendance(
                                userId = user.userId,
                                userName = user.name,
                                role = user.role,
                                date = todayStr,
                                isPresent = true
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (todayPresent) PresentGreen else AccentGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !todayPresent
                ) {
                    Icon(
                        imageVector = if (todayPresent) Icons.Default.CheckCircle else Icons.Default.Hail,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (todayPresent) "Checked-In Today" else "Self-Check In")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Profile brief
        if (role == "student" || role == "parent") {
            val targetUserId = if (role == "student") currentUser?.userId else currentUser?.extraInfo ?: ""
            val targetUserName = if (role == "student") currentUser?.name else "Your Child"
            
            val userAttendance = attendanceList.filter { it.userId == targetUserId }
            val presentsCount = userAttendance.count { it.isPresent }
            val absentsCount = userAttendance.count { !it.isPresent }
            val ratio = if (userAttendance.isNotEmpty()) (presentsCount.toFloat() / userAttendance.size * 100).toInt() else 100

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { ratio / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = PresentGreen,
                            trackColor = Color(0xFFF1F5F9),
                            strokeWidth = 6.dp
                        )
                        Text(
                            text = "$ratio%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Attendance Summary ($targetUserName)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text("Presents: $presentsCount", color = PresentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Absents: $absentsCount", color = AbsentRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Attendance List
        Text(
            text = if (role == "teacher") "All Dynamic Attendance Logs" else "My Personal Logs",
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        val filteredAttendance = if (role == "teacher") {
            attendanceList
        } else {
            val personalId = if (role == "student") currentUser?.userId else currentUser?.extraInfo ?: ""
            attendanceList.filter { it.userId == personalId }
        }

        if (filteredAttendance.isEmpty()) {
            EmptyStateWidget(
                icon = Icons.Default.CheckCircle,
                message = "No attendance logs found",
                detail = "Teacher or you have not completed check-ins yet."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredAttendance) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(log.userName, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text("${log.role.replaceFirstChar { it.uppercase() }} ID: ${log.userId}", color = Color.Gray, fontSize = 12.sp)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(log.date, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (log.isPresent) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (log.isPresent) "PRESENT" else "ABSENT",
                                        color = if (log.isPresent) PresentGreen else AbsentRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRecordDialog) {
        Dialog(onDismissRequest = { showRecordDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.padding(16.dp)
            ) {
                var menuExpanded by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Record Attendance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    // Student Dropdown Selection
                    Text("Select Student:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                        ) {
                            Text(selectedStudentName.ifEmpty { "Select a student" })
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            students.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (${s.userId})") },
                                    onClick = {
                                        selectedStudentId = s.userId
                                        selectedStudentName = s.name
                                        menuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = selectedDate,
                        onValueChange = { selectedDate = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth().testTag("attendance_date_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Status:", fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = isPresent,
                                onClick = { isPresent = true },
                                colors = RadioButtonDefaults.colors(selectedColor = PresentGreen)
                            )
                            Text("Present", modifier = Modifier.padding(end = 12.dp))

                            RadioButton(
                                selected = !isPresent,
                                onClick = { isPresent = false },
                                colors = RadioButtonDefaults.colors(selectedColor = AbsentRed)
                            )
                            Text("Absent")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showRecordDialog = false }) {
                            Text("Cancel", color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (selectedStudentId.isNotBlank() && selectedDate.isNotBlank()) {
                                    viewModel.addAttendance(
                                        userId = selectedStudentId,
                                        userName = selectedStudentName,
                                        role = "student",
                                        date = selectedDate,
                                        isPresent = isPresent
                                    )
                                    showRecordDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.testTag("attendance_submit_btn")
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

// --- 3. RESULTS TAB ---
@Composable
fun ResultsTab(
    viewModel: SchoolViewModel,
    resultsList: List<SchoolResult>,
    students: List<User>,
    role: String,
    currentUser: User?
) {
    var showUploadResultDialog by remember { mutableStateOf(false) }
    var selectedStudentId by remember { mutableStateOf("") }
    var selectedStudentName by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var marksObtained by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("100") }
    var grade by remember { mutableStateOf("A") }
    var remarks by remember { mutableStateOf("") }
    var examTerm by remember { mutableStateOf("First Term Exam") }

    LaunchedEffect(students) {
        if (students.isNotEmpty()) {
            selectedStudentId = students[0].userId
            selectedStudentName = students[0].name
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Academic Results",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            if (role == "teacher") {
                Button(
                    onClick = { showUploadResultDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("upload_result_btn")
                ) {
                    Icon(Icons.Default.Publish, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Result")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val filteredResults = if (role == "teacher") {
            resultsList
        } else {
            val studentSearchId = if (role == "student") currentUser?.userId else currentUser?.extraInfo ?: ""
            resultsList.filter { it.studentId == studentSearchId }
        }

        if (filteredResults.isEmpty()) {
            EmptyStateWidget(
                icon = Icons.Default.AssignmentTurnedIn,
                message = "No result grades uploaded",
                detail = "Wait for exams compilation and teacher uploads."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredResults) { res ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(res.studentName, fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 16.sp)
                                    Text("Student ID: ${res.studentId} | Term: ${res.examTerm}", color = Color.Gray, fontSize = 12.sp)
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = res.grade,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Subject: ${res.subject}", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                    Text("Marks: ${res.marksObtained} / ${res.maxMarks}", color = Color.Gray, fontSize = 14.sp)
                                }

                                if (role == "teacher") {
                                    IconButton(onClick = { viewModel.deleteResult(res) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete result", tint = AbsentRed)
                                    }
                                }
                            }

                            if (res.remarks.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEFF6FF), RoundedCornerShape(4.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Comment, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Remarks: ${res.remarks}",
                                        fontSize = 12.sp,
                                        color = PrimaryBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUploadResultDialog) {
        Dialog(onDismissRequest = { showUploadResultDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.padding(16.dp)
            ) {
                var menuExpanded by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Upload Exam Result",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    // Student Dropdown
                    Text("Select Student:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Box {
                        OutlinedButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                        ) {
                            Text(selectedStudentName.ifEmpty { "Select student" })
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            students.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (${s.userId})") },
                                    onClick = {
                                        selectedStudentId = s.userId
                                        selectedStudentName = s.name
                                        menuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject (e.g., Science)") },
                        modifier = Modifier.fillMaxWidth().testTag("result_subject_input")
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = marksObtained,
                            onValueChange = { marksObtained = it },
                            label = { Text("Score Obtained") },
                            modifier = Modifier.weight(1f).testTag("result_marks_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = maxMarks,
                            onValueChange = { maxMarks = it },
                            label = { Text("Max Score") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grade,
                            onValueChange = { grade = it },
                            label = { Text("Grade (e.g. A+)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = examTerm,
                            onValueChange = { examTerm = it },
                            label = { Text("Term (e.g. Final exam)") },
                            modifier = Modifier.weight(1.5f)
                        )
                    }

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Teacher remarks / Feedback") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showUploadResultDialog = false }) {
                            Text("Cancel", color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val marksVal = marksObtained.toDoubleOrNull() ?: 0.0
                                val maxVal = maxMarks.toDoubleOrNull() ?: 100.0
                                if (selectedStudentId.isNotBlank() && subject.isNotBlank()) {
                                    viewModel.addResult(
                                        studentId = selectedStudentId,
                                        studentName = selectedStudentName,
                                        subject = subject,
                                        marks = marksVal,
                                        maxMarks = maxVal,
                                        grade = grade,
                                        remarks = remarks,
                                        examTerm = examTerm
                                    )
                                    subject = ""
                                    marksObtained = ""
                                    remarks = ""
                                    showUploadResultDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.testTag("result_submit_btn")
                        ) {
                            Text("Submit Result")
                        }
                    }
                }
            }
        }
    }
}

// --- 4. CALENDAR TAB ---
@Composable
fun CalendarTab(
    viewModel: SchoolViewModel,
    events: List<SchoolEvent>,
    role: String
) {
    var showAddEventDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Holiday") } // "Holiday", "Exam", "Sports", "Meeting", "Other"

    LaunchedEffect(Unit) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        date = todayStr
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "School Calendar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            if (role == "teacher") {
                Button(
                    onClick = { showAddEventDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_event_btn")
                ) {
                    Icon(Icons.Default.Event, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Event")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (events.isEmpty()) {
            EmptyStateWidget(
                icon = Icons.Default.CalendarToday,
                message = "The School Calendar is empty",
                detail = "Check back later for holidays and school academic planners."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(events) { event ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            // Date circle
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(
                                        color = when (event.type) {
                                            "Holiday" -> Color(0xFFFFEBEE)
                                            "Exam" -> Color(0xFFEFF6FF)
                                            "Sports" -> Color(0xFFE8F5E9)
                                            "Meeting" -> Color(0xFFFFF8E1)
                                            else -> Color(0xFFF1F5F9)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val split = event.date.split("-")
                                val dayStr = split.lastOrNull() ?: ""
                                val monthStr = if (split.size >= 2) {
                                    val mIdx = split[1].toIntOrNull() ?: 1
                                    listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC").getOrNull(mIdx - 1) ?: "DATE"
                                } else "SCH"
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(monthStr, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(dayStr, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = when (event.type) {
                                                "Holiday" -> AbsentRed
                                                "Exam" -> SecondaryBlue
                                                "Sports" -> PresentGreen
                                                "Meeting" -> AccentGold
                                                else -> Color.DarkGray
                                            }
                                        ),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            event.type.uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    if (role == "teacher") {
                                        IconButton(
                                            onClick = { viewModel.deleteEvent(event) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = AbsentRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Text(
                                    event.title,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue,
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Text(
                                    event.description,
                                    fontSize = 13.sp,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEventDialog) {
        Dialog(onDismissRequest = { showAddEventDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Schedule New Event",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Name / Holiday name") },
                        modifier = Modifier.fillMaxWidth().testTag("event_title_input")
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Short description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth().testTag("event_date_input")
                    )

                    Text("Event Category:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Holiday", "Exam", "Sports", "Meeting").forEach { cat ->
                            val isSel = eventType == cat
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { eventType = cat },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) PrimaryBlue else Color(0xFFF1F5F9)
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        cat,
                                        fontSize = 11.sp,
                                        color = if (isSel) Color.White else Color.DarkGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showAddEventDialog = false }) {
                            Text("Cancel", color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (title.isNotBlank() && date.isNotBlank()) {
                                    viewModel.addEvent(title, desc, date, eventType)
                                    title = ""
                                    desc = ""
                                    showAddEventDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.testTag("event_submit_btn")
                        ) {
                            Text("Add Event")
                        }
                    }
                }
            }
        }
    }
}

// --- 5. VIDEOS TAB ---
@Composable
fun VideosTab(
    viewModel: SchoolViewModel,
    videos: List<SchoolVideo>,
    role: String,
    userName: String
) {
    var showAddVideoDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    // Video Player Simulation State
    var activePlayerVideo by remember { mutableStateOf<SchoolVideo?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Video Lessons & Events",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            if (role == "teacher") {
                Button(
                    onClick = { showAddVideoDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_video_btn")
                ) {
                    Icon(Icons.Default.VideoCall, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Video")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Simulated Immersive Video Player
        AnimatedVisibility(
            visible = activePlayerVideo != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            activePlayerVideo?.let { v ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column {
                        // Player Screen mockup
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF2D3748), Color(0xFF1A202C))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { /* Play/Pause simulation */ },
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(44.dp))
                            }

                            // Close Button
                            IconButton(
                                onClick = { activePlayerVideo = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Player", tint = Color.White)
                            }

                            // Control progress bar mock
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("0:42 / 12:15", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                LinearProgressIndicator(
                                    progress = { 0.08f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp),
                                    color = SecondaryBlue,
                                    trackColor = Color.White.copy(alpha = 0.3f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Video Description info under player
                        Column(
                            modifier = Modifier
                                .background(Color.White)
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = v.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Uploaded by ${v.uploaderName} • ${v.date}",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = v.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Source: ${v.videoUrl}",
                                fontSize = 10.sp,
                                color = SecondaryBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (videos.isEmpty()) {
            EmptyStateWidget(
                icon = Icons.Default.PlayCircle,
                message = "No learning videos available",
                detail = "School and Teachers will upload revision guides shortly."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(videos) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activePlayerVideo = item },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderGray)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp, 60.dp)
                                    .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    item.description,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("By: ${item.uploaderName}", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                    Text(item.date, fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            if (role == "teacher") {
                                IconButton(onClick = { viewModel.deleteVideo(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AbsentRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddVideoDialog) {
        Dialog(onDismissRequest = { showAddVideoDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Upload Video Lesson",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Lesson / Lecture Title") },
                        modifier = Modifier.fillMaxWidth().testTag("video_title_input")
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Brief description of topics") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Video URL / YouTube Link") },
                        modifier = Modifier.fillMaxWidth().testTag("video_url_input"),
                        placeholder = { Text("https://www.youtube.com/...") }
                    )

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showAddVideoDialog = false }) {
                            Text("Cancel", color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (title.isNotBlank() && url.isNotBlank()) {
                                    viewModel.uploadVideo(title, desc, url, userName)
                                    title = ""
                                    desc = ""
                                    url = ""
                                    showAddVideoDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.testTag("video_submit_btn")
                        ) {
                            Text("Publish Lesson")
                        }
                    }
                }
            }
        }
    }
}

// --- SHARED REUSABLE COMPOSABLES ---

@Composable
fun SchoolHeaderWidget() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        // Decorative Gold Badge Icon representing School
        Box(
            modifier = Modifier
                .size(66.dp)
                .background(
                    brush = Brush.linearGradient(
                        listOf(PrimaryBlue, Color(0xFF1E40AF))
                    ),
                    shape = CircleShape
                )
                .border(2.dp, AccentGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = "School Logo",
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "SHREE GANESH ENGLISH BOARDING SCHOOL",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryBlue,
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp
        )

        Text(
            text = "Dakneshwori 3, Saptari, Nepal",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = AccentGold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun QuickCredentialsHelper(onFill: (String, String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDBEAFE))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Demo Testing Credentials (Tap to fill):",
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    Triple("Teacher", "teacher1", "Teacher Key"),
                    Triple("Student", "student1", "Student Key"),
                    Triple("Parent", "parent1", "Parent Key")
                ).forEach { (label, ID, content) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onFill(ID, "pass123") },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDBEAFE))
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            Text("ID: $ID", fontSize = 9.sp, color = Color.DarkGray)
                            Text("PW: pass123", fontSize = 8.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateWidget(icon: ImageVector, message: String, detail: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = message, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text(text = detail, fontSize = 12.sp, color = Color.LightGray, textAlign = TextAlign.Center)
    }
}
