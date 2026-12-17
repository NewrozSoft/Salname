package com.newrozSoft.rojhejmer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Illustrated header scene that changes automatically for each of the 12 Kurdish months.
 * The drawings follow the seasons, rainfall and agriculture of Kurdistan and the Zagros region.
 * Month numbers follow the Kurdish calendar: 1 = Xakelêve ... 12 = Reşeme.
 */
@Composable
fun MonthHeaderIllustration(
    month: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawMonthScene(month.coerceIn(1, 12))
    }
}

private fun DrawScope.drawMonthScene(month: Int) {
    when (month) {
        1 -> sceneXakelave()
        2 -> sceneGulan()
        3 -> sceneCozerdan()
        4 -> scenePusper()
        5 -> sceneGelavej()
        6 -> sceneXermanan()
        7 -> sceneRezber()
        8 -> sceneGellarezan()
        9 -> sceneSermawez()
        10 -> sceneBefranbar()
        11 -> sceneRebendan()
        else -> sceneReseme()
    }
}

// ---------------------------------------------------------------------------
// Shared landscape building blocks
// ---------------------------------------------------------------------------

private val RIDGE = listOf(
    0.00f to 0.52f,
    0.08f to 0.44f,
    0.17f to 0.50f,
    0.28f to 0.35f,
    0.38f to 0.48f,
    0.50f to 0.41f,
    0.61f to 0.52f,
    0.72f to 0.36f,
    0.83f to 0.49f,
    0.93f to 0.39f,
    1.00f to 0.46f
)

private fun DrawScope.drawSky(top: Color, bottom: Color) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(top, bottom),
            startY = 0f,
            endY = size.height * 0.72f
        ),
        topLeft = Offset.Zero,
        size = size
    )
}

private fun DrawScope.drawSun(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    rays: Boolean = false,
    glowAlpha: Float = 0.35f
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = glowAlpha), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 3.2f
        ),
        radius = radius * 3.2f,
        center = Offset(cx, cy)
    )
    if (rays) {
        for (i in 0 until 12) {
            val a = i * PI / 6.0
            val r1 = radius * 1.45f
            val r2 = radius * if (i % 2 == 0) 2.05f else 1.75f
            drawLine(
                color = color.copy(alpha = 0.55f),
                start = Offset(cx + cos(a).toFloat() * r1, cy + sin(a).toFloat() * r1),
                end = Offset(cx + cos(a).toFloat() * r2, cy + sin(a).toFloat() * r2),
                strokeWidth = radius * 0.11f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = color, radius = radius, center = Offset(cx, cy))
    drawCircle(
        color = Color.White.copy(alpha = 0.25f),
        radius = radius * 0.62f,
        center = Offset(cx - radius * 0.18f, cy - radius * 0.18f)
    )
}

private fun DrawScope.drawMoon(cx: Float, cy: Float, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 3f
        ),
        radius = radius * 3f,
        center = Offset(cx, cy)
    )
    drawCircle(color = color, radius = radius, center = Offset(cx, cy))
    drawCircle(color.copy(alpha = 0.35f), radius * 0.2f, Offset(cx - radius * 0.3f, cy - radius * 0.2f))
    drawCircle(color.copy(alpha = 0.28f), radius * 0.14f, Offset(cx + radius * 0.25f, cy + radius * 0.3f))
    drawCircle(color.copy(alpha = 0.22f), radius * 0.1f, Offset(cx + radius * 0.1f, cy - radius * 0.4f))
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, s: Float, color: Color) {
    drawOval(color = color, topLeft = Offset(cx - s * 1.25f, cy - s * 0.15f), size = Size(s * 2.5f, s * 0.62f))
    drawCircle(color = color, radius = s * 0.42f, center = Offset(cx - s * 0.55f, cy - s * 0.02f))
    drawCircle(color = color, radius = s * 0.55f, center = Offset(cx + s * 0.05f, cy - s * 0.18f))
    drawCircle(color = color, radius = s * 0.38f, center = Offset(cx + s * 0.65f, cy - s * 0.04f))
}

private fun DrawScope.drawClouds(
    count: Int,
    color: Color,
    yFrac: Float,
    scale: Float,
    seed: Int = 1
) {
    val rand = java.util.Random(seed.toLong())
    repeat(count) {
        val cx = size.width * (0.08f + 0.84f * rand.nextFloat())
        val cy = size.height * (yFrac + (rand.nextFloat() - 0.5f) * 0.10f)
        val s = size.height * scale * (0.75f + rand.nextFloat() * 0.5f)
        drawCloud(cx, cy, s, color.copy(alpha = color.alpha * (0.75f + rand.nextFloat() * 0.25f)))
    }
}

private fun DrawScope.drawRidge(color: Color, snow: Color? = null) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h)
        RIDGE.forEach { (fx, fy) -> lineTo(w * fx, h * fy) }
        lineTo(w, h)
        close()
    }
    drawPath(path, color)
    if (snow != null) {
        for (i in 1 until RIDGE.size - 1) {
            val (fx, fy) = RIDGE[i]
            val (lfx, lfy) = RIDGE[i - 1]
            val (rfx, rfy) = RIDGE[i + 1]
            if (fy < lfy && fy < rfy) {
                val apexX = w * fx
                val apexY = h * fy
                val cap = 0.42f
                val left = Offset(w * (fx + (lfx - fx) * cap), h * (fy + (lfy - fy) * cap))
                val right = Offset(w * (fx + (rfx - fx) * cap), h * (fy + (rfy - fy) * cap))
                val midY = (left.y + right.y) / 2f + h * 0.015f
                val snowPath = Path().apply {
                    moveTo(apexX, apexY)
                    lineTo(right.x, right.y)
                    lineTo(apexX + w * 0.018f, midY)
                    lineTo(apexX, midY + h * 0.012f)
                    lineTo(apexX - w * 0.018f, midY)
                    lineTo(left.x, left.y)
                    close()
                }
                drawPath(snowPath, snow)
            }
        }
    }
}

private fun DrawScope.drawHillBand(
    baseY: Float,
    amp: Float,
    phase: Float,
    color: Color,
    freq: Float = 1.5f
) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h)
        val steps = 44
        for (i in 0..steps) {
            val fx = i / steps.toFloat()
            val fy = baseY + amp * sin((fx * freq * 2.0 * PI + phase)).toFloat()
            lineTo(w * fx, h * fy)
        }
        lineTo(w, h)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawGround(topColor: Color, bottomColor: Color, startY: Float = 0.82f) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = size.height * startY,
            endY = size.height
        ),
        topLeft = Offset(0f, size.height * startY),
        size = Size(size.width, size.height * (1f - startY))
    )
}

private fun DrawScope.drawStream(
    yFrac: Float,
    topColor: Color,
    bottomColor: Color,
    highlight: Color,
    topWidth: Float = 0.06f,
    bottomWidth: Float = 0.24f
) {
    val w = size.width
    val h = size.height
    val startY = h * yFrac
    val cx = w * 0.60f
    val path = Path().apply {
        moveTo(cx - w * topWidth * 0.5f, startY)
        cubicTo(
            cx + w * topWidth * 0.8f, h * (yFrac + 0.06f),
            cx - w * bottomWidth * 0.6f, h * (yFrac + 0.16f),
            cx - w * bottomWidth * 0.75f, h
        )
        lineTo(cx + w * bottomWidth * 1.1f, h)
        cubicTo(
            cx + w * bottomWidth * 0.35f, h * (yFrac + 0.14f),
            cx + w * topWidth * 1.7f, h * (yFrac + 0.06f),
            cx + w * topWidth * 0.5f, startY
        )
        close()
    }
    drawPath(path, brush = Brush.verticalGradient(listOf(topColor, bottomColor), startY = startY, endY = h))
    drawLine(
        color = highlight.copy(alpha = 0.75f),
        start = Offset(cx - w * 0.01f, startY + h * 0.01f),
        end = Offset(cx - w * 0.05f, h * 0.9f),
        strokeWidth = w * 0.006f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = highlight.copy(alpha = 0.5f),
        start = Offset(cx + w * 0.04f, startY + h * 0.03f),
        end = Offset(cx + w * 0.05f, h * 0.84f),
        strokeWidth = w * 0.004f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawRain(count: Int, color: Color, seed: Int = 4) {
    val rand = java.util.Random(seed.toLong())
    repeat(count) {
        val x = rand.nextFloat() * size.width * 1.1f - size.width * 0.05f
        val y = rand.nextFloat() * size.height * 0.8f
        val len = size.height * (0.05f + rand.nextFloat() * 0.06f)
        drawLine(
            color = color.copy(alpha = 0.35f + rand.nextFloat() * 0.45f),
            start = Offset(x, y),
            end = Offset(x - len * 0.25f, y + len),
            strokeWidth = (size.width * 0.0035f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowfall(count: Int, color: Color = Color.White, seed: Int = 9) {
    val rand = java.util.Random(seed.toLong())
    repeat(count) {
        val x = rand.nextFloat() * size.width
        val y = rand.nextFloat() * size.height * 0.95f
        val r = size.height * (0.004f + rand.nextFloat() * 0.010f)
        drawCircle(color.copy(alpha = 0.35f + rand.nextFloat() * 0.6f), radius = r, center = Offset(x, y))
    }
}

private fun DrawScope.drawStars(count: Int, color: Color, maxY: Float, seed: Int = 21) {
    val rand = java.util.Random(seed.toLong())
    repeat(count) {
        val x = rand.nextFloat() * size.width
        val y = rand.nextFloat() * size.height * maxY
        val r = size.height * (0.0025f + rand.nextFloat() * 0.004f)
        drawCircle(color.copy(alpha = 0.4f + rand.nextFloat() * 0.55f), radius = r, center = Offset(x, y))
    }
}

private fun DrawScope.drawFallingLeaves(count: Int, colors: List<Color>, seed: Int = 13) {
    val rand = java.util.Random(seed.toLong())
    repeat(count) {
        val x = rand.nextFloat() * size.width
        val y = size.height * (0.16f + rand.nextFloat() * 0.62f)
        val c = colors[rand.nextInt(colors.size)].copy(alpha = 0.85f)
        rotate(degrees = rand.nextFloat() * 180f, pivot = Offset(x, y)) {
            drawOval(
                color = c,
                topLeft = Offset(x - size.width * 0.008f, y - size.height * 0.014f),
                size = Size(size.width * 0.016f, size.height * 0.028f)
            )
        }
    }
}

private fun DrawScope.drawBirds(count: Int, yFrac: Float, xStart: Float, color: Color) {
    val w = size.width
    val h = size.height
    for (i in 0 until count) {
        val bx = w * (xStart + i * 0.07f)
        val by = h * (yFrac + (i % 2) * 0.05f)
        val s = h * 0.018f
        drawLine(color.copy(alpha = 0.7f), Offset(bx - s, by), Offset(bx, by - s * 0.45f), strokeWidth = w * 0.005f, cap = StrokeCap.Round)
        drawLine(color.copy(alpha = 0.7f), Offset(bx, by - s * 0.45f), Offset(bx + s, by), strokeWidth = w * 0.005f, cap = StrokeCap.Round)
    }
}

// ---------------------------------------------------------------------------
// Trees, houses, sheep, crops and harvest details
// ---------------------------------------------------------------------------

private val CANOPY_BLOBS = listOf(
    -0.55f to 0.12f,
    0.55f to 0.10f,
    0.00f to -0.30f,
    -0.35f to -0.22f,
    0.35f to -0.25f,
    0.00f to 0.15f,
    -0.22f to 0.28f,
    0.25f to 0.26f,
    0.00f to -0.55f
)

private fun DrawScope.drawTree(
    xFrac: Float,
    groundYFrac: Float,
    heightFrac: Float,
    canopyColors: List<Color>,
    trunkColor: Color,
    snowy: Boolean = false,
    blossom: Color? = null,
    fruit: Color? = null,
    bare: Boolean = false,
    seed: Int = 3
) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val groundY = h * groundYFrac
    val treeH = h * heightFrac
    drawLine(trunkColor, Offset(x, groundY), Offset(x, groundY - treeH * 0.55f), strokeWidth = treeH * 0.1f, cap = StrokeCap.Round)
    val branchTop = groundY - treeH * 0.38f
    drawLine(trunkColor, Offset(x, branchTop), Offset(x - treeH * 0.22f, branchTop - treeH * 0.25f), strokeWidth = treeH * 0.04f, cap = StrokeCap.Round)
    drawLine(trunkColor, Offset(x, branchTop), Offset(x + treeH * 0.22f, branchTop - treeH * 0.25f), strokeWidth = treeH * 0.04f, cap = StrokeCap.Round)
    if (bare) {
        drawLine(trunkColor, Offset(x - treeH * 0.14f, branchTop - treeH * 0.16f), Offset(x - treeH * 0.34f, branchTop - treeH * 0.36f), strokeWidth = treeH * 0.025f, cap = StrokeCap.Round)
        drawLine(trunkColor, Offset(x + treeH * 0.14f, branchTop - treeH * 0.16f), Offset(x + treeH * 0.34f, branchTop - treeH * 0.36f), strokeWidth = treeH * 0.025f, cap = StrokeCap.Round)
        return
    }
    val cy = groundY - treeH * 0.68f
    val r = treeH * 0.24f
    CANOPY_BLOBS.forEachIndexed { idx, (ox, oy) ->
        val color = canopyColors[idx % canopyColors.size]
        drawCircle(color, radius = r * (0.72f + (idx % 3) * 0.12f), center = Offset(x + ox * r, cy + oy * r))
    }
    if (snowy) {
        drawOval(Color(0xFFF4F8FC), topLeft = Offset(x - r * 0.85f, cy - r * 0.95f), size = Size(r * 1.6f, r * 0.55f))
        drawOval(Color(0xFFF4F8FC), topLeft = Offset(x + r * 0.05f, cy - r * 1.05f), size = Size(r * 1.2f, r * 0.45f))
    }
    val rand = java.util.Random(seed.toLong())
    if (blossom != null) {
        repeat(14) {
            val a = rand.nextFloat() * 2f * PI.toFloat()
            val d = r * (0.25f + rand.nextFloat() * 0.85f)
            drawCircle(
                color = blossom.copy(alpha = 0.9f),
                radius = w * 0.006f * (0.7f + rand.nextFloat()),
                center = Offset(x + cos(a) * d, cy + sin(a) * d * 0.7f)
            )
        }
    }
    if (fruit != null) {
        repeat(8) {
            val a = rand.nextFloat() * 2f * PI.toFloat()
            val d = r * (0.35f + rand.nextFloat() * 0.7f)
            drawCircle(fruit, radius = w * 0.010f, center = Offset(x + cos(a) * d, cy + sin(a) * d * 0.7f))
        }
    }
}

private fun DrawScope.drawHouse(
    xFrac: Float,
    groundYFrac: Float,
    widthFrac: Float,
    heightFrac: Float,
    wall: Color,
    roof: Color,
    window: Color,
    snowy: Boolean = false,
    smoke: Boolean = false
) {
    val w = size.width
    val h = size.height
    val cx = w * xFrac
    val baseY = h * groundYFrac
    val hw = w * widthFrac * 0.5f
    val hh = h * heightFrac
    drawRect(wall, Offset(cx - hw, baseY - hh), Size(hw * 2f, hh))
    val roofPath = Path().apply {
        moveTo(cx - hw * 1.15f, baseY - hh)
        lineTo(cx, baseY - hh - h * 0.085f)
        lineTo(cx + hw * 1.15f, baseY - hh)
        close()
    }
    drawPath(roofPath, roof)
    if (snowy) {
        val snowRoof = Path().apply {
            moveTo(cx - hw * 1.15f, baseY - hh)
            lineTo(cx, baseY - hh - h * 0.085f)
            lineTo(cx + hw * 1.15f, baseY - hh)
            lineTo(cx + hw * 0.9f, baseY - hh + h * 0.022f)
            lineTo(cx, baseY - hh - h * 0.055f)
            lineTo(cx - hw * 0.9f, baseY - hh + h * 0.022f)
            close()
        }
        drawPath(snowRoof, Color(0xFFF7FAFF))
    }
    val winSize = min(hw * 0.65f, hh * 0.42f)
    val winTop = baseY - hh * 0.68f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(window.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, winTop + winSize / 2f),
            radius = hw * 1.9f
        ),
        radius = hw * 1.9f,
        center = Offset(cx, winTop + winSize / 2f)
    )
    drawRect(window, Offset(cx - winSize / 2f, winTop), Size(winSize, winSize))
    drawLine(Color(0xFF5A4638), Offset(cx, winTop), Offset(cx, winTop + winSize), strokeWidth = w * 0.004f)
    drawLine(Color(0xFF5A4638), Offset(cx - winSize / 2f, winTop + winSize / 2f), Offset(cx + winSize / 2f, winTop + winSize / 2f), strokeWidth = w * 0.004f)
    if (smoke) {
        drawCircle(Color.White.copy(alpha = 0.20f), h * 0.020f, Offset(cx + hw * 0.35f, baseY - hh - h * 0.15f))
        drawCircle(Color.White.copy(alpha = 0.15f), h * 0.027f, Offset(cx + hw * 0.48f, baseY - hh - h * 0.22f))
        drawCircle(Color.White.copy(alpha = 0.11f), h * 0.035f, Offset(cx + hw * 0.62f, baseY - hh - h * 0.30f))
    }
}

private fun DrawScope.drawSheep(
    xFrac: Float,
    yFrac: Float,
    sizeFrac: Float,
    wool: Color = Color(0xFFF5F1E8),
    face: Color = Color(0xFF3B3A36),
    facingRight: Boolean = true
) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * sizeFrac
    val dir = if (facingRight) 1f else -1f
    drawLine(face, Offset(x - s * 0.25f, y - s * 0.05f), Offset(x - s * 0.25f, y + s * 0.22f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
    drawLine(face, Offset(x + s * 0.22f, y - s * 0.05f), Offset(x + s * 0.22f, y + s * 0.22f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
    drawOval(wool, topLeft = Offset(x - s * 0.55f, y - s * 0.42f), size = Size(s * 1.1f, s * 0.66f))
    drawCircle(wool, s * 0.26f, Offset(x - s * 0.3f, y - s * 0.32f))
    drawCircle(wool, s * 0.28f, Offset(x + s * 0.05f, y - s * 0.42f))
    drawCircle(wool, s * 0.24f, Offset(x + s * 0.32f, y - s * 0.3f))
    val hx = x + dir * s * 0.55f
    drawCircle(face, s * 0.19f, Offset(hx, y - s * 0.26f))
    drawOval(face, topLeft = Offset(hx - s * 0.06f, y - s * 0.42f), size = Size(s * 0.16f, s * 0.08f))
}

private fun DrawScope.drawGrass(
    count: Int,
    topY: Float,
    color: Color,
    tipColor: Color = color,
    heightFrac: Float = 0.12f,
    seed: Int = 7,
    strokeFrac: Float = 0.005f
) {
    val rand = java.util.Random(seed.toLong())
    val w = size.width
    val h = size.height
    repeat(count) {
        val depth = rand.nextFloat()
        val x = rand.nextFloat() * w
        val baseY = h * (topY + (1f - topY) * (0.05f + 0.95f * depth))
        val len = h * heightFrac * (0.45f + depth) * (0.7f + rand.nextFloat() * 0.6f)
        val lean = (rand.nextFloat() - 0.5f) * len * 0.5f
        val alpha = 0.5f + 0.5f * depth
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(x, baseY),
            end = Offset(x + lean, baseY - len),
            strokeWidth = w * strokeFrac * (0.6f + depth),
            cap = StrokeCap.Round
        )
        if (tipColor != color) {
            drawCircle(tipColor.copy(alpha = alpha), radius = w * strokeFrac * 1.4f, center = Offset(x + lean, baseY - len))
        }
    }
}

private fun DrawScope.drawWheat(
    count: Int,
    topY: Float,
    stalkColor: Color,
    headColor: Color,
    heightFrac: Float = 0.16f,
    seed: Int = 11
) {
    val rand = java.util.Random(seed.toLong())
    val w = size.width
    val h = size.height
    repeat(count) {
        val depth = rand.nextFloat()
        val x = rand.nextFloat() * w
        val baseY = h * (topY + (1f - topY) * (0.05f + 0.95f * depth))
        val len = h * heightFrac * (0.45f + depth) * (0.7f + rand.nextFloat() * 0.55f)
        val lean = (rand.nextFloat() - 0.5f) * len * 0.4f
        val alpha = 0.55f + 0.45f * depth
        val tip = Offset(x + lean, baseY - len)
        drawLine(
            color = stalkColor.copy(alpha = alpha),
            start = Offset(x, baseY),
            end = tip,
            strokeWidth = w * 0.0035f * (0.6f + depth),
            cap = StrokeCap.Round
        )
        rotate(degrees = (lean / len) * 35f, pivot = tip) {
            drawOval(
                color = headColor.copy(alpha = alpha),
                topLeft = Offset(tip.x - w * 0.006f, tip.y - h * 0.03f),
                size = Size(w * 0.012f, h * 0.045f)
            )
        }
    }
}

private fun DrawScope.drawFlowers(
    count: Int,
    topY: Float,
    stemColor: Color,
    colors: List<Color>,
    seed: Int = 5,
    maxHeightFrac: Float = 0.07f
) {
    val rand = java.util.Random(seed.toLong())
    val w = size.width
    val h = size.height
    repeat(count) {
        val depth = rand.nextFloat()
        val x = rand.nextFloat() * w
        val baseY = h * (topY + (1f - topY) * (0.1f + 0.9f * depth))
        val len = h * maxHeightFrac * (0.5f + depth) * (0.7f + rand.nextFloat() * 0.5f)
        drawLine(
            color = stemColor.copy(alpha = 0.85f),
            start = Offset(x, baseY),
            end = Offset(x, baseY - len),
            strokeWidth = w * 0.003f * (0.7f + depth),
            cap = StrokeCap.Round
        )
        val c = colors[rand.nextInt(colors.size)]
        val r = w * 0.009f * (0.7f + depth * 0.8f)
        drawCircle(c, radius = r, center = Offset(x, baseY - len))
        drawCircle(Color.White.copy(alpha = 0.75f), radius = r * 0.32f, center = Offset(x, baseY - len))
    }
}

private fun DrawScope.drawBonfire(xFrac: Float, groundYFrac: Float, scale: Float) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * groundYFrac
    val s = h * scale
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x66FFB347), Color.Transparent),
            center = Offset(x, y - s * 0.5f),
            radius = s * 1.9f
        ),
        radius = s * 1.9f,
        center = Offset(x, y - s * 0.5f)
    )
    val flameOuter = Path().apply {
        moveTo(x, y - s * 1.15f)
        cubicTo(x + s * 0.6f, y - s * 0.55f, x + s * 0.48f, y, x, y)
        cubicTo(x - s * 0.52f, y, x - s * 0.58f, y - s * 0.55f, x, y - s * 1.15f)
        close()
    }
    drawPath(flameOuter, Color(0xFFE86A2A))
    val flameInner = Path().apply {
        moveTo(x, y - s * 0.72f)
        cubicTo(x + s * 0.32f, y - s * 0.38f, x + s * 0.26f, y - s * 0.06f, x, y - s * 0.06f)
        cubicTo(x - s * 0.28f, y - s * 0.06f, x - s * 0.3f, y - s * 0.42f, x, y - s * 0.72f)
        close()
    }
    drawPath(flameInner, Color(0xFFFFC857))
    drawLine(Color(0xFF5A3A22), Offset(x - s * 0.5f, y), Offset(x + s * 0.45f, y - s * 0.12f), strokeWidth = s * 0.14f, cap = StrokeCap.Round)
    drawLine(Color(0xFF6B472B), Offset(x - s * 0.45f, y - s * 0.12f), Offset(x + s * 0.5f, y), strokeWidth = s * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.drawHarvester(xFrac: Float, yFrac: Float, scale: Float, color: Color) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * scale
    drawRect(color, Offset(x - s * 0.9f, y - s * 0.55f), Size(s * 1.2f, s * 0.5f))
    drawRect(color, Offset(x - s * 0.45f, y - s * 0.85f), Size(s * 0.55f, s * 0.35f))
    drawRect(Color(0xFFFFE9BE).copy(alpha = 0.8f), Offset(x - s * 0.34f, y - s * 0.78f), Size(s * 0.32f, s * 0.2f))
    drawRect(color, Offset(x - s * 1.65f, y - s * 0.25f), Size(s * 0.9f, s * 0.12f))
    drawCircle(color, s * 0.22f, Offset(x - s * 1.35f, y - s * 0.32f), style = Stroke(s * 0.07f))
    drawCircle(color, s * 0.26f, Offset(x - s * 0.55f, y))
    drawCircle(color, s * 0.18f, Offset(x + s * 0.1f, y))
}

private fun DrawScope.drawSheaf(xFrac: Float, yFrac: Float, scale: Float, straw: Color, tie: Color) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * scale
    for (i in -3..3) {
        val fx = x + i * s * 0.075f
        drawLine(straw, Offset(x, y), Offset(fx, y - s), strokeWidth = s * 0.045f, cap = StrokeCap.Round)
        drawOval(straw, topLeft = Offset(fx - s * 0.035f, y - s * 1.15f), size = Size(s * 0.07f, s * 0.24f))
    }
    drawLine(tie, Offset(x - s * 0.11f, y - s * 0.36f), Offset(x + s * 0.11f, y - s * 0.36f), strokeWidth = s * 0.085f, cap = StrokeCap.Round)
}

private fun DrawScope.drawWatermelon(xFrac: Float, yFrac: Float, scale: Float, rind: Color, stripe: Color) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * scale
    drawCircle(rind, s, Offset(x, y))
    val circlePath = Path().apply { addOval(Rect(x - s, y - s, x + s, y + s)) }
    clipPath(circlePath) {
        drawOval(stripe, topLeft = Offset(x - s * 0.52f, y - s * 1.1f), size = Size(s * 0.2f, s * 2.2f), style = Stroke(s * 0.09f))
        drawOval(stripe, topLeft = Offset(x - s * 0.1f, y - s * 1.1f), size = Size(s * 0.2f, s * 2.2f), style = Stroke(s * 0.09f))
        drawOval(stripe, topLeft = Offset(x + s * 0.32f, y - s * 1.1f), size = Size(s * 0.2f, s * 2.2f), style = Stroke(s * 0.09f))
    }
    drawCircle(Color.White.copy(alpha = 0.2f), radius = s * 0.34f, center = Offset(x - s * 0.32f, y - s * 0.34f))
    drawLine(Color(0xFF2A3D2A), Offset(x, y - s), Offset(x + s * 0.12f, y - s * 1.16f), strokeWidth = s * 0.09f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBasket(xFrac: Float, yFrac: Float, scale: Float, wood: Color, grape: Color) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * scale
    val basketPath = Path().apply {
        moveTo(x - s * 0.45f, y - s * 0.5f)
        lineTo(x + s * 0.45f, y - s * 0.5f)
        lineTo(x + s * 0.34f, y)
        lineTo(x - s * 0.34f, y)
        close()
    }
    drawPath(basketPath, wood)
    drawLine(wood.copy(alpha = 0.55f), Offset(x - s * 0.41f, y - s * 0.33f), Offset(x + s * 0.41f, y - s * 0.33f), strokeWidth = s * 0.045f)
    drawLine(wood.copy(alpha = 0.55f), Offset(x - s * 0.38f, y - s * 0.16f), Offset(x + s * 0.38f, y - s * 0.16f), strokeWidth = s * 0.045f)
    val grapes = listOf(
        -0.24f to -0.62f, 0f to -0.74f, 0.24f to -0.60f,
        -0.12f to -0.52f, 0.12f to -0.5f, 0f to -0.6f
    )
    grapes.forEach { (gx, gy) -> drawCircle(grape, s * 0.14f, Offset(x + gx * s, y + gy * s)) }
    drawArc(
        color = wood,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(x - s * 0.32f, y - s * 0.98f),
        size = Size(s * 0.64f, s * 0.75f),
        style = Stroke(s * 0.06f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawVineyard(groundY: Float, leaf: Color, leafDark: Color, grape: Color, wood: Color) {
    val w = size.width
    val h = size.height
    val gy = h * groundY
    for (i in 0..3) {
        val px = w * (0.08f + i * 0.26f)
        drawLine(wood, Offset(px, gy - h * 0.20f), Offset(px, gy + h * 0.03f), strokeWidth = w * 0.008f, cap = StrokeCap.Round)
    }
    drawLine(wood.copy(alpha = 0.75f), Offset(w * 0.08f, gy - h * 0.15f), Offset(w * 0.86f, gy - h * 0.15f), strokeWidth = w * 0.004f)
    for (i in 0 until 4) {
        val cx = w * (0.19f + i * 0.23f)
        val cy = gy - h * 0.09f
        val r = h * 0.055f
        drawLine(wood, Offset(cx, gy), Offset(cx, cy), strokeWidth = w * 0.007f, cap = StrokeCap.Round)
        drawCircle(leafDark, r * 1.1f, Offset(cx - r * 0.8f, cy + r * 0.2f))
        drawCircle(leaf, r * 1.15f, Offset(cx, cy - r * 0.25f))
        drawCircle(leafDark, r * 1.05f, Offset(cx + r * 0.85f, cy + r * 0.15f))
        drawCircle(leaf, r * 0.95f, Offset(cx - r * 0.35f, cy - r * 0.6f))
        drawCircle(leaf, r * 0.9f, Offset(cx + r * 0.4f, cy - r * 0.5f))
        val clusters = listOf(-0.55f to 0.55f, 0.35f to 0.45f)
        clusters.forEach { (gx, gyOff) ->
            val bx = cx + gx * r
            val by = cy + gyOff * r
            val offsets = listOf(0f to 0f, -0.35f to 0.1f, 0.35f to 0.1f, -0.18f to 0.4f, 0.2f to 0.38f, 0f to 0.72f)
            offsets.forEach { (ox, oy) ->
                drawCircle(grape, r * 0.24f, Offset(bx + ox * r, by + oy * r))
            }
        }
    }
}

private fun DrawScope.drawBeehive(xFrac: Float, yFrac: Float, scale: Float, body: Color, roof: Color, entrance: Color) {
    val w = size.width
    val h = size.height
    val x = w * xFrac
    val y = h * yFrac
    val s = h * scale
    drawRect(body, Offset(x - s * 0.5f, y - s * 0.7f), Size(s, s * 0.7f))
    val roofPath = Path().apply {
        moveTo(x - s * 0.6f, y - s * 0.7f)
        lineTo(x, y - s * 0.95f)
        lineTo(x + s * 0.6f, y - s * 0.7f)
        close()
    }
    drawPath(roofPath, roof)
    drawRect(entrance, Offset(x - s * 0.14f, y - s * 0.2f), Size(s * 0.28f, s * 0.1f))
    drawLine(body.copy(alpha = 0.35f), Offset(x - s * 0.5f, y - s * 0.38f), Offset(x + s * 0.5f, y - s * 0.38f), strokeWidth = s * 0.04f)
}

private fun DrawScope.drawPlowedRows(topY: Float, dark: Color, light: Color) {
    val w = size.width
    val h = size.height
    drawRect(light, topLeft = Offset(0f, h * topY), size = Size(w, h * (1f - topY)))
    val rows = 7
    for (i in 0 until rows) {
        val t = i / (rows - 1f)
        val y = h * (topY + (1f - topY) * (0.08f + 0.9f * t))
        drawLine(
            color = dark.copy(alpha = 0.65f),
            start = Offset(0f, y),
            end = Offset(w, y + h * 0.012f * t),
            strokeWidth = h * (0.012f + 0.018f * t),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowPatches() {
    val w = size.width
    val h = size.height
    val patches = listOf(
        Triple(0.18f, 0.72f, 0.12f),
        Triple(0.42f, 0.68f, 0.10f),
        Triple(0.68f, 0.71f, 0.14f),
        Triple(0.32f, 0.79f, 0.16f),
        Triple(0.80f, 0.79f, 0.12f)
    )
    patches.forEach { (x, y, s) ->
        drawOval(
            color = Color(0xFFF4F8FC).copy(alpha = 0.9f),
            topLeft = Offset(w * (x - s / 2f), h * (y - 0.018f)),
            size = Size(w * s, h * 0.038f)
        )
    }
}

// ---------------------------------------------------------------------------
// Monthly scenes (1 = Xakelêve ... 12 = Reşeme)
// ---------------------------------------------------------------------------

// 1 — Xakelêve (March): Newroz, spring showers, melting snow, sprouting fields and red tulips.
private fun DrawScope.sceneXakelave() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF3F87BE), Color(0xFFD6ECF6))
    drawSun(w * 0.76f, h * 0.20f, h * 0.065f, Color(0xFFFFE7A8), rays = true)
    drawClouds(3, Color(0xFFF4F8FB), 0.20f, 0.085f, seed = 2)
    drawRidge(Color(0xFF6F8FA6), snow = Color(0xFFF4F8FC))
    drawHillBand(0.60f, 0.022f, 0.6f, Color(0xFF6FA968), freq = 1.3f)
    drawHillBand(0.68f, 0.026f, 2.4f, Color(0xFF5B9A52), freq = 1.5f)
    drawGround(Color(0xFF4E8E47), Color(0xFF3E7B3B), 0.80f)
    drawTree(0.12f, 0.73f, 0.26f, listOf(Color(0xFF6FA95A), Color(0xFF84BE68), Color(0xFF5B9750)), Color(0xFF4A3A2C), blossom = Color(0xFFF6C6D4), seed = 4)
    drawTree(0.55f, 0.71f, 0.20f, listOf(Color(0xFF6FA95A), Color(0xFF84BE68)), Color(0xFF4A3A2C), blossom = Color(0xFFF6F0F2), seed = 5)
    drawBonfire(0.80f, 0.86f, 0.13f)
    drawGrass(80, 0.83f, Color(0xFF3E7D3C), Color(0xFFA9D86A), heightFrac = 0.10f, seed = 12, strokeFrac = 0.0045f)
    drawFlowers(26, 0.84f, Color(0xFF3E7D3C), listOf(Color(0xFFD8453A), Color(0xFFE86A4A), Color(0xFFF2C14E)), seed = 18, maxHeightFrac = 0.075f)
    drawRain(18, Color(0xFFE9F4FA), seed = 6)
    drawBirds(3, 0.30f, 0.50f, Color(0xFF3D4A57))
}

// 2 — Gulan (April): April showers, blossoming orchards, bees and wildflowers.
private fun DrawScope.sceneGulan() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF4D9AD0), Color(0xFFE2F2FA))
    drawSun(w * 0.22f, h * 0.18f, h * 0.07f, Color(0xFFFFEDB5), rays = true)
    drawClouds(4, Color(0xFFFFFFFF), 0.18f, 0.09f, seed = 3)
    drawRidge(Color(0xFF6F94AD), snow = Color(0xFFFFFFFF))
    drawHillBand(0.60f, 0.022f, 1.2f, Color(0xFF79B46F), freq = 1.3f)
    drawHillBand(0.69f, 0.026f, 3.0f, Color(0xFF66A65C), freq = 1.5f)
    drawGround(Color(0xFF5A9B52), Color(0xFF47883F), 0.81f)
    drawTree(0.15f, 0.75f, 0.27f, listOf(Color(0xFFE9A9BD), Color(0xFFF6C9D8), Color(0xFFD98CA8)), Color(0xFF4A3A2C), blossom = Color(0xFFFFF3F6), seed = 8)
    drawTree(0.40f, 0.73f, 0.23f, listOf(Color(0xFFEFAFC4), Color(0xFFF8D4E0), Color(0xFFDD95B0)), Color(0xFF4A3A2C), blossom = Color(0xFFFFF8FA), seed = 9)
    drawTree(0.88f, 0.76f, 0.25f, listOf(Color(0xFFE9A9BD), Color(0xFFF6C9D8), Color(0xFFD98CA8)), Color(0xFF4A3A2C), blossom = Color(0xFFFFF3F6), seed = 10)
    drawBeehive(0.65f, 0.80f, 0.075f, Color(0xFFF2C14E), Color(0xFF8A5A32), Color(0xFF3E2E22))
    drawBeehive(0.72f, 0.82f, 0.065f, Color(0xFF7FB7D9), Color(0xFF8A5A32), Color(0xFF3E2E22))
    drawGrass(70, 0.84f, Color(0xFF3E7D3C), Color(0xFFB7E07A), heightFrac = 0.10f, seed = 15)
    drawFlowers(34, 0.84f, Color(0xFF3E7D3C), listOf(Color(0xFFF29AB5), Color(0xFFFFFFFF), Color(0xFFF2C14E), Color(0xFFB7A2E0)), seed = 21, maxHeightFrac = 0.085f)
    drawRain(16, Color(0xFFFFFFFF), seed = 8)
    drawBirds(2, 0.30f, 0.55f, Color(0xFF3D4A57))
}

// 3 — Cozerdan (May): lush green terraced fields, village, sheep and wildflowers.
private fun DrawScope.sceneCozerdan() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF2F88C9), Color(0xFFD9EEF8))
    drawSun(w * 0.78f, h * 0.17f, h * 0.07f, Color(0xFFFFF0C2), rays = true)
    drawClouds(2, Color(0xFFFFFFFF), 0.16f, 0.075f, seed = 4)
    drawRidge(Color(0xFF6F90AA), snow = Color(0xFFFFFFFF))
    drawHillBand(0.56f, 0.018f, 0.4f, Color(0xFF7FB268), freq = 1.2f)
    drawHillBand(0.63f, 0.022f, 2.0f, Color(0xFF96C46F), freq = 1.4f)
    drawHillBand(0.71f, 0.02f, 3.4f, Color(0xFF68A557), freq = 1.6f)
    drawGround(Color(0xFF5C9A4F), Color(0xFF4A8643), 0.82f)
    drawHouse(0.82f, 0.75f, 0.10f, 0.07f, Color(0xFFD9C7A7), Color(0xFF8A5A3B), Color(0xFF6B4A2E))
    drawTree(0.12f, 0.76f, 0.25f, listOf(Color(0xFF5E9A4F), Color(0xFF72AD5B), Color(0xFF4C8544)), Color(0xFF4A3A2C), seed = 6)
    drawTree(0.67f, 0.73f, 0.20f, listOf(Color(0xFF5E9A4F), Color(0xFF72AD5B), Color(0xFF4C8544)), Color(0xFF4A3A2C), seed = 7)
    drawSheep(0.46f, 0.84f, 0.07f, facingRight = true)
    drawSheep(0.55f, 0.86f, 0.055f, facingRight = false)
    drawSheep(0.38f, 0.86f, 0.05f, facingRight = true)
    drawGrass(75, 0.84f, Color(0xFF3E7D3C), Color(0xFFB7E07A), heightFrac = 0.09f, seed = 22)
    drawFlowers(26, 0.85f, Color(0xFF3E7D3C), listOf(Color(0xFFF2C14E), Color(0xFFE86A8A), Color(0xFFFFFFFF)), seed = 23, maxHeightFrac = 0.07f)
    drawBirds(3, 0.28f, 0.50f, Color(0xFF3D4A57))
}

// 4 — Pûşper (June): cherry harvest, green-gold wheat and warm summer light.
private fun DrawScope.scenePusper() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF2E7FC2), Color(0xFFFCE2AE))
    drawSun(w * 0.20f, h * 0.19f, h * 0.085f, Color(0xFFFFE39C), rays = true, glowAlpha = 0.4f)
    drawClouds(2, Color(0xFFFFF7E8), 0.17f, 0.07f, seed = 5)
    drawRidge(Color(0xFF7A94A6), snow = Color(0xFFEFF4F7))
    drawHillBand(0.60f, 0.022f, 0.8f, Color(0xFFA7B45C), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.8f, Color(0xFF8FA94F), freq = 1.5f)
    drawGround(Color(0xFFB7A84F), Color(0xFF8E8A3F), 0.82f)
    val cherryCanopy = listOf(Color(0xFF5E9A4F), Color(0xFF72AD5B), Color(0xFF4C8544))
    drawTree(0.15f, 0.74f, 0.27f, cherryCanopy, Color(0xFF4A3A2C), fruit = Color(0xFFD8343E), seed = 14)
    drawTree(0.86f, 0.75f, 0.25f, cherryCanopy, Color(0xFF4A3A2C), fruit = Color(0xFFD8343E), seed = 15)
    drawTree(0.66f, 0.71f, 0.18f, cherryCanopy, Color(0xFF4A3A2C), fruit = Color(0xFFC42A35), seed = 16)
    drawWheat(80, 0.82f, Color(0xFF9A9A3F), Color(0xFFD9C15A), heightFrac = 0.13f, seed = 31)
    drawBirds(2, 0.27f, 0.52f, Color(0xFF4D4336))
}

// 5 — Gelawêj (July): hot sun and golden wheat fields ready for harvest.
private fun DrawScope.sceneGelavej() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF2C77B5), Color(0xFFFFCE85))
    drawSun(w * 0.76f, h * 0.19f, h * 0.09f, Color(0xFFFFD36B), rays = true, glowAlpha = 0.45f)
    drawClouds(1, Color(0xFFFFE8C2).copy(alpha = 0.8f), 0.15f, 0.06f, seed = 6)
    drawRidge(Color(0xFFB08A63))
    drawHillBand(0.60f, 0.02f, 1.0f, Color(0xFFD2A653), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.6f, Color(0xFFC38E3F), freq = 1.5f)
    drawGround(Color(0xFFD8A945), Color(0xFFB98531), 0.80f)
    drawWheat(85, 0.78f, Color(0xFFC6932F), Color(0xFFF2D06B), heightFrac = 0.12f, seed = 32)
    drawHarvester(0.72f, 0.85f, 0.085f, Color(0xFF4A3B2D))
    drawWheat(120, 0.84f, Color(0xFFC6932F), Color(0xFFF2D06B), heightFrac = 0.15f, seed = 33)
    drawWheat(60, 0.90f, Color(0xFFB27F26), Color(0xFFEAC158), heightFrac = 0.16f, seed = 34)
    drawBirds(2, 0.28f, 0.35f, Color(0xFF6B4D2E))
}

// 6 — Xermanan (August): threshing and harvest, wheat sheaves, ripe melons.
private fun DrawScope.sceneXermanan() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF2477B4), Color(0xFFFFC56E))
    drawSun(w * 0.22f, h * 0.19f, h * 0.09f, Color(0xFFFFC44F), rays = true, glowAlpha = 0.45f)
    drawClouds(1, Color(0xFFFFE6BE).copy(alpha = 0.75f), 0.16f, 0.06f, seed = 7)
    drawRidge(Color(0xFFB58C5B))
    drawHillBand(0.60f, 0.02f, 1.4f, Color(0xFFDDAF4E), freq = 1.3f)
    drawHillBand(0.69f, 0.022f, 3.0f, Color(0xFFCE9537), freq = 1.5f)
    drawGround(Color(0xFFDCA63F), Color(0xFFBC822B), 0.80f)
    drawSheaf(0.18f, 0.89f, 0.12f, Color(0xFFD9B24A), Color(0xFF9A6A2C))
    drawSheaf(0.34f, 0.91f, 0.10f, Color(0xFFE2BD58), Color(0xFF9A6A2C))
    drawSheaf(0.52f, 0.88f, 0.11f, Color(0xFFD9B24A), Color(0xFF9A6A2C))
    drawWheat(90, 0.83f, Color(0xFFB9852B), Color(0xFFF0CF6E), heightFrac = 0.12f, seed = 36)
    drawWatermelon(0.78f, 0.93f, 0.105f, Color(0xFF2F6B3A), Color(0xFF1F4D2B))
    drawWatermelon(0.90f, 0.95f, 0.075f, Color(0xFF3B7C46), Color(0xFF1F4D2B))
}

// 7 — Rezber (September): grape and pomegranate harvest in the vineyards.
private fun DrawScope.sceneRezber() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF3A86B8), Color(0xFFFFE3AE))
    drawSun(w * 0.76f, h * 0.18f, h * 0.075f, Color(0xFFFFE19A), rays = true)
    drawClouds(2, Color(0xFFFFF4E2), 0.17f, 0.07f, seed = 8)
    drawRidge(Color(0xFF839077))
    drawHillBand(0.60f, 0.022f, 0.9f, Color(0xFF9AA85A), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.7f, Color(0xFF82974A), freq = 1.5f)
    drawGround(Color(0xFF7E8E43), Color(0xFF5E6E32), 0.80f)
    drawTree(0.88f, 0.76f, 0.26f, listOf(Color(0xFF5E8C45), Color(0xFF759E52), Color(0xFF4D7A3B)), Color(0xFF4D3A2A), fruit = Color(0xFFC92F3A), seed = 19)
    drawVineyard(0.86f, Color(0xFF4F8A3D), Color(0xFF3D7030), Color(0xFF6E3E8E), Color(0xFF6B4A2E))
    drawBasket(0.74f, 0.98f, 0.10f, Color(0xFF8A5A32), Color(0xFF6E3E8E))
    drawBirds(2, 0.26f, 0.30f, Color(0xFF4D4336))
}

// 8 — Gellarêzan (October): golden oaks, falling leaves and freshly ploughed fields.
private fun DrawScope.sceneGellarezan() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF6F93AD), Color(0xFFF8CF8B))
    drawSun(w * 0.26f, h * 0.22f, h * 0.075f, Color(0xFFFFD27A), rays = true, glowAlpha = 0.4f)
    drawClouds(3, Color(0xFFF3E6D3), 0.18f, 0.08f, seed = 9)
    drawRidge(Color(0xFF8C7B62))
    drawHillBand(0.59f, 0.022f, 0.8f, Color(0xFFC08A45), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.6f, Color(0xFFA66E35), freq = 1.5f)
    drawGround(Color(0xFF8A6138), Color(0xFF6E4B2C), 0.80f)
    val autumn = listOf(Color(0xFFD97A2B), Color(0xFFE8A33D), Color(0xFFC45A2A), Color(0xFFF0B84E))
    drawTree(0.14f, 0.75f, 0.30f, autumn, Color(0xFF5A3E2A), seed = 24)
    drawTree(0.40f, 0.72f, 0.22f, autumn, Color(0xFF5A3E2A), seed = 25)
    drawTree(0.87f, 0.76f, 0.27f, autumn, Color(0xFF5A3E2A), seed = 26)
    drawPlowedRows(0.83f, Color(0xFF6B4A2E), Color(0xFF8A633F))
    drawGrass(45, 0.86f, Color(0xFF5E8E3F), Color(0xFF9CCB62), heightFrac = 0.055f, seed = 42, strokeFrac = 0.0035f)
    drawFallingLeaves(22, autumn, seed = 41)
}

// 9 — Sermawez (November): cold rains, first snow on the peaks and ploughed fields.
private fun DrawScope.sceneSermawez() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF5C6F82), Color(0xFFB9C7CF))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF2DD).copy(alpha = 0.35f), Color.Transparent),
            center = Offset(w * 0.72f, h * 0.2f),
            radius = h * 0.35f
        ),
        radius = h * 0.35f,
        center = Offset(w * 0.72f, h * 0.2f)
    )
    drawClouds(5, Color(0xFF8E9BA6), 0.16f, 0.11f, seed = 10)
    drawClouds(3, Color(0xFF6E7C88), 0.24f, 0.10f, seed = 11)
    drawRidge(Color(0xFF63717D), snow = Color(0xFFE9F0F5))
    drawHillBand(0.60f, 0.02f, 0.9f, Color(0xFF7A8058), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.7f, Color(0xFF6C6F4A), freq = 1.5f)
    drawPlowedRows(0.78f, Color(0xFF4A3726), Color(0xFF6F5339))
    drawTree(0.13f, 0.74f, 0.23f, listOf(Color(0xFFB07A35), Color(0xFF9A6A32), Color(0xFFC4923F)), Color(0xFF4B382A), seed = 27)
    drawTree(0.88f, 0.75f, 0.22f, listOf(Color(0xFFA87535), Color(0xFF8A5F30)), Color(0xFF4B382A), seed = 28)
    drawTree(0.38f, 0.72f, 0.17f, listOf(Color(0xFF8A7A66)), Color(0xFF3E3229), bare = true)
    drawGrass(40, 0.86f, Color(0xFF5D7A45), Color(0xFF9EC478), heightFrac = 0.045f, seed = 44, strokeFrac = 0.003f)
    drawRain(42, Color(0xFFDCE8EE), seed = 12)
}

// 10 — Befranbar (December): snowfall over a Kurdish village with glowing windows.
private fun DrawScope.sceneBefranbar() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF4E6888), Color(0xFFBFD0E0))
    drawClouds(4, Color(0xFFDDE5EC), 0.14f, 0.10f, seed = 13)
    drawClouds(2, Color(0xFFAEBBC8), 0.22f, 0.09f, seed = 14)
    drawRidge(Color(0xFF6D8097), snow = Color(0xFFF6FAFF))
    drawHillBand(0.60f, 0.02f, 0.7f, Color(0xFFDCE8F2), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.5f, Color(0xFFEDF3F9), freq = 1.5f)
    drawGround(Color(0xFFE9F1F8), Color(0xFFCBDDEC), 0.80f)
    drawTree(0.12f, 0.75f, 0.26f, listOf(Color(0xFF5A6E60), Color(0xFF4B5E52)), Color(0xFF3E332B), snowy = true, seed = 30)
    drawTree(0.88f, 0.76f, 0.25f, listOf(Color(0xFF566A5D), Color(0xFF45574C)), Color(0xFF3E332B), snowy = true, seed = 31)
    drawHouse(0.28f, 0.78f, 0.11f, 0.075f, Color(0xFFD9C7A7), Color(0xFF5A4A40), Color(0xFFFFC857), snowy = true, smoke = true)
    drawHouse(0.45f, 0.80f, 0.14f, 0.095f, Color(0xFFCBB594), Color(0xFF4E4038), Color(0xFFFFC857), snowy = true, smoke = true)
    drawHouse(0.63f, 0.775f, 0.10f, 0.065f, Color(0xFFD4C2A2), Color(0xFF5A4A40), Color(0xFFFFD36B), snowy = true, smoke = true)
    drawSnowfall(60, Color.White, seed = 50)
}

// 11 — Rêbendan (January): deep winter night, frozen stream, sheep flock and warm barn light.
private fun DrawScope.sceneRebendan() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF1D3557), Color(0xFF5C7FA6))
    drawStars(35, Color(0xFFFFFFFF), 0.42f, seed = 21)
    drawMoon(w * 0.76f, h * 0.19f, h * 0.07f, Color(0xFFF5F1D8))
    drawClouds(2, Color(0xFF93A7BD).copy(alpha = 0.55f), 0.20f, 0.08f, seed = 15)
    drawRidge(Color(0xFF4C6382), snow = Color(0xFFE6EEF8))
    drawHillBand(0.60f, 0.02f, 0.8f, Color(0xFFDCE8F3), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.6f, Color(0xFFEFF5FB), freq = 1.5f)
    drawGround(Color(0xFFE3EEF8), Color(0xFFBFD4E8), 0.80f)
    drawStream(0.80f, Color(0xFFA9D4EA), Color(0xFF6FAED4), Color(0xFFFFFFFF))
    drawHouse(0.18f, 0.78f, 0.13f, 0.09f, Color(0xFF8A7A68), Color(0xFF4A4038), Color(0xFFFFC857), snowy = true, smoke = true)
    drawSheep(0.42f, 0.88f, 0.075f, facingRight = true)
    drawSheep(0.52f, 0.90f, 0.06f, facingRight = false)
    drawSheep(0.60f, 0.87f, 0.068f, facingRight = true)
    drawSheep(0.47f, 0.94f, 0.055f, facingRight = true)
    drawTree(0.88f, 0.76f, 0.24f, listOf(Color(0xFF42566B), Color(0xFF35475A)), Color(0xFF2F2A26), snowy = true, seed = 33)
    drawSnowfall(38, Color.White, seed = 52)
}

// 12 — Reşeme (February): thawing snow, rushing streams, rain breaks, first greens and lambs.
private fun DrawScope.sceneReseme() {
    val w = size.width
    val h = size.height
    drawSky(Color(0xFF5C90B8), Color(0xFFDCEBEF))
    drawSun(w * 0.24f, h * 0.21f, h * 0.075f, Color(0xFFFFE7AE), rays = true, glowAlpha = 0.4f)
    drawClouds(4, Color(0xFFEDF3F6), 0.16f, 0.09f, seed = 16)
    drawClouds(2, Color(0xFF9FAFBB), 0.24f, 0.085f, seed = 17)
    drawRidge(Color(0xFF7389A0), snow = Color(0xFFF4F8FC))
    drawHillBand(0.60f, 0.02f, 0.8f, Color(0xFF8EBD84), freq = 1.3f)
    drawHillBand(0.69f, 0.024f, 2.6f, Color(0xFF74A96A), freq = 1.5f)
    drawGround(Color(0xFF6BA35F), Color(0xFF548C4D), 0.80f)
    drawSnowPatches()
    drawStream(0.78f, Color(0xFFBFE4F5), Color(0xFF64A9D0), Color.White)
    drawTree(0.86f, 0.76f, 0.24f, listOf(Color(0xFF6FA55D), Color(0xFF84B86E)), Color(0xFF4A3A2C), blossom = Color(0xFFF6D7E2), seed = 35)
    drawTree(0.13f, 0.74f, 0.22f, listOf(Color(0xFF6FA55D), Color(0xFF84B86E)), Color(0xFF4A3A2C), blossom = Color(0xFFF3F0F4), seed = 36)
    drawSheep(0.40f, 0.86f, 0.07f, facingRight = false)
    drawSheep(0.47f, 0.91f, 0.05f, facingRight = true)
    drawSheep(0.56f, 0.87f, 0.068f, facingRight = true)
    drawGrass(75, 0.84f, Color(0xFF3F7D3E), Color(0xFFB7E07A), heightFrac = 0.085f, seed = 45, strokeFrac = 0.004f)
    drawFlowers(16, 0.86f, Color(0xFF3F7D3E), listOf(Color(0xFFF2C14E), Color(0xFFFFFFFF), Color(0xFFE7A4C0)), seed = 46, maxHeightFrac = 0.06f)
    drawRain(20, Color(0xFFE9F4FA), seed = 18)
    drawBirds(2, 0.29f, 0.55f, Color(0xFF3D4A57))
}





