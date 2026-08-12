package com.example.clinicqueue.ui.doctors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.clinicqueue.ClinicQueueApp
import com.example.clinicqueue.databinding.DialogAddDoctorBinding
import com.example.clinicqueue.databinding.FragmentDoctorListBinding
import com.example.clinicqueue.util.ViewModelFactory
import kotlinx.coroutines.launch

class DoctorListFragment : Fragment() {

    private var _binding: FragmentDoctorListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DoctorViewModel by viewModels {
        ViewModelFactory((requireActivity().application as ClinicQueueApp))
    }

    private lateinit var adapter: DoctorAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDoctorListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = DoctorAdapter { doctor ->
            AlertDialog.Builder(requireContext())
                .setTitle("O'chirish")
                .setMessage("${doctor.fullName} ni o'chirmoqchimisiz?")
                .setPositiveButton("Ha") { _, _ ->
                    viewModel.deleteDoctor(doctor)
                }
                .setNegativeButton("Yo'q", null)
                .show()
        }

        binding.recyclerViewDoctors.adapter = adapter

        binding.fabAddDoctor.setOnClickListener {
            showAddDoctorDialog()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.doctors.collect { doctors ->
                    adapter.submitList(doctors)
                    binding.tvEmpty.visibility = if (doctors.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun showAddDoctorDialog() {
        val dialogBinding = DialogAddDoctorBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val lastName = dialogBinding.etLastName.text.toString().trim()
            val firstName = dialogBinding.etFirstName.text.toString().trim()
            val speciality = dialogBinding.etSpeciality.text.toString().trim()
            val room = dialogBinding.etRoom.text.toString().trim()

            if (lastName.isBlank() || firstName.isBlank() || speciality.isBlank() || room.isBlank()) {
                Toast.makeText(requireContext(), "Barcha maydonlarni to'ldiring", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.addDoctor(firstName, lastName, speciality, room)
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
