package com.android.finance.dgold.sync

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.android.finance.HomeActivity
import com.android.finance.R
import com.android.finance.dgold.data.DGoldRatesApi
import com.android.finance.dgold.data.DGoldPriceStore
import com.android.finance.dgold.viewmodel.DGoldFormatters

class DailyNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val ratesApi = DGoldRatesApi()

    override suspend fun doWork(): Result {
        return try {
            val rates = ratesApi.fetchLatestRates()
            showNotification(rates.goldPrice24kBuy, rates.goldSellPrice24k)
            
            // Store the latest rates and update thresholds
            val priceStore = DGoldPriceStore(applicationContext)
            priceStore.saveRates(rates)
            priceStore.updateMinMaxPrice(rates.goldSellPrice24k)

            val prefs = applicationContext.getSharedPreferences("prices", Context.MODE_PRIVATE)
            val prevBuy = prefs.getString("buy", null)
            val prevSell = prefs.getString("sell", null)
            prefs.edit()
                .putString("prev_buy", prevBuy)
                .putString("prev_sell", prevSell)
                .putString("buy", "₹${rates.goldPrice24kBuy}")
                .putString("sell", "₹${rates.goldSellPrice24k}")
                .apply()
            
            // Reschedule for next 8 AM
            GoldPriceWorkScheduler.scheduleDailyNotification(applicationContext)
            
            Result.success()
        } catch (e: Exception) {
            GoldPriceWorkScheduler.scheduleDailyNotification(applicationContext)
            Result.failure()
        }
    }

    private fun showNotification(buyPrice: Double, sellPrice: Double) {
        if (ContextCompat.checkSelfPermission(
                applicationContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val channelId = "daily_gold_price_channel"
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

        val buyStr = DGoldFormatters.currency(buyPrice)
        val sellStr = DGoldFormatters.currency(sellPrice)

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with a better icon if available
            .setContentTitle("Today's 24k Gold Rates")
            .setContentText("Buy: $buyStr/g | Sell: $sellStr/g")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}
