package pl.szkic.trening.ui;

import com.codename1.ui.Component;
import com.codename1.ui.Container;
import com.codename1.ui.Dialog;
import com.codename1.ui.Form;
import com.codename1.ui.Label;
import com.codename1.ui.Tabs;
import com.codename1.ui.TextField;
import com.codename1.ui.layouts.BorderLayout;
import com.codename1.ui.layouts.BoxLayout;
import com.codename1.ui.layouts.GridLayout;
import java.util.ArrayList;
import java.util.List;
import pl.szkic.trening.core.Challenge;
import pl.szkic.trening.core.Forecast;
import pl.szkic.trening.core.Planner;
import pl.szkic.trening.core.Profile;
import pl.szkic.trening.core.Programs;
import pl.szkic.trening.core.Scores;
import pl.szkic.trening.core.WeightLog;
import com.codename1.io.Preferences;

/** Powitanie, ankieta, podsumowanie i glowne zakladki. */
public class Screens {
    private static final int STEPS = 9;
    static final int TODAY = 0, PLAN = 1, PROGRAMS = 2, LIBRARY = 3, PROGRESS = 4;

    final Profile profile = new Profile();
    final List<String> history = new ArrayList<String>();
    /** Ostatnio wykonana dawka dla kazdego cwiczenia (do porownania "dzis / ostatnio"). */
    final java.util.Map<String, String> lastReps = new java.util.HashMap<String, String>();
    final WeightLog weights = new WeightLog();
    int planDone = 0, totalMinutes = 0, totalSets = 0;
    private int water = 0;

    private final ExerciseScreens exercises = new ExerciseScreens(this);
    private final WorkoutScreens workouts = new WorkoutScreens(this, exercises);

    public void welcome() {
        Form f = Ui.form("SZKIC");
        Container page = Ui.column();
        page.add(Ui.picture("w_seven", 0.94f));
        com.codename1.components.SpanLabel hero = new com.codename1.components.SpanLabel("Twoje ciało, Twój plan");
        hero.setTextUIID("Hero");
        page.add(hero);
        page.add(Ui.text("Odpowiedz na 9 krótkich pytań. Ułożymy treningi pod Twój cel, czas i sprzęt."));
        page.add(GridLayout.encloseIn(3, Ui.stat("ĆWICZENIA", "57", "z mapą mięśni", false),
                Ui.stat("TRENINGI", "8", "gotowych", true), Ui.stat("ANKIETA", "2", "minuty", false)));
        page.add(Ui.text("✓ Plan tygodnia dopasowany do Ciebie\n✓ Trening z zegarem i przerwami\n✓ Postępy zapisane w telefonie"));
        f.add(BorderLayout.CENTER, page);
        f.add(BorderLayout.SOUTH, Ui.button("Zaczynamy", "Primary", e -> step(0)));
        f.show();
    }

    /** Ankieta: jedno pytanie na ekran. */
    void step(final int index) {
        final Form f = Ui.form((index + 1) + " / " + STEPS);
        final Container page = Ui.column();
        final TextField[] body = new TextField[3];
        switch (index) {
            case 0:
                page.add(Ui.title("Jaki jest Twój cel?"));
                for (int i = 0; i < Profile.GOALS.length; i++) {
                    final int v = i;
                    page.add(Ui.option(Profile.GOALS[i], "", profile.goal == i, e -> {
                        profile.goal = v;
                        step(index);
                    }));
                }
                break;
            case 1:
                page.add(Ui.title("Kim jesteś?"));
                Container people = new Container(new GridLayout(1, 2));
                people.add(BoxLayout.encloseY(Ui.picture("body_f_goal", 0.44f),
                        Ui.button("Kobieta", profile.male ? "Chip" : "ChipOn", e -> {
                            profile.male = false;
                            step(index);
                        })));
                people.add(BoxLayout.encloseY(Ui.picture("body_m_goal", 0.44f),
                        Ui.button("Mężczyzna", profile.male ? "ChipOn" : "Chip", e -> {
                            profile.male = true;
                            step(index);
                        })));
                page.add(people);
                break;
            case 2:
                page.add(Ui.title("Nad czym pracujemy?"));
                page.add(Ui.text("Wybrane partie dostaną jedną serię więcej."));
                for (int i = 0; i < Profile.AREAS.length; i++) {
                    final Integer v = i;
                    page.add(Ui.option(Profile.AREAS[i], "", profile.areas.contains(v), e -> {
                        if (!profile.areas.remove(v)) {
                            profile.areas.add(v);
                        }
                        step(index);
                    }));
                }
                break;
            case 3:
                page.add(Ui.title("Twoje wymiary"));
                String[] labels = {"Wiek (lata)", "Wzrost (cm)", "Waga (kg)"};
                String[] values = {"" + profile.age, "" + profile.heightCm, Forecast.one(profile.weightKg)};
                for (int i = 0; i < 3; i++) {
                    body[i] = new TextField(values[i], labels[i], 6, i == 2 ? TextField.DECIMAL : TextField.NUMERIC);
                    page.add(new Label(labels[i], "Body")).add(body[i]);
                }
                break;
            case 4:
                page.add(Ui.title("Twój zwykły dzień"));
                for (int i = 0; i < Profile.ACTIVITY.length; i++) {
                    final int v = i;
                    page.add(Ui.option(Profile.ACTIVITY[i], "", profile.activity == i, e -> {
                        profile.activity = v;
                        step(index);
                    }));
                }
                break;
            case 5:
                page.add(Ui.title("Doświadczenie"));
                for (int i = 0; i < Profile.EXPERIENCE.length; i++) {
                    final int v = i;
                    page.add(Ui.option(Profile.EXPERIENCE[i], "", profile.experience == i, e -> {
                        profile.experience = v;
                        step(index);
                    }));
                }
                break;
            case 6:
                page.add(Ui.title("Ile masz czasu?"));
                page.add(new Label("Treningi w tygodniu", "Body"));
                Container days = new Container(new GridLayout(1, 4));
                for (int d = 2; d <= 5; d++) {
                    final int v = d;
                    days.add(Ui.button("" + d, profile.daysPerWeek == d ? "ChipOn" : "Chip", e -> {
                        profile.daysPerWeek = v;
                        step(index);
                    }));
                }
                page.add(days);
                page.add(new Label("Minuty na trening", "Body"));
                Container minutes = new Container(new GridLayout(1, 3));
                for (int m = 30; m <= 60; m += 15) {
                    final int v = m;
                    minutes.add(Ui.button("" + m, profile.minutes == m ? "ChipOn" : "Chip", e -> {
                        profile.minutes = v;
                        step(index);
                    }));
                }
                page.add(minutes);
                break;
            case 7:
                page.add(Ui.title("Gdzie ćwiczysz?"));
                for (int i = 0; i < Profile.PLACES.length; i++) {
                    final int v = i;
                    page.add(Ui.option(Profile.PLACES[i], "", profile.place == i, e -> {
                        profile.place = v;
                        step(index);
                    }));
                }
                break;
            default:
                page.add(Ui.title("Jaki masz sprzęt?"));
                String[] list = profile.place == Profile.OUTDOOR ? Profile.EQUIPMENT_OUTDOOR : Profile.EQUIPMENT_HOME;
                for (final String item : list) {
                    page.add(Ui.option(item, "", profile.equipment.contains(item), e -> {
                        if (!profile.equipment.remove(item)) {
                            profile.equipment.add(item);
                        }
                        step(index);
                    }));
                }
                break;
        }
        f.add(BorderLayout.CENTER, page);
        final boolean last = index == STEPS - 1 || (index == 7 && profile.place == Profile.GYM);
        f.add(BorderLayout.SOUTH, Ui.button(last ? "Ułóż mój plan" : "Dalej", "Primary", e -> {
            if (index == 3 && !readBody(body)) {
                Dialog.show("Sprawdź dane", "Wiek 14–90, wzrost 120–230 cm, waga 35–250 kg.", "OK", null);
                return;
            }
            if (last) {
                summary();
            } else {
                step(index + 1);
            }
        }));
        f.getToolbar().setBackCommand("Wstecz", e -> {
            if (index == 0) {
                welcome();
            } else {
                step(index - 1);
            }
        });
        f.show();
    }

    private boolean readBody(TextField[] fields) {
        try {
            int age = Integer.parseInt(fields[0].getText().trim());
            int height = Integer.parseInt(fields[1].getText().trim());
            double weight = Double.parseDouble(fields[2].getText().trim().replace(',', '.'));
            if (!Profile.validBody(age, height, weight)) {
                return false;
            }
            profile.age = age;
            profile.heightCm = height;
            profile.weightKg = weight;
            if (profile.goal == Profile.FAT && profile.bmi() < 18.5) {
                profile.goal = Profile.RECOMP;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    void summary() {
        Form f = Ui.form("Plan gotowy");
        Container page = Ui.column();
        Forecast fc = Forecast.twelveWeeks(profile);
        String model = profile.male ? "body_m_" : "body_f_";
        Container now = BoxLayout.encloseY(new Label("TERAZ", "StatLabel"), Ui.picture(model + "now", 0.36f),
                new Label("Tkanka tłuszczowa", "StatNote"), new Label(Scores.range(Scores.bodyFat(profile)), "RepValue"),
                new Label("Masa mięśniowa", "StatNote"), Ui.level(Scores.muscleLevel(profile, false)));
        Container goal = BoxLayout.encloseY(new Label("CEL", "StatLabel"), Ui.picture(model + "goal", 0.36f),
                new Label("Tkanka tłuszczowa", "StatNote"), new Label(Scores.range(Scores.goalBodyFat(profile)), "RepValue"),
                new Label("Masa mięśniowa", "StatNote"), Ui.level(Scores.muscleLevel(profile, true)));
        now.setUIID("StatCard");
        goal.setUIID("StatCard");
        page.add(GridLayout.encloseIn(2, now, goal));
        page.add(Ui.title("Twój plan jest gotowy!"));
        page.add(GridLayout.encloseIn(2, Ui.stat("POZIOM", Profile.EXPERIENCE[profile.experience], null, false),
                Ui.stat("CEL", Profile.GOALS[profile.goal].split(" ")[0], null, true)));
        page.add(Ui.text(Profile.GOALS[profile.goal]));
        page.add(Ui.text("Prognoza na 12 tygodni — " + fc.metric));
        page.add(new Label(fc.range, "BigNumber"));
        page.add(Ui.text(profile.daysPerWeek + " treningi × " + profile.minutes + " min · " + Profile.PLACES[profile.place]));
        page.add(Ui.text("Kalorie: " + profile.targetKcal() + " dziennie · białko: " + profile.proteinGrams() + " g"));
        page.add(Ui.text("Tkanka tłuszczowa i prognoza to szacunki z ankiety, nie pomiar ani obietnica. Przy problemach zdrowotnych skonsultuj plan z lekarzem."));
        f.add(BorderLayout.CENTER, page);
        f.add(BorderLayout.SOUTH, Ui.button("Przejdź do planu", "Primary", e -> {
            weights.add(WeightLog.today(), profile.weightKg);
            save();
            main(TODAY);
        }));
        f.show();
    }

    /** Glowny ekran z zakladkami. */
    public void main(int selected) {
        Form f = Ui.form("Szkic");
        Tabs tabs = new Tabs(Component.BOTTOM);
        tabs.setTabUIID("SzkicTab");
        tabs.addTab("Dziś", todayTab());
        tabs.addTab("Plan", planTab());
        tabs.addTab("Treningi", programsTab());
        tabs.addTab("Ćwiczenia", exercises.libraryTab());
        tabs.addTab("Postępy", progressTab());
        tabs.setSelectedIndex(selected);
        f.add(BorderLayout.CENTER, tabs);
        f.show();
    }

    private Planner.Day nextDay() {
        List<Planner.Day> plan = Planner.build(profile);
        return plan.get(planDone % plan.size());
    }

    private Container todayTab() {
        Container page = Ui.column();
        final Planner.Day today = nextDay();
        page.add(Ui.heading("Cześć!"));
        page.add(GridLayout.encloseIn(2,
                Ui.stat("WYNIK SIŁY", "" + Scores.strength(profile, history.size()), "na 99 punktów", false),
                Ui.stat("WIEK MIĘŚNI", "" + Scores.muscleAge(profile, history.size()), "Twój wiek: " + profile.age, true)));
        page.add(new Label("Szacunek z ankiety i treningów, nie badanie.", "StatNote"));
        String first = today.items.isEmpty() ? "plank" : today.items.get(0).exercise.id;
        com.codename1.ui.Button card = Ui.button("DZISIAJ · " + today.focus, "Card", e -> workouts.day(today, TODAY, true));
        card.setIcon(Ui.image("a_" + first + "_0", 0.9f));
        card.setTextPosition(Component.BOTTOM);
        page.add(card);
        page.add(new Label(today.items.size() + " ćwiczeń · " + Profile.PLACES[profile.place], "CardInfo"));
        page.add(Ui.button("▶ Start · ok. " + profile.minutes + " min", "Primary",
                e -> workouts.day(today, TODAY, true)));
        page.add(Ui.heading("Szybki trening"));
        page.add(programCard(Programs.ALL[0], TODAY));
        final Label cups = new Label(water + " z 8 szklanek wody", "Body");
        page.add(cups);
        page.add(Ui.button("+ Szklanka", "Secondary", e -> {
            water = Math.min(8, water + 1);
            cups.setText(water + " z 8 szklanek wody");
            cups.getParent().revalidate();
        }));
        page.add(Ui.button("Zmień odpowiedzi w ankiecie", "Secondary", e -> restartSurvey()));
        return page;
    }

    private Container planTab() {
        Container page = Ui.column();
        page.add(Ui.heading("Twój tydzień"));
        for (final Planner.Day d : Planner.build(profile)) {
            String first = d.items.isEmpty() ? "plank" : d.items.get(0).exercise.id;
            page.add(Ui.row(first, d.dayOfWeek + " · " + d.focus, d.items.size() + " ćwiczeń",
                    e -> workouts.day(d, PLAN, true)));
        }
        return page;
    }

    private Container programsTab() {
        Container page = Ui.column();
        page.add(Ui.heading("Gotowe treningi"));
        for (Programs.Program p : Programs.ALL) {
            page.add(programCard(p, PROGRAMS));
        }
        return page;
    }

    private Component programCard(final Programs.Program p, final int tab) {
        com.codename1.ui.Button cover = Ui.button(p.title, "Card", e -> workouts.program(p, tab));
        cover.setIcon(Ui.image("w_" + p.id, 0.9f));
        cover.setTextPosition(Component.BOTTOM);
        String need = p.availableWith(profile.effectiveEquipment()) ? "" : " · potrzebne hantle";
        return BoxLayout.encloseY(cover, new Label(p.minutes() + " min · " + p.level + need, "CardInfo"));
    }

    private Container progressTab() {
        Container page = Ui.column();
        page.add(Ui.heading("Postępy"));
        page.add(GridLayout.encloseIn(2,
                Ui.stat("TRENINGI", "" + history.size(), "zrobione", false),
                Ui.stat("MINUTY", "" + totalMinutes, "łącznie", true)));
        page.add(GridLayout.encloseIn(2,
                Ui.stat("SERIE", "" + totalSets, "łącznie", false),
                Ui.stat("WYNIK SIŁY", "" + Scores.strength(profile, history.size()), "na 99 punktów", true)));

        page.add(Ui.heading("Waga"));
        page.add(new WeightChart(weights));
        WeightLog.Entry last = weights.last();
        if (last != null) {
            String change = weights.change();
            page.add(new Label("Ostatnio: " + Forecast.one(last.kg) + " kg" + (change.length() > 0 ? " · zmiana " + change : ""),
                    "Body"));
        }
        page.add(Ui.button("+ Zapisz dzisiejszą wagę", "Secondary", e -> askWeight()));

        page.add(Ui.heading("Wyzwanie 28 dni"));
        int total = Challenge.total(profile);
        page.add(new Label(Math.min(planDone, total) + " z " + total + " treningów"
                + (Challenge.finished(profile, planDone) ? " · UKOŃCZONE!" : ""), "StatLabel"));
        page.add(Ui.progress(Math.min(planDone, total), total));
        int per = Challenge.perWeek(profile);
        for (int week = 0; week < Challenge.WEEKS; week++) {
            int done = Challenge.doneInWeek(profile, planDone, week);
            boolean open = Challenge.unlocked(profile, planDone, week);
            String state = !open ? "Zablokowany · najpierw skończ tydzień " + week
                    : done >= per ? "✓ Zaliczony" : done + " z " + per + " treningów";
            Container row = BoxLayout.encloseY(new Label("TYDZIEŃ " + (week + 1), open ? "StatLabel" : "StatNote"),
                    new Label(state, open ? "Body" : "StatNote"));
            if (open) {
                row.add(Ui.progress(done, per));
            }
            row.setUIID("StatCard");
            page.add(row);
        }

        page.add(Ui.heading("Zdjęcia sylwetki"));
        page.add(Ui.text("Rób je co 2–4 tygodnie w tym samym miejscu i świetle. Zostają tylko w telefonie."));
        page.add(GridLayout.encloseIn(2, bodyPhoto(BodyPhotos.FRONT, "Z przodu"), bodyPhoto(BodyPhotos.SIDE, "Z boku")));

        page.add(Ui.heading("Historia"));
        if (history.isEmpty()) {
            page.add(Ui.text("Jeszcze nic. Pierwszy trening czeka na Ciebie."));
        }
        for (int i = history.size() - 1; i >= 0; i--) {
            page.add(Ui.text("✓ " + history.get(i)));
        }
        return page;
    }

    private Container bodyPhoto(final String file, String label) {
        Container c = new Container(BoxLayout.y());
        c.setUIID("StatCard");
        c.add(new Label(label.toUpperCase(), "StatLabel"));
        com.codename1.ui.Image img = BodyPhotos.load(file, 0.4f);
        if (img != null) {
            Label l = new Label();
            l.setUIID("Picture");
            l.setIcon(img);
            c.add(l);
        } else {
            c.add(new Label("Brak zdjęcia", "StatNote"));
        }
        c.add(Ui.button(img != null ? "Nowe zdjęcie" : "Zrób zdjęcie", "Chip",
                e -> BodyPhotos.capture(file, () -> main(PROGRESS))));
        return c;
    }

    /** Okno z polem na wage; poprawny pomiar trafia na wykres i do profilu. */
    void askWeight() {
        WeightLog.Entry last = weights.last();
        TextField field = new TextField(Forecast.one(last != null ? last.kg : profile.weightKg), "kg", 6, TextField.DECIMAL);
        com.codename1.ui.Command save = new com.codename1.ui.Command("Zapisz");
        com.codename1.ui.Command cancel = new com.codename1.ui.Command("Anuluj");
        if (Dialog.show("Twoja waga (kg)", field, new com.codename1.ui.Command[]{cancel, save}) != save) {
            return;
        }
        if (!addWeight(field.getText())) {
            Dialog.show("Sprawdź wagę", "Podaj wagę od 35 do 250 kg, np. 72,5.", "OK", null);
            return;
        }
        main(PROGRESS);
    }

    /** Zapisuje dzisiejszy pomiar; false, gdy tekst nie jest poprawna waga. */
    public boolean addWeight(String text) {
        try {
            double kg = Double.parseDouble(text.trim().replace(',', '.'));
            if (kg < 35 || kg > 250) {
                return false;
            }
            weights.add(WeightLog.today(), kg);
            profile.weightKg = kg;
            save();
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ------------------------------------------------------------------ zapis na telefonie

    /** Zapisuje ankiete i postepy, zeby przetrwaly zamkniecie aplikacji. */
    void save() {
        Preferences.set("saved", true);
        Preferences.set("goal", profile.goal);
        Preferences.set("male", profile.male);
        Preferences.set("age", profile.age);
        Preferences.set("height", profile.heightCm);
        Preferences.set("weight", profile.weightKg);
        Preferences.set("activity", profile.activity);
        Preferences.set("experience", profile.experience);
        Preferences.set("days", profile.daysPerWeek);
        Preferences.set("minutes", profile.minutes);
        Preferences.set("place", profile.place);
        Preferences.set("equipment", join(profile.equipment, "|"));
        Preferences.set("areas", join(profile.areas, "|"));
        Preferences.set("history", join(history, "\n"));
        Preferences.set("planDone", planDone);
        Preferences.set("extraSets", profile.extraSets);
        Preferences.set("weights", weights.serialize());
        Preferences.set("totalMinutes", totalMinutes);
        Preferences.set("totalSets", totalSets);
        StringBuilder reps = new StringBuilder();
        for (java.util.Map.Entry<String, String> e : lastReps.entrySet()) {
            reps.append(e.getKey()).append('=').append(e.getValue()).append('|');
        }
        Preferences.set("lastReps", reps.toString());
    }

    /** Wczytuje zapisane dane; false, gdy aplikacja jest uruchomiona pierwszy raz. */
    public boolean load() {
        if (!Preferences.get("saved", false)) {
            return false;
        }
        profile.goal = Preferences.get("goal", profile.goal);
        profile.male = Preferences.get("male", profile.male);
        profile.age = Preferences.get("age", profile.age);
        profile.heightCm = Preferences.get("height", profile.heightCm);
        profile.weightKg = Preferences.get("weight", profile.weightKg);
        profile.activity = Preferences.get("activity", profile.activity);
        profile.experience = Preferences.get("experience", profile.experience);
        profile.daysPerWeek = Preferences.get("days", profile.daysPerWeek);
        profile.minutes = Preferences.get("minutes", profile.minutes);
        profile.place = Preferences.get("place", profile.place);
        profile.equipment.clear();
        profile.equipment.addAll(split(Preferences.get("equipment", ""), "|"));
        profile.areas.clear();
        for (String a : split(Preferences.get("areas", ""), "|")) {
            try {
                profile.areas.add(Integer.valueOf(a));
            } catch (NumberFormatException ignored) {
                // stary lub uszkodzony zapis - pomijamy
            }
        }
        history.clear();
        history.addAll(split(Preferences.get("history", ""), "\n"));
        planDone = Preferences.get("planDone", 0);
        profile.extraSets = Preferences.get("extraSets", 0);
        weights.parse(Preferences.get("weights", ""));
        if (weights.isEmpty()) {
            weights.add(WeightLog.today(), profile.weightKg);
        }
        totalMinutes = Preferences.get("totalMinutes", 0);
        totalSets = Preferences.get("totalSets", 0);
        lastReps.clear();
        for (String pair : split(Preferences.get("lastReps", ""), "|")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                lastReps.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        return true;
    }

    /** Ankieta od nowa (dane treningow zostaja). */
    void restartSurvey() {
        step(0);
    }

    private static String join(java.util.Collection<?> items, String sep) {
        StringBuilder b = new StringBuilder();
        for (Object o : items) {
            if (b.length() > 0) {
                b.append(sep);
            }
            b.append(o);
        }
        return b.toString();
    }

    private static List<String> split(String text, String sep) {
        List<String> out = new ArrayList<String>();
        int start = 0;
        while (text.length() > 0) {
            int i = text.indexOf(sep, start);
            String part = i < 0 ? text.substring(start) : text.substring(start, i);
            if (part.length() > 0) {
                out.add(part);
            }
            if (i < 0) {
                break;
            }
            start = i + sep.length();
        }
        return out;
    }
}
