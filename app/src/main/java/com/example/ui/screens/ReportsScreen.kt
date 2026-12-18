package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LedgerViewModel
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: LedgerViewModel, onBack: (() -> Unit)? = null) {
    val totalYouGet by viewModel.totalYouGet.collectAsState()
    val totalYouGive by viewModel.totalYouGive.collectAsState()
    val customers by viewModel.customerSummaries.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    val totalGave = remember(transactions) {
        transactions.filter { it.type == "GAVE" }.sumOf { it.amount }
    }
    val totalGot = remember(transactions) {
        transactions.filter { it.type == "GOT" }.sumOf { it.amount }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Business Reports - Kashi Das", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("reports_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Overall Ledger Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total You'll Get (Market):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$totalYouGet", fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total You'll Give (Supplier/Due):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$totalYouGive", fontWeight = FontWeight.Bold, color = ErrorRed)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Credit Given (Gave):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$totalGave", fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payment Received (Got):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$totalGot", fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Active Customers:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${customers.size}", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Kashi Das Ledger Info", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "All records are saved securely on your device. You can share PDF statements directly with your customers via WhatsApp or SMS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
