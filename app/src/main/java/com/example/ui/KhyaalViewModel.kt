package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiOcrClient
import com.example.api.PrescriptionExtraction
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class KhyaalViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val appDao = database.appDao()
    private val repository = AppRepository(appDao)
    private val preferenceManager = PreferenceManager(application)

    // Data Store preferences
    val isOnboardingCompleted = preferenceManager.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isFamilySetupCompleted = preferenceManager.isFamilySetupCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val userRelationship = preferenceManager.userRelationship
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Son")

    val isDarkModeEnabled = preferenceManager.isDarkModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Database flows
    val parent = repository.parent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val familyMembers = repository.familyMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medications = repository.medications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicationLogs = repository.medicationLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doctors = repository.doctors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timelineEntries = repository.timelineEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vitalsReadings = repository.vitalsReadings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active OCR state
    private val _ocrState = MutableStateFlow<OcrState>(OcrState.Idle)
    val ocrState: StateFlow<OcrState> = _ocrState.asStateFlow()

    // Captured image for display on review screen
    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    init {
        // Pre-seed database on first run
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    // UI actions
    fun completeOnboarding() {
        viewModelScope.launch {
            preferenceManager.setOnboardingCompleted(true)
        }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferenceManager.setDarkModeEnabled(enabled)
        }
    }

    fun completeFamilySetup(parentName: String, relationship: String, photoUri: String? = null) {
        viewModelScope.launch {
            val currentParent = parent.value
            val parentToSave = currentParent?.copy(
                name = parentName,
                relationship = relationship,
                photoUri = photoUri ?: currentParent.photoUri
            ) ?: Parent(
                name = parentName,
                relationship = relationship,
                photoUri = photoUri ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuBtTBs5arHJAt_1Dj8dL5Hf5C_5E3QcAyY8ywf_5h0eUY0q5alU0QJ4VUBDehABNmMaPtoRujcpZiq6KO3U_JlGtKTmNhdBJ2kj8jYBBZh7liDVrNdmYXYbhIkyrV8FSYwIlcsN2kjPq3wyMlVWk4EvuLK5uWhWWzy4TLN1kTN3Qq3LCKTISuOq2x3eXgN15xKBUyEDlwKTHeoCITG02CxYYX-ra_zfoAew66B36wtWQZGKfrOax9ZOjyYZUxLIkUE7_ibKo6Oa1ynj"
            )
            repository.saveParent(parentToSave)
            preferenceManager.setUserRelationship(relationship)
            preferenceManager.setFamilySetupCompleted(true)

            // Remove existing config timeline entries to avoid duplicates
            repository.deleteTimelineEntriesByTitle("Family Circle Configured")

            // Add timeline entry for family circle setup
            repository.addTimelineEntry(
                TimelineEntry(
                    timestamp = System.currentTimeMillis(),
                    title = "Family Circle Configured",
                    description = "Family care circle successfully established for ${parentToSave.name}. Coordination role configured as $relationship.",
                    category = "FAMILY",
                    colorHex = "#9f402d" // Terracotta
                )
            )
        }
    }

    fun resetPreferences() {
        viewModelScope.launch {
            preferenceManager.setOnboardingCompleted(false)
            preferenceManager.setFamilySetupCompleted(false)
        }
    }

    fun toggleMedicationLogged(log: MedicationLog) {
        viewModelScope.launch {
            val updatedStatus = if (log.status == "TAKEN") "PENDING" else "TAKEN"
            val updatedLog = log.copy(status = updatedStatus)
            repository.updateMedicationLog(updatedLog)

            // Add/Remove timeline entry for medication status change
            if (updatedStatus == "TAKEN") {
                val med = medications.value.firstOrNull { it.id == log.medicationId }
                val parentName = parent.value?.name ?: "Parent"
                repository.addTimelineEntry(
                    TimelineEntry(
                        timestamp = System.currentTimeMillis(),
                        title = "${med?.name ?: "Medication"} Taken",
                        description = "$parentName successfully completed dose of ${med?.name ?: "Medication"} (${med?.dosage ?: ""}) scheduled for ${log.scheduledTime}.",
                        category = "MEDICATION",
                        colorHex = "#3F6744" // Sage Green
                    )
                )
            }
        }
    }

    fun addManualPrescription(name: String, dosage: String, frequency: String, doctor: String, times: String, startDate: String) {
        viewModelScope.launch {
            val medId = repository.addMedication(
                Medication(
                    name = name,
                    dosage = dosage,
                    frequency = frequency,
                    times = times,
                    prescribingDoctor = doctor,
                    startDate = startDate
                )
            )

            // Generate today's logs for this new medication
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val todayStart = calendar.timeInMillis

            val timesList = times.split(",")
            for (timeStr in timesList) {
                val cleaned = timeStr.trim()
                if (cleaned.isEmpty()) continue
                val timeParts = cleaned.split(":")
                if (timeParts.size < 2) continue
                val hr = timeParts[0].toIntOrNull() ?: 8
                val min = timeParts[1].toIntOrNull() ?: 0

                val logTime = todayStart + (hr * 60 * 60 * 1000) + (min * 60 * 1000)
                repository.addMedicationLog(
                    MedicationLog(
                        medicationId = medId,
                        scheduledTime = cleaned,
                        status = "PENDING",
                        timestamp = logTime
                    )
                )
            }

            // Post to timeline
            repository.addTimelineEntry(
                TimelineEntry(
                    timestamp = System.currentTimeMillis(),
                    title = "New Prescription: $name",
                    description = "Added new medication $name ($dosage). Schedule: $frequency at ($times). Prescribed by $doctor.",
                    category = "MEDICATION",
                    colorHex = "#3F6744"
                )
            )
        }
    }

    fun logVitals(type: String, value: String) {
        viewModelScope.launch {
            repository.addVitalsReading(
                VitalsReading(
                    type = type,
                    value = value,
                    timestamp = System.currentTimeMillis()
                )
            )

            repository.addTimelineEntry(
                TimelineEntry(
                    timestamp = System.currentTimeMillis(),
                    title = "$type Logged: $value",
                    description = "New health reading recorded for ${parent.value?.name ?: "Parent"}: $type is $value.",
                    category = "VITALS",
                    colorHex = "#7BA67E" // Light Sage Green
                )
            )
        }
    }

    fun logCustomNote(note: String) {
        viewModelScope.launch {
            repository.addTimelineEntry(
                TimelineEntry(
                    timestamp = System.currentTimeMillis(),
                    title = "Family Care Update",
                    description = note,
                    category = "FAMILY",
                    colorHex = "#9F402D" // Terracotta
                )
            )
        }
    }

    fun processPrescriptionImage(bitmap: Bitmap) {
        _capturedBitmap.value = bitmap
        _ocrState.value = OcrState.Loading

        viewModelScope.launch {
            try {
                val extraction = GeminiOcrClient.extractPrescription(bitmap)
                _ocrState.value = OcrState.Success(extraction)
            } catch (e: Exception) {
                _ocrState.value = OcrState.Error("Extraction failed: ${e.message}")
            }
        }
    }

    fun clearOcrState() {
        _ocrState.value = OcrState.Idle
    }
}

sealed class OcrState {
    object Idle : OcrState()
    object Loading : OcrState()
    data class Success(val extraction: PrescriptionExtraction) : OcrState()
    data class Error(val message: String) : OcrState()
}
