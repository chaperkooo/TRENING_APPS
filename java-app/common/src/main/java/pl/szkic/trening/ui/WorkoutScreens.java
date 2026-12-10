package pl.szkic.trening.ui;

import com.codename1.ui.Button;
import com.codename1.ui.Container;
import com.codename1.ui.Display;
import com.codename1.ui.Form;
import com.codename1.ui.Label;
import com.codename1.ui.layouts.BorderLayout;
import com.codename1.ui.layouts.BoxLayout;
import com.codename1.ui.util.UITimer;
import pl.szkic.trening.core.Planner;
import pl.szkic.trening.core.Programs;
import pl.szkic.trening.core.Workout;

/** Lista cwiczen treningu, trening na zywo i ekran koncowy. */
class WorkoutScreens {
    private final Screens app;
    private final ExerciseScreens exercises;

    WorkoutScreens(Screens app, ExerciseScreens exercises) {
        this.app = app;
        this.exercises = exercises;
    }

    void day(Planner.Day d, int tab, boolean fromPlan) {
        show(d, d.name, "w_dumbbell", "", tab, fromPlan);
    }

    void program(Programs.Program p, int tab) {
        String rounds = p.work > 0 ? "Rundy: " + p.rounds + " · praca " + p.work + " s, przerwa " + p.rest + " s"
                : "Serie: " + p.rounds + " × " + p.reps + " · przerwa " + p.rest + " s";
        show(p.toDay(), p.level + " · " + p.minutes() + " min", "w_" + p.id, p.about + " " + rounds, tab, false);
    }

    private void show(final Planner.Day d, final String title, final String cover, final String about,
                      final int tab, final boolean fromPlan) {
        Form f = Ui.form(title);
        Container page = Ui.column();
        if (!fromPlan) {
            page.add(Ui.picture(cover, 0.94f));
        }
        page.add(Ui.title(d.focus));
        if (about.length() > 0) {
            page.add(Ui.text(about));
        }
        // W obwodach kazde cwiczenie pokazujemy raz.
        java.util.List<String> listed = new java.util.ArrayList<String>();
        for (final Planner.Item item : d.items) {
            if (listed.contains(item.exercise.id)) {
                continue;
            }
            listed.add(item.exercise.id);
            String info = fromPlan ? item.prescription() : item.exercise.equipmentLabel;
            page.add(Ui.row(item.exercise.id, item.exercise.name, info,
                    e -> exercises.detail(item.exercise, back -> show(d, title, cover, about, tab, fromPlan))));
        }
        f.add(BorderLayout.CENTER, page);
        f.add(BorderLayout.SOUTH, Ui.button("▶ Start treningu", "Primary", e -> {
            Display.getInstance().setScreenSaverEnabled(false);
            player(new Workout(d), tab, fromPlan);
        }));
        f.getToolbar().setBackCommand("Wstecz", e -> app.main(tab));
        f.show();
    }

    private void player(final Workout w, final int tab, final boolean fromPlan) {
        if (w.finished) {
            done(w, fromPlan);
            return;
        }
        final Form f = Ui.form("Ćwiczenie " + (w.exercise + 1) + " z " + w.day.items.size());
        final Planner.Item item = w.current();
        final boolean resting = w.resting();
        Container page = Ui.column();
        page.add(new ExerciseAnimation(item.exercise, 0.96f, false));
        final Label clock = new Label(clockText(w), "Timer");
        com.codename1.components.SpanLabel name = new com.codename1.components.SpanLabel(
                (resting ? "ZA CHWILĘ: " : "") + item.exercise.name.toUpperCase());
        name.setTextUIID("ExerciseTitle");
        Container head = new Container(new BorderLayout());
        head.add(BorderLayout.CENTER, name).add(BorderLayout.EAST, clock);
        page.add(head);
        String today = item.workSeconds > 0 ? item.workSeconds + " s" : item.reps;
        String last = app.lastReps.containsKey(item.exercise.id) ? app.lastReps.get(item.exercise.id) : "—";
        Container todayCard = BoxLayout.encloseY(new Label("DZIŚ", "RepLabel"), new Label(today, "RepValue"));
        Container lastCard = BoxLayout.encloseY(new Label("OSTATNIO", "RepLabel"), new Label(last, "RepValue"));
        Container setCard = BoxLayout.encloseY(new Label("SERIA", "RepLabel"),
                new Label(w.set + " / " + item.sets, "RepValue"));
        todayCard.setUIID("RepCard");
        lastCard.setUIID("RepCard");
        setCard.setUIID("RepCard");
        // Obok kart z liczbami mapa pracujacych miesni.
        Container cards = BoxLayout.encloseY(todayCard, lastCard, setCard);
        Container side = new Container(new com.codename1.ui.layouts.GridLayout(1, 2));
        side.add(Ui.picture("m_" + item.exercise.id, 0.46f)).add(cards);
        page.add(side);
        page.add(Ui.text(item.exercise.cues[0]));
        page.add(new Label("POSTĘP TRENINGU · " + (w.exercise + 1) + " z " + w.day.items.size(), "StatLabel"));
        page.add(Ui.progress(w.exercise + 1, w.day.items.size()));
        if (w.exercise + 1 < w.day.items.size()) {
            Planner.Item next = w.day.items.get(w.exercise + 1);
            page.add(Ui.row(next.exercise.id, "Następne: " + next.exercise.name,
                    next.workSeconds > 0 ? next.workSeconds + " s" : next.reps + " powt.", null));
        }
        f.add(BorderLayout.CENTER, page);

        final UITimer[] timer = new UITimer[1];
        final int exercise = w.exercise, set = w.set;
        String label = resting ? "❚❚ PRZERWA · Pomiń przerwę" : w.timed() ? (w.paused ? "▶ Wznów" : "❚❚ Pauza") : "✓ Seria zrobiona";
        final Button main = new Button(label);
        main.setUIID("Primary");
        main.addActionListener(e -> {
            if (w.resting()) {
                w.skipRest();
            } else if (w.timed()) {
                w.paused = !w.paused;
                main.setText(w.paused ? "▶ Wznów" : "❚❚ Pauza");
                return;
            } else {
                w.completeSet();
            }
            timer[0].cancel();
            player(w, tab, fromPlan);
        });
        Button skip = Ui.button("Pomiń ćwiczenie", "Secondary", e -> {
            timer[0].cancel();
            w.skipExercise();
            player(w, tab, fromPlan);
        });
        f.add(BorderLayout.SOUTH, BoxLayout.encloseY(main, skip));
        f.getToolbar().setBackCommand("Koniec", e -> {
            timer[0].cancel();
            Display.getInstance().setScreenSaverEnabled(true);
            app.main(tab);
        });
        timer[0] = UITimer.timer(1000, true, f, () -> {
            w.tick();
            if (w.finished || w.exercise != exercise || w.set != set || w.resting() != resting) {
                timer[0].cancel();
                player(w, tab, fromPlan);
                return;
            }
            clock.setText(clockText(w));
            clock.getParent().revalidate();
        });
        f.show();
    }

    static final String[] RATINGS = {"Za łatwo", "W sam raz", "Za ciężko"};

    /** Trzy przyciski oceny; po wyborze zapisuje ocene i zmienia liczbe serii w planie. */
    private void showRating(final Container rating, final com.codename1.components.SpanLabel note, final int chosen) {
        rating.removeAll();
        for (int i = 0; i < RATINGS.length; i++) {
            final int v = i;
            rating.add(Ui.button(RATINGS[i], i == chosen ? "ChipOn" : "Chip", e -> {
                if (chosen >= 0) {
                    return;
                }
                int extra = app.profile.rate(v);
                int lastIndex = app.history.size() - 1;
                app.history.set(lastIndex, app.history.get(lastIndex) + " · " + RATINGS[v].toLowerCase());
                app.save();
                note.setText(extra > 0 ? "Następne treningi: jedna seria więcej."
                        : extra < 0 ? "Następne treningi: jedna seria mniej."
                        : "Plan zostaje bez zmian.");
                showRating(rating, note, v);
            }));
        }
        if (rating.getComponentForm() != null) {
            rating.getComponentForm().revalidate();
        }
    }

    /** "1 seria", "2 serie", "5 serii". */
    static String sets(int n) {
        int last = n % 10, lastTwo = n % 100;
        if (n == 1) {
            return "seria";
        }
        return last >= 2 && last <= 4 && (lastTwo < 12 || lastTwo > 14) ? "serie" : "serii";
    }

    private static String clockText(Workout w) {
        if (w.resting()) {
            return mmss(w.restLeft);
        }
        return w.timed() ? mmss(w.workLeft) : "";
    }

    private static String mmss(int seconds) {
        int s = seconds % 60;
        return seconds / 60 + ":" + (s < 10 ? "0" : "") + s;
    }

    private void done(Workout w, boolean fromPlan) {
        Display.getInstance().setScreenSaverEnabled(true);
        int min = Math.max(1, Math.round(w.elapsed / 60f));
        for (Planner.Item it : w.day.items) {
            app.lastReps.put(it.exercise.id, it.workSeconds > 0 ? it.workSeconds + " s" : it.reps);
        }
        app.history.add(w.day.name + " · " + min + " min · " + w.setsDone + " " + sets(w.setsDone));
        if (fromPlan) {
            app.planDone++;
        }
        app.totalMinutes += min;
        app.totalSets += w.setsDone;
        app.save();
        Form f = Ui.form("Brawo!");
        Container page = Ui.column();
        page.add(Ui.picture("w_seven", 0.94f));
        page.add(Ui.title("Trening zaliczony!"));
        page.add(com.codename1.ui.layouts.GridLayout.encloseIn(3,
                Ui.stat("MINUTY", "" + min, null, false),
                Ui.stat("SERIE", "" + w.setsDone, null, true),
                Ui.stat("ĆWICZENIA", "" + w.day.items.size(), null, false)));
        page.add(com.codename1.ui.layouts.GridLayout.encloseIn(2,
                Ui.stat("WYNIK SIŁY", "" + pl.szkic.trening.core.Scores.strength(app.profile, app.history.size()),
                        "na 99 punktów", true),
                Ui.stat("WSZYSTKIE", "" + app.history.size(), "treningi", false)));
        page.add(Ui.heading("Jak było?"));
        final Container rating = new Container(new com.codename1.ui.layouts.GridLayout(1, 3));
        final com.codename1.components.SpanLabel ratingNote = Ui.text("Ocena dopasuje liczbę serii w kolejnych treningach.");
        showRating(rating, ratingNote, -1);
        page.add(rating);
        page.add(ratingNote);
        page.add(Ui.text("Każdy trening odmładza Twój „wiek mięśni”. Odpocznij i napij się wody."));
        f.add(BorderLayout.CENTER, page);
        f.add(BorderLayout.SOUTH, Ui.button("Gotowe", "Primary", e -> app.main(Screens.TODAY)));
        f.show();
    }
}
