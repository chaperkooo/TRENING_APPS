package pl.szkic.trening.core;

/** Stan treningu na zywo: serie, przerwy, odliczanie, czas. */
public final class Workout {
    /** Czas na przygotowanie przed cwiczeniem na czas, gdy nie ma przerwy. */
    public static final int PREPARE = 5;

    public final Planner.Day day;
    public int exercise = 0, set = 1, restLeft = 0, workLeft = 0, elapsed = 0, setsDone = 0;
    public boolean finished = false, paused = false;

    public Workout(Planner.Day day) {
        this.day = day;
        finished = day.items.isEmpty();
        if (!finished) {
            prepare(0);
        }
    }

    public Planner.Item current() {
        return day.items.get(exercise);
    }

    public boolean resting() {
        return restLeft > 0;
    }

    public boolean timed() {
        return !finished && current().workSeconds > 0;
    }

    /** Mija sekunda. Cwiczenia na czas koncza sie same. */
    public void tick() {
        if (finished || paused) {
            return;
        }
        elapsed++;
        if (restLeft > 0) {
            restLeft--;
        } else if (timed()) {
            workLeft--;
            if (workLeft <= 0) {
                advance(false);
            }
        }
    }

    public void completeSet() {
        advance(false);
    }

    public void skipExercise() {
        advance(true);
    }

    public void skipRest() {
        restLeft = 0;
    }

    private void prepare(int rest) {
        workLeft = current().workSeconds;
        restLeft = rest == 0 && workLeft > 0 ? PREPARE : rest;
        paused = false;
    }

    private void advance(boolean skip) {
        if (finished) {
            return;
        }
        Planner.Item item = current();
        if (!skip) {
            setsDone++;
        }
        if (!skip && set < item.sets) {
            set++;
            prepare(item.restSeconds);
        } else if (exercise < day.items.size() - 1) {
            exercise++;
            set = 1;
            prepare(skip ? 0 : item.restSeconds);
        } else {
            restLeft = 0;
            finished = true;
        }
    }
}
