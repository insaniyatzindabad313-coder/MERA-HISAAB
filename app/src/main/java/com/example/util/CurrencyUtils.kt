package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyUtils {

    /**
     * Converts paise (Long) to Indian Rupee formatted string with ₹ symbol.
     * Follows the Indian numbering system: 1,00,000 (Lakhs and Crores).
     * e.g. 10000000 paise -> "₹1,00,000"
     * 10050 paise -> "₹100.50"
     */
    fun formatPaiseToRupees(paise: Long, includeSymbol: Boolean = true): String {
        val isNegative = paise < 0
        val absPaise = abs(paise)
        val rupeesPart = absPaise / 100
        val paisePart = absPaise % 100

        val formattedRupees = formatIndianNumber(rupeesPart)
        val prefix = if (isNegative) "- " else ""
        val symbol = if (includeSymbol) "₹" else ""

        return if (paisePart > 0) {
            val paiseFormatted = String.format(Locale.US, "%02d", paisePart)
            "$prefix$symbol$formattedRupees.$paiseFormatted"
        } else {
            "$prefix$symbol$formattedRupees"
        }
    }

    /**
     * Converts Rupee input string (e.g. "1000", "50.50") into integer paise.
     */
    fun parseRupeesToPaise(input: String): Long {
        val sanitized = input.trim().replace(",", "").replace("₹", "")
        if (sanitized.isEmpty()) return 0L
        return try {
            val parts = sanitized.split(".")
            val rupees = parts[0].toLongOrNull() ?: 0L
            val paise = if (parts.size > 1) {
                val pStr = parts[1].take(2).padEnd(2, '0')
                pStr.toLongOrNull() ?: 0L
            } else {
                0L
            }
            (rupees * 100) + paise
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Formats integer number into Indian comma system:
     * e.g., 1000000 -> 10,00,000
     */
    fun formatIndianNumber(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str

        val last3 = str.substring(str.length - 3)
        var remaining = str.substring(0, str.length - 3)
        val sb = StringBuilder()

        while (remaining.length > 2) {
            val chunk = remaining.substring(remaining.length - 2)
            sb.insert(0, ",$chunk")
            remaining = remaining.substring(0, remaining.length - 2)
        }
        sb.insert(0, remaining)
        return "$sb,$last3"
    }
}
