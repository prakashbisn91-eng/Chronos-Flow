package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.PriorityLevel
import com.chronosflow.app.model.TaskCategory
import com.chronosflow.app.model.TaskItem
import com.chronosflow.app.ui.components.TaskCardView
import com.chronosflow.app.ui.theme.AmberWarn
import com.chronosflow.app.ui.theme.EmeraldOk
import com.chronosflow.app.ui.theme.RoseHigh

@Composable
fun TasksScreen(
    state: ChronosState,
    onToggleTask: (String) -> Unit,
    onToggleSubtask: (String, Int) -> Unit,
    onFocusTask: (TaskItem) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var matrixMode by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<TaskCategory?>(null) }

    val filtered = remember(state.tasks, search, selectedCategory) {
        state.tasks.sortedBy { it.time24 }.filter { t ->
            val matchQ = search.isBlank() || t.title.contains(search, ignoreCase = true)
            val matchCat = selectedCategory == null || t.category == selectedCategory
            matchQ && matchCat
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Task Manager", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !matrixMode,
                        onClick = { matrixMode = false },
                        label = { Text("List", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Rounded.List, null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = matrixMode,
                        onClick = { matrixMode = true },
                        label = { Text("Matrix", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Rounded.GridView, null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search tasks...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All", fontSize = 11.sp) }
                )
                TaskCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label, fontSize = 11.sp) }
                    )
                }
            }
        }

        if (!matrixMode) {
            items(filtered, key = { it.id }) { task ->
                TaskCardView(
                    task = task,
                    onToggleDone = { onToggleTask(task.id) },
                    onToggleSubtask = { idx -> onToggleSubtask(task.id, idx) },
                    onStartFocus = { onFocusTask(task) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        } else {
            val quads = listOf(
                Triple("Do First (High Priority)", RoseHigh, filtered.filter { it.priority == PriorityLevel.HIGH && !it.done }),
                Triple("Schedule (Medium Priority)", AmberWarn, filtered.filter { it.priority == PriorityLevel.MEDIUM && !it.done }),
                Triple("Quick / Low Priority", Color(0xFF38BDF8), filtered.filter { it.priority == PriorityLevel.LOW && !it.done }),
                Triple("Completed Today", EmeraldOk, filtered.filter { it.done })
            )
            items(quads) { (title, color, list) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
                            Text("${list.size}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
                        }
                        if (list.isEmpty()) {
                            Text("No tasks in this quadrant", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            list.forEach { t ->
                                TaskCardView(
                                    task = t,
                                    onToggleDone = { onToggleTask(t.id) },
                                    onToggleSubtask = { idx -> onToggleSubtask(t.id, idx) },
                                    onStartFocus = { onFocusTask(t) },
                                    onEdit = { onEditTask(t) },
                                    onDelete = { onDeleteTask(t.id) },
                                    compact = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
