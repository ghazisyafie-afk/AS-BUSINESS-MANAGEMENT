package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.DashboardSummary
import com.example.ui.components.AuroraBackground
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.ASBusinessTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AS BUSINESS MANAGEMENT", appName)
  }

  @Test
  fun `home screen renders dashboard profit and totals without blank screen`() {
    composeTestRule.setContent {
      ASBusinessTheme {
        AuroraBackground {
          HomeScreen(
            summary = DashboardSummary(
              totalSales = 1500.0,
              totalPurchases = 600.0,
              profit = 900.0,
              saleRecordCount = 3,
              purchaseRecordCount = 2
            ),
            onNavigate = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("RINGKASAN PERNIAGAAN").assertIsDisplayed()
    composeTestRule.onNodeWithText("UNTUNG KESELURUHAN").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dashboard_hero_profit").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dashboard_total_sales").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dashboard_total_purchases").assertIsDisplayed()
  }
}
