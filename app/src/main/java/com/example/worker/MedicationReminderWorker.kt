package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.AppDatabase
import com.example.data.MedicationLog
import com.example.data.TimelineEntry
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*

class MedicationReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val appDao = database.appDao()

        val parent = appDao.getParent() ?: return Result.success()
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val currentTimeString = String.format("%02d:%02d", currentHour, currentMinute)

        // Today start date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        // Get all medications
        val medicationsList = appDao.getMedications().first()

        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())

        for (medication in medicationsList) {
            val scheduledTimes = medication.times.split(",") // e.g. ["08:00", "21:00"]
            for (timeStr in scheduledTimes) {
                val cleanedTime = timeStr.trim()
                if (cleanedTime.isEmpty()) continue

                // Parse scheduled time
                val timeParts = cleanedTime.split(":")
                if (timeParts.size < 2) continue
                val scheduledHour = timeParts[0].toIntOrNull() ?: continue
                val scheduledMin = timeParts[1].toIntOrNull() ?: continue

                val scheduledCal = Calendar.getInstance()
                scheduledCal.set(Calendar.HOUR_OF_DAY, scheduledHour)
                scheduledCal.set(Calendar.MINUTE, scheduledMin)
                scheduledCal.set(Calendar.SECOND, 0)
                scheduledCal.set(Calendar.MILLISECOND, 0)
                val scheduledTimeMillis = scheduledCal.timeInMillis

                val timeDiffMillis = System.currentTimeMillis() - scheduledTimeMillis

                // Check logs for today for this medication and this time
                val allLogs = appDao.getMedicationLogs().first()
                val existingLogs = allLogs.filter {
                    it.medicationId == medication.id &&
                            it.scheduledTime == cleanedTime &&
                            it.timestamp >= todayStart &&
                            it.timestamp < (todayStart + 24 * 60 * 60 * 1000)
                }

                val logForTime = existingLogs.firstOrNull()

                if (logForTime == null) {
                    // No log exists yet!
                    if (timeDiffMillis in 0..(2 * 60 * 60 * 1000)) {
                        // Scheduled time is within the last 2 hours and hasn't been logged yet!
                        // Send notification & create PENDING log
                        appDao.insertMedicationLog(
                            MedicationLog(
                                medicationId = medication.id,
                                scheduledTime = cleanedTime,
                                status = "PENDING",
                                timestamp = scheduledTimeMillis
                            )
                        )
                        showNotification(
                            "Medication Reminder",
                            "It's time for ${parent.name} to take ${medication.name} (${medication.dosage})."
                        )
                    } else if (timeDiffMillis > (2 * 60 * 60 * 1000)) {
                        // It's been more than 2 hours since scheduled time, mark as MISSED!
                        appDao.insertMedicationLog(
                            MedicationLog(
                                medicationId = medication.id,
                                scheduledTime = cleanedTime,
                                status = "MISSED",
                                timestamp = scheduledTimeMillis
                            )
                        )
                        // Post to timeline
                        appDao.insertTimelineEntry(
                            TimelineEntry(
                                timestamp = System.currentTimeMillis(),
                                title = "Missed Dose: ${medication.name}",
                                description = "${parent.name} missed the scheduled dose of ${medication.name} (${medication.dosage}) at $cleanedTime.",
                                category = "MEDICATION",
                                colorHex = "#bb171d" // Terracotta/Red for missed
                            )
                        )
                        showNotification(
                            "Missed Medication Alert",
                            "${parent.name} missed the scheduled dose of ${medication.name} at $cleanedTime."
                        )
                    }
                } else if (logForTime.status == "PENDING" && timeDiffMillis > (2 * 60 * 60 * 1000)) {
                    // Log exists as PENDING but it's now more than 2 hours past! Update to MISSED!
                    val updatedLog = logForTime.copy(status = "MISSED")
                    appDao.updateMedicationLog(updatedLog)

                    appDao.insertTimelineEntry(
                        TimelineEntry(
                            timestamp = System.currentTimeMillis(),
                            title = "Missed Dose: ${medication.name}",
                            description = "${parent.name} missed the scheduled dose of ${medication.name} (${medication.dosage}) at $cleanedTime.",
                            category = "MEDICATION",
                            colorHex = "#bb171d"
                        )
                    )
                    showNotification(
                        "Missed Medication Alert",
                        "${parent.name} missed the scheduled dose of ${medication.name} at $cleanedTime."
                    )
                }
            }
        }

        return Result.success()
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "khyaal_med_reminders"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Khyaal Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for family medications and alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
