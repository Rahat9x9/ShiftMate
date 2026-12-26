package com.rahatgul.shiftmate.ui.shifts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.repository.AuthRepository
import com.rahatgul.shiftmate.data.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ShiftsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    /** All of the officer's shifts, soonest first, updating in real time. */
    val shifts: StateFlow<List<Shift>> = flow {
        val user = authRepository.currentUser()
        if (user == null) emit(emptyList())
        else shiftRepository.observeOfficerShifts(user.uid).collect { emit(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
