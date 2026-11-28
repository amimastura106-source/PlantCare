package com.example.plantcare.util

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.plantcare.model.Plant
import java.util.concurrent.TimeUnit

/**
 * Pengingat penyiraman memakai WorkManager (bertahan setelah restart perangkat).
 * Satu pekerjaan unik per tanaman; menjadwalkan ulang akan menggantikan yang lama.
 */
object ReminderScheduler {

    const val KEY_PLANT_ID = "plant_id"
    const val KEY_PLANT_NAME = "plant_name"

    private const val MIN_DELAY_MILLIS = 60_000L

    private fun workName(plantId: String) = "water_$plantId"

    fun schedule(context: Context, plant: Plant) {
        val delay = plant.nextDueMillis() - System.currentTimeMillis()
        enqueue(context, plant.id, plant.nama, maxOf(delay, MIN_DELAY_MILLIS))
    }

    fun enqueue(context: Context, plantId: String, plantName: String, delayMillis: Long) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_PLANT_ID to plantId, KEY_PLANT_NAME to plantName))
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(workName(plantId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, plantId: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(workName(plantId))
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelAllWork()
    }
}
