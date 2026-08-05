package com.android.finance.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.android.finance.calendar.domain.models.LunarDay
import com.android.finance.calendar.ui.CalendarViewModel
import com.android.finance.calendar.ui.screens.LunarCalendarScreen
import com.android.finance.calendar.ui.screens.LunarDetailScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeluguCalendarActivity : ComponentActivity() {

    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selectedDay by remember { mutableStateOf<LunarDay?>(null) }
            
            if (selectedDay == null) {
                LunarCalendarScreen(
                    viewModel = viewModel,
                    onDayClick = { selectedDay = it },
                    onBack = { finish() }
                )
            } else {
                LunarDetailScreen(
                    day = selectedDay!!,
                    onBack = { selectedDay = null }
                )
            }
        }
    }
}
