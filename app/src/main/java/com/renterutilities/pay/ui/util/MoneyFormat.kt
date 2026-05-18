package com.renterutilities.pay.ui.util

import java.text.NumberFormat
import java.util.Locale

fun formatCents(cents: Long): String {
    val dollars = cents / 100.0
    return NumberFormat.getCurrencyInstance(Locale.US).format(dollars)
}
