package com.example.clinicqueue.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class PatientWithDoctorRow(
    @Embedded val patient: PatientEntity,
    @ColumnInfo(name = "doctor_first_name") val doctorFirstName: String,
    @ColumnInfo(name = "doctor_last_name") val doctorLastName: String,
    @ColumnInfo(name = "room_number") val roomNumber: String
)
