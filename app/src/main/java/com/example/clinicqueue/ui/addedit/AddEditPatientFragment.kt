package com.example.clinicqueue.ui.addedit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.clinicqueue.ClinicQueueApp
import com.example.clinicqueue.R
import com.example.clinicqueue.databinding.FragmentAddEditPatientBinding
import com.example.clinicqueue.domain.model.Doctor
import com.example.clinicqueue.util.ViewModelFactory
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AddEditPatientFragment : Fragment() {

    private var _binding: FragmentAddEditPatientBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddEditPatientViewModel by viewModels {
        ViewModelFactory((requireActivity().application as ClinicQueueApp))
    }

    private var selectedDoctor: Doctor? = null
    private var selectedTimeMillis: Long = System.currentTimeMillis()
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditPatientBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set initial time
        updateTimeText()

        binding.etTime.setOnClickListener {
            showTimePicker()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.doctors.collect { docs ->
                    if (docs.isEmpty()) {
                        binding.autoCompleteDoctor.setText(getString(R.string.doctor_not_found))
                        binding.autoCompleteDoctor.isEnabled = false
                    } else {
                        binding.autoCompleteDoctor.isEnabled = true
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            docs.map { it.fullName }
                        )
                        binding.autoCompleteDoctor.setAdapter(adapter)
                        
                        binding.autoCompleteDoctor.setOnItemClickListener { _, _, position, _ ->
                            selectedDoctor = docs[position]
                        }
                    }
                }
            }
        }

        binding.btnSave.setOnClickListener {
            val lastName = binding.etLastName.text.toString().trim()
            val firstName = binding.etFirstName.text.toString().trim()
            val doc = selectedDoctor
            val note = binding.etNote.text.toString().trim().takeIf { it.isNotBlank() }

            if (lastName.isBlank() || firstName.isBlank()) {
                Toast.makeText(requireContext(), getString(R.string.error_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (doc == null) {
                Toast.makeText(requireContext(), getString(R.string.error_doctor_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.savePatient(firstName, lastName, doc.id, selectedTimeMillis, note)
            findNavController().navigateUp()
        }
    }

    private fun updateTimeText() {
        val zdt = Instant.ofEpochMilli(selectedTimeMillis).atZone(ZoneId.systemDefault())
        binding.etTime.setText(zdt.format(timeFormatter))
    }

    private fun showTimePicker() {
        val zdt = Instant.ofEpochMilli(selectedTimeMillis).atZone(ZoneId.systemDefault())
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(zdt.hour)
            .setMinute(zdt.minute)
            .setTitleText("Vaqtni tanlang")
            .build()
            
        picker.addOnPositiveButtonClickListener {
            val today = java.time.LocalDate.now()
            val newTime = LocalTime.of(picker.hour, picker.minute)
            val newZdt = today.atTime(newTime).atZone(ZoneId.systemDefault())
            selectedTimeMillis = newZdt.toInstant().toEpochMilli()
            updateTimeText()
        }
        
        picker.show(parentFragmentManager, "TIME_PICKER")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
