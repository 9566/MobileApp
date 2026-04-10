package com.smile.beggary.ui.screens.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit, onLogout: () -> Unit = {}) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPersonalInfo by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SmileError) },
            title = { Text("Logout?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout? Any unsynced data will be preserved locally.") },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false; onLogout() }, colors = ButtonDefaults.buttonColors(containerColor = SmileError)) {
                    Text("Logout")
                }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SmileBlue, navigationIconContentColor = Color.White)
            )
        },
        containerColor = SmileSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(SmileBlue, GradientEnd)))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.2f))
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RS", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Rajesh Sharma", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("+91 98765 43210", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(0.8f))
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(0.2f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("📋 Surveyor", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats Row
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("142", "Total Surveys", SmileBlue),
                    Triple("138", "Submitted", SmileSuccess),
                    Triple("4", "Drafts", SmileAccent),
                ).forEach { (count, label, color) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(SmileCardLight),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = color)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Account Settings
            ProfileSection(title = "Account") {
                ProfileMenuItem(icon = Icons.Default.Person, label = "Personal Information", subtitle = "View name and details") {
                    showPersonalInfo = !showPersonalInfo
                }
                if (showPersonalInfo) {
                    Column(modifier = Modifier.padding(start = 66.dp, end = 16.dp, bottom = 12.dp)) {
                        PersonalInfoRow("Name", "Rajesh Sharma")
                        PersonalInfoRow("Mobile", "+91 98765 43210")
                        PersonalInfoRow("Email", "rajesh.sharma@example.com")
                        PersonalInfoRow("Role", "Surveyor")
                        PersonalInfoRow("Agency", "SMILE Implementing Agency")
                        PersonalInfoRow("State", "Delhi")
                        PersonalInfoRow("District", "New Delhi")
                    }
                }
                ProfileMenuItem(icon = Icons.Default.Language, label = "Language", subtitle = "English") {}
            }

            Spacer(Modifier.height(12.dp))

            ProfileSection(title = "Data & Sync") {
                ProfileMenuItem(icon = Icons.Default.CloudSync, label = "Sync Now", subtitle = "2 surveys pending upload") {}
                ProfileMenuItem(icon = Icons.Default.Storage, label = "Local Storage", subtitle = "18.4 MB used") {}
            }

            Spacer(Modifier.height(12.dp))

            ProfileSection(title = "About") {
                ProfileMenuItem(icon = Icons.Default.Info, label = "App Version", subtitle = "SMILE v1.0.0") {}
            }

            Spacer(Modifier.height(16.dp))

            // Logout
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { showLogoutDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(SmileErrorLight),
                border = BorderStroke(1.dp, SmileError.copy(0.3f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SmileError, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(14.dp))
                    Text("Logout", style = MaterialTheme.typography.titleMedium, color = SmileError, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PersonalInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextHint, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(SmileCardLight), elevation = CardDefaults.cardElevation(1.dp)) {
            Column { content() }
        }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, label: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(SmileInfoLight),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = SmileBlue, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = NeutralGray400)
    }
}
