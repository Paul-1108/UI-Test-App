package com.example.pacetest.workout

import android.Manifest.permission
import com.example.pacetest.sensors.SensorState
import com.example.pacetest.sensors.missingPermissions
import org.junit.Assert.*
import org.junit.Test

class WorkoutChecksTest {
    @Test fun minimalUsesOnlyMovementAndLocation() {
        val missing = missingPermissions(false, false, 36) { false }
        assertEquals(listOf(permission.ACCESS_COARSE_LOCATION, permission.ACCESS_FINE_LOCATION,
            permission.ACTIVITY_RECOGNITION), missing)
    }

    @Test fun pulsePermissionMatchesWatchVersion() {
        val base = setOf(permission.ACCESS_FINE_LOCATION, permission.ACTIVITY_RECOGNITION)
        assertEquals(listOf(permission.BODY_SENSORS), missingPermissions(true,false,35,base::contains))
        assertEquals(listOf("android.permission.health.READ_HEART_RATE"),
            missingPermissions(true,false,36,base::contains))
        assertTrue(missingPermissions(true,true,36,base::contains).isEmpty())
    }

    @Test fun approximateLocationIsNotEnough() {
        val missing = missingPermissions(false, false, 36) { it != permission.ACCESS_FINE_LOCATION }
        assertEquals(listOf(permission.ACCESS_COARSE_LOCATION, permission.ACCESS_FINE_LOCATION), missing)
    }

    @Test fun allIntervalsGiveSameConstantPace() {
        for (interval in listOf(50,100,150,200)) {
            val t = CheckpointTracker(WorkoutConfig(interval = interval), 10000)
            repeat(60) { i ->
                val from = 10000L + i * 1000
                t.add(from, from + 1000, 5.0)
                assertEquals((i + 1) * 5 / interval * interval, t.lap.confirmed)
            }
            assertEquals(200, t.lap.segment)
            assertEquals(200, t.lap.average)
        }
    }

    @Test fun lateBatchesCannotAdvanceTwice() {
        val t = CheckpointTracker(WorkoutConfig(interval = 50), 0)
        t.add(0,5000,45.0)
        t.add(0,3000,30.0)
        t.add(2000,6000,30.0)
        assertEquals(0, t.lap.confirmed)
        assertEquals(50, t.add(6000,7000,5.0).single().meters)
        assertNull(t.lap.segment)
    }

    @Test fun longSilenceDoesNotInventCrossingTime() {
        val t = CheckpointTracker(WorkoutConfig(interval = 50), 0)
        t.add(0,5000,45.0)
        val hit = t.add(30000,31000,5.0).single()
        assertNull(hit.bootMs)
        assertNull(hit.segment)
        assertNull(hit.average)
    }

    @Test fun stoppedClockIsFrozen() {
        val active = SensorState(startedAt = 13000)
        assertEquals(2000L, active.duration(15000))
        assertEquals(2000L, active.copy(stoppedAt = 15000).duration(20000))
    }

    @Test fun stationDoesNotAdvanceOnItsOwn() {
        val t = CheckpointTracker(WorkoutConfig(hyrox = true), 0)
        t.switch(2000)
        t.add(2000,5000,20.0)
        assertEquals(Lap(2000, station = true), t.lap)
        t.switch(6000)
        t.switch(9000)
        t.switch(11000)
        assertEquals(Lap(11000, 3), t.lap)
    }
}
