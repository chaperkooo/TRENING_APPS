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
import pl.szkic.trening.core.Forecast;
import pl.szkic.trening.core.Planner;
import pl.szkic.trening.core.Profile;
import pl.szkic.trening.core.Programs;

/** Powitanie, ankieta, podsumowanie i glowne zakladki. */
public class Screens {
    private static final int STEPS = 9;
    static final int TODAY = 0, PLAN = 1, PROGRAMS = 2, LIBRARY = 3, PROGRESS = 4;

    final Profile profile = new Profile();
    final List<String> history = new ArrayList<String>();
    int planDone = 0;
    private int water = 0;

    private final ExerciseScreens exercises = new ExerciseScreens(this);
    private final WorkoutScreens workouts = new WorkoutScreens(this, exercises);

    public void welcome() {
        Form f = Ui.form("SZKIC");
        Container page = Ui.column();
        page.add(Ui.picture("w_seven", 0.94f));
        page.add(Ui.title("Twoje ciało, Twój plan"));
        page.add(Ui.text("Odpowiedz na kilka pytań. Ułożymy treningi pod Twój cel, czas i sprzęt."));
        page.add(Ui.text("57 ćwiczeń z animacjami 3D · 8 gotowych treningów"));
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
                people.add(BoxLayout.encloseY(Ui.picture("model_female", 0.44f),
                        Ui.button("Kobieta", profile.male ? "Chip" : "ChipOn", e -> {
                            profile.male = false;
                            step(index);
                        })));
                people.add(BoxLayout.encloseY(Ui.picture("model_male", 0.44f),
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
        page.add(Ui.title(Profile.GOALS[profile.goal]));
        page.add(Ui.text("Prognoza na 12 tygodni — " + fc.metric));
        page.add(new Label(fc.range, "BigNumber"));
        page.add(Ui.text(profile.daysPerWeek + " treningi × " + profile.minutes + " min · " + Profile.PLACES[profile.place]));
        page.add(Ui.text("Kalorie: " + profile.targetKcal() + " dziennie · białko: " + profile.proteinGrams() + " g"));
        page.add(Ui.text("To zakres orientacyjny, nie obietnica. Przy problemach zdrowotnych skonsultuj plan z lekarzem."));
        f.add(BorderLayout.CENTER, page);
        f.add(BorderLayout.SOUTH, Ui.button("Przejdź do planu", "Primary", e -> main(TODAY)));
        f.show();
    }

    /** Glowny ekran z zakladkami. */
    void main(int selected) {
        Form f = Ui.form("Szkic");
        Tabs tabs = new Tabs(Component.BOTTOM);
        tabs.addTab("Dzisiaj", todayTab());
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
        page.add(Ui.heading("Dzisiaj"));
        page.add(Ui.picture(profile.male ? "model_male" : "model_female", 0.6f));
        page.add(Ui.button(today.focus + " · ok. " + profile.minutes + " min  ▶", "Primary",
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
        page.add(Ui.text("Wyzwanie 28 dni: " + planDone + " z " + Planner.build(profile).size() * 4 + " treningów"));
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
        if (history.isEmpty()) {
            page.add(Ui.text("Jeszcze nic. Pierwszy trening czeka na Ciebie."));
        }
        for (String entry : history) {
            page.add(Ui.text(entry));
        }
        return page;
    }
}
