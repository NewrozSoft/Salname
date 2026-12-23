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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium 21-ray Kurdish Sun vector logo.
 * 21 rays represent Newroz (March 21st), the Kurdish New Year.
 */
@Composable
fun KurdishSunLogo(
    modifier: Modifier = Modifier
) {
    // Always fixed Newroz gold, regardless of theme or container.
    val sunColor = KurdishSunGold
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
        val strokeWidth = 1.9.dp.toPx()

        // Calendar outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.80f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.14f, h * 0.14f),
            style = Stroke(width = strokeWidth)
        )
        // Top binding rings
        drawLine(
            color = tint,
            start = Offset(w * 0.32f, h * 0.10f),
            end = Offset(w * 0.32f, h * 0.26f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.68f, h * 0.10f),
            end = Offset(w * 0.68f, h * 0.26f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        // Header divider
        drawLine(
            color = tint,
            start = Offset(w * 0.10f, h * 0.40f),
            end = Offset(w * 0.90f, h * 0.40f),
            strokeWidth = strokeWidth
        )
        // Highlighted "today" dot in the center
        drawCircle(
            color = tint,
            radius = w * 0.14f,
            center = Offset(w / 2f, h * 0.65f)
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

/**
 * Calendar icon with a directional arrow used for "go to date".
 */
@Composable
fun VectorGoToDateIcon(
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        // Calendar frame
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.80f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.12f, h * 0.12f),
            style = Stroke(width = strokeWidth)
        )
        // Top rings
        drawLine(
            color = tint,
            start = Offset(w * 0.32f, h * 0.10f),
            end = Offset(w * 0.32f, h * 0.26f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.68f, h * 0.10f),
            end = Offset(w * 0.68f, h * 0.26f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        // Divider under the calendar header
        drawLine(
            color = tint,
            start = Offset(w * 0.10f, h * 0.40f),
            end = Offset(w * 0.90f, h * 0.40f),
            strokeWidth = strokeWidth
        )
        // Arrow inside pointing to the target date
        drawLine(
            color = tint,
            start = Offset(w * 0.30f, h * 0.64f),
            end = Offset(w * 0.68f, h * 0.64f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val arrowHead = Path().apply {
            moveTo(w * 0.55f, h * 0.51f)
            lineTo(w * 0.70f, h * 0.64f)
            lineTo(w * 0.55f, h * 0.77f)
        }
        drawPath(
            path = arrowHead,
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
/**
 * Rerun-style circular arrow with a small play triangle, matching the
 * Android Studio "Rerun" icon. Drawn from the 16x16 JetBrains SVG geometry.
 */
@Composable
fun VectorRefreshIcon(
    modifier: Modifier = Modifier.size(16.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 16f

        // Circular arrow
        val arrowPath = Path().apply {
            moveTo(14f * s, 1.5f * s)
            cubicTo(14f * s, 1.22386f * s, 13.7761f * s, 1f * s, 13.5f * s, 1f * s)
            cubicTo(13.2239f * s, 1f * s, 13f * s, 1.22386f * s, 13f * s, 1.5f * s)
            lineTo(13f * s, 4.68235f * s)
            cubicTo(11.9256f * s, 3.06631f * s, 10.0877f * s, 2f * s, 8f * s, 2f * s)
            cubicTo(4.68629f * s, 2f * s, 2f * s, 4.68629f * s, 2f * s, 8f * s)
            cubicTo(2f * s, 11.3137f * s, 4.68629f * s, 14f * s, 8f * s, 14f * s)
            lineTo(8f * s, 13f * s)
            cubicTo(5.23858f * s, 13f * s, 3f * s, 10.7614f * s, 3f * s, 8f * s)
            cubicTo(3f * s, 5.23858f * s, 5.23858f * s, 3f * s, 8f * s, 3f * s)
            cubicTo(9.63527f * s, 3f * s, 11.0878f * s, 3.78495f * s, 12.0005f * s, 5f * s)
            lineTo(9.5f * s, 5f * s)
            cubicTo(9.22386f * s, 5f * s, 9f * s, 5.22386f * s, 9f * s, 5.5f * s)
            cubicTo(9f * s, 5.77614f * s, 9.22386f * s, 6f * s, 9.5f * s, 6f * s)
            lineTo(14f * s, 6f * s)
            lineTo(14f * s, 1.5f * s)
            close()
        }
        drawPath(path = arrowPath, color = tint)

        // Small play triangle at the bottom-right
        val playPath = Path().apply {
            moveTo(10f * s, 9.5f * s)
            lineTo(14.9f * s, 12f * s)
            lineTo(10f * s, 14.5f * s)
            close()
        }
        drawPath(path = playPath, color = tint)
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

/** Crescent moon icon for toggling night mode. */
@Composable
fun VectorMoonIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val diameter = minOf(size.width, size.height)
        val r = diameter * 0.42f
        val cx = size.width / 2f
        val cy = size.height / 2f

        val outer = Path().apply {
            addOval(Rect(cx - r, cy - r, cx + r, cy + r))
        }
        // Offset disc that carves the crescent shape out of the full circle.
        val cutout = Path().apply {
            addOval(
                Rect(
                    left = cx - r + diameter * 0.34f,
                    top = cy - r - diameter * 0.06f,
                    right = cx + r + diameter * 0.34f,
                    bottom = cy + r - diameter * 0.06f
                )
            )
        }
        val crescent = Path().apply {
            op(outer, cutout, PathOperation.Difference)
        }
        drawPath(path = crescent, color = tint)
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

/** Star icon for the Play Store rating entry. */
@Composable
fun VectorStarIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerRadius = minOf(size.width, size.height) * 0.43f
        val innerRadius = outerRadius * 0.44f

        val starPath = Path().apply {
            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) outerRadius else innerRadius
                val angle = (-90.0 + i * 36.0) * PI / 180.0
                val x = cx + (radius * cos(angle)).toFloat()
                val y = cy + (radius * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(path = starPath, color = tint)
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

/** Envelope / Email icon for contact. */
@Composable
fun VectorEmailIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        val envelopeRect = Path().apply {
            moveTo(w * 0.12f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.12f, h * 0.74f)
            close()
        }
        drawPath(
            path = envelopeRect,
            color = tint,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
        )

        val flapPath = Path().apply {
            moveTo(w * 0.12f, h * 0.29f)
            lineTo(w * 0.5f, h * 0.54f)
            lineTo(w * 0.88f, h * 0.29f)
        }
        drawPath(
            path = flapPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Grid / Apps icon for other products. */
@Composable
fun VectorAppsIcon(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val r = 2.5.dp.toPx()

        val boxes = listOf(
            Rect(w * 0.14f, h * 0.14f, w * 0.44f, h * 0.44f),
            Rect(w * 0.56f, h * 0.14f, w * 0.86f, h * 0.44f),
            Rect(w * 0.14f, h * 0.56f, w * 0.44f, h * 0.86f),
            Rect(w * 0.56f, h * 0.56f, w * 0.86f, h * 0.86f)
        )

        for (box in boxes) {
            val p = Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(box, CornerRadius(r, r)))
            }
            drawPath(path = p, color = tint, style = Stroke(width = strokeWidth))
        }
    }
}


