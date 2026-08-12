package com.example.clinicqueue.domain.repository

import com.example.clinicqueue.domain.model.Patient
import com.example.clinicqueue.domain.model.SortOption
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun observeQueue(sortOption: SortOption, from: Long, to: Long): Flow<List<Patient>>
    suspend fun addPatientTransactional(
        firstName: String, 
        lastName: String, 
        doctorId: Long, 
        arrivalTime: Long,
        note: String?
    ): Long
    suspend fun updatePatientStatus(patientId: Long, newStatus: String)
    suspend fun deletePatient(patientId: Long)
}
