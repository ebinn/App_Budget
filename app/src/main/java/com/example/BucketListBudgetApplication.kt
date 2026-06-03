package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.repository.BudgetRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class BucketListBudgetApplication : Application() {
    // No need to cancel this scope, it lives as long as the application
    val applicationScope = CoroutineScope(SupervisorJob())

    // Using lazy so the database and the repository are only created when they're needed
    // rather than when the application starts
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { BudgetRepository(database.financeDao()) }
}
