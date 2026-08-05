package com.android.finance.money.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.finance.money.data.CategoryTotal
import com.android.finance.money.data.MoneyTransactionType
import com.android.finance.ui.theme.*

/* ────────────────────────────────────────────────────────────
   Original single-type donut chart (kept for potential reuse)
   ──────────────────────────────────────────────────────────── */
@Composable
fun CategoryChart(
    categoryTotals: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    if (categoryTotals.isEmpty()) {
        Box(modifier = modifier.size(200.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "No Activity",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val totalSum    = categoryTotals.sumOf { it.total }
    val sortedTotals = categoryTotals.sortedByDescending { it.total }
    val colors = listOf(
        MaterialTheme.colorScheme.primary, ChartBlue, ChartPurple, ChartYellow, ChartPink, ChartOrange
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                var startAngle = -90f
                val strokeWidth = 32.dp.toPx()
                sortedTotals.forEachIndexed { index, ct ->
                    val sweep = ((ct.total / totalSum) * 360f).toFloat()
                    drawArc(
                        color = colors[index % colors.size].copy(alpha = 0.8f),
                        startAngle = startAngle,
                        sweepAngle = sweep - 4f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        size = Size(size.width, size.height)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TOTAL", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Text("₹${String.format("%.0f", totalSum)}", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(modifier = Modifier.width(32.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sortedTotals.forEachIndexed { index, ct ->
                CategoryLegendItem(
                    color = colors[index % colors.size],
                    label = ct.category,
                    amount = "₹${String.format("%.0f", ct.total)}"
                )
            }
        }
    }
}

@Composable
fun CategoryLegendItem(color: Color, label: String, amount: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/* ────────────────────────────────────────────────────────────
   Combined donut pie chart — all 4 types in one ring
   ──────────────────────────────────────────────────────────── */
@Composable
fun CombinedPieChart(
    typeTotals: Map<MoneyTransactionType, Double>,
    modifier: Modifier = Modifier
) {
    val typeColors = mapOf(
        MoneyTransactionType.EARN   to Color(0xFF4CAF50),
        MoneyTransactionType.SPEND  to Color(0xFFEF5350),
        MoneyTransactionType.SAVE   to Color(0xFF42A5F5),
        MoneyTransactionType.INVEST to Color(0xFFAB47BC)
    )
    val typeLabels = mapOf(
        MoneyTransactionType.EARN   to "Earned",
        MoneyTransactionType.SPEND  to "Spent",
        MoneyTransactionType.SAVE   to "Saved",
        MoneyTransactionType.INVEST to "Invested"
    )

    val total    = typeTotals.values.sum()          // used for donut slice proportions
    val netBalance = (typeTotals[MoneyTransactionType.EARN]   ?: 0.0) +
                     (typeTotals[MoneyTransactionType.SAVE]   ?: 0.0) +
                     (typeTotals[MoneyTransactionType.INVEST] ?: 0.0) -
                     (typeTotals[MoneyTransactionType.SPEND]  ?: 0.0)
    val hasData = total > 0
    val balanceColor = when {
        netBalance > 0 -> Color(0xFF4CAF50)
        netBalance < 0 -> Color(0xFFEF5350)
        else           -> Color.Gray
    }

    // Animate each slice
    var triggered by remember { mutableStateOf(false) }
    LaunchedEffect(typeTotals) { triggered = true }

    val animFraction by animateFloatAsState(
        targetValue = if (triggered) 1f else 0f,
        animationSpec = tween(900),
        label = "pie_anim"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Donut
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    if (!hasData) {
                        // Empty ring
                        drawArc(
                            color = Color.Gray.copy(alpha = 0.15f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 36.dp.toPx(), cap = StrokeCap.Round),
                            size = Size(size.width, size.height)
                        )
                    } else {
                        var startAngle = -90f
                        MoneyTransactionType.values().forEach { type ->
                            val value = typeTotals[type] ?: 0.0
                            if (value <= 0) return@forEach
                            val sweep = ((value / total) * 360f * animFraction).toFloat()
                            drawArc(
                                color = (typeColors[type] ?: Color.Gray).copy(alpha = 0.85f),
                                startAngle = startAngle,
                                sweepAngle = (sweep - 3f).coerceAtLeast(0f),
                                useCenter = false,
                                style = Stroke(width = 36.dp.toPx(), cap = StrokeCap.Round),
                                size = Size(size.width, size.height)
                            )
                            startAngle += sweep
                        }
                    }
                }
                // Centre label — shows net balance (Earn + Save + Invest − Spend)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "BALANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (hasData) {
                            val prefix = if (netBalance >= 0) "+" else "-"
                            "$prefix₹${String.format("%.0f", kotlin.math.abs(netBalance))}"
                        } else "—",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hasData) balanceColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Legend
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MoneyTransactionType.values().forEach { type ->
                    val color  = typeColors[type] ?: Color.Gray
                    val label  = typeLabels[type] ?: ""
                    val amount = typeTotals[type] ?: 0.0
                    val pct    = if (total > 0) (amount / total * 100).toInt() else 0

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "₹${String.format("%.0f", amount)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (pct > 0) {
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = color,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
