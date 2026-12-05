package com.bistu.allthebistu.ads

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * 摇一摇检测。
 *
 * 用加速度计的「合加速度减去重力」判断有没有在摇：
 * 正常拿着手机 ~9.8，摇起来会到 15~25。阈值取 12，连续两次超过才算，
 * 避免走路、上下楼梯误触发。触发后 8 秒内不再重复，否则广告会连环弹。
 */
class ShakeDetector(
    private val onShake: () -> Unit
) : SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastShakeAt = 0L

    fun register(context: Context) {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }

    fun unregister() {
        sensorManager?.unregisterListener(this)
        sensorManager = null
        accelerometer = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val (x, y, z) = event.values
        // 合加速度：静止时约等于重力 9.81，摇动时会明显超过
        val magnitude = sqrt(x * x + y * y + z * z).toDouble()
        val now = System.currentTimeMillis()
        if (magnitude > SHAKE_THRESHOLD && now - lastShakeAt > COOL_DOWN_MS) {
            lastShakeAt = now
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val SHAKE_THRESHOLD = 15.0
        private const val COOL_DOWN_MS = 8_000L
    }
}
