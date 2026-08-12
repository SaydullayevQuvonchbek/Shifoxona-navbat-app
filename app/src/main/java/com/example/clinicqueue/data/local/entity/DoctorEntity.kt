package com.example.clinicqueue.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "doctors",
    indices = [Index(value = ["first_name", "last_name"], unique = true)]
)
data class DoctorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    @ColumnInfo(name = "speciality") val speciality: String,
    @ColumnInfo(name = "room_number") val roomNumber: String,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)
