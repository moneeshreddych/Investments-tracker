package com.android.finance.dgold.viewmodel

import com.android.finance.dgold.model.TransactionType
import java.text.NumberFormat
import java.util.Locale.Builder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DGoldFormatters {

    private val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
    private val outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    private val indiaLocale = Builder().setLanguage("en").setRegion("IN").build()
    private val currencyFormatter = NumberFormat.getCurrencyInstance(indiaLocale)
    private val rateTimestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

    fun formatDisplayDate(date: String): String {
        return runCatching {
            LocalDateTime.parse(date).format(DateTimeFormatter.ofPattern("MMM dd"))
        }.getOrDefault(date)
    }

    fun formatMonthLabel(date: String): String {
        return runCatching {
            LocalDateTime.parse(date).format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        }.getOrDefault(date)
    }

    fun formatRateUpdate(date: String): String {
        return runCatching {
            LocalDateTime.parse(date, rateTimestampFormatter)
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH))
        }.getOrElse {
            runCatching {
                LocalDateTime.parse(date, inputFormatter).format(outputFormatter)
            }.getOrDefault(date)
        }
    }

    fun currency(value: Double): String = currencyFormatter.format(value)

    fun grams(value: Double): String = String.format(Locale.ENGLISH, "%.4f g", value)

    fun percent(value: Double): String = String.format(Locale.ENGLISH, "%.2f%%", value)

    fun formatQuantityChange(type: TransactionType, qty: Double): String {
        val sign = when (type) {
            TransactionType.BUY, TransactionType.REWARD -> "+"
            TransactionType.SELL -> "-"
        }
        return "$sign${String.format(Locale.ENGLISH, "%.4f", qty)} g"
    }

    fun formatAmountChange(type: TransactionType, amount: Double): String {
        val sign = when (type) {
            TransactionType.BUY -> "-"
            TransactionType.SELL, TransactionType.REWARD -> "+"
        }
        return "$sign${currency(amount)}"
    }
}
