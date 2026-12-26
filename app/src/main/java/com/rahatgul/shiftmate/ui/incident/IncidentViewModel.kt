package com.rahatgul.shiftmate.ui.incident

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.model.IncidentType
import com.rahatgul.shiftmate.data.model.Severity
import com.rahatgul.shiftmate.data.repository.AuthRepository
import com.rahatgul.shiftmate.data.repository.IncidentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IncidentUiState(
    val type: IncidentType = IncidentType.SUSPICIOUS_ACTIVITY,
    val severity: Severity = Severity.MEDIUM,
    val description: String = "",
    val localPhotoPath: String? = null,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class IncidentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val shiftId: String = savedStateHandle["shiftId"] ?: ""

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState.asStateFlow()

    fun onTypeChange(type: IncidentType) = _uiState.update { it.copy(type = type) }
    fun onSeverityChange(severity: Severity) =
        _uiState.update { it.copy(severity = severity) }
    fun onDescriptionChange(value: String) =
        _uiState.update { it.copy(description = value, errorMessage = null) }
    fun onPhotoAttached(path: String) =
        _uiState.update { it.copy(localPhotoPath = path) }

    fun submit() {
        val state = _uiState.value
        if (state.description.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Describe what happened before submitting.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val user = authRepository.currentUser()
            incidentRepository.submitIncident(
                Incident(
                    officerId = user?.uid ?: "",
                    officerName = user?.name ?: "",
                    shiftId = shiftId,
                    type = state.type,
                    severity = state.severity,
                    description = state.description.trim(),
                    localPhotoPath = state.localPhotoPath
                )
            )
            // Saved locally even with no signal; upload happens in background.
            _uiState.update { it.copy(isSubmitting = false, submitted = true) }
        }
    }
}
