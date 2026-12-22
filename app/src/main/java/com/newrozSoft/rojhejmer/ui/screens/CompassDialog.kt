package com.newrozSoft.rojhejmer.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.newrozSoft.rojhejmer.data.AppLanguage
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun normalizeDegrees(value: Float): Float {
    val mod = value % 360f
    return if (mod < 0f) mod + 360f else mod
}

@Composable
fun CompassDialog(
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var azimuth by remember { mutableStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Kompas"
        AppLanguage.SORANI -> "قیبلەنما"
        AppLanguage.PERSIAN -> "قبله‌نما"
        AppLanguage.TURKISH -> "Pusula"
    }
    val hint = if (hasSensor) {
        when (currentLanguage) {
            AppLanguage.KURMANJI -> "Telefonê li ser astê bigire da ku aliyê Bakur were nîşandan."
            AppLanguage.SORANI -> "مۆبایلەکە بە ئاست ڕابگرە بۆ ئەوەی ئاراستەی باکوور پیشان بدرێت."
            AppLanguage.PERSIAN -> "تلفن را افقی نگه دارید تا جهت شمال نشان داده شود."
            AppLanguage.TURKISH -> "Kuzey yönünü göstermek için telefonu düz tutun."
        }
    } else {
        when (currentLanguage) {
            AppLanguage.KURMANJI -> "Ev cîhaz xwediyê sensora kompasê nîne."
            AppLanguage.SORANI -> "ئەم ئامێرە هەستەوەری قیبلەنمای تێدا نییە."
            AppLanguage.PERSIAN -> "این دستگاه حسگر قطب‌نما ندارد."
            AppLanguage.TURKISH -> "Bu cihazda pusula sensörü bulunmuyor."
        }
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.TURKISH -> "Kapat"
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        var listener: SensorEventListener? = null

        if (sensorManager != null) {
            val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            if (rotationSensor != null) {
                val rotationListener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        azimuth = normalizeDegrees(Math.toDegrees(orientation[0].toDouble()).toFloat())
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                listener = rotationListener
                sensorManager.registerListener(
                    rotationListener,
                    rotationSensor,
                    SensorManager.SENSOR_DELAY_UI
                )
            } else {
                val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
                if (accelerometer != null && magnetometer != null) {
                    var gravity: FloatArray? = null
                    var geomagnetic: FloatArray? = null
                    val fallbackListener = object : SensorEventListener {
                        override fun onSensorChanged(event: SensorEvent) {
                            when (event.sensor.type) {
                                Sensor.TYPE_ACCELEROMETER -> gravity = event.values.clone()
                                Sensor.TYPE_MAGNETIC_FIELD -> geomagnetic = event.values.clone()
                            }
                            val g = gravity
                            val m = geomagnetic
                            if (g != null && m != null) {
                                val rotationMatrix = FloatArray(9)
                                val inclination = FloatArray(9)
                                if (SensorManager.getRotationMatrix(rotationMatrix, inclination, g, m)) {
                                    val orientation = FloatArray(3)
                                    SensorManager.getOrientation(rotationMatrix, orientation)
                                    azimuth = normalizeDegrees(
                                        Math.toDegrees(orientation[0].toDouble()).toFloat()
                                    )
                                }
                            }
                        }

                        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                    }
                    listener = fallbackListener
                    sensorManager.registerListener(
                        fallbackListener,
                        accelerometer,
                        SensorManager.SENSOR_DELAY_UI
                    )
                    sensorManager.registerListener(
                        fallbackListener,
                        magnetometer,
                        SensorManager.SENSOR_DELAY_UI
                    )
                }
            }
        }

        if (listener == null) {
            hasSensor = false
        }

        onDispose {
            listener?.let { sensorManager?.unregisterListener(it) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val ringColor = MaterialTheme.colorScheme.outlineVariant
                    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val northColor = Color(0xFFD32F2F)
                    val southColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val centerColor = MaterialTheme.colorScheme.primary

                    Box(
                        modifier = Modifier
                            .size(232.dp)
                            .graphicsLayer { rotationZ = -azimuth },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val r = size.minDimension / 2f - 8.dp.toPx()

                            drawCircle(
                                color = ringColor,
                                radius = r,
                                center = c,
                                style = Stroke(width = 3.dp.toPx())
                            )

                            for (i in 0 until 24) {
                                val angle = Math.toRadians(i * 15.0 - 90.0)
                                val inner = if (i % 6 == 0) r * 0.84f else r * 0.91f
                                drawLine(
                                    color = tickColor,
                                    start = Offset(
                                        c.x + inner * cos(angle).toFloat(),
                                        c.y + inner * sin(angle).toFloat()
                                    ),
                                    end = Offset(
                                        c.x + r * cos(angle).toFloat(),
                                        c.y + r * sin(angle).toFloat()
                                    ),
                                    strokeWidth = if (i % 6 == 0) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }

                            val side = r * 0.12f
                            val needleHalf = r * 0.62f
                            val northPath = Path().apply {
                                moveTo(c.x, c.y - needleHalf)
                                lineTo(c.x + side, c.y)
                                lineTo(c.x - side, c.y)
                                close()
                            }
                            val southPath = Path().apply {
                                moveTo(c.x, c.y + needleHalf)
                                lineTo(c.x + side, c.y)
                                lineTo(c.x - side, c.y)
                                close()
                            }
                            drawPath(path = northPath, color = northColor)
                            drawPath(path = southPath, color = southColor)
                            drawCircle(color = centerColor, radius = r * 0.065f, center = c)
                        }

                        Text(
                            text = "N",
                            color = northColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${azimuth.roundToInt()}°",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = hint,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(onClick = onDismiss) {
                        Text(text = closeLabel)
                    }
                }
            }
        }
    }
}
