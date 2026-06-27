package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.DynamicStatusBarIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilySetupScreen(
    viewModel: KhyaalViewModel,
    onFinishSetup: () -> Unit
) {
    DynamicStatusBarIcons(useDarkIcons = true) // Family setup screen has light background

    val context = LocalContext.current
    val parentProfile by viewModel.parent.collectAsStateWithLifecycle()
    val familyMembers by viewModel.familyMembers.collectAsStateWithLifecycle()

    var parentName by remember { mutableStateOf("Rajesh Khanna") }
    var relationship by remember { mutableStateOf("Son") }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showRelationMenu by remember { mutableStateOf(false) }

    LaunchedEffect(parentProfile) {
        parentProfile?.let {
            parentName = it.name
            relationship = it.relationship
        }
    }

    val relationsList = listOf("Son", "Daughter", "Grandson", "Granddaughter", "Caregiver", "Spouse")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Establish Care Circle",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Header Info
            item {
                Text(
                    text = "Indian families manage health together. Let's create your shared coordination circle for managing your elder parent's daily care.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // 1. Parent Profile Setup Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Parent's Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(),
                            fontWeight = FontWeight.Bold
                        )

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = parentProfile?.photoUri ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuBtTBs5arHJAt_1Dj8dL5Hf5C_5E3QcAyY8ywf_5h0eUY0q5alU0QJ4VUBDehABNmMaPtoRujcpZiq6KO3U_JlGtKTmNhdBJ2kj8jYBBZh7liDVrNdmYXYbhIkyrV8FSYwIlcsN2kjPq3wyMlVWk4EvuLK5uWhWWzy4TLN1kTN3Qq3LCKTISuOq2x3eXgN15xKBUyEDlwKTHeoCITG02CxYYX-ra_zfoAew66B36wtWQZGKfrOax9ZOjyYZUxLIkUE7_ibKo6Oa1ynj",
                                contentDescription = "Parent Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Upload photo is mocked in prototype.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.secondary, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Parent Name Input
                        OutlinedTextField(
                            value = parentName,
                            onValueChange = { parentName = it },
                            label = { Text("Parent's Full Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_name_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF2D312E),
                                unfocusedTextColor = Color(0xFF2D312E),
                                focusedLabelColor = Color(0xFF7A9D8C),
                                unfocusedLabelColor = Color(0xFF6A716C),
                                focusedBorderColor = Color(0xFF7A9D8C),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )

                        // Relationship Select Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = relationship,
                                onValueChange = {},
                                label = { Text("Your Relationship to Parent") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRelationMenu = true }
                                    .testTag("relationship_input"),
                                shape = RoundedCornerShape(16.dp),
                                readOnly = true,
                                leadingIcon = {
                                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showRelationMenu = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF2D312E),
                                    unfocusedTextColor = Color(0xFF2D312E),
                                    focusedLabelColor = Color(0xFF7A9D8C),
                                    unfocusedLabelColor = Color(0xFF6A716C),
                                    focusedBorderColor = Color(0xFF7A9D8C),
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                            DropdownMenu(
                                expanded = showRelationMenu,
                                onDismissRequest = { showRelationMenu = false }
                            ) {
                                relationsList.forEach { rel ->
                                    DropdownMenuItem(
                                        text = { Text(rel) },
                                        onClick = {
                                            relationship = rel
                                            showRelationMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Family Circle Seeded Members
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Family Care Members",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { showInviteDialog = true },
                            modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share invite link",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (familyMembers.isEmpty()) {
                                Text(
                                    text = "Loading care circle...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                familyMembers.forEach { member ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        // Avatar
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (member.photoUrl != null) {
                                                AsyncImage(
                                                    model = member.photoUrl,
                                                    contentDescription = member.name,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.AccountCircle,
                                                    contentDescription = member.name,
                                                    modifier = Modifier.fillMaxSize(),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        // Name & relationship
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = member.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = member.relationship,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        // Role Badge
                                        val (badgeBg, badgeText) = when (member.role) {
                                            "OWNER" -> Color(0xFFE2EFE9) to Color(0xFF1B4D3E)
                                            "EDITOR" -> Color(0xFFFEECE5) to Color(0xFF9E4424)
                                            else -> Color(0xFFF1F3F2) to Color(0xFF4A4E4B)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(badgeBg, RoundedCornerShape(8.dp))
                                                .border(1.dp, badgeText.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = member.role,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = badgeText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. CTA Action
            item {
                Button(
                    onClick = {
                        viewModel.completeFamilySetup(parentName, relationship)
                        onFinishSetup()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("save_family_setup_button"),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = "Join & Setup Family Dashboard",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, color = Color.White)
                    )
                }
            }
        }

        // Share Invite Link Dialog
        if (showInviteDialog) {
            AlertDialog(
                onDismissRequest = { showInviteDialog = false },
                title = { Text("Invite Family Members") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Share this secure caregiver join link with your siblings, spouse, or health editors:")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "https://khyaal.care/invite/care-circle-qnzwrv",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Secure invitation link copied to clipboard!", Toast.LENGTH_SHORT).show()
                            showInviteDialog = false
                        }
                    ) {
                        Text("Copy Link")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showInviteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
