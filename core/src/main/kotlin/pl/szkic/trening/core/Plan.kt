package pl.szkic.trening.core

data class PlanItem(
    val exerciseId: String,
    val name: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
) {
    /** "3 × 12–15 · przerwa 45 s" */
    val prescription: String get() = "$sets × $reps · przerwa $restSeconds s"
}

data class PlanDay(
    val dayOfWeek: String,
    /** "Dzień A" */
    val name: String,
    val focus: String,
    val items: List<PlanItem>,
) {
    val letter: String get() = name.removePrefix("Dzień ")
}

data class WeekPlan(val days: List<PlanDay>)

private data class GoalParams(val sets: Int, val reps: String, val rest: Int, val timedWork: String)

private fun params(goal: Goal) = when (goal) {
    Goal.FAT -> GoalParams(3, "12–15", 45, "40 s")
    Goal.MASS -> GoalParams(4, "8–12", 90, "45 s")
    Goal.STRENGTH -> GoalParams(5, "4–6", 150, "30 s")
    Goal.CONDITION -> GoalParams(3, "15–20", 30, "45 s")
    Goal.RECOMP -> GoalParams(3, "10–12", 60, "40 s")
    Goal.MOBILITY -> GoalParams(2, "8–10 powoli", 30, "30 s")
}

/** Movement slots → exercise candidates in order of preference. */
private val SLOTS: Map<String, List<String>> = mapOf(
    "squat" to listOf("squat_goblet", "split", "squat_bw"),
    "legs2" to listOf("split", "squat_bw", "bridge"),
    "push" to listOf("bench", "pushup"),
    "push2" to listOf("ohp", "pushup"),
    "pull" to listOf("pullup", "row_db", "trxrow", "superman"),
    "pull2" to listOf("row_db", "trxrow", "superman", "pullup"),
    "hinge" to listOf("rdl", "swing", "bridge"),
    "hinge2" to listOf("swing", "bridge", "rdl"),
    "core" to listOf("plank", "birddog"),
    "core2" to listOf("birddog", "plank"),
    "cond" to listOf("cardio", "rope", "run"),
)

private val TEMPLATES_MOBILITY = listOf(
    "Mobilność i stabilizacja" to listOf("core2", "hinge2", "legs2", "pull2", "core", "squat"),
    "Kręgosłup i biodra" to listOf("core2", "legs2", "pull2", "hinge2", "core", "squat"),
    "Mobilność całego ciała" to listOf("core2", "squat", "hinge2", "pull2", "core", "legs2"),
)

private val TEMPLATES_DEFAULT = listOf(
    "Nogi + wypychanie" to listOf("squat", "push", "hinge", "push2", "core", "cond"),
    "Plecy + tył ciała" to listOf("pull", "hinge", "legs2", "pull2", "core2", "cond"),
    "Całe ciało" to listOf("squat", "pull", "push", "hinge2", "core", "cond"),
)

fun buildPlan(profile: Profile): WeekPlan {
    val eq = profile.effectiveEquipment
    val goal = profile.goal
    val p = params(goal)
    val perDay = when (profile.minutesPerSession) { 30 -> 4; 45 -> 5; 60 -> 6; else -> 5 }
    val templates = if (goal == Goal.MOBILITY) TEMPLATES_MOBILITY else TEMPLATES_DEFAULT
    val noCond = goal == Goal.MASS || goal == Goal.STRENGTH
    val dows = TRAINING_DAYS[profile.daysPerWeek] ?: TRAINING_DAYS.getValue(3)

    val days = dows.mapIndexed { i, dow ->
        val key = "ABC"[i % 3]
        val (focus, slotList) = templates[i % 3]
        var slots = slotList.filterNot { noCond && it == "cond" }
        if (goal == Goal.CONDITION && "cond" in slots) slots = listOf("cond") + slots.filter { it != "cond" }
        slots = slots.take(perDay)

        val used = mutableSetOf<String>()
        val items = slots.mapNotNull { slot ->
            val id = SLOTS.getValue(slot).firstOrNull { EXERCISES.getValue(it).isAvailableWith(eq) && it !in used }
                ?: return@mapNotNull null
            used += id
            val ex = EXERCISES.getValue(id)
            PlanItem(
                exerciseId = id,
                name = ex.name,
                sets = if (ex.cardio) 6 else p.sets,
                reps = when { ex.cardio -> "30 s / 30 s"; ex.timed -> p.timedWork; else -> p.reps },
                restSeconds = if (ex.cardio) 30 else p.rest,
            )
        }
        PlanDay(dow, "Dzień $key", focus, items)
    }
    return WeekPlan(days)
}
