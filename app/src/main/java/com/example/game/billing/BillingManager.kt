package com.example.game.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.game.data.GameCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Production-ready Google Play Billing Library 9.2.1 integration.
 *
 * Security & Integrity notes:
 * - No hardcoded keys or fake credit-card forms.
 * - Real purchases only succeed through Google Play's native checkout sheet.
 * - When running outside Google Play (e.g., local debug APK before Play Console setup),
 *   it reports an honest disconnected status and never pretends real money was charged.
 * - For maximum production security on Google Play, verify purchaseToken on a backend server
 *   via the Google Play Developer API before acknowledging/consuming.
 */
class BillingManager(
    context: Context,
    private val onPurchaseGranted: (productId: String, purchaseToken: String) -> Unit,
    private val onStatusMessage: (String) -> Unit
) {
    private val tag = "MonQuestBilling"

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _statusText = MutableStateFlow("Google Play wird geprüft…")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    private val _livePrices = MutableStateFlow<Map<String, String>>(emptyMap())
    val livePrices: StateFlow<Map<String, String>> = _livePrices.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { processPurchase(it) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onStatusMessage("Kauf abgebrochen.")
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                onStatusMessage("Bereits gekauft! Käufe werden wiederhergestellt…")
                restorePurchases()
            }
            else -> {
                Log.w(tag, "Billing error ${billingResult.responseCode}: ${billingResult.debugMessage}")
                onStatusMessage("Google-Play-Kauf fehlgeschlagen (Code ${billingResult.responseCode}).")
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndRestore()
            return
        }
        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isConnected.value = true
                        _statusText.value = "Google Play verbunden"
                        queryCatalogAndRestore()
                    } else {
                        _isConnected.value = false
                        _statusText.value = "Google Play nicht bereit – Produkte in der Play Console anlegen"
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _isConnected.value = false
                    _statusText.value = "Verbindung zu Google Play unterbrochen"
                }
            })
        } catch (t: Throwable) {
            Log.w(tag, "Could not start BillingClient", t)
            _isConnected.value = false
            _statusText.value = "Google Play auf diesem Gerät nicht verfügbar"
        }
    }

    private fun queryCatalogAndRestore() {
        val productList = GameCatalog.storeProducts.map { prod ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(prod.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val fetched = queryProductDetailsResult.productDetailsList
                val prices = mutableMapOf<String, String>()
                productDetailsMap.clear()
                fetched.forEach { details ->
                    productDetailsMap[details.productId] = details
                    details.oneTimePurchaseOfferDetails?.formattedPrice?.let { price ->
                        prices[details.productId] = price
                    }
                }
                _livePrices.value = prices
                if (fetched.isEmpty()) {
                    _statusText.value = "Google Play verbunden – lege die Produkt-IDs in der Play Console an"
                } else {
                    _statusText.value = "Google Play live (${fetched.size}/${GameCatalog.storeProducts.size} Produkte)"
                }
                restorePurchases()
            } else {
                _statusText.value = "Produkte konnten nicht geladen werden (Code ${billingResult.responseCode})"
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            onStatusMessage("Google Play ist nicht verbunden.")
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { processPurchase(it) }
            }
        }
    }

    /**
     * Launches the native Google Play checkout sheet.
     * Returns true if checkout launched, false if Play Console product is not yet live.
     */
    fun launchPurchase(activity: Activity, productId: String): Boolean {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            return false
        }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun processPurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                onStatusMessage("Zahlung wird noch von Google Play bestätigt…")
            }
            return
        }
        val token = purchase.purchaseToken
        purchase.products.forEach { productId ->
            val def = GameCatalog.storeProductsById[productId] ?: return@forEach
            if (def.isConsumable) {
                val consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(token)
                    .build()
                billingClient.consumeAsync(consumeParams) { result, _ ->
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        onPurchaseGranted(productId, token)
                    }
                }
            } else {
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(token)
                        .build()
                    billingClient.acknowledgePurchase(ackParams) { result ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            onPurchaseGranted(productId, token)
                        }
                    }
                } else {
                    onPurchaseGranted(productId, token)
                }
            }
        }
    }

    fun endConnection() {
        try {
            billingClient.endConnection()
        } catch (t: Throwable) {
            Log.w(tag, "Error ending BillingClient", t)
        }
    }
}
