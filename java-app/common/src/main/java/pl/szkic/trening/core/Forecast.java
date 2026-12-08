package pl.szkic.trening.core;

/** Orientacyjny zakres po 12 tygodniach. Te same wzory co w prototypie. */
public final class Forecast {
    public final String metric, range;

    private Forecast(String metric, String range) {
        this.metric = metric;
        this.range = range;
    }

    public static Forecast twelveWeeks(Profile p) {
        double w = p.weightKg;
        double xf = new double[]{1, 0.55, 0.25}[p.experience];
        double sx = p.male ? 1 : 0.5;
        double adh = p.daysPerWeek >= 4 ? 1 : p.daysPerWeek == 3 ? 0.85 : 0.65;
        switch (p.goal) {
            case Profile.FAT:
                return of("Masa ciała", "−", 0.004 * w * adh * 12, 0.008 * w * adh * 12, "kg");
            case Profile.MASS:
                return of("Masa mięśniowa (szac.)", "+", w * 0.018 * xf * sx * adh, w * 0.033 * xf * sx * adh, "kg");
            case Profile.STRENGTH:
                return of("Siła w głównych ćwiczeniach", "+", 20 * xf * adh, 45 * xf * adh, "%");
            case Profile.CONDITION:
                return of("Wydolność (VO₂max)", "+", 6 * xf * adh, 15 * xf * adh, "%");
            case Profile.RECOMP:
                return of("Tkanka tłuszczowa", "−", 1.5 * adh, 3.5 * adh, "pkt %");
            default:
                return of("Skłon w przód", "+", 4 * adh, 10 * adh, "cm");
        }
    }

    private static Forecast of(String metric, String sign, double lo, double hi, String unit) {
        return new Forecast(metric, sign + one(lo) + "–" + one(hi) + " " + unit);
    }

    /** Jedna cyfra po przecinku, po polsku, bez zbednego ",0". */
    public static String one(double v) {
        long tenths = Math.round(v * 10);
        long frac = Math.abs(tenths % 10);
        return (tenths / 10) + (frac == 0 ? "" : "," + frac);
    }
}
