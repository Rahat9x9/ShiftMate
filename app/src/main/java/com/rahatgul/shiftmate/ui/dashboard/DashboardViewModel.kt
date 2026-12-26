package com.rahatgul.shiftmate.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.model.ShiftStatus
import com.rahatgul.shiftmate.data.repository.AuthRepository
import com.rahatgul.shiftmate.data.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DashboardUiState(
    val officerName: String = "",
    val isLoading: Boolean = true,
    val currentShift: Shift? = null,   // checked in right now
    val nextShift: Shift? = null,      // next upcoming shift
    val todaysShifts: List<Shift> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            _uiState.update { it.copy(officerName = user.name) }

            shiftRepository.observeOfficerShifts(user.uid).collect { shifts ->
                val now = System.currentTimeMillis()
                val (dayStart, dayEnd) = todayRange()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentShift = shifts.firstOrNull { s -> s.isCheckedIn },
                        nextShift = shifts.firstOrNull { s ->
                            s.status == ShiftStatus.SCHEDULED && s.endTime > now
                        },
                        todaysShifts = shifts.filter { s ->
                            s.startTime < dayEnd && s.endTime > dayStart
                        }
                    )
                }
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
