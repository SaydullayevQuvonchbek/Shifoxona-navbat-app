package com.example.clinicqueue.domain.model

data class Doctor(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val speciality: String,
    val roomNumber: String,
    val isActive: Boolean
) {
    val fullName: String get() = "$lastName $firstName"
}
