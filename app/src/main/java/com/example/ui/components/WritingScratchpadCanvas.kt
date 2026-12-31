package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class InkStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val alpha: Float = 1f
)

/**
 * Interactive writing / highlighter overlay used in both:
 * - Player 2 (Song/Theater Studio): lined notebook scratchpad for writing notes with finger/stylus
 * - Player 3 (Fullscreen PDF Viewer): translucent highlighter + pen overlay right on top of PDFs!
 */
@Composable
fun InkOverlayToolbar(
    activeColor: Color,
    isHighlighter: Boolean,
    colors: List<Pair<Color, String>>,
    strokeWidth: Float,
    canUndo: Boolean,
    onColorChange: (Color) -> Unit,
    onToggleHighlighter: (Boolean) -> Unit,
    onStrokeWidthChange: (Float) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xEE14172A),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Color dots
            colors.forEach { (col, desc) ->
                val selected = activeColor == col
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { onColorChange(col) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (col == Color.White || col == Color(0xFFFDE047)) Color.Black else Color.White)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Mode toggle (Pen vs Highlighter)
            FilterChip(
                selected = isHighlighter,
                onClick = { onToggleHighlighter(!isHighlighter) },
                label = { Text(if (isHighlighter) "HL" else "Pen", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Draw, null, Modifier.size(14.dp)) },
                modifier = Modifier.height(34.dp)
            )

            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo stroke",
                    tint = if (canUndo) Color.White else Color.White.copy(alpha = 0.35f)
                )
            }
            IconButton(onClick = onClear, enabled = canUndo) {
                Icon(
                    Icons.Default.CleaningServices,
                    contentDescription = "Clear ink",
                    tint = if (canUndo) Color(0xFFFB7185) else Color.White.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
fun InkDrawingCanvas(
    strokes: MutableList<InkStroke>,
    activeColor: Color,
    strokeWidth: Float,
    alpha: Float,
    enabled: Boolean,
    showNotebookLines: Boolean = false,
    modifier: Modifier = Modifier
) {
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Canvas(
        modifier = modifier
            .then(
                if (enabled) {
                    Modifier.pointerInput(activeColor, strokeWidth, alpha) {
                        detectDragGestures(
                            onDragStart = { start ->
                                currentPoints = listOf(start)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.size > 1) {
                                    strokes.add(
                                        InkStroke(
                                            points = currentPoints,
                                            color = activeColor,
                                            strokeWidth = strokeWidth,
                                            alpha = alpha
                                        )
                                    )
                                }
                                currentPoints = emptyList()
                            },
                            onDragCancel = {
                                currentPoints = emptyList()
                            }
                        )
                    }
                } else Modifier
            )
    ) {
        if (showNotebookLines) {
            val lineSpacing = 34.dp.toPx()
            var y = lineSpacing
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += lineSpacing
            }
            // Margin line
            drawLine(
                color = Color(0xFFFB7185).copy(alpha = 0.28f),
                start = Offset(36.dp.toPx(), 0f),
                end = Offset(36.dp.toPx(), size.height),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        val allToDraw = if (currentPoints.size > 1) {
            strokes + InkStroke(currentPoints, activeColor, strokeWidth, alpha)
        } else {
            strokes.toList()
        }

        allToDraw.forEach { stroke ->
            if (stroke.points.size < 2) return@forEach
            val path = Path().apply {
                moveTo(stroke.points.first().x, stroke.points.first().y)
                for (i in 1 until stroke.points.size) {
                    val prev = stroke.points[i - 1]
                    val curr = stroke.points[i]
                    val midX = (prev.x + curr.x) / 2f
                    val midY = (prev.y + curr.y) / 2f
                    quadraticTo(prev.x, prev.y, midX, midY)
                }
                val last = stroke.points.last()
                lineTo(last.x, last.y)
            }
            drawPath(
                path = path,
                color = stroke.color.copy(alpha = stroke.alpha),
                style = Stroke(
                    width = stroke.strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
