package com.example.plantcare.util

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val plantId = inputData.getString(ReminderScheduler.KEY_PLANT_ID) ?: return Result.failure()
        val plantName = inputData.getString(ReminderScheduler.KEY_PLANT_NAME).orEmpty()

        // Pengguna sudah keluar: jangan tampilkan apa pun dan hentikan pengulangan.
        if (FirebaseAuth.getInstance().currentUser == null) return Result.success()

        NotificationHelper.showWaterReminder(applicationContext, plantId, plantName)

        // Ingatkan lagi besok bila belum ditandai "Sudah disiram".
        ReminderScheduler.enqueue(
            applicationContext, plantId, plantName, TimeUnit.DAYS.toMillis(1)
        )
        return Result.success()
    }
}
