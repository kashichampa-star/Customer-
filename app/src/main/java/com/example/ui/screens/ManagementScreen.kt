package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BusinessPreferences
import com.example.data.CustomModuleEntity
import com.example.data.StaffEntity
import com.example.ui.LedgerViewModel
import com.example.ui.dialogs.AddCustomModuleDialog
import com.example.ui.dialogs.AddStaffDialog
import com.example.ui.dialogs.EditBusinessDialog
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen(viewModel: LedgerViewModel, onBack: (() -> Unit)? = null) {
    val context = LocalContext.current
    val businessPrefs = remember { BusinessPreferences(context) }
    var refreshKey by remember { mutableStateOf(0) }

    val staffList by viewModel.staffList.collectAsState(initial = emptyList())
    val customModules by viewModel.customModulesList.collectAsState(initial = emptyList())
    val customerSummaries by viewModel.customerSummaries.collectAsState()
    val totalYouGet by viewModel.totalYouGet.collectAsState()
    val totalYouGive by viewModel.totalYouGive.collectAsState()
    val cashbookEntries by viewModel.cashbookEntries.collectAsState(initial = emptyList())

    val totalCashIn = remember(cashbookEntries) { cashbookEntries.filter { it.type == "CASH_IN" }.sumOf { it.amount } }
    val totalCashOut = remember(cashbookEntries) { cashbookEntries.filter { it.type == "CASH_OUT" }.sumOf { it.amount } }

    var showAddStaffDialog by remember { mutableStateOf(false) }
    var showEditBusinessDialog by remember { mutableStateOf(false) }
    var showAddModuleDialog by remember { mutableStateOf(false) }
    var selectedModuleForEdit by remember { mutableStateOf<CustomModuleEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Master Control Panel - ${businessPrefs.businessName}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("management_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showEditBusinessDialog = true },
                        modifier = Modifier.testTag("edit_control_panel_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Control Panel", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddModuleDialog = true },
                modifier = Modifier.testTag("add_custom_module_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom Feature")
            }
        }
    ) { paddingVals ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Business Profile & Identity Control Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Business, contentDescription = null, tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(businessPrefs.businessName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("${businessPrefs.phoneNumber} • ${businessPrefs.businessSubtitle}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Button(
                            onClick = { showEditBusinessDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("open_control_panel_edit")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Business Profile & Control Panel")
                        }

                        Surface(
                            color = SuccessGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.QrCode, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Text("UPI ID: ${businessPrefs.upiId}", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.phonepe_qr),
                                    contentDescription = "Saved QR Code",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }
                }
            }

            // 2. Custom Extensible App Modules & Features Builder Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Custom App Modules & Features (${customModules.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    TextButton(onClick = {
                        selectedModuleForEdit = null
                        showAddModuleDialog = true
                    }) {
                        Text("+ Add New")
                    }
                }
            }

            if (customModules.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No custom modules added yet. Tap '+ Add New' to create custom categories, items, or reminders.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(customModules) { module ->
                    CustomModuleCard(
                        module = module,
                        onEdit = {
                            selectedModuleForEdit = module
                            showAddModuleDialog = true
                        },
                        onDelete = { viewModel.deleteCustomModule(module) }
                    )
                }
            }

            // 3. Financial Overview Control Card
            item {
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("App Financial Control Hub", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Divider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Customers:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${customerSummaries.size}", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total You'll Get (Market):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹$totalYouGet", fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total You'll Give (Due):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹$totalYouGive", fontWeight = FontWeight.Bold, color = ErrorRed)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Cashbook Balance:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${totalCashIn - totalCashOut}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. Staff & Payroll Management Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Staff & Payroll (${staffList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    TextButton(onClick = { showAddStaffDialog = true }) {
                        Text("+ Add Staff")
                    }
                }
            }

            if (staffList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No staff added yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(staffList) { staff ->
                    StaffCard(staff = staff, onDelete = { viewModel.deleteStaff(staff) })
                }
            }
        }
    }

    if (showAddStaffDialog) {
        AddStaffDialog(
            onDismiss = { showAddStaffDialog = false },
            onSaveStaff = { name, role, phone, salary ->
                viewModel.addStaff(name, role, phone, salary)
            }
        )
    }

    if (showEditBusinessDialog) {
        EditBusinessDialog(
            preferences = businessPrefs,
            onDismiss = { showEditBusinessDialog = false },
            onSave = {
                refreshKey++
            }
        )
    }

    if (showAddModuleDialog) {
        AddCustomModuleDialog(
            moduleToEdit = selectedModuleForEdit,
            onDismiss = {
                showAddModuleDialog = false
                selectedModuleForEdit = null
            },
            onSaveModule = { name, category, desc, value ->
                viewModel.addCustomModule(name, category, desc, value, selectedModuleForEdit?.id ?: 0L)
                selectedModuleForEdit = null
            }
        )
    }
}

@Composable
fun CustomModuleCard(module: CustomModuleEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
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
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = module.category,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = module.moduleName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = module.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (module.value.isNotBlank()) {
                    Text(text = "Value: ${module.value}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp).testTag("edit_module_button")) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Module", tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp).testTag("delete_module_button")) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Module", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun StaffCard(staff: StaffEntity, onDelete: () -> Unit) {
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
                Text(text = staff.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "${staff.role} • ${staff.phoneNumber}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (staff.salary > 0) {
                    Text(text = "Salary: ₹${staff.salary}/month", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_staff_button")) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Staff", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
