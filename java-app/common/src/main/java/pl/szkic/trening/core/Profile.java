package pl.szkic.trening.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Dane z ankiety. Indeksy odpowiadaja kolejnosci opcji na ekranach. */
public final class Profile {
    public static final String[] GOALS = {"Redukcja tkanki tłuszczowej", "Budowa masy mięśniowej", "Siła",
            "Kondycja / wytrzymałość", "Sylwetka (rekompozycja)", "Mobilność / zdrowy kręgosłup"};
    public static final int FAT = 0, MASS = 1, STRENGTH = 2, CONDITION = 3, RECOMP = 4, MOBILITY = 5;

    public static final String[] ACTIVITY = {"Siedzący", "Lekko aktywny", "Aktywny", "Bardzo aktywny"};
    private static final double[] ACTIVITY_FACTOR = {1.2, 1.375, 1.55, 1.725};
    public static final String[] EXPERIENCE = {"Początkujący", "Średni", "Zaawansowany"};
    public static final String[] PLACES = {"Dom", "Siłownia", "Plener"};
    public static final int HOME = 0, GYM = 1, OUTDOOR = 2;

    public static final String[] EQUIPMENT_HOME = {"Hantle", "Kettlebell", "Sztanga + obciążenie", "Ławka",
            "Drążek", "Gumy oporowe", "TRX", "Mata", "Skakanka", "Rower / bieżnia", "Wałek"};
    public static final String[] EQUIPMENT_OUTDOOR = {"Drążek", "Gumy oporowe", "TRX", "Skakanka", "Kettlebell"};

    public static final String[] AREAS = {"Klatka", "Ramiona i barki", "Plecy", "Brzuch", "Pośladki", "Nogi"};
    public static final String[][] AREA_MUSCLES = {{"chest"}, {"biceps", "triceps", "delts", "forearms"},
            {"lats", "upperback", "lowerback", "traps"}, {"abs", "obliques"}, {"glutes"},
            {"quads", "hamstrings", "calves"}};

    public int goal = FAT;
    public boolean male = false;
    public int age = 32, heightCm = 170;
    public double weightKg = 72;
    public int activity = 1, experience = 0, daysPerWeek = 3, minutes = 45, place = HOME;
    public final List<String> equipment = new ArrayList<String>(Arrays.asList("Hantle", "Gumy oporowe", "Mata"));
    public final List<Integer> areas = new ArrayList<Integer>();
    /** Korekta po ocenach trudnosci: -1 lzej, 0 bez zmian, +1 mocniej (seria wiecej / mniej). */
    public int extraSets = 0;

    /** Ocena po treningu: 0 za latwo, 1 w sam raz, 2 za ciezko. Zwraca nowa korekte. */
    public int rate(int rating) {
        if (rating == 0) {
            extraSets = Math.min(1, extraSets + 1);
        } else if (rating == 2) {
            extraSets = Math.max(-1, extraSets - 1);
        }
        return extraSets;
    }

    public List<String> effectiveEquipment() {
        if (place == GYM) {
            return Arrays.asList(EQUIPMENT_HOME);
        }
        List<String> out = new ArrayList<String>(equipment);
        if (place == OUTDOOR) {
            out.retainAll(Arrays.asList(EQUIPMENT_OUTDOOR));
        }
        return out;
    }

    public static boolean validBody(int age, int height, double weight) {
        return age >= 14 && age <= 90 && height >= 120 && height <= 230 && weight >= 35 && weight <= 250;
    }

    public double bmi() {
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    /** Wzor Mifflina-St Jeora razy aktywnosc. */
    public double dailyEnergy() {
        double bmr = 10 * weightKg + 6.25 * heightCm - 5 * age + (male ? 5 : -161);
        return bmr * ACTIVITY_FACTOR[activity];
    }

    /** Przy niedowadze nigdy nie planujemy deficytu. */
    public int targetKcal() {
        int[] change = {-400, 250, 0, 0, -150, 0};
        int delta = bmi() < 18.5 ? Math.max(0, change[goal]) : change[goal];
        return (int) Math.round((dailyEnergy() + delta) / 50) * 50;
    }

    public int proteinGrams() {
        return (int) Math.round(weightKg * 1.8);
    }
}
