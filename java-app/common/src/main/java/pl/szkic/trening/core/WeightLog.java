package pl.szkic.trening.core;

import java.util.ArrayList;
import java.util.List;

/** Pomiary wagi: jeden na dzien, zapisywane jako "2026-12-10=72.4|...". */
public final class WeightLog {
    public static final class Entry {
        public final String date;
        public final double kg;

        public Entry(String date, double kg) {
            this.date = date;
            this.kg = kg;
        }
    }

    private final List<Entry> entries = new ArrayList<Entry>();

    public List<Entry> entries() {
        return entries;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** Dodaje pomiar; ten sam dzien zastepuje poprzedni wpis. Daty sa w formacie RRRR-MM-DD. */
    public void add(String date, double kg) {
        for (int i = 0; i < entries.size(); i++) {
            int c = entries.get(i).date.compareTo(date);
            if (c == 0) {
                entries.set(i, new Entry(date, kg));
                return;
            }
            if (c > 0) {
                entries.add(i, new Entry(date, kg));
                return;
            }
        }
        entries.add(new Entry(date, kg));
    }

    public Entry last() {
        return entries.isEmpty() ? null : entries.get(entries.size() - 1);
    }

    /** Zmiana od pierwszego pomiaru, np. "−1,5 kg"; pusty napis, gdy pomiarow jest mniej niz dwa. */
    public String change() {
        if (entries.size() < 2) {
            return "";
        }
        double d = last().kg - entries.get(0).kg;
        String sign = d > 0.05 ? "+" : d < -0.05 ? "−" : "";
        return sign + Forecast.one(Math.abs(d)) + " kg";
    }

    public double min() {
        double m = Double.MAX_VALUE;
        for (Entry e : entries) {
            m = Math.min(m, e.kg);
        }
        return m;
    }

    public double max() {
        double m = -Double.MAX_VALUE;
        for (Entry e : entries) {
            m = Math.max(m, e.kg);
        }
        return m;
    }

    public String serialize() {
        StringBuilder b = new StringBuilder();
        for (Entry e : entries) {
            if (b.length() > 0) {
                b.append('|');
            }
            b.append(e.date).append('=').append(e.kg);
        }
        return b.toString();
    }

    public void parse(String text) {
        entries.clear();
        if (text == null) {
            return;
        }
        int start = 0;
        while (start < text.length()) {
            int end = text.indexOf('|', start);
            if (end < 0) {
                end = text.length();
            }
            String pair = text.substring(start, end);
            int eq = pair.indexOf('=');
            if (eq > 0) {
                try {
                    add(pair.substring(0, eq), Double.parseDouble(pair.substring(eq + 1)));
                } catch (NumberFormatException ignored) {
                    // uszkodzony wpis - pomijamy
                }
            }
            start = end + 1;
        }
    }

    /** Dzisiejsza data jako RRRR-MM-DD. */
    public static String today() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return date(c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1,
                c.get(java.util.Calendar.DAY_OF_MONTH));
    }

    public static String date(int year, int month, int day) {
        return year + "-" + (month < 10 ? "0" : "") + month + "-" + (day < 10 ? "0" : "") + day;
    }

    /** "2026-12-10" -> "10.12". */
    public static String shortDate(String date) {
        return date.length() < 10 ? date : date.substring(8, 10) + "." + date.substring(5, 7);
    }
}
