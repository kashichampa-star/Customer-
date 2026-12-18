package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    customerName: String,
    initialType: String, // "GAVE" or "GOT"
    onDismiss: () -> Unit,
    onSaveTransaction: (amount: Double, type: String, note: String, billNumber: String) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(initialType) }
    var note by remember { mutableStateOf("") }
    var billNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Transaction for $customerName") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type Switcher: Gave vs Got
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { type = "GAVE" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "GAVE") ErrorRed else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "GAVE") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f).testTag("gave_type_button")
                    ) {
                        Text("You Gave (-)")
                    }

                    Button(
                        onClick = { type = "GOT" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "GOT") SuccessGreen else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "GOT") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f).testTag("got_type_button")
                    ) {
                        Text("You Got (+)")
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes / Bill Details") },
                    modifier = Modifier.fillMaxWidth().testTag("transaction_note_input")
                )

                OutlinedTextField(
                    value = billNumber,
                    onValueChange = { billNumber = it },
                    label = { Text("Bill / Invoice No (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("transaction_bill_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        onSaveTransaction(amount, type, note.trim(), billNumber.trim())
                        onDismiss()
                    }
                },
                enabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.testTag("save_transaction_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
