package pl.szkic.trening.data

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import pl.szkic.trening.core.ActivityLevel
import pl.szkic.trening.core.EQUIPMENT_OUTDOOR
import pl.szkic.trening.core.EXERCISES
import pl.szkic.trening.core.EXERCISE_DB_KEY
import pl.szkic.trening.core.Experience
import pl.szkic.trening.core.Goal
import pl.szkic.trening.core.Location
import pl.szkic.trening.core.Profile
import pl.szkic.trening.core.Sex
import pl.szkic.trening.core.WeekPlan
import pl.szkic.trening.core.WorkoutState
import pl.szkic.trening.core.WorkoutStep
import pl.szkic.trening.core.WorkoutSummary
import pl.szkic.trening.core.buildPlan
import pl.szkic.trening.core.exportExerciseDb
import java.time.Instant
import kotlin.math.roundToInt

enum class Screen { Welcome, Profile, Photos, Analysis, Location, Equipment, Goal, Generating, Main, Day, Exercise, Workout, Done }
enum class Tab { Plan, Library, Results, Progress }
enum class ExerciseFrom { Day, Library, Workout }

/** A body photo: either a real camera capture or the "use sample photos" placeholder. */
sealed interface Photo {
    data object Demo : Photo
    data class Captured(val bitmap: ImageBitmap) : Photo
}

data class HistoryEntry(val date: String, val name: String, val meta: String)

data class UiState(
    val screen: Screen = Screen.Welcome,
    val tab: Tab = Tab.Plan,
    val sex: Sex = Sex.M,
    val age: String = "32",
    val height: String = "180",
    val weight: String = "84",
    val activity: ActivityLevel = ActivityLevel.LIGHT,
    val experience: Experience = Experience.BEGINNER,
    val days: Int = 3,
    val minutes: Int = 45,
    val front: Photo? = null,
    val side: Photo? = null,
    val scanPct: Int = 0,
    val location: Location = Location.HOME,
    val equipment: Set<String> = setOf("Hantle", "Gumy oporowe", "Mata", "Drążek"),
    val goal: Goal = Goal.FAT,
    val exerciseId: String? = null,
    val exerciseFrom: ExerciseFrom? = null,
    val dayIndex: Int = 0,
    val workout: WorkoutState? = null,
    val history: List<HistoryEntry> = emptyList(),
    val weights: List<Double> = emptyList(),
    val weightInput: String = "",
    val horizon: Int = 12,
    val doneDays: Set<Int> = emptySet(),
    val last: WorkoutSummary? = null,
    val genPct: Int = 0,
    val openMuscle: String? = null,
    val dbCount: Int = EXERCISES.size,
) {
    private fun num(s: String) = s.replace(',', '.').toDoubleOrNull()

    val profileValid: Boolean get() = Profile.isValid(num(age), num(height), num(weight))

    val profile: Profile
        get() = Profile(
            sex = sex,
            age = num(age)?.roundToInt() ?: 32,
            heightCm = num(height)?.roundToInt() ?: 180,
            weightKg = num(weight) ?: 84.0,
            activity = activity,
            experience = experience,
            daysPerWeek = days,
            minutesPerSession = minutes,
            location = location,
            equipment = equipment,
            goal = goal,
        )

    val plan: WeekPlan get() = buildPlan(profile)
    val scanning: Boolean get() = screen == Screen.Analysis && scanPct < 100
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    var state by mutableStateOf(UiState())
        private set

    private var scanJob: Job? = null
    private var genJob: Job? = null

    init {
        saveExerciseDb(app)
        // 1 s workout clock (the design's setInterval tick)
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val w = state.workout
                if (w != null && state.screen == Screen.Workout) state = state.copy(workout = w.tick())
            }
        }
    }

    /** Writes the full exercise catalogue (names, equipment, muscles, media) to app storage. */
    private fun saveExerciseDb(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                context.getSharedPreferences("szkic", Context.MODE_PRIVATE).edit()
                    .putString(EXERCISE_DB_KEY, exportExerciseDb(Instant.now().toString()))
                    .apply()
            }
        }
    }

    fun update(transform: UiState.() -> UiState) { state = state.transform() }

    fun go(screen: Screen) = update { copy(screen = screen) }
    fun goTab(tab: Tab) = update { copy(screen = Screen.Main, tab = tab) }

    /** Back navigation — mirrors the prototype's backMap plus the in-app back arrows. */
    fun back(): Boolean {
        val s = state
        val target = when (s.screen) {
            Screen.Welcome -> return false
            Screen.Profile -> Screen.Welcome
            Screen.Photos -> Screen.Profile
            Screen.Analysis -> Screen.Photos
            Screen.Location -> Screen.Analysis
            Screen.Equipment -> Screen.Location
            Screen.Goal -> if (s.location == Location.GYM) Screen.Location else Screen.Equipment
            Screen.Generating -> return true
            Screen.Main -> if (s.tab != Tab.Plan) { goTab(Tab.Plan); return true } else return false
            Screen.Day, Screen.Done -> Screen.Main
            Screen.Exercise -> when (s.exerciseFrom) { ExerciseFrom.Day -> Screen.Day; ExerciseFrom.Workout -> Screen.Workout; else -> Screen.Main }
            Screen.Workout -> { quitWorkout(); return true }
        }
        go(target)
        return true
    }

    fun setPhoto(front: Boolean, bitmap: Bitmap) {
        val p = Photo.Captured(bitmap.asImageBitmap())
        update { if (front) copy(front = p) else copy(side = p) }
    }

    fun useDemoPhotos() = update { copy(front = front ?: Photo.Demo, side = side ?: Photo.Demo) }

    fun startScan() {
        scanJob?.cancel()
        update { copy(screen = Screen.Analysis, scanPct = 0) }
        scanJob = viewModelScope.launch {
            while (state.scanPct < 100) {
                delay(60)
                update { copy(scanPct = minOf(100, scanPct + 2)) }
            }
        }
    }

    fun afterLocation() = update {
        copy(
            screen = if (location == Location.GYM) Screen.Goal else Screen.Equipment,
            equipment = if (location == Location.OUTDOOR) equipment.filter { it in EQUIPMENT_OUTDOOR }.toSet() else equipment,
        )
    }

    fun toggleEquipment(item: String) = update { copy(equipment = if (item in equipment) equipment - item else equipment + item) }

    fun generate() {
        genJob?.cancel()
        update { copy(screen = Screen.Generating, genPct = 0) }
        genJob = viewModelScope.launch {
            while (true) {
                delay(70)
                val p = state.genPct + 5
                if (p >= 100) { update { copy(screen = Screen.Main, tab = Tab.Plan, genPct = 100) }; break }
                update { copy(genPct = p) }
            }
        }
    }

    fun openExercise(id: String, from: ExerciseFrom) = update { copy(screen = Screen.Exercise, exerciseId = id, exerciseFrom = from) }

    fun startWorkout(dayIndex: Int) = update { copy(screen = Screen.Workout, dayIndex = dayIndex, workout = WorkoutState(dayIndex)) }

    fun quitWorkout() = update { copy(screen = Screen.Day, workout = null) }

    fun advance(skip: Boolean) {
        val s = state
        val w = s.workout ?: return
        val day = s.plan.days[w.dayIndex]
        when (val step = w.advance(day, skip)) {
            is WorkoutStep.Continue -> update { copy(workout = step.state) }
            is WorkoutStep.Finished -> {
                val sum = step.summary
                update {
                    copy(
                        screen = Screen.Done,
                        workout = null,
                        doneDays = doneDays + sum.dayIndex,
                        history = listOf(HistoryEntry("Dziś", day.name, "${sum.minutes} min · ${sum.setsDone} serii")) + history,
                        last = sum,
                    )
                }
            }
        }
    }

    fun skipRest() = update { copy(workout = workout?.skipRest()) }
    fun addRest() = update { copy(workout = workout?.addRest()) }

    fun addWeight() {
        val v = state.weightInput.replace(',', '.').toDoubleOrNull() ?: return
        if (v > 30 && v < 300) update { copy(weights = weights + v, weightInput = "") }
    }
}
