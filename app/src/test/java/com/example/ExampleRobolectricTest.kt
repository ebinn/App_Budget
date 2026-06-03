package com.example

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.model.SystemConfig
import com.example.data.repository.BudgetRepository
import com.example.ui.viewmodel.BudgetViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BrokeNoMore", appName)
  }

  @Test
  fun `database and viewmodel lifecycle test`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    // Test database builder: we should be able to get or create
    val db = AppDatabase.getDatabase(context, this)
    assertNotNull(db)
    
    val repository = BudgetRepository(db.financeDao())
    val viewModel = BudgetViewModel(repository)
    
    // Check initial UI state
    val uiState = viewModel.uiState.first()
    assertNotNull(uiState)
    assertEquals("INR", uiState.currencyCode)
  }

  @Test
  fun `launch MainActivity test`() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      assertNotNull(scenario)
    }
  }
}

