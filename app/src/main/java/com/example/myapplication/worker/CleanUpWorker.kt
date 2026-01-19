package com.example.myapplication.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class CleanUpWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // This worker automatically receives the "PATH" from the previous worker!
        val pathFromCompressor = inputData.getString("PATH")
        return cleanUp()
    }



    private fun cleanUp(): Result {
        Log.i("anshay-->", "cleanUp starts")
        return Result.success();

    }

}