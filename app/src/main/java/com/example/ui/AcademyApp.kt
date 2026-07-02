package com.example.ui

import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyApp(
    viewModel: AcademyViewModel
) {
    var currentScreen by remember { mutableStateOf("home") }
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val notificationMsg by viewModel.notification.collectAsState()
    val notices by viewModel.notices.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val importantNoticesCount = notices.count { it.isImportant }

    // Trigger Snackbar whenever notificationMsg updates
    LaunchedEffect(notificationMsg) {
        notificationMsg?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearNotification()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (currentScreen != "admin") {
                    CenterAlignedTopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = "Mane Academy Logo",
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = "Mane Academy",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { currentScreen = "contact" },
                                modifier = Modifier.testTag("top_bar_contact_btn")
                            ) {
                                Icon(
                                    Icons.Default.SupportAgent,
                                    contentDescription = "Contact Desk",
                                    tint = if (currentScreen == "contact") MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        },
                        actions = {
                            // Dark Mode Toggle
                            IconButton(
                                onClick = { viewModel.toggleDarkTheme() },
                                modifier = Modifier.testTag("theme_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme"
                                )
                            }

                            // Notification Alert Icon with badge
                            Box(modifier = Modifier.padding(end = 4.dp)) {
                                IconButton(onClick = { currentScreen = "home" }) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Announcements")
                                }
                                if (importantNoticesCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 4.dp, end = 4.dp)
                                    ) {
                                        Text(
                                            importantNoticesCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            bottomBar = {
                if (currentScreen != "admin") {
                    NavigationBar(
                        tonalElevation = 8.dp,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == "home",
                            onClick = { currentScreen = "home" },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_home")
                        )

                        NavigationBarItem(
                            selected = currentScreen == "courses",
                            onClick = { currentScreen = "courses" },
                            icon = { Icon(Icons.Default.MenuBook, contentDescription = "Courses") },
                            label = { Text("Courses", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_courses")
                        )

                        NavigationBarItem(
                            selected = currentScreen == "pdfs",
                            onClick = { currentScreen = "pdfs" },
                            icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Library") },
                            label = { Text("PDF Library", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_pdfs")
                        )

                        NavigationBarItem(
                            selected = currentScreen == "articles",
                            onClick = { currentScreen = "articles" },
                            icon = { Icon(Icons.Default.Article, contentDescription = "Articles") },
                            label = { Text("Articles", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_articles")
                        )

                        NavigationBarItem(
                            selected = currentScreen == "portal" || currentScreen == "contact",
                            onClick = { currentScreen = "portal" },
                            icon = { Icon(Icons.Default.School, contentDescription = "Student Portal") },
                            label = { Text("Portal", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_portal")
                        )
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "main_screen_switch"
            ) { screen ->
                val padModifier = Modifier.padding(innerPadding)
                when (screen) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToCourses = { currentScreen = "courses" },
                        onNavigateToContact = { currentScreen = "contact" },
                        modifier = padModifier
                    )
                    "courses" -> CoursesScreen(
                        viewModel = viewModel,
                        modifier = padModifier
                    )
                    "pdfs" -> PDFLibraryScreen(
                        viewModel = viewModel,
                        modifier = padModifier
                    )
                    "articles" -> ArticlesScreen(
                        viewModel = viewModel,
                        modifier = padModifier
                    )
                    "portal" -> ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToAdmin = { currentScreen = "admin" },
                        modifier = padModifier
                    )
                    "contact" -> ContactScreen(
                        viewModel = viewModel,
                        modifier = padModifier
                    )
                    "admin" -> AdminDashboardScreen(
                        viewModel = viewModel,
                        onBackClick = { currentScreen = "portal" }
                    )
                }
            }
        }
    }
}
