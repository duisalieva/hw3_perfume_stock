package com.example.perfumestockmanager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.perfumestockmanager.data.PerfumeRepository
import com.example.perfumestockmanager.data.auth.AuthRepository
import com.example.perfumestockmanager.data.local.PerfumeEntity
import com.example.perfumestockmanager.domain.MarketProduct
import com.example.perfumestockmanager.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfumeViewModel(
    private val repository: PerfumeRepository,
    private val authRepository: AuthRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PerfumeUiState(firebaseConfigured = authRepository.isConfigured)
    )
    val uiState: StateFlow<PerfumeUiState> = _uiState.asStateFlow()

    init {
        observeLocalData()
        observeMarketCache()
        restoreAuthenticationSession()
    }

    private fun observeLocalData() {
        viewModelScope.launch {
            repository.perfumesWithTransactions.collect { relations ->
                _uiState.update { current ->
                    current.copy(
                        perfumesWithTransactions = relations,
                        perfumes = relations.map { it.perfume },
                        isLoading = false
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.allTransactions.collect { transactions ->
                _uiState.update { it.copy(transactions = transactions) }
            }
        }
    }

    private fun observeMarketCache() {
        viewModelScope.launch {
            repository.cachedMarketProducts.collect { products ->
                _uiState.update { current ->
                    current.copy(
                        marketPerfumes = products,
                        marketLastUpdatedAt = products.maxOfOrNull { it.lastUpdatedAt }
                    )
                }
            }
        }
    }

    private fun restoreAuthenticationSession() {
        viewModelScope.launch {
            if (!authRepository.isConfigured) {
                repository.setActiveOwner(null)
                _uiState.update {
                    it.copy(
                        isAuthChecking = false,
                        firebaseConfigured = false,
                        isAuthenticated = false,
                        isLoading = false
                    )
                }
                return@launch
            }

            val uid = authRepository.currentUid
            if (!authRepository.isSignedIn || uid == null) {
                repository.setActiveOwner(null)
                _uiState.update {
                    it.copy(
                        isAuthChecking = false,
                        isAuthenticated = false,
                        isLoading = false
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isAuthChecking = false,
                    isAuthenticated = true,
                    isCollectionSyncing = true
                )
            }

            synchronizeAuthenticatedUser(uid, showSuccessMessage = false)
            loadProfile()
        }
    }

    fun continueAsGuest() {
        repository.setActiveOwner(null)
        _uiState.update {
            it.copy(
                isGuestMode = true,
                isAuthenticated = false,
                authError = null,
                perfumes = emptyList(),
                perfumesWithTransactions = emptyList(),
                transactions = emptyList()
            )
        }
    }

    fun signUp(displayName: String, email: String, password: String) {
        if (displayName.isBlank()) {
            setAuthError("Name is required")
            return
        }
        if (!isEmailValid(email)) {
            setAuthError("Enter a valid email address")
            return
        }
        if (password.length < 6) {
            setAuthError("Password must contain at least 6 characters")
            return
        }

        viewModelScope.launch {
            setAuthLoading(true)
            try {
                val profile = authRepository.signUp(displayName, email, password)
                _uiState.update {
                    it.copy(
                        isAuthLoading = false,
                        isAuthenticated = true,
                        isGuestMode = false,
                        authError = null,
                        profile = profile,
                        isCollectionSyncing = true
                    )
                }
                synchronizeAuthenticatedUser(profile.uid, showSuccessMessage = false)
                showMessage("Account created")
            } catch (exception: Exception) {
                setAuthError(exception.message ?: "Sign-up failed")
                setAuthLoading(false)
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (!isEmailValid(email)) {
            setAuthError("Enter a valid email address")
            return
        }
        if (password.isBlank()) {
            setAuthError("Password is required")
            return
        }

        viewModelScope.launch {
            setAuthLoading(true)
            try {
                val profile = authRepository.signIn(email, password)
                _uiState.update {
                    it.copy(
                        isAuthLoading = false,
                        isAuthenticated = true,
                        isGuestMode = false,
                        authError = null,
                        profile = profile,
                        isCollectionSyncing = true
                    )
                }
                synchronizeAuthenticatedUser(profile.uid, showSuccessMessage = false)
                showMessage("Signed in")
            } catch (exception: Exception) {
                setAuthError(exception.message ?: "Sign-in failed")
                setAuthLoading(false)
            }
        }
    }

    fun logout() {
        authRepository.signOut()
        repository.setActiveOwner(null)
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                isGuestMode = false,
                profile = null,
                profileError = null,
                authError = null,
                perfumes = emptyList(),
                perfumesWithTransactions = emptyList(),
                transactions = emptyList(),
                isCollectionSyncing = false,
                collectionSyncError = null
            )
        }
        showMessage("Signed out")
    }

    fun loadProfile() {
        if (!authRepository.isSignedIn) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isProfileLoading = true, profileError = null)
            }
            try {
                val profile = authRepository.loadRemoteProfile()
                _uiState.update {
                    it.copy(
                        profile = profile,
                        isProfileLoading = false,
                        profileError = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isProfileLoading = false,
                        profileError = exception.message ?: "Could not load profile"
                    )
                }
            }
        }
    }

    fun syncPersonalCollection() {
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return
        if (_uiState.value.isCollectionSyncing) return

        viewModelScope.launch {
            synchronizeAuthenticatedUser(uid, showSuccessMessage = true)
        }
    }

    private suspend fun synchronizeAuthenticatedUser(uid: String, showSuccessMessage: Boolean) {
        _uiState.update {
            it.copy(isCollectionSyncing = true, collectionSyncError = null)
        }
        try {
            val remoteCount = repository.activateUser(uid)
            _uiState.update {
                it.copy(isCollectionSyncing = false, collectionSyncError = null)
            }
            if (showSuccessMessage) showMessage("Collection synced: $remoteCount cloud items")
        } catch (exception: Exception) {
            // The local Room collection remains usable even when Firestore is temporarily unavailable.
            repository.setActiveOwner(uid)
            _uiState.update {
                it.copy(
                    isCollectionSyncing = false,
                    collectionSyncError = exception.message ?: "Cloud sync failed"
                )
            }
            if (showSuccessMessage) showMessage("Using local collection; cloud sync failed")
        }
    }

    fun insertPerfume(perfume: PerfumeEntity) {
        val error = validatePerfume(perfume)
        if (error != null) {
            showMessage(error)
            return
        }
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return

        viewModelScope.launch {
            repository.insertPerfume(uid, perfume)
            showMessage("Perfume added to your collection")
        }
    }

    fun updatePerfume(perfume: PerfumeEntity) {
        val error = validatePerfume(perfume)
        if (error != null) {
            showMessage(error)
            return
        }
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return

        viewModelScope.launch {
            repository.updatePerfume(uid, perfume)
            showMessage("Perfume updated")
        }
    }

    fun deletePerfume(perfume: PerfumeEntity) {
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return
        viewModelScope.launch {
            repository.deletePerfume(uid, perfume)
            showMessage("Perfume deleted")
        }
    }

    fun addMarketToWishlist(product: MarketProduct) {
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return

        viewModelScope.launch {
            val added = repository.addMarketToWishlist(uid, product)
            showMessage(if (added) "Added to Wishlist" else "Already in your Wishlist")
        }
    }

    fun recordDecant(perfume: PerfumeEntity, amountMl: Int, priceKzt: Int) {
        val uid = authRepository.currentUid
        if (!requireAuthenticated() || uid == null) return

        if (perfume.status != "owned") {
            showMessage("Only owned perfumes can be decanted")
            return
        }
        if (amountMl <= 0) {
            showMessage("Amount must be greater than 0")
            return
        }
        if (amountMl > perfume.remainingMl) {
            showMessage("Not enough perfume remaining")
            return
        }
        if (priceKzt < 0) {
            showMessage("Price cannot be negative")
            return
        }

        viewModelScope.launch {
            val updated = repository.recordDecant(uid, perfume, amountMl, priceKzt)
            if (updated.remainingMl <= NotificationHelper.LOW_STOCK_THRESHOLD_ML) {
                notificationHelper.showLowStock(updated)
            }
            showMessage("Decant recorded")
        }
    }

    fun refreshMarket() {
        if (_uiState.value.isMarketLoading) return

        viewModelScope.launch {
            val hadCache = _uiState.value.marketPerfumes.isNotEmpty()
            _uiState.update {
                it.copy(
                    isMarketLoading = true,
                    marketError = null,
                    isShowingCachedMarketData = false
                )
            }

            try {
                val count = repository.refreshMarket()
                _uiState.update {
                    it.copy(
                        isMarketLoading = false,
                        marketError = null,
                        isShowingCachedMarketData = false
                    )
                }
                showMessage("Market refreshed: $count products")
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isMarketLoading = false,
                        marketError = exception.message ?: "Failed to refresh market",
                        isShowingCachedMarketData = hadCache
                    )
                }
            }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun requireAuthenticated(): Boolean {
        if (!_uiState.value.isAuthenticated || authRepository.currentUid == null) {
            showMessage("Sign in to use this feature")
            return false
        }
        return true
    }

    private fun validatePerfume(perfume: PerfumeEntity): String? {
        if (perfume.brand.isBlank()) return "Brand is required"
        if (perfume.name.isBlank()) return "Name is required"
        if (perfume.status !in listOf("owned", "wishlist", "want_to_test")) {
            return "Invalid perfume status"
        }

        if (perfume.status == "owned") {
            if (perfume.volumeMl <= 0) return "Volume must be greater than 0 for owned perfumes"
            if (perfume.remainingMl < 0) return "Remaining volume cannot be negative"
            if (perfume.remainingMl > perfume.volumeMl) {
                return "Remaining volume cannot exceed bottle volume"
            }
        }
        return null
    }

    private fun isEmailValid(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    private fun setAuthLoading(loading: Boolean) {
        _uiState.update { it.copy(isAuthLoading = loading) }
    }

    private fun setAuthError(message: String) {
        _uiState.update {
            it.copy(
                authError = message,
                isAuthLoading = false
            )
        }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }
}
