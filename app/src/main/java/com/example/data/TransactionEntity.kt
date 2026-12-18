package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val customerId: Long,
    val amount: Double,
    val type: String, // "GAVE" (You Gave) or "GOT" (You Got)
    val note: String = "",
    val billNumber: String = "",
    val date: Long = System.currentTimeMillis()
)
