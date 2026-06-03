package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bucket
import com.example.ui.viewmodel.BudgetViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    viewModel: BudgetViewModel,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var selectedBucket by remember { mutableStateOf<Bucket?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val activeSymbol = remember(uiState.currencyCode) { getCurrencySymbol(uiState.currencyCode) }

    // Math parsing
    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val isAmountValid = parsedAmount > 0.0

    // Safeguard check
    val isOverbudget = selectedBucket != null && parsedAmount > selectedBucket!!.currentAmount

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = Color(0xFFFEF7FF), // matching M3 theme
        modifier = modifier.testTag("add_expense_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Log Quick Expense",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1D1B20),
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // Amount Input
            OutlinedTextField(
                value = amountInput,
                onValueChange = { input ->
                    // Limit to valid numbers with up to two decimals
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amountInput = input
                    }
                },
                label = { Text("Expense Amount ($activeSymbol)") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                leadingIcon = {
                    Text(
                        text = activeSymbol,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_amount_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Description Input
            OutlinedTextField(
                value = descriptionInput,
                onValueChange = { descriptionInput = it },
                label = { Text("Description / Merchant") },
                placeholder = { Text("e.g., Starbucks Coffee") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_description_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Dropdown Menu container
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { dropdownExpanded = true }
                ) {
                    OutlinedTextField(
                        value = selectedBucket?.name ?: "Select a Bucket",
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Deduct From Bucket") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Toggle Dropdown",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = if (selectedBucket == null) Color.Gray else Color(0xFF1D1B20),
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    if (uiState.buckets.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No active buckets found") },
                            onClick = { dropdownExpanded = false },
                            enabled = false
                        )
                    } else {
                        uiState.buckets.forEach { bucket ->
                            val typeLabel = if (bucket.type == "Need") "Need" else "Aspirational"
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(bucket.name, fontWeight = FontWeight.Bold)
                                            Text(typeLabel, fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Text(
                                            text = formatCurrency(bucket.currentAmount, uiState.currencyCode),
                                            fontWeight = FontWeight.Black,
                                            color = if (bucket.currentAmount > 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                        )
                                    }
                                },
                                onClick = {
                                    selectedBucket = bucket
                                    dropdownExpanded = false
                                },
                                modifier = Modifier.testTag("bucket_dropdown_item_${bucket.id}")
                            )
                        }
                    }
                }
            }

            // Budget Safeguard Alert (Displays when expense amount exceeds current bucket balance)
            if (isOverbudget && selectedBucket != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)), // subtle warnings/orange background
                    border = BorderStroke(1.dp, Color(0xFFFFC107)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safeguard_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color(0xFF856404),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Warning: Selected bucket has only ${formatCurrency(selectedBucket!!.currentAmount, uiState.currencyCode)} available. Subtracting this expense of ${formatCurrency(parsedAmount, uiState.currencyCode)} will completely deplete this bucket's balance.",
                            fontSize = 12.sp,
                            color = Color(0xFF856404),
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_expense_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        if (isAmountValid && selectedBucket != null) {
                            val description = descriptionInput.trim().ifEmpty { "Expense: ${selectedBucket!!.name}" }
                            viewModel.logQuickExpense(parsedAmount, description, selectedBucket!!.id)
                            onDismissRequest()
                        }
                    },
                    enabled = isAmountValid && selectedBucket != null,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("confirm_expense_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverbudget) Color(0xFFDC3545) else Color(0xFF6750A4),
                        disabledContainerColor = Color(0xFF1D1B20).copy(alpha = 0.12f)
                    )
                ) {
                    Text(
                        text = if (isOverbudget) "Deduct Anyway" else "Confirm Expense",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
