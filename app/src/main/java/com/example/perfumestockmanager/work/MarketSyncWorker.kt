package com.example.perfumestockmanager.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.perfumestockmanager.PerfumeApplication
import java.io.IOException
import retrofit2.HttpException

class MarketSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as PerfumeApplication).repository

        return try {
            repository.refreshMarket()
            Result.success()
        } catch (exception: IOException) {
            Result.retry()
        } catch (exception: HttpException) {
            if (exception.code() in 500..599) Result.retry() else Result.failure()
        } catch (exception: Exception) {
            Result.failure()
        }
    }
}
