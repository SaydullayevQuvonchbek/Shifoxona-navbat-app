package com.example.clinicqueue.ui.queue

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.clinicqueue.databinding.ItemPatientBinding
import com.example.clinicqueue.domain.model.Patient
import com.example.clinicqueue.domain.model.QueueStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class PatientAdapter(
    private val onStatusClick: (Patient) -> Unit,
    private val onLongClick: (Patient) -> Unit
) : ListAdapter<Patient, PatientAdapter.PatientViewHolder>(PatientDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val binding = ItemPatientBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PatientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PatientViewHolder(private val binding: ItemPatientBinding) : RecyclerView.ViewHolder(binding.root) {
        private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        fun bind(patient: Patient) {
            binding.tvTicket.text = patient.ticketNumber.toString()
            binding.tvPatientName.text = patient.fullName
            
            val zdt = Instant.ofEpochMilli(patient.arrivalTime).atZone(ZoneId.systemDefault())
            binding.tvTime.text = zdt.format(timeFormatter)
            
            binding.tvDoctor.text = "${patient.doctor.fullName} — ${patient.doctor.room}-xona"
            binding.tvStatus.setText(patient.status.labelRes)
            
            val colorString = when (patient.status) {
                QueueStatus.WAITING -> "#F9A825"
                QueueStatus.IN_PROGRESS -> "#1565C0"
                QueueStatus.COMPLETED -> "#2E7D32"
                QueueStatus.NO_SHOW -> "#C62828"
            }
            binding.tvStatus.setBackgroundColor(Color.parseColor(colorString))
            
            binding.tvStatus.setOnClickListener { onStatusClick(patient) }
            binding.root.setOnLongClickListener { 
                onLongClick(patient)
                true 
            }
        }
    }

    class PatientDiffCallback : DiffUtil.ItemCallback<Patient>() {
        override fun areItemsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem == newItem
        }
    }
}
