package com.android.finance.calendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.finance.calendar.TeluguMetadata
import com.android.finance.calendar.domain.models.LunarDay
import com.android.finance.calendar.ui.theme.DeepSpace
import com.android.finance.calendar.ui.theme.NebulaPurple
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun LunarCalendarGrid(
    days: List<LunarDay>,
    onDayClick: (LunarDay) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepSpace, Color.Black)))
    ) {
        // Weekday Headers
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            val weekDays = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day == "SUN") Color.Red else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (days.isNotEmpty()) {
            val startOffset = days.first().date.dayOfWeek.value % 7
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxSize()
            ) {
                items(startOffset) { Spacer(Modifier.fillMaxSize()) }
                items(days) { day ->
                    LunarDayCell(day) { onDayClick(day) }
                }
            }
        }
    }
}

@Composable
fun LunarDayCell(day: LunarDay, onClick: () -> Unit) {
    val isShukla = day.data.pakshamIndex == 0
    Card(
        modifier = Modifier
            .padding(2.dp)
            .aspectRatio(0.7f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                fontSize = 10.sp,
                color = Color.Gray
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = TeluguMetadata.tithis[day.data.tithiIndex],
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                color = if (isShukla) Color(0xFFFFD700) else Color(0xFF9575CD)
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isShukla) Color(0xFFFFD700) else Color(0xFF4B0082))
            )
        }
    }
}
