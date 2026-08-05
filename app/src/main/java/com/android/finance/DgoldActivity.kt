package com.android.finance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.android.finance.dgold.sync.GoldPriceWorkScheduler
import com.android.finance.dgold.ui.DGoldTransactionHistoryScreen
import com.android.finance.dgold.viewmodel.DGoldViewModel
import com.android.finance.ui.components.FloatingBottomNav
import com.android.finance.ui.theme.FinanceTheme

class DgoldActivity : ComponentActivity() {

    private val viewModel: DGoldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        GoldPriceWorkScheduler.ensureScheduled(this)

        setContent {
            FinanceTheme {
                Scaffold(
                    bottomBar = {
                        FloatingBottomNav(
                            items = listOf(
                                Icons.Rounded.Home to "Home",
                                Icons.Rounded.BarChart to "Analytics",
                                Icons.Rounded.AccountBalanceWallet to "Wallet",
                                Icons.Rounded.Settings to "Settings"
                            ),
                            selectedIndex = 2,
                            onItemSelected = { index ->
                                val intent = when (index) {
                                    0 -> Intent(this, HomeActivity::class.java)
                                    1 -> Intent(this, StatementActivity::class.java)
                                    3 -> Intent(this, SettingsActivity::class.java)
                                    else -> null
                                }
                                intent?.let {
                                    startActivity(it)
                                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                                }
                            }
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.background
                ) { paddingValues ->
                    DGoldTransactionHistoryScreen(
                        viewModel = viewModel,
                        modifier = androidx.compose.ui.Modifier.padding(paddingValues)
                    )
                }
            }
        }
    }
}
