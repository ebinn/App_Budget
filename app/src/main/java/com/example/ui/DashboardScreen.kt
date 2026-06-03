package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bucket
import com.example.data.model.Expense
import com.example.data.model.AllocationRule
import com.example.ui.viewmodel.BudgetUiState
import com.example.ui.viewmodel.BudgetViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: BudgetViewModel,
    onConfigureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showQuickPaycheckDialog by remember { mutableStateOf(false) }
    var quickPaycheckAmount by remember { mutableStateOf("1000.00") }
    var showAddExpenseSheet by remember { mutableStateOf(false) }

    var showAddBucketDialog by remember { mutableStateOf(false) }
    var addBucketType by remember { mutableStateOf("Need") } // "Need" or "Aspirational"
    var bucketNameInput by remember { mutableStateOf("") }
    var bucketTargetInput by remember { mutableStateOf("") }
    var bucketToDelete by remember { mutableStateOf<Bucket?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Card(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .testTag("glowing_snackbar"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.inverseSurface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Text(
                            text = data.visuals.message,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = "B",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "BrokeNoMore",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onConfigureClick,
                                modifier = Modifier.testTag("dashboard_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Configure Allocation Rules",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { showProfileDialog = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("dashboard_profile_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = getInitials(uiState.userName),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddExpenseSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Log Expense") },
                text = { Text("Log Expense") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_expense_fab")
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Section 1: Dashboard Balance Overview Card
            item {
                BalanceOverviewCard(
                    uiState = uiState,
                    onAddIncomeClick = { showQuickPaycheckDialog = true },
                    onDistributeClick = {
                        viewModel.distributeUnallocatedCash()
                    },
                    onCurrencyChange = { currencyCode ->
                        viewModel.selectCurrency(currencyCode)
                    }
                )
            }

            // Section 2: Allocation Rules Segment Card
            item {
                AllocationRulesCard(
                    rules = uiState.rules,
                    onSelectPreset = { needs, aspirational ->
                        viewModel.updateRules(needs, aspirational)
                    },
                    onConfigureClick = onConfigureClick
                )
            }

            // Section 2.5: Spending Category breakdown & patterns
            item {
                SpendsTrackerCard(uiState = uiState)
            }

            // Section 3: Smart Buckets List organized by status limits
            item {
                SectionHeader(
                    title = "Essential Needs Buckets",
                    subtitle = "Monthly continuous targets. Auto-allocated at 50%",
                    icon = Icons.Default.Check,
                    action = {
                        OutlinedButton(
                            onClick = {
                                addBucketType = "Need"
                                bucketNameInput = ""
                                bucketTargetInput = ""
                                showAddBucketDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("add_need_bucket_header_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Need Bucket",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            val needsBuckets = uiState.buckets.filter { it.type == "Need" }
            if (needsBuckets.isEmpty()) {
                item {
                    EmptyBucketPlaceholder(type = "Needs")
                }
            } else {
                items(needsBuckets, key = { it.id }) { bucket ->
                    BucketCard(
                        bucket = bucket,
                        uiState = uiState,
                        onAddManualFund = { viewModel.manuallyFundBucket(bucket.id, 50.0) },
                        onQuickExpense = { viewModel.logQuickExpense(50.0, "Need: ${bucket.name} Payment", bucket.id) },
                        onDeleteBucket = { bucketToDelete = bucket }
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Aspirational Savings Goals",
                    subtitle = "Long-term dream targets. Auto-allocated at 30%",
                    icon = Icons.Default.Star,
                    action = {
                        OutlinedButton(
                            onClick = {
                                addBucketType = "Aspirational"
                                bucketNameInput = ""
                                bucketTargetInput = ""
                                showAddBucketDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("add_aspirational_bucket_header_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Aspirational Bucket",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            val aspirationalBuckets = uiState.buckets.filter { it.type == "Aspirational" }
            if (aspirationalBuckets.isEmpty()) {
                item {
                    EmptyBucketPlaceholder(type = "Aspirational")
                }
            } else {
                items(aspirationalBuckets, key = { it.id }) { bucket ->
                    BucketCard(
                        bucket = bucket,
                        uiState = uiState,
                        onAddManualFund = { viewModel.manuallyFundBucket(bucket.id, 50.0) },
                        onQuickExpense = { viewModel.logQuickExpense(50.0, "Goal Spend: ${bucket.name}", bucket.id) },
                        onDeleteBucket = { bucketToDelete = bucket }
                    )
                }
            }

            // Section 4: Live Transaction Ledger
            item {
                SectionHeader(
                    title = "Real-time Expense & Savings Ledger",
                    subtitle = "Audited Room Database entries",
                    icon = Icons.Default.Settings
                )
            }

            if (uiState.expenses.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No logged transactions yet. Try allocating paycheck or making quick expense adjustments on the bucket cards!",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(uiState.expenses) { expense ->
                    val bucketName = uiState.buckets.find { it.id == expense.bucketId }?.name ?: "General"
                    ExpenseRow(expense = expense, bucketName = bucketName, currencyCode = uiState.currencyCode)
                }
            }
        }
    }

    // Quick Simulation dialog to test multi-bucket automatic allocation
    if (showQuickPaycheckDialog) {
        AlertDialog(
            onDismissRequest = { showQuickPaycheckDialog = false },
            title = {
                Text(
                    text = "Deposit Income (Simulate)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Simulate deposited income to test our smart allocation algorithm. The database will automatically distribute this amount based on your active % rules!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = quickPaycheckAmount,
                        onValueChange = { quickPaycheckAmount = it },
                        label = { Text("Income Amount (${getCurrencySymbol(uiState.currencyCode)})") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paycheck_amount_input"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = quickPaycheckAmount.toDoubleOrNull() ?: 1000.00
                        viewModel.allocateIncome(amount)
                        showQuickPaycheckDialog = false
                    },
                    modifier = Modifier.testTag("paycheck_confirm_button")
                ) {
                    Text("Auto-Allocate")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuickPaycheckDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddExpenseSheet) {
        AddExpenseBottomSheet(
            viewModel = viewModel,
            onDismissRequest = { showAddExpenseSheet = false }
        )
    }

    if (showAddBucketDialog) {
        val typeLabel = if (addBucketType == "Need") "Essential Need" else "Aspirational Goal"
        AlertDialog(
            onDismissRequest = { showAddBucketDialog = false },
            title = {
                Text(
                    text = "Add $typeLabel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = bucketNameInput,
                        onValueChange = { bucketNameInput = it },
                        label = { Text("Bucket Name") },
                        placeholder = { Text("e.g., Internet, Holiday Fund") },
                        modifier = Modifier.fillMaxWidth().testTag("add_bucket_name_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bucketTargetInput,
                        onValueChange = { bucketTargetInput = it },
                        label = { Text("Target Amount (${getCurrencySymbol(uiState.currencyCode)})") },
                        placeholder = { Text("0.00") },
                        modifier = Modifier.fillMaxWidth().testTag("add_bucket_target_input"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = bucketTargetInput.toDoubleOrNull() ?: 0.0
                        if (bucketNameInput.isNotBlank() && target > 0.0) {
                            viewModel.addBucket(
                                name = bucketNameInput.trim(),
                                type = addBucketType,
                                targetAmount = target
                            )
                            // Reset inputs
                            bucketNameInput = ""
                            bucketTargetInput = ""
                            showAddBucketDialog = false
                        }
                    },
                    enabled = bucketNameInput.isNotBlank() && (bucketTargetInput.toDoubleOrNull() ?: 0.0) > 0.0,
                    modifier = Modifier.testTag("add_bucket_confirm_btn")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        bucketNameInput = ""
                        bucketTargetInput = ""
                        showAddBucketDialog = false
                    },
                    modifier = Modifier.testTag("add_bucket_cancel_btn")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (bucketToDelete != null) {
        val b = bucketToDelete!!
        AlertDialog(
            onDismissRequest = { bucketToDelete = null },
            title = {
                Text(
                    text = "Delete Bucket?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val activeSymbol = getCurrencySymbol(uiState.currencyCode)
                val msg = if (b.currentAmount > 0) {
                    "Are you sure you want to delete \"${b.name}\"? Its remaining balance of $activeSymbol ${b.currentAmount} will be refunded back to your Unallocated Cash."
                } else {
                    "Are you sure you want to delete \"${b.name}\"?"
                }
                Text(text = msg)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBucket(b)
                        bucketToDelete = null
                    },
                    modifier = Modifier.testTag("delete_bucket_confirm_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { bucketToDelete = null },
                    modifier = Modifier.testTag("delete_bucket_cancel_btn")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showProfileDialog) {
        var isEditing by remember { mutableStateOf(false) }
        var editName by remember(uiState.userName) { mutableStateOf(uiState.userName) }
        var editEmail by remember(uiState.userEmail) { mutableStateOf(uiState.userEmail) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (isEditing) "Edit Profile" else "User Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isEditing) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                             ) {
                                Text(
                                    text = "PERSONAL INFORMATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                OutlinedTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = { Text("Display Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("profile_edit_name_input")
                                )
                                OutlinedTextField(
                                    value = editEmail,
                                    onValueChange = { editEmail = it },
                                    label = { Text("Email Address") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("profile_edit_email_input")
                                )
                             }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = getInitials(uiState.userName),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = uiState.userName,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = uiState.userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    ) {
                                        Text(
                                            text = "Premium Plan",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "ACCOUNT SUMMARY & STATS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Current Currency",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiState.currencyCode,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Active Buckets",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.buckets.size}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Logged Expenses",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.expenses.size} records",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Configured Rules",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.rules.size} categories",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (isEditing) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                isEditing = false
                                editName = uiState.userName
                                editEmail = uiState.userEmail
                            },
                            modifier = Modifier.testTag("profile_edit_cancel_btn")
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val trimmedName = editName.trim()
                                val trimmedEmail = editEmail.trim()
                                if (trimmedName.isNotEmpty() && trimmedEmail.isNotEmpty()) {
                                    viewModel.updateProfile(trimmedName, trimmedEmail)
                                    isEditing = false
                                } else {
                                    viewModel.showCustomNotification("Name and Email cannot be empty")
                                }
                            },
                            modifier = Modifier.testTag("profile_edit_save_btn")
                        ) {
                            Text("Save")
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                editName = uiState.userName
                                editEmail = uiState.userEmail
                                isEditing = true
                            },
                            modifier = Modifier.testTag("profile_edit_toggle_btn")
                        ) {
                            Text("Edit")
                        }
                        Button(
                            onClick = { showProfileDialog = false },
                            modifier = Modifier.testTag("profile_close_btn")
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun BalanceOverviewCard(
    uiState: BudgetUiState,
    onAddIncomeClick: () -> Unit,
    onDistributeClick: () -> Unit,
    onCurrencyChange: (String) -> Unit
) {
    val totalNeedsLeft = (uiState.totalNeedsTarget - uiState.totalNeedsFunded).coerceAtLeast(0.0)
    val totalAspirationalLeft = (uiState.totalAspirationalTarget - uiState.totalAspirationalFunded).coerceAtLeast(0.0)

    val contentColor = Color(0xFF21005D) // onPrimaryContainer violet equivalent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overview_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFD0BCFF) // Purple Container color
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UNALLOCATED BALANCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor.copy(alpha = 0.8f),
                    letterSpacing = 1.5.sp
                )

                // Currency selector dropdown pill
                var currencyDropdownExpanded by remember { mutableStateOf(false) }
                Box {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier
                            .clickable { currencyDropdownExpanded = true }
                            .testTag("currency_selector_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = uiState.currencyCode,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = contentColor
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Change Currency",
                                tint = contentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = currencyDropdownExpanded,
                        onDismissRequest = { currencyDropdownExpanded = false }
                    ) {
                        listOf("QAR", "INR", "NZD").forEach { currency ->
                            DropdownMenuItem(
                                text = { Text(currency, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    onCurrencyChange(currency)
                                    currencyDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("currency_option_$currency")
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatCurrency(uiState.unallocatedCash, uiState.currencyCode),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = contentColor,
                    fontSize = 32.sp,
                    modifier = Modifier.testTag("unallocated_cash_text")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDistributeClick,
                    shape = RoundedCornerShape(24.dp), // Pill
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6750A4), // Deep Purple
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("distribute_btn"),
                    enabled = uiState.unallocatedCash > 0.0
                ) {
                    Text("Distribute", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Button(
                    onClick = onAddIncomeClick,
                    shape = RoundedCornerShape(24.dp), // Pill
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.4f),
                        contentColor = contentColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("deposit_income_btn")
                ) {
                    Text("Add Income", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(color = contentColor.copy(alpha = 0.15f))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Short stats
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Needs Funded",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${formatCurrency(uiState.totalNeedsFunded, uiState.currencyCode)} / ${formatCurrency(uiState.totalNeedsTarget, uiState.currencyCode)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = if (totalNeedsLeft > 0) "${formatCurrency(totalNeedsLeft, uiState.currencyCode)} needed" else "100% Fully Funded 🎉",
                        fontSize = 10.sp,
                        color = if (totalNeedsLeft > 0) contentColor.copy(alpha = 0.6f) else Color(0xFF0F9D58),
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Aspirational Dream",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${formatCurrency(uiState.totalAspirationalFunded, uiState.currencyCode)} / ${formatCurrency(uiState.totalAspirationalTarget, uiState.currencyCode)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = if (totalAspirationalLeft > 0) "${formatCurrency(totalAspirationalLeft, uiState.currencyCode)} left" else "All Dreams Funded! 🥳",
                        fontSize = 10.sp,
                        color = if (totalAspirationalLeft > 0) contentColor.copy(alpha = 0.6f) else Color(0xFF0F9D58),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
fun AllocationRulesCard(
    rules: List<AllocationRule>,
    onSelectPreset: (needs: Int, aspirational: Int) -> Unit,
    onConfigureClick: () -> Unit
) {
    val needsPct = rules.find { it.category == "Needs" }?.percentage ?: 50
    val aspPct = rules.find { it.category == "Aspirational" }?.percentage ?: 30
    val unallocatedPct = rules.find { it.category == "Unallocated Savings" }?.percentage ?: 20

    val onSurfaceColor = Color(0xFF1D1B20)
    val outlineColor = Color(0xFFCAC4D0)

    val needsColor = Color(0xFF6750A4)
    val aspColor = Color(0xFF625B71)
    val unallocatedColor = Color(0xFF7D5260)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rules_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3EDF7) // Light Lavender surfaceVariant
        ),
        border = BorderStroke(1.dp, outlineColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURRENT RULES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceColor.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEADDFF),
                    modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp)
                ) {
                    Text(
                        text = "${needsPct}/${aspPct}/${unallocatedPct} Plan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // High Visual split chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                // Needs
                if (needsPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(needsPct.toFloat().coerceAtLeast(1f))
                            .fillMaxHeight()
                            .background(needsColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$needsPct%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // Aspirational
                if (aspPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(aspPct.toFloat().coerceAtLeast(1f))
                            .fillMaxHeight()
                            .background(aspColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$aspPct%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // Unallocated
                if (unallocatedPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(unallocatedPct.toFloat().coerceAtLeast(1f))
                            .fillMaxHeight()
                            .background(unallocatedColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$unallocatedPct%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Custom dynamic indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendIndicator(label = "Needs ($needsPct%)", color = needsColor, modifier = Modifier.weight(1f))
                LegendIndicator(label = "Dreams ($aspPct%)", color = aspColor, modifier = Modifier.weight(1f))
                LegendIndicator(label = "Savings ($unallocatedPct%)", color = unallocatedColor, modifier = Modifier.weight(1f))
            }

            HorizontalDivider(color = outlineColor.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))

            // Presets Selection list
            Text(
                text = "Preset Split Templates",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = onSurfaceColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetSplitChip(
                    label = "50 / 30 / 20",
                    selected = (needsPct == 50 && aspPct == 30),
                    onClick = { onSelectPreset(50, 30) },
                    modifier = Modifier.weight(1f)
                )
                PresetSplitChip(
                    label = "70 / 20 / 10",
                    selected = (needsPct == 70 && aspPct == 20),
                    onClick = { onSelectPreset(70, 20) },
                    modifier = Modifier.weight(1f)
                )
                PresetSplitChip(
                    label = "60 / 30 / 10",
                    selected = (needsPct == 60 && aspPct == 30),
                    onClick = { onSelectPreset(60, 30) },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = outlineColor.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 4.dp))

            Button(
                onClick = onConfigureClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("configure_rules_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEADDFF),
                    contentColor = Color(0xFF21005D)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Customize Percentages", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SpendsTrackerCard(
    uiState: BudgetUiState
) {
    var selectedTab by remember { mutableStateOf("Breakdown") } // "Breakdown" or "Patterns"
    val currencySym = getCurrencySymbol(uiState.currencyCode)

    // Calculate spend aggregates
    var needsSpend = 0.0
    var aspirationalSpend = 0.0
    var generalSpend = 0.0
    val categorySpends = mutableMapOf<String, Double>()

    for (exp in uiState.expenses) {
        val b = uiState.buckets.find { it.id == exp.bucketId }
        val bucketName = b?.name ?: "General"
        categorySpends[bucketName] = (categorySpends[bucketName] ?: 0.0) + exp.amount

        if (b == null) {
            generalSpend += exp.amount
        } else if (b.type == "Need") {
            needsSpend += exp.amount
        } else {
            aspirationalSpend += exp.amount
        }
    }

    val totalSpends = needsSpend + aspirationalSpend + generalSpend

    // Group spends by Day of Week
    val dayOfWeekSpends = DoubleArray(7) // Mon (0) to Sun (6)
    val calendar = Calendar.getInstance()
    for (exp in uiState.expenses) {
        calendar.timeInMillis = exp.date
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val index = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        dayOfWeekSpends[index] += exp.amount
    }

    val needsColor = Color(0xFF6750A4)
    val aspColor = Color(0xFF625B71)
    val generalColor = Color(0xFF7D5260)
    val gridOutlineColor = Color(0xFFCAC4D0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spends_tracker_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Spend Insights & Patterns",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Analyze where your cash flows",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Total Spends Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "Total: ${formatCurrency(totalSpends, uiState.currencyCode)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Tabs / Segmented Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Breakdown", "Patterns").forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedTab = tab }
                            .padding(vertical = 8.dp)
                            .testTag("spends_tab_$tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (uiState.expenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No expenses recorded to analyze yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (selectedTab == "Breakdown") {
                    // Breakdown Row with Pie/Donut Chart & Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Donut chart representation using Canvas
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(110.dp)
                        ) {
                            val needsSweep = if (totalSpends > 0) (needsSpend / totalSpends * 360f).toFloat() else 0f
                            val aspSweep = if (totalSpends > 0) (aspirationalSpend / totalSpends * 360f).toFloat() else 0f
                            val generalSweep = if (totalSpends > 0) (generalSpend / totalSpends * 360f).toFloat() else 0f

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeW = 12.dp.toPx()
                                // Background base track
                                drawCircle(
                                    color = gridOutlineColor.copy(alpha = 0.2f),
                                    style = Stroke(width = strokeW)
                                )
                                var currentAngle = -90f

                                if (needsSweep > 0) {
                                    drawArc(
                                        color = needsColor,
                                        startAngle = currentAngle,
                                        sweepAngle = needsSweep,
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                    currentAngle += needsSweep
                                }

                                if (aspSweep > 0) {
                                    drawArc(
                                        color = aspColor,
                                        startAngle = currentAngle,
                                        sweepAngle = aspSweep,
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                    currentAngle += aspSweep
                                }

                                if (generalSweep > 0) {
                                    drawArc(
                                        color = generalColor,
                                        startAngle = currentAngle,
                                        sweepAngle = generalSweep,
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Spends",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${if (totalSpends > 0) ((needsSpend + aspirationalSpend) / totalSpends * 100).toInt() else 0}%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Budgeted",
                                    fontSize = 8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Detailed legends and values
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "CATEGORISED DESTINATIONS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )

                            // Needs row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(needsColor, CircleShape))
                                    Text("Needs", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text(
                                    text = formatCurrency(needsSpend, uiState.currencyCode),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Aspirational row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(aspColor, CircleShape))
                                    Text("Savings Goals", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text(
                                    text = formatCurrency(aspirationalSpend, uiState.currencyCode),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // General expenses row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(generalColor, CircleShape))
                                    Text("General Spending", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text(
                                    text = formatCurrency(generalSpend, uiState.currencyCode),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Individual Bucket allocations list
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SPENDING BY INDIVIDUAL TARGETS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )

                        // Sort spent categories by amount
                        val sortedCategories = categorySpends.toList().sortedByDescending { it.second }
                        sortedCategories.forEach { (catName, amount) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = getEmojiForBucket(catName),
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = catName,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatCurrency(amount, uiState.currencyCode),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val bucketPct = if (totalSpends > 0) (amount / totalSpends * 100).toInt() else 0
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    ) {
                                        Text(
                                            text = "$bucketPct%",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                } else {
                    // Spending Patterns tab
                    val daysOfWeekLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    val maxDayVal = dayOfWeekSpends.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "WEEKLY OUTLAY PATTERN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )

                        // High fidelity vertical bar chart via Box/Canvas
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            dayOfWeekSpends.forEachIndexed { idx, valAmount ->
                                val barHeightPct = (valAmount / maxDayVal).toFloat().coerceIn(0.01f, 1f)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (valAmount > 0) {
                                        Text(
                                            text = formatCurrency(valAmount, uiState.currencyCode)
                                                .substringBefore("."), // simplify to integer
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    
                                    // Visual cylinder
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight(barHeightPct * 0.75f)
                                            .width(16.dp)
                                            .background(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                                                    )
                                                ),
                                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                            )
                                    )

                                    Text(
                                        text = daysOfWeekLabels[idx],
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Smart Semantic Insights
                        val daysFullNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
                        val maxDayIndex = dayOfWeekSpends.indices.maxByOrNull { dayOfWeekSpends[it] } ?: 0
                        val peakDayStr = daysFullNames[maxDayIndex]
                        val peakDayVal = dayOfWeekSpends[maxDayIndex]

                        Text(
                            text = "SMART ADVANCED INSIGHTS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Insight 1: Peak spend
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Column {
                                    Text(
                                        text = "Peak Spending Trend",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val trendMsg = if (peakDayVal > 0) {
                                        "Your primary spending spikes on **$peakDayStr** with **${formatCurrency(peakDayVal, uiState.currencyCode)}** spent. Plan custom budgets for $peakDayStr's to secure extra cash."
                                    } else {
                                        "No recurring peaks identified yet. Continue logging real-time variables to form structured trends!"
                                    }
                                    Text(
                                        text = trendMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Insight 2: Structure rating
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Column {
                                    Text(
                                        text = "Structured Spending Quality",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val needsPct = if (totalSpends > 0) (needsSpend / totalSpends * 100).toInt() else 0
                                    val aspPct = if (totalSpends > 0) (aspirationalSpend / totalSpends * 100).toInt() else 0
                                    val ratingMsg = when {
                                        totalSpends == 0.0 -> "Waiting for historical records to evaluate structural budget balance."
                                        needsPct >= 75 -> "Lean Essential Outlay: $needsPct% goes to Essentials. Minimal discretionary waste; highly secure structural baseline."
                                        aspPct >= 45 -> "Savings Intensive: $aspPct% spent on aspirations! Spectacular progress towards financial goals."
                                        else -> "Optimal Dynamic Mix: Essentials make up $needsPct% and Aspirational saving is $aspPct% of recorded spends."
                                    }
                                    Text(
                                        text = ratingMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegendIndicator(

    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF1D1B20),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PresetSplitChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) Color(0xFF6750A4) else Color.White
    val textColor = if (selected) Color.White else Color(0xFF1D1B20)

    Surface(
        modifier = modifier
            .testTag("preset_rule_chip_$label")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = if (!selected) BorderStroke(1.dp, Color(0xFFCAC4D0)) else null
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
        if (action != null) {
            action()
        }
    }
}

fun getEmojiForBucket(bucketName: String): String {
    val name = bucketName.lowercase()
    return when {
        name.contains("rent") || name.contains("house") || name.contains("home") || name.contains("util") || name.contains("bill") -> "🏠"
        name.contains("grocer") || name.contains("food") || name.contains("super") -> "🍎"
        name.contains("din") || name.contains("eat") || name.contains("rest") || name.contains("coffee") || name.contains("treat") -> "🍔"
        name.contains("tokyo") || name.contains("trip") || name.contains("travel") || name.contains("flight") || name.contains("vacation") || name.contains("japan") -> "✈️"
        name.contains("car") || name.contains("drive") || name.contains("gas") || name.contains("transport") -> "🚗"
        name.contains("sub") || name.contains("netflix") || name.contains("spotify") || name.contains("phone") || name.contains("phone") -> "📱"
        name.contains("gift") || name.contains("char") || name.contains("pres") || name.contains("birth") -> "🎁"
        name.contains("save") || name.contains("invest") || name.contains("bank") || name.contains("cash") -> "💰"
        name.contains("gym") || name.contains("health") || name.contains("fit") || name.contains("med") -> "💪"
        name.contains("fun") || name.contains("play") || name.contains("game") || name.contains("mov") -> "🎉"
        else -> "🎯"
    }
}

@Composable
fun BucketCard(
    bucket: Bucket,
    uiState: BudgetUiState,
    onAddManualFund: () -> Unit,
    onQuickExpense: () -> Unit,
    onDeleteBucket: () -> Unit
) {
    val progress = if (bucket.targetAmount > 0.0) {
        (bucket.currentAmount / bucket.targetAmount).toFloat().coerceIn(0f, 1f)
    } else {
        1f
    }
    val isCompleted = bucket.currentAmount >= bucket.targetAmount
    val activeSymbol = remember(uiState.currencyCode) { getCurrencySymbol(uiState.currencyCode) }
    
    // Bento color maps
    val needProgressColor = Color(0xFF6750A4) // Deep lavender/purple
    val aspProgressColor = Color(0xFF625B71)  // Secondary dark purple/grey
    val progressColor = if (bucket.type == "Need") needProgressColor else aspProgressColor
    val completeBannerColor = Color(0xFF0F9D58).copy(alpha = 0.1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bucket_card_${bucket.id}"),
        shape = RoundedCornerShape(24.dp), // Bento style 24dp rounding
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // "Fully Funded" top alert banner
            if (isCompleted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(completeBannerColor)
                        .padding(vertical = 6.dp, horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color(0xFF0F9D58),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Fully Funded target reached!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F9D58)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with Emoji badge and values
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Emoji Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF3EDF7), // light lavender background
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                  Text(
                                      text = getEmojiForBucket(bucket.name),
                                      fontSize = 20.sp
                                  )
                            }
                        }

                        Column {
                            Text(
                                text = bucket.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20)
                            )
                            Text(
                                text = if (bucket.type == "Need") "NEED • MONTHLY LIMIT" else "ASPIRATIONAL • SAVINGS TARGET",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = progressColor,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(bucket.currentAmount, uiState.currencyCode),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1D1B20)
                            )
                            Text(
                                text = "of ${formatCurrency(bucket.targetAmount, uiState.currencyCode)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20).copy(alpha = 0.5f)
                            )
                        }

                        IconButton(
                            onClick = onDeleteBucket,
                            modifier = Modifier
                                .testTag("delete_bucket_${bucket.id}")
                                .size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Bucket",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Progress Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = progressColor,
                        trackColor = Color(0xFFE6E1E5)
                    )

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = progressColor
                    )
                }

                HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.4f))

                // Bottom row details & pill actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val remaining = (bucket.targetAmount - bucket.currentAmount).coerceAtLeast(0.0)
                    Text(
                        text = if (remaining > 0) "${formatCurrency(remaining, uiState.currencyCode)} left" else "Goal fully met!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20).copy(alpha = 0.6f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onQuickExpense,
                            shape = RoundedCornerShape(16.dp), // Capsule
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("spend_btn_${bucket.id}"),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFB3261E) // error color red
                            )
                        ) {
                            Text("Deduct $activeSymbol 50", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = onAddManualFund,
                            shape = RoundedCornerShape(16.dp), // Capsule
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("fund_btn_${bucket.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = progressColor,
                                contentColor = Color.White
                            ),
                            enabled = uiState.unallocatedCash >= 50.0 && !isCompleted
                        ) {
                            Text("Fund +$activeSymbol 50", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyBucketPlaceholder(type: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No custom $type buckets set up in database yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun ExpenseRow(
    expense: Expense,
    bucketName: String,
    currencyCode: String
) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy · H:mm a", Locale.US) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("expense_row_${expense.id}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Spend",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = expense.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$bucketName · ${dateFormatter.format(Date(expense.date))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        Text(
            text = "-${formatCurrency(expense.amount, currencyCode)}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.error
        )
    }
}

private fun getInitials(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val parts = trimmed.split(Regex("\\s+"))
    return if (parts.size >= 2) {
        val firstChar = parts[0].firstOrNull()?.uppercase() ?: ""
        val secondChar = parts[1].firstOrNull()?.uppercase() ?: ""
        "$firstChar$secondChar"
    } else {
        trimmed.take(2).uppercase()
    }
}

