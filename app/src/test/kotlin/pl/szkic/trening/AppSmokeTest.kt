package pl.szkic.trening

import android.os.Looper
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import pl.szkic.trening.core.ActivityLevel
import pl.szkic.trening.core.EQUIPMENT_HOME
import pl.szkic.trening.core.EQUIPMENT_OUTDOOR
import pl.szkic.trening.core.Experience
import pl.szkic.trening.core.Goal
import pl.szkic.trening.core.Location
import pl.szkic.trening.core.Profile
import pl.szkic.trening.core.Sex
import pl.szkic.trening.core.buildPlan
import java.time.Duration

/** Launches the real activity and clicks through the whole app, like a user would. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-port-xxhdpi")
class AppSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun idle(ms: Long) {
        // The compose test rule drives Dispatchers.Main (viewModelScope delays) with its own clock.
        var left = ms
        while (left > 0) {
            val step = minOf(left, 100L)
            rule.mainClock.advanceTimeBy(step)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(step))
            left -= step
        }
        rule.waitForIdle()
    }

    private fun exists(text: String) = rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun click(text: String) {
        val node = rule.onAllNodesWithText(text).onFirst()
        runCatching { node.performScrollTo() } // a node below the fold must be scrolled into view first
        node.performClick()
        idle(50)
    }

    /** Fails with a dump of the current screen, so a wrong screen is easy to diagnose. */
    private fun assertScreen(text: String) {
        if (!exists(text)) error("'$text' not on screen:\n" + rule.onRoot(useUnmergedTree = true).printToString())
    }

    private fun back() {
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        idle(50)
    }

    @Test
    fun fullFlow() {
        click("Zaczynamy")
        rule.onNodeWithText("Twoje dane").assertExists()
        click("Dalej")

        click("Użyj zdjęć przykładowych")
        click("Analizuj sylwetkę")
        idle(5_000)
        rule.onNodeWithText("Wynik analizy").assertExists()
        rule.onNodeWithText("Dalej: gdzie trenujesz").assertIsEnabled()
        click("Dalej: gdzie trenujesz")

        click("Dalej") // dom → sprzęt
        click("Dalej: cel")
        click("Ułóż mój plan")
        idle(3_000)
        rule.onNodeWithText("Twój plan").assertExists()

        // Tabs
        click("Rezultaty"); rule.onNodeWithText("Realne rezultaty").assertExists()
        click("Postępy"); assertScreen("HISTORIA TRENINGÓW")
        click("Ćwiczenia"); idle(200)
        click("Plan"); rule.onNodeWithText("Twój plan").assertExists()

        // Day → exercise details → back
        click("Dziś")
        rule.onNodeWithText("Start treningu").assertExists()
        click("Start treningu")
        click("Technika")
        assertScreen("PRACUJĄCE MIĘŚNIE")
        assertScreen("TECHNIKA")
        back()

        // Live workout until the summary screen
        var guard = 0
        while (!exists("Trening zaliczony") && guard++ < 300) {
            when {
                exists("Pomiń przerwę") -> click("Pomiń przerwę")
                exists("Seria zrobiona") -> click("Seria zrobiona")
                else -> idle(1_000)
            }
        }
        assertScreen("Trening zaliczony")
        click("Zobacz postępy")
        assertScreen("HISTORIA TRENINGÓW")
        if (exists("Brak treningów. Pierwszy czeka w planie.")) error("Workout was not saved to history")
    }

    @Test
    fun everyPlanDayHasExercises() {
        for (loc in Location.entries) for (goal in Goal.entries) for (days in 2..5) for (min in listOf(30, 45, 60)) {
            val eqSets = listOf(emptySet(), EQUIPMENT_HOME.toSet(), EQUIPMENT_OUTDOOR.toSet())
            for (eq in eqSets) {
                val p = Profile(Sex.M, 32, 180, 84.0, ActivityLevel.LIGHT, Experience.BEGINNER, days, min, loc, eq, goal)
                val plan = buildPlan(p)
                assertTrue("$loc $goal $days $min $eq", plan.days.isNotEmpty() && plan.days.all { it.items.isNotEmpty() })
            }
        }
    }
}
