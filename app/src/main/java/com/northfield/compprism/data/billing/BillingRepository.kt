package com.northfield.compprism.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object BillingProducts {
    const val PRO_MONTHLY = "compprism_pro_monthly"
    const val PRO_YEARLY = "compprism_pro_yearly"
    const val PRO_LIFETIME = "compprism_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

enum class BillingTier {
    FREE,
    PRO,
}

data class BillingPlanDisplay(
    val productId: String,
    val formattedPrice: String,
    val isLiveStorePrice: Boolean,
)

data class BillingState(
    val isBillingConnected: Boolean = false,
    val hasActiveStorePurchase: Boolean = false,
    val testProOverride: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val statusMessage: String? = null,
    val plans: Map<String, BillingPlanDisplay> = defaultPlans(),
) {
    val tier: BillingTier
        get() = if (hasActiveStorePurchase || testProOverride) BillingTier.PRO else BillingTier.FREE

    val isPro: Boolean
        get() = tier == BillingTier.PRO

    companion object {
        fun defaultPlans(): Map<String, BillingPlanDisplay> = mapOf(
            BillingProducts.PRO_MONTHLY to BillingPlanDisplay(
                productId = BillingProducts.PRO_MONTHLY,
                formattedPrice = "$4.99",
                isLiveStorePrice = false,
            ),
            BillingProducts.PRO_YEARLY to BillingPlanDisplay(
                productId = BillingProducts.PRO_YEARLY,
                formattedPrice = "$29.99",
                isLiveStorePrice = false,
            ),
            BillingProducts.PRO_LIFETIME to BillingPlanDisplay(
                productId = BillingProducts.PRO_LIFETIME,
                formattedPrice = "$49.99",
                isLiveStorePrice = false,
            ),
        )
    }
}

class BillingRepository(context: Context) {

    private val _state = MutableStateFlow(BillingState())
    val state: StateFlow<BillingState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    handlePurchases(purchases)
                }
            }
            BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled") }
            }
            else -> {
                _state.update {
                    it.copy(
                        statusMessage = billingResult.debugMessage.takeIf { msg -> msg.isNotBlank() }
                            ?: "Billing unavailable (${billingResult.responseCode})",
                    )
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingConnected = true) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update { it.copy(isBillingConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (billingClient.isReady) {
            queryExistingPurchases()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _state.update { it.copy(statusMessage = "Checking Google Play purchases...") }
            return
        }
        queryExistingPurchases(reportEmpty = true)
    }

    fun setTestProOverride(enabled: Boolean) {
        _state.update { it.copy(testProOverride = enabled) }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(statusMessage = "Google Play Billing catalog unavailable in offline mode.")
            }
            return
        }
        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productDetailsParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun queryCatalogAndPurchases() {
        queryProductDetails(BillingProducts.subscriptionIds, ProductType.SUBS)
        queryProductDetails(BillingProducts.inAppIds, ProductType.INAPP)
        queryExistingPurchases()
    }

    private fun queryProductDetails(productIds: List<String>, productType: String) {
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                val updatedPlans = _state.value.plans.toMutableMap()
                for (details in result.productDetailsList) {
                    productDetailsMap[details.productId] = details
                    val formatted = if (details.productType == ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!formatted.isNullOrBlank()) {
                        updatedPlans[details.productId] = BillingPlanDisplay(
                            productId = details.productId,
                            formattedPrice = formatted,
                            isLiveStorePrice = true,
                        )
                    }
                }
                _state.update { it.copy(plans = updatedPlans) }
            }
        }
    }

    private fun queryExistingPurchases(reportEmpty: Boolean = false) {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppList ->
                val allPurchases = buildList {
                    if (subsResult.responseCode == BillingResponseCode.OK) addAll(subsList)
                    if (inAppResult.responseCode == BillingResponseCode.OK) addAll(inAppList)
                }
                handlePurchases(allPurchases, reportEmpty = reportEmpty)
            }
        }
    }

    internal fun handlePurchases(purchases: List<Purchase>, reportEmpty: Boolean = false) {
        val proIds = setOf(
            BillingProducts.PRO_MONTHLY,
            BillingProducts.PRO_YEARLY,
            BillingProducts.PRO_LIFETIME,
        )
        var activePurchased = false
        var pendingFound = false

        purchases.filter { purchase -> purchase.products.any { it in proIds } }
            .forEach { purchase ->
                val (isPurchased, isPending) = processProPurchase(purchase)
                if (isPurchased) activePurchased = true
                if (isPending) pendingFound = true
            }

        val msg = resolvePurchaseMessage(activePurchased, pendingFound, reportEmpty)
        _state.update { current ->
            current.copy(
                hasActiveStorePurchase = activePurchased,
                isPendingPurchase = pendingFound,
                statusMessage = msg ?: current.statusMessage,
            )
        }
    }

    private fun processProPurchase(purchase: Purchase): Pair<Boolean, Boolean> =
        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                if (!purchase.isAcknowledged) {
                    acknowledgePurchase(purchase.purchaseToken)
                }
                true to false
            }
            Purchase.PurchaseState.PENDING -> false to true
            else -> false to false
        }

    private fun resolvePurchaseMessage(
        activePurchased: Boolean,
        pendingFound: Boolean,
        reportEmpty: Boolean,
    ): String? = when {
        pendingFound && !activePurchased -> "Purchase is pending confirmation."
        reportEmpty && !activePurchased -> "No active Play purchases found."
        reportEmpty && activePurchased -> "Pro entitlement restored."
        else -> null
    }

    private fun acknowledgePurchase(purchaseToken: String) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { }
    }
}
