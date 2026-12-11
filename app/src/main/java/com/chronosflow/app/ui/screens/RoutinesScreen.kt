package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.chronosflow.app.model.RoutineBlock
import com.chronosflow.app.model.classifyRoutineBlock
import com.chronosflow.app.ui.theme.AmberWarn

@Composable
fun RoutinesScreen(
    state: ChronosState,
    onLoadTemplate: (String) -> Unit,
    onToggleHabitDay: (String, Int) -> Unit,
    onAddHabit: (String) -> Unit,
    onDeleteHabit: (String) -> Unit
) {
    var newHabit by remember { mutableStateOf("") }
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Routines & 7-Day Habits", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onLoadTemplate("student") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                    Text("Student Pro", fontSize = 11.sp)
                }
                OutlinedButton(onClick = { onLoadTemplate("deepwork") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                    Text("Deep Work", fontSize = 11.sp)
                }
                OutlinedButton(onClick = { onLoadTemplate("balanced") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
                    Text("Balanced", fontSize = 11.sp)
                }
            }
        }

        // 4 Routine Block Progress Cards
        items(RoutineBlock.entries) { block ->
            val itemsInBlock = state.tasks.filter { classifyRoutineBlock(it.time24) == block }
            val done = itemsInBlock.count { it.done }
            val progress = if (itemsInBlock.isEmpty()) 0f else done.toFloat() / itemsInBlock.size.toFloat()

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${block.title} (${block.rangeLabel})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                    Text(
                        text = "$done of ${itemsInBlock.size} tasks completed in this block",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Add Habit
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("7-Day Habit Consistency Matrix", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newHabit,
                    onValueChange = { newHabit = it },
                    placeholder = { Text("New habit (e.g., Meditate 10m)...", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (newHabit.isNotBlank()) {
                            onAddHabit(newHabit.trim())
                            newHabit = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Habit Cards with Mon-Sun circles
        items(state.habits, key = { it.id }) { habit ->
            val count = habit.days.count { it }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(habit.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text("$count/7", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = AmberWarn)
                        IconButton(onClick = { onDeleteHabit(habit.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, "Remove", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        dayLabels.forEachIndexed { idx, letter ->
                            val checked = habit.days.getOrNull(idx) == true
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(letter, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable { onToggleHabitDay(habit.id, idx) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (checked) {
                                            Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
