package com.example.myapplication.worker

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ImageUploadWorker @AssistedInject constructor(
    @Assisted context: Context, // Provided by WorkManager at runtime
    @Assisted params: WorkerParameters // Provided by WorkManager at runtime
) : CoroutineWorker(context, params) {

    // This runs on a background thread automatically
    override suspend fun doWork(): Result {
        return try {
            // 1. Get input data (Limit: 10KB)
            // this inputData comes from params -> WorkerParameters injected
            val imageUri =    inputData.getString("IMAGE_URI") ?: return Result.failure()

            // 2. Perform the "Work" (e.g., Upload to Server)
            // In 2026, we'd use a suspending function here
            val success = uploadFile(imageUri)


            // say if this uploadFile(imageUri) was a task which can take more then 10 mins,then launch it as long running task
            // how ? -> just call setForeground() and pass a ForeGroundInfo()
            // ForeGroundInfo()  -> takes a Notification builder, a notification which is user visible.
            // setForeground(createForegroundInfo())

            if (success) {
                // 3. Return success with output data
                val output = workDataOf("SERVER_PATH" to "https://api.myapp.com/res/123")
                Result.success(output)
            } else {
                // Tells WorkManager to try again later based on Backoff Policy
                Result.retry()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private suspend fun uploadFile(uri: String): Boolean { /* Network logic */ return true }

    private fun createForegroundInfo() = ForegroundInfo(
        123,
        NotificationCompat.Builder(applicationContext, "2234").build()
    )
}