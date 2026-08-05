package com.android.finance.calendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.finance.calendar.data.repository.CalendarRepository
import com.android.finance.calendar.domain.models.LunarDay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalendarUiState(
    val lunarDays: List<LunarDay> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val maasamOffset: Int = 0
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CalendarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState

    init {
        loadMaasam(0)
    }

    fun loadMaasam(offset: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, maasamOffset = offset)
            try {
                val days = repository.getLunarMonth(offset)
                _uiState.value = _uiState.value.copy(lunarDays = days, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.localizedMessage)
            }
        }
    }
    
    fun nextMaasam() {
        loadMaasam(_uiState.value.maasamOffset + 1)
    }

    fun prevMaasam() {
        loadMaasam(_uiState.value.maasamOffset - 1)
    }
}
