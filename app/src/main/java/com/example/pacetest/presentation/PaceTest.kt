package com.example.pacetest.presentation

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.example.pacetest.sensors.*
import com.example.pacetest.workout.WorkoutService
import kotlinx.coroutines.delay

private enum class Page { TRAINING, MENU, DEBUG, CONFIRM }

@Composable
fun PaceTest(state: SensorState, issue: String?, prepare: () -> Unit,
             command: (String) -> Unit, settings: () -> Unit) {
    var page by remember(state.phase) { mutableStateOf(Page.TRAINING) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.phase) {
        while (state.phase in listOf(Phase.ACTIVE, Phase.READY, Phase.PREPARING)) {
            now = SystemClock.elapsedRealtime()
            delay(500)
        }
    }
    val message = issue ?: state.error
    val reset = { command(WorkoutService.RESET) }
    val stop = { command(WorkoutService.STOP) }
    val config = state.config
    val mode = if (config.hyrox) "HYROX" else "Laufen"
    val active = state.phase == Phase.ACTIVE
    BackHandler(active && page != Page.TRAINING) {
        page = if (page == Page.MENU) Page.TRAINING else Page.MENU
    }
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        when {
            message != null -> Stack {
                Note(message, coral)
                if (issue != null) Pill("Einstellungen", onClick = settings)
                Pill("Erneut", mint, onClick = prepare)
                Pill("Zurück", onClick = reset)
            }
            state.phase == Phase.IDLE -> SetupScreen(prepare)
            state.phase == Phase.FINISHED -> Stack {
                Note("Training beendet", mint)
                Text(clockLabel(state.duration(now) / 1000), color = Color.White, fontSize = 28.sp)
                Pill("Zum Startmenü", mint, onClick = reset)
            }
            state.phase == Phase.STOPPING -> Note("Wird beendet …")
            state.phase == Phase.STARTING -> Note("Startet …")
            !active -> {
                val ready = state.phase == Phase.READY && state.gps == Gps.WATCH
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Note("$mode  ·  ${config.interval} m")
                    Text(if (state.gps == Gps.PHONE) "Telefon trennen" else state.gps.label,
                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = if (ready) mint else Color(0xFFFFCD80))
                    if (config.extended) Note(if (state.pulseEnabled) state.pulse(now) else "Puls aus", coral)
                    if (ready) Pill("Start", mint) { command(WorkoutService.START) }
                    Pill("Abbrechen", modifier = Modifier.width(110.dp), onClick = stop)
                }
            }
            page == Page.TRAINING -> WorkoutScreen(state, now,
                switch = { command(WorkoutService.SWITCH) }, menu = { page = Page.MENU })
            page == Page.MENU -> Stack {
                Note("Training läuft", mint)
                Pill("Zur Anzeige", mint) { page = Page.TRAINING }
                Pill("Beenden …") { page = Page.CONFIRM }
                Pill("Sensordaten") { page = Page.DEBUG }
            }
            page == Page.CONFIRM -> Stack {
                Note("Training beenden?")
                Pill("Fortsetzen") { page = Page.TRAINING }
                Pill("Beenden", coral, onClick = stop)
            }
            else -> Stack {
                Note("Sensor-Debug", mint)
                Note(state.gps.label)
                Note(clockLabel(state.duration(now) / 1000))
                Note(state.meters?.let { "%.1f m".format(it) } ?: "– m")
                if (config.extended) Note(state.pulse(now), coral)
                if (state.lap?.gap == true) Note("Messlücke in Laufphase", coral)
                Pill("Zur Anzeige") { page = Page.TRAINING }
            }
        }
    }
}
