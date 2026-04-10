package com.smile.beggary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

/**
 * Common TopAppBar for all SMILE Beggary screens.
 * Matches the exact existing design — SmileBlue background, white text.
 *
 * @param title Main title text (always shown)
 * @param subtitle Optional subtitle below title (e.g., "Implementing Agency")
 * @param onBack If provided, shows back arrow. Null = no back arrow (dashboards)
 * @param showNotifications If true, shows bell icon with badge
 * @param notificationCount Badge count on bell icon (0 = no badge)
 * @param onNotifications Bell icon tap action
 * @param showProfile If true, shows profile avatar icon
 * @param onProfile Profile icon tap action
 * @param containerColor TopBar background color (default SmileBlue, override for special screens)
 * @param actions Additional custom actions (e.g., save draft button on survey screens)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmileTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    showNotifications: Boolean = false,
    notificationCount: Int = 0,
    onNotifications: (() -> Unit)? = null,
    showProfile: Boolean = false,
    onProfile: (() -> Unit)? = null,
    containerColor: Color = SmileBlue,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    TopAppBar(
        title = {
            if (subtitle != null) {
                Column {
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.8f)
                    )
                }
            } else {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        actions = {
            // Custom actions first (e.g., save draft)
            actions?.invoke(this)

            // Notification bell
            if (showNotifications && onNotifications != null) {
                IconButton(onClick = onNotifications) {
                    if (notificationCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = SmileAccent) {
                                    Text(
                                        notificationCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White
                            )
                        }
                    } else {
                        Icon(
                            Icons.Default.NotificationsNone,
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }
                }
            }

            // Profile avatar
            if (showProfile && onProfile != null) {
                IconButton(onClick = onProfile) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}
