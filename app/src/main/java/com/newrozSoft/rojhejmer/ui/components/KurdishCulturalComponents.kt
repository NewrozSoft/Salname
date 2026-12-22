package com.newrozSoft.rojhejmer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium 21-ray Kurdish Sun vector logo.
 * 21 rays represent Newroz (March 21st), the Kurdish New Year.
 */
@Composable
fun KurdishSunLogo(
    modifier: Modifier = Modifier,
    sunColor: Color = KurdishSunGold
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width.coerceAtMost(size.height) / 2f
        val innerRadius = outerRadius * 0.48f
        val rayLength = outerRadius * 0.95f

        // Draw central sun disk
        drawCircle(
            color = sunColor,
            radius = innerRadius,
            center = center
        )

        // Draw 21 sharp triangular rays
        val rayCount = 21
        val angleStep = (2 * Math.PI / rayCount).toFloat()

        for (i in 0 until rayCount) {
            val centerAngle = i * angleStep - Math.PI.toFloat() / 2f
            val halfAngle = angleStep * 0.35f

            val pTip = Offset(
                center.x + rayLength * cos(centerAngle),
                center.y + rayLength * sin(centerAngle)
            )
            val pBase1 = Offset(
                center.x + (innerRadius * 0.95f) * cos(centerAngle - halfAngle),
                center.y + (innerRadius * 0.95f) * sin(centerAngle - halfAngle)
            )
            val pBase2 = Offset(
                center.x + (innerRadius * 0.95f) * cos(centerAngle + halfAngle),
                center.y + (innerRadius * 0.95f) * sin(centerAngle + halfAngle)
            )

            val rayPath = Path().apply {
                moveTo(pTip.x, pTip.y)
                lineTo(pBase1.x, pBase1.y)
                lineTo(pBase2.x, pBase2.y)
                close()
            }

            drawPath(
                path = rayPath,
                color = sunColor
            )
        }
    }
}

/**
 * Geometric Kilim / Rug Motif Border (Kurdish cultural ornament).
 */
@Composable
fun KurdishKilimBorder(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
    height: Dp = 10.dp
) {
    Canvas(modifier = modifier.size(width = Dp.Unspecified, height = height)) {
        val h = size.height
        val diamondWidth = h * 1.5f
        val count = (size.width / diamondWidth).toInt() + 1

        for (i in 0 until count) {
            val startX = i * diamondWidth
            val path = Path().apply {
                moveTo(startX + diamondWidth / 2f, 0f)
                lineTo(startX + diamondWidth, h / 2f)
                lineTo(startX + diamondWidth / 2f, h)
                lineTo(startX, h / 2f)
                close()
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

// Custom Premium Vector Icons (Replacing Emojis)

/**
 * Dynamic Vector Calendar Icon.
 * Displays the current day number (e.g. "21") dynamically inside the icon frame.
 */
@Composable
fun VectorCalendarIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.primary,
    dayNumber: String? = null
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val resolvedDay = dayNumber ?: remember {
        val cal = Calendar.getInstance()
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay).kurdishDate.day.toString()
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        // Outer rounded box
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.08f, h * 0.18f),
            size = Size(w * 0.84f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.14f, h * 0.14f),
            style = Stroke(width = strokeWidth)
        )
        // Top rings
        drawLine(
            color = tint,
            start = Offset(w * 0.30f, h * 0.06f),
            end = Offset(w * 0.30f, h * 0.24f),
            strokeWidth = strokeWidth * 1.3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.70f, h * 0.06f),
            end = Offset(w * 0.70f, h * 0.24f),
            strokeWidth = strokeWidth * 1.3f,
            cap = StrokeCap.Round
        )
        // Divider line
        drawLine(
            color = tint,
            start = Offset(w * 0.08f, h * 0.38f),
            end = Offset(w * 0.92f, h * 0.38f),
            strokeWidth = strokeWidth
        )

        // Draw dynamic day number inside the bottom area of the calendar icon
        val textPx = w * (if (resolvedDay.length > 2) 0.32f else 0.40f)
        val fontSizeSp = with(density) { textPx.toSp() }

        val textLayoutResult = textMeasurer.measure(
            text = resolvedDay,
            style = TextStyle(
                fontSize = fontSizeSp,
                fontWeight = FontWeight.ExtraBold,
                color = tint,
                textAlign = TextAlign.Center
            )
        )

        val textWidth = textLayoutResult.size.width
        val textHeight = textLayoutResult.size.height
        val centerX = w * 0.5f
        val centerY = h * 0.63f

        drawText(
            textLayoutResult = textLayoutResult,
            topLeft = Offset(
                x = centerX - (textWidth / 2f),
                y = centerY - (textHeight / 2f)
            )
        )
    }
}

@Composable
fun VectorConverterIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.dp.toPx()

        // Top arrow right
        val path1 = Path().apply {
            moveTo(w * 0.2f, h * 0.35f)
            lineTo(w * 0.75f, h * 0.35f)
            lineTo(w * 0.6f, h * 0.2f)
        }
        drawPath(path = path1, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

        // Bottom arrow left
        val path2 = Path().apply {
            moveTo(w * 0.8f, h * 0.65f)
            lineTo(w * 0.25f, h * 0.65f)
            lineTo(w * 0.4f, h * 0.8f)
        }
        drawPath(path = path2, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}

@Composable
fun VectorEventsIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.dp.toPx()

        // Scroll paper outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.15f),
            size = Size(w * 0.64f, h * 0.7f),
            cornerRadius = CornerRadius(w * 0.1f, h * 0.1f),
            style = Stroke(width = strokeWidth)
        )
        // Lines
        drawLine(
            color = tint,
            start = Offset(w * 0.3f, h * 0.35f),
            end = Offset(w * 0.7f, h * 0.35f),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.3f, h * 0.5f),
            end = Offset(w * 0.7f, h * 0.5f),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.3f, h * 0.65f),
            end = Offset(w * 0.55f, h * 0.65f),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
fun VectorTodayIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.dp.toPx()

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.15f, h * 0.18f),
            size = Size(w * 0.7f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.12f, h * 0.12f),
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = tint,
            radius = w * 0.15f,
            center = Offset(w / 2f, h * 0.52f)
        )
    }
}

@Composable
fun VectorChevronIcon(
    modifier: Modifier = Modifier.size(18.dp),
    tint: Color = MaterialTheme.colorScheme.primary,
    pointLeft: Boolean = false,
    pointDown: Boolean = false,
    pointUp: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.dp.toPx()

        val path = Path().apply {
            when {
                pointDown -> {
                    moveTo(w * 0.18f, h * 0.36f)
                    lineTo(w * 0.5f, h * 0.66f)
                    lineTo(w * 0.82f, h * 0.36f)
                }
                pointUp -> {
                    moveTo(w * 0.18f, h * 0.64f)
                    lineTo(w * 0.5f, h * 0.34f)
                    lineTo(w * 0.82f, h * 0.64f)
                }
                pointLeft -> {
                    moveTo(w * 0.64f, h * 0.18f)
                    lineTo(w * 0.34f, h * 0.5f)
                    lineTo(w * 0.64f, h * 0.82f)
                }
                else -> {
                    moveTo(w * 0.36f, h * 0.18f)
                    lineTo(w * 0.66f, h * 0.5f)
                    lineTo(w * 0.36f, h * 0.82f)
                }
            }
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun VectorAddIcon(
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.2.dp.toPx()

        drawLine(
            color = tint,
            start = Offset(w / 2f, h * 0.2f),
            end = Offset(w / 2f, h * 0.8f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.2f, h / 2f),
            end = Offset(w * 0.8f, h / 2f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun VectorDeleteIcon(
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = MaterialTheme.colorScheme.error
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        // Bin body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.25f, h * 0.35f),
            size = Size(w * 0.5f, h * 0.5f),
            cornerRadius = CornerRadius(w * 0.08f, h * 0.08f),
            style = Stroke(width = strokeWidth)
        )
        // Bin lid
        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.3f),
            end = Offset(w * 0.82f, h * 0.3f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        // Bin handle
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.38f, h * 0.2f),
            size = Size(w * 0.24f, h * 0.1f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f),
            style = Stroke(width = strokeWidth)
        )
    }
}

/**
 * Flag of Kurdistan: red, white and green stripes with the golden 21-ray sun.
 */
@Composable
fun KurdistanFlagIcon(
    modifier: Modifier = Modifier.size(width = 26.dp, height = 18.dp)
) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(3.dp))) {
        val w = size.width
        val h = size.height
        val stripe = h / 3f

        drawRect(color = Color(0xFFED2024), topLeft = Offset(0f, 0f), size = Size(w, stripe + 0.5f))
        drawRect(color = Color.White, topLeft = Offset(0f, stripe), size = Size(w, stripe + 0.5f))
        drawRect(color = Color(0xFF009E49), topLeft = Offset(0f, stripe * 2f), size = Size(w, stripe))

        val center = Offset(w / 2f, h / 2f)
        val sunColor = Color(0xFFFFC90C)
        val diskRadius = h * 0.14f
        drawCircle(color = sunColor, radius = diskRadius, center = center)

        val rayCount = 21
        val angleStep = (2 * Math.PI / rayCount).toFloat()
        val outerRadius = h * 0.27f
        for (i in 0 until rayCount) {
            val centerAngle = i * angleStep - Math.PI.toFloat() / 2f
            val halfAngle = angleStep * 0.3f
            val pTip = Offset(
                center.x + outerRadius * cos(centerAngle),
                center.y + outerRadius * sin(centerAngle)
            )
            val pBase1 = Offset(
                center.x + diskRadius * 0.85f * cos(centerAngle - halfAngle),
                center.y + diskRadius * 0.85f * sin(centerAngle - halfAngle)
            )
            val pBase2 = Offset(
                center.x + diskRadius * 0.85f * cos(centerAngle + halfAngle),
                center.y + diskRadius * 0.85f * sin(centerAngle + halfAngle)
            )
            val rayPath = Path().apply {
                moveTo(pTip.x, pTip.y)
                lineTo(pBase1.x, pBase1.y)
                lineTo(pBase2.x, pBase2.y)
                close()
            }
            drawPath(path = rayPath, color = sunColor)
        }
    }
}

/**
 * Circular refresh arrow icon (used for "go to today").
 */
@Composable
fun VectorRefreshIcon(
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.dp.toPx()
        val center = Offset(w / 2f, h / 2f)
        val radius = minOf(w, h) * 0.33f

        val startAngle = -60f
        val sweep = 290f
        drawArc(
            color = tint,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Arrowhead at the end of the arc
        val endRad = Math.toRadians((startAngle + sweep).toDouble())
        val tip = Offset(
            center.x + radius * cos(endRad).toFloat(),
            center.y + radius * sin(endRad).toFloat()
        )
        val tangentRad = endRad + Math.PI / 2.0
        val headLength = radius * 0.6f
        val spread = Math.toRadians(150.0)
        val wing1 = Offset(
            tip.x + headLength * cos(tangentRad + spread).toFloat(),
            tip.y + headLength * sin(tangentRad + spread).toFloat()
        )
        val wing2 = Offset(
            tip.x + headLength * cos(tangentRad - spread).toFloat(),
            tip.y + headLength * sin(tangentRad - spread).toFloat()
        )
        val arrowHead = Path().apply {
            moveTo(wing1.x, wing1.y)
            lineTo(tip.x, tip.y)
            lineTo(wing2.x, wing2.y)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Three-line hamburger menu icon. */
@Composable
fun VectorMenuIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.2.dp.toPx()
        for (i in 0..2) {
            val y = h * (0.25f + i * 0.25f)
            drawLine(
                color = tint,
                start = Offset(w * 0.18f, y),
                end = Offset(w * 0.82f, y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

/** Globe icon for language settings. */
@Composable
fun VectorLanguageIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.38f

        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = strokeWidth)
        )
        drawOval(
            color = tint,
            topLeft = Offset(cx - r * 0.48f, cy - r),
            size = Size(r * 0.96f, r * 2f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(cx - r, cy),
            end = Offset(cx + r, cy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawArc(
            color = tint,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r * 0.55f),
            size = Size(r * 2f, r * 1.1f),
            style = Stroke(width = strokeWidth)
        )
        drawArc(
            color = tint,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r * 0.55f),
            size = Size(r * 2f, r * 1.1f),
            style = Stroke(width = strokeWidth)
        )
    }
}

/** Sun icon for light/dark theme setting. */
@Composable
fun VectorThemeIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val center = Offset(w / 2f, h / 2f)
        val core = minOf(w, h) * 0.2f
        val rayInner = core * 1.45f
        val rayOuter = core * 2.0f

        drawCircle(color = tint, radius = core, center = center)
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            drawLine(
                color = tint,
                start = Offset(
                    center.x + rayInner * cos(angle).toFloat(),
                    center.y + rayInner * sin(angle).toFloat()
                ),
                end = Offset(
                    center.x + rayOuter * cos(angle).toFloat(),
                    center.y + rayOuter * sin(angle).toFloat()
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

/** Circled "i" icon for the about entry. */
@Composable
fun VectorInfoIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.38f

        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = tint,
            radius = strokeWidth * 0.85f,
            center = Offset(cx, cy - r * 0.42f)
        )
        drawLine(
            color = tint,
            start = Offset(cx, cy - r * 0.1f),
            end = Offset(cx, cy + r * 0.48f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

/** Compass icon with a diamond needle. */
@Composable
fun VectorCompassIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.4f

        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = strokeWidth)
        )

        val north = Offset(cx, cy - r * 0.72f)
        val south = Offset(cx, cy + r * 0.72f)
        val east = Offset(cx + r * 0.46f, cy)
        val west = Offset(cx - r * 0.46f, cy)

        val northNeedle = Path().apply {
            moveTo(north.x, north.y)
            lineTo(east.x, east.y)
            lineTo(west.x, west.y)
            close()
        }
        val southNeedle = Path().apply {
            moveTo(south.x, south.y)
            lineTo(east.x, east.y)
            lineTo(west.x, west.y)
            close()
        }
        drawPath(path = northNeedle, color = tint)
        drawPath(
            path = southNeedle,
            color = tint,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
        )
    }
}

/** Widget icon for widget settings. */
@Composable
fun VectorWidgetIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.1f, h * 0.1f),
            size = Size(w * 0.8f, h * 0.4f),
            cornerRadius = cornerRadius,
            style = Stroke(width = strokeWidth)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.1f, h * 0.58f),
            size = Size(w * 0.36f, h * 0.32f),
            cornerRadius = cornerRadius,
            style = Stroke(width = strokeWidth)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.54f, h * 0.58f),
            size = Size(w * 0.36f, h * 0.32f),
            cornerRadius = cornerRadius,
            style = Stroke(width = strokeWidth)
        )
    }
}

/** Bell icon for notification settings. */
@Composable
fun VectorNotificationIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        val bellPath = Path().apply {
            moveTo(w * 0.5f, h * 0.15f)
            cubicTo(w * 0.35f, h * 0.15f, w * 0.25f, h * 0.3f, w * 0.25f, h * 0.55f)
            lineTo(w * 0.18f, h * 0.72f)
            lineTo(w * 0.82f, h * 0.72f)
            lineTo(w * 0.75f, h * 0.55f)
            cubicTo(w * 0.75f, h * 0.3f, w * 0.65f, h * 0.15f, w * 0.5f, h * 0.15f)
            close()
        }

        drawPath(
            path = bellPath,
            color = tint,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
        )

        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.41f, h * 0.76f),
            size = Size(w * 0.18f, h * 0.14f),
            style = Stroke(width = strokeWidth)
        )
    }
}
