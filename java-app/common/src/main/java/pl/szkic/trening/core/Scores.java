package pl.szkic.trening.core;

/**
 * Proste wskazniki motywacyjne na ekran glowny. To szacunki z ankiety, nie badania.
 */
public final class Scores {
    private Scores() {
    }

    /** Wynik sily 1-99: doswiadczenie, aktywnosc i zrobione treningi. */
    public static int strength(Profile p, int workoutsDone) {
        int base = new int[]{38, 55, 70}[p.experience];
        int score = base + p.activity * 3 + Math.min(20, workoutsDone);
        return Math.max(1, Math.min(99, score));
    }

    /** "Wiek miesni": wiek skorygowany o tryb zycia; kazde 4 treningi odejmuja rok. */
    public static int muscleAge(Profile p, int workoutsDone) {
        int a = p.age + new int[]{8, 4, 0, -3}[p.activity] + new int[]{4, 0, -4}[p.experience];
        double bmi = p.bmi();
        if (bmi >= 30) {
            a += 7;
        } else if (bmi >= 27) {
            a += 4;
        } else if (bmi < 18.5) {
            a += 3;
        }
        a -= workoutsDone / 4;
        return Math.max(18, Math.min(90, a));
    }

    /** Szacowana tkanka tluszczowa z BMI (wzor Deurenberga), w procentach. */
    public static int bodyFat(Profile p) {
        double bf = 1.2 * p.bmi() + 0.23 * p.age - 10.8 * (p.male ? 1 : 0) - 5.4;
        return (int) Math.round(Math.max(5, Math.min(55, bf)));
    }

    /** Docelowa tkanka tluszczowa po 12 tygodniach (orientacyjnie). */
    public static int goalBodyFat(Profile p) {
        int now = bodyFat(p);
        int drop = p.goal == Profile.FAT ? 5 : p.goal == Profile.RECOMP ? 3 : p.goal == Profile.MASS ? 0 : 2;
        int floor = p.male ? 10 : 18;
        return Math.max(floor, now - drop);
    }

    /** Poziom masy miesniowej 1-5 teraz i po planie. */
    public static int muscleLevel(Profile p, boolean goal) {
        int now = 1 + p.experience;
        int gain = p.goal == Profile.MASS || p.goal == Profile.STRENGTH ? 2 : 1;
        return Math.min(5, goal ? now + gain : now);
    }

    /** Zakres "x-y%" do wyswietlenia. */
    public static String range(int value) {
        return Math.max(3, value - 3) + "–" + (value + 3) + "%";
    }
}
