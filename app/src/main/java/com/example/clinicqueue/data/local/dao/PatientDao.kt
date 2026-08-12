package com.example.clinicqueue.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.clinicqueue.data.local.entity.PatientEntity
import com.example.clinicqueue.data.local.entity.PatientWithDoctorRow
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY p.arrival_time ASC
    """)
    fun observeByArrivalAsc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>

    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY p.arrival_time DESC
    """)
    fun observeByArrivalDesc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>

    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY p.last_name COLLATE NOCASE ASC, p.first_name COLLATE NOCASE ASC
    """)
    fun observeByPatientNameAsc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>
    
    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY p.last_name COLLATE NOCASE DESC, p.first_name COLLATE NOCASE DESC
    """)
    fun observeByPatientNameDesc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>

    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY d.last_name COLLATE NOCASE ASC, d.first_name COLLATE NOCASE ASC,
                 p.arrival_time ASC
    """)
    fun observeByDoctorNameAsc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>
    
    @Query("""
        SELECT p.*, d.first_name AS doctor_first_name,
               d.last_name AS doctor_last_name, d.room_number
        FROM patients p INNER JOIN doctors d ON p.doctor_id = d.id
        WHERE p.arrival_time BETWEEN :from AND :to
        ORDER BY d.last_name COLLATE NOCASE DESC, d.first_name COLLATE NOCASE DESC,
                 p.arrival_time ASC
    """)
    fun observeByDoctorNameDesc(from: Long, to: Long): Flow<List<PatientWithDoctorRow>>

    @Query("SELECT COALESCE(MAX(ticket_number), 0) + 1 FROM patients WHERE arrival_time BETWEEN :from AND :to")
    suspend fun nextTicketNumber(from: Long, to: Long): Int

    @Insert
    suspend fun insert(patient: PatientEntity): Long

    @Update
    suspend fun update(patient: PatientEntity)

    @Delete
    suspend fun delete(patient: PatientEntity)
    
    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getById(id: Long): PatientEntity?
}
