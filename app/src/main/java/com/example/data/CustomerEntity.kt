package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val phoneNumber: String,
    val type: String = "CUSTOMER", // CUSTOMER or SUPPLIER
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
