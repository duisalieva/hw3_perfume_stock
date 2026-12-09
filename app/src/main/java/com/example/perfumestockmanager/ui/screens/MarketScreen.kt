package com.example.perfumestockmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.perfumestockmanager.domain.MarketProduct
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarketScreen(
    perfumes: List<MarketProduct>,
    isLoading: Boolean,
    errorMessage: String?,
    isShowingCachedData: Boolean,
    lastUpdatedAt: Long?,
    isAuthenticated: Boolean,
    wishlistedProductIds: Set<Int>,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAddToWishlist: (MarketProduct) -> Unit,
    onProfile: () -> Unit,
    onSignIn: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("DISCOVER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Perfume Market", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Explore remote fragrances and save favorites to your personal cloud Wishlist.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Button(onClick = onRefresh, enabled = !isLoading) { Text("Refresh") }
            if (isAuthenticated) OutlinedButton(onClick = onProfile) { Text("Profile") }
            else OutlinedButton(onClick = onSignIn) { Text("Sign in") }
        }

        if (lastUpdatedAt != null) {
            Text("Cached: ${formatMarketDate(lastUpdatedAt)}", style = MaterialTheme.typography.bodySmall)
        }
        if (isShowingCachedData) {
            Text(
                "Offline — showing previously cached Market data.",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (errorMessage != null) {
            Text("Network error: $errorMessage", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (perfumes.isEmpty()) Button(onClick = onRetry) { Text("Retry") }
        }
        if (isLoading) CircularProgressIndicator()

        if (!isLoading && perfumes.isEmpty() && errorMessage == null) {
            Text("No market perfumes found. Tap Refresh to load data.")
        }

        if (perfumes.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items = perfumes, key = { it.id }) { perfume ->
                    MarketPerfumeCard(
                        perfume = perfume,
                        isAuthenticated = isAuthenticated,
                        isWishlisted = perfume.id in wishlistedProductIds,
                        onAddToWishlist = { onAddToWishlist(perfume) },
                        onSignIn = onSignIn
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketPerfumeCard(
    perfume: MarketProduct,
    isAuthenticated: Boolean,
    isWishlisted: Boolean,
    onAddToWishlist: () -> Unit,
    onSignIn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                (perfume.brand ?: "Unknown brand").uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(perfume.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
            Text("$${"%.2f".format(perfume.price)} · ★ ${perfume.rating}")
            Text(
                perfume.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            if (isAuthenticated) {
                OutlinedButton(
                    onClick = onAddToWishlist,
                    enabled = !isWishlisted,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (isWishlisted) "In Wishlist" else "Add to Wishlist") }
            } else {
                OutlinedButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign in to save")
                }
            }
        }
    }
}

private fun formatMarketDate(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
