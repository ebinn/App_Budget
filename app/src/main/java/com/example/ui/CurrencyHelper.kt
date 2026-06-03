package com.example.ui

import java.text.NumberFormat
import java.util.Locale

/**
 * Returns the currency symbol for the given currency code.
 */
fun getCurrencySymbol(currencyCode: String): String {
    return when (currencyCode.uppercase()) {
        "QAR" -> "QR"
        "INR" -> "₹"
        "NZD" -> "NZ$"
        else -> "₹"
    }
}

/**
 * Robustly and beautifully formats double values based on the customized currency options.
 */
fun formatCurrency(amount: Double, currencyCode: String): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val symbol = getCurrencySymbol(currencyCode)
    return "$symbol ${formatter.format(amount)}"
}
