package com.rahatgul.shiftmate.ui.safety

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.repository.AuthRepository
import com.rahatgul.shiftmate.data.repository.SafetyRepository
import com.rahatgul.shiftmate.domain.LoneWorkerMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SafetyUiState(
    val nextCheck: WelfareCheck? = null,
    val minutesUntilDue: Long? = null,
    val sosSent: Boolean = false,
    /** False = SOS recorded on phone, waiting for signal. Shown honestly. */
    val sosDelivered: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SafetyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val safetyRepository: SafetyRepository
) : ViewModel() {

    private val shiftId: String = savedStateHandle["shiftId"] ?: ""
    private val siteName: String = savedStateHandle["siteName"] ?: ""

    private val _uiState = MutableStateFlow(SafetyUiState())
    val uiState: StateFlow<SafetyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            safetyRepository.observeChecks(shiftId).collect { checks ->
                val next = checks.firstOrNull {
                    it.status.name == "PENDING"
                }
                _uiState.update {
                    it.copy(
                        nextCheck = next,
                        minutesUntilDue = next?.let { c ->
                            LoneWorkerMonitor.minutesUntilDue(
                                c, System.currentTimeMillis()
                            )
                        }
                    )
                }
            }
        }
    }

    fun confirmOk(lat: Double?, lng: Double?) {
        val check = _uiState.value.nextCheck ?: return
        viewModelScope.launch {
            safetyRepository.confirmOk(check, lat, lng)
            _uiState.update { it.copy(message = "Thanks — welfare check confirmed.") }
        }
    }

    fun pressSos(lat: Double?, lng: Double?) {
        viewModelScope.launch {
            val user = authRepository.currentUser()
            val alert = safetyRepository.raiseSos(
                officerId = user?.uid ?: "",
                officerName = user?.name ?: "",
                shiftId = shiftId,
                siteName = siteName,
                lat = lat,
                lng = lng
            )
            _uiState.update {
                it.copy(
                    sosSent = true,
                    // syncPending = recorded offline, sends with signal.
                    sosDelivered = !alert.syncPending,
                    message = if (alert.syncPending)
                        "SOS recorded. No signal — it will send automatically " +
                            "the moment you are back in coverage."
                    else "SOS sent to your manager with your location."
                )
            }
        }
    }
}
