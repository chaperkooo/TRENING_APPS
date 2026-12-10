package pl.szkic.trening.core;

/**
 * Wyzwanie 28 dni: 4 tygodnie po tyle treningow, ile wybrano w ankiecie.
 * Kolejny tydzien odblokowuje sie dopiero po zrobieniu wszystkich treningow z poprzedniego.
 */
public final class Challenge {
    public static final int WEEKS = 4;

    private Challenge() {
    }

    public static int perWeek(Profile p) {
        return Math.max(2, Math.min(5, p.daysPerWeek));
    }

    public static int total(Profile p) {
        return WEEKS * perWeek(p);
    }

    /** Treningi zrobione w danym tygodniu (0-3). */
    public static int doneInWeek(Profile p, int planDone, int week) {
        int per = perWeek(p);
        return Math.max(0, Math.min(per, planDone - week * per));
    }

    public static boolean unlocked(Profile p, int planDone, int week) {
        return week == 0 || doneInWeek(p, planDone, week - 1) >= perWeek(p);
    }

    public static boolean finished(Profile p, int planDone) {
        return planDone >= total(p);
    }

    /** Tydzien, w ktorym jest teraz uzytkownik (0-3). */
    public static int currentWeek(Profile p, int planDone) {
        return Math.min(WEEKS - 1, planDone / perWeek(p));
    }
}
