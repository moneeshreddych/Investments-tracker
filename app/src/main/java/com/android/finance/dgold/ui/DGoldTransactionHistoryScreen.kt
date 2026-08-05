package com.android.finance.dgold.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.android.finance.R
import com.android.finance.dgold.data.GoldPricePoint
import com.android.finance.dgold.model.Transaction
import com.android.finance.dgold.model.TransactionType
import com.android.finance.dgold.viewmodel.DGoldFormatters
import com.android.finance.dgold.viewmodel.DGoldUiState
import com.android.finance.dgold.viewmodel.DGoldViewModel
import com.android.finance.ui.theme.*
import com.android.finance.ui.components.WheelDatePicker
import com.android.finance.ui.components.PremiumCard
import com.android.finance.ui.components.TransactionRow
import com.android.finance.ui.components.PremiumButton
import com.android.finance.ui.screens.AnimatedEntry
import kotlinx.coroutines.delay

/**
 * A screen that displays the transaction history for Digital Gold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DGoldTransactionHistoryScreen(
    viewModel: DGoldViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var startAnimations by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.retry)

    var showTransactionDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            val result = snackbarHostState.showSnackbar(
                message = it,
                actionLabel = retryLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.refreshRates()
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(50)
        startAnimations = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showTransactionDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Transaction")
            }
        },
        modifier = modifier
    ) { paddingValues ->
        if (showTransactionDialog) {
            TransactionDialog(
                transaction = editingTransaction,
                onDismiss = { showTransactionDialog = false },
                onSave = { transaction ->
                    if (editingTransaction == null) {
                        viewModel.addTransaction(transaction)
                    } else {
                        viewModel.updateTransaction(transaction)
                    }
                    showTransactionDialog = false
                },
                onDelete = { transaction ->
                    viewModel.deleteTransaction(transaction)
                    showTransactionDialog = false
                }
            )
        }
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refreshRates() },
            modifier = Modifier.padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = 24.dp,
                    bottom = 90.dp
                )
            ) {
                item {
                    AnimatedEntry(index = 0, visible = startAnimations) {
                        Text(
                            text = stringResource(R.string.digital_gold),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    AnimatedEntry(index = 1, visible = startAnimations) {
                        GoldSummaryHeaderPremium(state = uiState)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    AnimatedEntry(index = 2, visible = startAnimations) {
                        AiMarketInsightCard(
                            insight = uiState.marketInsight,
                            isAnalyzing = uiState.isAnalyzingAi,
                            onRefresh = { viewModel.analyzeMarketWithAi() }
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    AnimatedEntry(index = 3, visible = startAnimations) {
                        Text(
                            text = stringResource(R.string.recent_transactions),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }

                if (uiState.transactions.isEmpty()) {
                    item {
                        EmptyHistory(onBuyClick = { /* Navigate to buy */ })
                    }
                } else {
                    uiState.transactions.forEachIndexed { sectionIndex, section ->
                        item {
                            AnimatedEntry(index = sectionIndex + 4, visible = startAnimations) {
                                Text(
                                    text = section.title.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }
                        itemsIndexed(
                            items = section.transactions,
                            key = { _, it -> "${it.date}${it.qty}${it.amount}" }
                        ) { index, transaction ->
                            val isCredit = transaction.type != TransactionType.BUY
                            AnimatedEntry(index = index + sectionIndex + 5, visible = startAnimations) {
                                TransactionRow(
                                    icon = when(transaction.type) {
                                        TransactionType.BUY -> Icons.AutoMirrored.Rounded.CallMade
                                        TransactionType.SELL -> Icons.AutoMirrored.Rounded.CallReceived
                                        TransactionType.REWARD -> Icons.Rounded.Star
                                    },
                                    title = transaction.type.name,
                                    subtitle = "${DGoldFormatters.formatDisplayDate(transaction.date)} • ${DGoldFormatters.grams(transaction.qty)}",
                                    amount = DGoldFormatters.formatAmountChange(transaction.type, transaction.amount),
                                    isPositive = isCredit,
                                    onClick = {
                                        editingTransaction = transaction
                                        showTransactionDialog = true
                                    }
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun GoldSummaryHeaderPremium(state: DGoldUiState) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.total_value),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.summary.currentValueLabel,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (state.summary.hasHoldings) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.summary.isProfit) Success.copy(alpha = 0.1f) else Error.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (state.summary.isProfit) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = if (state.summary.isProfit) Success else Error,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = state.summary.profitPercentLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.summary.isProfit) Success else Error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.summary.totalGoldLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.size(4.dp).background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = state.summary.currentPriceLabel.split(":").lastOrNull()?.trim() ?: "--",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.price_trend),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            
            GoldPriceChart(
                historyData = state.priceHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Market Rates Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.market_buy),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        state.marketRates.goldBuyLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Box(modifier = Modifier.size(1.dp, 24.dp).background(MaterialTheme.colorScheme.outline))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.market_sell),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        state.marketRates.goldSellLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistory(onBuyClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.AccountBalanceWallet, 
            null, 
            modifier = Modifier.size(64.dp), 
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(R.string.no_activity_yet), 
            style = MaterialTheme.typography.titleMedium, 
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBuyClick,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.start_investing_gold))
        }
    }
}

@Composable
fun TransactionDialog(
    transaction: Transaction?,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    var qty by remember { mutableStateOf(transaction?.qty?.toString() ?: "") }
    var amount by remember { mutableStateOf(transaction?.amount?.toString() ?: "") }
    var price by remember { mutableStateOf(transaction?.price?.toString() ?: "") }
    var type by remember { mutableStateOf(transaction?.type ?: TransactionType.BUY) }

    val initialDate = remember {
        if (transaction != null) {
            LocalDateTime.parse(transaction.date)
        } else {
            LocalDateTime.now()
        }
    }

    var day by remember { mutableStateOf(transaction?.day ?: initialDate.dayOfMonth) }
    var month by remember { mutableStateOf(transaction?.month ?: initialDate.monthValue) }
    var year by remember { mutableStateOf(transaction?.year ?: initialDate.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (transaction == null) "Add Transaction" else "Edit Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.BUY,
                        onClick = { type = TransactionType.BUY },
                        label = { Text("Buy") }
                    )
                    FilterChip(
                        selected = type == TransactionType.SELL,
                        onClick = { type = TransactionType.SELL },
                        label = { Text("Sell") }
                    )
                    FilterChip(
                        selected = type == TransactionType.REWARD,
                        onClick = { type = TransactionType.REWARD },
                        label = { Text("Reward") }
                    )
                }

                Text(
                    text = "Select Date",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                WheelDatePicker(
                    day = day,
                    month = month,
                    year = year,
                    onDateChanged = { d, m, y ->
                        day = d
                        month = m
                        year = y
                    },
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("Quantity (grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price per gram (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = day
                    val m = month
                    val y = year
                    
                    val formattedDate = try {
                        LocalDateTime.of(y, m, d, initialDate.hour, initialDate.minute)
                            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    } catch (e: Exception) {
                        transaction?.date ?: LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    }

                    val newTransaction = Transaction(
                        id = transaction?.id,
                        date = formattedDate,
                        day = d,
                        month = m,
                        year = y,
                        type = type,
                        qty = qty.toDoubleOrNull() ?: 0.0,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        price = price.toDoubleOrNull() ?: 0.0
                    )
                    onSave(newTransaction)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (transaction != null) {
                    IconButton(onClick = { onDelete(transaction) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun AiMarketInsightCard(
    insight: com.android.finance.dgold.ai.MarketInsight?,
    isAnalyzing: Boolean,
    onRefresh: () -> Unit
) {
    PremiumCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Market Analyst",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Refresh Analysis",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (insight != null) {
                Text(
                    text = insight.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Suggestion",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = insight.suggestion,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Sentiment: ${insight.sentiment}",
                    style = MaterialTheme.typography.labelSmall,
                    color = when (insight.sentiment.lowercase()) {
                        "bullish" -> Success
                        "bearish" -> Error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold
                )
            } else if (!isAnalyzing) {
                Text(
                    text = "Tap refresh to get AI-powered insights based on latest news and price trends.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GoldPriceChart(
    historyData: List<GoldPricePoint>,
    modifier: Modifier = Modifier
) {
    val drawProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = Motion.smoothTween(1500),
        label = "chart_draw"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        val chartColor = MaterialTheme.colorScheme.primary
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (historyData.isEmpty()) return@Canvas
            
            val minPrice = historyData.minOf { it.price } * 0.999
            val maxPrice = historyData.maxOf { it.price } * 1.001
            val range = (maxPrice - minPrice).coerceAtLeast(1.0)
            
            val path = Path()
            
            historyData.forEachIndexed { index, point ->
                val x = (index / (historyData.size - 1).toFloat()) * size.width * drawProgress
                val y = size.height - ((point.price - minPrice) / range).toFloat() * size.height
                
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    val prevX = ((index - 1) / (historyData.size - 1).toFloat()) * size.width * drawProgress
                    val prevY = size.height - ((historyData[index - 1].price - minPrice) / range).toFloat() * size.height
                    
                    path.cubicTo(
                        (prevX + x) / 2, prevY,
                        (prevX + x) / 2, y,
                        x, y
                    )
                }
            }

            drawPath(
                path = path,
                color = chartColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            
            if (drawProgress == 1f) {
                val lastX = size.width
                val lastY = size.height - ((historyData.last().price - minPrice) / range).toFloat() * size.height
                drawCircle(
                    color = chartColor,
                    radius = 4.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(lastX, lastY)
                )
            }
        }
    }
}
