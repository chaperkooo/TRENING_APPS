package pl.szkic.trening.core;

/** Stan treningu na zywo: serie, przerwy, czas. */
public final class Workout {
    public final Planner.Day day;
    public int exercise = 0, set = 1, restLeft = 0, elapsed = 0, setsDone = 0;
    public boolean finished = false;

    public Workout(Planner.Day day) {
        this.day = day;
        finished = day.items.isEmpty();
    }

    public Planner.Item current() {
        return day.items.get(exercise);
    }

    public boolean resting() {
        return restLeft > 0;
    }

    public void tick() {
        if (finished) {
            return;
        }
        elapsed++;
        if (restLeft > 0) {
            restLeft--;
        }
    }

    public void completeSet() {
        advance(false);
    }

    public void skipExercise() {
        advance(true);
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
            restLeft = item.restSeconds;
        } else if (exercise < day.items.size() - 1) {
            exercise++;
            set = 1;
            restLeft = skip ? 0 : item.restSeconds;
        } else {
            restLeft = 0;
            finished = true;
        }
    }
}
