package com.gemmasight.spatial

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * SpatialManager handles GPS, IMU, and Magnetometer data to provide
 * spatial context (Heading, Location, Orientation) to the AI engine.
 */
class SpatialManager(private val context: Context?) : SensorEventListener {

    private val sensorManager by lazy { context!!.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    private val fusedLocationClient: FusedLocationProviderClient by lazy { 
        LocationServices.getFusedLocationProviderClient(context!!)
    }

    // Spatial State
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation

    private val _orientation = MutableStateFlow(FloatArray(3))
    val orientation: StateFlow<FloatArray> = _orientation

    // Internal sensor arrays
    private var gravity = FloatArray(3)
    private var geomagnetic = FloatArray(3)

    /**
     * Starts polling sensors and location.
     */
    fun startSensing() {
        // IMU Sensors
        sensorManager.registerListener(this, 
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), 
            SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(this, 
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD), 
            SensorManager.SENSOR_DELAY_UI)

        // GPS Location (One-shot or continuous update)
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    _currentLocation.value = location
                }
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted", e)
        }
    }

    /**
     * Stops polling sensors.
     */
    fun stopSensing() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            gravity = event.values.clone()
        }
        if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic = event.values.clone()
        }

        if (gravity.isNotEmpty() && geomagnetic.isNotEmpty()) {
            val R = FloatArray(9)
            val I = FloatArray(9)
            if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                val orientation = FloatArray(3)
                SensorManager.getOrientation(R, orientation)
                // orientation[0] is Azimuth (Heading), [1] is Pitch, [2] is Roll
                _orientation.value = orientation
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    /**
     * Returns a formatted prompt-ready string of the current spatial context.
     */
    fun getSpatialPromptContext(): String {
        val loc = _currentLocation.value
        val orient = _orientation.value
        val heading = Math.toDegrees(orient[0].toDouble()).toInt()
        
        return "Location: (${loc?.latitude ?: "unknown"}, ${loc?.longitude ?: "unknown"}). " +
               "Heading: $heading degrees. Orientation: Pitch=${orient[1]}, Roll=${orient[2]}."
    }

    companion object {
        private const val TAG = "SpatialManager"
    }
}
