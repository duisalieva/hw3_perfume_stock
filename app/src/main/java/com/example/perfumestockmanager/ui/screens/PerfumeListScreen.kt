package com.example.perfumestockmanager.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.perfumestockmanager.data.local.PerfumeEntity

@Composable
fun PerfumeListScreen(
    perfumes: List<PerfumeEntity>,
    isLoading: Boolean,
    isSyncing: Boolean,
    syncError: String?,
    onPerfumeClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onMarketClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSyncClick: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("all") }
    val visible = when (filter) {
        "owned" -> perfumes.filter { it.status == "owned" }
        "wishlist" -> perfumes.filter { it.status == "wishlist" }
        "want_to_test" -> perfumes.filter { it.status == "want_to_test" }
        else -> perfumes
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            "MY COLLECTION",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Perfume wardrobe",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "${perfumes.size} fragrances · ${perfumes.count { it.status == "wishlist" }} in wishlist",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onAddClick, modifier = Modifier.weight(1f)) { Text("Add perfume") }
            OutlinedButton(onClick = onSyncClick, enabled = !isSyncing, modifier = Modifier.weight(1f)) {
                Text(if (isSyncing) "Syncing…" else "Cloud sync")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onMarketClick, modifier = Modifier.weight(1f)) { Text("Market") }
            OutlinedButton(onClick = onHistoryClick, modifier = Modifier.weight(1f)) { Text("History") }
            OutlinedButton(onClick = onProfileClick, modifier = Modifier.weight(1f)) { Text("Profile") }
        }

        if (syncError != null) {
            Text(
                "Cloud sync unavailable — local collection is still available.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("All") })
            FilterChip(selected = filter == "owned", onClick = { filter = "owned" }, label = { Text("Owned") })
            FilterChip(selected = filter == "wishlist", onClick = { filter = "wishlist" }, label = { Text("Wishlist") })
            FilterChip(selected = filter == "want_to_test", onClick = { filter = "want_to_test" }, label = { Text("Test") })
        }

        when {
            isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
            }
            visible.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Nothing here yet", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (filter == "wishlist") "Add a fragrance from Market to your Wishlist."
                        else "Add your first perfume or choose one from Market.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items = visible, key = { it.id }) { perfume ->
                        PerfumeCard(perfume = perfume) { onPerfumeClick(perfume.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerfumeCard(perfume: PerfumeEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                perfume.brand.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(perfume.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
            AssistChip(onClick = {}, label = { Text(prettyStatus(perfume.status)) })

            if (perfume.status == "owned" && perfume.volumeMl > 0) {
                val progress = (perfume.remainingMl.toFloat() / perfume.volumeMl.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text(
                    "${perfume.remainingMl} / ${perfume.volumeMl} ml remaining",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (perfume.remainingMl <= 10) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    perfume.fragranceFamily ?: "Saved for later",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun prettyStatus(status: String): String = when (status) {
    "owned" -> "Owned"
    "wishlist" -> "Wishlist"
    "want_to_test" -> "Want to test"
    else -> status
}
