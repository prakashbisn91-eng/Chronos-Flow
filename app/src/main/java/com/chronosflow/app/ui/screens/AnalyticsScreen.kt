package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.PriorityLevel
import com.chronosflow.app.model.TaskCategory
import com.chronosflow.app.model.computeProductivityScore
import com.chronosflow.app.ui.theme.EmeraldOk
import com.chronosflow.app.ui.theme.RoseHigh
import java.util.Calendar

@Composable
fun AnalyticsScreen(state: ChronosState) {
    val todayIdx = Calendar.getInstance().get(Calendar.DAY_OF_WEEK).let { if (it == Calendar.SUNDAY) 6 else it - 2 }
    val doneTasks = state.tasks.count { it.done }
    val habitsDone = state.habits.count { it.days.getOrNull(todayIdx) == true }
    val score = computeProductivityScore(doneTasks, state.tasks.size, habitsDone, state.habits.size, state.focusMinutesToday)
    val highPending = state.tasks.count { it.priority == PriorityLevel.HIGH && !it.done }

    val history = state.weeklyHistory.mapIndexed { idx, m ->
        if (idx == state.weeklyHistory.lastIndex) m.copy(completedTasks = doneTasks, focusMinutes = state.focusMinutesToday) else m
    }
    val maxVal = (history.maxOfOrNull { it.completedTasks } ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Analytics & Productivity Score", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }

        // Weekly Bar Chart
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("7-Day Completed Tasks Trend", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    val barColor = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        val count = history.size.coerceAtLeast(1)
                        val slotW = size.width / count
                        val barW = slotW * 0.48f
                        history.forEachIndexed { idx, item ->
                            val ratio = item.completedTasks.toFloat() / maxVal.toFloat()
                            val barH = (size.height * 0.85f) * ratio.coerceAtLeast(0.08f)
                            val x = idx * slotW + (slotW - barW) / 2f
                            val y = size.height - barH
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, y),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        history.forEach {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${it.completedTasks}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(it.dayLabel, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Category Breakdown
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Category Distribution", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    val total = state.tasks.size.coerceAtLeast(1)
                    TaskCategory.entries.forEach { cat ->
                        val c = state.tasks.count { it.category == cat }
                        val frac = c.toFloat() / total.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat.label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("$c tasks (${(frac * 100).toInt()}%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp))
                        }
                    }
                }
            }
        }

        // Smart Insights
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, EmeraldOk.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("MOMENTUM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldOk)
                        Text("$score / 100", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(if (score >= 75) "Elite discipline!" else "Keep pushing!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RoseHigh.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("HIGH PRIORITY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoseHigh)
                        Text("$highPending Left", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(if (highPending == 0) "All conquered!" else "Focus these next", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
