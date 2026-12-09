package pl.szkic.trening.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** Wygenerowane przez tools/build_assets.py. Zmiany rob w tools/exercises.py. */
public final class Catalog {
    public static final Map<String, Exercise> EXERCISES = new LinkedHashMap<String, Exercise>();
    public static final Map<String, String[]> MUSCLES = new LinkedHashMap<String, String[]>();

    private static void add(Exercise e) {
        EXERCISES.put(e.id, e);
    }

    private static void load0() {
        add(new Exercise("squat_bw", "Przysiad", "nogi", "Bez sprzętu",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Stopy na szerokość bioder, palce lekko na zewnątrz.", "Biodra w tył i w dół, kolana podążają za palcami.", "Schodź do uda równoległego z podłogą, plecy proste."},
                "Pięty odrywają się od podłogi.",
                new String[]{"quads", "glutes", "hamstrings", "abs", "calves"}, new int[]{85, 70, 30, 30, 20},
                7, true, 110));
        add(new Exercise("squat_goblet", "Przysiad goblet", "nogi", "Hantla lub kettlebell",
                new String[][]{{"Hantle", "Kettlebell"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Trzymaj ciężar przy mostku, łokcie w dół.", "Schodź między kolana, tułów wyprostowany.", "Wypychaj się z całych stóp."},
                "Plecy zaokrąglają się na dole.",
                new String[]{"quads", "glutes", "abs", "hamstrings", "lowerback", "upperback"}, new int[]{90, 75, 40, 35, 35, 30},
                7, true, 110));
        add(new Exercise("split", "Przysiad w wykroku", "nogi", "Bez sprzętu (opcj. hantle)",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Długi rozkrok, tylne kolano opada pionowo.", "Tułów prosto, ciężar na przedniej nodze.", "Przednie kolano nad stopą."},
                "Zbyt krótki rozkrok.",
                new String[]{"quads", "glutes", "hamstrings", "calves", "obliques"}, new int[]{85, 80, 40, 30, 30},
                7, true, 110));
        add(new Exercise("bulgarian", "Przysiad bułgarski", "nogi", "Ławka (opcj. hantle)",
                new String[][]{{"Ławka"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Tylna stopa oparta na ławce.", "Przednia stopa daleko od ławki.", "Schodź pionowo, kolano za palcami stopy."},
                "Przednia stopa za blisko ławki.",
                new String[]{"quads", "glutes", "hamstrings", "abs"}, new int[]{90, 85, 40, 25},
                7, true, 110));
        add(new Exercise("lunge_fwd", "Wykrok w przód", "nogi", "Bez sprzętu",
                new String[][]{}, "1 s w przód · 1 s powrót", false, false,
                new String[]{"Zrób długi krok w przód.", "Opuść tylne kolano tuż nad podłogę.", "Odepchnij się piętą i wróć."},
                "Kolano ucieka do środka.",
                new String[]{"quads", "glutes", "hamstrings", "calves", "abs"}, new int[]{85, 75, 40, 30, 25},
                7, true, 110));
        add(new Exercise("lunge_rev", "Wykrok w tył", "nogi", "Bez sprzętu",
                new String[][]{}, "1 s w tył · 1 s powrót", false, false,
                new String[]{"Zrób krok w tył na palce.", "Tułów prosto, brzuch napięty.", "Wróć, pchając przednią piętą."},
                "Tułów mocno pochyla się do przodu.",
                new String[]{"glutes", "quads", "hamstrings", "calves"}, new int[]{85, 75, 45, 20},
                7, true, 110));
        add(new Exercise("side_lunge", "Wykrok w bok", "nogi", "Bez sprzętu",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Szeroki rozkrok, stopy płasko.", "Biodra w tył i nad jedną nogę.", "Druga noga zostaje prosta."},
                "Pięta uginanej nogi odrywa się.",
                new String[]{"glutes", "quads", "hamstrings", "abs"}, new int[]{80, 80, 35, 20},
                7, true, 110));
        add(new Exercise("sumo_squat", "Przysiad sumo", "nogi", "Hantla lub kettlebell (opcj.)",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Stopy szerzej niż barki, palce na zewnątrz.", "Kolana pchaj w stronę palców.", "Na górze mocno napnij pośladki."},
                "Kolana zapadają się do środka.",
                new String[]{"glutes", "quads", "hamstrings", "abs"}, new int[]{85, 75, 35, 25},
                7, true, 110));
        add(new Exercise("wall_sit", "Krzesełko przy ścianie", "nogi", "Ściana",
                new String[][]{}, "trzymaj", true, false,
                new String[]{"Plecy całe przy ścianie.", "Uda równolegle do podłogi.", "Kolana nad kostkami, oddychaj spokojnie."},
                "Opieranie rąk na udach.",
                new String[]{"quads", "glutes", "calves", "abs"}, new int[]{90, 45, 30, 20},
                7, true, 140));
        add(new Exercise("step_up", "Wejścia na ławkę", "nogi", "Ławka lub stabilny stopień",
                new String[][]{{"Ławka"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Cała stopa na ławce.", "Wejdź, pchając piętą górnej nogi.", "Schodź powoli i kontrolowanie."},
                "Odbijanie się dolną nogą.",
                new String[]{"quads", "glutes", "hamstrings", "calves"}, new int[]{85, 80, 35, 30},
                7, true, 110));
        add(new Exercise("calf_raise", "Wspięcia na palce", "nogi", "Bez sprzętu (opcj. hantle)",
                new String[][]{}, "1 s w górę · pauza · 2 s w dół", false, false,
                new String[]{"Stań prosto, stopy na szerokość bioder.", "Unieś pięty najwyżej, jak umiesz.", "Zatrzymaj sekundę i opuść powoli."},
                "Sprężynowanie i za szybkie tempo.",
                new String[]{"calves", "abs"}, new int[]{95, 15},
                7, true, 110));
        add(new Exercise("rdl", "Martwy ciąg rumuński", "nogi", "Hantle, kettlebell lub sztanga",
                new String[][]{{"Hantle", "Kettlebell", "Sztanga + obciążenie"}}, "3 s w dół · 1 s w górę", false, false,
                new String[]{"Kolana lekko ugięte i nieruchome.", "Biodra w tył, ciężar blisko nóg.", "Wróć, napinając pośladki."},
                "Zaokrąglone plecy.",
                new String[]{"hamstrings", "glutes", "lowerback", "forearms", "upperback"}, new int[]{90, 80, 60, 40, 30},
                7, true, 130));
    }

    private static void load1() {
        add(new Exercise("swing", "Swing kettlebell", "nogi", "Kettlebell",
                new String[][]{{"Kettlebell"}}, "dynamicznie", false, false,
                new String[]{"Ruch wychodzi z bioder, nie z ramion.", "Mocny wyprost bioder wyrzuca ciężar.", "Na dole plecy proste."},
                "Robienie przysiadu zamiast zgięcia bioder.",
                new String[]{"glutes", "hamstrings", "lowerback", "abs", "forearms", "delts"}, new int[]{90, 75, 55, 45, 35, 30},
                7, true, 90));
        add(new Exercise("bridge", "Mostek biodrowy", "nogi", "Bez sprzętu · mata",
                new String[][]{}, "1 s w górę · pauza · 2 s w dół", false, false,
                new String[]{"Stopy blisko pośladków, na szerokość bioder.", "Unieś biodra do linii kolano–bark.", "Napnij pośladki na 1–2 s."},
                "Wyginanie lędźwi zamiast pracy pośladków.",
                new String[]{"glutes", "hamstrings", "lowerback", "abs"}, new int[]{90, 55, 40, 25},
                7, true, 120));
        add(new Exercise("hip_thrust", "Hip thrust przy ławce", "nogi", "Ławka (opcj. ciężar)",
                new String[][]{{"Ławka"}}, "1 s w górę · pauza · 2 s w dół", false, false,
                new String[]{"Łopatki oparte o brzeg ławki.", "Unieś biodra do poziomu.", "Broda lekko przy klatce."},
                "Przeprost w lędźwiach na górze.",
                new String[]{"glutes", "hamstrings", "quads", "abs"}, new int[]{95, 55, 30, 25},
                7, true, 110));
        add(new Exercise("donkey_kick", "Wykopy nogi w klęku", "nogi", "Bez sprzętu · mata",
                new String[][]{}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Dłonie pod barkami, kolana pod biodrami.", "Unieś zgiętą nogę piętą do sufitu.", "Miednica nieruchoma."},
                "Wyginanie pleców, żeby unieść nogę wyżej.",
                new String[]{"glutes", "hamstrings", "lowerback", "abs"}, new int[]{90, 40, 30, 25},
                7, true, 110));
        add(new Exercise("pushup", "Pompki", "klatka", "Bez sprzętu",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Dłonie pod barkami, ciało w jednej linii.", "Łokcie ok. 45° od tułowia.", "Klatka prawie dotyka podłogi."},
                "Opadające biodra.",
                new String[]{"chest", "triceps", "delts", "abs"}, new int[]{85, 75, 55, 45},
                7, true, 110));
        add(new Exercise("knee_pushup", "Pompki na kolanach", "klatka", "Bez sprzętu · mata",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Oprzyj kolana, ciało proste od kolan do głowy.", "Łokcie ok. 45° od tułowia.", "Zejdź klatką nisko."},
                "Zostawianie bioder z tyłu.",
                new String[]{"chest", "triceps", "delts", "abs"}, new int[]{75, 65, 45, 35},
                7, true, 110));
        add(new Exercise("incline_pushup", "Pompki z rękami na ławce", "klatka", "Ławka lub stabilny blat",
                new String[][]{{"Ławka"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Dłonie na brzegu ławki.", "Ciało proste od pięt do głowy.", "Opuszczaj klatkę do ławki."},
                "Ławka, która może się przesunąć.",
                new String[]{"chest", "triceps", "delts", "abs"}, new int[]{75, 60, 40, 35},
                7, true, 110));
        add(new Exercise("bench", "Wyciskanie hantli na ławce", "klatka", "Hantle + ławka",
                new String[][]{{"Hantle", "Sztanga + obciążenie"}, {"Ławka"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Łopatki ściągnięte i wbite w ławkę.", "Opuszczaj do linii klatki.", "Stopy mocno na podłodze."},
                "Odrywanie bioder od ławki.",
                new String[]{"chest", "triceps", "delts", "forearms"}, new int[]{90, 70, 55, 20},
                7, true, 110));
        add(new Exercise("floor_press", "Wyciskanie hantli z podłogi", "klatka", "Hantle · mata",
                new String[][]{{"Hantle"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Leżysz na plecach, kolana ugięte.", "Opuszczaj, aż ramiona dotkną maty.", "Wyciskaj nad barki."},
                "Uderzanie łokciami o podłogę.",
                new String[]{"chest", "triceps", "delts", "forearms"}, new int[]{85, 75, 45, 20},
                7, true, 110));
        add(new Exercise("ohp", "Wyciskanie nad głowę", "ramiona", "Hantle, kettlebell, sztanga lub guma",
                new String[][]{{"Hantle", "Kettlebell", "Sztanga + obciążenie", "Gumy oporowe"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Napnij brzuch i pośladki.", "Wyciskaj pionowo nad głowę.", "Opuszczaj do wysokości brody."},
                "Wyginanie lędźwi.",
                new String[]{"delts", "triceps", "traps", "abs", "upperback"}, new int[]{90, 70, 50, 40, 30},
                7, true, 110));
        add(new Exercise("lateral_raise", "Unoszenie ramion bokiem", "ramiona", "Hantle lub guma",
                new String[][]{{"Hantle", "Gumy oporowe"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Łokcie lekko ugięte.", "Unoś ramiona do wysokości barków.", "Opuszczaj wolniej niż unosisz."},
                "Za duży ciężar i bujanie tułowiem.",
                new String[]{"delts", "traps", "forearms"}, new int[]{90, 40, 25},
                7, true, 110));
        add(new Exercise("front_raise", "Unoszenie ramion w przód", "ramiona", "Hantle lub guma",
                new String[][]{{"Hantle", "Gumy oporowe"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Stań prosto, brzuch napięty.", "Unoś ręce przed siebie do barków.", "Nie odchylaj się w tył."},
                "Zarzucanie ciężaru biodrami.",
                new String[]{"delts", "chest", "traps", "abs"}, new int[]{85, 35, 30, 20},
                7, true, 110));
    }

    private static void load2() {
        add(new Exercise("curl", "Uginanie ramion (biceps)", "ramiona", "Hantle, sztanga lub guma",
                new String[][]{{"Hantle", "Sztanga + obciążenie", "Gumy oporowe"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Łokcie przyklejone do boków.", "Ugnij ręce do końca.", "Opuszczaj do pełnego wyprostu."},
                "Bujanie plecami.",
                new String[]{"biceps", "forearms", "delts"}, new int[]{95, 55, 15},
                7, true, 110));
        add(new Exercise("triceps_ext", "Prostowanie ramion nad głową", "ramiona", "Hantla lub kettlebell",
                new String[][]{{"Hantle", "Kettlebell"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Łokcie skierowane w górę, blisko głowy.", "Opuść ciężar za głowę.", "Wyprostuj ręce do góry."},
                "Rozchodzące się na boki łokcie.",
                new String[]{"triceps", "delts", "abs"}, new int[]{95, 25, 20},
                7, true, 110));
        add(new Exercise("close_pushup", "Pompki wąskie", "ramiona", "Bez sprzętu",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Dłonie pod klatką, blisko siebie.", "Łokcie prowadź blisko tułowia, w tył.", "Ciało w jednej linii od głowy do pięt."},
                "Łokcie uciekające na boki.",
                new String[]{"triceps", "chest", "delts", "abs"}, new int[]{90, 60, 45, 40},
                7, true, 110));
        add(new Exercise("pike_pushup", "Pompki w pozycji V", "ramiona", "Bez sprzętu · mata",
                new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Biodra wysoko, ciało w kształcie V.", "Opuszczaj czubek głowy przed dłonie.", "Wypchnij się do góry."},
                "Opuszczanie bioder do zwykłej pompki.",
                new String[]{"delts", "triceps", "chest", "abs", "traps"}, new int[]{85, 70, 35, 35, 35},
                7, true, 110));
        add(new Exercise("shrug", "Szrugsy (kaptury)", "ramiona", "Hantle lub kettlebell",
                new String[][]{{"Hantle", "Kettlebell"}}, "1 s w górę · pauza", false, false,
                new String[]{"Ręce proste wzdłuż ciała.", "Unieś barki prosto w stronę uszu.", "Zatrzymaj i opuść powoli."},
                "Krążenie barkami.",
                new String[]{"traps", "forearms", "upperback"}, new int[]{95, 45, 35},
                7, true, 110));
        add(new Exercise("pullup", "Podciąganie na drążku", "plecy", "Drążek",
                new String[][]{{"Drążek"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Chwyt nieco szerszy niż barki.", "Najpierw ściągnij łopatki.", "Broda nad drążek, w dół powoli."},
                "Bujanie całym ciałem.",
                new String[]{"lats", "biceps", "upperback", "forearms", "abs"}, new int[]{90, 70, 60, 55, 35},
                7, true, 130));
        add(new Exercise("row_db", "Wiosłowanie hantlami", "plecy", "Hantle lub kettlebell",
                new String[][]{{"Hantle", "Kettlebell"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Plecy proste, tułów mocno pochylony.", "Ciągnij łokcie w stronę bioder.", "Ściągnij łopatki na sekundę."},
                "Szarpanie i unoszenie tułowia.",
                new String[]{"lats", "upperback", "biceps", "delts", "lowerback", "forearms"}, new int[]{85, 80, 55, 45, 40, 35},
                7, true, 110));
        add(new Exercise("trxrow", "Wiosłowanie na TRX", "plecy", "TRX",
                new String[][]{{"TRX"}}, "1 s do siebie · 2 s powrót", false, false,
                new String[]{"Ciało sztywne jak deska.", "Ciągnij łokcie w tył.", "Im bardziej poziomo, tym trudniej."},
                "Opadające biodra.",
                new String[]{"upperback", "lats", "biceps", "delts", "abs"}, new int[]{85, 75, 55, 45, 45},
                7, true, 110));
        add(new Exercise("band_row", "Wiosłowanie gumą siedząc", "plecy", "Guma oporowa · mata",
                new String[][]{{"Gumy oporowe"}}, "1 s do siebie · 2 s powrót", false, false,
                new String[]{"Usiądź prosto, guma o stopy.", "Ciągnij łokcie blisko tułowia.", "Ściągnij łopatki."},
                "Odchylanie się mocno w tył.",
                new String[]{"upperback", "lats", "biceps", "delts"}, new int[]{80, 75, 50, 30},
                7, true, 110));
        add(new Exercise("band_apart", "Rozciąganie gumy przed sobą", "plecy", "Guma oporowa",
                new String[][]{{"Gumy oporowe"}}, "1 s na boki · 2 s powrót", false, false,
                new String[]{"Ręce proste na wysokości barków.", "Rozciągnij gumę na boki.", "Ściągnij łopatki, barki nisko."},
                "Unoszenie barków do uszu.",
                new String[]{"upperback", "delts", "traps"}, new int[]{85, 70, 40},
                7, true, 110));
        add(new Exercise("superman", "Superman", "plecy", "Bez sprzętu · mata",
                new String[][]{}, "1 s w górę · 2 s pauza", false, false,
                new String[]{"Leżysz na brzuchu, ręce przed sobą.", "Unieś ręce, klatkę i nogi.", "Wzrok w podłogę."},
                "Zadzieranie głowy.",
                new String[]{"lowerback", "upperback", "glutes", "hamstrings", "delts"}, new int[]{85, 70, 55, 45, 30},
                7, true, 130));
        add(new Exercise("plank", "Deska na przedramionach", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj", true, false,
                new String[]{"Łokcie pod barkami.", "Ciało w jednej linii od głowy do pięt.", "Napnij brzuch i pośladki, oddychaj."},
                "Biodra za wysoko lub opadają.",
                new String[]{"abs", "obliques", "delts", "glutes", "quads"}, new int[]{85, 65, 40, 35, 25},
                4, true, 300));
    }

    private static void load3() {
        add(new Exercise("side_plank", "Deska bokiem", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj · obie strony", true, false,
                new String[]{"Łokieć pod barkiem.", "Unieś biodra do linii prostej.", "Nie obracaj tułowia."},
                "Zapadające się biodra.",
                new String[]{"obliques", "abs", "delts", "glutes"}, new int[]{90, 55, 45, 40},
                5, true, 220));
        add(new Exercise("birddog", "Bird dog", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "2 s wyprost · 2 s pauza", false, false,
                new String[]{"Dłonie pod barkami, kolana pod biodrami.", "Wyprostuj przeciwną rękę i nogę.", "Miednica nieruchoma."},
                "Przekręcanie bioder.",
                new String[]{"lowerback", "glutes", "abs", "obliques", "delts"}, new int[]{75, 70, 55, 45, 35},
                7, true, 140));
        add(new Exercise("crunch", "Spięcia brzucha", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Lędźwie przy macie.", "Unieś łopatki, żebra do bioder.", "Dłonie lekko przy głowie."},
                "Ciągnięcie głowy rękami.",
                new String[]{"abs", "obliques"}, new int[]{90, 40},
                7, true, 110));
        add(new Exercise("bicycle", "Rowerek na brzuch", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "płynnie, naprzemiennie", false, false,
                new String[]{"Łopatki lekko nad matą.", "Przyciągaj kolano do przeciwnego łokcia.", "Druga noga prosta nisko."},
                "Pośpiech i szarpanie szyi.",
                new String[]{"abs", "obliques", "quads"}, new int[]{85, 85, 30},
                8, false, 130));
        add(new Exercise("leg_raise", "Unoszenie nóg leżąc", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "2 s w górę · 3 s w dół", false, false,
                new String[]{"Lędźwie dociśnięte do maty.", "Unoś proste nogi do pionu.", "Opuszczaj powoli, nie dotykaj podłogi."},
                "Odrywanie lędźwi od maty.",
                new String[]{"abs", "obliques", "quads"}, new int[]{90, 40, 35},
                7, true, 130));
        add(new Exercise("dead_bug", "Martwy robak", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "wolno, z wydechem", false, false,
                new String[]{"Lędźwie przy macie przez cały czas.", "Opuść przeciwną rękę i nogę.", "Wróć i zmień stronę."},
                "Wyginanie pleców.",
                new String[]{"abs", "obliques", "quads"}, new int[]{85, 60, 25},
                12, false, 170));
        add(new Exercise("hollow", "Pozycja łódki (hollow)", "brzuch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj", true, false,
                new String[]{"Lędźwie w macie.", "Unieś barki i proste nogi.", "Za trudno? Ugnij kolana."},
                "Wstrzymywanie oddechu.",
                new String[]{"abs", "obliques", "quads"}, new int[]{90, 50, 35},
                4, true, 280));
        add(new Exercise("mountain_climber", "Wspinaczka (mountain climber)", "cardio", "Bez sprzętu · mata",
                new String[][]{}, "szybko, naprzemiennie", true, true,
                new String[]{"Pozycja pompki, dłonie pod barkami.", "Przyciągaj kolana na zmianę.", "Biodra nisko i stabilnie."},
                "Biodra podskakują wysoko.",
                new String[]{"abs", "quads", "delts", "glutes", "obliques"}, new int[]{75, 65, 45, 35, 40},
                4, false, 140));
        add(new Exercise("cardio", "Interwały: rower", "cardio", "Rower lub bieżnia",
                new String[][]{{"Rower / bieżnia"}}, "30 s szybko / 30 s spokojnie", true, true,
                new String[]{"3 minuty spokojnej rozgrzewki.", "30 s szybko, 30 s spokojnie.", "Szybko = trudno Ci mówić."},
                "Siodełko ustawione za nisko.",
                new String[]{"quads", "calves", "glutes", "hamstrings"}, new int[]{80, 60, 55, 45},
                8, false, 90));
        add(new Exercise("rope", "Skakanka", "cardio", "Skakanka",
                new String[][]{{"Skakanka"}}, "ok. 120 skoków na minutę", true, true,
                new String[]{"Skacz nisko, na przodostopiu.", "Kręć nadgarstkami.", "Łokcie blisko ciała."},
                "Za wysokie skoki.",
                new String[]{"calves", "quads", "delts", "forearms", "abs"}, new int[]{85, 45, 30, 30, 25},
                8, false, 70));
        add(new Exercise("run", "Bieg w miejscu (skip A)", "cardio", "Bez sprzętu",
                new String[][]{}, "30 s praca / 30 s marsz", true, true,
                new String[]{"Kolana wysoko, na wysokość bioder.", "Ląduj na przodostopiu.", "Pracuj ramionami naprzemiennie."},
                "Odchylanie tułowia w tył.",
                new String[]{"quads", "calves", "glutes", "abs", "hamstrings"}, new int[]{75, 70, 55, 40, 40},
                8, false, 80));
        add(new Exercise("butt_kicks", "Bieg z piętami do pośladków", "cardio", "Bez sprzętu",
                new String[][]{}, "30 s praca / 30 s marsz", true, true,
                new String[]{"Pięty kieruj do pośladków.", "Kolana skierowane w dół.", "Lekko i rytmicznie."},
                "Mocne pochylanie się w przód.",
                new String[]{"hamstrings", "calves", "quads", "abs"}, new int[]{80, 60, 35, 25},
                8, false, 80));
    }

    private static void load4() {
        add(new Exercise("jumping_jack", "Pajacyki", "cardio", "Bez sprzętu",
                new String[][]{}, "równy rytm", true, true,
                new String[]{"Skok w rozkrok, ręce nad głowę.", "Skok z powrotem.", "Ląduj miękko."},
                "Lądowanie na sztywnych nogach.",
                new String[]{"calves", "delts", "quads", "glutes", "abs"}, new int[]{60, 55, 50, 40, 25},
                6, true, 70));
        add(new Exercise("burpee", "Burpee", "cardio", "Bez sprzętu · mata",
                new String[][]{}, "płynnie, bez pośpiechu", true, true,
                new String[]{"Przysiad i dłonie na podłogę.", "Nogi w tył do deski i z powrotem.", "Wstań i podskocz."},
                "Opadające biodra w desce.",
                new String[]{"quads", "chest", "glutes", "abs", "delts", "calves"}, new int[]{80, 50, 60, 60, 45, 45},
                15, false, 120));
        add(new Exercise("jump_squat", "Przysiad z wyskokiem", "cardio", "Bez sprzętu",
                new String[][]{}, "dynamicznie", true, true,
                new String[]{"Zejdź do przysiadu.", "Wyskocz mocno w górę.", "Ląduj miękko na całych stopach."},
                "Twarde lądowanie.",
                new String[]{"quads", "glutes", "calves", "hamstrings", "abs"}, new int[]{85, 80, 65, 35, 30},
                9, false, 100));
        add(new Exercise("cat_cow", "Koci grzbiet", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "wolno, z oddechem", true, false,
                new String[]{"Wydech: zaokrąglij plecy, broda do klatki.", "Wdech: opuść brzuch, unieś wzrok.", "Ruszaj każdym kręgiem."},
                "Szybkie, szarpane ruchy.",
                new String[]{"lowerback", "upperback", "abs"}, new int[]{70, 60, 45},
                7, true, 220));
        add(new Exercise("child_pose", "Pozycja dziecka", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj, oddychaj", true, false,
                new String[]{"Usiądź na piętach.", "Połóż tułów na udach.", "Wyciągnij ręce daleko w przód."},
                "Napinanie barków.",
                new String[]{"lowerback", "lats", "glutes"}, new int[]{60, 55, 35},
                7, true, 250));
        add(new Exercise("cobra", "Pozycja kobry", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj, oddychaj", true, false,
                new String[]{"Leżysz na brzuchu, dłonie przy barkach.", "Unieś klatkę, biodra zostają.", "Barki z dala od uszu."},
                "Wciskanie się w ból pleców.",
                new String[]{"abs", "lowerback", "chest"}, new int[]{55, 45, 30},
                7, true, 220));
        add(new Exercise("down_dog", "Pies z głową w dół", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj, oddychaj", true, false,
                new String[]{"Z deski unieś biodra wysoko.", "Wypychaj podłogę dłońmi.", "Kolana mogą być lekko ugięte."},
                "Zaokrąglone plecy.",
                new String[]{"hamstrings", "calves", "delts", "lats"}, new int[]{65, 60, 45, 35},
                7, true, 170));
        add(new Exercise("hip_stretch", "Rozciąganie zginaczy bioder", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj · obie strony", true, false,
                new String[]{"Klęk na jednym kolanie.", "Napnij pośladek tylnej nogi.", "Przesuń biodra w przód."},
                "Wyginanie lędźwi.",
                new String[]{"quads", "glutes", "abs"}, new int[]{60, 30, 20},
                7, true, 220));
        add(new Exercise("ham_stretch", "Skłon w siadzie prostym", "stretch", "Bez sprzętu · mata",
                new String[][]{}, "trzymaj, oddychaj", true, false,
                new String[]{"Usiądź z prostymi nogami.", "Pochyl się z bioder.", "Sięgaj w stronę stóp bez bólu."},
                "Garbienie się i szarpanie.",
                new String[]{"hamstrings", "lowerback", "calves"}, new int[]{85, 50, 35},
                7, true, 220));
    }

    static {
        load0();
        load1();
        load2();
        load3();
        load4();
        // krotka nazwa, pelna nazwa, lacina
        MUSCLES.put("quads", new String[]{"czworogłowe ud", "Czworogłowy uda", "m. quadriceps femoris"});
        MUSCLES.put("glutes", new String[]{"pośladkowe", "Pośladkowy wielki", "m. gluteus maximus"});
        MUSCLES.put("hamstrings", new String[]{"dwugłowe ud", "Kulszowo-goleniowe", "m. biceps femoris, m. semitendinosus, m. semimembranosus"});
        MUSCLES.put("chest", new String[]{"klatka piersiowa", "Piersiowy większy", "m. pectoralis major"});
        MUSCLES.put("delts", new String[]{"barki", "Naramienny", "m. deltoideus"});
        MUSCLES.put("triceps", new String[]{"triceps", "Trójgłowy ramienia", "m. triceps brachii"});
        MUSCLES.put("biceps", new String[]{"biceps", "Dwugłowy ramienia", "m. biceps brachii"});
        MUSCLES.put("lats", new String[]{"najszersze grzbietu", "Najszerszy grzbietu", "m. latissimus dorsi"});
        MUSCLES.put("upperback", new String[]{"górna część pleców", "Równoległoboczne i czworoboczny (środek)", "mm. rhomboidei, m. trapezius pars transversa"});
        MUSCLES.put("traps", new String[]{"kaptury", "Czworoboczny (część górna)", "m. trapezius pars descendens"});
        MUSCLES.put("lowerback", new String[]{"prostowniki grzbietu", "Prostownik grzbietu", "m. erector spinae"});
        MUSCLES.put("abs", new String[]{"proste brzucha", "Prosty brzucha", "m. rectus abdominis"});
        MUSCLES.put("obliques", new String[]{"skośne brzucha", "Skośne brzucha", "m. obliquus externus et internus abdominis"});
        MUSCLES.put("calves", new String[]{"łydki", "Trójgłowy łydki", "m. gastrocnemius, m. soleus"});
        MUSCLES.put("forearms", new String[]{"przedramiona", "Zginacze przedramienia", "m. flexor digitorum, m. brachioradialis"});
    }

    private Catalog() {
    }
}
