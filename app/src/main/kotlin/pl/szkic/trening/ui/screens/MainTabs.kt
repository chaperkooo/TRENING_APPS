package pl.szkic.trening.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.szkic.trening.core.DAYS_OF_WEEK
import pl.szkic.trening.core.EXERCISES
import pl.szkic.trening.core.Location
import pl.szkic.trening.core.MUSCLE_SHORT
import pl.szkic.trening.core.Point
import pl.szkic.trening.core.fmt
import pl.szkic.trening.core.forecast
import pl.szkic.trening.core.weightChart
import pl.szkic.trening.data.AppViewModel
import pl.szkic.trening.platform.drawLabel
import pl.szkic.trening.platform.rememberLabelPaint
import pl.szkic.trening.data.ExerciseFrom
import pl.szkic.trening.data.Screen
import pl.szkic.trening.data.UiState
import pl.szkic.trening.ui.components.Btn
import pl.szkic.trening.ui.components.DuotoneImage
import pl.szkic.trening.ui.components.H6
import pl.szkic.trening.ui.components.HairlineGrid
import pl.szkic.trening.ui.components.Kicker
import pl.szkic.trening.ui.components.Muted
import pl.szkic.trening.ui.components.NumberInput
import pl.szkic.trening.ui.components.ScrollBody
import pl.szkic.trening.ui.components.SegItem
import pl.szkic.trening.ui.components.SegRow
import pl.szkic.trening.ui.components.T
import pl.szkic.trening.ui.components.Tag
import pl.szkic.trening.ui.components.TagKind
import pl.szkic.trening.ui.components.ViewBoxCanvas
import pl.szkic.trening.ui.components.blueprint
import pl.szkic.trening.ui.components.bottomRule
import pl.szkic.trening.ui.components.media
import pl.szkic.trening.ui.theme.Ink
import pl.szkic.trening.ui.theme.Type
import pl.szkic.trening.ui.theme.body
import pl.szkic.trening.ui.theme.heading

private val TAB_PADDING = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)

@Composable
private fun TabHeader(kicker: String, title: String, note: String? = null, noteSize: Int = 13) {
    Column {
        Kicker(kicker)
        T(title, heading(36.sp), Modifier.padding(top = 2.dp))
        if (note != null) T(note, body(noteSize.sp, Ink.neutral700, lineHeight = 1.4f))
    }
}

val UiState.goalLabel: String get() = goal.label

// ───────────────────────────── Plan ─────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColumnScope.PlanTab(vm: AppViewModel) {
    val s = vm.state
    val plan = s.plan
    val where = when (s.location) {
        Location.GYM -> "siłownia"
        Location.OUTDOOR -> "plener"
        Location.HOME -> "dom, " + if (s.equipment.isNotEmpty()) "${s.equipment.size} sprzętów" else "bez sprzętu"
    }
    ScrollBody(TAB_PADDING, gap = 18.dp) {
        TabHeader("Tydzień 1 z 12 · ${s.goalLabel}", "Twój plan", "${s.days} treningi × ${s.minutes} min · $where")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DAYS_OF_WEEK.forEach { dow ->
                val i = plan.days.indexOfFirst { it.dayOfWeek == dow }
                val training = i >= 0
                val done = training && i in s.doneDays
                Column(
                    Modifier.weight(1f)
                        .border(1.dp, if (training) Ink.accent else Ink.divider)
                        .background(if (done) Ink.accent else Ink.bg.copy(alpha = 0f))
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val fg = when { done -> Ink.bg; training -> Ink.text; else -> Ink.neutral500 }
                    T(dow, body(12.sp, fg, lineHeight = 1.3f))
                    T(when { done -> "✓"; training -> "ABC"[i % 3].toString(); else -> "·" }, heading(16.sp, fg))
                }
            }
        }
        plan.days.forEachIndexed { i, d ->
            val doneDay = i in s.doneDays
            Column(
                Modifier.fillMaxWidth().blueprint().clickable(role = Role.Button) { vm.update { copy(screen = Screen.Day, dayIndex = i) } }.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Kicker("${d.dayOfWeek} · ${d.name}", Modifier.weight(1f))
                    Tag(if (doneDay) "Zrobione" else if (i == 0) "Dziś" else "Zaplanowane", if (doneDay) TagKind.Accent else TagKind.Outline)
                }
                T(d.focus, heading(22.sp, lineHeight = 1.2f))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    d.items.forEach { T(it.name, body(13.sp, Ink.neutral700, lineHeight = 1.3f)) }
                }
                T("${d.items.size} ćwiczeń · ok. ${s.minutes} min", body(12.sp, Ink.text.copy(alpha = 0.5f), lineHeight = 1.3f))
            }
        }
    }
}

// ───────────────────────────── Ćwiczenia ─────────────────────────────

@Composable
fun ColumnScope.LibraryTab(vm: AppViewModel) {
    val s = vm.state
    val avail = s.profile.availableExercises.toSet()
    val sorted = EXERCISES.values.sortedBy { if (it.id in avail) 0 else 1 }
    ScrollBody(TAB_PADDING, gap = 14.dp) {
        TabHeader("Dobrane do Twojego sprzętu", "Ćwiczenia", "${s.dbCount} ćwiczeń zapisanych w pamięci telefonu · animacje 3D działają offline", 12)
        sorted.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { ex ->
                    val ok = ex.id in avail
                    Column(
                        Modifier.weight(1f).alpha(if (ok) 1f else 0.45f).blueprint()
                            .clickable(role = Role.Button) { vm.openExercise(ex.id, ExerciseFrom.Library) }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DuotoneImage(media(ex.id).image, Modifier.fillMaxWidth().aspectRatio(1f))
                        T(ex.name, heading(16.sp, lineHeight = 1.2f))
                        T(if (ok) ex.primary.joinToString(", ") { MUSCLE_SHORT.getValue(it) } else "Wymaga: " + ex.eqLabel.lowercase(), body(12.sp, Ink.neutral700, lineHeight = 1.3f))
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

// ───────────────────────────── Rezultaty ─────────────────────────────

private fun polyline(points: List<Point>): Path = Path().apply {
    points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
}

@Composable
fun ColumnScope.ResultsTab(vm: AppViewModel) {
    val s = vm.state
    val fc = forecast(s.profile, s.horizon)
    val paint = rememberLabelPaint()
    ScrollBody(TAB_PADDING) {
        TabHeader("Prognoza · ${s.goalLabel}", "Realne rezultaty")
        SegRow(listOf(4, 8, 12).map { SegItem("$it tyg.", s.horizon == it, { vm.update { copy(horizon = it) } }) })
        Column(Modifier.fillMaxWidth().blueprint().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            T("${fc.metric} · po ${fc.horizonWeeks} tyg.".uppercase(), body(12.sp, Ink.muted, lineHeight = 1.3f).copy(letterSpacing = Type.microLabel.letterSpacing))
            T(fc.main, heading(46.sp, Ink.accent800, lineHeight = 1f))
            ViewBoxCanvas(320f, 150f, Modifier.padding(top = 10.dp)) { _ ->
                drawLine(Ink.divider, Offset(24f, 126f), Offset(304f, 126f), 1f)
                drawLine(Ink.divider, Offset(24f, 20f), Offset(24f, 126f), 1f)
                drawPath(polyline(fc.upper + fc.lower.reversed()).apply { close() }, Ink.accent200)
                drawPath(polyline(fc.upper), Ink.accent, style = Stroke(1.5f))
                drawPath(polyline(fc.lower), Ink.accent, style = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))))
                drawLine(Ink.text, Offset(fc.markerX, 14f), Offset(fc.markerX, 126f), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 2f)))
                drawLabel(paint, "0", 24f, 142f, 0)
                drawLabel(paint, "4", 117f, 142f, 0)
                drawLabel(paint, "8", 211f, 142f, 0)
                drawLabel(paint, "12 tyg.", 304f, 142f, 1)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                T("— górna granica (≥90% treningów)", body(12.sp, Ink.neutral700, lineHeight = 1.3f))
                T("- - dolna", body(12.sp, Ink.neutral700, lineHeight = 1.3f))
            }
        }
        Column {
            fc.secondary.forEach { line ->
                Row(Modifier.fillMaxWidth().bottomRule().padding(vertical = 10.dp), verticalAlignment = Alignment.Bottom) {
                    T(line.label, body(14.sp), Modifier.weight(1f))
                    T(line.value, heading(20.sp))
                }
            }
        }
        Column {
            H6("Kamienie milowe", Modifier.padding(bottom = 10.dp))
            fc.milestones.forEach { m ->
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    T("Tydz. ${m.week}", heading(22.sp, if (m.reached) Ink.accent700 else Ink.neutral500), Modifier.width(56.dp))
                    Row(Modifier.weight(1f)) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(if (m.reached) Ink.accent else Ink.divider))
                        Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            T(m.title, heading(17.sp))
                            T(m.text, body(13.sp, Ink.neutral800, lineHeight = 1.45f))
                        }
                    }
                }
            }
        }
        Muted(fc.assumptions, 12.sp)
    }
}

// ───────────────────────────── Postępy ─────────────────────────────

@Composable
fun ColumnScope.ProgressTab(vm: AppViewModel) {
    val s = vm.state
    val p = s.profile
    val w0 = p.weightKg
    val lastW = s.weights.lastOrNull() ?: w0
    val diff = lastW - w0
    val chart = weightChart(p, s.weights)
    ScrollBody(TAB_PADDING, gap = 18.dp) {
        TabHeader("Tydzień 1", "Postępy")
        HairlineGrid(
            listOf(
                "${s.history.size}" to "Treningi",
                "${s.doneDays.size}/${s.plan.days.size}" to "Ten tydzień",
                (if (diff > 0) "+" else if (diff < 0) "−" else "") + fmt(kotlin.math.abs(diff)) + " kg" to "Zmiana wagi",
            ),
            columns = 3,
        ) { (v, l) ->
            Column(Modifier.padding(12.dp)) {
                T(v, heading(28.sp, lineHeight = 1f))
                T(l, body(12.sp, Ink.muted, lineHeight = 1.4f))
            }
        }
        Column(Modifier.fillMaxWidth().blueprint().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                T("Waga", Type.h4, Modifier.weight(1f))
                T("start ${fmt(w0)} kg · teraz ${fmt(lastW)} kg", body(13.sp, Ink.muted, lineHeight = 1.3f))
            }
            ViewBoxCanvas(320f, 110f) { _ ->
                drawLine(Ink.divider, Offset(10f, 96f), Offset(310f, 96f), 1f)
                if (chart.targetBand.isNotEmpty()) drawPath(polyline(chart.targetBand).apply { close() }, Ink.accent100)
                drawPath(polyline(chart.points), Ink.accent700, style = Stroke(1.5f))
                chart.points.forEach {
                    drawCircle(Ink.bg, 3f, Offset(it.x, it.y))
                    drawCircle(Ink.accent700, 3f, Offset(it.x, it.y), style = Stroke(1.5f))
                }
            }
            Muted("Pole w tle = prognozowany zakres dla Twojego celu.", 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberInput(s.weightInput, { v -> vm.update { copy(weightInput = v) } }, Modifier.weight(1f), decimal = true, placeholder = "Dzisiejsza waga (kg)")
                Btn("Zapisz", { vm.addWeight() })
            }
        }
        Column {
            H6("Historia treningów", Modifier.padding(bottom = 6.dp))
            if (s.history.isEmpty()) T("Brak treningów. Pierwszy czeka w planie.", body(14.sp, Ink.neutral700), Modifier.padding(vertical = 10.dp))
            s.history.forEach { h ->
                Row(Modifier.fillMaxWidth().bottomRule().padding(vertical = 10.dp)) {
                    T("${h.date} · ${h.name}", body(14.sp), Modifier.weight(1f))
                    T(h.meta, body(14.sp, Ink.muted))
                }
            }
        }
        Btn("Zrób zdjęcia kontrolne (co 4 tyg.)", { vm.go(Screen.Photos) }, Modifier.fillMaxWidth())
    }
}

