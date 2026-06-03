package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.BudgetViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllocationConfigScreen(
    viewModel: BudgetViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Look up current rules from database state (default to 50 / 30 / 20)
    val currentNeeds = remember(uiState.rules) {
        uiState.rules.find { it.category == "Needs" }?.percentage ?: 50
    }
    val currentAspirational = remember(uiState.rules) {
        uiState.rules.find { it.category == "Aspirational" }?.percentage ?: 30
    }
    val currentUnallocated = remember(uiState.rules) {
        uiState.rules.find { it.category == "Unallocated Savings" }?.percentage ?: 20
    }

    // Local mutable state for smooth slider dragging & real-time math feedback
    var sliderNeeds by remember(currentNeeds) { mutableFloatStateOf(currentNeeds.toFloat()) }
    var sliderAspirational by remember(currentAspirational) { mutableFloatStateOf(currentAspirational.toFloat()) }
    var sliderUnallocated by remember(currentUnallocated) { mutableFloatStateOf(currentUnallocated.toFloat()) }

    // Instant rounded displays for exact integer display
    val needsPct = sliderNeeds.roundToInt()
    val aspirationalPct = sliderAspirational.roundToInt()
    val unallocatedPct = sliderUnallocated.roundToInt()
    val totalSum = needsPct + aspirationalPct + unallocatedPct
    val isPerfectAllocation = totalSum == 100

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configure Allocation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Dashboard",
                            tint = Color(0xFF1D1B20)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF3EDF7) // light lavender tint matching dashboard
                )
            )
        },
        bottomBar = {
            // Elegant bottom bar containing the save action
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isPerfectAllocation) {
                                viewModel.updateRules(needsPct, aspirationalPct)
                                onBackClick()
                            }
                        },
                        enabled = isPerfectAllocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("save_rules_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6750A4),
                            disabledContainerColor = Color(0xFF1D1B20).copy(alpha = 0.12f),
                            contentColor = Color.White,
                            disabledContentColor = Color(0xFF1D1B20).copy(alpha = 0.38f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Save Custom Rules",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFEF7FF)) // M3 light background
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Intro info card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)), // light rich purple
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF21005D),
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 2.dp)
                    )
                    Column {
                        Text(
                            text = "Automated Paycheck Splitter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Define exactly how your deposited income distributes. All percentages must add up to exactly 100% to save.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF21005D).copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Real-Time Validation Capsule Badge
            val badgeBgColor by animateColorAsState(
                targetValue = if (isPerfectAllocation) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                animationSpec = spring(),
                label = "badgeBg"
            )
            val badgeTextColor by animateColorAsState(
                targetValue = if (isPerfectAllocation) Color(0xFF2E7D32) else Color(0xFFC62828),
                animationSpec = spring(),
                label = "badgeText"
            )
            val badgeBorderColor by animateColorAsState(
                targetValue = if (isPerfectAllocation) Color(0xFF81C784) else Color(0xFFE57373),
                animationSpec = spring(),
                label = "badgeBorder"
            )

            Surface(
                color = badgeBgColor,
                contentColor = badgeTextColor,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, badgeBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("validation_badge")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPerfectAllocation) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPerfectAllocation) {
                            "Running Total: $totalSum% — Perfect allocation!"
                        } else {
                            "Running Total: $totalSum% — Must equal precisely 100% (${100 - totalSum}% remaining)"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // The main card containing the Sliders
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // SLIDER 1: Needs Allocation
                    val needsColor = Color(0xFF6750A4)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(needsColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Needs Allocation",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                            }
                            Text(
                                text = "$needsPct%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = needsColor
                            )
                        }
                        Text(
                            text = "Rent, groceries, bills, health insurance, and obligations.",
                            fontSize = 12.sp,
                            color = Color(0xFF1D1B20).copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 20.dp, bottom = 8.dp)
                        )
                        Slider(
                            value = sliderNeeds,
                            onValueChange = { sliderNeeds = it },
                            valueRange = 0f..100f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                activeTrackColor = needsColor,
                                thumbColor = needsColor,
                                inactiveTrackColor = Color(0xFFEADDFF)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("needs_slider")
                        )
                    }

                    HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.4f))

                    // SLIDER 2: Aspirational Dream list Allocation
                    val aspColor = Color(0xFF625B71)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(aspColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Aspirational Goals",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                            }
                            Text(
                                text = "$aspirationalPct%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = aspColor
                            )
                        }
                        Text(
                            text = "Trips, gaming gadgets, emergency funds, and future dreams.",
                            fontSize = 12.sp,
                            color = Color(0xFF1D1B20).copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 20.dp, bottom = 8.dp)
                        )
                        Slider(
                            value = sliderAspirational,
                            onValueChange = { sliderAspirational = it },
                            valueRange = 0f..100f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                activeTrackColor = aspColor,
                                thumbColor = aspColor,
                                inactiveTrackColor = Color(0xFFEADDFF)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("aspirational_slider")
                        )
                    }

                    HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.4f))

                    // SLIDER 3: General Savings / Unallocated
                    val unallocatedColor = Color(0xFF7D5260)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(unallocatedColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "General Savings (Unallocated)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                            }
                            Text(
                                text = "$unallocatedPct%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = unallocatedColor
                            )
                        }
                        Text(
                            text = "Reserve funds to manually distribute or general liquid reserves.",
                            fontSize = 12.sp,
                            color = Color(0xFF1D1B20).copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 20.dp, bottom = 8.dp)
                        )
                        Slider(
                            value = sliderUnallocated,
                            onValueChange = { sliderUnallocated = it },
                            valueRange = 0f..100f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                activeTrackColor = unallocatedColor,
                                thumbColor = unallocatedColor,
                                inactiveTrackColor = Color(0xFFEADDFF)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unallocated_slider")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
