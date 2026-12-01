package pl.szkic.trening.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import pl.szkic.trening.R
import pl.szkic.trening.core.ActivityLevel
import pl.szkic.trening.core.EQUIPMENT_HOME
import pl.szkic.trening.core.EQUIPMENT_OUTDOOR
import pl.szkic.trening.core.EXERCISES
import pl.szkic.trening.core.Experience
import pl.szkic.trening.core.Goal
import pl.szkic.trening.core.Location
import pl.szkic.trening.core.Sex
import pl.szkic.trening.core.analyzeBody
import pl.szkic.trening.core.fmt
import pl.szkic.trening.data.AppViewModel
import pl.szkic.trening.data.Photo
import pl.szkic.trening.data.Screen
import pl.szkic.trening.platform.rememberPhotoCapture
import pl.szkic.trening.ui.components.BottomAction
import pl.szkic.trening.ui.components.Btn
import pl.szkic.trening.ui.components.BtnKind
import pl.szkic.trening.ui.components.DuotoneBitmap
import pl.szkic.trening.ui.components.Field
import pl.szkic.trening.ui.components.H6
import pl.szkic.trening.ui.components.HairlineGrid
import pl.szkic.trening.ui.components.Icons
import pl.szkic.trening.ui.components.Kicker
import pl.szkic.trening.ui.components.LoopingVideo
import pl.szkic.trening.ui.components.Muted
import pl.szkic.trening.ui.components.NumberInput
import pl.szkic.trening.ui.components.Numbered
import pl.szkic.trening.ui.components.PrimaryButton
import pl.szkic.trening.ui.components.ScreenTitle
import pl.szkic.trening.ui.components.ScrollBody
import pl.szkic.trening.ui.components.SegBox
import pl.szkic.trening.ui.components.SegItem
import pl.szkic.trening.ui.components.SegRow
import pl.szkic.trening.ui.components.T
import pl.szkic.trening.ui.components.Tag
import pl.szkic.trening.ui.components.blueprint
import pl.szkic.trening.ui.components.svgPath
import pl.szkic.trening.ui.components.viewBox
import pl.szkic.trening.ui.theme.Ink
import pl.szkic.trening.ui.theme.Type
import pl.szkic.trening.ui.theme.body
import pl.szkic.trening.ui.theme.heading

// ───────────────────────────── 0 · Start ─────────────────────────────

@Composable
fun ColumnScope.WelcomeScreen(vm: AppViewModel) {
    Column(Modifier.weight(1f).padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        T("SZKIC", heading(20.sp).copy(letterSpacing = 0.12.em))
        Box(Modifier.weight(1f).fillMaxWidth().blueprint()) {
            LoopingVideo(R.raw.anim_squat_goblet, R.drawable.ex_squat_goblet, Modifier.fillMaxSize().clipToBounds())
        }
        Column {
            Kicker("Plan treningowy na wymiar", Modifier.padding(bottom = 6.dp))
            T("Najpierw pomiar.\nPotem plan.", heading(44.sp), Modifier.padding(bottom = 10.dp))
            T("Podaj dane, zrób dwa zdjęcia sylwetki, wybierz cel i sprzęt. Ułożymy plan i pokażemy realne efekty w czasie.", body(15.sp, Ink.neutral700))
        }
        PrimaryButton("Zaczynamy", { vm.go(Screen.Profile) }, minHeight = 52.dp, fontSize = 18.sp)
        T("Ok. 3 minuty", body(12.sp, Ink.muted), Modifier.fillMaxWidth().offset(y = (-8).dp), align = TextAlign.Center)
    }
}

// ───────────────────────────── 1 · Dane ─────────────────────────────

@Composable
fun ColumnScope.ProfileScreen(vm: AppViewModel) {
    val s = vm.state
    ScrollBody(gap = 18.dp) {
        ScreenTitle("Twoje dane", "Potrzebne do analizy sylwetki, kalorii i prognozy.")
        Field("Płeć") { SegRow(Sex.entries.map { SegItem(it.label, s.sex == it, { vm.update { copy(sex = it) } }) }) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field("Wiek", Modifier.weight(1f)) { NumberInput(s.age, { v -> vm.update { copy(age = v) } }) }
            Field("Wzrost (cm)", Modifier.weight(1f)) { NumberInput(s.height, { v -> vm.update { copy(height = v) } }) }
            Field("Waga (kg)", Modifier.weight(1f)) { NumberInput(s.weight, { v -> vm.update { copy(weight = v) } }, decimal = true) }
        }
        Field("Aktywność poza treningiem") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ActivityLevel.entries.forEach { a ->
                    SegBox(s.activity == a, { vm.update { copy(activity = a) } }, minHeight = 44.dp) { fg ->
                        Column {
                            T(a.label, body(14.sp, fg, androidx.compose.ui.text.font.FontWeight.Medium, lineHeight = 1.3f))
                            T(a.sub, body(12.sp, fg.copy(alpha = 0.8f), lineHeight = 1.3f))
                        }
                    }
                }
            }
        }
        Field("Doświadczenie treningowe") { SegRow(Experience.entries.map { SegItem(it.shortLabel, s.experience == it, { vm.update { copy(experience = it) } }) }) }
        Field("Treningi w tygodniu") { SegRow((2..5).map { SegItem("$it", s.days == it, { vm.update { copy(days = it) } }) }) }
        Field("Czas na jeden trening") { SegRow(listOf(30, 45, 60).map { SegItem("$it min", s.minutes == it, { vm.update { copy(minutes = it) } }) }) }
    }
    BottomAction { PrimaryButton("Dalej", { vm.go(Screen.Photos) }, enabled = s.profileValid) }
}

// ───────────────────────────── 2 · Zdjęcia ─────────────────────────────

private const val FRONT_HEAD = "M60 16a10 10 0 1 0 -20 0a10 10 0 1 0 20 0z"
private const val FRONT_BODY = "M42 28 L58 28 L60 32 L72 34 Q80 36 80 46 L84 96 L76 98 L70 60 L68 96 L70 112 L66 190 L54 190 L51 116 L49 116 L46 190 L34 190 L30 112 L32 96 L30 60 L24 98 L16 96 L20 46 Q20 36 28 34 L40 32 Z"
private const val SIDE_HEAD = "M62 16a10 10 0 1 0 -20 0a10 10 0 1 0 20 0z"
private const val SIDE_BODY = "M46 28 L56 28 L60 36 Q64 48 60 60 L62 92 Q66 104 60 116 L62 190 L46 190 L46 116 Q40 104 42 92 L40 60 Q38 40 46 28 Z"

private val frontPath by lazy { svgPath(FRONT_HEAD + FRONT_BODY) }
private val sidePath by lazy { svgPath(SIDE_HEAD + SIDE_BODY) }
private val frontMarks by lazy { svgPath("M26 38 L74 38 M32 110 L68 110 M50 26 L50 110") }
private val sideAxis by lazy { svgPath("M53 4 L53 190") }
private val sideSpine by lazy { svgPath("M56 16 L52 36 L51 100 L54 150 L54 186") }
private val frontDots = listOf(26f to 38f, 74f to 38f, 32f to 110f, 68f to 110f, 40f to 150f, 60f to 150f)
private val sideDots = listOf(56f to 16f, 52f to 36f, 51f to 100f, 54f to 150f)

/** 3:4 blueprint frame with the photo (duotone), a silhouette guide and optional analysis overlays. */
@Composable
private fun PhotoFrame(
    photo: Photo?,
    front: Boolean,
    outline: Boolean,
    landmarks: Boolean = false,
    scanTop: Float? = null,
    okLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().aspectRatio(3f / 4f).blueprint()) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            when (photo) {
                is Photo.Captured -> DuotoneBitmap(photo.bitmap, Modifier.fillMaxSize())
                Photo.Demo -> if (outline) Box(Modifier.fillMaxSize().background(Ink.neutral200))
                null -> Unit
            }
            Canvas(Modifier.fillMaxSize()) {
                inset(size.width * 0.18f, size.height * 0.1f, size.width * 0.18f, size.height * 0.1f) {
                        viewBox(100f, 200f) { _ ->
                            val path = if (front) frontPath else sidePath
                            if (photo == Photo.Demo) drawPath(path, Ink.neutral500)
                            if (outline) drawPath(
                                path, Ink.accent,
                                style = Stroke(1f, pathEffect = if (photo == null) PathEffect.dashPathEffect(floatArrayOf(4f, 3f)) else null),
                            )
                            if (landmarks) {
                                val dash = PathEffect.dashPathEffect(floatArrayOf(2f, 2f))
                                if (front) {
                                    drawPath(frontMarks, Ink.accent700, style = Stroke(1f, pathEffect = dash))
                                    frontDots.forEach { (x, y) -> drawCircle(Ink.bg, 2.5f, Offset(x, y)); drawCircle(Ink.accent700, 2.5f, Offset(x, y), style = Stroke(1f)) }
                                } else {
                                    drawPath(sideAxis, Ink.accent700, style = Stroke(1f, pathEffect = dash))
                                    drawPath(sideSpine, Ink.accent700, style = Stroke(1f))
                                    sideDots.forEach { (x, y) -> drawCircle(Ink.bg, 2.5f, Offset(x, y)); drawCircle(Ink.accent700, 2.5f, Offset(x, y), style = Stroke(1f)) }
                                }
                            }
                        }
                    }
            }
            if (scanTop != null) BoxWithConstraints(Modifier.fillMaxSize()) {
                Box(
                    Modifier.offset(y = maxHeight * scanTop).fillMaxWidth().height(2.dp)
                        .shadow(12.dp, spotColor = Ink.accent, ambientColor = Ink.accent)
                        .background(Ink.accent),
                )
            }
        }
        if (okLabel != null) Tag("✓ $okLabel", modifier = Modifier.padding(8.dp))
    }
}

@Composable
fun ColumnScope.PhotosScreen(vm: AppViewModel) {
    val s = vm.state
    val capture = rememberPhotoCapture { front, bmp -> vm.setPhoto(front, bmp) }

    ScrollBody {
        ScreenTitle("Zdjęcia sylwetki", "Dwa ujęcia: przód i bok. Bez nich nie ułożymy planu.")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(true to s.front, false to s.side).forEach { (front, photo) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhotoFrame(photo, front, outline = true, okLabel = if (photo != null) (if (front) "Przód" else "Bok") else null)
                    Btn(if (front) "Przód" else "Bok", { capture(front) }, Modifier.fillMaxWidth(), icon = Icons.Camera)
                }
            }
        }
        Btn("Użyj zdjęć przykładowych", { vm.useDemoPhotos() }, kind = BtnKind.Ghost, minHeight = 40.dp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            H6("Jak zrobić dobre zdjęcie")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Numbered("01", "Obcisły strój, boso, całe ciało w kadrze.", color = Ink.neutral800)
                Numbered("02", "Telefon na wysokości bioder, 2–3 m od Ciebie.", color = Ink.neutral800)
                Numbered("03", "Jasne, równe światło; ręce lekko odsunięte od tułowia.", color = Ink.neutral800)
            }
            Muted("Zdjęcia zostają na telefonie i służą tylko do Twojej analizy.", 12.sp, Modifier.padding(top = 4.dp))
        }
    }
    BottomAction { PrimaryButton("Analizuj sylwetkę", { vm.startScan() }, enabled = s.front != null && s.side != null) }
}

// ───────────────────────────── 2b · Analiza ─────────────────────────────

@Composable
fun ColumnScope.AnalysisScreen(vm: AppViewModel) {
    val s = vm.state
    val scanning = s.scanning
    val p = s.profile
    val a = analyzeBody(p)
    ScrollBody {
        ScreenTitle(
            if (scanning) "Analizuję sylwetkę" else "Wynik analizy",
            if (scanning) "Wykrywam punkty ciała i proporcje…" else "Na podstawie zdjęć i Twoich danych.",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            val top = if (scanning) s.scanPct / 100f else null
            PhotoFrame(s.front, true, outline = false, landmarks = !scanning, scanTop = top, modifier = Modifier.weight(1f))
            PhotoFrame(s.side, false, outline = false, landmarks = !scanning, scanTop = top, modifier = Modifier.weight(1f))
        }
        if (scanning) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    T(when { s.scanPct < 35 -> "Kontur sylwetki"; s.scanPct < 70 -> "Punkty: barki, biodra, kolana"; else -> "Postawa z profilu" }, body(13.sp), Modifier.weight(1f))
                    T("${s.scanPct}%", body(13.sp))
                }
                pl.szkic.trening.ui.components.Bar(s.scanPct / 100f)
            }
        } else {
            data class Metric(val label: String, val value: String, val note: String)
            HairlineGrid(
                listOf(
                    Metric("BMI", fmt(a.bmi), a.bmiNote),
                    Metric("Tkanka tłuszcz.", a.bodyFatRange, "szacunek ze zdjęć"),
                    Metric("Postawa", "Barki do przodu", "głowa lekko wysunięta"),
                    Metric("Zapotrzebowanie", fmt(a.tdeeRounded.toDouble(), 0) + " kcal", "BMR " + fmt(Math.round(a.bmr).toDouble(), 0) + " kcal"),
                ),
                columns = 2,
            ) { m ->
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    T(m.label.uppercase(), Type.microLabel)
                    T(m.value, heading(26.sp, lineHeight = 1.1f))
                    T(m.note, body(12.sp, Ink.neutral700, lineHeight = 1.3f))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                H6("Wnioski dla planu")
                Numbered("01", "Więcej pracy dla górnej części pleców — koryguje wysunięte barki.")
                Numbered("02", "Kalorie pod cel: ok. ${fmt(a.targetKcal.toDouble(), 0)} kcal/dzień, białko ${fmt(a.proteinGrams.toDouble(), 0)} g.")
                Numbered("03", if (p.experience == Experience.BEGINNER) "Start od lżejszych wariantów i nauki techniki." else "Progresja ciężaru co 1–2 tygodnie.")
                Muted("Tkanka tłuszczowa ze zdjęć to szacunek (±3 pkt %). Dokładniejszy pomiar: DEXA lub fałdomierz.", 12.sp)
            }
        }
    }
    BottomAction { PrimaryButton("Dalej: gdzie trenujesz", { vm.go(Screen.Location) }, enabled = !scanning) }
}

// ───────────────────────────── 3 · Miejsce ─────────────────────────────

@Composable
fun ColumnScope.LocationScreen(vm: AppViewModel) {
    val s = vm.state
    ScrollBody {
        ScreenTitle("Gdzie trenujesz?", "Od tego zależy dobór ćwiczeń.")
        Location.entries.forEach { l ->
            SegBox(
                s.location == l, { vm.update { copy(location = l) } }, minHeight = 76.dp,
                padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) { fg ->
                T(l.mark, heading(24.sp, fg), Modifier.width(30.dp))
                Column {
                    T(l.label, heading(20.sp, fg))
                    T(l.sub, body(13.sp, fg.copy(alpha = 0.85f), lineHeight = 1.3f))
                }
            }
        }
    }
    BottomAction { PrimaryButton("Dalej", { vm.afterLocation() }) }
}

// ───────────────────────────── 4 · Sprzęt ─────────────────────────────

@Composable
fun ColumnScope.EquipmentScreen(vm: AppViewModel) {
    val s = vm.state
    val list = if (s.location == Location.OUTDOOR) EQUIPMENT_OUTDOOR else EQUIPMENT_HOME
    ScrollBody {
        Column {
            T(if (s.location == Location.OUTDOOR) "Co zabierasz w plener?" else "Jaki sprzęt masz w domu?", Type.h2, Modifier.padding(bottom = 4.dp))
            Muted("Zaznacz wszystko, czym dysponujesz. Krzesło, kanapa, stół i ściana są wliczone — nie trzeba ich zaznaczać.")
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            list.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item ->
                        val on = item in s.equipment
                        SegBox(on, { vm.toggleEquipment(item) }, Modifier.weight(1f), role = Role.Checkbox, horizontalArrangement = Arrangement.SpaceBetween) { fg ->
                            T(item, body(14.sp, fg, lineHeight = 1.3f), Modifier.weight(1f))
                            T(if (on) "✓" else "", body(13.sp, fg, lineHeight = 1.3f))
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        SegBox(s.equipment.isEmpty(), { vm.update { copy(equipment = emptySet()) } }, role = Role.Checkbox) { fg ->
            T("Nie mam żadnego sprzętu — tylko masa ciała", body(14.sp, fg, lineHeight = 1.3f))
        }
        T("Dostępne ćwiczenia: ${s.profile.availableExercises.size} z ${EXERCISES.size}.", body(13.sp, Ink.neutral700))
    }
    BottomAction { PrimaryButton("Dalej: cel", { vm.go(Screen.Goal) }) }
}

// ───────────────────────────── 5 · Cel ─────────────────────────────

@Composable
fun ColumnScope.GoalScreen(vm: AppViewModel) {
    val s = vm.state
    ScrollBody(gap = 10.dp) {
        Box(Modifier.padding(bottom = 6.dp)) { ScreenTitle("Jaki jest Twój cel?", "Wybierz główny cel na najbliższe 12 tygodni.") }
        Goal.entries.forEach { g ->
            SegBox(s.goal == g, { vm.update { copy(goal = g) } }, minHeight = 60.dp, padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp)) { fg ->
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    T(g.label, heading(19.sp, fg))
                    T(g.sub, body(13.sp, fg.copy(alpha = 0.85f), lineHeight = 1.3f))
                }
            }
        }
    }
    BottomAction { PrimaryButton("Ułóż mój plan", { vm.generate() }) }
}

@Composable
fun ColumnScope.GeneratingScreen(vm: AppViewModel) {
    val p = vm.state.genPct
    Column(Modifier.weight(1f).fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
        Kicker("Układam plan")
        T(when { p < 35 -> "Dobieram ćwiczenia do sprzętu"; p < 70 -> "Ustalam serie, powtórzenia i przerwy"; else -> "Liczę prognozę rezultatów" }, Type.h2)
        pl.szkic.trening.ui.components.Bar(p / 100f)
    }
}

