package com.mohsinini.rivopad.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohsinini.rivopad.ui.theme.RivoColors

enum class EmptyStateKind {
    HOME,
    CATEGORY,
    SEARCH,
    TRASH
}

@Composable
fun EmptyStateView(
    kind: EmptyStateKind,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        EmptyStateIllustration(
            kind = kind,
            modifier = Modifier.size(132.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = RivoColors.Navy,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = RivoColors.Muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptyStateIllustration(
    kind: EmptyStateKind,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft circular backdrop
        drawCircle(
            color = RivoColors.BlueSoft.copy(alpha = 0.6f),
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        when (kind) {
            EmptyStateKind.HOME, EmptyStateKind.CATEGORY -> {
                val pageLeft = w * 0.28f
                val pageTop = h * 0.20f
                val pageW = w * 0.44f
                val pageH = h * 0.58f
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(pageLeft, pageTop),
                    size = Size(pageW, pageH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawRoundRect(
                    color = RivoColors.Navy,
                    topLeft = Offset(pageLeft, pageTop),
                    size = Size(pageW, pageH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    style = Stroke(width = w * 0.025f)
                )
                // Blue accent header bar
                drawRoundRect(
                    color = RivoColors.Blue,
                    topLeft = Offset(pageLeft + pageW * 0.18f, pageTop + pageH * 0.20f),
                    size = Size(pageW * 0.46f, pageH * 0.09f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                // Lines
                drawLine(
                    color = RivoColors.Navy,
                    start = Offset(pageLeft + pageW * 0.18f, pageTop + pageH * 0.44f),
                    end = Offset(pageLeft + pageW * 0.82f, pageTop + pageH * 0.44f),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = RivoColors.Muted,
                    start = Offset(pageLeft + pageW * 0.18f, pageTop + pageH * 0.58f),
                    end = Offset(pageLeft + pageW * 0.68f, pageTop + pageH * 0.58f),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
                // Blue plus badge
                drawCircle(
                    color = RivoColors.Blue,
                    radius = w * 0.11f,
                    center = Offset(w * 0.70f, h * 0.72f)
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.65f, h * 0.72f),
                    end = Offset(w * 0.75f, h * 0.72f),
                    strokeWidth = w * 0.028f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.70f, h * 0.67f),
                    end = Offset(w * 0.70f, h * 0.77f),
                    strokeWidth = w * 0.028f,
                    cap = StrokeCap.Round
                )
            }

            EmptyStateKind.SEARCH -> {
                // Magnifying glass over crisp card
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.24f, h * 0.24f),
                    size = Size(w * 0.42f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(
                    color = RivoColors.Outline,
                    topLeft = Offset(w * 0.24f, h * 0.24f),
                    size = Size(w * 0.42f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    style = Stroke(width = w * 0.02f)
                )
                val lensCenter = Offset(w * 0.56f, h * 0.50f)
                val lensRadius = w * 0.16f
                drawCircle(
                    color = Color.White,
                    radius = lensRadius,
                    center = lensCenter
                )
                drawCircle(
                    color = RivoColors.Blue,
                    radius = lensRadius,
                    center = lensCenter,
                    style = Stroke(width = w * 0.036f)
                )
                drawLine(
                    color = RivoColors.Navy,
                    start = Offset(w * 0.67f, h * 0.61f),
                    end = Offset(w * 0.78f, h * 0.73f),
                    strokeWidth = w * 0.044f,
                    cap = StrokeCap.Round
                )
            }

            EmptyStateKind.TRASH -> {
                // Minimal flat bin icon
                val lidY = h * 0.34f
                drawLine(
                    color = RivoColors.Navy,
                    start = Offset(w * 0.28f, lidY),
                    end = Offset(w * 0.72f, lidY),
                    strokeWidth = w * 0.034f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = RivoColors.Blue,
                    topLeft = Offset(w * 0.43f, h * 0.26f),
                    size = Size(w * 0.14f, h * 0.07f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                val binPath = Path().apply {
                    moveTo(w * 0.33f, h * 0.38f)
                    lineTo(w * 0.67f, h * 0.38f)
                    lineTo(w * 0.63f, h * 0.74f)
                    lineTo(w * 0.37f, h * 0.74f)
                    close()
                }
                drawPath(path = binPath, color = Color.White)
                drawPath(
                    path = binPath,
                    color = RivoColors.Navy,
                    style = Stroke(width = w * 0.028f)
                )
                drawLine(
                    color = RivoColors.Blue,
                    start = Offset(w * 0.44f, h * 0.47f),
                    end = Offset(w * 0.45f, h * 0.65f),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = RivoColors.Blue,
                    start = Offset(w * 0.56f, h * 0.47f),
                    end = Offset(w * 0.55f, h * 0.65f),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
