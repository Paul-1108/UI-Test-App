package com.example.pacetest.sensors

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.pacetest.workout.Lap
import com.example.pacetest.workout.WorkoutConfig

val pulsePermission get() = pulsePermissionFor(Build.VERSION.SDK_INT)

fun pulsePermissionFor(sdk: Int) = if (sdk >= 36)
    "android.permission.health.READ_HEART_RATE" else permission.BODY_SENSORS

fun missingPermissions(extended: Boolean, askedPulse: Boolean, sdk: Int,
                       has: (String) -> Boolean): List<String> = buildList {
    if (!has(permission.ACCESS_FINE_LOCATION)) {
        add(permission.ACCESS_COARSE_LOCATION)
        add(permission.ACCESS_FINE_LOCATION)
    }
    if (!has(permission.ACTIVITY_RECOGNITION)) add(permission.ACTIVITY_RECOGNITION)
    val pulse = pulsePermissionFor(sdk)
    if (extended && !askedPulse && !has(pulse)) add(pulse)
}

fun Context.granted(name: String) = checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED

enum class Phase { IDLE, PREPARING, READY, STARTING, ACTIVE, STOPPING, FINISHED, ERROR }
enum class Gps(val label: String) {
    OFF("GPS inaktiv"), SEARCHING("GPS-Suche"), WATCH("GPS · Uhr"),
    PHONE("GPS · Telefon"), LOST("GPS verloren"), DISABLED("GPS aus")
}

data class SensorState(
    val phase: Phase = Phase.IDLE,
    val gps: Gps = Gps.OFF,
    val config: WorkoutConfig = WorkoutConfig(),
    val lap: Lap? = null,
    val meters: Double? = null,
    val bpm: Int? = null,
    val pulseAt: Long = 0,
    val pulseEnabled: Boolean = true,
    val startedAt: Long? = null,
    val stoppedAt: Long? = null,
    val error: String? = null
) {
    fun duration(now: Long): Long = startedAt?.let { ((stoppedAt ?: now) - it).coerceAtLeast(0) } ?: 0
}
