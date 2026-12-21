package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BusinessPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBusinessDialog(
    preferences: BusinessPreferences,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    var name by remember { mutableStateOf(preferences.businessName) }
    var subtitle by remember { mutableStateOf(preferences.businessSubtitle) }
    var phone by remember { mutableStateOf(preferences.phoneNumber) }
    var upi by remember { mutableStateOf(preferences.upiId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Control Panel - Edit Business Profile") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Business / Owner Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_business_name_input")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Tagline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_business_subtitle_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("edit_business_phone_input")
                )

                OutlinedTextField(
                    value = upi,
                    onValueChange = { upi = it },
                    label = { Text("UPI ID / QR ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_business_upi_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        preferences.businessName = name.trim()
                        preferences.businessSubtitle = subtitle.trim()
                        preferences.phoneNumber = phone.trim()
                        preferences.upiId = upi.trim()
                        onSave()
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_business_control_panel")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
