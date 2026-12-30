package com.example.pacetest.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.example.pacetest.workout.WorkoutConfig
import com.example.pacetest.workout.WorkoutService

internal val mint = Color(0xFFA8F888)
internal val lilac = Color(0xFFCAB6FF)
internal val muted = Color(0xFFADB6C1)
internal val panel = Color(0xFF20252B)
internal val coral = Color(0xFFFF9989)

@Composable
internal fun Pill(label: String, color: Color = panel, modifier: Modifier = Modifier.width(142.dp),
                  onClick: () -> Unit) {
    Box(modifier.heightIn(min = 44.dp).clip(CircleShape).background(color)
        .clickable(role = Role.Button, onClick = onClick).padding(vertical = 5.dp),
        contentAlignment = Alignment.Center) {
        Text(label, color = if (color == panel) Color.White else Color.Black,
            textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            lineHeight = 17.sp)
    }
}

@Composable
internal fun Stack(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        content = content)
}

@Composable
internal fun Note(label: String, color: Color = muted) {
    Text(label, color = color, fontSize = 13.sp, lineHeight = 16.sp,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(.77f))
}

@Composable
private fun Options(values: List<String>, index: Int, select: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(.86f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        values.forEachIndexed { i, label ->
            Pill(label, if (i == index) mint else panel, Modifier.weight(1f)) { select(i) }
        }
    }
}

@Composable
fun SetupScreen(prepare: () -> Unit) {
    var config by remember { mutableStateOf(WorkoutService.selection) }
    fun set(value: WorkoutConfig) {
        config = value
        WorkoutService.selection = value
    }
    var editing by rememberSaveable { mutableStateOf(false) }
    if (editing) {
        var input by rememberSaveable { mutableStateOf(config.length.toString()) }
        val value = input.toIntOrNull()?.takeIf { it > 0 }
        BackHandler { editing = false }
        Stack {
            Note("Lauflänge in Metern")
            BasicTextField(input, { if (it.length <= 6 && it.all(Char::isDigit)) input = it },
                modifier = Modifier.width(132.dp).background(panel, CircleShape).padding(8.dp),
                singleLine = true, cursorBrush = SolidColor(mint),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = mint, fontSize = 26.sp, textAlign = TextAlign.Center))
            Note("Zahl antippen")
            if (value != null) Pill("Übernehmen", mint) {
                set(config.copy(length = value))
                editing = false
            } else Note("Mindestens 1 m", coral)
            Pill("Zurück") { editing = false }
        }
        return
    }
    Stack {
        Text("PaceTest", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Note("Training")
        Options(listOf("Laufen", "HYROX"), if (config.hyrox) 1 else 0) {
            set(config.copy(hyrox = it == 1))
        }
        Note("Anzeige")
        Options(listOf("Minimal", "Erweitert"), if (config.extended) 1 else 0) {
            set(config.copy(extended = it == 1))
        }
        Note("Messintervall · m")
        val intervals = WorkoutConfig.intervals
        Options(intervals.map { it.toString() }, intervals.indexOf(config.interval)) {
            set(config.copy(interval = intervals[it]))
        }
        if (config.hyrox) {
            Note("Länge je Laufphase")
            Pill("${config.length} m  ·  Ändern") { editing = true }
            Note("Zum Wechseln die Anzeige lange drücken.", lilac)
        }
        Spacer(Modifier.height(2.dp))
        Pill("GPS suchen", mint, onClick = prepare)
    }
}
