package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.PriorityLevel
import com.chronosflow.app.model.RoutineBlock
import com.chronosflow.app.model.TaskCategory
import com.chronosflow.app.model.TaskItem
import com.chronosflow.app.model.classifyRoutineBlock
import com.chronosflow.app.model.computeProductivityScore
import com.chronosflow.app.ui.components.TaskCardView
import com.chronosflow.app.ui.theme.AmberWarn
import com.chronosflow.app.ui.theme.EmeraldOk
import java.util.Calendar

@Composable
fun DashboardScreen(
    state: ChronosState,
    onQuickAdd: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleSubtask: (String, Int) -> Unit,
    onFocusTask: (TaskItem) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit,
    onToggleHabitToday: (String) -> Unit
) {
    val hi = state.settings.hindiLabels
    var quickText by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }

    val todayIdx = remember {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 6 else dow - 2
    }

    val totalTasks = state.tasks.size
    val doneTasks = state.tasks.count { it.done }
    val pct = if (totalTasks == 0) 0 else (doneTasks * 100) / totalTasks
    val habitsDoneToday = state.habits.count { it.days.getOrNull(todayIdx) == true }
    val score = computeProductivityScore(doneTasks, totalTasks, habitsDoneToday, state.habits.size, state.focusMinutesToday)

    val filteredTasks = remember(state.tasks, filterMode) {
        state.tasks.sortedBy { it.time24 }.filter {
            when (filterMode) {
                "PENDING" -> !it.done
                "DONE" -> it.done
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // KPI Row 1
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (hi) "पूरे टास्क" else "Tasks Done",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("$doneTasks/$totalTasks", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("$pct% complete", fontSize = 11.sp, color = EmeraldOk, fontWeight = FontWeight.Medium)
                        }
                        val ringColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(46.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (pct / 100f),
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text("$pct%", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (hi) "फोकस समय" else "Focus Time",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                        Text("${state.focusMinutesToday}m", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${state.focusSessionsToday} sessions today", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // KPI Row 2
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (hi) "रूटीन स्ट्रीक" else "Routine Streak", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Icon(Icons.Rounded.LocalFireDepartment, null, tint = AmberWarn, modifier = Modifier.size(16.dp))
                        }
                        Text("${state.streakDays} Days", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("$habitsDoneToday/${state.habits.size} habits today", fontSize = 11.sp, color = AmberWarn, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (hi) "प्रोडक्टिविटी" else "Productivity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Icon(Icons.Rounded.Bolt, null, tint = EmeraldOk, modifier = Modifier.size(16.dp))
                        }
                        Text("$score/100", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Daily momentum", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Quick Add Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = quickText,
                    onValueChange = { quickText = it },
                    placeholder = { Text(if (hi) "नया टास्क जोड़ें..." else "Quick add task...", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (quickText.isNotBlank()) {
                            onQuickAdd(quickText.trim())
                            quickText = ""
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Filter Chips + Schedule Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hi) "आज का शेड्यूल" else "Time-Blocked Schedule",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "All", "PENDING" to "Pending", "DONE" to "Done").forEach { (key, label) ->
                        FilterChip(
                            selected = filterMode == key,
                            onClick = { filterMode = key },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Grouped Routine Timeline
        RoutineBlock.entries.forEach { block ->
            val blockTasks = filteredTasks.filter { classifyRoutineBlock(it.time24) == block }
            if (blockTasks.isNotEmpty()) {
                item(key = "header_${block.name}") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${block.title} (${block.rangeLabel})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${blockTasks.count { it.done }}/${blockTasks.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(blockTasks, key = { it.id }) { task ->
                    TaskCardView(
                        task = task,
                        onToggleDone = { onToggleTask(task.id) },
                        onToggleSubtask = { idx -> onToggleSubtask(task.id, idx) },
                        onStartFocus = { onFocusTask(task) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }
        }

        // Core Habits Quick Check
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hi) "आज की मुख्य आदतें" else "Today's Core Habits",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        items(state.habits, key = { "dash_${it.id}" }) { habit ->
            val checked = habit.days.getOrNull(todayIdx) == true
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (checked) EmeraldOk.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (checked) EmeraldOk.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleHabitToday(habit.id) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = habit.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (checked) EmeraldOk else MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (checked) EmeraldOk else Color.Transparent,
                        border = BorderStroke(1.5.dp, if (checked) EmeraldOk else MaterialTheme.colorScheme.onSurfaceVariant),
                        modifier = Modifier.size(22.dp)
                    ) {
                        if (checked) {
                            Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.padding(3.dp))
                        }
                    }
                }
            }
        }
    }
}
