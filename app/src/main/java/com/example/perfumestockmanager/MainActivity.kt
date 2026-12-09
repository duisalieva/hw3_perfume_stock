package com.example.perfumestockmanager

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.perfumestockmanager.ui.PerfumeViewModel
import com.example.perfumestockmanager.ui.PerfumeViewModelFactory
import com.example.perfumestockmanager.ui.screens.AddEditPerfumeScreen
import com.example.perfumestockmanager.ui.screens.HistoryScreen
import com.example.perfumestockmanager.ui.screens.MarketScreen
import com.example.perfumestockmanager.ui.screens.PerfumeDetailScreen
import com.example.perfumestockmanager.ui.screens.PerfumeListScreen
import com.example.perfumestockmanager.ui.screens.ProfileScreen
import com.example.perfumestockmanager.ui.screens.SignInScreen
import com.example.perfumestockmanager.ui.screens.SignUpScreen
import com.example.perfumestockmanager.ui.screens.WelcomeScreen
import com.example.perfumestockmanager.ui.theme.PerfumeStockManagerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PerfumeApplication
        val factory = PerfumeViewModelFactory(
            repository = app.repository,
            authRepository = app.authRepository,
            notificationHelper = app.notificationHelper
        )

        setContent {
            val viewModel: PerfumeViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            val snackbarHostState = remember { SnackbarHostState() }
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            LaunchedEffect(uiState.message) {
                uiState.message?.let { message ->
                    snackbarHostState.showSnackbar(message)
                    viewModel.clearMessage()
                }
            }

            LaunchedEffect(uiState.isAuthenticated) {
                if (uiState.isAuthenticated && currentRoute in setOf("welcome", "signin", "signup")) {
                    navController.navigate("list") {
                        popUpTo("welcome") { inclusive = true }
                        launchSingleTop = true
                    }
                } else if (!uiState.isAuthenticated && currentRoute == "profile") {
                    navController.navigate("welcome") {
                        popUpTo("profile") { inclusive = true }
                    }
                }
            }

            LaunchedEffect(uiState.isAuthenticated) {
                if (uiState.isAuthenticated && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            PerfumeStockManagerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    if (uiState.isAuthChecking) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = if (uiState.isAuthenticated) "list" else "welcome",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("welcome") {
                                WelcomeScreen(
                                    firebaseConfigured = uiState.firebaseConfigured, //?
                                    onSignIn = {
                                        viewModel.clearAuthError()
                                        navController.navigate("signin")
                                    },
                                    onSignUp = {
                                        viewModel.clearAuthError()
                                        navController.navigate("signup")
                                    },
                                    onContinueAsGuest = {
                                        viewModel.continueAsGuest()
                                        navController.navigate("market")
                                    }
                                )
                            }

                            composable("signin") {
                                SignInScreen(
                                    isLoading = uiState.isAuthLoading,
                                    errorMessage = uiState.authError,
                                    onSignIn = viewModel::signIn,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("signup") {
                                SignUpScreen(
                                    isLoading = uiState.isAuthLoading,
                                    errorMessage = uiState.authError,
                                    onSignUp = viewModel::signUp,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("list") {
                                if (!uiState.isAuthenticated) {
                                    LaunchedEffect(Unit) {
                                        navController.navigate("welcome") {
                                            popUpTo("list") { inclusive = true }
                                        }
                                    }
                                } else {
                                    PerfumeListScreen(
                                        perfumes = uiState.perfumes,
                                        isLoading = uiState.isLoading,
                                        isSyncing = uiState.isCollectionSyncing,
                                        syncError = uiState.collectionSyncError,
                                        onPerfumeClick = { navController.navigate("detail/$it") },
                                        onAddClick = { navController.navigate("add") },
                                        onHistoryClick = { navController.navigate("history") },
                                        onMarketClick = { navController.navigate("market") },
                                        onProfileClick = { navController.navigate("profile") },
                                        onSyncClick = viewModel::syncPersonalCollection
                                    )
                                }
                            }

                            composable("add") {
                                AddEditPerfumeScreen(
                                    existingPerfume = null,
                                    onSave = {
                                        viewModel.insertPerfume(it)
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                "detail/{perfumeId}",
                                arguments = listOf(navArgument("perfumeId") { type = NavType.IntType })
                            ) { entry ->
                                val id = entry.arguments?.getInt("perfumeId") ?: 0
                                val relation = uiState.perfumesWithTransactions.find { it.perfume.id == id }
                                val perfume = relation?.perfume

                                PerfumeDetailScreen(
                                    perfume = perfume,
                                    recentTransactions = relation?.transactions.orEmpty(),
                                    onEditClick = { navController.navigate("edit/$id") },
                                    onDeleteConfirmed = {
                                        perfume?.let(viewModel::deletePerfume)
                                        navController.popBackStack()
                                    },
                                    onRecordDecant = { amount, price ->
                                        perfume?.let {
                                            viewModel.recordDecant(it, amount, price)
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                "edit/{perfumeId}",
                                arguments = listOf(navArgument("perfumeId") { type = NavType.IntType })
                            ) { entry ->
                                val id = entry.arguments?.getInt("perfumeId") ?: 0
                                val perfume = uiState.perfumes.find { it.id == id }
                                AddEditPerfumeScreen(
                                    existingPerfume = perfume,
                                    onSave = {
                                        viewModel.updatePerfume(it)
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("history") {
                                HistoryScreen(
                                    transactions = uiState.transactions,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("market") {
                                LaunchedEffect(Unit) {
                                    if (uiState.marketPerfumes.isEmpty()) {
                                        viewModel.refreshMarket()
                                    }
                                }

                                MarketScreen(
                                    perfumes = uiState.marketPerfumes,
                                    isLoading = uiState.isMarketLoading,
                                    errorMessage = uiState.marketError,
                                    isShowingCachedData = uiState.isShowingCachedMarketData,
                                    lastUpdatedAt = uiState.marketLastUpdatedAt,
                                    isAuthenticated = uiState.isAuthenticated,
                                    wishlistedProductIds = uiState.perfumes
                                        .mapNotNull { perfume ->
                                            perfume.remoteId
                                                .takeIf { it.startsWith("market-") }
                                                ?.removePrefix("market-")
                                                ?.toIntOrNull()
                                        }
                                        .toSet(),
                                    onRetry = viewModel::refreshMarket,
                                    onRefresh = viewModel::refreshMarket,
                                    onAddToWishlist = viewModel::addMarketToWishlist,
                                    onProfile = { navController.navigate("profile") },
                                    onSignIn = { navController.navigate("signin") },
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navController.navigate(if (uiState.isAuthenticated) "list" else "welcome")
                                        }
                                    }
                                )
                            }

                            composable("profile") {
                                LaunchedEffect(Unit) { viewModel.loadProfile() }
                                ProfileScreen(
                                    profile = uiState.profile,
                                    isLoading = uiState.isProfileLoading,
                                    errorMessage = uiState.profileError,
                                    onRetry = viewModel::loadProfile,
                                    onLogout = {
                                        viewModel.logout()
                                        navController.navigate("welcome") {
                                            popUpTo("list") { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
