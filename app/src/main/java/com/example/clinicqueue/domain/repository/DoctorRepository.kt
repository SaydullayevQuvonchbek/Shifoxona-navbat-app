package com.example.clinicqueue.domain.repository

import com.example.clinicqueue.domain.model.Doctor
import kotlinx.coroutines.flow.Flow

interface DoctorRepository {
    fun observeAll(): Flow<List<Doctor>>
    fun observeActive(): Flow<List<Doctor>>
    suspend fun addDoctor(doctor: Doctor): Long
    suspend fun updateDoctor(doctor: Doctor)
    suspend fun deleteDoctor(doctor: Doctor)
    suspend fun getDoctorById(id: Long): Doctor?
}
