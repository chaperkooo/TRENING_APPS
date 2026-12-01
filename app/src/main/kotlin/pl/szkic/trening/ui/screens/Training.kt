package pl.szkic.trening.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import pl.szkic.trening.core.EXERCISES
import pl.szkic.trening.core.MUSCLES
import pl.szkic.trening.core.MUSCLE_SHORT
import pl.szkic.trening.core.MuscleRole
import pl.szkic.trening.core.mmss
import pl.szkic.trening.core.twoDigits
import pl.szkic.trening.data.AppViewModel
import pl.szkic.trening.data.ExerciseFrom
import pl.szkic.trening.data.Screen
import pl.szkic.trening.ui.components.BottomAction
import pl.szkic.trening.ui.components.Bar
import pl.szkic.trening.ui.components.Btn
import pl.szkic.trening.ui.components.BtnKind
import pl.szkic.trening.ui.components.DuotoneImage
import pl.szkic.trening.ui.components.H6
import pl.szkic.trening.ui.components.HairlineGrid
import pl.szkic.trening.ui.components.IconBtn
import pl.szkic.trening.ui.components.Icons
import pl.szkic.trening.ui.components.Kicker
import pl.szkic.trening.ui.components.LoopingVideo
import pl.szkic.trening.ui.components.Numbered
import pl.szkic.trening.ui.components.PrimaryButton
import pl.szkic.trening.ui.components.ScrollBody
import pl.szkic.trening.ui.components.T
import pl.szkic.trening.ui.components.Tag
import pl.szkic.trening.ui.components.TagKind
import pl.szkic.trening.ui.components.blueprint
import pl.szkic.trening.ui.components.bottomRule
import pl.szkic.trening.ui.components.media
import pl.szkic.trening.ui.theme.Ink
import pl.szkic.trening.ui.theme.body
import pl.szkic.trening.ui.theme.heading

@Composable
private fun BackRow(label: String, onBack: () -> Unit, close: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconBtn(if (close) Icons.Close else Icons.ChevronLeft, onBack, if (close) "Zakończ" else "Wstecz")
        Kicker(label)
    }
}

// ───────────────────────────── Dzień treningowy ─────────────────────────────

@Composable
fun ColumnScope.DayScreen(vm: AppViewModel) {
    val s = vm.state
    val plan = s.plan
    val di = s.dayIndex.coerceAtMost(plan.days.lastIndex)
    val d = plan.days[di]
    BackRow("${d.dayOfWeek} · ${d.name}", { vm.go(Screen.Main) })
    ScrollBody(PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp), gap = 12.dp) {
        Column {
            T(d.focus, heading(34.sp))
            T("${d.items.size} ćwiczeń · ok. ${s.minutes} min · ${s.goal.label.lowercase()}", body(13.sp, Ink.neutral700, lineHeight = 1.4f))
        }
        Column {
            d.items.forEach { it ->
                val ex = EXERCISES.getValue(it.exerciseId)
                Row(
                    Modifier.fillMaxWidth().bottomRule().clickable(role = Role.Button) { vm.openExercise(it.exerciseId, ExerciseFrom.Day) }.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(72.dp).blueprint()) { DuotoneImage(media(it.exerciseId).image, Modifier.fillMaxSize()) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        T(it.name, heading(18.sp))
                        T(it.prescription, body(13.sp, Ink.neutral700, lineHeight = 1.3f))
                        T(ex.primary.joinToString(" · ") { m -> MUSCLE_SHORT.getValue(m) }, body(12.sp, Ink.accent700, lineHeight = 1.3f))
                    }
                    Icon(Icons.ChevronRight, null, Modifier.size(18.dp), tint = Ink.text)
                }
            }
        }
        if ("Wałek" in s.profile.effectiveEquipment) T("Na koniec: 5 min rolowania wałkiem (uda, łydki, górna część pleców).", body(13.sp, Ink.neutral700))
    }
    BottomAction(horizontal = 20.dp) { PrimaryButton("Start treningu", { vm.startWorkout(di) }, minHeight = 52.dp, fontSize = 18.sp, icon = Icons.Play) }
}

// ───────────────────────────── Szczegóły ćwiczenia ─────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColumnScope.ExerciseScreen(vm: AppViewModel) {
    val s = vm.state
    val id = s.exerciseId ?: "squat_goblet"
    val ex = EXERCISES.getValue(id)
    val m = media(id)
    val planItem = if (s.exerciseFrom == ExerciseFrom.Day) s.plan.days.getOrNull(s.dayIndex)?.items?.find { it.exerciseId == id } else null
    BackRow(ex.eqLabel, { vm.back() })
    ScrollBody(PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
        T(ex.name, heading(34.sp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).blueprint()) {
                LoopingVideo(m.video, m.image, Modifier.fillMaxSize().clipToBounds())
                Tag("3D · animacja", modifier = Modifier.padding(10.dp))
            }
            T("Tempo: ${ex.tempo}", body(12.sp, Ink.neutral700, lineHeight = 1.3f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                H6("Pracujące mięśnie", Modifier.weight(1f))
                T("${ex.activations.size} mięśni · dotknij, by rozwinąć", body(12.sp, Ink.muted, lineHeight = 1.3f))
            }
            Box(Modifier.fillMaxWidth().aspectRatio(1f).blueprint().background(Ink.accent900)) {
                Image(painterResource(m.xray), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                T("RTG 3D · MIĘŚNIE I ŚCIĘGNA", body(11.sp, Ink.accent300, lineHeight = 1.3f).copy(letterSpacing = 0.12.em), Modifier.padding(10.dp))
                FlowRow(
                    Modifier.align(Alignment.BottomStart).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ex.primary.forEach { T(MUSCLES.getValue(it).name, body(12.sp, Ink.bg, lineHeight = 1.3f), Modifier.background(Ink.accent).padding(horizontal = 8.dp, vertical = 3.dp)) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Agonista ≥70% — wykonuje ruch", "Synergista 40–69%", "Stabilizator <40%").forEach { T(it, body(12.sp, Ink.neutral700, lineHeight = 1.3f)) }
            }
            Column {
                ex.activations.forEach { a ->
                    val info = MUSCLES.getValue(a.muscle)
                    val role = MuscleRole.of(a.percent)
                    val key = "$id:${a.muscle}"
                    val open = s.openMuscle == key
                    Column(Modifier.fillMaxWidth().bottomRule()) {
                        Column(
                            Modifier.fillMaxWidth().clickable(role = Role.Button) { vm.update { copy(openMuscle = if (open) null else key) } }.padding(vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row {
                                Column(Modifier.weight(1f)) {
                                    T(info.name, heading(17.sp))
                                    T(info.latin, body(12.sp, Ink.neutral700, lineHeight = 1.3f).copy(fontStyle = FontStyle.Italic))
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    T("${a.percent}%", heading(20.sp, lineHeight = 1f))
                                    Tag(role.label, when (role) { MuscleRole.AGONIST -> TagKind.Accent; MuscleRole.SYNERGIST -> TagKind.Outline; MuscleRole.STABILIZER -> TagKind.Neutral })
                                }
                            }
                            Bar(a.percent / 100f, height = 4.dp, fill = when (role) { MuscleRole.AGONIST -> Ink.accent; MuscleRole.SYNERGIST -> Ink.accent400; MuscleRole.STABILIZER -> Ink.neutral500 })
                            T(if (open) "Zwiń ▴" else "Przyczepy, ścięgna, funkcja ▾", body(12.sp, Ink.accent700, lineHeight = 1.3f))
                        }
                        if (open) Column(Modifier.padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Części" to info.parts,
                                "Przyczep początkowy" to info.origin,
                                "Przyczep końcowy / ścięgno" to info.insertion,
                                "Funkcja" to info.function,
                                "W tym ćwiczeniu" to "${info.name} ${role.description}.",
                            ).forEach { (k, v) ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    T(k, body(13.sp, Ink.muted, lineHeight = 1.4f), Modifier.width(96.dp))
                                    T(v, body(13.sp, lineHeight = 1.4f), Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            H6("Technika")
            ex.cues.forEachIndexed { i, c -> Numbered((i + 1).twoDigits(), c, indexWidth = 24.dp) }
        }
        if (planItem != null) Tag("W planie: ${planItem.prescription}", fontSize = 13.sp, padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp))
    }
}

// ───────────────────────────── Trening na żywo ─────────────────────────────

@Composable
fun ColumnScope.WorkoutScreen(vm: AppViewModel) {
    val s = vm.state
    val w = s.workout ?: return
    val day = s.plan.days[w.dayIndex]
    val item = day.items[w.exerciseIndex]
    val m = media(item.exerciseId)

    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconBtn(Icons.Close, { vm.quitWorkout() }, "Zakończ trening")
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            T("${day.dayOfWeek} · ${day.name} · ${day.focus}", body(12.sp, Ink.muted, lineHeight = 1.3f), maxLines = 1)
            Bar(w.progress(day))
        }
        T(mmss(w.elapsed), heading(20.sp), Modifier.width(56.dp), align = androidx.compose.ui.text.style.TextAlign.End)
    }
    ScrollBody(PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp), gap = 10.dp) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).blueprint()) {
            LoopingVideo(m.video, m.image, Modifier.fillMaxSize().clipToBounds())
            Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(104.dp).border(1.dp, Ink.accent700).background(Ink.accent900)) {
                Image(painterResource(m.xray), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Kicker("Ćwiczenie ${w.exerciseIndex + 1} z ${day.items.size}", Modifier.weight(1f))
            Btn("Technika", { vm.openExercise(item.exerciseId, ExerciseFrom.Workout) }, kind = BtnKind.Ghost, minHeight = 36.dp, fontSize = 13.sp)
        }
        T(item.name, heading(30.sp), Modifier.offset(y = (-6).dp))
        HairlineGrid(listOf("Seria" to "${w.set} / ${item.sets}", "Cel" to item.reps), columns = 2) { (l, v) ->
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                T(l, body(12.sp, Ink.muted, lineHeight = 1.3f))
                T(v, heading(30.sp, lineHeight = 1.1f))
            }
        }
        T("Następnie: ${w.nextLabel(day)}", body(13.sp, Ink.neutral700))
    }
    if (w.resting) {
        BottomAction(horizontal = 20.dp, background = Ink.accent900) {
            Row(verticalAlignment = Alignment.Bottom) {
                T("PRZERWA", body(12.sp, Ink.accent300, lineHeight = 1.3f).copy(letterSpacing = 0.08.em), Modifier.weight(1f))
                T(mmss(w.restLeft), heading(44.sp, Ink.bg, lineHeight = 1f))
            }
            Bar(w.restLeft.toFloat() / w.restMax.coerceAtLeast(1), track = Ink.accent800, fill = Ink.accent400)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn("+15 s", { vm.addRest() }, Modifier.weight(1f), fontSize = 15.sp, contentColor = Ink.bg, borderColor = Ink.accent700)
                Btn("Pomiń przerwę", { vm.skipRest() }, Modifier.weight(1f), fontSize = 15.sp, background = Ink.bg, contentColor = Ink.text, borderColor = Ink.bg)
            }
        }
    } else {
        BottomAction(horizontal = 20.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn("Pomiń", { vm.advance(skip = true) }, minHeight = 52.dp)
                PrimaryButton("Seria zrobiona", { vm.advance(skip = false) }, Modifier.weight(1f), minHeight = 52.dp, fontSize = 18.sp, icon = Icons.Check)
            }
        }
    }
}

// ───────────────────────────── Podsumowanie ─────────────────────────────

@Composable
fun ColumnScope.DoneScreen(vm: AppViewModel) {
    val last = vm.state.last ?: return
    Column(Modifier.weight(1f).fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
        Box(Modifier.size(72.dp).blueprint(), contentAlignment = Alignment.Center) { Icon(Icons.Check, null, Modifier.size(36.dp), tint = Ink.accent) }
        Column {
            Kicker(last.title)
            T("Trening zaliczony", heading(44.sp), Modifier.padding(top = 4.dp))
        }
        HairlineGrid(listOf("${last.minutes} min" to "Czas", "${last.setsDone}" to "Serie", "${last.day.items.size}" to "Ćwiczenia"), columns = 3) { (v, l) ->
            Column(Modifier.padding(12.dp)) {
                T(v, heading(28.sp, lineHeight = 1f))
                T(l, body(12.sp, Ink.muted, lineHeight = 1.4f))
            }
        }
        T("Następnym razem: jeśli ostatnia seria była łatwa, dodaj 1–2 powtórzenia lub ok. 5% ciężaru.", body(14.sp, Ink.neutral700))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton("Zobacz postępy", { vm.goTab(pl.szkic.trening.data.Tab.Progress) })
            Btn("Wróć do planu", { vm.go(Screen.Main) }, Modifier.fillMaxWidth(), minHeight = 48.dp, fontSize = 15.sp)
        }
    }
}

