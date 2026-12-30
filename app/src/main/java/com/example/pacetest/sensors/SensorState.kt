package com.example.pacetest.sensors

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

val pulsePermission = if (Build.VERSION.SDK_INT >= 36)
    "android.permission.health.READ_HEART_RATE" else permission.BODY_SENSORS

fun Context.granted(name: String) = checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED

enum class Phase { IDLE, PREPARING, READY, STARTING, ACTIVE, STOPPING, FINISHED, ERROR }
enum class Gps(val label: String) {
    OFF("GPS inaktiv"), SEARCHING("GPS-Suche"), WATCH("GPS · Uhr"),
    PHONE("GPS · Telefon"), LOST("GPS verloren"), DISABLED("GPS aus")
}

data class SensorState(
    val phase: Phase = Phase.IDLE,
    val gps: Gps = Gps.OFF,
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
