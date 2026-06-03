package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.FinanceDao
import com.example.data.model.Bucket
import com.example.data.model.Expense
import com.example.data.model.AllocationRule
import com.example.data.model.SystemConfig
import com.example.data.model.UnallocatedFunds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Bucket::class, Expense::class, AllocationRule::class, SystemConfig::class, UnallocatedFunds::class],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bucketlist_budget_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            populateDatabase(db)
        }

        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
            super.onDestructiveMigration(db)
            populateDatabase(db)
        }

        private fun populateDatabase(db: SupportSQLiteDatabase) {
            try {
                // Initial Allocation Rules: 50% Needs, 30% Aspirational, 20% Unallocated Savings
                db.execSQL("INSERT OR REPLACE INTO allocation_rules (id, category, percentage) VALUES (1, 'Needs', 50)")
                db.execSQL("INSERT OR REPLACE INTO allocation_rules (id, category, percentage) VALUES (2, 'Aspirational', 30)")
                db.execSQL("INSERT OR REPLACE INTO allocation_rules (id, category, percentage) VALUES (3, 'Unallocated Savings', 20)")

                // Initial System Config (total unallocated money)
                db.execSQL("INSERT OR REPLACE INTO system_config (id, unallocatedCash, currencyCode, userName, userEmail) VALUES (1, 450.00, 'INR', 'John Doe', 'ebintom94@gmail.com')")
                db.execSQL("INSERT OR REPLACE INTO unallocated_funds (id, balance) VALUES (1, 450.00)")

                // Initial Custom Buckets
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (1, 'Rent & Utilities', 'Need', 1200.00, 1200.00)")
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (2, 'Groceries', 'Need', 400.00, 250.00)")
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (3, 'Health Insurance', 'Need', 150.00, 75.00)")
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (4, 'Japan Trip Fund', 'Aspirational', 3000.00, 1200.00)")
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (5, 'New Gaming Laptop', 'Aspirational', 1500.00, 600.00)")
                db.execSQL("INSERT OR REPLACE INTO buckets (id, name, type, targetAmount, currentAmount) VALUES (6, 'Emergency Fund Goal', 'Aspirational', 5000.00, 1000.00)")

                // Initial Expenses to show on high-fidelity ledger
                val timeNow = System.currentTimeMillis()
                db.execSQL("INSERT OR REPLACE INTO expenses (id, amount, description, date, bucketId) VALUES (1, 120.50, 'Weekly Groceries (Trader Joes)', ${timeNow - 86400000L * 2}, 2)")
                db.execSQL("INSERT OR REPLACE INTO expenses (id, amount, description, date, bucketId) VALUES (2, 15.00, 'Streaming service subscription', ${timeNow - 86400000L * 1}, 1)")
                db.execSQL("INSERT OR REPLACE INTO expenses (id, amount, description, date, bucketId) VALUES (3, 45.00, 'Prescription refill', ${timeNow - 86400000L * 3}, 3)")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
