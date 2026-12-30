package com.example.pacetest.presentation

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Text
import com.example.pacetest.sensors.*
import com.example.pacetest.workout.WorkoutService
import kotlinx.coroutines.delay

private val mint = Color(0xFF80F5BF)
private val coral = Color(0xFFFF998D)
private val muted = Color(0xFFBBC5CC)

@Composable
fun DebugScreen(
    state: SensorState, issue: String?, prepare: () -> Unit,
    command: (String) -> Unit, settings: () -> Unit
) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.phase) {
        do {
            now = SystemClock.elapsedRealtime()
            delay(500)
        } while (state.phase in setOf(Phase.ACTIVE, Phase.READY, Phase.PREPARING))
    }
    val seconds = state.duration(now) / 1000
    val phase = state.phase
    val ready = phase == Phase.READY && state.gps == Gps.WATCH
    val message = issue ?: state.error
    val pulse = when {
        !state.pulseEnabled -> "Puls aus"
        state.bpm == null || (phase != Phase.FINISHED && now - state.pulseAt > 15000) -> "– bpm"
        else -> "${state.bpm} bpm"
    }

    Column(
        Modifier.fillMaxSize().background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (message != null) {
            Text(message, modifier = Modifier.fillMaxWidth(.77f), color = coral,
                fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            if (issue != null) Action("Einstellungen", muted, settings)
            Action("Erneut", mint, prepare)
        } else {
            val label = when (phase) {
                Phase.FINISHED -> "Beendet"
                Phase.STARTING -> "Startet …"
                Phase.STOPPING -> "Stoppt …"
                else -> if (state.gps == Gps.PHONE && phase == Phase.READY)
                    "Telefon trennen" else state.gps.label
            }
            Text(label, color = when (state.gps) {
                Gps.WATCH -> mint
                Gps.LOST, Gps.DISABLED -> coral
                Gps.SEARCHING, Gps.PHONE -> Color(0xFFFFCE75)
                else -> muted
            }, fontSize = 13.sp)
            Text("%02d:%02d".format(seconds / 60, seconds % 60), color = Color.White,
                fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
            Text(state.meters?.let { "%.1f m".format(it) } ?: "– m",
                color = Color.White, fontSize = 21.sp, lineHeight = 24.sp)
            Text(pulse, color = coral, fontSize = 16.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                when (phase) {
                    Phase.IDLE, Phase.FINISHED -> Action("GPS suchen", mint, prepare)
                    Phase.PREPARING, Phase.READY -> {
                        if (ready) Action("Start", mint, { command(WorkoutService.START) }, true)
                        Action(if (ready) "Abbr." else "Abbrechen", muted,
                            { command(WorkoutService.STOP) }, ready)
                    }
                    Phase.ACTIVE -> Action("Stopp", coral, { command(WorkoutService.STOP) })
                    else -> Spacer(Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun Action(label: String, color: Color, click: () -> Unit, small: Boolean = false) {
    Button(onClick = click, modifier = Modifier.width(if (small) 57.dp else 114.dp).height(48.dp),
        shape = CircleShape, contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}
