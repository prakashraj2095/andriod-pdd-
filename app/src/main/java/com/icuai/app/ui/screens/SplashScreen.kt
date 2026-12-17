package com.icuai.app.ui.screens

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.icuai.app.ui.components.IcuaiSplashEmblem
import com.icuai.app.ui.theme.IcuaiSpacing
import com.icuai.app.ui.theme.IcuaiTextPrimary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SplashNavyTop = Color(0xFF1D365C)
private val SplashNavyMid = Color(0xFF193052)
private val SplashNavyBottom = Color(0xFF142744)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    splashDurationMs: Long = 2600L,
    buttonLabel: String = "Continue to Sign In",
    isLightThemeAfterSplash: Boolean = true
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view, isLightThemeAfterSplash) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = isLightThemeAfterSplash
                controller?.isAppearanceLightNavigationBars = isLightThemeAfterSplash
            }
        }
    }

    LaunchedEffect(splashDurationMs) {
        delay(splashDurationMs)
        onSplashFinished()
    }

    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val emblemScale by pulseTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashNavyTop,
                        SplashNavyMid,
                        SplashNavyBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = IcuaiSpacing.xxl, vertical = IcuaiSpacing.xl)
    ) {
        // Center Brand Identity
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IcuaiSplashEmblem(
                size = 96.dp,
                modifier = Modifier.scale(emblemScale)
            )
            Spacer(modifier = Modifier.height(IcuaiSpacing.xl))
            Text(
                text = "ICUAI",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Critical Care Assistant",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(IcuaiSpacing.lg))
            Text(
                text = "AI-Based ICU Drug Dose Calculator and Drug\nInteraction Assistant",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 20.sp
                ),
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom Spinning Dots Loader + Progress + Continue CTA
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = IcuaiSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpinningDotsCircleLoader(
                size = 42.dp,
                dotCount = 10,
                dotColor = Color.White
            )
            Spacer(modifier = Modifier.height(IcuaiSpacing.md))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(210.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = Color.White.copy(alpha = 0.92f),
                trackColor = Color.White.copy(alpha = 0.20f)
            )
            Spacer(modifier = Modifier.height(IcuaiSpacing.sm))
            Text(
                text = "Initializing clinical modules...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(IcuaiSpacing.lg))
            Button(
                onClick = onSplashFinished,
                modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = IcuaiTextPrimary
                )
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Animated circular loader composed of dots rotating smoothly in a ring
 * with graduated size and opacity.
 */
@Composable
fun SpinningDotsCircleLoader(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    dotCount: Int = 10,
    dotColor: Color = Color.White
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spinning_dots")
    val rotationDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots_rotation"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val ringRadius = this.size.minDimension * 0.36f
        val maxDotRadius = this.size.minDimension * 0.088f
        val minDotRadius = this.size.minDimension * 0.036f
        val baseAngleRad = rotationDegrees * (PI.toFloat() / 180f)

        for (i in 0 until dotCount) {
            val fraction = (i + 1).toFloat() / dotCount.toFloat()
            val angle = baseAngleRad + (2f * PI.toFloat() * i / dotCount)
            val x = center.x + ringRadius * cos(angle)
            val y = center.y + ringRadius * sin(angle)

            val dotRadius = minDotRadius + (maxDotRadius - minDotRadius) * fraction
            val alpha = 0.20f + 0.80f * fraction

            drawCircle(
                color = dotColor.copy(alpha = alpha),
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}
