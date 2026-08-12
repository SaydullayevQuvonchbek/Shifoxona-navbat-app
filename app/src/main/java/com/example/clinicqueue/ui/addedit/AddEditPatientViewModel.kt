package com.example.clinicqueue.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clinicqueue.domain.model.Doctor
import com.example.clinicqueue.domain.repository.DoctorRepository
import com.example.clinicqueue.domain.repository.PatientRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddEditPatientViewModel(
    private val patientRepository: PatientRepository,
    doctorRepository: DoctorRepository
) : ViewModel() {

    val doctors: StateFlow<List<Doctor>> = doctorRepository.observeActive()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun savePatient(
        firstName: String,
        lastName: String,
        doctorId: Long,
        arrivalTime: Long,
        note: String?
    ) {
        viewModelScope.launch {
            patientRepository.addPatientTransactional(
                firstName = firstName,
                lastName = lastName,
                doctorId = doctorId,
                arrivalTime = arrivalTime,
                note = note
            )
        }
    }
}
