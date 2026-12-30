package com.example.pacetest.sensors

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class SensorError(message: String) : Exception(message)

class HealthServicesManager(
    private val context: Context,
    private val state: MutableStateFlow<SensorState>,
    private val event: (String) -> Unit
) : ExerciseUpdateCallback {
    private val client = HealthServices.getClient(context).exerciseClient
    private val registered = CompletableDeferred<Unit>()
    private val running = ExerciseType.RUNNING
    private var attached = false
    private var ownsSession = false
    private var closed = false
    private var hasTotal = false
    private var hasIntervals = false
    private var lastIntervalEnd = -1L
    private var intervalMeters = 0.0

    private suspend fun status() = withContext(Dispatchers.IO) {
        client.getCurrentExerciseInfoAsync().get(10, TimeUnit.SECONDS).exerciseTrackedStatus
    }

    // Warm-up can provide GPS and heart rate before an exercise is tracked.
    private suspend fun checkExerciseStatus(): Int {
        val existing = status()
        Log.d("PaceTest", "phase=${state.value.phase} trackedStatus=$existing")
        return when (existing) {
            ExerciseTrackedStatus.NO_EXERCISE_IN_PROGRESS,
            ExerciseTrackedStatus.OWNED_EXERCISE_IN_PROGRESS -> existing
            ExerciseTrackedStatus.OTHER_APP_IN_PROGRESS -> throw SensorError("Anderes Training aktiv")
            else -> throw SensorError("Trainingsstatus unbekannt")
        }
    }

    suspend fun prepare() {
        val existing = checkExerciseStatus()
        val caps = withContext(Dispatchers.IO) {
            client.getCapabilitiesAsync().get(10, TimeUnit.SECONDS)
        }
        if (running !in caps.supportedExerciseTypes) throw SensorError("Laufen nicht verfügbar")
        val types = caps.getExerciseTypeCapabilities(running).supportedDataTypes
        Log.d("PaceTest", "RUNNING: $types")
        hasTotal = DataType.DISTANCE_TOTAL in types
        hasIntervals = DataType.DISTANCE in types
        if (!hasTotal && !hasIntervals) throw SensorError("Distanz nicht verfügbar")
        if (DataType.LOCATION !in types) throw SensorError("GPS nicht unterstützt")
        val pulse = context.granted(pulsePermission) && DataType.HEART_RATE_BPM in types
        state.value = state.value.copy(pulseEnabled = pulse)

        attached = true
        client.setUpdateCallback(context.mainExecutor, this)
        withTimeoutOrNull(10000) { registered.await() }
            ?: throw SensorError("Health Services antwortet nicht")
        if (existing == ExerciseTrackedStatus.OWNED_EXERCISE_IN_PROGRESS) {
            ownsSession = true
            return
        }
        val warmUp = WarmUpConfig(running, buildSet {
            add(DataType.LOCATION)
            if (pulse) add(DataType.HEART_RATE_BPM)
        })
        withContext(Dispatchers.IO) {
            client.prepareExerciseAsync(warmUp).get(15, TimeUnit.SECONDS)
        }
        ownsSession = true
        if (state.value.phase == Phase.PREPARING) state.value = state.value.copy(phase = Phase.READY)
    }

    suspend fun start() {
        checkExerciseStatus()
        if (!ownsSession || closed)
            throw SensorError("Vorbereitung beendet")
        if (state.value.gps != Gps.WATCH) throw SensorError("Uhren-GPS verloren")
        val config = ExerciseConfig.Builder(running)
            .setDataTypes(buildSet {
                add(DataType.LOCATION)
                if (hasTotal) add(DataType.DISTANCE_TOTAL)
                if (hasIntervals) add(DataType.DISTANCE)
                if (state.value.pulseEnabled) add(DataType.HEART_RATE_BPM)
            })
            .setIsGpsEnabled(true)
            .setIsAutoPauseAndResumeEnabled(false)
            .build()
        val start = SystemClock.elapsedRealtime()
        withContext(Dispatchers.IO) {
            client.startExerciseAsync(config).get(15, TimeUnit.SECONDS)
        }
        if (state.value.phase == Phase.STARTING)
            state.value = state.value.copy(phase = Phase.ACTIVE, startedAt = start)
    }

    suspend fun stop() {
        // Also release our prepared sensors when the user cancels before Start.
        if (ownsSession) {
            withContext(Dispatchers.IO) { client.endExerciseAsync().get(15, TimeUnit.SECONDS) }
        }
        ownsSession = false
    }

    fun close() {
        closed = true
        if (attached) client.clearUpdateCallbackAsync(this)
    }

    override fun onRegistered() { registered.complete(Unit) }
    override fun onRegistrationFailed(throwable: Throwable) {
        registered.completeExceptionally(throwable)
    }
    override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) = Unit

    override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) {
        if (closed) return
        val s = state.value
        if (availability is LocationAvailability) {
            val gps = when (availability) {
                LocationAvailability.ACQUIRED_UNTETHERED -> Gps.WATCH
                LocationAvailability.ACQUIRED_TETHERED -> Gps.PHONE
                LocationAvailability.NO_GNSS -> Gps.DISABLED
                else -> if (s.startedAt == null) Gps.SEARCHING else Gps.LOST
            }
            Log.d("PaceTest", "GPS: $availability")
            state.value = s.copy(gps = gps)
        } else if (dataType == DataType.HEART_RATE_BPM && availability != DataTypeAvailability.AVAILABLE) {
            state.value = s.copy(bpm = null)
        }
    }

    override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
        if (closed) return
        val received = SystemClock.elapsedRealtime()
        val status = update.exerciseStateInfo.state
        val data = update.latestMetrics
        var next = state.value
        if (status == ExerciseState.PREPARING && next.phase == Phase.PREPARING && ownsSession)
            next = next.copy(phase = Phase.READY)
        if (status == ExerciseState.ACTIVE && next.phase != Phase.STOPPING) {
            // Anchor elapsed time once to a sample in the same monotonic time base.
            val location = data.getData(DataType.LOCATION).lastOrNull()
            val anchor = if (next.startedAt == null && location != null) {
                runCatching {
                    location.timeDurationFromBoot.toMillis() -
                        update.getActiveDurationAtDataPoint(location).toMillis()
                }.getOrNull()
            } else null
            next = next.copy(phase = Phase.ACTIVE,
                startedAt = next.startedAt ?: anchor?.takeIf { it in 0..received } ?: received)
        }
        data.getData(DataType.HEART_RATE_BPM).maxByOrNull { it.timeDurationFromBoot }?.let {
            val at = it.timeDurationFromBoot.toMillis()
            if (at >= next.pulseAt && it.value.isFinite() && it.value > 0) {
                next = next.copy(bpm = it.value.toInt(), pulseAt = at)
            }
        }
        if (next.startedAt != null) {
            // DISTANCE contains deltas. Only sum them if the device lacks DISTANCE_TOTAL.
            for (point in data.getData(DataType.DISTANCE).sortedBy { it.endDurationFromBoot }) {
                val end = point.endDurationFromBoot.toMillis()
                if (end <= lastIntervalEnd || !point.value.isFinite() || point.value < 0) continue
                lastIntervalEnd = end
                Log.d("PaceTest", "delta=${point.value}m endBootMs=$end receivedBootMs=$received")
                if (!hasTotal) {
                    intervalMeters += point.value
                    next = next.copy(meters = intervalMeters)
                }
            }
            data.getData(DataType.DISTANCE_TOTAL)?.let {
                if (it.total.isFinite() && it.total >= 0) {
                    next = next.copy(meters = it.total)
                    Log.d("PaceTest", "total=${it.total}m endUtc=${it.end} receivedBootMs=$received")
                }
            }
        }
        state.value = next
        if (status.isEnded) {
            ownsSession = false
            if (next.phase != Phase.STOPPING) event("ended")
        }
    }
}
