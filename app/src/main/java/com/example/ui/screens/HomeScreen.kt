package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessPreferences
import com.example.data.CustomerEntity
import com.example.ui.CustomerWithSummary
import com.example.ui.LedgerViewModel
import com.example.ui.dialogs.AddCustomerDialog
import com.example.ui.dialogs.EditBusinessDialog
import com.example.ui.dialogs.QrPaymentDialog
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: LedgerViewModel,
    onCustomerClick: (CustomerEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Customers, 1: Cashbook, 2: Reports, 3: Notes, 4: Management
    var searchQuery by remember { mutableStateOf("") }
    var filterOption by remember { mutableStateOf("ALL") } // ALL, GET, GIVE
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showEditBusinessDialog by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val businessPrefs = remember { BusinessPreferences(context) }

    val customerSummaries by viewModel.customerSummaries.collectAsState()
    val totalYouGet by viewModel.totalYouGet.collectAsState()
    val totalYouGive by viewModel.totalYouGive.collectAsState()

    if (selectedTab > 0) {
        BackHandler {
            selectedTab = 0
        }
    }

    val filteredCustomers = remember(customerSummaries, searchQuery, filterOption) {
        customerSummaries.filter { item ->
            val matchesSearch = item.customer.name.contains(searchQuery, ignoreCase = true) ||
                    item.customer.phoneNumber.contains(searchQuery)
            val matchesFilter = when (filterOption) {
                "GET" -> item.netBalance > 0
                "GIVE" -> item.netBalance < 0
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    when (selectedTab) {
        1 -> CashbookScreen(viewModel = viewModel, onBack = { selectedTab = 0 })
        2 -> ReportsScreen(viewModel = viewModel, onBack = { selectedTab = 0 })
        3 -> NotePadScreen(viewModel = viewModel, onBack = { selectedTab = 0 })
        4 -> ManagementScreen(viewModel = viewModel, onBack = { selectedTab = 0 })
        else -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { showHeaderMenu = true }
                                    .testTag("header_menu_click")
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("KD", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(businessPrefs.businessName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Menu", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("Tap for App Control Menu", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        },
                        actions = {
                            Box {
                                IconButton(
                                    onClick = { showHeaderMenu = true },
                                    modifier = Modifier.testTag("header_overflow_menu")
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = MaterialTheme.colorScheme.primary)
                                }

                                DropdownMenu(
                                    expanded = showHeaderMenu,
                                    onDismissRequest = { showHeaderMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Business Profile") },
                                        onClick = {
                                            showHeaderMenu = false
                                            showEditBusinessDialog = true
                                        },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Open Notepad / Notes") },
                                        onClick = {
                                            showHeaderMenu = false
                                            selectedTab = 3
                                        },
                                        leadingIcon = { Icon(Icons.Default.StickyNote2, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Business & Staff Management") },
                                        onClick = {
                                            showHeaderMenu = false
                                            selectedTab = 4
                                        },
                                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Financial Reports") },
                                        onClick = {
                                            showHeaderMenu = false
                                            selectedTab = 2
                                        },
                                        leadingIcon = { Icon(Icons.Default.Assessment, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Cashbook Ledger") },
                                        onClick = {
                                            showHeaderMenu = false
                                            selectedTab = 1
                                        },
                                        leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) }
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier.testTag("home_qr_button")
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "UPI QR Code", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Customers") },
                            label = { Text("Customers") },
                            modifier = Modifier.testTag("nav_customers_tab")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.Book, contentDescription = "Cashbook") },
                            label = { Text("Cashbook") },
                            modifier = Modifier.testTag("nav_cashbook_tab")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
                            label = { Text("Reports") },
                            modifier = Modifier.testTag("nav_reports_tab")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Default.StickyNote2, contentDescription = "Notes") },
                            label = { Text("Notes") },
                            modifier = Modifier.testTag("nav_notes_tab")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 4,
                            onClick = { selectedTab = 4 },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Management") },
                            label = { Text("Business") },
                            modifier = Modifier.testTag("nav_management_tab")
                        )
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { showAddCustomerDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Add Customer") },
                        text = { Text("Add Customer") },
                        modifier = Modifier.testTag("add_customer_fab")
                    )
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("You'll Get", color = SuccessGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("₹$totalYouGet", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = SuccessGreen)
                            }
                            Divider(modifier = Modifier.height(40.dp).width(1.dp))
                            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                                Text("You'll Give", color = ErrorRed, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("₹$totalYouGive", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ErrorRed)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search customer or phone number...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("customer_search_input"),
                        shape = MaterialTheme.shapes.medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterOption == "ALL",
                            onClick = { filterOption = "ALL" },
                            label = { Text("All (${customerSummaries.size})") },
                            modifier = Modifier.testTag("filter_all_chip")
                        )
                        FilterChip(
                            selected = filterOption == "GET",
                            onClick = { filterOption = "GET" },
                            label = { Text("You'll Get") },
                            modifier = Modifier.testTag("filter_get_chip")
                        )
                        FilterChip(
                            selected = filterOption == "GIVE",
                            onClick = { filterOption = "GIVE" },
                            label = { Text("You'll Give") },
                            modifier = Modifier.testTag("filter_give_chip")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredCustomers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No customers found. Tap 'Add Customer' to start recording khata.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredCustomers) { summary ->
                                CustomerItemCard(summary = summary, onClick = { onCustomerClick(summary.customer) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomerDialog) {
        AddCustomerDialog(
            onDismiss = { showAddCustomerDialog = false },
            onAddCustomer = { name, phone, type, photoUri ->
                viewModel.addCustomer(name, phone, type, photoUri)
            }
        )
    }

    if (showQrDialog) {
        QrPaymentDialog(
            initialAmount = 0.0,
            onDismiss = { showQrDialog = false },
            onPaymentCollected = { amt ->
                showQrDialog = false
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
}

@Composable
fun CustomerItemCard(summary: CustomerWithSummary, onClick: () -> Unit) {
    val cust = summary.customer
    val balance = summary.netBalance
    val initials = cust.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (!cust.photoUri.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = cust.photoUri,
                            contentDescription = cust.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Text(text = initials.ifEmpty { "KD" }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (cust.phoneNumber.isNotBlank()) {
                        Text(text = cust.phoneNumber, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = when {
                        balance > 0 -> "₹$balance"
                        balance < 0 -> "₹${kotlin.math.abs(balance)}"
                        else -> "₹0"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = when {
                        balance > 0 -> SuccessGreen
                        balance < 0 -> ErrorRed
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = when {
                        balance > 0 -> "You'll get"
                        balance < 0 -> "You'll give"
                        else -> "Settled"
                    },
                    fontSize = 12.sp,
                    color = when {
                        balance > 0 -> SuccessGreen
                        balance < 0 -> ErrorRed
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
