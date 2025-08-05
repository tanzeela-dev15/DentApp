package com.example.scanner.Drawing

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DrawFunction(k1: Offset, k2: Offset, k3: Offset, k4: Offset) {
    val noDetection = (k1 == Offset.Zero && k2 == Offset.Zero && k3 == Offset.Zero && k4 == Offset.Zero)
    if (noDetection) {
        // Do not draw anything when no detection
        return
    }

    // Animatable instances for each point (x and y)
    val animatedPoints = remember {
        List(4) { index ->
            Animatable(0f) to Animatable(0f)
        }
    }

    val animationSpec = tween<Float>(durationMillis = 800)

    LaunchedEffect(k1, k2, k3, k4) {
        val targetPoints = arrayOf(k1, k2, k3, k4)

        // Launch animations for all points
        animatedPoints.forEachIndexed { index, (animX, animY) ->
            val target = targetPoints[index]
            launch {
                animX.animateTo(target.x, animationSpec)
            }
            launch {
                animY.animateTo(target.y, animationSpec)
            }
        }

        delay(animationSpec.durationMillis.toLong())
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        animatedPoints.forEachIndexed { index, (animX, animY) ->
            val point = Offset(animX.value, animY.value)
            val nextIndex = (index + 1) % animatedPoints.size
            val nextAnim = animatedPoints[nextIndex]
            val nextPoint = Offset(nextAnim.first.value, nextAnim.second.value)

            // Draw connecting lines
            drawLine(
                color = Color.Blue,
                start = point,
                end = nextPoint,
                strokeWidth = 12f
            )

            // Draw each corner circle
            drawCircle(
                color = Color.Red,
                center = point,
                radius = 8f
            )
        }
    }
}
