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
fun CashEntryDialog(
    initialType: String, // "CASH_IN" or "CASH_OUT"
    onDismiss: () -> Unit,
    onSaveCashEntry: (amount: Double, type: String, remark: String) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(initialType) }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == "CASH_IN") "Add Cash In" else "Add Cash Out") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { type = "CASH_IN" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "CASH_IN") SuccessGreen else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "CASH_IN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f).testTag("cash_in_type_button")
                    ) {
                        Text("Cash In (+)")
                    }

                    Button(
                        onClick = { type = "CASH_OUT" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "CASH_OUT") ErrorRed else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "CASH_OUT") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f).testTag("cash_out_type_button")
                    ) {
                        Text("Cash Out (-)")
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("cash_amount_input")
                )

                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it },
                    label = { Text("Remark / Description") },
                    modifier = Modifier.fillMaxWidth().testTag("cash_remark_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        onSaveCashEntry(amount, type, remark.trim())
                        onDismiss()
                    }
                },
                enabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.testTag("save_cash_button")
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
