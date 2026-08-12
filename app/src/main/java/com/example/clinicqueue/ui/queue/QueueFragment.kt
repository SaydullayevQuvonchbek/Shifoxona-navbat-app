package com.example.clinicqueue.ui.queue

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.clinicqueue.ClinicQueueApp
import com.example.clinicqueue.R
import com.example.clinicqueue.databinding.BottomSheetSortBinding
import com.example.clinicqueue.databinding.FragmentQueueBinding
import com.example.clinicqueue.domain.model.QueueStatus
import com.example.clinicqueue.domain.model.SortOption
import com.example.clinicqueue.util.ViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class QueueFragment : Fragment() {

    private var _binding: FragmentQueueBinding? = null
    private val binding get() = _binding!!

    private val viewModel: QueueViewModel by viewModels {
        ViewModelFactory((requireActivity().application as ClinicQueueApp))
    }

    private lateinit var adapter: PatientAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQueueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PatientAdapter(
            onStatusClick = { patient ->
                showStatusDialog(patient)
            },
            onLongClick = { patient ->
                showDeleteDialog(patient)
            }
        )
        binding.recyclerViewPatients.adapter = adapter

        binding.fabAddPatient.setOnClickListener {
            findNavController().navigate(R.id.action_queue_to_addEdit)
        }

        binding.chipSort.setOnClickListener {
            showSortBottomSheet()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is QueueUiState.Empty -> {
                            binding.emptyStateLayout.visibility = View.VISIBLE
                            binding.recyclerViewPatients.visibility = View.GONE
                            binding.tvTotalPatients.text = getString(R.string.total_patients, 0)
                        }
                        is QueueUiState.Success -> {
                            binding.emptyStateLayout.visibility = View.GONE
                            binding.recyclerViewPatients.visibility = View.VISIBLE
                            adapter.submitList(state.patients)
                            binding.tvTotalPatients.text = getString(R.string.total_patients, state.patients.size)
                            updateSortChipText(state.sort)
                        }
                        QueueUiState.Loading -> { } // Optional loading spinner
                        is QueueUiState.Error -> { }
                    }
                }
            }
        }
    }

    private fun updateSortChipText(sort: SortOption) {
        val resId = when (sort) {
            SortOption.ARRIVAL_TIME_ASC -> R.string.sort_arrival_asc
            SortOption.ARRIVAL_TIME_DESC -> R.string.sort_arrival_desc
            SortOption.PATIENT_NAME_ASC -> R.string.sort_patient_asc
            SortOption.PATIENT_NAME_DESC -> R.string.sort_patient_desc
            SortOption.DOCTOR_NAME_ASC -> R.string.sort_doctor_asc
            SortOption.DOCTOR_NAME_DESC -> R.string.sort_doctor_desc
        }
        binding.chipSort.setText(resId)
    }

    private fun showSortBottomSheet() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetBinding = BottomSheetSortBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        // Set current selection (we can get it from viewModel if exposed, or just rely on chip text, but simplest is relying on UI click)
        sheetBinding.radioGroupSort.setOnCheckedChangeListener { _, checkedId ->
            val option = when (checkedId) {
                R.id.rbArrivalAsc -> SortOption.ARRIVAL_TIME_ASC
                R.id.rbArrivalDesc -> SortOption.ARRIVAL_TIME_DESC
                R.id.rbPatientAsc -> SortOption.PATIENT_NAME_ASC
                R.id.rbPatientDesc -> SortOption.PATIENT_NAME_DESC
                R.id.rbDoctorAsc -> SortOption.DOCTOR_NAME_ASC
                R.id.rbDoctorDesc -> SortOption.DOCTOR_NAME_DESC
                else -> SortOption.ARRIVAL_TIME_ASC
            }
            viewModel.onSortSelected(option)
            bottomSheet.dismiss()
        }

        bottomSheet.show()
    }

    private fun showStatusDialog(patient: com.example.clinicqueue.domain.model.Patient) {
        val statuses = arrayOf(
            getString(R.string.status_waiting),
            getString(R.string.status_in_progress),
            getString(R.string.status_completed),
            getString(R.string.status_no_show)
        )
        val statusEnums = arrayOf(
            QueueStatus.WAITING,
            QueueStatus.IN_PROGRESS,
            QueueStatus.COMPLETED,
            QueueStatus.NO_SHOW
        )
        
        AlertDialog.Builder(requireContext())
            .setTitle("Holatni o'zgartirish")
            .setItems(statuses) { _, which ->
                viewModel.updateStatus(patient, statusEnums[which])
            }
            .show()
    }

    private fun showDeleteDialog(patient: com.example.clinicqueue.domain.model.Patient) {
        AlertDialog.Builder(requireContext())
            .setTitle("O'chirish")
            .setMessage("${patient.fullName} ni navbatdan o'chirmoqchimisiz?")
            .setPositiveButton("Ha") { _, _ ->
                viewModel.deletePatient(patient)
            }
            .setNegativeButton("Yo'q", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
