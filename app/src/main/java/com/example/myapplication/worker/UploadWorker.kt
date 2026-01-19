package com.example.myapplication.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class UploadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // This worker automatically receives the "PATH" from the previous worker!
        val pathFromCompressor = inputData.getString("PATH")
        return uploadFile(pathFromCompressor)
    }

    private fun uploadFile(pathFromCompressor: String?): Result {
        Log.i("anshay-->", "uploading starts")
        return Result.success();
    }
}