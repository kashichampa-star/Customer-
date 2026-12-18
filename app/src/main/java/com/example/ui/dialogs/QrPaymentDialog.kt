package com.example.ui.dialogs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPaymentDialog(
    initialAmount: Double,
    onDismiss: () -> Unit,
    onPaymentCollected: (Double) -> Unit
) {
    var amountStr by remember { mutableStateOf(if (initialAmount > 0) initialAmount.toString() else "") }
    var upiId by remember { mutableStateOf("8822340363@paytm") }
    var showSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Kashi Das UPI QR Payment", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = SuccessGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Text("Receiving money on Kashi Das UPI", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }

                Text("UPI ID: $upiId", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Card(
                    modifier = Modifier
                        .size(220.dp)
                        .padding(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasWidth = size.width
                            val canvasHeight = size.height
                            val cellSize = canvasWidth / 21f

                            fun drawFinder(startX: Float, startY: Float) {
                                drawRect(Color.Black, Offset(startX, startY), Size(cellSize * 7, cellSize * 7))
                                drawRect(Color.White, Offset(startX + cellSize, startY + cellSize), Size(cellSize * 5, cellSize * 5))
                                drawRect(Color.Black, Offset(startX + cellSize * 2, startY + cellSize * 2), Size(cellSize * 3, cellSize * 3))
                            }

                            drawFinder(0f, 0f)
                            drawFinder(canvasWidth - cellSize * 7, 0f)
                            drawFinder(0f, canvasHeight - cellSize * 7)

                            for (i in 0..20) {
                                for (j in 0..20) {
                                    if ((i + j) % 3 == 0 && !((i < 7 && j < 7) || (i > 13 && j < 7) || (i < 7 && j > 13))) {
                                        drawRect(Color.Black, Offset(i * cellSize, j * cellSize), Size(cellSize * 0.8f, cellSize * 0.8f))
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("₹", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Enter Amount to Request (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("qr_amount_input")
                )

                if (showSuccess) {
                    Text(
                        "Payment Successful! Recorded in Khata.",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        showSuccess = true
                        onPaymentCollected(amt)
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("simulate_payment_button")
            ) {
                Text(if ((amountStr.toDoubleOrNull() ?: 0.0) > 0) "Simulate Customer Payment" else "Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
