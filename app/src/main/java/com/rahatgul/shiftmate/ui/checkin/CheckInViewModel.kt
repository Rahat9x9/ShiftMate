package com.rahatgul.shiftmate.ui.checkin

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class CheckInUiState(
    val shift: Shift? = null,
    val isWorking: Boolean = false,
    val done: Boolean = false,
    val message: String? = null
)

/**
 * Check-in / check-out for one shift. Location is captured when
 * permission is granted, but check-in still works without it — the
 * timestamp is the essential record, location is supporting evidence.
 * (The screen requests ACCESS_FINE_LOCATION before calling confirm.)
 */
@HiltViewModel
class CheckInViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val shiftId: String = savedStateHandle["shiftId"] ?: ""

    private val _uiState = MutableStateFlow(CheckInUiState())
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    fun confirmCheckIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val location = lastKnownLocation()
            shiftRepository.checkIn(shiftId, location?.first, location?.second)
            _uiState.update {
                it.copy(
                    isWorking = false, done = true,
                    message = "Checked in. Your manager can now see you are on site."
                )
            }
        }
    }

    fun confirmCheckOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            shiftRepository.checkOut(shiftId)
            _uiState.update {
                it.copy(
                    isWorking = false, done = true,
                    message = "Checked out. Shift complete — thank you."
                )
            }
        }
    }

    @SuppressLint("MissingPermission") // permission requested by the screen
    private suspend fun lastKnownLocation(): Pair<Double, Double>? =
        runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.await()?.let { it.latitude to it.longitude }
        }.getOrNull()
}
