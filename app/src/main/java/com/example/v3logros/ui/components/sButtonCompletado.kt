package com.example.v3logros.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.automirrored.filled.ArrowForward

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun SwipeToConfirmButton(
    onSwipeComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var isCompleted by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(if (isCompleted) Color(0xFF4CAF50) else Color.LightGray)
            .padding(horizontal = 8.dp)
    ) {
        val maxOffsetPx = with(LocalDensity.current) {
            (maxWidth - 56.dp).toPx()
        }

        // Texto centrado sobre el fondo
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCompleted) "¡Completado!" else "Desliza para completar",
                color = Color.Black
            )
        }

        // Botón deslizable
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, Color.Gray, CircleShape)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change: PointerInputChange, dragAmount: Float ->
                        offsetX = (offsetX + dragAmount).coerceIn(0f, maxOffsetPx)
                        if (!isCompleted && offsetX >= maxOffsetPx * 0.9f) {
                            isCompleted = true
                            onSwipeComplete()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Deslizar")
        }
    }
}