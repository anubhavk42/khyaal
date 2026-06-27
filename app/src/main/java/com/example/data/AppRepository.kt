package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class AppRepository(private val appDao: AppDao) {

    val parent: Flow<Parent?> = appDao.getParentFlow()
    val familyMembers: Flow<List<FamilyMember>> = appDao.getFamilyMembers()
    val medications: Flow<List<Medication>> = appDao.getMedications()
    val medicationLogs: Flow<List<MedicationLog>> = appDao.getMedicationLogs()
    val doctors: Flow<List<Doctor>> = appDao.getDoctors()
    val timelineEntries: Flow<List<TimelineEntry>> = appDao.getTimelineEntries()
    val vitalsReadings: Flow<List<VitalsReading>> = appDao.getVitalsReadings()

    suspend fun getParent(): Parent? = appDao.getParent()

    suspend fun saveParent(parent: Parent) {
        appDao.insertParent(parent)
    }

    suspend fun addFamilyMember(member: FamilyMember) {
        appDao.insertFamilyMember(member)
    }

    suspend fun deleteFamilyMember(member: FamilyMember) {
        appDao.deleteFamilyMember(member)
    }

    suspend fun addMedication(medication: Medication): Long {
        return appDao.insertMedication(medication)
    }

    suspend fun deleteMedication(medication: Medication) {
        appDao.deleteMedication(medication)
    }

    suspend fun addMedicationLog(log: MedicationLog): Long {
        return appDao.insertMedicationLog(log)
    }

    suspend fun updateMedicationLog(log: MedicationLog) {
        appDao.updateMedicationLog(log)
    }

    fun getMedicationLogsForDay(start: Long, end: Long): Flow<List<MedicationLog>> {
        return appDao.getMedicationLogsForDay(start, end)
    }

    suspend fun addDoctor(doctor: Doctor) {
        appDao.insertDoctor(doctor)
    }

    suspend fun deleteDoctor(doctor: Doctor) {
        appDao.deleteDoctor(doctor)
    }

    suspend fun addTimelineEntry(entry: TimelineEntry): Long {
        return appDao.insertTimelineEntry(entry)
    }

    suspend fun deleteTimelineEntriesByTitle(title: String) {
        appDao.deleteTimelineEntriesByTitle(title)
    }

    suspend fun deleteTimelineEntry(entry: TimelineEntry) {
        appDao.deleteTimelineEntry(entry)
    }

    suspend fun addVitalsReading(reading: VitalsReading): Long {
        return appDao.insertVitalsReading(reading)
    }

    suspend fun deleteVitalsReading(reading: VitalsReading) {
        appDao.deleteVitalsReading(reading)
    }

    suspend fun checkAndSeedDatabase() {
        val existingParent = appDao.getParent()
        if (existingParent == null) {
            // 1. Seed Parent Profile
            val seedParent = Parent(
                name = "Rajesh Khanna",
                photoUri = "https://lh3.googleusercontent.com/aida-public/AB6AXuB1yEFAcTKq9PRrnup1Hu7KlQsCa8U4I09aIcTp3cJgRntku2jD_X_pz8shkqwNzmHKp6a8czoXwYMcM4ylbZjnyPzHfSv-D6OVEpG_R4Ac_ue4UWHdrPGNKzbXV2yR7oYbzieCoassgLzPiHbRovUuBAzSAUqzDwMl5Pcy9TYeb04Gh4jNjpX3ElEsxQy4wXOXRZXq8nDN5J6MXH8AAjVEQmNysu6h73ftcKqrWQCZV_hFqbNSThAHcGeKdfzbJ9V4u6NmNdOskf4I",
                relationship = "Son"
            )
            appDao.insertParent(seedParent)

            // 2. Seed Family Members (Owner, Editor, Viewer)
            appDao.insertFamilyMember(
                FamilyMember(
                    name = "Anil S.",
                    role = "OWNER",
                    relationship = "Son",
                    photoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAO-LEm_dJEdZUl3xetvmft3nD9r4aleYNTDUTLZVLgajKP4y93iIw1Rzy2dZIaNT2jfFOyKBlI-yseLmLh5np7iUOvOTS-p-TZmm3sCVpyNyP56uIPtVSOko0OZu3o5ltFWyUjo6-UfAeGSdJQhoKq39qbu6Xio63SG8p8eugQqBbITHYe-bsspXyW5APzTxzsy53UaYzIhfqXvb3s2CdPtBmkEaSWJQBZzgRX41OraQtefcTgOfKFFj4TvFUyWaTuNIw9GXuU0IsK"
                )
            )
            appDao.insertFamilyMember(
                FamilyMember(
                    name = "Megha R.",
                    role = "EDITOR",
                    relationship = "Daughter",
                    photoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBvgkIZxZXEqm-SNBgc9H86is66j0tc9HP8Q8UiPsUHTdHni2D3K0WHeVfs8DjwMXcl8iCbJYbusr-EP_QhYQ8TOgKJdilK4vOqnEfkzfahoGQEXw1tQ4q1tHH1ZcY9gbpV9dT2ilOAhGGCziTJdcQ3AUIjsTwOX4EmvIbkMkFSN8v-FOj72RWfX2qfbEz0hmDjjaZF1kUeq3Ap3RmV994YduPertEzZPmUjEMUwJE21QM6uhIUOMMx1CcIDcs-k0zziRfliXG7le4q"
                )
            )
            appDao.insertFamilyMember(
                FamilyMember(
                    name = "Rahul K. (You)",
                    role = "VIEWER",
                    relationship = "Son",
                    photoUrl = null
                )
            )

            // 3. Seed Doctors
            appDao.insertDoctor(
                Doctor(
                    name = "Dr. Sarah Chen",
                    specialty = "Cardiologist",
                    phone = "+91 98765 43210",
                    nextAppointmentDate = "Tomorrow, 10:30 AM"
                )
            )
            appDao.insertDoctor(
                Doctor(
                    name = "Dr. James Wilson",
                    specialty = "General Practitioner",
                    phone = "+91 91234 56789",
                    nextAppointmentDate = "Nov 04, 2026 11:30 AM"
                )
            )
            appDao.insertDoctor(
                Doctor(
                    name = "Elena Rodriguez",
                    specialty = "Physiotherapist",
                    phone = "+91 92233 44556",
                    nextAppointmentDate = "Needs Scheduling"
                )
            )

            // 4. Seed Medications
            val med1Id = appDao.insertMedication(
                Medication(
                    name = "Amlodipine",
                    dosage = "1 Tablet",
                    frequency = "Once daily (Morning)",
                    times = "08:00",
                    prescribingDoctor = "Dr. Sarah Chen",
                    startDate = "Oct 12, 2023"
                )
            )
            val med2Id = appDao.insertMedication(
                Medication(
                    name = "Multivitamin",
                    dosage = "1 Capsule",
                    frequency = "Once daily (Morning)",
                    times = "10:00",
                    prescribingDoctor = "Dr. James Wilson",
                    startDate = "Nov 04, 2023"
                )
            )
            val med3Id = appDao.insertMedication(
                Medication(
                    name = "Metformin",
                    dosage = "500mg Tablet",
                    frequency = "Twice daily after meals",
                    times = "13:00,20:00",
                    prescribingDoctor = "Dr. Sarah Chen",
                    startDate = "Oct 24, 2023"
                )
            )
            val med4Id = appDao.insertMedication(
                Medication(
                    name = "Atorvastatin",
                    dosage = "1 Tablet",
                    frequency = "Before bed",
                    times = "21:00",
                    prescribingDoctor = "Dr. James Wilson",
                    startDate = "Nov 04, 2023"
                )
            )

            // 5. Seed Medication Logs for Today
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val midnight = calendar.timeInMillis

            // Log: Amlodipine at 8:00 AM (Taken)
            appDao.insertMedicationLog(
                MedicationLog(
                    medicationId = med1Id,
                    scheduledTime = "08:00",
                    status = "TAKEN",
                    timestamp = midnight + (8 * 60 * 60 * 1000)
                )
            )
            // Log: Multivitamin at 10:00 AM (Taken)
            appDao.insertMedicationLog(
                MedicationLog(
                    medicationId = med2Id,
                    scheduledTime = "10:00",
                    status = "TAKEN",
                    timestamp = midnight + (10 * 60 * 60 * 1000)
                )
            )
            // Log: Metformin at 1:00 PM (Pending)
            appDao.insertMedicationLog(
                MedicationLog(
                    medicationId = med3Id,
                    scheduledTime = "13:00",
                    status = "PENDING",
                    timestamp = midnight + (13 * 60 * 60 * 1000)
                )
            )
            // Log: Atorvastatin at 9:00 PM (Pending)
            appDao.insertMedicationLog(
                MedicationLog(
                    medicationId = med4Id,
                    scheduledTime = "21:00",
                    status = "PENDING",
                    timestamp = midnight + (21 * 60 * 60 * 1000)
                )
            )

            // 6. Seed Timeline Entries (Newest First)
            val now = System.currentTimeMillis()
            appDao.insertTimelineEntry(
                TimelineEntry(
                    timestamp = now - (1 * 60 * 60 * 1000), // 1 hour ago
                    title = "Morning BP recorded: 124/80",
                    description = "Vitals check completed by Caregiver Sarah. All values are within steady limits.",
                    category = "VITALS",
                    colorHex = "#3f6744" // Sage Green
                )
            )
            appDao.insertTimelineEntry(
                TimelineEntry(
                    timestamp = now - (3 * 60 * 60 * 1000), // 3 hours ago
                    title = "Morning Medications Confirmed",
                    description = "Rajesh Khanna successfully took Amlodipine and Multivitamin. Handled by Megha R.",
                    category = "MEDICATION",
                    colorHex = "#7ba67e" // Light Sage
                )
            )
            appDao.insertTimelineEntry(
                TimelineEntry(
                    timestamp = now - (12 * 60 * 60 * 1000), // 12 hours ago
                    title = "Physiotherapy Session Scheduled",
                    description = "Physiotherapy booked with Elena Rodriguez for Nov 06, 2026. General mobility & core strength exercises.",
                    category = "APPOINTMENT",
                    colorHex = "#9f402d" // Terracotta
                )
            )
            appDao.insertTimelineEntry(
                TimelineEntry(
                    timestamp = now - (24 * 60 * 60 * 1000), // 1 day ago
                    title = "Family Sunday Catch-up Call",
                    description = "Rajesh Khanna had a delightful video call with Megha, Anil, and grandchildren. He was smiling and shared stories from Lucknow.",
                    category = "FAMILY",
                    colorHex = "#9f402d" // Terracotta Accent
                )
            )

            // 7. Seed Vitals Readings (Newest First)
            appDao.insertVitalsReading(
                VitalsReading(
                    type = "Blood Pressure",
                    value = "124/80 mmHg",
                    timestamp = now - (1 * 60 * 60 * 1000)
                )
            )
            appDao.insertVitalsReading(
                VitalsReading(
                    type = "Heart Rate",
                    value = "72 bpm",
                    timestamp = now - (1 * 60 * 60 * 1000)
                )
            )
            appDao.insertVitalsReading(
                VitalsReading(
                    type = "Blood Pressure",
                    value = "122/80 mmHg",
                    timestamp = now - (25 * 60 * 60 * 1000)
                )
            )
            appDao.insertVitalsReading(
                VitalsReading(
                    type = "Heart Rate",
                    value = "70 bpm",
                    timestamp = now - (25 * 60 * 60 * 1000)
                )
            )
        }
    }
}
