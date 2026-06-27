package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // Parent
    @Query("SELECT * FROM parent LIMIT 1")
    fun getParentFlow(): Flow<Parent?>

    @Query("SELECT * FROM parent LIMIT 1")
    suspend fun getParent(): Parent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParent(parent: Parent)

    // Family Member
    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun getFamilyMembers(): Flow<List<FamilyMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(member: FamilyMember)

    @Delete
    suspend fun deleteFamilyMember(member: FamilyMember)

    // Medications
    @Query("SELECT * FROM medications ORDER BY id DESC")
    fun getMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: Long): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication): Long

    @Delete
    suspend fun deleteMedication(medication: Medication)

    // Medication Logs
    @Query("SELECT * FROM medication_logs ORDER BY timestamp DESC")
    fun getMedicationLogs(): Flow<List<MedicationLog>>

    @Query("SELECT * FROM medication_logs WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay")
    fun getMedicationLogsForDay(startOfDay: Long, endOfDay: Long): Flow<List<MedicationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicationLog(log: MedicationLog): Long

    @Update
    suspend fun updateMedicationLog(log: MedicationLog)

    // Doctors
    @Query("SELECT * FROM doctors ORDER BY id DESC")
    fun getDoctors(): Flow<List<Doctor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctor(doctor: Doctor)

    @Delete
    suspend fun deleteDoctor(doctor: Doctor)

    // Timeline Entries
    @Query("SELECT * FROM timeline_entries ORDER BY timestamp DESC")
    fun getTimelineEntries(): Flow<List<TimelineEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEntry(entry: TimelineEntry): Long

    @Query("DELETE FROM timeline_entries WHERE title = :title")
    suspend fun deleteTimelineEntriesByTitle(title: String)

    @Delete
    suspend fun deleteTimelineEntry(entry: TimelineEntry)

    // Vitals Readings
    @Query("SELECT * FROM vitals_readings ORDER BY timestamp DESC")
    fun getVitalsReadings(): Flow<List<VitalsReading>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalsReading(reading: VitalsReading): Long

    @Delete
    suspend fun deleteVitalsReading(reading: VitalsReading)
}
