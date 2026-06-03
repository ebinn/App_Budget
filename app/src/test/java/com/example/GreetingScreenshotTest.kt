package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.Bucket
import com.example.ui.BucketCard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BudgetUiState
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockBucket = Bucket(
      id = 1,
      name = "Rent & Utilities",
      type = "Need",
      targetAmount = 1200.0,
      currentAmount = 900.0
    )
    val mockState = BudgetUiState(
      buckets = listOf(mockBucket),
      unallocatedCash = 300.0
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        BucketCard(
          bucket = mockBucket,
          uiState = mockState,
          onAddManualFund = {},
          onQuickExpense = {},
          onDeleteBucket = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

