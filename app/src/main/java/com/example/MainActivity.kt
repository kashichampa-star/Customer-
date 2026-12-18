package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CustomerEntity
import com.example.ui.LedgerViewModel
import com.example.ui.screens.CustomerDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.KashiDasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashiDasTheme {
                val viewModel: LedgerViewModel = viewModel()
                var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

                if (selectedCustomer != null) {
                    BackHandler {
                        selectedCustomer = null
                    }
                    CustomerDetailScreen(
                        customer = selectedCustomer!!,
                        viewModel = viewModel,
                        onBack = { selectedCustomer = null }
                    )
                } else {
                    HomeScreen(
                        viewModel = viewModel,
                        onCustomerClick = { customer ->
                            selectedCustomer = customer
                        }
                    )
                }
            }
        }
    }
}
