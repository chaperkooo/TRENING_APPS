package pl.szkic.trening.ui;

import com.codename1.ui.Container;
import com.codename1.ui.Form;
import com.codename1.ui.Label;
import com.codename1.ui.events.ActionEvent;
import com.codename1.ui.events.ActionListener;
import com.codename1.ui.layouts.BorderLayout;
import com.codename1.ui.layouts.BoxLayout;
import pl.szkic.trening.core.Catalog;
import pl.szkic.trening.core.Exercise;

/** Biblioteka cwiczen i opis pojedynczego cwiczenia. */
class ExerciseScreens {
    private static final String[][] CATEGORIES = {{"", "Wszystkie"}, {"nogi", "Nogi i pośladki"},
            {"klatka", "Klatka"}, {"ramiona", "Ramiona"}, {"plecy", "Plecy"}, {"brzuch", "Brzuch"},
            {"cardio", "Cardio"}, {"stretch", "Rozciąganie"}};

    private final Screens app;
    private String filter = "";

    ExerciseScreens(Screens app) {
        this.app = app;
    }

    Container libraryTab() {
        Container page = Ui.column();
        fill(page);
        return page;
    }

    private void fill(final Container page) {
        page.removeAll();
        page.add(Ui.heading("Ćwiczenia"));
        Container chips = new Container(BoxLayout.x());
        chips.setScrollableX(true);
        for (final String[] c : CATEGORIES) {
            chips.add(Ui.button(c[1], c[0].equals(filter) ? "ChipOn" : "Chip", e -> {
                filter = c[0];
                fill(page);
                page.revalidate();
            }));
        }
        page.add(chips);
        for (final Exercise ex : Catalog.EXERCISES.values()) {
            if (filter.length() > 0 && !filter.equals(ex.category)) {
                continue;
            }
            boolean ok = ex.availableWith(app.profile.effectiveEquipment());
            page.add(Ui.row(ex.id, ex.name, ok ? ex.equipmentLabel : "Wymaga: " + ex.equipmentLabel,
                    e -> detail(ex, back -> app.main(Screens.LIBRARY))));
        }
    }

    void detail(Exercise ex, ActionListener<ActionEvent> back) {
        Form f = Ui.form("Technika");
        Container page = Ui.column();
        page.add(new ExerciseAnimation(ex, 0.96f));
        page.add(Ui.title(ex.name));
        page.add(Ui.text("Tempo: " + ex.tempo));
        page.add(Ui.text("Sprzęt: " + ex.equipmentLabel));
        page.add(Ui.heading("Jak to robić"));
        for (int i = 0; i < ex.cues.length; i++) {
            page.add(Ui.text((i + 1) + ". " + ex.cues[i]));
        }
        page.add(new Label("Częsty błąd", "Mistake"));
        page.add(Ui.text(ex.mistake));
        page.add(Ui.heading("Pracujące mięśnie"));
        page.add(Ui.picture("m_" + ex.id, 0.92f));
        page.add(Ui.text("Czerwony: główne · pomarańczowy: pomocnicze · żółty: w mniejszym stopniu"));
        for (int i = 0; i < ex.muscles.length; i++) {
            // Te same progi co kolory na obrazkach (tools/scene3d.py, funkcja level).
            String style = ex.percent[i] >= 70 ? "MuscleMain" : ex.percent[i] >= 40 ? "MuscleHelp" : "MuscleLight";
            page.add(new Label("● " + Catalog.MUSCLES.get(ex.muscles[i])[1] + " — " + ex.percent[i] + "%", style));
        }
        f.add(BorderLayout.CENTER, page);
        f.getToolbar().setBackCommand("Wstecz", back);
        f.show();
    }
}
