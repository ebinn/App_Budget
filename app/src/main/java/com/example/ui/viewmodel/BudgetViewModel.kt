package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Bucket
import com.example.data.model.Expense
import com.example.data.model.AllocationRule
import com.example.data.model.SystemConfig
import com.example.data.model.UnallocatedFunds
import com.example.data.repository.BudgetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BudgetUiState(
    val buckets: List<Bucket> = emptyList(),
    val rules: List<AllocationRule> = emptyList(),
    val unallocatedCash: Double = 0.0,
    val expenses: List<Expense> = emptyList(),
    val currencyCode: String = "INR",
    val userName: String = "John Doe",
    val userEmail: String = "ebintom94@gmail.com"
) {
    val totalNeedsTarget: Double get() = buckets.filter { it.type == "Need" }.sumOf { it.targetAmount }
    val totalNeedsFunded: Double get() = buckets.filter { it.type == "Need" }.sumOf { it.currentAmount }
    val totalAspirationalTarget: Double get() = buckets.filter { it.type == "Aspirational" }.sumOf { it.targetAmount }
    val totalAspirationalFunded: Double get() = buckets.filter { it.type == "Aspirational" }.sumOf { it.currentAmount }
}

class BudgetViewModel(private val repository: BudgetRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            try {
                repository.initializeDefaultDataIfNeeded()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val incomePhrases = listOf(
        "Alert: You are temporarily no longer broke!",
        "Salary successfully hijacked by your future self.",
        "Look at you, contributing to society. Your buckets are proud.",
        "Direct deposit detected. Initiating adult-mode deployment sequence."
    )

    val expensePhrases = listOf(
        "Oof. The bank account felt that one.",
        "Another crime committed against your net worth.",
        "Transaction logged. We won't tell your financial advisor if you don't.",
        "Is it a want? Is it a need? Too late, it's already in the database."
    )

    // Transient feedback stream for SnackBar UI
    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    fun showCustomNotification(message: String) {
        viewModelScope.launch {
            _toastMessage.emit(message)
        }
    }

    // Main UI State collecting Flow from repository
    val uiState: StateFlow<BudgetUiState> = combine(
        repository.allBuckets,
        repository.allAllocationRules,
        repository.allExpenses,
        repository.unallocatedCash,
        repository.systemConfig
    ) { buckets, rules, expenses, unallocatedCash, systemConfig ->
        BudgetUiState(
            buckets = buckets,
            rules = rules,
            unallocatedCash = unallocatedCash,
            expenses = expenses,
            currencyCode = systemConfig?.currencyCode ?: "INR",
            userName = systemConfig?.userName ?: "John Doe",
            userEmail = systemConfig?.userEmail ?: "ebintom94@gmail.com"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BudgetUiState()
    )

    // Interactive Action 1: Add paycheck and Auto-Allocate according to rules!
    fun allocateIncome(paycheckAmount: Double) {
        viewModelScope.launch {
            val state = uiState.value
            val rules = state.rules
            val buckets = state.buckets

            // Find percentages
            val needPercent = rules.find { it.category == "Needs" }?.percentage ?: 50
            val aspPercent = rules.find { it.category == "Aspirational" }?.percentage ?: 30
            val unallocatedPercent = rules.find { it.category == "Unallocated Savings" }?.percentage ?: 20

            // Dollar amounts to allocate
            var needsToAllocate = paycheckAmount * (needPercent / 100.0)
            val aspToAllocate = paycheckAmount * (aspPercent / 100.0)
            var unallocatedToAllocate = paycheckAmount * (unallocatedPercent / 100.0)

            // 1. ALLOCATE TO NEEDS
            val needsBuckets = buckets.filter { it.type == "Need" }
            val underfundedNeeds = needsBuckets.filter { it.currentAmount < it.targetAmount }
            var updatedBuckets = buckets.toMutableList()

            if (underfundedNeeds.isNotEmpty() && needsToAllocate > 0) {
                val totalNeededForNeeds = underfundedNeeds.sumOf { it.targetAmount - it.currentAmount }
                
                if (needsToAllocate >= totalNeededForNeeds) {
                    // All underfunded needs are now fully funded
                    for (bucket in underfundedNeeds) {
                        val index = updatedBuckets.indexOfFirst { it.id == bucket.id }
                        if (index != -1) {
                            updatedBuckets[index] = bucket.copy(currentAmount = bucket.targetAmount)
                        }
                    }
                    // Remaining leaks to Unallocated Savings
                    val leftover = needsToAllocate - totalNeededForNeeds
                    unallocatedToAllocate += leftover
                } else {
                    // Proportional distribution based on what each bucket still needs
                    for (bucket in underfundedNeeds) {
                        val neededForThis = bucket.targetAmount - bucket.currentAmount
                        val proportion = neededForThis / totalNeededForNeeds
                        val addedAmount = needsToAllocate * proportion
                        
                        val index = updatedBuckets.indexOfFirst { it.id == bucket.id }
                        if (index != -1) {
                            val newFunded = (bucket.currentAmount + addedAmount).coerceAtMost(bucket.targetAmount)
                            updatedBuckets[index] = bucket.copy(currentAmount = newFunded)
                        }
                    }
                }
            } else {
                // If there are no underfunded needs, all needsToAllocate leaks to Unallocated Savings
                unallocatedToAllocate += needsToAllocate
            }

            // 2. ALLOCATE TO ASPIRATIONAL
            val aspBuckets = buckets.filter { it.type == "Aspirational" }
            val underfundedAsp = aspBuckets.filter { it.currentAmount < it.targetAmount }

            if (underfundedAsp.isNotEmpty() && aspToAllocate > 0) {
                // Distribute proportionally to how much goal space they have
                val totalRemainingGoal = underfundedAsp.sumOf { it.targetAmount - it.currentAmount }
                
                for (bucket in underfundedAsp) {
                    val remainingGoalForThis = bucket.targetAmount - bucket.currentAmount
                    val proportion = remainingGoalForThis / totalRemainingGoal
                    val addedAmount = aspToAllocate * proportion
                    
                    val index = updatedBuckets.indexOfFirst { it.id == bucket.id }
                    if (index != -1) {
                        val newFunded = (bucket.currentAmount + addedAmount).coerceAtMost(bucket.targetAmount)
                        updatedBuckets[index] = bucket.copy(currentAmount = newFunded)
                    }
                }
            } else {
                // If no aspirational buckets or they're fully funded, it leaks to Unallocated
                unallocatedToAllocate += aspToAllocate
            }

            // Write all updated buckets back to repository
            for (bucket in updatedBuckets) {
                repository.updateBucket(bucket)
            }

            // 3. ALLOCATE TO UNALLOCATED SAVINGS
            repository.addToUnallocatedFunds(unallocatedToAllocate)

            _toastMessage.emit(incomePhrases.random())
        }
    }

    // Interactive Action 2: Reset rules (allows user to try out various rules)
    fun updateRules(needsPercent: Int, aspirationalPercent: Int) {
        viewModelScope.launch {
            val unallocated = 100 - needsPercent - aspirationalPercent
            val updatedRules = listOf(
                AllocationRule(id = 1, category = "Needs", percentage = needsPercent),
                AllocationRule(id = 2, category = "Aspirational", percentage = aspirationalPercent),
                AllocationRule(id = 3, category = "Unallocated Savings", percentage = unallocated.coerceAtLeast(0))
            )
            repository.insertAllocationRules(updatedRules)
        }
    }

    // Interactive Action 3: Log expense and deduct from bucket
    fun logQuickExpense(amount: Double, description: String, bucketId: Int) {
        viewModelScope.launch {
            val state = uiState.value
            val bucket = state.buckets.find { it.id == bucketId } ?: return@launch

            // Create expense record
            val expense = Expense(
                amount = amount,
                description = description,
                date = System.currentTimeMillis(),
                bucketId = bucketId
            )
            repository.insertExpense(expense)

            // Deduct from bucket (coerce to minimum 0)
            val newAmount = (bucket.currentAmount - amount).coerceAtLeast(0.0)
            repository.updateBucketFunding(bucketId, newAmount)

            _toastMessage.emit(expensePhrases.random())
        }
    }

    // Interactive Action 4: Take from Unallocated Savings to manual fund a bucket (Manual override option!)
    fun manuallyFundBucket(bucketId: Int, amount: Double) {
        viewModelScope.launch {
            val state = uiState.value
            val bucket = state.buckets.find { it.id == bucketId } ?: return@launch
            val available = state.unallocatedCash

            val actualToFund = amount.coerceAtMost(available)
            if (actualToFund <= 0) return@launch

            val newAmount = (bucket.currentAmount + actualToFund).coerceAtMost(bucket.targetAmount)
            repository.updateBucketFunding(bucketId, newAmount)
            
            repository.subtractFromUnallocatedFunds(actualToFund)
        }
    }

    // Atomic distribution of all unallocated funds proportionally among underfunded buckets
    fun distributeUnallocatedCash() {
        viewModelScope.launch {
            val state = uiState.value
            val underfunded = state.buckets.filter { it.currentAmount < it.targetAmount }
            val totalNeeded = underfunded.sumOf { it.targetAmount - it.currentAmount }
            val available = state.unallocatedCash

            if (totalNeeded <= 0 || available <= 0) return@launch

            // Track how much we distribute to subtract accurately at the end
            var totalDistributed = 0.0
            for (bucket in underfunded) {
                val needed = bucket.targetAmount - bucket.currentAmount
                val proportion = needed / totalNeeded
                val amountToFund = available * proportion
                if (amountToFund > 0) {
                    val actualToFund = amountToFund.coerceAtMost(needed)
                    val newAmount = (bucket.currentAmount + actualToFund).coerceAtMost(bucket.targetAmount)
                    repository.updateBucketFunding(bucket.id, newAmount)
                    totalDistributed += actualToFund
                }
            }

            if (totalDistributed > 0) {
                repository.subtractFromUnallocatedFunds(totalDistributed.coerceAtMost(available))
                _toastMessage.emit("Successfully distributed funds proportionally!")
            }
        }
    }

    fun selectCurrency(currencyCode: String) {
        viewModelScope.launch {
            val state = uiState.value
            repository.updateSystemConfig(
                SystemConfig(
                    id = 1,
                    unallocatedCash = state.unallocatedCash,
                    currencyCode = currencyCode,
                    userName = state.userName,
                    userEmail = state.userEmail
                )
            )
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            val state = uiState.value
            repository.updateSystemConfig(
                SystemConfig(
                    id = 1,
                    unallocatedCash = state.unallocatedCash,
                    currencyCode = state.currencyCode,
                    userName = name,
                    userEmail = email
                )
            )
            _toastMessage.emit("Profile updated successfully!")
        }
    }

    fun addBucket(name: String, type: String, targetAmount: Double) {
        viewModelScope.launch {
            val bucket = Bucket(
                name = name,
                type = type,
                targetAmount = targetAmount,
                currentAmount = 0.0
            )
            repository.insertBucket(bucket)
        }
    }

    fun deleteBucket(bucket: Bucket) {
        viewModelScope.launch {
            if (bucket.currentAmount > 0) {
                repository.addToUnallocatedFunds(bucket.currentAmount)
            }
            repository.deleteBucket(bucket)
        }
    }
}

class BudgetViewModelFactory(private val repository: BudgetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BudgetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BudgetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
