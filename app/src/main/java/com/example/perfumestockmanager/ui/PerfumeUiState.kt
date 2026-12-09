package com.example.perfumestockmanager.ui

import com.example.perfumestockmanager.data.auth.UserProfile
import com.example.perfumestockmanager.data.local.DecantTransactionEntity
import com.example.perfumestockmanager.data.local.PerfumeEntity
import com.example.perfumestockmanager.data.local.PerfumeWithTransactions
import com.example.perfumestockmanager.domain.MarketProduct

data class PerfumeUiState(
    val perfumes: List<PerfumeEntity> = emptyList(),
    val perfumesWithTransactions: List<PerfumeWithTransactions> = emptyList(),
    val transactions: List<DecantTransactionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val message: String? = null,

    val isCollectionSyncing: Boolean = false,
    val collectionSyncError: String? = null,

    val marketPerfumes: List<MarketProduct> = emptyList(),
    val isMarketLoading: Boolean = false,
    val marketError: String? = null,
    val isShowingCachedMarketData: Boolean = false,
    val marketLastUpdatedAt: Long? = null,

    val isAuthChecking: Boolean = true,
    val isAuthLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isGuestMode: Boolean = false,
    val authError: String? = null,
    val firebaseConfigured: Boolean = true,
    val profile: UserProfile? = null,
    val isProfileLoading: Boolean = false,
    val profileError: String? = null
)
