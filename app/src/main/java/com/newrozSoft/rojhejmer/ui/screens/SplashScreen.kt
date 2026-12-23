package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import com.newrozSoft.rojhejmer.R
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.ui.components.KurdishSunLogo
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Animated Splash / Welcome Screen for Salname app.
 *
 * Requirements:
 * 1. The 21-ray Kurdish Sun rises from the bottom of the screen.
 * 2. Stops slightly above the center of the screen.
 * 3. Starts shining (pulsing radial glow aura) and continuously rotating.
 * 4. Once stopped, the slogan "Dem, Dîrok û Çanda me" is typed out letter-by-letter under the sun.
 * 5. Smoothly transitions out to the main app interface.
 */
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Slogan to be typed out character by character
    val sloganText = "Dem, Dîrok û Çanda me"

    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose {
            activity?.requestedOrientation = originalOrientation
        }
    }

    // Animation States
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    
    // Start sun from the bottom of the screen
    val initialOffsetPx = if (screenHeightPx > 0f) screenHeightPx * 0.5f else 1200f
    
    // Final position for sun: Exactly at the center of the screen (0 offset)
    val targetOffsetPx = 0f

    val sunOffsetY = remember { Animatable(initialOffsetPx) }
    var isSunArrived by remember { mutableStateOf(false) }
    var visibleCharCount by remember { mutableIntStateOf(0) }
    var isTypingComplete by remember { mutableStateOf(false) }

    // Infinite transition for sun rotation and glowing shine effect
    val infiniteTransition = rememberInfiniteTransition(label = "SunShineAndRotate")

    // Continuous 360-degree rotation animation
    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SunRotation"
    )

    // Pulsing radial glow (shining effect)
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SunGlowScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SunGlowAlpha"
    )

    // Blinking cursor state while typing
    val cursorVisible by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BlinkingCursor"
    )

    // Launch Animations Sequence
    LaunchedEffect(Unit) {
        // Step 1: Rise sun from bottom to 20% higher than screen center
        sunOffsetY.animateTo(
            targetValue = targetOffsetPx,
            animationSpec = tween(
                durationMillis = 1300,
                easing = FastOutSlowInEasing
            )
        )
        isSunArrived = true

        // Step 2: Type out slogan letter by letter
        delay(200) // Brief pause after arrival
        for (i in 1..sloganText.length) {
            visibleCharCount = i
            delay(75) // Typing speed per character
        }
        isTypingComplete = true

        // Step 3: Pause to showcase full splash before finishing
        delay(1200)
        onSplashFinished()
    }

    // Rich dark background gradient with central warm golden glow
    val splashBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Slate dark top
            Color(0xFF1E1B4B), // Deep indigo middle
            Color(0xFF0F172A)  // Dark bottom
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Allow tapping to skip splash screen early
                onSplashFinished()
            },
        contentAlignment = Alignment.Center
    ) {
        // Main Splash Content Column (Sun + Slogan) (Placed BEHIND mountain illustration)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset { IntOffset(0, sunOffsetY.value.roundToInt()) }
                .padding(horizontal = 24.dp)
        ) {
            // Sun Logo with Rotation & Shining Glow
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp) // Larger container to fit circular glow
            ) {
                // Perfect Circular Glow Aura centered around the sun
                if (isSunArrived) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(glowScale)
                            .alpha(glowAlpha * 0.85f)
                    ) {
                        val centerOffset = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD54F).copy(alpha = 0.45f),
                                    Color(0xFFFFB300).copy(alpha = 0.15f),
                                    Color.Transparent
                                ),
                                center = centerOffset,
                                radius = size.width / 2f
                            ),
                            radius = size.width / 2f,
                            center = centerOffset
                        )
                    }
                }

                // 21-ray Kurdish Sun Logo with continuous 360-degree rotation
                KurdishSunLogo(
                    modifier = Modifier
                        .size(130.dp)
                        .rotate(if (isSunArrived) sunRotation else 0f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Typed Slogan under the sun
            Box(
                modifier = Modifier.height(50.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSunArrived) {
                    val displayedText = sloganText.take(visibleCharCount)
                    val cursorText = if (!isTypingComplete && cursorVisible > 0.5f) " ❘" else ""

                    Text(
                        text = displayedText + cursorText,
                        style = TextStyle(
                            color = Color(0xFFFFF176), // Bright golden yellow
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(
                                color = KurdishSunGold.copy(alpha = 0.7f),
                                offset = Offset(0f, 2f),
                                blurRadius = 8f
                            )
                        )
                    )
                }
            }
        }

        // Beautiful Mountain Illustration Image (Placed HERE to be BEHIND the sun/text, but IN FRONT of background/glow)
        Image(
            painter = painterResource(id = R.drawable.splash_mountain),
            contentDescription = "Mountain scenery",
            modifier = Modifier
                .fillMaxSize() 
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillWidth, 
            alignment = Alignment.BottomCenter
        )
    }
}

@Preview(name = "Splash Screen", showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(onSplashFinished = {})
}