package com.example.perfumestockmanager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.perfumestockmanager.data.PerfumeRepository
import com.example.perfumestockmanager.data.auth.AuthRepository
import com.example.perfumestockmanager.notifications.NotificationHelper

class PerfumeViewModelFactory(
    private val repository: PerfumeRepository,
    private val authRepository: AuthRepository,
    private val notificationHelper: NotificationHelper
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PerfumeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PerfumeViewModel(
                repository = repository,
                authRepository = authRepository,
                notificationHelper = notificationHelper
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
