package pl.szkic.trening.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import pl.szkic.trening.data.AppViewModel
import pl.szkic.trening.data.ExerciseFrom
import pl.szkic.trening.data.Screen
import pl.szkic.trening.data.Tab
import pl.szkic.trening.ui.components.IconBtn
import pl.szkic.trening.ui.components.Icons
import pl.szkic.trening.ui.components.T
import pl.szkic.trening.ui.screens.AnalysisScreen
import pl.szkic.trening.ui.screens.DayScreen
import pl.szkic.trening.ui.screens.DoneScreen
import pl.szkic.trening.ui.screens.EquipmentScreen
import pl.szkic.trening.ui.screens.ExerciseScreen
import pl.szkic.trening.ui.screens.GeneratingScreen
import pl.szkic.trening.ui.screens.GoalScreen
import pl.szkic.trening.ui.screens.LibraryTab
import pl.szkic.trening.ui.screens.LocationScreen
import pl.szkic.trening.ui.screens.PhotosScreen
import pl.szkic.trening.ui.screens.PlanTab
import pl.szkic.trening.ui.screens.ProfileScreen
import pl.szkic.trening.ui.screens.ProgressTab
import pl.szkic.trening.ui.screens.ResultsTab
import pl.szkic.trening.ui.screens.WelcomeScreen
import pl.szkic.trening.ui.screens.WorkoutScreen
import pl.szkic.trening.ui.theme.Ink
import pl.szkic.trening.ui.theme.body

private val STEP = mapOf(Screen.Profile to 1, Screen.Photos to 2, Screen.Analysis to 2, Screen.Location to 3, Screen.Equipment to 4, Screen.Goal to 5)

@Composable
fun SzkicApp(vm: AppViewModel) {
    val s = vm.state
    BackHandler(enabled = s.screen != Screen.Welcome && !(s.screen == Screen.Main && s.tab == Tab.Plan)) { vm.back() }

    Column(Modifier.fillMaxSize().background(Ink.bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
        val step = STEP[s.screen] ?: 0
        if (step > 0) StepHeader(step) { vm.back() }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize()) {
                when (s.screen) {
                    Screen.Welcome -> WelcomeScreen(vm)
                    Screen.Profile -> ProfileScreen(vm)
                    Screen.Photos -> PhotosScreen(vm)
                    Screen.Analysis -> AnalysisScreen(vm)
                    Screen.Location -> LocationScreen(vm)
                    Screen.Equipment -> EquipmentScreen(vm)
                    Screen.Goal -> GoalScreen(vm)
                    Screen.Generating -> GeneratingScreen(vm)
                    Screen.Main -> when (s.tab) {
                        Tab.Plan -> PlanTab(vm)
                        Tab.Library -> LibraryTab(vm)
                        Tab.Results -> ResultsTab(vm)
                        Tab.Progress -> ProgressTab(vm)
                    }
                    Screen.Day -> DayScreen(vm)
                    Screen.Exercise -> ExerciseScreen(vm)
                    Screen.Workout -> if (s.workout != null) WorkoutScreen(vm)
                    Screen.Done -> if (s.last != null) DoneScreen(vm)
                }
            }
        }

        if (s.screen == Screen.Main || (s.screen == Screen.Exercise && s.exerciseFrom == ExerciseFrom.Library)) TabBar(s.tab) { vm.goTab(it) }
    }
}

@Composable
private fun StepHeader(step: Int, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBtn(Icons.ChevronLeft, onBack, "Wstecz")
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { i -> Box(Modifier.weight(1f).height(3.dp).background(if (i <= step) Ink.accent else Ink.neutral300)) }
        }
        T("KROK $step/5", body(12.sp, Ink.muted, lineHeight = 1.3f).copy(letterSpacing = 0.08.em), Modifier.width(56.dp), align = TextAlign.End)
    }
}

@Composable
private fun TabBar(current: Tab, onSelect: (Tab) -> Unit) {
    val tabs: List<Triple<Tab, String, ImageVector>> = listOf(
        Triple(Tab.Plan, "Plan", Icons.Calendar),
        Triple(Tab.Library, "Ćwiczenia", Icons.Dumbbell),
        Triple(Tab.Results, "Rezultaty", Icons.TrendingUp),
        Triple(Tab.Progress, "Postępy", Icons.Activity),
    )
    Row(
        Modifier.fillMaxWidth()
            .drawWithContent { drawContent(); drawLine(Ink.divider, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        tabs.forEach { (tab, label, icon) ->
            val color = if (tab == current) Ink.accent else Ink.text
            Column(
                Modifier.weight(1f).heightIn(min = 52.dp).clickable(role = Role.Tab) { onSelect(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) {
                Icon(icon, null, Modifier.size(22.dp), tint = color)
                T(label, body(12.sp, color, lineHeight = 1.3f))
            }
        }
    }
}
