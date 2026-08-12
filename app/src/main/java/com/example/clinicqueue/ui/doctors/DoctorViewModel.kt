package com.example.clinicqueue.ui.doctors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clinicqueue.domain.model.Doctor
import com.example.clinicqueue.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DoctorViewModel(
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    val doctors: StateFlow<List<Doctor>> = doctorRepository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addDoctor(firstName: String, lastName: String, speciality: String, roomNumber: String) {
        viewModelScope.launch {
            val doc = Doctor(
                id = 0,
                firstName = firstName,
                lastName = lastName,
                speciality = speciality,
                roomNumber = roomNumber,
                isActive = true
            )
            doctorRepository.addDoctor(doc)
        }
    }
    
    fun deleteDoctor(doctor: Doctor) {
        viewModelScope.launch {
            try {
                doctorRepository.deleteDoctor(doctor)
            } catch (e: Exception) {
                // SQLiteConstraintException if patients exist for this doctor (Foreign Key RESTRICT)
                // We will handle this in UI layer via event channel in a real app, 
                // but for MVP, we just catch to avoid crash.
            }
        }
    }
}
