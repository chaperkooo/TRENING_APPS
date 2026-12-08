package pl.szkic.trening.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Katalog cwiczen i miesni, wygenerowany z danych prototypu. */
public final class Catalog {
    public static final Map<String, Exercise> EXERCISES = new LinkedHashMap<String, Exercise>();
    public static final Map<String, String[]> MUSCLES = new LinkedHashMap<String, String[]>();

    private static void ex(String id, String name, String eq, String[][] req, String tempo, boolean timed, boolean cardio, String[] cues, String[] muscles, int[] percent) {
        EXERCISES.put(id, new Exercise(id, name, eq, req, tempo, timed, cardio, cues, muscles, percent));
    }

    static {
        ex("squat_goblet", "Przysiad goblet", "Hantla lub kettlebell", new String[][]{{"Hantle", "Kettlebell"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Trzymaj ciężar przy mostku, łokcie w dół.", "Schodź między kolana, tułów wyprostowany.", "Wypychaj się z całych stóp, nie odrywaj pięt."},
                new String[]{"quads", "glutes", "abs", "hamstrings", "lowerback", "upperback"}, new int[]{90, 75, 40, 35, 35, 30});
        ex("squat_bw", "Przysiad", "Bez sprzętu", new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Stopy na szerokość bioder, palce lekko na zewnątrz.", "Biodra w tył i w dół, kolana podążają za palcami.", "Schodź do uda równoległego z podłogą, plecy proste."},
                new String[]{"quads", "glutes", "hamstrings", "abs", "calves"}, new int[]{85, 70, 30, 30, 20});
        ex("pushup", "Pompki", "Bez sprzętu", new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Dłonie pod barkami, ciało w jednej linii.", "Łokcie ok. 45° od tułowia.", "Klatka prawie dotyka podłogi, pełny wyprost na górze."},
                new String[]{"chest", "triceps", "delts", "abs"}, new int[]{85, 75, 55, 45});
        ex("bench", "Wyciskanie hantli na ławce", "Hantle + ławka", new String[][]{{"Hantle", "Sztanga + obciążenie"}, {"Ławka"}}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Łopatki ściągnięte i wbite w ławkę.", "Opuszczaj hantle do linii klatki przez 2 s.", "Wyciskaj nad barki, stopy mocno w podłodze."},
                new String[]{"chest", "triceps", "delts", "forearms"}, new int[]{90, 70, 55, 20});
        ex("row_db", "Wiosłowanie hantlami", "Hantle lub kettlebell", new String[][]{{"Hantle", "Kettlebell"}}, "1 s w górę · pauza · 2 s w dół", false, false,
                new String[]{"Plecy proste, tułów prawie równolegle do podłogi.", "Ciągnij łokcie w stronę bioder.", "Zatrzymaj na 1 s ze ściągniętymi łopatkami."},
                new String[]{"lats", "upperback", "biceps", "delts", "lowerback", "forearms"}, new int[]{85, 80, 55, 45, 40, 35});
        ex("pullup", "Podciąganie na drążku", "Drążek", new String[][]{{"Drążek"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Chwyt nachwytem, nieco szerzej niż barki.", "Najpierw ściągnij łopatki, potem ciągnij łokcie w dół.", "Broda nad drążek, opuszczanie powoli. Za trudne? Guma pod stopy."},
                new String[]{"lats", "biceps", "upperback", "forearms", "abs"}, new int[]{90, 70, 60, 55, 35});
        ex("rdl", "Martwy ciąg rumuński", "Hantle, kettlebell lub sztanga", new String[][]{{"Hantle", "Kettlebell", "Sztanga + obciążenie"}}, "3 s w dół · 1 s w górę", false, false,
                new String[]{"Kolana lekko ugięte i stałe przez cały ruch.", "Biodra w tył, ciężar blisko nóg.", "Czuj rozciąganie z tyłu ud, wróć napinając pośladki."},
                new String[]{"hamstrings", "glutes", "lowerback", "forearms", "upperback"}, new int[]{90, 80, 60, 40, 30});
        ex("swing", "Swing kettlebell", "Kettlebell", new String[][]{{"Kettlebell"}}, "dynamicznie", false, false,
                new String[]{"Ruch z bioder, nie z ramion.", "Mocny wyprost bioder wyrzuca kettlebell do wysokości barków.", "Na dole kettlebell między udami, plecy proste."},
                new String[]{"glutes", "hamstrings", "lowerback", "abs", "forearms", "delts"}, new int[]{90, 75, 55, 45, 35, 30});
        ex("split", "Przysiad bułgarski / wykrok", "Bez sprzętu (opcj. hantle)", new String[][]{}, "2 s w dół · 1 s w górę", false, false,
                new String[]{"Długi rozkrok, tylne kolano opada pionowo w dół.", "Tułów wyprostowany, ciężar na przedniej nodze.", "Przednie kolano nad stopą."},
                new String[]{"quads", "glutes", "hamstrings", "calves", "obliques"}, new int[]{85, 80, 40, 30, 30});
        ex("plank", "Deska na przedramionach", "Bez sprzętu · mata", new String[][]{}, "trzymaj", true, false,
                new String[]{"Łokcie pod barkami, ciało w linii prostej.", "Napnij brzuch i pośladki.", "Oddychaj spokojnie, nie unoś ani nie opuszczaj bioder."},
                new String[]{"abs", "obliques", "delts", "glutes", "quads"}, new int[]{85, 65, 40, 35, 25});
        ex("bridge", "Mostek biodrowy", "Bez sprzętu · mata", new String[][]{}, "1 s w górę · pauza · 2 s w dół", false, false,
                new String[]{"Stopy blisko pośladków, na szerokość bioder.", "Unieś biodra do linii kolano–bark.", "Zatrzymaj 1–2 s, napnij pośladki."},
                new String[]{"glutes", "hamstrings", "lowerback", "abs"}, new int[]{90, 55, 40, 25});
        ex("ohp", "Wyciskanie nad głowę", "Hantle, kettlebell, sztanga lub guma", new String[][]{{"Hantle", "Kettlebell", "Sztanga + obciążenie", "Gumy oporowe"}}, "1 s w górę · 2 s w dół", false, false,
                new String[]{"Napnij brzuch i pośladki, nie wyginaj lędźwi.", "Wyciskaj pionowo nad głowę.", "Opuszczaj do wysokości brody w 2 s."},
                new String[]{"delts", "triceps", "traps", "abs", "upperback"}, new int[]{90, 70, 50, 40, 30});
        ex("rope", "Skakanka", "Skakanka", new String[][]{{"Skakanka"}}, "ok. 120 skoków/min", true, true,
                new String[]{"Skacz nisko, na przodostopiu.", "Kręć nadgarstkami, łokcie blisko ciała.", "30 s praca / 30 s marsz."},
                new String[]{"calves", "quads", "delts", "forearms", "abs"}, new int[]{85, 45, 30, 30, 25});
        ex("birddog", "Bird dog", "Bez sprzętu · mata", new String[][]{}, "2 s wyprost · 2 s pauza", false, false,
                new String[]{"Dłonie pod barkami, kolana pod biodrami.", "Wyprostuj przeciwną rękę i nogę.", "Miednica nieruchoma, zatrzymaj 2 s."},
                new String[]{"lowerback", "glutes", "abs", "obliques", "delts"}, new int[]{75, 70, 55, 45, 35});
        ex("trxrow", "Wiosłowanie TRX / gumą", "TRX lub guma oporowa", new String[][]{{"TRX", "Gumy oporowe"}}, "1 s do siebie · 2 s powrót", false, false,
                new String[]{"Ciało sztywne jak deska.", "Ciągnij łokcie w tył, ściągaj łopatki.", "Im bardziej poziomo stoisz, tym trudniej."},
                new String[]{"upperback", "lats", "biceps", "delts", "abs"}, new int[]{85, 75, 55, 45, 45});
        ex("superman", "Superman", "Bez sprzętu · mata", new String[][]{}, "1 s w górę · 2 s pauza", false, false,
                new String[]{"Połóż się na brzuchu, ręce przed sobą.", "Unieś jednocześnie ręce, klatkę i nogi.", "Zatrzymaj 2 s, wzrok w podłogę."},
                new String[]{"lowerback", "upperback", "glutes", "hamstrings", "delts"}, new int[]{85, 70, 55, 45, 30});
        ex("cardio", "Interwały: bieżnia / rower", "Rower lub bieżnia", new String[][]{{"Rower / bieżnia"}}, "30 s szybko / 30 s spokojnie", true, true,
                new String[]{"Rozgrzewka 3 min w spokojnym tempie.", "30 s szybko / 30 s spokojnie.", "Szybko = mówisz z trudem pojedyncze słowa."},
                new String[]{"quads", "calves", "glutes", "hamstrings"}, new int[]{80, 60, 55, 45});
        ex("run", "Bieg w miejscu (skip A)", "Bez sprzętu", new String[][]{}, "30 s praca / 30 s marsz", true, true,
                new String[]{"Kolana wysoko, lądowanie na przodostopiu.", "Pracuj ramionami naprzemiennie.", "30 s praca / 30 s marsz."},
                new String[]{"quads", "calves", "glutes", "abs", "hamstrings"}, new int[]{75, 70, 55, 40, 40});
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
