package com.example.perfumestockmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.perfumestockmanager.data.local.DecantTransactionEntity
import com.example.perfumestockmanager.data.local.PerfumeEntity

@Composable
fun PerfumeDetailScreen(
    perfume: PerfumeEntity?,
    recentTransactions: List<DecantTransactionEntity>,
    onEditClick: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onRecordDecant: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    if (perfume == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("Perfume not found")
            Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) { Text("Back") }
        }
        return
    }

    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showDecantDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("${perfume.brand} ${perfume.name}", style = MaterialTheme.typography.headlineSmall)
        DetailValue("Concentration", perfume.concentration ?: "-")
        DetailValue("Bottle volume", "${perfume.volumeMl} ml")
        DetailValue("Remaining", "${perfume.remainingMl} ml")
        DetailValue("Fragrance family", perfume.fragranceFamily ?: "-")
        DetailValue("Top notes", perfume.topNotes ?: "-")
        DetailValue("Heart notes", perfume.heartNotes ?: "-")
        DetailValue("Base notes", perfume.baseNotes ?: "-")
        DetailValue("Status", perfume.status)

        Text(
            "Decant transactions for this perfume: ${recentTransactions.size}",
            style = MaterialTheme.typography.titleSmall
        )
        recentTransactions.sortedByDescending { it.createdAt }.take(3).forEach { transaction ->
            Text("• ${transaction.amountMl} ml — ${transaction.priceKzt} ₸")
        }

        Button(
            onClick = { showDecantDialog = true },
            enabled = perfume.status == "owned" && perfume.remainingMl > 0,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Record decant") }
        Button(onClick = onEditClick, modifier = Modifier.fillMaxWidth()) { Text("Edit") }
        Button(onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Delete") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete perfume?") },
            text = { Text("This perfume will be removed from your collection. Decant history is preserved.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteConfirmed()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDecantDialog) {
        DecantDialog(
            remainingMl = perfume.remainingMl,
            onDismiss = { showDecantDialog = false },
            onConfirm = { amount, price ->
                showDecantDialog = false
                onRecordDecant(amount, price)
            }
        )
    }
}

@Composable
private fun DetailValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DecantDialog(
    remainingMl: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record decant") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Available: $remainingMl ml")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; localError = null },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; localError = null },
                    label = { Text("Price (KZT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (localError != null) {
                    Text(localError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toIntOrNull()
                val price = priceText.toIntOrNull()
                localError = when {
                    amount == null -> "Enter a valid amount"
                    amount <= 0 -> "Amount must be greater than 0"
                    amount > remainingMl -> "Amount cannot exceed remaining stock"
                    price == null -> "Enter a valid price"
                    price < 0 -> "Price cannot be negative"
                    else -> null
                }
                if (localError == null) onConfirm(amount!!, price!!)
            }) { Text("Record") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
