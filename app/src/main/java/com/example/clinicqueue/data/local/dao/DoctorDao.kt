package com.example.clinicqueue.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.clinicqueue.data.local.entity.DoctorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoctorDao {
    @Query("SELECT * FROM doctors ORDER BY last_name ASC, first_name ASC")
    fun observeAll(): Flow<List<DoctorEntity>>

    @Query("SELECT * FROM doctors WHERE is_active = 1 ORDER BY last_name ASC, first_name ASC")
    fun observeActive(): Flow<List<DoctorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doctor: DoctorEntity): Long

    @Update
    suspend fun update(doctor: DoctorEntity)

    @Delete
    suspend fun delete(doctor: DoctorEntity)
    
    @Query("SELECT * FROM doctors WHERE id = :id")
    suspend fun getById(id: Long): DoctorEntity?
}
