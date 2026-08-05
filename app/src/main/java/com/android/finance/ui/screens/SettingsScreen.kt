package com.android.finance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.finance.ui.components.*
import com.android.finance.ui.theme.*

@Composable
fun PremiumSettingsScreen(
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text(
                    text = "ACCOUNT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SettingsGroup {
                    SettingsRow(icon = Icons.Rounded.Person, title = "Personal Information")
                    SettingsRow(icon = Icons.Rounded.Security, title = "Security & Privacy")
                    SettingsRow(icon = Icons.Rounded.CreditCard, title = "My Cards")
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text(
                    text = "PREFERENCES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SettingsGroup {
                    SettingsRow(icon = Icons.Rounded.Notifications, title = "Notifications")
                    var aiNewsEnabled by remember { mutableStateOf(true) }
                    SettingsRow(
                        icon = Icons.Rounded.AutoAwesome, 
                        title = "AI News Summarizer", 
                        hasSwitch = true, 
                        switchValue = aiNewsEnabled,
                        onSwitchChange = { aiNewsEnabled = it }
                    )
                    SettingsRow(icon = Icons.Rounded.Translate, title = "Language", value = "English")
                    SettingsRow(icon = Icons.Rounded.Palette, title = "Appearance", value = "Auto")
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text(
                    text = "SUPPORT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SettingsGroup {
                    SettingsRow(icon = Icons.AutoMirrored.Rounded.Help, title = "Help Center")
                    SettingsRow(icon = Icons.AutoMirrored.Rounded.Chat, title = "Live Support")
                }
                Spacer(modifier = Modifier.height(40.dp))
            }

            item {
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), 
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(28.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }
}

@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    PremiumCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    hasSwitch: Boolean = false,
    switchValue: Boolean = false,
    onSwitchChange: (Boolean) -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !hasSwitch) { }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, 
                contentDescription = null, 
                tint = if (icon == Icons.Rounded.AutoAwesome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, 
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            title, 
            style = MaterialTheme.typography.bodyLarge, 
            color = MaterialTheme.colorScheme.onSurface, 
            modifier = Modifier.weight(1f)
        )
        
        if (hasSwitch) {
            Switch(checked = switchValue, onCheckedChange = onSwitchChange)
        } else {
            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(8.dp))
            }
            
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), 
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
