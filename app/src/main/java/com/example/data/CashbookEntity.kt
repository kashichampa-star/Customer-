package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cashbook")
data class CashbookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Double,
    val type: String, // "CASH_IN" or "CASH_OUT"
    val remark: String = "",
    val date: Long = System.currentTimeMillis()
)
