package pl.szkic.trening.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Planner {

    public static final class Item {
        public final Exercise exercise;
        public final int sets, restSeconds;
        public final String reps;

        public Item(Exercise exercise, int sets, String reps, int restSeconds) {
            this.exercise = exercise;
            this.sets = sets;
            this.reps = reps;
            this.restSeconds = restSeconds;
        }

        public String prescription() {
            return sets + " × " + reps + " · przerwa " + restSeconds + " s";
        }
    }

    public static final class Day {
        public final String dayOfWeek, name, focus;
        public final List<Item> items;

        public Day(String dayOfWeek, String name, String focus, List<Item> items) {
            this.dayOfWeek = dayOfWeek;
            this.name = name;
            this.focus = focus;
            this.items = items;
        }
    }

    private static final Map<String, String[]> SLOTS = new HashMap<String, String[]>();

    static {
        SLOTS.put("squat", new String[]{"squat_goblet", "split", "squat_bw"});
        SLOTS.put("legs2", new String[]{"split", "squat_bw", "bridge"});
        SLOTS.put("push", new String[]{"bench", "pushup"});
        SLOTS.put("push2", new String[]{"ohp", "pushup"});
        SLOTS.put("pull", new String[]{"pullup", "row_db", "trxrow", "superman"});
        SLOTS.put("pull2", new String[]{"row_db", "trxrow", "superman", "pullup"});
        SLOTS.put("hinge", new String[]{"rdl", "swing", "bridge"});
        SLOTS.put("hinge2", new String[]{"swing", "bridge", "rdl"});
        SLOTS.put("core", new String[]{"plank", "birddog"});
        SLOTS.put("core2", new String[]{"birddog", "plank"});
        SLOTS.put("cond", new String[]{"cardio", "rope", "run"});
    }

    private static final String[][] MOBILITY = {
            {"Mobilność i stabilizacja", "core2", "hinge2", "legs2", "pull2", "core", "squat"},
            {"Kręgosłup i biodra", "core2", "legs2", "pull2", "hinge2", "core", "squat"},
            {"Mobilność całego ciała", "core2", "squat", "hinge2", "pull2", "core", "legs2"}};
    private static final String[][] DEFAULT = {
            {"Nogi + wypychanie", "squat", "push", "hinge", "push2", "core", "cond"},
            {"Plecy + tył ciała", "pull", "hinge", "legs2", "pull2", "core2", "cond"},
            {"Całe ciało", "squat", "pull", "push", "hinge2", "core", "cond"}};

    public static List<Day> build(Profile p) {
        int[] sets = {3, 4, 5, 3, 3, 2};
        String[] reps = {"12–15", "8–12", "4–6", "15–20", "10–12", "8–10 powoli"};
        int[] rest = {45, 90, 150, 30, 60, 30};
        String[] timed = {"40 s", "45 s", "30 s", "45 s", "40 s", "30 s"};
        String[][] weekDays = {{"Pn", "Czw"}, {"Pn", "Śr", "Pt"}, {"Pn", "Wt", "Czw", "Pt"}, {"Pn", "Wt", "Śr", "Pt", "Sb"}};

        List<String> equipment = p.effectiveEquipment();
        int perDay = p.minutes == 30 ? 4 : p.minutes == 60 ? 6 : 5;
        String[] days = weekDays[Math.max(2, Math.min(5, p.daysPerWeek)) - 2];
        List<Day> out = new ArrayList<Day>();
        for (int i = 0; i < days.length; i++) {
            String[] template = (p.goal == Profile.MOBILITY ? MOBILITY : DEFAULT)[i % 3];
            List<String> slots = new ArrayList<String>(Arrays.asList(template).subList(1, template.length));
            if (p.goal == Profile.MASS || p.goal == Profile.STRENGTH) {
                slots.remove("cond");
            }
            if (p.goal == Profile.CONDITION && slots.remove("cond")) {
                slots.add(0, "cond");
            }
            List<Item> items = new ArrayList<Item>();
            List<String> used = new ArrayList<String>();
            for (String slot : slots.subList(0, Math.min(perDay, slots.size()))) {
                for (String id : SLOTS.get(slot)) {
                    Exercise ex = Catalog.EXERCISES.get(id);
                    if (used.contains(id) || !ex.availableWith(equipment)) {
                        continue;
                    }
                    used.add(id);
                    int count = ex.cardio ? 6 : sets[p.goal] + (focused(p, ex) ? 1 : 0);
                    String target = ex.cardio ? "30 s / 30 s" : ex.timed ? timed[p.goal] : reps[p.goal];
                    items.add(new Item(ex, count, target, ex.cardio ? 30 : rest[p.goal]));
                    break;
                }
            }
            out.add(new Day(days[i], "Dzień " + "ABC".charAt(i % 3), template[0], items));
        }
        return out;
    }

    private static boolean focused(Profile p, Exercise ex) {
        for (int area : p.areas) {
            if (ex.trains(Profile.AREA_MUSCLES[area])) {
                return true;
            }
        }
        return false;
    }

    private Planner() {
    }
}
