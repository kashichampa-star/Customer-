package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CashbookEntity
import com.example.ui.LedgerViewModel
import com.example.ui.dialogs.CashEntryDialog
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashbookScreen(viewModel: LedgerViewModel, onBack: (() -> Unit)? = null) {
    val entries by viewModel.cashbookEntries.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var initialCashType by remember { mutableStateOf("CASH_IN") }

    val totalCashIn = remember(entries) {
        entries.filter { it.type == "CASH_IN" }.sumOf { it.amount }
    }
    val totalCashOut = remember(entries) {
        entries.filter { it.type == "CASH_OUT" }.sumOf { it.amount }
    }
    val netCash = totalCashIn - totalCashOut

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cashbook - Kashi Das", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("cashbook_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    initialCashType = "CASH_IN"
                    showAddDialog = true
                },
                modifier = Modifier.testTag("add_cash_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Cash Entry")
            }
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Cash In (+)", color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        Text("₹$totalCashIn", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SuccessGreen)
                    }
                    Divider(modifier = Modifier.height(40.dp).width(1.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Cash Out (-)", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                        Text("₹$totalCashOut", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ErrorRed)
                    }
                    Divider(modifier = Modifier.height(40.dp).width(1.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Balance", fontWeight = FontWeight.SemiBold)
                        Text("₹$netCash", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No cash entries recorded yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries) { entry ->
                        CashEntryCard(entry = entry, onDelete = { viewModel.deleteCashbookEntry(entry) })
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CashEntryDialog(
            initialType = initialCashType,
            onDismiss = { showAddDialog = false },
            onSaveCashEntry = { amount, type, remark ->
                viewModel.addCashbookEntry(amount, type, remark)
            }
        )
    }
}

@Composable
fun CashEntryCard(entry: CashbookEntity, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(entry.date))
    val isIn = entry.type == "CASH_IN"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isIn) "Cash In" else "Cash Out",
                    fontWeight = FontWeight.Bold,
                    color = if (isIn) SuccessGreen else ErrorRed
                )
                if (entry.remark.isNotBlank()) {
                    Text(text = entry.remark, style = MaterialTheme.typography.bodyMedium)
                }
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isIn) "+ " else "- "}₹${entry.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isIn) SuccessGreen else ErrorRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).testTag("delete_cash_button")) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
