package com.example.clinicqueue.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.clinicqueue.ClinicQueueApp
import com.example.clinicqueue.ui.doctors.DoctorViewModel
import com.example.clinicqueue.ui.queue.QueueViewModel
import com.example.clinicqueue.ui.addedit.AddEditPatientViewModel

class ViewModelFactory(private val app: ClinicQueueApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DoctorViewModel::class.java) -> {
                DoctorViewModel(app.container.doctorRepository) as T
            }
            modelClass.isAssignableFrom(QueueViewModel::class.java) -> {
                QueueViewModel(
                    app.container.patientRepository,
                    app.container.settingsDataStore
                ) as T
            }
            modelClass.isAssignableFrom(AddEditPatientViewModel::class.java) -> {
                AddEditPatientViewModel(
                    app.container.patientRepository,
                    app.container.doctorRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
