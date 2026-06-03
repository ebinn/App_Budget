package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AllocationConfigScreen
import com.example.ui.DashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BudgetViewModel
import com.example.ui.viewmodel.BudgetViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val app = application as BucketListBudgetApplication
        val viewModel: BudgetViewModel = viewModel(
          factory = BudgetViewModelFactory(app.repository)
        )
        var currentScreen by remember { mutableStateOf("dashboard") }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          if (currentScreen == "dashboard") {
            DashboardScreen(
              viewModel = viewModel,
              onConfigureClick = { currentScreen = "configure" },
              modifier = Modifier.padding(innerPadding)
            )
          } else {
            AllocationConfigScreen(
              viewModel = viewModel,
              onBackClick = { currentScreen = "dashboard" },
              modifier = Modifier.padding(innerPadding)
            )
          }
        }
      }
    }
  }
}


