package pl.szkic.trening.core

import kotlin.math.exp

/** Progress curve over weeks t ∈ [0, 12], normalised to 1 at week 12. */
enum class Curve {
    LINEAR, DIMINISHING;

    fun at(t: Double): Double = when (this) {
        LINEAR -> t / 12
        DIMINISHING -> (1 - exp(-t / 6)) / (1 - exp(-2.0))
    }
}

private data class Secondary(val label: String, val sign: String, val lo: Double, val hi: Double, val unit: String, val curve: Curve)
private data class Milestone(val week: Int, val title: String, val text: String)

private data class GoalModel(
    val metric: String,
    val sign: String,
    val unit: String,
    val lo: Double,
    val hi: Double,
    val curve: Curve,
    val secondary: List<Secondary>,
    val milestones: List<Milestone>,
)

data class ForecastLine(val label: String, val value: String)
data class ForecastMilestone(val week: Int, val title: String, val text: String, val reached: Boolean)

/** Chart points in a 320 × 150 view box (x 24…304, y 20…126) — same geometry as the design. */
data class Point(val x: Float, val y: Float)

data class Forecast(
    val horizonWeeks: Int,
    val metric: String,
    val main: String,
    /** Upper bound of the 12-week goal metric, in [unit] — used by the weight chart. */
    val hi: Double,
    val lo: Double,
    val upper: List<Point>,
    val lower: List<Point>,
    val markerX: Float,
    val secondary: List<ForecastLine>,
    val milestones: List<ForecastMilestone>,
    val assumptions: String,
)

private fun model(p: Profile): GoalModel {
    val w = p.weightKg
    val male = p.sex == Sex.M
    val xf = p.experience.factor
    val sx = if (male) 1.0 else 0.5
    val adh = when { p.daysPerWeek >= 4 -> 1.0; p.daysPerWeek == 3 -> 0.85; else -> 0.65 }
    val lin = Curve.LINEAR
    val dim = Curve.DIMINISHING
    return when (p.goal) {
        Goal.FAT -> GoalModel("Masa ciała", "−", "kg", 0.004 * w * adh * 12, 0.008 * w * adh * 12, lin,
            listOf(
                Secondary("Obwód talii", "−", 0.004 * w * adh * 12 * 0.8, 0.008 * w * adh * 12 * 1.1, "cm", lin),
                Secondary("Siła", "+", 10 * xf, 25 * xf, "%", dim),
            ),
            listOf(
                Milestone(2, "Technika i nawyk", "Waga może wahać się o ±1 kg przez wodę — patrz na średnią tygodnia."),
                Milestone(4, "Pierwsze kilogramy", "Ubrania luźniejsze w talii."),
                Milestone(8, "Widać w lustrze", "Pierwsze zdjęcia kontrolne przód/bok."),
                Milestone(12, "Efekt na zdjęciu", "Porównanie sylwetki z dniem 1."),
            ))
        Goal.MASS -> GoalModel("Masa mięśniowa (szac.)", "+", "kg", w * 0.006 * 3 * xf * sx * adh, w * 0.011 * 3 * xf * sx * adh, lin,
            listOf(
                Secondary("Siła", "+", 20 * xf, 40 * xf, "%", dim),
                Secondary("Obwód ramienia", "+", 0.5 * xf, 1.5 * xf, "cm", lin),
            ),
            listOf(
                Milestone(2, "Adaptacja nerwowa", "Ciężary rosną szybciej niż mięśnie — to normalne."),
                Milestone(4, "Pierwszy przyrost", "Warunek: nadwyżka ~250 kcal i 1,6–2 g białka/kg."),
                Milestone(8, "Pełniejsze mięśnie", "Ramiona i klatka wyraźniej w koszulce."),
                Milestone(12, "Zdjęcie kontrolne", "Porównanie sylwetki z dniem 1."),
            ))
        Goal.STRENGTH -> GoalModel("Siła w głównych ćwiczeniach", "+", "%", 20 * xf * adh, 45 * xf * adh, dim,
            listOf(Secondary("Masa mięśniowa", "+", w * 0.003 * 3 * xf * sx, w * 0.007 * 3 * xf * sx, "kg", lin)),
            listOf(
                Milestone(2, "Technika", "Pierwsze postępy to głównie lepsza koordynacja."),
                Milestone(4, "Szybkie postępy", "Co tydzień +1 powtórzenie lub +2,5 kg."),
                Milestone(8, "Pierwsze rekordy", "Test 5 powtórzeń maksymalnych."),
                Milestone(12, "Nowy poziom", "Przejście na trudniejsze warianty ćwiczeń."),
            ))
        Goal.CONDITION -> GoalModel("Wydolność (VO₂max)", "+", "%", 6 * xf * adh, 15 * xf * adh, dim,
            listOf(
                Secondary("Tętno spoczynkowe", "−", 3.0, 8.0, "ud./min", dim),
                Secondary("Czas wysiłku do zmęczenia", "+", 15 * xf, 35 * xf, "%", dim),
            ),
            listOf(
                Milestone(2, "Mniej zadyszki", "Schody i szybki marsz wyraźnie łatwiejsze."),
                Milestone(4, "Szybsza regeneracja", "Tętno szybciej wraca po interwałach."),
                Milestone(8, "Dłuższy wysiłek", "Wydłużamy odcinki pracy."),
                Milestone(12, "Test kontrolny", "Powtórz test 12-minutowy z tygodnia 1."),
            ))
        Goal.RECOMP -> GoalModel("Tkanka tłuszczowa", "−", "pkt %", 1.5 * adh, 3.5 * adh, lin,
            listOf(
                Secondary("Obwód talii", "−", 2 * adh, 5 * adh, "cm", lin),
                Secondary("Masa mięśniowa", "+", w * 0.003 * 3 * xf * sx, w * 0.008 * 3 * xf * sx, "kg", lin),
            ),
            listOf(
                Milestone(2, "Technika i nawyk", "Waga stoi w miejscu — to oczekiwane przy rekompozycji."),
                Milestone(4, "Mocniej w treningu", "Siła rośnie przy tej samej wadze."),
                Milestone(8, "Węższa talia", "Zmierz talię i zrób zdjęcia kontrolne."),
                Milestone(12, "Inna sylwetka", "Podobna waga, wyraźnie inny kształt."),
            ))
        Goal.MOBILITY -> GoalModel("Skłon w przód", "+", "cm", 4 * adh, 10 * adh, dim,
            listOf(
                Secondary("Dyskomfort pleców (0–10)", "−", 1.0, 3.0, "pkt", dim),
                Secondary("Czas deski", "+", 20.0, 60.0, "s", dim),
            ),
            listOf(
                Milestone(2, "Lżej rano", "Mniej sztywności po wstaniu."),
                Milestone(4, "Większy zakres", "Skłon i przysiad głębsze bez bólu."),
                Milestone(8, "Stabilny core", "Deska i bird dog dłużej, bez kompensacji."),
                Milestone(12, "Nawyk na lata", "Krótka sesja utrzymania 2× w tygodniu."),
            ))
    }
}

fun forecast(p: Profile, horizonWeeks: Int): Forecast {
    val g = model(p)
    fun range(lo: Double, hi: Double, c: Curve, w: Int) = fmt(lo * c.at(w.toDouble())) + "–" + fmt(hi * c.at(w.toDouble()))
    fun x(t: Double) = (24 + t * 280 / 12).toFloat()
    val max = g.hi * 1.1
    fun y(v: Double) = (126 - v / max * 106).toFloat()
    val upper = (0..12).map { Point(x(it.toDouble()), y(g.hi * g.curve.at(it.toDouble()))) }
    val lower = (0..12).map { Point(x(it.toDouble()), y(g.lo * g.curve.at(it.toDouble()))) }
    val kcal = goalKcalAdjustment(p.goal)
    val assume = "Założenia: ${p.daysPerWeek} treningi/tydz., regularność ≥80%, 7+ h snu" +
        (if (kcal != 0) ", dieta " + (if (kcal > 0) "+" else "−") + kotlin.math.abs(kcal) + " kcal/dzień" else "") +
        ". Zakresy na podstawie typowych wyników badań dla poziomu: " + p.experience.label.lowercase() +
        ". Pominięte treningi przesuwają wynik w stronę dolnej granicy."
    return Forecast(
        horizonWeeks = horizonWeeks,
        metric = g.metric,
        main = g.sign + range(g.lo, g.hi, g.curve, horizonWeeks) + " " + g.unit,
        hi = g.hi,
        lo = g.lo,
        upper = upper,
        lower = lower,
        markerX = x(horizonWeeks.toDouble()),
        secondary = g.secondary.map { ForecastLine(it.label, it.sign + range(it.lo, it.hi, it.curve, horizonWeeks) + " " + it.unit) },
        milestones = g.milestones.map {
            ForecastMilestone(it.week, it.title, g.metric + ": " + g.sign + range(g.lo, g.hi, g.curve, it.week) + " " + g.unit + ". " + it.text, it.week <= horizonWeeks)
        },
        assumptions = assume,
    )
}
