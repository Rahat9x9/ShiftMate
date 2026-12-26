package com.rahatgul.shiftmate.ui.patrol

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolScan
import com.rahatgul.shiftmate.data.model.ScanMethod
import com.rahatgul.shiftmate.data.repository.AuthRepository
import com.rahatgul.shiftmate.data.repository.PatrolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatrolUiState(
    val checkpoints: List<PatrolCheckpoint> = emptyList(),
    val recentScans: List<PatrolScan> = emptyList(),
    val manualCode: String = "",
    val message: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class PatrolViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val patrolRepository: PatrolRepository
) : ViewModel() {

    private val shiftId: String = savedStateHandle["shiftId"] ?: ""
    private val siteName: String = savedStateHandle["siteName"] ?: ""

    private val _uiState = MutableStateFlow(PatrolUiState())
    val uiState: StateFlow<PatrolUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            patrolRepository.observeCheckpoints(siteName).collect { list ->
                _uiState.update { it.copy(checkpoints = list) }
            }
        }
        viewModelScope.launch {
            patrolRepository.observeScans(shiftId).collect { list ->
                _uiState.update { it.copy(recentScans = list) }
            }
        }
    }

    fun onManualCodeChange(value: String) =
        _uiState.update { it.copy(manualCode = value, errorMessage = null) }

    /** Called by the QR scanner (CameraX + ML Kit) or NFC reader. */
    fun onCodeScanned(rawCode: String, method: ScanMethod) =
        record(rawCode, method)

    fun submitManualCode() =
        record(_uiState.value.manualCode, ScanMethod.MANUAL_CODE)

    private fun record(rawCode: String, method: ScanMethod) {
        if (rawCode.isBlank()) return
        viewModelScope.launch {
            val user = authRepository.currentUser()
            val checkpoint = patrolRepository.recordScan(
                rawCode = rawCode,
                method = method,
                officerId = user?.uid ?: "",
                shiftId = shiftId,
                lat = null, lng = null // Fused Location in full build
            )
            _uiState.update {
                if (checkpoint != null) it.copy(
                    manualCode = "",
                    errorMessage = null,
                    message = "Patrol recorded: ${checkpoint.label}. " +
                        "Saved on phone; syncs automatically."
                ) else it.copy(
                    errorMessage = "Checkpoint not recognised. " +
                        "Check the code and try again."
                )
            }
        }
    }
}
