package com.example.clinicqueue.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.clinicqueue.data.local.dao.DoctorDao
import com.example.clinicqueue.data.local.dao.PatientDao
import com.example.clinicqueue.data.local.entity.DoctorEntity
import com.example.clinicqueue.data.local.entity.PatientEntity

@Database(
    entities = [DoctorEntity::class, PatientEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
    abstract fun patientDao(): PatientDao
}
