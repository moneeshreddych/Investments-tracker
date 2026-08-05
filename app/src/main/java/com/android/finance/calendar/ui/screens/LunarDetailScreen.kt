package com.android.finance.calendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.finance.calendar.TeluguMetadata
import com.android.finance.calendar.domain.models.LunarDay
import com.android.finance.calendar.ui.theme.CosmicCalendarTheme
import com.android.finance.ui.components.PremiumCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LunarDetailScreen(
    day: LunarDay,
    onBack: () -> Unit
) {
    CosmicCalendarTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Daily Panchangam") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Public, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(TeluguMetadata.tithis[day.data.tithiIndex], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("${TeluguMetadata.maasams[day.data.maasamIndex]} Maasam", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(Modifier.height(32.dp))

                PanchangamSection(day)
                
                Spacer(Modifier.height(32.dp))
                
                AstronomySection(day)
            }
        }
    }
}

@Composable
fun PanchangamSection(day: LunarDay) {
    Text("Traditional Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            DetailRow("Nakshatram", TeluguMetadata.nakshatrams[day.data.nakshatramIndex])
            DetailRow("Yogam", TeluguMetadata.yogams[day.data.yogamIndex])
            DetailRow("Karanam", TeluguMetadata.karanams[day.data.karanamIndex])
            DetailRow("Raasi", TeluguMetadata.rasis[day.data.rasiIndex])
        }
    }
}

@Composable
fun AstronomySection(day: LunarDay) {
    Text("NASA JPL Astronomy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            DetailRow("Sun Longitude", "${"%.2f".format(day.data.sunLon)}°")
            DetailRow("Moon Longitude", "${"%.2f".format(day.data.moonLon)}°")
            DetailRow("Ayanamsa", "${"%.4f".format(day.data.ayanamsa)}°")
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}
