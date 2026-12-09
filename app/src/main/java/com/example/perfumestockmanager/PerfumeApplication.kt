package com.example.perfumestockmanager

import android.app.Application
import com.example.perfumestockmanager.data.PerfumeRepository
import com.example.perfumestockmanager.data.auth.AuthRepository
import com.example.perfumestockmanager.data.cloud.UserPerfumeCloudDataSource
import com.example.perfumestockmanager.data.local.PerfumeDatabase
import com.example.perfumestockmanager.data.remote.RetrofitClient
import com.example.perfumestockmanager.notifications.NotificationHelper
import com.example.perfumestockmanager.work.MarketSyncScheduler

class PerfumeApplication : Application() {

    val database by lazy {
        PerfumeDatabase.getDatabase(this)
    }

    private val cloudPerfumeDataSource by lazy {
        UserPerfumeCloudDataSource(this)
    }

    val repository by lazy {
        PerfumeRepository(
            database = database,
            perfumeDao = database.perfumeDao(),
            transactionDao = database.transactionDao(),
            marketDao = database.marketDao(),
            apiService = RetrofitClient.apiService,
            cloudDataSource = cloudPerfumeDataSource
        )
    }

    val authRepository by lazy {
        AuthRepository(this)
    }

    val notificationHelper by lazy {
        NotificationHelper(this)
    }

    override fun onCreate() {
        super.onCreate()
        notificationHelper.createChannels()
        MarketSyncScheduler.schedule(this)
    }
}
