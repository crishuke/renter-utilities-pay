package com.renterutilities.pay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.renterutilities.pay.domain.model.PaymentReceipt
import com.renterutilities.pay.domain.model.UtilityAccount
import com.renterutilities.pay.domain.model.UtilityCategory
import com.renterutilities.pay.ui.util.formatCents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    renterName: String,
    unitLabel: String,
    utilities: List<UtilityAccount>,
    paymentHistory: List<PaymentReceipt>,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onPay: (utilityId: String) -> Unit,
    onLogout: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My utilities") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = renterName,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                Text(
                    text = "Linked utility companies",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (utilities.isEmpty() && !isLoading) {
                item {
                    Text(
                        text = "No utilities linked yet. Pull to refresh or contact your property manager.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRefresh() }
                            .padding(8.dp),
                    )
                }
            }

            items(utilities, key = { it.id }) { utility ->
                UtilityCard(utility = utility, onPay = { onPay(utility.id) })
            }

            if (paymentHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent payments",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
                items(paymentHistory, key = { it.id }) { receipt ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(receipt.providerName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                formatCents(receipt.amountPaidCents),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                receipt.confirmationCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilityCard(
    utility: UtilityAccount,
    onPay: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPay),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = utility.category.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(utility.providerName, style = MaterialTheme.typography.titleMedium)
                Text(
                    utility.accountNumberMasked,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Due ${utility.dueDateIso}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatCents(utility.amountDueCents),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Payments,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text("Pay", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun UtilityCategory.icon(): ImageVector = when (this) {
    UtilityCategory.ELECTRIC -> Icons.Default.ElectricBolt
    UtilityCategory.GAS -> Icons.Default.LocalGasStation
    UtilityCategory.WATER -> Icons.Default.WaterDrop
    UtilityCategory.INTERNET -> Icons.Default.Wifi
    else -> Icons.Default.Payments
}
