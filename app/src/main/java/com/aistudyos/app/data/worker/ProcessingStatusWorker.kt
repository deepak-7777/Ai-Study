package com.aistudyos.app.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.aistudyos.app.domain.repository.MaterialRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Periodically polls material processing status until completed or failed.
 */
@HiltWorker
class ProcessingStatusWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val materialRepository: MaterialRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val materialId = inputData.getString(KEY_MATERIAL_ID) ?: return Result.failure()
        return try {
            val result = materialRepository.getProcessingStatus(materialId)
            if (result.isSuccess) {
                val status = result.getOrNull()
                if (status == "COMPLETED" || status == "FAILED") Result.success()
                else Result.retry()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_MATERIAL_ID = "material_id"

        fun enqueue(context: Context, materialId: String) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<ProcessingStatusWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .setInputData(workDataOf(KEY_MATERIAL_ID to materialId))
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "status_$materialId",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
