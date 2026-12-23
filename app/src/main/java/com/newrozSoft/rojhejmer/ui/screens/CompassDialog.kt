package com.newrozSoft.rojhejmer.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.newrozSoft.rojhejmer.data.PreferencesManager
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun normalizeDegrees(value: Float): Float {
    val mod = value % 360f
    return if (mod < 0f) mod + 360f else mod
}

/**
 * Calculates initial bearing from (lat, lng) to Mecca (21.422487° N, 39.826206° E) in degrees [0, 360).
 */
private fun calculateQiblaBearing(latitude: Double, longitude: Double): Float {
    val meccaLat = Math.toRadians(21.422487)
    val meccaLng = Math.toRadians(39.826206)
    val uLat = Math.toRadians(latitude)
    val uLng = Math.toRadians(longitude)

    val dLng = meccaLng - uLng
    val y = sin(dLng) * cos(meccaLat)
    val x = cos(uLat) * sin(meccaLat) - sin(uLat) * cos(meccaLat) * cos(dLng)
    val bearing = Math.toDegrees(atan2(y, x)).toFloat()
    return normalizeDegrees(bearing)
}

@Composable
fun CompassDialog(
    currentLanguage: AppLanguage,
    latitude: Double? = null,
    longitude: Double? = null,
    cityName: String? = null,
    isUpdatingLocation: Boolean = false,
    onFetchGpsLocation: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val prefsManager = remember { PreferencesManager(context) }

    val effectiveLat = latitude?.takeIf { it != 0.0 }
        ?: if (prefsManager.prayerLatitude != 0.0) prefsManager.prayerLatitude else null
    val effectiveLng = longitude?.takeIf { it != 0.0 }
        ?: if (prefsManager.prayerLongitude != 0.0) prefsManager.prayerLongitude else null
    val effectiveCity = cityName?.ifBlank { null }
        ?: prefsManager.prayerCityName.ifBlank { null }

    val qiblaBearing = remember(effectiveLat, effectiveLng) {
        if (effectiveLat != null && effectiveLng != null) {
            calculateQiblaBearing(effectiveLat, effectiveLng)
        } else null
    }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    val qiblaDiff = remember(azimuth, qiblaBearing) {
        if (qiblaBearing != null) {
            val diff = kotlin.math.abs(normalizeDegrees(azimuth - qiblaBearing))
            if (diff > 180f) 360f - diff else diff
        } else 360f
    }
    val isAlignedWithQibla = qiblaBearing != null && qiblaDiff <= 4.0f

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> if (qiblaBearing != null) "Kompas & Qiblenam" else "Kompas"
        AppLanguage.SORANI -> "قیبلەنما"
        AppLanguage.PERSIAN -> if (qiblaBearing != null) "قبله‌نما و قطب‌نما" else "قبله‌نما"
        AppLanguage.TURKISH -> if (qiblaBearing != null) "Pusula & Kıble Yönü" else "Pusula"
    }

    val hint = if (hasSensor) {
        if (qiblaBearing != null) {
            when (currentLanguage) {
                AppLanguage.KURMANJI -> "Telefonê li ser astê bigire da ku aliyê Bakur û Qibleyê were nîşandan."
                AppLanguage.SORANI -> "مۆبایلەکە بە ئاست ڕابگرە بۆ ئەوەی ئاراستەی باکوور و قیبلە دیاری بکرێت."
                AppLanguage.PERSIAN -> "تلفن را افقی نگه دارید تا جهت شمال و قبله مشخص شود."
                AppLanguage.TURKISH -> "Kuzey ve Kıble yönünü görmek için telefonu düz tutun."
            }
        } else {
            when (currentLanguage) {
                AppLanguage.KURMANJI -> "Telefonê li ser astê bigire da ku aliyê Bakur were nîşandan. Ji bo Qibleyê cîhê xwe bi GPS tespît bikin."
                AppLanguage.SORANI -> "مۆبایلەکە بە ئاست ڕابگرە بۆ دیاریکردنی باکوور. بۆ قیبلە شوێنەکەت بە GPS دیاری بکە."
                AppLanguage.PERSIAN -> "تلفن را افقی نگه دارید تا جهت شمال نشان داده شود. برای جهت قبله موقعیت GPS را فعال کنید."
                AppLanguage.TURKISH -> "Kuzey yönünü görmek için telefonu düz tutun. Kıble için GPS ile konum belirleyin."
            }
        }
    } else {
        when (currentLanguage) {
            AppLanguage.KURMANJI -> "Ev cîhaz xwediyê sensora kompasê nîne."
            AppLanguage.SORANI -> "ئەم ئامێرە هەستەوەری قیبلەنمای تێدا نییە."
            AppLanguage.PERSIAN -> "این دستگاه حسگر قطب‌نما ندارد."
            AppLanguage.TURKISH -> "Bu cihazda pusula sensörü bulunmuyor."
        }
    }

    val qiblaAngleText = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Alîyê Qibleyê: ${qiblaBearing?.roundToInt() ?: 0}°"
        AppLanguage.SORANI -> "گۆشەی قیبلە: ${qiblaBearing?.roundToInt() ?: 0}°"
        AppLanguage.PERSIAN -> "زاویه قبله: ${qiblaBearing?.roundToInt() ?: 0}°"
        AppLanguage.TURKISH -> "Kıble Açısı: ${qiblaBearing?.roundToInt() ?: 0}°"
    }

    val alignedMessage = when (currentLanguage) {
        AppLanguage.KURMANJI -> "✨ Li ser alîyê Qibleyê ye!"
        AppLanguage.SORANI -> "✨ ڕوو لە قیبلەیە!"
        AppLanguage.PERSIAN -> "✨ در جهت قبله قرار دارید!"
        AppLanguage.TURKISH -> "✨ Kıble yönündesiniz!"
    }

    val gpsButtonLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> if (effectiveCity != null) "Nûkirina cîh bi GPS" else "Tespîtkirina cîh bi GPS"
        AppLanguage.SORANI -> if (effectiveCity != null) "نۆژەنکردنەوەی شوێن بە GPS" else "دیاریکردنی شوێن بە GPS"
        AppLanguage.PERSIAN -> if (effectiveCity != null) "به‌روزرسانی موقعیت با GPS" else "تنظیم موقعیت با GPS"
        AppLanguage.TURKISH -> if (effectiveCity != null) "Konumu GPS ile Güncelle" else "GPS ile Konum Belirle"
    }

    val updatingText = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Cîh tê nûkirin..."
        AppLanguage.SORANI -> "دیاریکردنی شوێن..."
        AppLanguage.PERSIAN -> "در حال دریافت موقعیت..."
        AppLanguage.TURKISH -> "Konum alınıyor..."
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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val ringColor = if (isAlignedWithQibla) Color(0xFF00C853) else MaterialTheme.colorScheme.outlineVariant
                    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val northColor = Color(0xFFD32F2F)
                    val southColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val centerColor = if (isAlignedWithQibla) Color(0xFF00C853) else MaterialTheme.colorScheme.primary
                    val qiblaColor = if (isAlignedWithQibla) Color(0xFF00E676) else Color(0xFF2E7D32)

                    Box(
                        modifier = Modifier
                            .size(232.dp)
                            .graphicsLayer { rotationZ = -azimuth },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val r = size.minDimension / 2f - 8.dp.toPx()

                            // Outer Circle Ring
                            drawCircle(
                                color = ringColor,
                                radius = r,
                                center = c,
                                style = Stroke(width = if (isAlignedWithQibla) 4.5.dp.toPx() else 3.dp.toPx())
                            )

                            // Ticks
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

                            // Qibla Pointer & Indicator
                            if (qiblaBearing != null) {
                                val qRad = Math.toRadians(qiblaBearing.toDouble() - 90.0)
                                val lineEnd = Offset(
                                    c.x + (r * 0.76f) * cos(qRad).toFloat(),
                                    c.y + (r * 0.76f) * sin(qRad).toFloat()
                                )

                                // Qibla Ray Line
                                drawLine(
                                    color = qiblaColor,
                                    start = c,
                                    end = lineEnd,
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                // Qibla Arrowhead Pointer
                                val tipRadius = r * 0.88f
                                val baseRadius = r * 0.74f
                                val angleSpread = 0.13

                                val tip = Offset(
                                    c.x + tipRadius * cos(qRad).toFloat(),
                                    c.y + tipRadius * sin(qRad).toFloat()
                                )
                                val leftCorner = Offset(
                                    c.x + baseRadius * cos(qRad - angleSpread).toFloat(),
                                    c.y + baseRadius * sin(qRad - angleSpread).toFloat()
                                )
                                val rightCorner = Offset(
                                    c.x + baseRadius * cos(qRad + angleSpread).toFloat(),
                                    c.y + baseRadius * sin(qRad + angleSpread).toFloat()
                                )

                                val qiblaArrowPath = Path().apply {
                                    moveTo(tip.x, tip.y)
                                    lineTo(leftCorner.x, leftCorner.y)
                                    lineTo(rightCorner.x, rightCorner.y)
                                    close()
                                }
                                drawPath(path = qiblaArrowPath, color = qiblaColor)

                                // Qibla Badge Circle on Dial Edge
                                val badgeCenter = Offset(
                                    c.x + (r * 0.94f) * cos(qRad).toFloat(),
                                    c.y + (r * 0.94f) * sin(qRad).toFloat()
                                )
                                drawCircle(
                                    color = qiblaColor,
                                    radius = 7.dp.toPx(),
                                    center = badgeCenter
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.dp.toPx(),
                                    center = badgeCenter
                                )
                            }

                            // North / South Needle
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

                            // Pivot Center Circle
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

                    // Angle display row (Azimuth & Qibla Angle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "N: ${azimuth.roundToInt()}°",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        if (qiblaBearing != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAlignedWithQibla) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = qiblaAngleText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAlignedWithQibla) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Facing Qibla alignment banner
                    AnimatedVisibility(
                        visible = isAlignedWithQibla,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFC8E6C9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = alignedMessage,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Location / GPS action section
                    if (effectiveCity != null) {
                        Text(
                            text = "📍 $effectiveCity",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (onFetchGpsLocation != null) {
                        OutlinedButton(
                            onClick = onFetchGpsLocation,
                            enabled = !isUpdatingLocation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isUpdatingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = updatingText, fontSize = 13.sp)
                            } else {
                                Text(text = "📍", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = gpsButtonLabel, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = hint,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = closeLabel, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
