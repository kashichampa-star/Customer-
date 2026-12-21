package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CustomModuleEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomModuleDialog(
    moduleToEdit: CustomModuleEntity? = null,
    onDismiss: () -> Unit,
    onSaveModule: (name: String, category: String, desc: String, value: String) -> Unit
) {
    var moduleName by remember { mutableStateOf(moduleToEdit?.moduleName ?: "") }
    var category by remember { mutableStateOf(moduleToEdit?.category ?: "Custom Feature") }
    var description by remember { mutableStateOf(moduleToEdit?.description ?: "") }
    var value by remember { mutableStateOf(moduleToEdit?.value ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (moduleToEdit != null) "Edit Custom Module" else "Add Custom App Module / Item") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = moduleName,
                    onValueChange = { moduleName = it },
                    label = { Text("Module / Feature Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("module_name_input")
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Inventory, Reminder)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("module_category_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Details *") },
                    modifier = Modifier.fillMaxWidth().testTag("module_desc_input")
                )

                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value / Extra Info (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("module_value_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (moduleName.isNotBlank() && description.isNotBlank()) {
                        onSaveModule(moduleName.trim(), category.trim(), description.trim(), value.trim())
                        onDismiss()
                    }
                },
                enabled = moduleName.isNotBlank() && description.isNotBlank(),
                modifier = Modifier.testTag("save_module_button")
            ) {
                Text(if (moduleToEdit != null) "Update" else "Add Module")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
