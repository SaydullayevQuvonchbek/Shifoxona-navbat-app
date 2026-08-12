package com.example.clinicqueue.data.repository

import androidx.room.withTransaction
import com.example.clinicqueue.data.local.AppDatabase
import com.example.clinicqueue.data.local.entity.PatientEntity
import com.example.clinicqueue.data.mapper.toDomain
import com.example.clinicqueue.domain.model.Patient
import com.example.clinicqueue.domain.model.SortOption
import com.example.clinicqueue.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class PatientRepositoryImpl(
    private val db: AppDatabase
) : PatientRepository {

    private val patientDao = db.patientDao()

    override fun observeQueue(sortOption: SortOption, from: Long, to: Long): Flow<List<Patient>> {
        val flow = when (sortOption) {
            SortOption.ARRIVAL_TIME_ASC -> patientDao.observeByArrivalAsc(from, to)
            SortOption.ARRIVAL_TIME_DESC -> patientDao.observeByArrivalDesc(from, to)
            SortOption.PATIENT_NAME_ASC -> patientDao.observeByPatientNameAsc(from, to)
            SortOption.PATIENT_NAME_DESC -> patientDao.observeByPatientNameDesc(from, to)
            SortOption.DOCTOR_NAME_ASC -> patientDao.observeByDoctorNameAsc(from, to)
            SortOption.DOCTOR_NAME_DESC -> patientDao.observeByDoctorNameDesc(from, to)
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addPatientTransactional(
        firstName: String,
        lastName: String,
        doctorId: Long,
        arrivalTime: Long,
        note: String?
    ): Long {
        return db.withTransaction {
            // Find start and end of day in the default timezone
            val zdt = Instant.ofEpochMilli(arrivalTime).atZone(ZoneId.systemDefault())
            val startOfDay = zdt.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val endOfDay = zdt.toLocalDate().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

            val ticket = patientDao.nextTicketNumber(startOfDay, endOfDay)

            val newPatient = PatientEntity(
                firstName = firstName,
                lastName = lastName,
                doctorId = doctorId,
                arrivalTime = arrivalTime,
                ticketNumber = ticket,
                note = note
            )
            patientDao.insert(newPatient)
        }
    }

    override suspend fun updatePatientStatus(patientId: Long, newStatus: String) {
        patientDao.getById(patientId)?.let {
            patientDao.update(it.copy(status = newStatus))
        }
    }

    override suspend fun deletePatient(patientId: Long) {
        patientDao.getById(patientId)?.let {
            patientDao.delete(it)
        }
    }
}
