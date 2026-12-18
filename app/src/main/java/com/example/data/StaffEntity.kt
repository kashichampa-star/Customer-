package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val role: String, // e.g. Manager, Cashier, Salesman
    val phoneNumber: String,
    val salary: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)
