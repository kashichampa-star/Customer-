package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerEntity
import com.example.data.TransactionEntity
import com.example.ui.LedgerViewModel
import com.example.ui.dialogs.AddTransactionDialog
import com.example.ui.dialogs.QrPaymentDialog
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customer: CustomerEntity,
    viewModel: LedgerViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val transactions by viewModel.getTransactionsForCustomer(customer.id).collectAsState(initial = emptyList())
    var showAddTxDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var initialTxType by remember { mutableStateOf("GAVE") }

    val netBalance = remember(transactions) {
        var bal = 0.0
        for (tx in transactions) {
            if (tx.type == "GAVE") bal += tx.amount
            else if (tx.type == "GOT") bal -= tx.amount
        }
        bal
    }

    val sendSmsReminder = {
        if (customer.phoneNumber.isNotBlank()) {
            val balanceText = when {
                netBalance > 0 -> "You'll Get ₹$netBalance"
                netBalance < 0 -> "You'll Give ₹${kotlin.math.abs(netBalance)}"
                else -> "Settled Up (₹0)"
            }
            try {
                val smsIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                    data = android.net.Uri.parse("smsto:${customer.phoneNumber}")
                    putExtra("sms_body", "Dear ${customer.name}, your balance with Kashi Das is $balanceText. Please settle your account. Thank you.")
                }
                context.startActivity(smsIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!customer.photoUri.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            ) {
                                coil.compose.AsyncImage(
                                    model = customer.photoUri,
                                    contentDescription = customer.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                        }
                        Column {
                            Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            if (customer.phoneNumber.isNotBlank()) {
                                Text(customer.phoneNumber, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (customer.phoneNumber.isNotBlank()) {
                        IconButton(
                            onClick = sendSmsReminder,
                            modifier = Modifier.testTag("send_sms_button")
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = "Send Balance SMS", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(
                        onClick = { showQrDialog = true },
                        modifier = Modifier.testTag("qr_scanner_button")
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Accept UPI QR Payment", tint = MaterialTheme.colorScheme.primary)
                    }
                    if (customer.phoneNumber.isNotBlank()) {
                        IconButton(onClick = { /* Call action */ }, modifier = Modifier.testTag("call_button")) {
                            Icon(Icons.Default.Phone, contentDescription = "Call Customer", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = {
                            initialTxType = "GAVE"
                            showAddTxDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("you_gave_button")
                    ) {
                        Text("YOU GAVE (-)", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            initialTxType = "GOT"
                            showAddTxDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("you_got_button")
                    ) {
                        Text("YOU GOT (+)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = when {
                    netBalance > 0 -> SuccessGreen.copy(alpha = 0.12f)
                    netBalance < 0 -> ErrorRed.copy(alpha = 0.12f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = when {
                                netBalance > 0 -> "You'll Get"
                                netBalance < 0 -> "You'll Give"
                                else -> "Settled Up"
                            },
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (customer.phoneNumber.isNotBlank()) {
                            TextButton(
                                onClick = sendSmsReminder,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(24.dp).testTag("sms_reminder_text_button")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send Balance SMS", fontSize = 11.sp)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${kotlin.math.abs(netBalance)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = when {
                                netBalance > 0 -> SuccessGreen
                                netBalance < 0 -> ErrorRed
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { showQrDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("qr_pay_banner_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("QR Pay", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No transactions yet. Tap 'You Gave' or 'You Got' or use UPI QR Pay.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions) { tx ->
                        TransactionCard(tx = tx, onDelete = { viewModel.deleteTransaction(tx) })
                    }
                }
            }
        }
    }

    if (showAddTxDialog) {
        AddTransactionDialog(
            customerName = customer.name,
            initialType = initialTxType,
            onDismiss = { showAddTxDialog = false },
            onSaveTransaction = { amount, type, note, billNum ->
                viewModel.addTransaction(customer.id, amount, type, note, billNum)
            }
        )
    }

    if (showQrDialog) {
        QrPaymentDialog(
            initialAmount = if (netBalance > 0) netBalance else 0.0,
            onDismiss = { showQrDialog = false },
            onPaymentCollected = { amt ->
                viewModel.addTransaction(
                    customerId = customer.id,
                    amount = amt,
                    type = "GOT",
                    note = "Received via UPI QR Payment",
                    billNumber = ""
                )
                showQrDialog = false
            }
        )
    }
}

@Composable
fun TransactionCard(tx: TransactionEntity, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(tx.date))
    val isGave = tx.type == "GAVE"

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
                    text = if (isGave) "You Gave" else "You Got",
                    fontWeight = FontWeight.Bold,
                    color = if (isGave) ErrorRed else SuccessGreen
                )
                if (tx.note.isNotBlank()) {
                    Text(text = tx.note, style = MaterialTheme.typography.bodyMedium)
                }
                if (tx.billNumber.isNotBlank()) {
                    Text(text = "Bill: ${tx.billNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isGave) "- " else "+ "}₹${tx.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isGave) ErrorRed else SuccessGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).testTag("delete_tx_button")) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
