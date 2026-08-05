package com.android.finance.money.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.finance.money.data.Expense
import com.android.finance.money.data.LendEntry
import com.android.finance.money.data.MoneyTransactionType
import com.android.finance.money.viewmodel.MoneyViewModel
import com.android.finance.ui.components.*
import com.android.finance.ui.screens.AnimatedEntry
import com.android.finance.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val typeColor = mapOf(
    MoneyTransactionType.EARN   to Color(0xFF4CAF50),
    MoneyTransactionType.SPEND  to Color(0xFFEF5350),
    MoneyTransactionType.SAVE   to Color(0xFF42A5F5),
    MoneyTransactionType.INVEST to Color(0xFFAB47BC)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MoneyScreen(
    viewModel: MoneyViewModel,
    modifier: Modifier = Modifier
) {
    val allExpenses  by viewModel.allExpensesForMonth.collectAsState()
    val typeTotals   by viewModel.typeTotals.collectAsState()
    val lendEntries  by viewModel.lendEntries.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()

    var showAddSheet     by remember { mutableStateOf(false) }
    var showAddLendSheet by remember { mutableStateOf(false) }
    var fabExpanded      by remember { mutableStateOf(false) }
    var lendToSettle     by remember { mutableStateOf<LendEntry?>(null) }
    var startAnimations  by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { delay(50); startAnimations = true }

    val typeTotalMap = remember(typeTotals) { typeTotals.associate { it.type to it.total } }
    val unsettledLends = remember(lendEntries) { lendEntries.filter { !it.isSettled } }
    val totalLent = remember(unsettledLends) { unsettledLends.sumOf { it.amount } }

    val fabRotation by animateFloatAsState(
        targetValue = if (fabExpanded) 45f else 0f,
        animationSpec = tween(250),
        label = "fab_rotation"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 72.dp)
            ) {
                // Mini FABs — shown when expanded
                AnimatedVisibility(
                    visible = fabExpanded,
                    enter = fadeIn(tween(200)) + expandVertically(tween(200), expandFrom = Alignment.Bottom),
                    exit  = fadeOut(tween(150)) + shrinkVertically(tween(150), shrinkTowards = Alignment.Bottom)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FabOption(
                            icon = Icons.Rounded.PeopleAlt,
                            label = "Lend Money",
                            color = Color(0xFFAB47BC),
                            onClick = { fabExpanded = false; showAddLendSheet = true }
                        )
                        FabOption(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            label = "Add Transaction",
                            color = MaterialTheme.colorScheme.primary,
                            onClick = { fabExpanded = false; showAddSheet = true }
                        )
                    }
                }

                // Main FAB
                FloatingActionButton(
                    onClick = { fabExpanded = !fabExpanded },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Menu",
                        modifier = Modifier.size(28.dp).rotate(fabRotation)
                    )
                }
            }
        },
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // ── Title ──────────────────────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(24.dp))
                AnimatedEntry(index = 0, visible = startAnimations) {
                    Text(
                        text = "Analysis",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── Month / Year selector ──────────────────────────────────────────
            item {
                AnimatedEntry(index = 1, visible = startAnimations) {
                    MonthYearSelectorPremium(
                        selectedYear  = selectedYear,
                        selectedMonth = selectedMonth,
                        onYearChange  = { viewModel.setYear(it) },
                        onMonthChange = { viewModel.setMonth(it) }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── 2×2 Summary tiles ──────────────────────────────────────────────
            item {
                AnimatedEntry(index = 2, visible = startAnimations) {
                    SummaryTilesGrid(typeTotalMap = typeTotalMap)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── Combined Pie Chart ─────────────────────────────────────────────
            item {
                AnimatedEntry(index = 3, visible = startAnimations) {
                    PremiumCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Monthly Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        CombinedPieChart(typeTotals = typeTotalMap)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── All Transactions ───────────────────────────────────────────────
            item {
                AnimatedEntry(index = 4, visible = startAnimations) {
                    Text(
                        text = "All Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (allExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No transactions this month",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                itemsIndexed(items = allExpenses, key = { _, it -> it.id }) { index, expense ->
                    AnimatedEntry(index = index + 5, visible = startAnimations) {
                        CombinedTransactionRow(expense = expense)
                    }
                }
            }

            // ── Money Lend Section ─────────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(32.dp))
                AnimatedEntry(index = allExpenses.size + 6, visible = startAnimations) {
                    LendSectionHeader(
                        unsettledCount = unsettledLends.size,
                        totalLent = totalLent
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (lendEntries.isEmpty()) {
                item {
                    LendEmptyState()
                }
            } else {
                itemsIndexed(items = lendEntries, key = { _, it -> "lend_${it.id}" }) { index, lend ->
                    AnimatedEntry(index = allExpenses.size + index + 7, visible = startAnimations) {
                        LendEntryRow(
                            entry   = lend,
                            onClick = { if (!lend.isSettled) lendToSettle = lend }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    // Dismiss FAB menu when tapping outside (not implemented with scrim for simplicity,
    // but sheets will auto-dismiss it)
    if (showAddSheet) {
        AddExpenseSheet(
            onDismiss = { showAddSheet = false; fabExpanded = false },
            onSave    = { amount, category, note, type ->
                viewModel.addExpense(amount, category, note, type)
            }
        )
    }

    if (showAddLendSheet) {
        AddLendSheet(
            onDismiss = { showAddLendSheet = false; fabExpanded = false },
            onSave    = { name, amount, note -> viewModel.addLend(name, amount, note) }
        )
    }

    lendToSettle?.let { lend ->
        AlertDialog(
            onDismissRequest = { lendToSettle = null },
            containerColor   = MaterialTheme.colorScheme.surface,
            shape            = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            title = {
                Text(
                    "Mark as Returned?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = lend.friendName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "returned ₹${String.format(Locale.US, "%,.2f", lend.amount)}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.settleLend(lend); lendToSettle = null },
                    colors  = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape   = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Yes, Settled!", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { lendToSettle = null },
                    shape   = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Not Yet") }
            }
        )
    }
}

// ── FAB mini option button ──────────────────────────────────────────────────────────
@Composable
fun FabOption(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Text(
                text  = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        SmallFloatingActionButton(
            onClick          = onClick,
            containerColor   = color,
            contentColor     = Color.White,
            shape            = CircleShape
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        }
    }
}

// ── Lend section header card ────────────────────────────────────────────────────────
@Composable
fun LendSectionHeader(unsettledCount: Int, totalLent: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF6A1B9A), Color(0xFFAB47BC))
                )
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.PeopleAlt,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = "Money Lend",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (unsettledCount > 0) {
                    Text(
                        text  = "$unsettledCount pending · ₹${String.format(Locale.US, "%,.2f", totalLent)} out",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                } else {
                    Text(
                        text  = "All clear — nothing pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }
            // Pending badge
            if (unsettledCount > 0) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text  = "$unsettledCount",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

// ── Empty lend state ────────────────────────────────────────────────────────────────
@Composable
fun LendEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFAB47BC).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.PeopleAlt,
                contentDescription = null,
                tint = Color(0xFFAB47BC).copy(alpha = 0.5f),
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text  = "No lends recorded",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Text(
            text  = "Tap + to log money you lend",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

// ── Lend entry row — matches CombinedTransactionRow simple style ───────────────────
@Composable
fun LendEntryRow(entry: LendEntry, onClick: () -> Unit) {
    val settled  = entry.isSettled
    val iconColor = if (settled) Color(0xFF4CAF50) else Color(0xFFAB47BC)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !settled, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon badge — same size & shape as transaction rows
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (settled) Icons.Rounded.CheckCircle else Icons.Rounded.PeopleAlt,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name + note subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    if (settled) {
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                            append(entry.friendName)
                        }
                    } else {
                        append(entry.friendName)
                    }
                },
                style      = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color      = if (settled)
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                else
                    MaterialTheme.colorScheme.onSurface
            )
            Text(
                text  = if (settled) "Returned" else (entry.note ?: "Tap to mark as returned"),
                style = MaterialTheme.typography.bodySmall,
                color = if (settled)
                    Color(0xFF4CAF50).copy(alpha = 0.7f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Amount — plain coloured text, strikethrough when settled
        Text(
            text = buildAnnotatedString {
                if (settled) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        append("₹${String.format(Locale.US, "%,.2f", entry.amount)}")
                    }
                } else {
                    append("₹${String.format(Locale.US, "%,.2f", entry.amount)}")
                }
            },
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color      = iconColor
        )
    }
}

// ── Combined transaction row (original simple style) ──────────────────────────────
@Composable
fun CombinedTransactionRow(expense: Expense) {
    val color      = typeColor[expense.type] ?: MaterialTheme.colorScheme.primary
    val isPositive = expense.type != MoneyTransactionType.SPEND
    val icon       = when (expense.type) {
        MoneyTransactionType.SPEND  -> Icons.AutoMirrored.Rounded.ReceiptLong
        MoneyTransactionType.EARN   -> Icons.Rounded.AccountBalanceWallet
        MoneyTransactionType.SAVE   -> Icons.Rounded.Savings
        MoneyTransactionType.INVEST -> Icons.Rounded.TrendingUp
    }
    val prefix = if (isPositive) "+" else "-"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = expense.category,
                style      = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text  = expense.note ?: expense.type.name.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text       = "$prefix₹${String.format(Locale.US, "%.2f", expense.amount)}",
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color      = color
        )
    }
}

// ── 2×2 Summary tiles ──────────────────────────────────────────────────────────────
@Composable
fun SummaryTilesGrid(typeTotalMap: Map<MoneyTransactionType, Double>) {
    val tiles = listOf(
        Triple(MoneyTransactionType.EARN,   "Earned",   Color(0xFF4CAF50)),
        Triple(MoneyTransactionType.SPEND,  "Spent",    Color(0xFFEF5350)),
        Triple(MoneyTransactionType.SAVE,   "Saved",    Color(0xFF42A5F5)),
        Triple(MoneyTransactionType.INVEST, "Invested", Color(0xFFAB47BC))
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (type, label, color) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(20.dp),
                        colors   = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (type) {
                                        MoneyTransactionType.EARN   -> Icons.Rounded.AccountBalanceWallet
                                        MoneyTransactionType.SPEND  -> Icons.AutoMirrored.Rounded.ReceiptLong
                                        MoneyTransactionType.SAVE   -> Icons.Rounded.Savings
                                        MoneyTransactionType.INVEST -> Icons.Rounded.TrendingUp
                                    },
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, color = color.copy(alpha = 0.8f))
                            Text(
                                text  = "₹${String.format(Locale.US, "%,.0f", typeTotalMap[type] ?: 0.0)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

// ── TypeSelector kept for backward compat ──────────────────────────────────────────
@Composable
fun TypeSelectorPremium(
    selectedType: MoneyTransactionType,
    onTypeChange: (MoneyTransactionType) -> Unit
) {
    val types = MoneyTransactionType.values()
    ScrollableTabRow(
        selectedTabIndex = selectedType.ordinal,
        edgePadding = 0.dp,
        containerColor = Color.Transparent,
        divider = {},
        indicator = { tabPositions ->
            if (selectedType.ordinal < tabPositions.size) {
                Box(
                    Modifier
                        .tabIndicatorOffset(tabPositions[selectedType.ordinal])
                        .height(4.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    ) {
        types.forEachIndexed { _, type ->
            val isSelected = selectedType == type
            Tab(
                selected = isSelected,
                onClick  = { onTypeChange(type) },
                text = {
                    Text(
                        text  = type.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }
    }
}

// ── Month/Year selector ─────────────────────────────────────────────────────────────
@Composable
fun MonthYearSelectorPremium(
    selectedYear: Int,
    selectedMonth: Int,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit
) {
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick  = { onYearChange(selectedYear - 1) },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            ) {
                Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Previous Year",
                    tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(selectedYear.toString(), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            IconButton(
                onClick  = { onYearChange(selectedYear + 1) },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            ) {
                Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Next Year",
                    tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        ScrollableTabRow(
            selectedTabIndex = selectedMonth,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {},
            indicator = { tabPositions ->
                if (selectedMonth < tabPositions.size) {
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedMonth])
                            .height(4.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        ) {
            months.forEachIndexed { index, month ->
                val isSelected = selectedMonth == index
                Tab(
                    selected = isSelected,
                    onClick  = { onMonthChange(index) },
                    text = {
                        Text(
                            text  = month,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }
    }
}
