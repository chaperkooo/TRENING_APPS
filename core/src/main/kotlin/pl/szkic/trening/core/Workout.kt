package pl.szkic.trening.core

import kotlin.math.max

/** Live workout state. Pure and immutable; the UI ticks it once per second. */
data class WorkoutState(
    val dayIndex: Int,
    val exerciseIndex: Int = 0,
    val set: Int = 1,
    val resting: Boolean = false,
    val restLeft: Int = 0,
    val restMax: Int = 1,
    val elapsed: Int = 0,
    val setsDone: Int = 0,
) {
    fun tick(): WorkoutState {
        if (!resting) return copy(elapsed = elapsed + 1)
        val left = restLeft - 1
        return if (left <= 0) copy(elapsed = elapsed + 1, resting = false, restLeft = 0)
        else copy(elapsed = elapsed + 1, restLeft = left)
    }

    fun skipRest(): WorkoutState = copy(resting = false, restLeft = 0)

    fun addRest(seconds: Int = 15): WorkoutState =
        copy(restLeft = restLeft + seconds, restMax = max(restMax, restLeft + seconds))

    fun progress(day: PlanDay): Float {
        val total = day.items.sumOf { it.sets }.coerceAtLeast(1)
        return setsDone.toFloat() / total
    }

    fun nextLabel(day: PlanDay): String {
        val item = day.items[exerciseIndex]
        return if (set < item.sets) "seria ${set + 1} — ${item.name}"
        else day.items.getOrNull(exerciseIndex + 1)?.name ?: "koniec treningu"
    }

    /** Marks the current set done (or skips the whole exercise when [skip]). */
    fun advance(day: PlanDay, skip: Boolean): WorkoutStep {
        val item = day.items[exerciseIndex]
        val done = setsDone + if (skip) 0 else 1
        return when {
            !skip && set < item.sets ->
                WorkoutStep.Continue(copy(setsDone = done, set = set + 1, resting = true, restLeft = item.restSeconds, restMax = item.restSeconds))
            exerciseIndex < day.items.lastIndex ->
                WorkoutStep.Continue(copy(setsDone = done, exerciseIndex = exerciseIndex + 1, set = 1, resting = !skip, restLeft = if (skip) 0 else item.restSeconds, restMax = item.restSeconds))
            else -> {
                val minutes = max(1, (elapsed / 60.0).roundToIntHalfUp())
                WorkoutStep.Finished(WorkoutSummary(dayIndex, day, minutes, done))
            }
        }
    }
}

data class WorkoutSummary(val dayIndex: Int, val day: PlanDay, val minutes: Int, val setsDone: Int) {
    val title: String get() = "${day.dayOfWeek} · ${day.name} · ${day.focus}"
}

sealed interface WorkoutStep {
    data class Continue(val state: WorkoutState) : WorkoutStep
    data class Finished(val summary: WorkoutSummary) : WorkoutStep
}
