package com.example.myapplication.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class CompressWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    // writing anything dummy
    override suspend fun doWork(): Result {
        val compressedPath = "/path/to/image.jpg"
        // We output the path here
        return Result.success(workDataOf("PATH" to compressedPath))
    }
}