package com.example.myapplication.repository

import android.content.Context
import androidx.compose.ui.Modifier.Companion.then
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.myapplication.worker.CleanUpWorker
import com.example.myapplication.worker.CompressWorker
import com.example.myapplication.worker.ImageUploadWorker
import com.example.myapplication.worker.UploadWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class ImageRepository(private val context: Context) {


    // A Flow to observe the status from any UI, like these we have multiple flows which will help observe the change in state of worker
    // it is wrapped as life data in the viewModel to observe
    val uploadStatus: Flow<WorkInfo?> =
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow("unique_upload_name")
            .map { it.firstOrNull() } // type is WorkInfo? not WorkInfo, so we do this
    // actually workManager instance returns a list, even if you only expect one result.

/*    it: Represents the List<WorkInfo> coming down the stream.
    .firstOrNull(): This is a Kotlin Standard Library function.
    If the list has items, it picks the first one (the WorkInfo object).
    If the list is empty (e.g., the work hasn't been enqueued yet or was cleared), it returns null.*/


    val compressionGroupStatus: Flow<List<WorkInfo>> =
        WorkManager.getInstance(context)
            .getWorkInfosByTagFlow("compression_tasks")

    lateinit var compressWStatus1: Flow<WorkInfo?> // observing via id check uploadImafe fun


    fun uploadImage(imageUri: String) {
        // 1. Define constraints (Best to keep this in Repository)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // 2. Build the request
        val uploadRequest = OneTimeWorkRequestBuilder<ImageUploadWorker>()
            // .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) // it makes the work as Expedited Work
            .setConstraints(constraints)
            .setInputData(workDataOf("IMAGE_URI" to imageUri))
            .addTag("image_upload_tag")
            .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.SECONDS) // after every fail we retry it adter 5 seconds
            .build()

        // A Expedited work
/*        Expedited work allows you to bypass some battery restrictions to start immediately. (even if battery is low)

        Constraint: It is meant for short tasks (a few minutes).

        Quota: The OS gives each app a "quota" (e.g., 20 minutes a day). If you use all your "Expedited" time, the work becomes a standard background worker.*/


/*        B. Unique Work ("Don't Double-Run")
        This ensures you don't have 10 workers all doing the same sync.

        REPLACE: Kill the old one, start the new one.

        KEEP: If one exists, ignore the new request.

        APPEND: Wait for the current one to finish, then run the new one.*/




        // 3. Enqueue through the Singleton instance
        // ExistingWorkPolicy.REPLACE ensures if we click upload again, it restarts
        WorkManager.getInstance(context).enqueueUniqueWork(
            "unique_upload_name", // observing the state change via uniqueWorkname
            ExistingWorkPolicy.REPLACE, // KEEP, APPEND, APPEND_OT_REPLACE
            uploadRequest
        )



        val compressWorker1 = OneTimeWorkRequestBuilder<CompressWorker>()
            .addTag("compression_tasks1")
            .build()

       // we can observe via this as well
        // this getWorkInfoByIdFlow  and getWorkInfosByTagFlow is a codlFlow i.e every time a new UI component starts collecting it
        // a new listener is attached to the Room to get the latest status --> very slow (eery time query room).
        compressWStatus1 = WorkManager.getInstance(context)
            .getWorkInfoByIdFlow(compressWorker1.id)
        // optimization - we apply .stateIn to in while accessing compressWStatus1 in viewModel ->
        // It converts a "Cold Flow" (one that restarts every time someone looks at it) into a "Hot StateFlow" (one that holds a constant value in memory).



        val compressWorker2 = OneTimeWorkRequestBuilder<CompressWorker>()
            .addTag("compression_tasks2") // we can observe ti via tag, so always try for unique tags for workers
            .build()

        val uploadWorker = OneTimeWorkRequestBuilder<UploadWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        val cleanUpWorker = OneTimeWorkRequestBuilder<CleanUpWorker>()
            .addTag("cleanup_tasks")
            .build()


        // say we had multiple worker classes we can launch it like this -
        WorkManager.getInstance(context)
            // STEP 1: Compress multiple images in parallel, 2 workers
            .beginWith(listOf(compressWorker1, compressWorker2)) //-> these 2 workers runs parallel
            // STEP 2: Once ALL are done, upload them as a single batch
            .then(uploadWorker) // -> .then means will start with this if above is done (given they must be successful as well, if they fail everything stops
                                   // no further execution.
            // STEP 3: Finally, clear the local cache
            .then(cleanUpWorker)
            .enqueue()
    }





}