package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CashbookEntity
import com.example.data.CustomerEntity
import com.example.data.CustomModuleEntity
import com.example.data.LedgerDatabase
import com.example.data.LedgerRepository
import com.example.data.NoteEntity
import com.example.data.StaffEntity
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CustomerWithSummary(
    val customer: CustomerEntity,
    val netBalance: Double, // positive = you'll get, negative = you'll give
    val lastTransactionTime: Long
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LedgerRepository

    init {
        val db = LedgerDatabase.getDatabase(application)
        repository = LedgerRepository(db.ledgerDao())
    }

    val customers: StateFlow<List<CustomerEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cashbookEntries: StateFlow<List<CashbookEntity>> = repository.allCashbook
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staffList: StateFlow<List<StaffEntity>> = repository.allStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notesList: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customModulesList: StateFlow<List<CustomModuleEntity>> = repository.allCustomModules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined state for customers with calculated balances
    val customerSummaries: StateFlow<List<CustomerWithSummary>> = combine(
        repository.allCustomers,
        repository.allTransactions
    ) { customerList, transactionList ->
        val txMap = transactionList.groupBy { it.customerId }
        customerList.map { cust ->
            val custTxs = txMap[cust.id] ?: emptyList()
            var balance = 0.0 // positive = you'll get (gave > got), negative = you'll give (got > gave)
            var lastTime = cust.createdAt
            for (tx in custTxs) {
                if (tx.date > lastTime) {
                    lastTime = tx.date
                }
                if (tx.type == "GAVE") {
                    balance += tx.amount
                } else if (tx.type == "GOT") {
                    balance -= tx.amount
                }
            }
            CustomerWithSummary(
                customer = cust,
                netBalance = balance,
                lastTransactionTime = lastTime
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalYouGet: StateFlow<Double> = combine(customerSummaries) { summaries ->
        summaries.firstOrNull()?.filter { it.netBalance > 0 }?.sumOf { it.netBalance } ?: 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalYouGive: StateFlow<Double> = combine(customerSummaries) { summaries ->
        summaries.firstOrNull()?.filter { it.netBalance < 0 }?.sumOf { kotlin.math.abs(it.netBalance) } ?: 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addCustomer(name: String, phoneNumber: String, type: String = "CUSTOMER", photoUri: String? = null, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertCustomer(CustomerEntity(name = name, phoneNumber = phoneNumber, type = type, photoUri = photoUri))
            onComplete(id)
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun addTransaction(customerId: Long, amount: Double, type: String, note: String, billNumber: String = "") {
        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    note = note,
                    billNumber = billNumber
                )
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun addCashbookEntry(amount: Double, type: String, remark: String) {
        viewModelScope.launch {
            repository.insertCashbookEntry(
                CashbookEntity(
                    amount = amount,
                    type = type,
                    remark = remark
                )
            )
        }
    }

    fun deleteCashbookEntry(entry: CashbookEntity) {
        viewModelScope.launch {
            repository.deleteCashbookEntry(entry)
        }
    }

    fun addStaff(name: String, role: String, phoneNumber: String, salary: Double) {
        viewModelScope.launch {
            repository.insertStaff(StaffEntity(name = name, role = role, phoneNumber = phoneNumber, salary = salary))
        }
    }

    fun deleteStaff(staff: StaffEntity) {
        viewModelScope.launch {
            repository.deleteStaff(staff)
        }
    }

    fun addNote(dateStr: String, title: String, content: String, id: Long = 0L) {
        viewModelScope.launch {
            repository.insertNote(NoteEntity(id = id, dateStr = dateStr, title = title, content = content))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun addCustomModule(moduleName: String, category: String, description: String, value: String = "", id: Long = 0L) {
        viewModelScope.launch {
            repository.insertCustomModule(
                CustomModuleEntity(
                    id = id,
                    moduleName = moduleName,
                    category = category,
                    description = description,
                    value = value
                )
            )
        }
    }

    fun deleteCustomModule(module: CustomModuleEntity) {
        viewModelScope.launch {
            repository.deleteCustomModule(module)
        }
    }

    fun getTransactionsForCustomer(customerId: Long): Flow<List<TransactionEntity>> {
        return repository.getTransactionsForCustomer(customerId)
    }
}
