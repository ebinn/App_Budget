package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buckets")
data class Bucket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "Need" or "Aspirational"
    val targetAmount: Double,
    val currentAmount: Double
)

@Entity(tableName = "unallocated_funds")
data class UnallocatedFunds(
    @PrimaryKey val id: Int = 1,
    val balance: Double
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val description: String,
    val date: Long,
    val bucketId: Int? = null
)

@Entity(tableName = "allocation_rules")
data class AllocationRule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Needs", "Aspirational", "Unallocated Savings"
    val percentage: Int
)

@Entity(tableName = "system_config")
data class SystemConfig(
    @PrimaryKey val id: Int = 1,
    val unallocatedCash: Double,
    val currencyCode: String = "INR",
    val userName: String = "John Doe",
    val userEmail: String = "ebintom94@gmail.com"
)
