package com.example.data.dao

import androidx.room.*
import com.example.data.model.Bucket
import com.example.data.model.Expense
import com.example.data.model.AllocationRule
import com.example.data.model.SystemConfig
import com.example.data.model.UnallocatedFunds
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    // Buckets
    @Query("SELECT * FROM buckets ORDER BY name ASC")
    fun getAllBuckets(): Flow<List<Bucket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBucket(bucket: Bucket)

    @Update
    suspend fun updateBucket(bucket: Bucket)

    @Delete
    suspend fun deleteBucket(bucket: Bucket)

    // Update bucket funding by ID
    @Query("UPDATE buckets SET currentAmount = :amount WHERE id = :id")
    suspend fun updateBucketFunding(id: Int, amount: Double)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    // Allocation Rules
    @Query("SELECT * FROM allocation_rules")
    fun getAllAllocationRules(): Flow<List<AllocationRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllocationRules(rules: List<AllocationRule>)

    @Update
    suspend fun updateAllocationRule(rule: AllocationRule)

    // Unallocated Funds
    @Query("SELECT balance FROM unallocated_funds WHERE id = 1 LIMIT 1")
    fun getUnallocatedCashFlow(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnallocatedFunds(funds: UnallocatedFunds)

    @Query("UPDATE unallocated_funds SET balance = balance + :amount WHERE id = 1")
    suspend fun addToUnallocatedFunds(amount: Double)

    @Query("UPDATE unallocated_funds SET balance = balance - :amount WHERE id = 1")
    suspend fun subtractFromUnallocatedFunds(amount: Double)

    // System Config (kept for backwards compatibility/migration)
    @Query("SELECT * FROM system_config WHERE id = 1 LIMIT 1")
    fun getSystemConfig(): Flow<SystemConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemConfig(config: SystemConfig)

    @Query("SELECT COUNT(*) FROM buckets")
    suspend fun getBucketsCount(): Int

    @Query("SELECT COUNT(*) FROM allocation_rules")
    suspend fun getAllocationRulesCount(): Int

    @Query("SELECT COUNT(*) FROM unallocated_funds WHERE id = 1")
    suspend fun getUnallocatedFundsCount(): Int

    @Query("SELECT COUNT(*) FROM system_config WHERE id = 1")
    suspend fun getSystemConfigCount(): Int
}
