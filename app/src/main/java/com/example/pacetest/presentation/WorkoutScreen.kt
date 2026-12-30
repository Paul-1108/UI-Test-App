package com.example.pacetest.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.example.pacetest.sensors.SensorState
import com.example.pacetest.workout.WorkoutConfig
import kotlin.math.min

internal fun clockLabel(seconds: Long): String = if (seconds < 3600)
    "%02d:%02d".format(seconds / 60, seconds % 60)
else "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60)

private fun paceLabel(seconds: Int?) = seconds?.let { "%d:%02d".format(it / 60, it % 60) } ?: "--:--"

internal fun SensorState.pulse(now: Long) =
    if (pulseEnabled && bpm != null && now - pulseAt in 0..15_000) "$bpm bpm" else "– bpm"

@Composable
private fun ProgressRing(config: WorkoutConfig, confirmed: Int) {
    Canvas(Modifier.fillMaxSize().padding(3.dp)) {
        val width = 6.dp.toPx()
        val diameter = size.minDimension - width
        val origin = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
        val bounds = Size(diameter, diameter)
        var from = 0
        while (from < config.length) {
            val to = config.nextLine(from)
            val arc = 360f * (to - from) / config.length
            val gap = min(2.2f, arc * .16f)
            drawArc(if (to <= confirmed) mint else panel,
                -90f + 360f * from / config.length + gap / 2, arc - gap,
                false, origin, bounds, style = Stroke(width))
            from = to
        }
    }
}

@Composable
fun WorkoutScreen(state: SensorState, now: Long, switch: () -> Unit, menu: () -> Unit) {
    val lap = state.lap ?: return
    val config = state.config
    val station = lap.station
    val accent = if (station) lilac else mint
    val value = if (station) clockLabel((now - lap.since).coerceAtLeast(0) / 1000)
        else paceLabel(lap.segment)
    val hold = if (config.hyrox) Modifier.pointerInput(lap.since) {
        detectTapGestures(onLongPress = { switch() })
    } else Modifier
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight).value
        if (config.hyrox && config.extended && !station) ProgressRing(config, lap.confirmed)
        Column(Modifier.fillMaxSize().then(hold).padding(bottom = (d * .07f).dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            val heading = when {
                station -> "STATION ${lap.number}"
                config.hyrox -> "RUN ${lap.number}  ·  PACE"
                else -> "SEGMENT PACE"
            }
            Text(heading, color = accent, fontSize = (d * .061f).sp,
                letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            val font = d * min(if (config.extended) .246f else .284f, 1.18f / value.length)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1,
                fontSize = font.sp, lineHeight = (font * 1.07f).sp)
            Text(if (!station) "min/km" else if (value.length > 5) "h:min:sek" else "min:sek",
                color = muted, fontSize = (d * .059f).sp, lineHeight = (d * .069f).sp)
            if (config.extended) {
                if (!station) {
                    Text("Ø ${paceLabel(lap.average)}", color = Color.White,
                        fontSize = (d * .095f).sp, lineHeight = (d * .119f).sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.pulse(now), color = coral, fontSize = (d * .073f).sp)
                    if (!station) Text("${lap.confirmed} m", color = mint, fontSize = (d * .073f).sp)
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).size(64.dp, 40.dp).clip(CircleShape)
            .clickable(onClickLabel = "Trainingsmenü", role = Role.Button, onClick = menu),
            contentAlignment = Alignment.Center) {
            Text("•••", color = muted, letterSpacing = 2.sp, fontSize = 14.sp)
        }
    }
}
