package ua.kpi.pw06.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AnimatedPowerDial(
    powerKw: Float,
    maxPower: Float,
    accent: Color,
    scale: Float,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (powerKw / maxPower.coerceAtLeast(0.01f)).coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "power"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size((150 * scale).dp)
        ) {
            Canvas(Modifier.size((150 * scale).dp)) {
                val stroke = 14.dp.toPx()
                val d = min(size.width, size.height) - stroke
                val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                drawArc(
                    color = Color.LightGray.copy(0.35f),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(d, d),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = 140f,
                    sweepAngle = 260f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(d, d),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "%.2f".format(powerKw),
                fontWeight = FontWeight.Bold,
                fontSize = (18 * scale).sp
            )
        }
        Text("Power kW", color = MaterialTheme.colorScheme.onSurface.copy(0.65f))
    }
}

@Composable
fun VectorCompass(
    x: Float,
    y: Float,
    accent: Color,
    scale: Float,
    title: String,
    modifier: Modifier = Modifier
) {
    val angle by animateFloatAsState(
        targetValue = kotlin.math.atan2(y, x),
        animationSpec = tween(450),
        label = "angle"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Canvas(Modifier.size((120 * scale).dp)) {
            val r = min(size.width, size.height) / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color.LightGray.copy(0.3f), radius = r, center = c)
            drawCircle(color = accent.copy(0.2f), radius = r * 0.15f, center = c)
            val tip = Offset(
                c.x + cos(angle) * r * 0.75f,
                c.y + sin(angle) * r * 0.75f
            )
            drawLine(accent, c, tip, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        }
        Text(title, fontWeight = FontWeight.Medium)
        Text("x=${"%.1f".format(x)} y=${"%.1f".format(y)}", fontSize = 12.sp)
    }
}

@Composable
fun AnimatedHistoryChart(
    values: List<Float>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        if (values.size < 2) return@Canvas
        val maxV = values.maxOrNull()?.coerceAtLeast(0.01f) ?: 1f
        val step = size.width / (values.size - 1)
        val points = values.mapIndexed { i, v ->
            Offset(i * step, size.height - (v / maxV) * size.height)
        }
        for (i in 0 until points.lastIndex) {
            drawLine(accent, points[i], points[i + 1], strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
