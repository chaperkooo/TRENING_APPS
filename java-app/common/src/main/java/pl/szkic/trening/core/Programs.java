package pl.szkic.trening.core;

import java.util.ArrayList;
import java.util.List;

/** Gotowe treningi (niezalezne od planu z ankiety). */
public final class Programs {

    public static final class Program {
        /** Identyfikator, od niego zalezy tez nazwa pliku okladki: w_<id>.png */
        public final String id, title, level, about;
        public final String[] exercises;
        public final int rounds, work, rest;
        public final String reps;

        Program(String id, String title, String level, String about, int rounds, int work, String reps, int rest,
                String... exercises) {
            this.id = id;
            this.title = title;
            this.level = level;
            this.about = about;
            this.rounds = rounds;
            this.work = work;
            this.reps = reps;
            this.rest = rest;
            this.exercises = exercises;
        }

        public Planner.Day toDay() {
            List<Planner.Item> items = new ArrayList<Planner.Item>();
            if (work > 0) {
                // Obwod: wszystkie cwiczenia po kolei, potem kolejna runda.
                for (int round = 0; round < rounds; round++) {
                    for (String ex : exercises) {
                        items.add(new Planner.Item(Catalog.EXERCISES.get(ex), 1, work + " s", rest, work));
                    }
                }
            } else {
                for (String ex : exercises) {
                    items.add(new Planner.Item(Catalog.EXERCISES.get(ex), rounds, reps, rest, 0));
                }
            }
            return new Planner.Day("", title, title, items);
        }

        /** Przyblizony czas w minutach. */
        public int minutes() {
            int perSet = work > 0 ? work : 40;
            return Math.max(1, Math.round(exercises.length * rounds * (perSet + rest) / 60f));
        }

        public boolean availableWith(List<String> equipment) {
            for (String ex : exercises) {
                if (!Catalog.EXERCISES.get(ex).availableWith(equipment)) {
                    return false;
                }
            }
            return true;
        }
    }

    public static final Program[] ALL = {
            new Program("seven", "7 minut na całe ciało", "Łatwy", "Szybki obwód bez sprzętu na każdy dzień.",
                    1, 30, "", 10, "jumping_jack", "wall_sit", "knee_pushup", "crunch", "squat_bw", "lunge_rev",
                    "plank", "run", "bridge", "side_plank"),
            new Program("abs", "Mocny brzuch", "Średni", "Brzuch i stabilizacja, dwie rundy.",
                    2, 30, "", 15, "dead_bug", "crunch", "bicycle", "leg_raise", "plank", "side_plank",
                    "mountain_climber", "hollow"),
            new Program("glutes", "Pośladki i nogi", "Łatwy", "Bez skakania i bez sprzętu.",
                    2, 40, "", 20, "bridge", "donkey_kick", "sumo_squat", "lunge_rev", "side_lunge", "squat_bw",
                    "calf_raise"),
            new Program("upper", "Góra ciała bez sprzętu", "Średni", "Klatka, barki i plecy.",
                    3, 30, "", 20, "knee_pushup", "pushup", "pike_pushup", "plank", "superman", "side_plank"),
            new Program("hiit", "Spalanie HIIT", "Trudny",
                    "Mocne interwały. Przy problemach z sercem lub stawami najpierw zapytaj lekarza.",
                    2, 30, "", 30, "jumping_jack", "run", "jump_squat", "mountain_climber", "butt_kicks", "burpee"),
            new Program("stretch", "Poranne rozciąganie", "Łatwy", "Spokojnie, bez bólu, z oddechem.",
                    1, 40, "", 10, "cat_cow", "child_pose", "cobra", "down_dog", "hip_stretch", "ham_stretch"),
            new Program("back", "Zdrowe plecy", "Łatwy", "Delikatne wzmacnianie. Przy bólu przerwij.",
                    2, 40, "", 15, "cat_cow", "birddog", "dead_bug", "bridge", "superman", "child_pose"),
            new Program("dumbbell", "Całe ciało z hantlami", "Średni", "Serie i powtórzenia z ciężarem.",
                    3, 0, "10–12", 60, "squat_goblet", "floor_press", "row_db", "rdl", "ohp", "curl",
                    "triceps_ext")};

    private Programs() {
    }
}
