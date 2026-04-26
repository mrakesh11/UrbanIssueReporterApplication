package com.example.myapplication.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.TechBlue
import com.example.myapplication.ui.theme.TechCyan

@Composable
fun UrbanEyeLoader(modifier: Modifier = Modifier.size(64.dp)) {
    val infiniteTransition = rememberInfiniteTransition(label = "eye_loader")
    
    // Pulse animation for the "pupil"
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pupil_scale"
    )

    // Rotation for the outer "scanner" ring
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "ring_rotation"
    )

    Canvas(modifier = modifier) {
        val center = size / 2f
        val radius = size.minDimension / 2f
        
        // Draw the "Eye" shape (Outer Ring)
        drawCircle(
            color = TechBlue.copy(alpha = 0.2f),
            radius = radius,
            style = Stroke(width = 4.dp.toPx())
        )

        // Draw the scanning arcs
        drawArc(
            color = TechCyan,
            startAngle = rotation,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        drawArc(
            color = TechCyan,
            startAngle = rotation + 180f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw the "Pupil" (Inner Pulse)
        drawCircle(
            color = TechCyan,
            radius = (radius * 0.4f) * scale
        )
    }
}
