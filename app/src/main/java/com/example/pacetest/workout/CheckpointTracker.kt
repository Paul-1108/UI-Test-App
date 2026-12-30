package com.example.pacetest.workout

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class WorkoutConfig(
    val hyrox: Boolean = false,
    val extended: Boolean = true,
    val interval: Int = 100,
    val length: Int = 1000
) {
    init {
        require(interval in intervals && length > 0)
    }
    companion object { val intervals = listOf(50, 100, 150, 200) }

    fun nextLine(previous: Int): Int =
        if (hyrox && previous < length) min(previous + interval, length) else previous + interval
}

data class Lap(
    val since: Long,
    val number: Int = 1,
    val station: Boolean = false,
    val confirmed: Int = 0,
    val segment: Int? = null,
    val average: Int? = null,
    val gap: Boolean = false
)

data class Crossing(val meters: Int, val bootMs: Long?, val segment: Int?, val average: Int?)

fun paceSeconds(durationMs: Long, meters: Int): Int? {
    if (durationMs <= 0 || meters <= 0) return null
    // ms per metre is numerically equivalent to seconds per kilometre.
    return (durationMs.toDouble() / meters).roundToInt().takeIf { it > 0 }
}

class CheckpointTracker(private val config: WorkoutConfig, start: Long) {
    var lap = Lap(start)
        private set
    private var meters = 0.0
    private var lastTime = start
    private var lastLineTime: Long? = start

    fun switch(at: Long) {
        if (!config.hyrox || at <= lap.since) return
        lap = Lap(at, if (lap.station) lap.number + 1 else lap.number, !lap.station)
        meters = 0.0
        lastTime = at
        lastLineTime = at
    }

    // Times are elapsed realtime, including time spent with the display off.
    fun add(from: Long, to: Long, delta: Double, gps: Boolean = true): List<Crossing> {
        if (lap.station || to <= lastTime || from >= to || delta < 0 || !delta.isFinite())
            return emptyList()
        val previous = lastTime
        lastTime = to
        // Discard a mixed station/run sample rather than charging station metres to a run.
        if (from < lap.since && lap.number > 1) return emptyList()
        if (previous != lap.since && from < previous) {
            // Partially overlapping batches have no reliable split point.
            lap = lap.copy(gap = true)
            lastLineTime = null
            return emptyList()
        }
        val begin = maxOf(previous, from)
        // Prototype limits: reject teleports, allow a little GNSS jitter.
        if (!gps || delta > 5.0 + 12.0 * (to - from) / 1000.0 || to - from > 15_000) {
            lap = lap.copy(gap = true)
            lastLineTime = null
            return emptyList()
        }
        val uncertain = to - previous > 15_000
        if (uncertain) {
            lap = lap.copy(gap = true)
            lastLineTime = null
        }
        val before = meters
        meters += delta
        if (delta == 0.0) return emptyList()
        return buildList {
            while (true) {
                val line = config.nextLine(lap.confirmed)
                if (line > meters) break
                // Only the crossing time is interpolated. The screen holds the last line.
                val time = if (uncertain) null else
                    begin + ((line - before) / delta * (to - begin)).roundToLong()
                val segment = time?.let { end ->
                    lastLineTime?.let { paceSeconds(end - it, line - lap.confirmed) }
                }
                val average = if (time == null || lap.gap) null else paceSeconds(time - lap.since, line)
                add(Crossing(line, time, segment, average))
                lap = lap.copy(confirmed = line, segment = segment, average = average)
                lastLineTime = time
            }
        }
    }
}
