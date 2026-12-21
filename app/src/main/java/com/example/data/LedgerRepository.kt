package com.example.data

import kotlinx.coroutines.flow.Flow

class LedgerRepository(private val ledgerDao: LedgerDao) {

    val allCustomers: Flow<List<CustomerEntity>> = ledgerDao.getAllCustomers()
    val allTransactions: Flow<List<TransactionEntity>> = ledgerDao.getAllTransactions()
    val allCashbook: Flow<List<CashbookEntity>> = ledgerDao.getAllCashbookEntries()
    val allStaff: Flow<List<StaffEntity>> = ledgerDao.getAllStaff()
    val allNotes: Flow<List<NoteEntity>> = ledgerDao.getAllNotes()
    val allCustomModules: Flow<List<CustomModuleEntity>> = ledgerDao.getAllCustomModules()

    fun getTransactionsForCustomer(customerId: Long): Flow<List<TransactionEntity>> {
        return ledgerDao.getTransactionsForCustomer(customerId)
    }

    suspend fun insertCustomer(customer: CustomerEntity): Long {
        return ledgerDao.insertCustomer(customer)
    }

    suspend fun deleteCustomer(customer: CustomerEntity) {
        ledgerDao.deleteCustomer(customer)
    }

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return ledgerDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        ledgerDao.deleteTransaction(transaction)
    }

    suspend fun insertCashbookEntry(entry: CashbookEntity): Long {
        return ledgerDao.insertCashbookEntry(entry)
    }

    suspend fun deleteCashbookEntry(entry: CashbookEntity) {
        ledgerDao.deleteCashbookEntry(entry)
    }

    suspend fun insertStaff(staff: StaffEntity): Long {
        return ledgerDao.insertStaff(staff)
    }

    suspend fun deleteStaff(staff: StaffEntity) {
        ledgerDao.deleteStaff(staff)
    }

    suspend fun insertNote(note: NoteEntity): Long {
        return ledgerDao.insertNote(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        ledgerDao.deleteNote(note)
    }

    suspend fun insertCustomModule(module: CustomModuleEntity): Long {
        return ledgerDao.insertCustomModule(module)
    }

    suspend fun deleteCustomModule(module: CustomModuleEntity) {
        ledgerDao.deleteCustomModule(module)
    }
}
