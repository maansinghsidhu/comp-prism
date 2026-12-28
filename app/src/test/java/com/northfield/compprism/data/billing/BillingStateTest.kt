package com.northfield.compprism.data.billing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingStateTest {

    @Test
    fun `pending purchase does not unlock pro tier`() {
        val state = BillingState(
            hasActiveStorePurchase = false,
            isPendingPurchase = true,
            testProOverride = false,
        )
        assertEquals(BillingTier.FREE, state.tier)
        assertFalse(state.isPro)
    }

    @Test
    fun `store purchase or test preview unlocks pro tier`() {
        val paid = BillingState(hasActiveStorePurchase = true)
        assertEquals(BillingTier.PRO, paid.tier)
        assertTrue(paid.isPro)

        val preview = BillingState(testProOverride = true)
        assertEquals(BillingTier.PRO, preview.tier)
        assertTrue(preview.isPro)
    }

    @Test
    fun `default billing catalog defines all three Play product IDs`() {
        val plans = BillingState.defaultPlans()
        assertTrue(plans.containsKey(BillingProducts.PRO_MONTHLY))
        assertTrue(plans.containsKey(BillingProducts.PRO_YEARLY))
        assertTrue(plans.containsKey(BillingProducts.PRO_LIFETIME))
    }
}
