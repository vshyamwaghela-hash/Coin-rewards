package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.REDEEM_MILESTONES
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Coin Rewards", appName)
  }

  @Test
  fun `verify withdrawal milestones criteria`() {
    assertEquals(3, REDEEM_MILESTONES.size)
    // Milestone 1: ₹10 for 1100 coins
    assertEquals(10, REDEEM_MILESTONES[0].rupeesAmount)
    assertEquals(1100L, REDEEM_MILESTONES[0].requiredCoins)

    // Milestone 2: ₹50 for 10000 coins
    assertEquals(50, REDEEM_MILESTONES[1].rupeesAmount)
    assertEquals(10000L, REDEEM_MILESTONES[1].requiredCoins)

    // Milestone 3: ₹200 for 30000 coins
    assertEquals(200, REDEEM_MILESTONES[2].rupeesAmount)
    assertEquals(30000L, REDEEM_MILESTONES[2].requiredCoins)
  }
}

