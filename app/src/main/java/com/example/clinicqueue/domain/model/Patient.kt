package com.example.clinicqueue.domain.model

data class Patient(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val arrivalTime: Long,
    val ticketNumber: Int,
    val status: QueueStatus,
    val doctor: DoctorBrief,
    val note: String? = null
) {
    val fullName: String get() = "$lastName $firstName"
}

data class DoctorBrief(
    val id: Long,
    val fullName: String,
    val room: String
)
