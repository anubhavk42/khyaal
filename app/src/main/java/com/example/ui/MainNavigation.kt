package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MainNavigation(
    viewModel: KhyaalViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsStateWithLifecycle()
    val isFamilySetupCompleted by viewModel.isFamilySetupCompleted.collectAsStateWithLifecycle()

    val startDestination = when {
        !isOnboardingCompleted -> "onboarding"
        !isFamilySetupCompleted -> "family_setup"
        else -> "main"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("onboarding") {
            OnboardingScreen(
                viewModel = viewModel,
                onFinishOnboarding = {
                    navController.navigate("family_setup") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("family_setup") {
            FamilySetupScreen(
                viewModel = viewModel,
                onFinishSetup = {
                    navController.navigate("main") {
                        popUpTo("family_setup") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainScaffold(
                viewModel = viewModel,
                rootNavController = navController
            )
        }

        composable("med_checklist") {
            MedicationChecklistScreen(
                viewModel = viewModel,
                onNavigateBackToHome = {
                    navController.navigate("main") {
                        popUpTo("med_checklist") { inclusive = true }
                    }
                }
            )
        }

        composable("add_prescription") {
            AddPrescriptionScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToReview = { navController.navigate("prescription_review") },
                onNavigateToManual = { navController.navigate("prescription_review") }
            )
        }

        composable("prescription_review") {
            PrescriptionReviewScreen(
                viewModel = viewModel,
                onSaveSuccess = {
                    navController.navigate("main") {
                        popUpTo("add_prescription") { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    viewModel: KhyaalViewModel,
    rootNavController: NavHostController
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .testTag("main_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Home Dashboard
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 12.sp) },
                    modifier = Modifier.testTag("nav_tab_home")
                )

                // Tab 1: Timeline
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.History, contentDescription = "Timeline") },
                    label = { Text("Timeline", fontSize = 12.sp) },
                    modifier = Modifier.testTag("nav_tab_timeline")
                )

                // Tab 2: Doctors
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.LocalHospital, contentDescription = "Doctors") },
                    label = { Text("Doctors", fontSize = 12.sp) },
                    modifier = Modifier.testTag("nav_tab_doctors")
                )

                // Tab 3: Emergency Card
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.ContactEmergency, contentDescription = "Emergency") },
                    label = { Text("Emergency", fontSize = 12.sp) },
                    modifier = Modifier.testTag("nav_tab_emergency")
                )

                // Tab 4: Weekly Digest / Settings
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Assessment, contentDescription = "Digest") },
                    label = { Text("Digest", fontSize = 12.sp) },
                    modifier = Modifier.testTag("nav_tab_digest")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToAddPrescription = { rootNavController.navigate("add_prescription") },
                    onNavigateToMedChecklist = { rootNavController.navigate("med_checklist") },
                    onNavigateToDoctors = { selectedTab = 2 },
                    onNavigateToTimeline = { selectedTab = 1 }
                )
                1 -> TimelineScreen(viewModel = viewModel)
                2 -> DoctorsScreen(viewModel = viewModel)
                3 -> EmergencyCardScreen(viewModel = viewModel)
                4 -> DigestAndSettingsHost(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DigestAndSettingsHost(viewModel: KhyaalViewModel) {
    var clickCount by remember { mutableStateOf(0) }
    var showDebug by remember { mutableStateOf(false) }
    var dailyNotificationsEnabled by remember { mutableStateOf(true) }
    val isDarkMode by viewModel.isDarkModeEnabled.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            WeeklyDigestScreen(viewModel = viewModel)
        }
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            clickCount++
                            if (clickCount >= 5) {
                                showDebug = !showDebug
                                clickCount = 0
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Preferences",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Setting 1: Daily Push Summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Daily Push Summary",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dailyNotificationsEnabled,
                        onCheckedChange = { dailyNotificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("push_summary_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))

                // Setting 2: Dark Sage Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Dark Sage Theme",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.setDarkModeEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("dark_theme_toggle")
                    )
                }

                if (showDebug) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Developer Diagnostics",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Button(
                            onClick = { viewModel.resetPreferences() },
                            modifier = Modifier.testTag("reset_prototype_button").height(36.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = "Reset Setup Flow",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                    }
                }
            }
        }
    }
}
