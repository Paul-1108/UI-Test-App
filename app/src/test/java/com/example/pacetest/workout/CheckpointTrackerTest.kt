package com.example.pacetest.workout

import org.junit.Assert.*
import org.junit.Test

class CheckpointTrackerTest {
    private val tracker = CheckpointTracker(WorkoutConfig(), 0)
    private fun advance(meters: Double, seconds: Int) {
        for (i in 0 until seconds) tracker.add(i * 1000L, (i + 1) * 1000L, meters)
    }

    @Test fun paceUnitsAndInvalidInputs() {
        assertEquals(300, paceSeconds(30_000, 100))
        assertNull(paceSeconds(30_000, 0))
        assertNull(paceSeconds(0, 100))
    }

    @Test fun discreteAndInterpolated() {
        advance(4.0, 24)
        assertNull(tracker.lap.segment)
        assertEquals(0, tracker.lap.confirmed)
        val hit = tracker.add(24000, 26000, 8.0).single()
        assertEquals(25000L, hit.bootMs)
        assertEquals(250, hit.segment)
        val snapshot = tracker.lap
        assertTrue(tracker.add(24000, 26000, 8.0).isEmpty())
        tracker.add(26000, 27000, 4.0)
        assertEquals(snapshot, tracker.lap)
    }

    @Test fun averageUsesCrossings() {
        var time = 0L
        for (seconds in listOf(30, 32, 28)) repeat(4) {
            val end = time + seconds * 250
            tracker.add(time, end, 25.0)
            time = end
        }
        assertEquals(280, tracker.lap.segment)
        assertEquals(300, tracker.lap.average)
        tracker.switch(100000)
        assertFalse(tracker.lap.station)
    }

    @Test fun multipleLinesAndShortFinalSegment() {
        val t = CheckpointTracker(WorkoutConfig(true, true, 50, 125), 0)
        val lines = t.add(0, 15000, 150.0)
        assertEquals(listOf(50,100,125), lines.map { it.meters })
        assertEquals(listOf(5000L,10000L,12500L), lines.map { it.bootMs })
        assertEquals(100, t.lap.segment)
        assertFalse(t.lap.station)
        assertEquals(175, t.add(15000, 20000, 25.0).single().meters)
        assertEquals(150, t.lap.segment)
        assertEquals(114, t.lap.average)
    }

    @Test fun ignoresStationAndDelayedSamples() {
        val t = CheckpointTracker(WorkoutConfig(hyrox = true), 0)
        t.add(0,10000,100.0)
        t.switch(11000)
        assertTrue(t.lap.station)
        t.add(11000,21000,100.0)
        t.switch(22000)
        assertEquals(Lap(22000, 2), t.lap)
        t.add(21000,23000,8.0)
        t.add(23000,33000,95.0)
        assertEquals(0, t.lap.confirmed)
        t.add(33000,34000,5.0)
        assertEquals(100, t.lap.confirmed)
        assertEquals(120, t.lap.segment)
    }

    @Test fun noEventsForBadData() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, -10.0, 500.0).forEach {
            assertTrue(tracker.add(0, 1000, it).isEmpty())
        }
        tracker.add(1000, 11000, 100.0, gps = false)
        tracker.add(11000, 51000, 200.0)
        assertEquals(0, tracker.lap.confirmed)
        tracker.add(51000, 61000, 100.0)
        assertNull(tracker.lap.segment)
        assertNull(tracker.lap.average)
        tracker.add(61000, 71000, 100.0)
        assertEquals(100, tracker.lap.segment)
    }

    @Test fun plannedLengthDoesNotEndRunning() {
        val c = WorkoutConfig(true, true, 150, 1000)
        assertEquals(listOf(150,300,450,600,750,900,1000,1150),
            generateSequence(0, c::nextLine).drop(1).take(8).toList())
        assertEquals(20, c.copy(length = 20).nextLine(0))
    }
}
