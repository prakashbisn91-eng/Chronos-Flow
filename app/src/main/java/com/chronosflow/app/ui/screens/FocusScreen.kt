package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.TaskItem
import com.chronosflow.app.utils.FocusAudioEngine
import com.chronosflow.app.utils.FocusSoundMode
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(
    state: ChronosState,
    activeTask: TaskItem?,
    onCompleteSession: (Int) -> Unit
) {
    var selectedMins by remember(activeTask) { mutableIntStateOf(activeTask?.durationMinutes ?: 25) }
    var secondsLeft by remember(selectedMins) { mutableIntStateOf(selectedMins * 60) }
    var running by remember { mutableStateOf(false) }
    var soundMode by remember { mutableStateOf(FocusSoundMode.OFF) }

    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        if (running && secondsLeft == 0) {
            running = false
            onCompleteSession(selectedMins)
            secondsLeft = selectedMins * 60
        }
    }

    DisposableEffect(Unit) {
        onDispose { FocusAudioEngine.stopAmbient() }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val timeDisplay = "%02d:%02d".format(mins, secs)
    val totalSecs = (selectedMins * 60).coerceAtLeast(1)
    val progress = (totalSecs - secondsLeft).toFloat() / totalSecs.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Deep Focus Studio", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            if (activeTask != null) {
                Text(
                    text = "Focusing on: ${activeTask.title}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Preset Pills
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25 to "25m", 50 to "50m", 5 to "5m Break", 15 to "15m Break").forEach { (m, label) ->
                    FilterChip(
                        selected = selectedMins == m,
                        onClick = {
                            running = false
                            selectedMins = m
                            secondsLeft = m * 60
                        },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }

        // Circular Timer
        item {
            val primary = MaterialTheme.colorScheme.primary
            val track = MaterialTheme.colorScheme.surfaceVariant
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = track,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primary,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeDisplay, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = if (running) "Deep Focus Active" else "Ready to Focus",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Controls
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { running = !running },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (running) "Pause" else "Start Focus", fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    running = false
                    secondsLeft = selectedMins * 60
                }) {
                    Icon(Icons.Rounded.Refresh, "Reset")
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        onCompleteSession(selectedMins)
                        secondsLeft = selectedMins * 60
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("+ Log", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Ambient Focus Soundscape Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Focus Soundscape Engine (Offline PCM)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = "Built-in synthesized ambient audio to block distractions.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FocusSoundMode.entries.forEach { mode ->
                        val active = soundMode == mode
                        OutlinedButton(
                            onClick = {
                                soundMode = mode
                                FocusAudioEngine.setSoundMode(mode)
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(mode.label, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                Icon(
                                    imageVector = if (mode == FocusSoundMode.OFF) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today Focus Summary
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Today's Focus Sessions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${state.focusMinutesToday} total minutes logged", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${state.focusSessionsToday}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
