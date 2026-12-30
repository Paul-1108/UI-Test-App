package com.example.pacetest.presentation

import android.Manifest.permission
import android.content.Intent
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pacetest.presentation.theme.PaceTestTheme
import com.example.pacetest.sensors.granted
import com.example.pacetest.sensors.pulsePermission
import com.example.pacetest.workout.WorkoutService

class MainActivity : ComponentActivity() {
    private var issue by mutableStateOf<String?>(null)
    private val request = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        issue = when {
            !granted(permission.ACCESS_FINE_LOCATION) -> "Genauen Standort erlauben"
            !granted(permission.ACTIVITY_RECOGNITION) -> "Aktivität erlauben"
            else -> null
        }
        if (issue == null) prepare()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            val state by WorkoutService.state.collectAsStateWithLifecycle()
            PaceTestTheme {
                DebugScreen(state, issue, ::prepare, ::command) {
                    issue = null
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")))
                }
            }
        }
    }

    private fun prepare() {
        issue = null
        if (!getSystemService(LocationManager::class.java).isLocationEnabled) {
            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            return
        }
        val missing = buildList {
            if (!granted(permission.ACCESS_FINE_LOCATION)) {
                add(permission.ACCESS_COARSE_LOCATION)
                add(permission.ACCESS_FINE_LOCATION)
            }
            if (!granted(permission.ACTIVITY_RECOGNITION)) add(permission.ACTIVITY_RECOGNITION)
            if (!granted(pulsePermission) && !askedPulse) add(pulsePermission)
        }
        if (missing.isEmpty()) command(WorkoutService.PREPARE)
        else {
            askedPulse = true
            request.launch(missing.toTypedArray())
        }
    }

    private var askedPulse = false

    private fun command(action: String) {
        try {
            startForegroundService(Intent(this, WorkoutService::class.java).setAction(action))
        } catch (e: RuntimeException) {
            issue = "Dienststart fehlgeschlagen"
        }
    }
}
