package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_modules")
data class CustomModuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val moduleName: String,
    val category: String,
    val description: String,
    val value: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
