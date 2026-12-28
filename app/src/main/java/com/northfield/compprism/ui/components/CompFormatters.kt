package com.northfield.compprism.ui.components

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

object CompFormatters {
    private val currencyFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }

    fun currency(amount: Double): String = currencyFormat.format(amount)

    fun compactCurrency(amount: Double): String {
        val absVal = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000.0 -> {
                "$sign$${String.format(Locale.US, "%.2fM", absVal / 1_000_000.0)}"
            }
            absVal >= 1_000.0 -> "$sign$${(absVal / 1_000.0).roundToInt()}k"
            else -> currency(amount)
        }
    }

    fun stockDeltaLabel(multiplier: Double): String {
        val pct = ((multiplier - 1.0) * 100.0).roundToInt()
        val factor = String.format(Locale.US, "%.2fx", multiplier)
        return if (pct >= 0) "+$pct% ($factor)" else "$pct% ($factor)"
    }

    fun percent(value: Double): String = "${String.format(Locale.US, "%.1f", value)}%"
}
