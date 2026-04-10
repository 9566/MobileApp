package com.smile.beggary.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.smile.beggary.ui.theme.SmileShapes

/**
 * ✍️ BRD MFR-20: Digital Verification Lock
 * Captures real-time digital signatures as bitmaps for audit compliance.
 */
@Composable
fun SignatureCanvas(
    onCaptured: (Bitmap) -> Unit,
    onCleared: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .border(1.dp, Color.LightGray, SmileShapes.medium)
                    .background(Color.White, SmileShapes.medium)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val clamped = Offset(
                                    offset.x.coerceIn(0f, size.width.toFloat()),
                                    offset.y.coerceIn(0f, size.height.toFloat())
                                )
                                currentStroke = listOf(clamped)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val clamped = Offset(
                                    change.position.x.coerceIn(0f, size.width.toFloat()),
                                    change.position.y.coerceIn(0f, size.height.toFloat())
                                )
                                currentStroke = currentStroke + clamped
                            },
                            onDragEnd = {
                                if (currentStroke.size > 1) {
                                    strokes.add(currentStroke)
                                }
                                currentStroke = emptyList()

                                // Convert to bitmap and notify
                                val w = size.width
                                val h = size.height
                                if (w > 0 && h > 0) {
                                    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                    val nativeCanvas = android.graphics.Canvas(bitmap)
                                    nativeCanvas.drawColor(android.graphics.Color.WHITE)
                                    val paint = android.graphics.Paint().apply {
                                        color = android.graphics.Color.BLACK
                                        isAntiAlias = true
                                        strokeWidth = 6f
                                        style = android.graphics.Paint.Style.STROKE
                                        strokeJoin = android.graphics.Paint.Join.ROUND
                                        strokeCap = android.graphics.Paint.Cap.ROUND
                                    }
                                    for (stroke in strokes) {
                                        if (stroke.size < 2) continue
                                        val nativePath = android.graphics.Path()
                                        nativePath.moveTo(stroke[0].x, stroke[0].y)
                                        for (i in 1 until stroke.size) {
                                            nativePath.lineTo(stroke[i].x, stroke[i].y)
                                        }
                                        nativeCanvas.drawPath(nativePath, paint)
                                    }
                                    onCaptured(bitmap)
                                }
                            }
                        )
                    }
            ) {
                drawRect(Color.White)

                val strokeStyle = Stroke(
                    width = 6f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )

                for (stroke in strokes) {
                    if (stroke.size < 2) continue
                    val path = Path().apply {
                        moveTo(stroke[0].x, stroke[0].y)
                        for (i in 1 until stroke.size) {
                            lineTo(stroke[i].x, stroke[i].y)
                        }
                    }
                    drawPath(path, Color.Black, style = strokeStyle)
                }

                if (currentStroke.size >= 2) {
                    val path = Path().apply {
                        moveTo(currentStroke[0].x, currentStroke[0].y)
                        for (i in 1 until currentStroke.size) {
                            lineTo(currentStroke[i].x, currentStroke[i].y)
                        }
                    }
                    drawPath(path, Color.Black, style = strokeStyle)
                }
            }

            if (strokes.isNotEmpty()) {
                TextButton(
                    onClick = {
                        strokes.clear()
                        onCleared()
                    },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear", color = Color.Red, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
