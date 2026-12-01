package pl.szkic.trening.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CoreTest {
    private val default = Profile()

    @Test fun formatsLikePolishLocale() {
        assertEquals("25,9", fmt(25.926))
        assertEquals("2450", fmt(2450.0, 0))
        assertEquals("12 345", fmt(12345.0, 0))
        assertEquals("3", fmt(3.0))
        assertEquals("1:05", mmss(65))
    }

    @Test fun catalogueHas18ExercisesWithMedia() {
        assertEquals(18, EXERCISES.size)
        EXERCISES.values.forEach { ex ->
            assertTrue(ex.activations.all { it.muscle in MUSCLES }, ex.id)
            assertTrue(ex.primary.isNotEmpty(), ex.id)
        }
    }

    @Test fun equipmentFiltering() {
        assertTrue(EXERCISES.getValue("pushup").isAvailableWith(emptyList()))
        assertFalse(EXERCISES.getValue("bench").isAvailableWith(listOf("Hantle")))
        assertTrue(EXERCISES.getValue("bench").isAvailableWith(listOf("Hantle", "Ławka")))
        // default home kit: Hantle, Gumy oporowe, Mata, Drążek
        assertEquals(14, default.availableExercises.size)
        assertEquals(18, default.copy(location = Location.GYM).availableExercises.size)
    }

    @Test fun defaultPlanMatchesPrototype() {
        val plan = buildPlan(default)
        assertEquals(listOf("Pn", "Śr", "Pt"), plan.days.map { it.dayOfWeek })
        val a = plan.days[0]
        assertEquals("Nogi + wypychanie", a.focus)
        assertEquals(listOf("squat_goblet", "pushup", "rdl", "ohp", "plank"), a.items.map { it.exerciseId })
        assertEquals("3 × 12–15 · przerwa 45 s", a.items[0].prescription)
        assertEquals("40 s", a.items[4].reps)
        assertEquals(listOf("pullup", "rdl", "split", "row_db", "birddog"), plan.days[1].items.map { it.exerciseId })
    }

    @Test fun strengthPlanHasNoConditioningAndConditionPutsItFirst() {
        val str = buildPlan(default.copy(goal = Goal.STRENGTH, minutesPerSession = 60))
        assertTrue(str.days.flatMap { it.items }.none { EXERCISES.getValue(it.exerciseId).cardio })
        val cond = buildPlan(default.copy(goal = Goal.CONDITION))
        assertEquals("run", cond.days[0].items[0].exerciseId)
        assertEquals(6, cond.days[0].items[0].sets)
    }

    @Test fun bodyAnalysis() {
        val a = analyzeBody(default)
        assertEquals("25,9", fmt(a.bmi))
        assertEquals("nadwaga", a.bmiNote)
        // BMR = 840 + 1125 - 160 + 5 = 1810; TDEE = 2488.75 → 2500
        assertEquals(1810.0, a.bmr)
        assertEquals(2500, a.tdeeRounded)
        assertEquals(2100, a.targetKcal)
        assertEquals(151, a.proteinGrams)
    }

    @Test fun fatForecast() {
        val f = forecast(default, 12)
        // lo = 0.004*84*0.85*12 = 3.4272, hi = 6.8544
        assertEquals("−3,4–6,9 kg", f.main)
        assertEquals("Masa ciała", f.metric)
        assertEquals(13, f.upper.size)
        assertEquals(304f, f.markerX)
        assertTrue(f.milestones.all { it.reached })
        assertTrue(f.assumptions.contains("dieta −400 kcal/dzień"))
        val f4 = forecast(default, 4)
        assertEquals(listOf(true, true, false, false), f4.milestones.map { it.reached })
    }

    @Test fun workoutFlow() {
        val day = PlanDay("Pn", "Dzień A", "Test", listOf(PlanItem("pushup", "Pompki", 2, "10", 30), PlanItem("plank", "Deska", 1, "40 s", 30)))
        var s = WorkoutState(0)
        s = (s.advance(day, false) as WorkoutStep.Continue).state
        assertTrue(s.resting); assertEquals(2, s.set); assertEquals(30, s.restLeft)
        repeat(30) { s = s.tick() }
        assertFalse(s.resting)
        s = (s.advance(day, false) as WorkoutStep.Continue).state
        assertEquals(1, s.exerciseIndex); assertTrue(s.resting)
        s = s.skipRest().addRest()
        assertEquals(15, s.restLeft)
        val fin = s.advance(day, false)
        assertIs<WorkoutStep.Finished>(fin)
        assertEquals(3, fin.summary.setsDone)
        assertEquals(1, fin.summary.minutes)
    }

    @Test fun weightChartBandOnlyForFatLoss() {
        assertEquals(26, weightChart(default, listOf(83.0)).targetBand.size)
        assertTrue(weightChart(default.copy(goal = Goal.MASS), emptyList()).targetBand.isEmpty())
    }

    @Test fun exportIsValidLookingJson() {
        val json = exportExerciseDb("2026-12-01T00:00:00Z")
        assertTrue(json.startsWith("{\"zapisano\""))
        assertEquals(18, Regex("\"sprzet\"").findAll(json).count())
    }
}
