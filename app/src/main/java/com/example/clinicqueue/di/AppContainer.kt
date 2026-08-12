package com.example.clinicqueue.di

import android.content.Context
import androidx.room.Room
import com.example.clinicqueue.data.local.AppDatabase
import com.example.clinicqueue.data.repository.DoctorRepositoryImpl
import com.example.clinicqueue.data.repository.PatientRepositoryImpl
import com.example.clinicqueue.domain.repository.DoctorRepository
import com.example.clinicqueue.domain.repository.PatientRepository

class AppContainer(private val context: Context) {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "clinic_queue_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    val settingsDataStore: com.example.clinicqueue.data.prefs.SettingsDataStore by lazy {
        com.example.clinicqueue.data.prefs.SettingsDataStore(context)
    }

    val doctorRepository: DoctorRepository by lazy {
        DoctorRepositoryImpl(database.doctorDao())
    }

    val patientRepository: PatientRepository by lazy {
        PatientRepositoryImpl(database)
    }
}
