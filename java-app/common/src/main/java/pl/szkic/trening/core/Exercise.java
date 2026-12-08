package pl.szkic.trening.core;

import java.util.List;

public final class Exercise {
    public final String id, name, category, equipmentLabel, tempo, mistake;
    public final String[][] requires;
    public final boolean timed, cardio;
    public final String[] cues, muscles;
    public final int[] percent;
    /** Liczba klatek animacji, tryb tam-i-z-powrotem i czas jednej klatki. */
    public final int frames, frameMillis;
    public final boolean pingPong;

    Exercise(String id, String name, String category, String equipmentLabel, String[][] requires, String tempo,
             boolean timed, boolean cardio, String[] cues, String mistake, String[] muscles, int[] percent,
             int frames, boolean pingPong, int frameMillis) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.equipmentLabel = equipmentLabel;
        this.requires = requires;
        this.tempo = tempo;
        this.timed = timed;
        this.cardio = cardio;
        this.cues = cues;
        this.mistake = mistake;
        this.muscles = muscles;
        this.percent = percent;
        this.frames = frames;
        this.pingPong = pingPong;
        this.frameMillis = frameMillis;
    }

    public boolean stretch() {
        return "stretch".equals(category);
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

    /** Kolejnosc klatek jednej petli; w trybie tam-i-z-powrotem zatrzymuje sie na koncach. */
    public int[] sequence() {
        if (!pingPong) {
            int[] all = new int[frames];
            for (int i = 0; i < frames; i++) {
                all[i] = i;
            }
            return all;
        }
        int hold = 3;
        int[] out = new int[2 * hold + 2 * (frames - 2)];
        int n = 0;
        for (int i = 0; i < hold; i++) {
            out[n++] = 0;
        }
        for (int i = 1; i < frames - 1; i++) {
            out[n++] = i;
        }
        for (int i = 0; i < hold; i++) {
            out[n++] = frames - 1;
        }
        for (int i = frames - 2; i > 0; i--) {
            out[n++] = i;
        }
        return out;
    }
}
