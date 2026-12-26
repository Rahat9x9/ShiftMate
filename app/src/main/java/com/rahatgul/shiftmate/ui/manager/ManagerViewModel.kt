package com.rahatgul.shiftmate.ui.manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.repository.IncidentRepository
import com.rahatgul.shiftmate.data.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class ManagerUiState(
    val isLoading: Boolean = true,
    val onSiteNow: List<Shift> = emptyList(),
    val todaysShifts: List<Shift> = emptyList(),
    val latestIncidents: List<Incident> = emptyList()
)

/**
 * Manager overview. Everything updates in real time from Firestore,
 * replacing the "scroll the group chat to see who is on site" workflow.
 */
@HiltViewModel
class ManagerViewModel @Inject constructor(
    private val shiftRepository: ShiftRepository,
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManagerUiState())
    val uiState: StateFlow<ManagerUiState> = _uiState.asStateFlow()

    init {
        val (dayStart, dayEnd) = todayRange()

        viewModelScope.launch {
            shiftRepository.observeTodayShifts(dayStart, dayEnd).collect { shifts ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        onSiteNow = shifts.filter { s -> s.isCheckedIn },
                        todaysShifts = shifts
                    )
                }
            }
        }
        viewModelScope.launch {
            incidentRepository.observeIncidents().collect { incidents ->
                _uiState.update { it.copy(latestIncidents = incidents.take(10)) }
            }
        }
    }

    private fun todayRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        return start to start + 24 * 60 * 60 * 1000L
    }
}
