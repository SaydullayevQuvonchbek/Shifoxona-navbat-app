package com.example.clinicqueue.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clinicqueue.data.prefs.SettingsDataStore
import com.example.clinicqueue.domain.model.Patient
import com.example.clinicqueue.domain.model.QueueStatus
import com.example.clinicqueue.domain.model.SortOption
import com.example.clinicqueue.domain.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

sealed interface QueueUiState {
    object Loading : QueueUiState
    object Empty : QueueUiState
    data class Success(val patients: List<Patient>, val sort: SortOption) : QueueUiState
    data class Error(val message: String) : QueueUiState
}

class QueueViewModel(
    private val patientRepository: PatientRepository,
    private val settings: SettingsDataStore
) : ViewModel() {

    private val sortOption = MutableStateFlow(SortOption.ARRIVAL_TIME_ASC)
    private val selectedDate = MutableStateFlow(LocalDate.now())

    init {
        viewModelScope.launch {
            settings.sortOptionFlow.collect { option ->
                sortOption.value = option
            }
        }
    }

    val uiState: StateFlow<QueueUiState> = combine(sortOption, selectedDate) { sort, date ->
        sort to date
    }.flatMapLatest { (sort, date) ->
        val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
        
        patientRepository.observeQueue(sort, startOfDay, endOfDay)
            .combine(sortOption) { list, currentSort ->
                if (list.isEmpty()) QueueUiState.Empty
                else QueueUiState.Success(list, currentSort)
            }
    }
    .catch { emit(QueueUiState.Error(it.message ?: "Noma'lum xatolik")) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueueUiState.Loading)

    fun onSortSelected(option: SortOption) {
        viewModelScope.launch {
            settings.saveSort(option)
        }
    }

    fun updateStatus(patient: Patient, newStatus: QueueStatus) {
        viewModelScope.launch {
            patientRepository.updatePatientStatus(patient.id, newStatus.name)
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            patientRepository.deletePatient(patient.id)
        }
    }
}
