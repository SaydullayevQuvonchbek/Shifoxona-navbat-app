package com.example.clinicqueue.data.repository

import com.example.clinicqueue.data.local.dao.DoctorDao
import com.example.clinicqueue.data.mapper.toDomain
import com.example.clinicqueue.data.mapper.toEntity
import com.example.clinicqueue.domain.model.Doctor
import com.example.clinicqueue.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DoctorRepositoryImpl(
    private val doctorDao: DoctorDao
) : DoctorRepository {
    override fun observeAll(): Flow<List<Doctor>> {
        return doctorDao.observeAll().map { list -> list.map { it.toDomain() } }
    }

    override fun observeActive(): Flow<List<Doctor>> {
        return doctorDao.observeActive().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addDoctor(doctor: Doctor): Long {
        return doctorDao.insert(doctor.toEntity())
    }

    override suspend fun updateDoctor(doctor: Doctor) {
        doctorDao.update(doctor.toEntity())
    }

    override suspend fun deleteDoctor(doctor: Doctor) {
        doctorDao.delete(doctor.toEntity())
    }

    override suspend fun getDoctorById(id: Long): Doctor? {
        return doctorDao.getById(id)?.toDomain()
    }
}
