package com.android.finance

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.android.finance.dgold.sync.GoldPriceWorkScheduler
import com.android.finance.dgold.viewmodel.DGoldViewModel
import com.android.finance.ui.screens.PremiumHomeScreen
import com.android.finance.ui.theme.FinanceTheme

class HomeActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels()
    private val dGoldViewModel: DGoldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure PDFBox is initialized
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(applicationContext)

        setContent {
            FinanceTheme {
                val newsArticles by homeViewModel.news.observeAsState(emptyList())
                val dGoldState by dGoldViewModel.uiState.collectAsState()
                
                PremiumHomeScreen(
                    news = newsArticles,
                    goldPriceHistory = dGoldState.priceHistory,
                    currentGoldPriceLabel = dGoldState.marketRates.goldSellLabel,
                    totalBalanceLabel = dGoldState.summary.currentValueLabel,
                    growthLabel = dGoldState.summary.profitPercentLabel,
                    isGrowthPositive = dGoldState.summary.isProfit,
                    onNavigate = { index ->
                        val intent = when (index) {
                            1 -> Intent(this, StatementActivity::class.java)
                            2 -> Intent(this, DgoldActivity::class.java)
                            3 -> Intent(this, SettingsActivity::class.java)
                            else -> null
                        }
                        intent?.let {
                            startActivity(it)
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                        }
                    },
                    onNavigateToCalendar = {
                        val intent = Intent(this, com.android.finance.calendar.TeluguCalendarActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }
                )
            }
        }

        homeViewModel.loadNews()

        createNotificationChannel()
        checkPermissions()
        GoldPriceWorkScheduler.scheduleDailyNotification(this)
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun createNotificationChannel() {
        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val dailyChannel = NotificationChannel(
            "daily_gold_price_channel",
            "Daily Price Updates",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily 24k Gold Prices"
        }
        notificationManager.createNotificationChannel(dailyChannel)

        val alertChannel = NotificationChannel(
            "price_alert_channel",
            "Price Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when gold price reaches new high or low"
        }
        notificationManager.createNotificationChannel(alertChannel)
    }
}
