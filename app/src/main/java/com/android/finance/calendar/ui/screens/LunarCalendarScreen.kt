package com.android.finance.calendar.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.finance.calendar.TeluguMetadata
import com.android.finance.calendar.domain.models.LunarDay
import com.android.finance.calendar.ui.CalendarViewModel
import com.android.finance.calendar.ui.components.LunarCalendarGrid
import com.android.finance.calendar.ui.theme.CosmicCalendarTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LunarCalendarScreen(
    viewModel: CalendarViewModel,
    onDayClick: (LunarDay) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    CosmicCalendarTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            val maasam = if (uiState.lunarDays.isNotEmpty()) {
                                TeluguMetadata.maasams[uiState.lunarDays.first().data.maasamIndex]
                            } else "Loading..."
                            Text(maasam, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Telugu Lunar Month", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.prevMaasam() }) {
                            Icon(Icons.Rounded.ChevronLeft, "Prev")
                        }
                        IconButton(onClick = { viewModel.nextMaasam() }) {
                            Icon(Icons.Rounded.ChevronRight, "Next")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (uiState.error != null) {
                    Text(uiState.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                } else {
                    LunarCalendarGrid(
                        days = uiState.lunarDays,
                        onDayClick = onDayClick
                    )
                }
            }
        }
    }
}
