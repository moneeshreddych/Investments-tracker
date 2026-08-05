package com.android.finance

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.android.finance.dgold.data.DGoldPriceStore
import com.android.finance.dgold.sync.GoldPriceWorkScheduler
import com.android.finance.dgold.viewmodel.DGoldFormatters

class PriceWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        GoldPriceWorkScheduler.ensureScheduled(context)
        updateAllWidgets(context)
        GoldPriceWorkScheduler.requestImmediate(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        GoldPriceWorkScheduler.ensureScheduled(context)
        GoldPriceWorkScheduler.requestImmediate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == ACTION_REFRESH) {
            GoldPriceWorkScheduler.requestImmediate(context)
        }
    }

    companion object {
        private const val ACTION_REFRESH = "com.android.finance.REFRESH_WIDGET"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, PriceWidget::class.java)
            val ids = manager.getAppWidgetIds(component)
            val priceStore = DGoldPriceStore(context)
            val snapshot = priceStore.loadWidgetSnapshot()

            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_price)
                val profitColor = if (snapshot.profit >= 0.0) R.color.green else R.color.red
                val noHoldingsText = if (snapshot.hasHoldings) null else "No holdings"

                views.setTextViewText(
                    R.id.widget_total_gold,
                    noHoldingsText ?: DGoldFormatters.grams(snapshot.totalGoldGrams)
                )
                views.setTextViewText(
                    R.id.widget_current_value,
                    noHoldingsText ?: DGoldFormatters.currency(snapshot.currentValue)
                )
                views.setTextViewText(
                    R.id.widget_profit_value,
                    noHoldingsText ?: "${if (snapshot.profit >= 0.0) "↑" else "↓"} ${DGoldFormatters.currency(kotlin.math.abs(snapshot.profit))}"
                )
                views.setTextViewText(
                    R.id.widget_profit_percent,
                    noHoldingsText ?: DGoldFormatters.percent(kotlin.math.abs(snapshot.profitPercent))
                )
                views.setTextViewText(
                    R.id.widget_sell_price,
                    if (snapshot.sellPrice24k > 0.0) "Sell ${DGoldFormatters.currency(snapshot.sellPrice24k)}/g" else "Sell --"
                )
                views.setTextViewText(
                    R.id.widget_status,
                    if (snapshot.updatedAt.isNotBlank()) {
                        "Updated ${DGoldFormatters.formatRateUpdate(snapshot.updatedAt)}"
                    } else {
                        "Waiting for live price"
                    }
                )

                val resolvedColor = ContextCompat.getColor(context, profitColor)
                views.setTextColor(R.id.widget_profit_value, resolvedColor)
                views.setTextColor(R.id.widget_profit_percent, resolvedColor)

                val openIntent = Intent(context, DgoldActivity::class.java)
                val openPending = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, openPending)

                val refreshIntent = Intent(context, PriceWidget::class.java).apply {
                    action = ACTION_REFRESH
                }
                val refreshPending = PendingIntent.getBroadcast(
                    context,
                    1,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.refresh_btn, refreshPending)

                manager.updateAppWidget(id, views)
            }
        }
    }
}
