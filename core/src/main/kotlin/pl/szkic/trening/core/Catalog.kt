package pl.szkic.trening.core

/** Static training catalogue: exercises, muscles, equipment, goals. Ported 1:1 from the Claude Design prototype. */

/** Short muscle names used in lists ("czworogłowe ud, pośladkowe"). */
val MUSCLE_SHORT: Map<String, String> = mapOf(
    "quads" to "czworogłowe ud", "glutes" to "pośladkowe", "hamstrings" to "dwugłowe ud",
    "chest" to "klatka piersiowa", "delts" to "barki", "triceps" to "triceps", "biceps" to "biceps",
    "lats" to "najszersze grzbietu", "upperback" to "górna część pleców", "traps" to "kaptury",
    "lowerback" to "prostowniki grzbietu", "abs" to "proste brzucha", "obliques" to "skośne brzucha",
    "calves" to "łydki", "forearms" to "przedramiona",
)

data class MuscleInfo(
    val name: String,
    val latin: String,
    val parts: String,
    val origin: String,
    val insertion: String,
    val function: String,
)

val MUSCLES: Map<String, MuscleInfo> = mapOf(
    "quads" to MuscleInfo("Czworogłowy uda", "m. quadriceps femoris", "prosty uda, obszerny boczny, obszerny przyśrodkowy, obszerny pośredni", "kolec biodrowy przedni dolny (prosty uda), trzon kości udowej", "ścięgno mięśnia czworogłowego → rzepka → więzadło rzepki → guzowatość piszczeli", "prostowanie kolana; prosty uda zgina też biodro"),
    "glutes" to MuscleInfo("Pośladkowy wielki", "m. gluteus maximus", "część powierzchowna i głęboka; współpracuje z pośladkowym średnim", "talerz kości biodrowej, kość krzyżowa i guziczna, więzadło krzyżowo-guzowe", "guzowatość pośladkowa kości udowej i pasmo biodrowo-piszczelowe", "prostowanie i rotacja zewnętrzna biodra, stabilizacja miednicy"),
    "hamstrings" to MuscleInfo("Kulszowo-goleniowe", "m. biceps femoris, m. semitendinosus, m. semimembranosus", "dwugłowy uda, półścięgnisty, półbłoniasty", "guz kulszowy (dwugłowy: też kresa chropawa)", "ścięgna podkolanowe → głowa strzałki i kłykieć przyśrodkowy piszczeli (gęsia stopka)", "zginanie kolana, prostowanie biodra, kontrola zawiasu biodrowego"),
    "chest" to MuscleInfo("Piersiowy większy", "m. pectoralis major", "część obojczykowa, mostkowo-żebrowa, brzuszna", "obojczyk, mostek, chrząstki żeber I–VI", "płaskie ścięgno → grzebień guzka większego kości ramiennej", "przywodzenie i zginanie poziome ramienia, rotacja wewnętrzna"),
    "delts" to MuscleInfo("Naramienny", "m. deltoideus", "akton przedni, boczny, tylny", "obojczyk, wyrostek barkowy, grzebień łopatki", "guzowatość naramienna kości ramiennej", "odwodzenie (boczny), zginanie (przedni) i prostowanie (tylny) ramienia"),
    "triceps" to MuscleInfo("Trójgłowy ramienia", "m. triceps brachii", "głowa długa, boczna, przyśrodkowa", "guzek podpanewkowy łopatki, tylna powierzchnia kości ramiennej", "ścięgno tricepsa → wyrostek łokciowy kości łokciowej", "prostowanie łokcia; głowa długa prostuje też ramię"),
    "biceps" to MuscleInfo("Dwugłowy ramienia", "m. biceps brachii", "głowa długa i krótka", "guzek nadpanewkowy (długa), wyrostek kruczy łopatki (krótka)", "ścięgno dystalne → guzowatość kości promieniowej; rozcięgno do powięzi przedramienia", "zginanie łokcia, supinacja przedramienia"),
    "lats" to MuscleInfo("Najszerszy grzbietu", "m. latissimus dorsi", "część kręgowa, biodrowa, żebrowa", "wyrostki kolczyste Th7–L5, powięź piersiowo-lędźwiowa, grzebień biodrowy, żebra IX–XII", "płaskie ścięgno → bruzda międzyguzkowa kości ramiennej", "przywodzenie, prostowanie i rotacja wewnętrzna ramienia; ściąganie w dół"),
    "upperback" to MuscleInfo("Równoległoboczne i czworoboczny (środek)", "mm. rhomboidei, m. trapezius pars transversa", "równoległoboczny większy i mniejszy, środkowa część czworobocznego", "wyrostki kolczyste C6–Th5", "brzeg przyśrodkowy łopatki, grzebień łopatki", "ściąganie łopatek, stabilizacja barków, korekta zaokrąglonych pleców"),
    "traps" to MuscleInfo("Czworoboczny (część górna)", "m. trapezius pars descendens", "część zstępująca", "kresa karkowa kości potylicznej, więzadło karkowe", "boczna 1/3 obojczyka, wyrostek barkowy", "unoszenie i rotacja górna łopatki przy ruchach nad głową"),
    "lowerback" to MuscleInfo("Prostownik grzbietu", "m. erector spinae", "biodrowo-żebrowy, najdłuższy, kolcowy", "kość krzyżowa, grzebień biodrowy, wyrostki kolczyste lędźwiowe", "żebra, wyrostki poprzeczne kręgów, wyrostek sutkowaty", "prostowanie i stabilizacja kręgosłupa, utrzymanie neutralnych pleców"),
    "abs" to MuscleInfo("Prosty brzucha", "m. rectus abdominis", "3–4 brzuśce rozdzielone smugami ścięgnistymi", "spojenie łonowe, grzebień łonowy", "chrząstki żeber V–VII, wyrostek mieczykowaty", "zginanie tułowia, usztywnienie korpusu, kontrola miednicy"),
    "obliques" to MuscleInfo("Skośne brzucha", "m. obliquus externus et internus abdominis", "skośny zewnętrzny i wewnętrzny", "żebra V–XII (zewn.), powięź piersiowo-lędźwiowa i grzebień biodrowy (wewn.)", "rozcięgno → kresa biała, grzebień biodrowy, więzadło pachwinowe", "rotacja i zgięcie boczne tułowia, antyrotacja"),
    "calves" to MuscleInfo("Trójgłowy łydki", "m. gastrocnemius, m. soleus", "brzuchaty łydki (2 głowy), płaszczkowaty", "kłykcie kości udowej (brzuchaty), piszczel i strzałka (płaszczkowaty)", "ścięgno Achillesa → guz piętowy", "zgięcie podeszwowe stopy, odbicie, amortyzacja lądowania"),
    "forearms" to MuscleInfo("Zginacze przedramienia", "m. flexor digitorum, m. brachioradialis", "zginacze palców i nadgarstka, ramienno-promieniowy", "nadkłykieć przyśrodkowy kości ramiennej", "ścięgna przez kanał nadgarstka → paliczki palców", "chwyt, zginanie nadgarstka, stabilizacja ciężaru w dłoni"),
)

/** Muscle engagement in percent. ≥70 agonist, 40–69 synergist, <40 stabiliser. */
data class Activation(val muscle: String, val percent: Int)

enum class MuscleRole(val label: String, val description: String) {
    AGONIST("Agonista", "wykonuje główną pracę w ruchu"),
    SYNERGIST("Synergista", "pomaga mięśniom głównym, przejmuje część obciążenia"),
    STABILIZER("Stabilizator", "utrzymuje pozycję stawów i tułowia przez cały ruch");

    companion object {
        fun of(percent: Int): MuscleRole = when {
            percent >= 70 -> AGONIST
            percent >= 40 -> SYNERGIST
            else -> STABILIZER
        }
    }
}

data class Exercise(
    val id: String,
    val name: String,
    val eqLabel: String,
    /** Each inner list is a group of alternatives; every group must be satisfied. */
    val requires: List<List<String>>,
    val tempo: String,
    val cues: List<String>,
    val activations: List<Activation>,
    val timed: Boolean = false,
    val cardio: Boolean = false,
) {
    val primary: List<String> get() = activations.filter { it.percent >= 70 }.map { it.muscle }
    val secondary: List<String> get() = activations.filter { it.percent < 70 }.map { it.muscle }

    fun isAvailableWith(equipment: Collection<String>): Boolean =
        requires.all { group -> group.any { it in equipment } }
}

private fun act(vararg pairs: Pair<String, Int>) = pairs.map { Activation(it.first, it.second) }

val EXERCISES: Map<String, Exercise> = listOf(
    Exercise("squat_goblet", "Przysiad goblet", "Hantla lub kettlebell", listOf(listOf("Hantle", "Kettlebell")), "2 s w dół · 1 s w górę",
        listOf("Trzymaj ciężar przy mostku, łokcie w dół.", "Schodź między kolana, tułów wyprostowany.", "Wypychaj się z całych stóp, nie odrywaj pięt."),
        act("quads" to 90, "glutes" to 75, "abs" to 40, "hamstrings" to 35, "lowerback" to 35, "upperback" to 30)),
    Exercise("squat_bw", "Przysiad", "Bez sprzętu", emptyList(), "2 s w dół · 1 s w górę",
        listOf("Stopy na szerokość bioder, palce lekko na zewnątrz.", "Biodra w tył i w dół, kolana podążają za palcami.", "Schodź do uda równoległego z podłogą, plecy proste."),
        act("quads" to 85, "glutes" to 70, "hamstrings" to 30, "abs" to 30, "calves" to 20)),
    Exercise("pushup", "Pompki", "Bez sprzętu", emptyList(), "2 s w dół · 1 s w górę",
        listOf("Dłonie pod barkami, ciało w jednej linii.", "Łokcie ok. 45° od tułowia.", "Klatka prawie dotyka podłogi, pełny wyprost na górze."),
        act("chest" to 85, "triceps" to 75, "delts" to 55, "abs" to 45)),
    Exercise("bench", "Wyciskanie hantli na ławce", "Hantle + ławka", listOf(listOf("Hantle", "Sztanga + obciążenie"), listOf("Ławka")), "2 s w dół · 1 s w górę",
        listOf("Łopatki ściągnięte i wbite w ławkę.", "Opuszczaj hantle do linii klatki przez 2 s.", "Wyciskaj nad barki, stopy mocno w podłodze."),
        act("chest" to 90, "triceps" to 70, "delts" to 55, "forearms" to 20)),
    Exercise("row_db", "Wiosłowanie hantlami", "Hantle lub kettlebell", listOf(listOf("Hantle", "Kettlebell")), "1 s w górę · pauza · 2 s w dół",
        listOf("Plecy proste, tułów prawie równolegle do podłogi.", "Ciągnij łokcie w stronę bioder.", "Zatrzymaj na 1 s ze ściągniętymi łopatkami."),
        act("lats" to 85, "upperback" to 80, "biceps" to 55, "delts" to 45, "lowerback" to 40, "forearms" to 35)),
    Exercise("pullup", "Podciąganie na drążku", "Drążek", listOf(listOf("Drążek")), "1 s w górę · 2 s w dół",
        listOf("Chwyt nachwytem, nieco szerzej niż barki.", "Najpierw ściągnij łopatki, potem ciągnij łokcie w dół.", "Broda nad drążek, opuszczanie powoli. Za trudne? Guma pod stopy."),
        act("lats" to 90, "biceps" to 70, "upperback" to 60, "forearms" to 55, "abs" to 35)),
    Exercise("rdl", "Martwy ciąg rumuński", "Hantle, kettlebell lub sztanga", listOf(listOf("Hantle", "Kettlebell", "Sztanga + obciążenie")), "3 s w dół · 1 s w górę",
        listOf("Kolana lekko ugięte i stałe przez cały ruch.", "Biodra w tył, ciężar blisko nóg.", "Czuj rozciąganie z tyłu ud, wróć napinając pośladki."),
        act("hamstrings" to 90, "glutes" to 80, "lowerback" to 60, "forearms" to 40, "upperback" to 30)),
    Exercise("swing", "Swing kettlebell", "Kettlebell", listOf(listOf("Kettlebell")), "dynamicznie",
        listOf("Ruch z bioder, nie z ramion.", "Mocny wyprost bioder wyrzuca kettlebell do wysokości barków.", "Na dole kettlebell między udami, plecy proste."),
        act("glutes" to 90, "hamstrings" to 75, "lowerback" to 55, "abs" to 45, "forearms" to 35, "delts" to 30)),
    Exercise("split", "Przysiad bułgarski / wykrok", "Bez sprzętu (opcj. hantle)", emptyList(), "2 s w dół · 1 s w górę",
        listOf("Długi rozkrok, tylne kolano opada pionowo w dół.", "Tułów wyprostowany, ciężar na przedniej nodze.", "Przednie kolano nad stopą."),
        act("quads" to 85, "glutes" to 80, "hamstrings" to 40, "calves" to 30, "obliques" to 30)),
    Exercise("plank", "Deska na przedramionach", "Bez sprzętu · mata", emptyList(), "trzymaj",
        listOf("Łokcie pod barkami, ciało w linii prostej.", "Napnij brzuch i pośladki.", "Oddychaj spokojnie, nie unoś ani nie opuszczaj bioder."),
        act("abs" to 85, "obliques" to 65, "delts" to 40, "glutes" to 35, "quads" to 25), timed = true),
    Exercise("bridge", "Mostek biodrowy", "Bez sprzętu · mata", emptyList(), "1 s w górę · pauza · 2 s w dół",
        listOf("Stopy blisko pośladków, na szerokość bioder.", "Unieś biodra do linii kolano–bark.", "Zatrzymaj 1–2 s, napnij pośladki."),
        act("glutes" to 90, "hamstrings" to 55, "lowerback" to 40, "abs" to 25)),
    Exercise("ohp", "Wyciskanie nad głowę", "Hantle, kettlebell, sztanga lub guma", listOf(listOf("Hantle", "Kettlebell", "Sztanga + obciążenie", "Gumy oporowe")), "1 s w górę · 2 s w dół",
        listOf("Napnij brzuch i pośladki, nie wyginaj lędźwi.", "Wyciskaj pionowo nad głowę.", "Opuszczaj do wysokości brody w 2 s."),
        act("delts" to 90, "triceps" to 70, "traps" to 50, "abs" to 40, "upperback" to 30)),
    Exercise("rope", "Skakanka", "Skakanka", listOf(listOf("Skakanka")), "ok. 120 skoków/min",
        listOf("Skacz nisko, na przodostopiu.", "Kręć nadgarstkami, łokcie blisko ciała.", "30 s praca / 30 s marsz."),
        act("calves" to 85, "quads" to 45, "delts" to 30, "forearms" to 30, "abs" to 25), timed = true, cardio = true),
    Exercise("birddog", "Bird dog", "Bez sprzętu · mata", emptyList(), "2 s wyprost · 2 s pauza",
        listOf("Dłonie pod barkami, kolana pod biodrami.", "Wyprostuj przeciwną rękę i nogę.", "Miednica nieruchoma, zatrzymaj 2 s."),
        act("lowerback" to 75, "glutes" to 70, "abs" to 55, "obliques" to 45, "delts" to 35)),
    Exercise("trxrow", "Wiosłowanie TRX / gumą", "TRX lub guma oporowa", listOf(listOf("TRX", "Gumy oporowe")), "1 s do siebie · 2 s powrót",
        listOf("Ciało sztywne jak deska.", "Ciągnij łokcie w tył, ściągaj łopatki.", "Im bardziej poziomo stoisz, tym trudniej."),
        act("upperback" to 85, "lats" to 75, "biceps" to 55, "delts" to 45, "abs" to 45)),
    Exercise("superman", "Superman", "Bez sprzętu · mata", emptyList(), "1 s w górę · 2 s pauza",
        listOf("Połóż się na brzuchu, ręce przed sobą.", "Unieś jednocześnie ręce, klatkę i nogi.", "Zatrzymaj 2 s, wzrok w podłogę."),
        act("lowerback" to 85, "upperback" to 70, "glutes" to 55, "hamstrings" to 45, "delts" to 30)),
    Exercise("cardio", "Interwały: bieżnia / rower", "Rower lub bieżnia", listOf(listOf("Rower / bieżnia")), "30 s szybko / 30 s spokojnie",
        listOf("Rozgrzewka 3 min w spokojnym tempie.", "30 s szybko / 30 s spokojnie.", "Szybko = mówisz z trudem pojedyncze słowa."),
        act("quads" to 80, "calves" to 60, "glutes" to 55, "hamstrings" to 45), timed = true, cardio = true),
    Exercise("run", "Bieg w miejscu (skip A)", "Bez sprzętu", emptyList(), "30 s praca / 30 s marsz",
        listOf("Kolana wysoko, lądowanie na przodostopiu.", "Pracuj ramionami naprzemiennie.", "30 s praca / 30 s marsz."),
        act("quads" to 75, "calves" to 70, "glutes" to 55, "abs" to 40, "hamstrings" to 40), timed = true, cardio = true),
).associateBy { it.id }

val EQUIPMENT_HOME = listOf("Hantle", "Kettlebell", "Sztanga + obciążenie", "Ławka", "Drążek", "Gumy oporowe", "TRX", "Mata", "Skakanka", "Rower / bieżnia", "Wałek")
val EQUIPMENT_OUTDOOR = listOf("Drążek", "Gumy oporowe", "TRX", "Skakanka", "Kettlebell")

enum class Sex(val label: String) { K("Kobieta"), M("Mężczyzna") }

enum class Experience(val label: String, val shortLabel: String, val factor: Double) {
    BEGINNER("Początkujący", "Początkujący", 1.0),
    INTERMEDIATE("Średni", "Średni", 0.55),
    ADVANCED("Zaawansowany", "Zaawans.", 0.25),
}

enum class ActivityLevel(val label: String, val sub: String, val factor: Double) {
    SEDENTARY("Siedzący", "Praca przy biurku, mało ruchu", 1.2),
    LIGHT("Lekko aktywny", "Spacery, 4–7 tys. kroków", 1.375),
    ACTIVE("Aktywny", "Dużo ruchu, 8–12 tys. kroków", 1.55),
    VERY_ACTIVE("Bardzo aktywny", "Praca fizyczna", 1.725),
}

enum class Location(val label: String, val sub: String, val mark: String) {
    HOME("Dom", "Dopytamy o konkretny sprzęt", "01"),
    GYM("Siłownia", "Pełny dostęp do sprzętu", "02"),
    OUTDOOR("Plener", "Park, drążki, to co zabierzesz", "03"),
}

enum class Goal(val label: String, val sub: String) {
    FAT("Redukcja tkanki tłuszczowej", "Mniej tłuszczu, zachowane mięśnie"),
    MASS("Budowa masy mięśniowej", "Więcej mięśni, nadwyżka kaloryczna"),
    STRENGTH("Siła", "Większe ciężary w podstawowych ruchach"),
    CONDITION("Kondycja / wytrzymałość", "Dłuższy wysiłek, mniej zadyszki"),
    RECOMP("Sylwetka (rekompozycja)", "Mniej tłuszczu i więcej mięśni naraz"),
    MOBILITY("Mobilność / zdrowy kręgosłup", "Zakres ruchu, stabilny core, mniej bólu"),
}

val DAYS_OF_WEEK = listOf("Pn", "Wt", "Śr", "Czw", "Pt", "Sb", "Nd")
val TRAINING_DAYS: Map<Int, List<String>> = mapOf(
    2 to listOf("Pn", "Czw"),
    3 to listOf("Pn", "Śr", "Pt"),
    4 to listOf("Pn", "Wt", "Czw", "Pt"),
    5 to listOf("Pn", "Wt", "Śr", "Pt", "Sb"),
)

/** Everything the user enters during onboarding. */
data class Profile(
    val sex: Sex = Sex.M,
    val age: Int = 32,
    val heightCm: Int = 180,
    val weightKg: Double = 84.0,
    val activity: ActivityLevel = ActivityLevel.LIGHT,
    val experience: Experience = Experience.BEGINNER,
    val daysPerWeek: Int = 3,
    val minutesPerSession: Int = 45,
    val location: Location = Location.HOME,
    val equipment: Set<String> = setOf("Hantle", "Gumy oporowe", "Mata", "Drążek"),
    val goal: Goal = Goal.FAT,
) {
    /** At the gym everything is available. */
    val effectiveEquipment: Collection<String>
        get() = if (location == Location.GYM) EQUIPMENT_HOME else equipment

    val availableExercises: List<String>
        get() = EXERCISES.keys.filter { EXERCISES.getValue(it).isAvailableWith(effectiveEquipment) }

    companion object {
        fun isValid(age: Double?, height: Double?, weight: Double?): Boolean =
            age != null && height != null && weight != null &&
                age in 14.0..90.0 && height in 120.0..230.0 && weight in 35.0..250.0
    }
}
