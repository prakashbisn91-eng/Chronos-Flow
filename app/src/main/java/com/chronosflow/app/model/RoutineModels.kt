package com.chronosflow.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class PriorityLevel(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

@Serializable
enum class TaskCategory(val label: String) {
    STUDY("Study"),
    WORK("Work"),
    HEALTH("Health"),
    DEEP_WORK("Deep Work"),
    PERSONAL("Personal")
}

@Serializable
enum class AccentStyle(val label: String) {
    COSMIC("Cosmic"),
    EMERALD("Emerald"),
    AMBER("Amber"),
    ROSE("Rose")
}

enum class RoutineBlock(val title: String, val rangeLabel: String) {
    MORNING("Morning Routine", "05:00 - 11:59"),
    AFTERNOON("Afternoon Execution", "12:00 - 16:59"),
    EVENING("Evening Recharge", "17:00 - 19:59"),
    NIGHT("Night Wind-Down", "20:00 - 23:59")
}

@Serializable
data class SubTask(
    val text: String,
    val done: Boolean = false
)

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val time24: String = "09:00",
    val durationMinutes: Int = 30,
    val priority: PriorityLevel = PriorityLevel.MEDIUM,
    val category: TaskCategory = TaskCategory.STUDY,
    val done: Boolean = false,
    val subtasks: List<SubTask> = emptyList()
)

@Serializable
data class HabitItem(
    val id: String,
    val name: String,
    val days: List<Boolean> = List(7) { false }
)

@Serializable
data class DayMetric(
    val dayLabel: String,
    val completedTasks: Int,
    val focusMinutes: Int
)

@Serializable
data class AppSettings(
    val darkMode: Boolean = true,
    val accent: AccentStyle = AccentStyle.COSMIC,
    val hindiLabels: Boolean = false,
    val soundChimes: Boolean = true
)

@Serializable
data class ChronosState(
    val tasks: List<TaskItem> = emptyList(),
    val habits: List<HabitItem> = emptyList(),
    val focusMinutesToday: Int = 45,
    val focusSessionsToday: Int = 2,
    val streakDays: Int = 5,
    val weeklyHistory: List<DayMetric> = defaultWeeklyHistory(),
    val settings: AppSettings = AppSettings()
)

fun classifyRoutineBlock(time24: String): RoutineBlock {
    val hour = time24.substringBefore(":").toIntOrNull() ?: 9
    return when {
        hour < 12 -> RoutineBlock.MORNING
        hour < 17 -> RoutineBlock.AFTERNOON
        hour < 20 -> RoutineBlock.EVENING
        else -> RoutineBlock.NIGHT
    }
}

fun formatTime12Hour(time24: String): String {
    val parts = time24.split(":")
    val h24 = parts.getOrNull(0)?.toIntOrNull() ?: 9
    val min = parts.getOrNull(1)?.padStart(2, '0') ?: "00"
    val suffix = if (h24 >= 12) "PM" else "AM"
    val h12 = if (h24 % 12 == 0) 12 else h24 % 12
    return "$h12:$min $suffix"
}

fun computeProductivityScore(
    tasksDone: Int,
    tasksTotal: Int,
    habitsDoneToday: Int,
    habitsTotal: Int,
    focusMinutesToday: Int
): Int {
    val taskPct = if (tasksTotal == 0) 0.0 else (tasksDone.toDouble() / tasksTotal) * 100.0
    val habitPct = if (habitsTotal == 0) 0.0 else (habitsDoneToday.toDouble() / habitsTotal) * 100.0
    val focusPct = ((focusMinutesToday.toDouble() / 90.0) * 100.0).coerceAtMost(100.0)
    return (taskPct * 0.55 + habitPct * 0.25 + focusPct * 0.20).toInt().coerceIn(0, 100)
}

fun defaultWeeklyHistory(): List<DayMetric> = listOf(
    DayMetric("Mon", 5, 60),
    DayMetric("Tue", 6, 75),
    DayMetric("Wed", 4, 45),
    DayMetric("Thu", 7, 90),
    DayMetric("Fri", 5, 60),
    DayMetric("Sat", 6, 80),
    DayMetric("Today", 2, 45)
)

object RoutineTemplates {
    fun studentPro(): List<TaskItem> = listOf(
        TaskItem(
            id = "st_1",
            title = "Wake Up, Hydrate & 15m Sunlight Walk",
            time24 = "06:00",
            durationMinutes = 30,
            priority = PriorityLevel.MEDIUM,
            category = TaskCategory.HEALTH,
            done = true,
            subtasks = listOf(SubTask("Drink 500ml water", true), SubTask("15m brisk walk", true))
        ),
        TaskItem(
            id = "st_2",
            title = "Deep Study Session — Core Subject Notes",
            time24 = "07:30",
            durationMinutes = 90,
            priority = PriorityLevel.HIGH,
            category = TaskCategory.STUDY,
            done = true,
            subtasks = listOf(SubTask("Revise yesterday summary", true), SubTask("Solve 15 MCQs", true))
        ),
        TaskItem(
            id = "st_3",
            title = "English Vocabulary & Speaking Drill",
            time24 = "10:30",
            durationMinutes = 30,
            priority = PriorityLevel.HIGH,
            category = TaskCategory.STUDY,
            done = false,
            subtasks = listOf(SubTask("Learn 10 new words", false), SubTask("5m mirror speaking", false))
        ),
        TaskItem(
            id = "st_4",
            title = "Timed Mock Test & Error Review",
            time24 = "14:30",
            durationMinutes = 60,
            priority = PriorityLevel.HIGH,
            category = TaskCategory.DEEP_WORK,
            done = false
        ),
        TaskItem(
            id = "st_5",
            title = "Evening Workout & Mobility Stretch",
            time24 = "17:30",
            durationMinutes = 45,
            priority = PriorityLevel.MEDIUM,
            category = TaskCategory.HEALTH,
            done = false
        ),
        TaskItem(
            id = "st_6",
            title = "Night Revision & Plan Tomorrow Top 3",
            time24 = "21:00",
            durationMinutes = 30,
            priority = PriorityLevel.LOW,
            category = TaskCategory.PERSONAL,
            done = false
        )
    )

    fun deepWorkPro(): List<TaskItem> = listOf(
        TaskItem("dw_1", "Zero-Phone Coffee & Daily Goal Review", "06:30", 30, PriorityLevel.MEDIUM, TaskCategory.PERSONAL, true),
        TaskItem("dw_2", "Deep Work Sprint #1 (No Distractions)", "08:00", 90, PriorityLevel.HIGH, TaskCategory.DEEP_WORK, false),
        TaskItem("dw_3", "Messages, Emails & Admin Batch", "11:30", 30, PriorityLevel.LOW, TaskCategory.WORK, false),
        TaskItem("dw_4", "Deep Work Sprint #2 (Creative Output)", "14:00", 90, PriorityLevel.HIGH, TaskCategory.WORK, false),
        TaskItem("dw_5", "Strength Training & Cardio", "18:00", 45, PriorityLevel.MEDIUM, TaskCategory.HEALTH, false),
        TaskItem("dw_6", "Shutdown Ritual & 20m Reading", "21:30", 30, PriorityLevel.LOW, TaskCategory.PERSONAL, false)
    )

    fun balancedLife(): List<TaskItem> = listOf(
        TaskItem("bl_1", "Morning Run & Cold Shower", "06:00", 45, PriorityLevel.HIGH, TaskCategory.HEALTH, true),
        TaskItem("bl_2", "High-Protein Breakfast & Hydration", "07:15", 30, PriorityLevel.MEDIUM, TaskCategory.HEALTH, true),
        TaskItem("bl_3", "Priority Focus Block", "09:30", 60, PriorityLevel.HIGH, TaskCategory.WORK, false),
        TaskItem("bl_4", "Afternoon Skill Learning", "15:00", 45, PriorityLevel.MEDIUM, TaskCategory.STUDY, false),
        TaskItem("bl_5", "Evening Walk & 10m Meditation", "19:00", 30, PriorityLevel.LOW, TaskCategory.PERSONAL, false)
    )

    fun defaultHabits(): List<HabitItem> = listOf(
        HabitItem("hb_1", "Drink 3L Water", listOf(true, true, true, true, true, false, false)),
        HabitItem("hb_2", "2 Hours Deep Study", listOf(true, true, false, true, true, false, false)),
        HabitItem("hb_3", "30m Exercise / Walk", listOf(true, false, true, true, true, false, false)),
        HabitItem("hb_4", "Read 15 Pages", listOf(true, true, true, false, true, false, false)),
        HabitItem("hb_5", "Sleep Before 11 PM", listOf(true, true, true, true, false, false, false))
    )

    fun defaultState(): ChronosState = ChronosState(
        tasks = studentPro(),
        habits = defaultHabits(),
        focusMinutesToday = 45,
        focusSessionsToday = 2,
        streakDays = 5,
        weeklyHistory = defaultWeeklyHistory(),
        settings = AppSettings()
    )
}
