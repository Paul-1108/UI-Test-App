package com.example.pacetest.workout

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import android.util.Log
import com.example.pacetest.presentation.MainActivity
import com.example.pacetest.sensors.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class WorkoutService : Service() {
    companion object {
        const val PREPARE = "prepare"
        const val START = "start"
        const val STOP = "stop"
        private val current = MutableStateFlow(SensorState())
        val state = current.asStateFlow()
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val commands = Mutex()
    private var sensors: HealthServicesManager? = null
    private var timeout: Job? = null

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            foreground()
            execute(intent?.action ?: STOP)
        } catch (e: RuntimeException) {
            Log.e("PaceTest", "Foreground service", e)
            finish("Berechtigungen prüfen")
        }
        return START_NOT_STICKY
    }

    private fun execute(action: String) {
        scope.launch {
            commands.withLock {
                try {
                    when (action) {
                        PREPARE -> if (sensors == null) {
                            current.value = SensorState(Phase.PREPARING, Gps.SEARCHING)
                            val manager = HealthServicesManager(applicationContext, current) {
                                execute(it)
                            }
                            sensors = manager
                            manager.prepare()
                            timeout = scope.launch {
                                delay(120_000)
                                if (current.value.phase in setOf(Phase.PREPARING, Phase.READY))
                                    execute(if (current.value.gps == Gps.PHONE)
                                        "Telefon trennen und erneut suchen" else "GPS-Suche abgelaufen")
                            }
                        }
                        START -> if (current.value.phase == Phase.READY && current.value.gps == Gps.WATCH) {
                            timeout?.cancel()
                            current.value = current.value.copy(phase = Phase.STARTING)
                            sensors?.start()
                        }
                        STOP -> {
                            if (sensors == null) return@withLock finish(null)
                            current.value = current.value.copy(phase = Phase.STOPPING,
                                stoppedAt = SystemClock.elapsedRealtime())
                            sensors?.stop()
                            finish(null)
                        }
                        else -> if (sensors != null) {
                            sensors?.stop()
                            finish(action.takeUnless { it == "ended" })
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("PaceTest", "Exercise command: $action", e)
                    runCatching { sensors?.stop() }.onFailure { Log.e("PaceTest", "Cleanup", it) }
                    finish((e as? SensorError)?.message ?: "Health Services prüfen")
                }
            }
        }
    }

    private fun finish(error: String?) {
        timeout?.cancel()
        timeout = null
        sensors?.close()
        sensors = null
        val last = current.value
        current.value = when {
            error != null -> SensorState(Phase.ERROR, error = error)
            last.startedAt == null -> SensorState()
            else -> last.copy(phase = Phase.FINISHED, gps = Gps.OFF,
                stoppedAt = last.stoppedAt ?: SystemClock.elapsedRealtime())
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun foreground() {
        val channel = "tracking"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channel, "Sensormessung", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, channel)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("PaceTest · Sensoren aktiv")
            .setContentText("Zur Messung zurückkehren")
            .setContentIntent(open).setOngoing(true).build()
        val health = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH else 0
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION or health)
    }

    override fun onDestroy() {
        scope.cancel()
        sensors?.close()
        super.onDestroy()
    }
}
