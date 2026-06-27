package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity(tableName = "parent")
data class Parent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val photoUri: String? = null,
    val relationship: String
)

@Entity(tableName = "family_members")
data class FamilyMember(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // OWNER, EDITOR, VIEWER
    val relationship: String,
    val photoUrl: String? = null
)

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val frequency: String,
    val times: String, // Comma-separated times (e.g. "08:00,13:00,21:00")
    val prescribingDoctor: String,
    val startDate: String
)

@Entity(tableName = "medication_logs")
data class MedicationLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationId: Long,
    val scheduledTime: String, // "08:00"
    val status: String, // "TAKEN", "MISSED", "PENDING"
    val timestamp: Long // Date timestamp (e.g., today at midnight + scheduled time millis, or log timestamp)
)

@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val specialty: String,
    val phone: String,
    val nextAppointmentDate: String? = null // "YYYY-MM-DD HH:MM" or similar
)

@Entity(tableName = "timeline_entries")
data class TimelineEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val title: String,
    val description: String,
    val category: String, // "MEDICATION", "APPOINTMENT", "VITALS", "FAMILY"
    val colorHex: String // Terracotta / Sage / Blue / etc.
)

@Entity(tableName = "vitals_readings")
data class VitalsReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "Blood Pressure", "Heart Rate", "Blood Sugar", "Weight"
    val value: String, // "124/80", "72 bpm", "110 mg/dL"
    val timestamp: Long
)
