package pl.szkic.trening.core;

import java.util.List;

public final class Exercise {
    public final String id, name, equipmentLabel, tempo;
    public final String[][] requires;
    public final boolean timed, cardio;
    public final String[] cues, muscles;
    public final int[] percent;

    Exercise(String id, String name, String equipmentLabel, String[][] requires, String tempo,
             boolean timed, boolean cardio, String[] cues, String[] muscles, int[] percent) {
        this.id = id;
        this.name = name;
        this.equipmentLabel = equipmentLabel;
        this.requires = requires;
        this.tempo = tempo;
        this.timed = timed;
        this.cardio = cardio;
        this.cues = cues;
        this.muscles = muscles;
        this.percent = percent;
    }

    /** Kazda grupa wymagan musi byc spelniona przez co najmniej jeden sprzet. */
    public boolean availableWith(List<String> equipment) {
        for (String[] group : requires) {
            boolean ok = false;
            for (String item : group) {
                ok |= equipment.contains(item);
            }
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /** True, gdy glowny miesien (70% lub wiecej) nalezy do podanej listy. */
    public boolean trains(String[] wanted) {
        for (int i = 0; i < muscles.length; i++) {
            if (percent[i] >= 70) {
                for (String w : wanted) {
                    if (w.equals(muscles[i])) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
