package com.example.perfumestockmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeScreen(
    firebaseConfigured: Boolean,
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("PERFUME STOCK", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            "Your fragrance wardrobe",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            "Track bottles and decants, keep a cloud Wishlist, and browse the Market even with cached data offline.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 28.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!firebaseConfigured) {
                    Text(
                        "Firebase configuration is missing. Check google-services.json and Firebase setup.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(onClick = onSignIn, enabled = firebaseConfigured, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign in")
                }
                OutlinedButton(onClick = onSignUp, enabled = firebaseConfigured, modifier = Modifier.fillMaxWidth()) {
                    Text("Create account")
                }
                OutlinedButton(onClick = onContinueAsGuest, modifier = Modifier.fillMaxWidth()) {
                    Text("Explore Market as Guest")
                }
            }
        }
    }
}
