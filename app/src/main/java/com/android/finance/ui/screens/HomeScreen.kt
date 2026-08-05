package com.android.finance.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.finance.DgoldActivity
import com.android.finance.MainActivity
import com.android.finance.SettingsActivity
import com.android.finance.StatementActivity
import com.android.finance.dgold.data.GoldPricePoint
import com.android.finance.dgold.ui.GoldPriceChart
import com.android.finance.news.model.Article
import com.android.finance.ui.components.*
import com.android.finance.ui.theme.*
import com.android.finance.vault.VaultActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import com.android.finance.ChinthamreddyFamilyActivity
import com.android.finance.calendar.TeluguCalendarActivity

@Composable
fun PremiumHomeScreen(
    news: List<Article>,
    goldPriceHistory: List<GoldPricePoint>,
    currentGoldPriceLabel: String,
    totalBalanceLabel: String,
    growthLabel: String,
    isGrowthPositive: Boolean,
    onNavigate: (Int) -> Unit,
    onNavigateToCalendar: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var startAnimations by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        delay(100) // Small delay to let the initial frame settle
        startAnimations = true
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            PremiumDrawerContent(
                onClose = { scope.launch { drawerState.close() } },
                onNavigateToVault = {
                    scope.launch {
                        drawerState.close()
                        context.startActivity(Intent(context, VaultActivity::class.java))
                    }
                },
                onNavigateToHistory = {
                    scope.launch {
                        drawerState.close()
                        context.startActivity(Intent(context, StatementActivity::class.java))
                    }
                },
                onNavigateToSecurity = {
                    scope.launch {
                        drawerState.close()
                        context.startActivity(Intent(context, SettingsActivity::class.java))
                    }
                },
                onNavigateToLineage = {
                    scope.launch {
                        drawerState.close()
                        context.startActivity(Intent(context, ChinthamreddyFamilyActivity::class.java))
                    }
                },
                onNavigateToCalendar = onNavigateToCalendar,
                onLogout = {
                    scope.launch {
                        FirebaseAuth.getInstance().signOut()
                        val intent = Intent(context, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                    }
                }
            )
        }
    ) {
        Scaffold(
            bottomBar = {
                FloatingBottomNav(
                    items = listOf(
                        Icons.Rounded.Home to "Home",
                        Icons.Rounded.BarChart to "Analytics",
                        Icons.Rounded.AccountBalanceWallet to "Wallet",
                        Icons.Rounded.Settings to "Settings"
                    ),
                    selectedIndex = 0,
                    onItemSelected = onNavigate
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    AnimatedEntry(index = 0, visible = startAnimations) {
                        HomeHeader(onProfileClick = { scope.launch { drawerState.open() } })
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    AnimatedEntry(index = 1, visible = startAnimations) {
                        BalanceSection(
                            totalBalanceLabel = totalBalanceLabel,
                            growthLabel = growthLabel,
                            isGrowthPositive = isGrowthPositive,
                            currentGoldPriceLabel = currentGoldPriceLabel,
                            goldPriceHistory = goldPriceHistory
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    AnimatedEntry(index = 2, visible = startAnimations) {
                        QuickActions(
                            onAnalysisClick = {
                                context.startActivity(Intent(context, DgoldActivity::class.java))
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                    AnimatedEntry(index = 3, visible = startAnimations) {
                        Text(
                            text = "Market News",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                itemsIndexed(news) { index, article ->
                    AnimatedEntry(index = index + 4, visible = startAnimations) {
                        TransactionRow(
                            icon = Icons.Rounded.Newspaper,
                            title = article.title,
                            subtitle = article.source.name,
                            amount = "",
                            isPositive = false
                        )
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

/**
 * A wrapper component for staggered entry animations.
 * Moves item slightly up and fades in.
 */
@Composable
fun AnimatedEntry(
    index: Int,
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = Motion.smoothTween(400 + (index * 40))
        ) + slideInVertically(
            initialOffsetY = { it / 6 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    ) {
        content()
    }
}

@Composable
fun PremiumDrawerContent(
    onClose: () -> Unit,
    onNavigateToVault: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToLineage: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(0.6f)
    ) {
        Spacer(Modifier.height(48.dp))
        Column(modifier = Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text("MA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(16.dp))
            Text("Moneesh", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Premium Member", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            
            Spacer(Modifier.height(40.dp))
            
            DrawerItem(icon = Icons.Rounded.Person, label = "My Profile", onClick = onClose)
            DrawerItem(icon = Icons.Rounded.AccountBalance, label = "Bank Accounts", onClick = onClose)
            DrawerItem(icon = Icons.Rounded.History, label = "History", onClick = onNavigateToHistory)
            DrawerItem(icon = Icons.Rounded.Lock, label = "Safe Vault", onClick = onNavigateToVault)
            DrawerItem(icon = Icons.Rounded.Security, label = "Security", onClick = onNavigateToSecurity)
            DrawerItem(icon = Icons.Rounded.AutoAwesome, label = "Lineage", onClick = onNavigateToLineage)
            DrawerItem(icon = Icons.Rounded.CalendarMonth, label = "Telugu Calendar", onClick = onNavigateToCalendar)
            
            Spacer(Modifier.weight(1f))
            
            DrawerItem(icon = Icons.Rounded.Logout, label = "Logout", color = MaterialTheme.colorScheme.error, onClick = onLogout)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun DrawerItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    label: String, 
    color: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .premiumPressClickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
    }
}

@Composable
fun HomeHeader(onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.premiumPressClickable { onProfileClick() }
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text("MA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Good morning,", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Moneesh", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .premiumPressClickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun BalanceSection(
    totalBalanceLabel: String,
    growthLabel: String,
    isGrowthPositive: Boolean,
    currentGoldPriceLabel: String,
    goldPriceHistory: List<GoldPricePoint>
) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Text("Total Balance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            totalBalanceLabel,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (isGrowthPositive) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                contentDescription = null, 
                tint = if (isGrowthPositive) Success else Error, 
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(growthLabel, style = MaterialTheme.typography.labelMedium, color = if (isGrowthPositive) Success else Error)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        GoldPriceChart(
            historyData = goldPriceHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        // Gold Price Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Toll, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Gold: $currentGoldPriceLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun QuickActions(onAnalysisClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ActionButton(icon = Icons.Rounded.ArrowUpward, label = "Send", onClick = {})
        ActionButton(icon = Icons.Rounded.ArrowDownward, label = "Receive", onClick = {})
        ActionButton(icon = Icons.Rounded.QrCodeScanner, label = "Scan", onClick = {})
        ActionButton(icon = Icons.Rounded.PieChart, label = "Analysis", onClick = onAnalysisClick)
    }
}
