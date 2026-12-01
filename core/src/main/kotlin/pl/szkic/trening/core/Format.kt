package pl.szkic.trening.core

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Polish number formatting matching `Number.toLocaleString('pl-PL', {maximumFractionDigits})`:
 * decimal comma, no trailing zeros, thousands grouped with a no-break space only from 10 000 up.
 */
fun fmt(value: Double, maxFractionDigits: Int = 1): String {
    val bd = BigDecimal(value).setScale(maxFractionDigits, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = bd.abs().toPlainString()
    val intPart = plain.substringBefore('.')
    val frac = plain.substringAfter('.', "")
    val grouped = if (intPart.length >= 5) intPart.reversed().chunked(3).joinToString(" ").reversed() else intPart
    val sign = if (bd.signum() < 0) "-" else ""
    return sign + grouped + if (frac.isNotEmpty()) ",$frac" else ""
}

fun Int.twoDigits(): String = toString().padStart(2, '0')

/** 75 → "1:15" */
fun mmss(seconds: Int): String = "${seconds / 60}:${(seconds % 60).twoDigits()}"
