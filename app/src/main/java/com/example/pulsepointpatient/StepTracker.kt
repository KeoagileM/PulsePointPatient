package com.example.pulsepointpatient

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StepTracker(private val context: Context, private val onStepUpdate: (Int) -> Unit) : SensorEventListener {

    private val prefs: SharedPreferences = context.getSharedPreferences("pulse_step_tracker", Context.MODE_PRIVATE)
    private val sensorManager: SensorManager? = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val todayKey: String
        get() {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return "steps_" + sdf.format(Date())
        }

    private val initialSensorKey: String
        get() = "sensor_init_" + todayKey

    fun startListening() {
        if (stepSensor != null) {
            sensorManager?.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
        }
        // Emit current stored step count
        onStepUpdate(getTodaySteps())
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
    }

    fun getTodaySteps(): Int {
        val stored = prefs.getInt(todayKey, -1)
        if (stored == -1) {
            // Default initial steps for a fresh day (e.g., 2450)
            val defaultInit = 2450
            prefs.edit().putInt(todayKey, defaultInit).apply()
            return defaultInit
        }
        return stored
    }

    fun addSteps(amount: Int) {
        val current = getTodaySteps()
        val updated = current + amount
        prefs.edit().putInt(todayKey, updated).apply()
        onStepUpdate(updated)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        val totalSensorSteps = event.values[0].toInt()
        var initSteps = prefs.getInt(initialSensorKey, -1)

        if (initSteps == -1) {
            initSteps = totalSensorSteps
            prefs.edit().putInt(initialSensorKey, initSteps).apply()
        }

        val stepsSinceInit = (totalSensorSteps - initSteps).coerceAtLeast(0)
        val baseSteps = 2450 // Base offset for today
        val totalToday = baseSteps + stepsSinceInit

        prefs.edit().putInt(todayKey, totalToday).apply()
        onStepUpdate(totalToday)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}