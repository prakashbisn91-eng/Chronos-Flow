package com.chronosflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chronosflow.app.data.ChronosRepository
import com.chronosflow.app.model.HabitItem
import com.chronosflow.app.model.PriorityLevel
import com.chronosflow.app.model.RoutineTemplates
import com.chronosflow.app.model.TaskCategory
import com.chronosflow.app.model.TaskItem
import com.chronosflow.app.ui.components.AddEditTaskDialog
import com.chronosflow.app.ui.screens.AnalyticsScreen
import com.chronosflow.app.ui.screens.DashboardScreen
import com.chronosflow.app.ui.screens.FocusScreen
import com.chronosflow.app.ui.screens.RoutinesScreen
import com.chronosflow.app.ui.screens.SettingsScreen
import com.chronosflow.app.ui.screens.TasksScreen
import com.chronosflow.app.ui.theme.ChronosFlowTheme
import com.chronosflow.app.utils.FocusAudioEngine
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ChronosRepository(applicationContext)
        setContent {
            ChronosFlowAppRoot(repo)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronosFlowAppRoot(repo: ChronosRepository) {
    var state by remember { mutableStateOf(repo.loadState()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var activeFocusTask by remember { mutableStateOf<TaskItem?>(null) }

    fun updateState(newState: com.chronosflow.app.model.ChronosState) {
        state = newState
        repo.saveState(newState)
    }

    val todayIdx = remember {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 6 else dow - 2
    }

    ChronosFlowTheme(
        darkTheme = state.settings.darkMode,
        accent = state.settings.accent
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("ChronosFlow Pro", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(
                                text = if (showSettings) "Settings & Data Vault" else "Daily Task & Routine OS",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSettings = !showSettings }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = if (showSettings) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                if (!showSettings && (selectedTab == 0 || selectedTab == 1)) {
                    FloatingActionButton(
                        onClick = {
                            editingTask = null
                            showTaskDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New Task")
                    }
                }
            },
            bottomBar = {
                NavigationBar {
                    val navItems = listOf(
                        "Today" to Icons.Rounded.Home,
                        "Tasks" to Icons.Rounded.CheckCircle,
                        "Routines" to Icons.Rounded.Repeat,
                        "Focus" to Icons.Rounded.Timer,
                        "Stats" to Icons.Rounded.BarChart
                    )
                    navItems.forEachIndexed { idx, (label, icon) ->
                        NavigationBarItem(
                            selected = !showSettings && selectedTab == idx,
                            onClick = {
                                showSettings = false
                                selectedTab = idx
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showSettings) {
                    SettingsScreen(
                        state = state,
                        onUpdateSettings = { updateState(state.copy(settings = it)) },
                        onExportJson = { repo.exportJson(state) },
                        onImportJson = { raw ->
                            val res = repo.importJson(raw)
                            res.onSuccess { state = it }.isSuccess
                        },
                        onRestoreDemo = { updateState(RoutineTemplates.defaultState().copy(settings = state.settings)) },
                        onClearAll = { updateState(state.copy(tasks = emptyList(), habits = emptyList(), focusMinutesToday = 0, focusSessionsToday = 0)) }
                    )
                } else {
                    when (selectedTab) {
                        0 -> DashboardScreen(
                            state = state,
                            onQuickAdd = { title ->
                                val item = TaskItem(
                                    id = "task_${System.currentTimeMillis()}",
                                    title = title,
                                    time24 = "09:00",
                                    durationMinutes = 30,
                                    priority = PriorityLevel.MEDIUM,
                                    category = TaskCategory.STUDY
                                )
                                updateState(state.copy(tasks = state.tasks + item))
                            },
                            onToggleTask = { id ->
                                val updated = state.tasks.map {
                                    if (it.id == id) {
                                        if (!it.done) FocusAudioEngine.playChime(state.settings.soundChimes)
                                        it.copy(done = !it.done)
                                    } else it
                                }
                                updateState(state.copy(tasks = updated))
                            },
                            onToggleSubtask = { taskId, subIdx ->
                                val updated = state.tasks.map { t ->
                                    if (t.id == taskId) {
                                        val subs = t.subtasks.mapIndexed { i, s -> if (i == subIdx) s.copy(done = !s.done) else s }
                                        t.copy(subtasks = subs)
                                    } else t
                                }
                                updateState(state.copy(tasks = updated))
                            },
                            onFocusTask = { t ->
                                activeFocusTask = t
                                selectedTab = 3
                            },
                            onEditTask = { t ->
                                editingTask = t
                                showTaskDialog = true
                            },
                            onDeleteTask = { id ->
                                updateState(state.copy(tasks = state.tasks.filterNot { it.id == id }))
                            },
                            onToggleHabitToday = { hId ->
                                val updated = state.habits.map { h ->
                                    if (h.id == hId) {
                                        val days = h.days.toMutableList()
                                        if (todayIdx in days.indices) {
                                            days[todayIdx] = !days[todayIdx]
                                            if (days[todayIdx]) FocusAudioEngine.playChime(state.settings.soundChimes)
                                        }
                                        h.copy(days = days)
                                    } else h
                                }
                                updateState(state.copy(habits = updated))
                            }
                        )

                        1 -> TasksScreen(
                            state = state,
                            onToggleTask = { id ->
                                val updated = state.tasks.map {
                                    if (it.id == id) {
                                        if (!it.done) FocusAudioEngine.playChime(state.settings.soundChimes)
                                        it.copy(done = !it.done)
                                    } else it
                                }
                                updateState(state.copy(tasks = updated))
                            },
                            onToggleSubtask = { taskId, subIdx ->
                                val updated = state.tasks.map { t ->
                                    if (t.id == taskId) {
                                        val subs = t.subtasks.mapIndexed { i, s -> if (i == subIdx) s.copy(done = !s.done) else s }
                                        t.copy(subtasks = subs)
                                    } else t
                                }
                                updateState(state.copy(tasks = updated))
                            },
                            onFocusTask = { t ->
                                activeFocusTask = t
                                selectedTab = 3
                            },
                            onEditTask = { t ->
                                editingTask = t
                                showTaskDialog = true
                            },
                            onDeleteTask = { id ->
                                updateState(state.copy(tasks = state.tasks.filterNot { it.id == id }))
                            }
                        )

                        2 -> RoutinesScreen(
                            state = state,
                            onLoadTemplate = { key ->
                                val list = when (key) {
                                    "deepwork" -> RoutineTemplates.deepWorkPro()
                                    "balanced" -> RoutineTemplates.balancedLife()
                                    else -> RoutineTemplates.studentPro()
                                }
                                updateState(state.copy(tasks = list))
                            },
                            onToggleHabitDay = { hId, dayIdx ->
                                val updated = state.habits.map { h ->
                                    if (h.id == hId) {
                                        val days = h.days.toMutableList()
                                        if (dayIdx in days.indices) {
                                            days[dayIdx] = !days[dayIdx]
                                            if (days[dayIdx]) FocusAudioEngine.playChime(state.settings.soundChimes)
                                        }
                                        h.copy(days = days)
                                    } else h
                                }
                                updateState(state.copy(habits = updated))
                            },
                            onAddHabit = { name ->
                                val h = HabitItem("hb_${System.currentTimeMillis()}", name, List(7) { false })
                                updateState(state.copy(habits = state.habits + h))
                            },
                            onDeleteHabit = { hId ->
                                updateState(state.copy(habits = state.habits.filterNot { it.id == hId }))
                            }
                        )

                        3 -> FocusScreen(
                            state = state,
                            activeTask = activeFocusTask,
                            onCompleteSession = { mins ->
                                FocusAudioEngine.playChime(state.settings.soundChimes)
                                updateState(
                                    state.copy(
                                        focusMinutesToday = state.focusMinutesToday + mins,
                                        focusSessionsToday = state.focusSessionsToday + 1
                                    )
                                )
                            }
                        )

                        4 -> AnalyticsScreen(state = state)
                    }
                }
            }
        }

        if (showTaskDialog) {
            AddEditTaskDialog(
                initialTask = editingTask,
                onDismiss = { showTaskDialog = false },
                onSave = { saved ->
                    val exists = state.tasks.any { it.id == saved.id }
                    val newList = if (exists) {
                        state.tasks.map { if (it.id == saved.id) saved else it }
                    } else {
                        state.tasks + saved
                    }
                    updateState(state.copy(tasks = newList))
                    showTaskDialog = false
                }
            )
        }
    }
}
