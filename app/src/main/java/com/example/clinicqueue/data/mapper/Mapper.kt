package com.example.clinicqueue.data.mapper

import com.example.clinicqueue.data.local.entity.DoctorEntity
import com.example.clinicqueue.data.local.entity.PatientEntity
import com.example.clinicqueue.data.local.entity.PatientWithDoctorRow
import com.example.clinicqueue.domain.model.Doctor
import com.example.clinicqueue.domain.model.DoctorBrief
import com.example.clinicqueue.domain.model.Patient
import com.example.clinicqueue.domain.model.QueueStatus

fun DoctorEntity.toDomain() = Doctor(
    id = id,
    firstName = firstName,
    lastName = lastName,
    speciality = speciality,
    roomNumber = roomNumber,
    isActive = isActive
)

fun Doctor.toEntity() = DoctorEntity(
    id = id,
    firstName = firstName,
    lastName = lastName,
    speciality = speciality,
    roomNumber = roomNumber,
    isActive = isActive
)

fun PatientWithDoctorRow.toDomain(): Patient {
    val statusEnum = try {
        QueueStatus.valueOf(patient.status)
    } catch (e: Exception) {
        QueueStatus.WAITING
    }

    return Patient(
        id = patient.id,
        firstName = patient.firstName,
        lastName = patient.lastName,
        arrivalTime = patient.arrivalTime,
        ticketNumber = patient.ticketNumber,
        status = statusEnum,
        doctor = DoctorBrief(
            id = patient.doctorId,
            fullName = "$doctorLastName $doctorFirstName",
            room = roomNumber
        ),
        note = patient.note
    )
}
