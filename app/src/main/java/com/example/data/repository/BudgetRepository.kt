package com.example.data.repository

import com.example.data.dao.FinanceDao
import com.example.data.model.Bucket
import com.example.data.model.Expense
import com.example.data.model.AllocationRule
import com.example.data.model.SystemConfig
import com.example.data.model.UnallocatedFunds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepository(private val financeDao: FinanceDao) {
    val allBuckets: Flow<List<Bucket>> = financeDao.getAllBuckets()
    val allExpenses: Flow<List<Expense>> = financeDao.getAllExpenses()
    val allAllocationRules: Flow<List<AllocationRule>> = financeDao.getAllAllocationRules()
    val systemConfig: Flow<SystemConfig?> = financeDao.getSystemConfig()
    
    // Stream unallocated cash using Flow<Double>
    val unallocatedCash: Flow<Double> = financeDao.getUnallocatedCashFlow().map { it ?: 0.0 }

    suspend fun insertBucket(bucket: Bucket) {
        financeDao.insertBucket(bucket)
    }

    suspend fun updateBucket(bucket: Bucket) {
        financeDao.updateBucket(bucket)
    }

    // Update bucket funding by ID
    suspend fun updateBucketFunding(id: Int, amount: Double) {
        financeDao.updateBucketFunding(id, amount)
    }

    // Add/Subtract from unallocated funds
    suspend fun addToUnallocatedFunds(amount: Double) {
        financeDao.addToUnallocatedFunds(amount)
    }

    suspend fun subtractFromUnallocatedFunds(amount: Double) {
        financeDao.subtractFromUnallocatedFunds(amount)
    }

    suspend fun deleteBucket(bucket: Bucket) {
        financeDao.deleteBucket(bucket)
    }

    suspend fun insertExpense(expense: Expense) {
        financeDao.insertExpense(expense)
    }

    suspend fun insertAllocationRules(rules: List<AllocationRule>) {
        financeDao.insertAllocationRules(rules)
    }

    suspend fun updateAllocationRule(rule: AllocationRule) {
        financeDao.updateAllocationRule(rule)
    }

    suspend fun updateSystemConfig(config: SystemConfig) {
        financeDao.insertSystemConfig(config)
    }

    suspend fun initializeDefaultDataIfNeeded() {
        if (financeDao.getSystemConfigCount() == 0) {
            financeDao.insertSystemConfig(
                SystemConfig(
                    id = 1,
                    unallocatedCash = 450.00,
                    currencyCode = "INR",
                    userName = "John Doe",
                    userEmail = "ebintom94@gmail.com"
                )
            )
        }
        if (financeDao.getUnallocatedFundsCount() == 0) {
            financeDao.insertUnallocatedFunds(
                UnallocatedFunds(
                    id = 1,
                    balance = 450.00
                )
            )
        }
        if (financeDao.getAllocationRulesCount() == 0) {
            financeDao.insertAllocationRules(
                listOf(
                    AllocationRule(id = 1, category = "Needs", percentage = 50),
                    AllocationRule(id = 2, category = "Aspirational", percentage = 30),
                    AllocationRule(id = 3, category = "Unallocated Savings", percentage = 20)
                )
            )
        }
        if (financeDao.getBucketsCount() == 0) {
            financeDao.insertBucket(Bucket(id = 1, name = "Rent & Utilities", type = "Need", targetAmount = 1200.00, currentAmount = 1200.00))
            financeDao.insertBucket(Bucket(id = 2, name = "Groceries", type = "Need", targetAmount = 400.00, currentAmount = 250.00))
            financeDao.insertBucket(Bucket(id = 3, name = "Health Insurance", type = "Need", targetAmount = 150.00, currentAmount = 75.00))
            financeDao.insertBucket(Bucket(id = 4, name = "Japan Trip Fund", type = "Aspirational", targetAmount = 3000.00, currentAmount = 1200.00))
            financeDao.insertBucket(Bucket(id = 5, name = "New Gaming Laptop", type = "Aspirational", targetAmount = 1500.00, currentAmount = 600.00))
            financeDao.insertBucket(Bucket(id = 6, name = "Emergency Fund Goal", type = "Aspirational", targetAmount = 5000.00, currentAmount = 1000.00))
        }
    }
}
