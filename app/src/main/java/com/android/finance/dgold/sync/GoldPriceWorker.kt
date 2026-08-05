package com.android.finance.dgold.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.android.finance.HomeActivity
import com.android.finance.PriceWidget
import com.android.finance.R
import com.android.finance.dgold.data.DGoldPriceStore
import com.android.finance.dgold.data.DGoldRatesApi
import com.android.finance.dgold.data.DGoldRepository
import com.android.finance.dgold.data.DGoldWidgetSnapshot
import com.android.finance.dgold.data.GoldPriceHistoryRepository
import com.android.finance.dgold.domain.DGoldHoldingCalculator
import com.android.finance.dgold.viewmodel.DGoldFormatters
import kotlinx.coroutines.flow.first

class GoldPriceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val ratesApi = DGoldRatesApi()
    private val repository = DGoldRepository(appContext)
    private val priceStore = DGoldPriceStore(appContext)
    private val priceHistoryRepository = GoldPriceHistoryRepository()

    override suspend fun doWork(): Result {
        val transactions = repository.getTransactions().first()

        return runCatching { ratesApi.fetchLatestRates() }
            .fold(
                onSuccess = { rates ->
                    val snapshot = DGoldHoldingCalculator.calculate(
                        transactions = transactions,
                        currentGoldPrice24kSell = rates.goldSellPrice24k,
                        currentGoldPrice24kBuy = rates.goldPrice24kBuy
                    )
                    priceStore.saveRates(rates)
                    checkPriceThresholds(rates.goldSellPrice24k)
                    saveGoldPrice(rates.goldSellPrice24k)
                    priceStore.saveWidgetSnapshot(
                        DGoldWidgetSnapshot(
                            totalGoldGrams = snapshot.totalGoldGrams,
                            currentValue = snapshot.currentValue,
                            profit = snapshot.profit,
                            profitPercent = snapshot.profitPercent,
                            sellPrice24k = snapshot.sellPrice24k,
                            hasHoldings = snapshot.hasHoldings,
                            updatedAt = rates.rateUpdatedTime
                        )
                    )
                    PriceWidget.updateAllWidgets(applicationContext)
                    Result.success()
                },
                onFailure = {
                    val storedRates = priceStore.loadRates() ?: return Result.retry()
                    val snapshot = DGoldHoldingCalculator.calculate(
                        transactions = transactions,
                        currentGoldPrice24kSell = storedRates.goldSellPrice24k,
                        currentGoldPrice24kBuy = storedRates.goldPrice24kBuy
                    )
                    priceStore.saveWidgetSnapshot(
                        DGoldWidgetSnapshot(
                            totalGoldGrams = snapshot.totalGoldGrams,
                            currentValue = snapshot.currentValue,
                            profit = snapshot.profit,
                            profitPercent = snapshot.profitPercent,
                            sellPrice24k = storedRates.goldSellPrice24k,
                            hasHoldings = snapshot.hasHoldings,
                            updatedAt = storedRates.rateUpdatedTime
                        )
                    )
                    PriceWidget.updateAllWidgets(applicationContext)
                    Result.success()
                }
            )
    }

    private fun saveGoldPrice(price: Double) {
        if (!priceStore.shouldSaveGoldPrice(price)) return

        runCatching {
            priceHistoryRepository.saveGoldPrice(price)
            priceStore.markGoldPriceSaved(price)
        }
    }

    private fun checkPriceThresholds(currentPrice: Double) {
        val (min, max) = priceStore.getMinMaxPrice()
        
        if (currentPrice < min) {
            showNotification("Price Drop Alert!", "Gold price dropped to ${DGoldFormatters.currency(currentPrice)}/g")
            priceStore.updateMinMaxPrice(currentPrice)
        } else if (currentPrice > max) {
            showNotification("Price Peak Alert!", "Gold price reached ${DGoldFormatters.currency(currentPrice)}/g")
            priceStore.updateMinMaxPrice(currentPrice)
        }
    }

    private fun showNotification(title: String, message: String) {
        if (ContextCompat.checkSelfPermission(
                applicationContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val channelId = "price_alert_channel"
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(applicationContext, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2002, notification)
    }
}
