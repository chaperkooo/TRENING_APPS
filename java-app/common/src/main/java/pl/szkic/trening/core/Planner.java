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
        /** Czas pracy dla cwiczen na czas; 0 = cwiczenie na powtorzenia. */
        public final int workSeconds;

        public Item(Exercise exercise, int sets, String reps, int restSeconds, int workSeconds) {
            this.exercise = exercise;
            this.sets = sets;
            this.reps = reps;
            this.restSeconds = restSeconds;
            this.workSeconds = workSeconds;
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
        slot("squat", "squat_goblet", "split", "squat_bw", "sumo_squat", "bulgarian");
        slot("legs2", "split", "squat_bw", "bridge", "lunge_rev", "lunge_fwd", "step_up", "side_lunge");
        slot("push", "bench", "pushup", "floor_press", "knee_pushup", "incline_pushup");
        slot("push2", "ohp", "pushup", "lateral_raise", "pike_pushup", "close_pushup", "curl", "triceps_ext");
        slot("pull", "pullup", "row_db", "trxrow", "superman", "band_row");
        slot("pull2", "row_db", "trxrow", "superman", "pullup", "band_apart", "band_row");
        slot("hinge", "rdl", "swing", "bridge", "hip_thrust");
        slot("hinge2", "swing", "bridge", "rdl", "donkey_kick", "hip_thrust");
        slot("core", "plank", "birddog", "crunch", "dead_bug", "leg_raise");
        slot("core2", "birddog", "plank", "side_plank", "bicycle", "hollow");
        slot("cond", "cardio", "rope", "run", "jumping_jack", "mountain_climber", "burpee");
        slot("mob", "cat_cow", "hip_stretch", "down_dog");
        slot("mob2", "child_pose", "ham_stretch", "cobra");
    }

    private static final List<String> HARD = Arrays.asList("bulgarian", "pike_pushup", "burpee", "hollow");

    private static void slot(String name, String... ids) {
        SLOTS.put(name, ids);
    }

    private static final String[][] MOBILITY = {
            {"Mobilność i stabilizacja", "mob", "core2", "hinge2", "mob2", "legs2", "pull2"},
            {"Kręgosłup i biodra", "mob", "core2", "mob2", "legs2", "pull2", "hinge2"},
            {"Mobilność całego ciała", "mob2", "mob", "core2", "squat", "hinge2", "core"}};
    private static final String[][] DEFAULT = {
            {"Nogi + wypychanie", "squat", "push", "hinge", "push2", "core", "cond"},
            {"Plecy + tył ciała", "pull", "hinge", "legs2", "pull2", "core2", "cond"},
            {"Całe ciało", "squat", "pull", "push", "hinge2", "core", "cond"}};

    public static List<Day> build(Profile p) {
        int[] sets = {3, 4, 5, 3, 3, 2};
        String[] reps = {"12–15", "8–12", "4–6", "15–20", "10–12", "8–10 powoli"};
        int[] rest = {45, 90, 150, 30, 60, 30};
        int[] timed = {40, 45, 30, 45, 40, 30};
        String[][] weekDays = {{"Pn", "Czw"}, {"Pn", "Śr", "Pt"}, {"Pn", "Wt", "Czw", "Pt"}, {"Pn", "Wt", "Śr", "Pt", "Sb"}};

        List<String> equipment = p.effectiveEquipment();
        int perDay = p.minutes == 30 ? 4 : p.minutes == 60 ? 6 : 5;
        String[] days = weekDays[Math.max(2, Math.min(5, p.daysPerWeek)) - 2];
        List<Day> out = new ArrayList<Day>();
        List<String> week = new ArrayList<String>();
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
                String id = pick(slot, p, equipment, used, week);
                if (id == null) {
                    continue;
                }
                used.add(id);
                week.add(id);
                Exercise ex = Catalog.EXERCISES.get(id);
                if (ex.cardio) {
                    items.add(new Item(ex, 6, "30 s / 30 s", 30, 30));
                } else if (ex.stretch()) {
                    items.add(new Item(ex, 2, "30 s", 15, 30));
                } else {
                    int count = Math.max(2, sets[p.goal] + (focused(p, ex) ? 1 : 0) + p.extraSets);
                    int seconds = timed[p.goal] + 5 * p.extraSets;
                    items.add(new Item(ex, count, ex.timed ? seconds + " s" : reps[p.goal], rest[p.goal],
                            ex.timed ? seconds : 0));
                }
            }
            out.add(new Day(days[i], "Dzień " + "ABC".charAt(i % 3), template[0], items));
        }
        return out;
    }

    /** Najpierw cwiczenie, ktorego nie bylo jeszcze w tym tygodniu; inaczej pierwsze dostepne. */
    private static String pick(String slot, Profile p, List<String> equipment, List<String> used, List<String> week) {
        String fallback = null;
        for (String id : SLOTS.get(slot)) {
            if (used.contains(id) || !Catalog.EXERCISES.get(id).availableWith(equipment)
                    || (p.experience == 0 && HARD.contains(id))) {
                continue;
            }
            if (!week.contains(id)) {
                return id;
            }
            if (fallback == null) {
                fallback = id;
            }
        }
        return fallback;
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
