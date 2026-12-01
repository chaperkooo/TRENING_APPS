package pl.szkic.trening.core

/** Weight log chart in a 320 × 110 view box (baseline y = 96), as in the design. */
data class WeightChart(
    val points: List<Point>,
    /** Closed polygon of the forecast range; empty unless the goal is fat loss. */
    val targetBand: List<Point>,
)

fun weightChart(p: Profile, logged: List<Double>): WeightChart {
    val w = p.weightKg
    val values = listOf(w) + logged
    val n = maxOf(12, values.size - 1)
    fun x(i: Double) = (10 + i * 300 / n).toFloat()
    val fc = forecast(p, 12)
    val isFat = p.goal == Goal.FAT
    val lo = w - (if (isFat) fc.hi else 3.0) - 1
    val hi = w + (if (p.goal == Goal.MASS) fc.hi else 0.0) + 2
    fun y(v: Double) = (96 - (v - lo) / (hi - lo) * 86).toFloat()

    val band = if (isFat) {
        val a = (0..12).map { t -> Point(x(t.toDouble()), y(w - fc.lo * t / 12)) }
        val b = (0..12).map { t -> Point(x(t.toDouble()), y(w - fc.hi * t / 12)) }
        a + b.reversed()
    } else emptyList()

    return WeightChart(values.mapIndexed { i, v -> Point(x(i.toDouble()), y(v)) }, band)
}
