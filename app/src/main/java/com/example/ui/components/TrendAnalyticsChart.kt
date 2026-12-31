package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CravingLog
import com.example.data.DailyCheckIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class DayTrendPoint(
    val dateKey: String,
    val label: String,
    val avgCraving: Float?, // 1..10
    val mood: Float?        // 1..5
)

@Composable
fun TrendAnalyticsChart(
    cravings: List<CravingLog>,
    checkIns: List<DailyCheckIn>,
    modifier: Modifier = Modifier
) {
    val points = remember(cravings, checkIns) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val lblFmt = SimpleDateFormat("EEE", Locale.US)

        val cravingsByDay = cravings.groupBy { log ->
            val ts = log.createdAt?.toDate() ?: Date()
            keyFmt.format(ts)
        }
        val checkInByDay = checkIns.associateBy { it.dateKey }

        (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = keyFmt.format(cal.time)
            val label = lblFmt.format(cal.time).take(3)
            val dayCravings = cravingsByDay[key].orEmpty()
            val avg = if (dayCravings.isNotEmpty()) {
                dayCravings.map { it.intensity }.average().toFloat()
            } else null
            val mood = checkInByDay[key]?.mood?.toFloat()
            DayTrendPoint(key, label, avg, mood)
        }
    }

    val barColor = MaterialTheme.colorScheme.secondary
    val moodColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val emptyBarColor = MaterialTheme.colorScheme.surfaceVariant

    val avgIntensity = remember(points) {
        val vals = points.mapNotNull { it.avgCraving }
        if (vals.isEmpty()) 0f else vals.average().toFloat()
    }
    val avgMood = remember(points) {
        val vals = points.mapNotNull { it.mood }
        if (vals.isEmpty()) 0f else vals.average().toFloat()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "7-Day Craving & Mood Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Bars: Avg craving (1–10) • Line: Daily mood (1–5)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendPill(color = barColor, text = "Craving ${if (avgIntensity > 0f) String.format(Locale.US, "%.1f", avgIntensity) else "—"}/10")
                LegendPill(color = moodColor, text = "Mood ${if (avgMood > 0f) String.format(Locale.US, "%.1f", avgMood) else "—"}/5")
            }

            Spacer(Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val n = points.size
                val slotW = size.width / n
                val barW = (slotW * 0.44f).coerceAtMost(28.dp.toPx())
                val chartH = size.height - 16.dp.toPx()
                val topPad = 8.dp.toPx()

                // Reference horizontal lines
                for (step in 0..2) {
                    val y = topPad + (chartH * step / 2f)
                    drawLine(
                        color = gridColor.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Draw Craving Intensity bars
                val moodCoords = mutableListOf<Offset>()
                points.forEachIndexed { i, pt ->
                    val cx = i * slotW + slotW / 2f
                    val intensity = pt.avgCraving
                    if (intensity != null) {
                        val h = ((intensity / 10f).coerceIn(0.06f, 1f)) * chartH
                        drawRoundRect(
                            color = barColor.copy(alpha = 0.85f),
                            topLeft = Offset(cx - barW / 2f, topPad + chartH - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    } else {
                        drawRoundRect(
                            color = emptyBarColor.copy(alpha = 0.7f),
                            topLeft = Offset(cx - barW / 2f, topPad + chartH - 4.dp.toPx()),
                            size = Size(barW, 4.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }

                    val m = pt.mood
                    if (m != null) {
                        val y = topPad + chartH - ((m / 5f).coerceIn(0.1f, 1f)) * chartH
                        moodCoords.add(Offset(cx, y))
                    }
                }

                // Draw Mood line + nodes
                if (moodCoords.size >= 2) {
                    val path = Path().apply {
                        moveTo(moodCoords.first().x, moodCoords.first().y)
                        for (i in 1 until moodCoords.size) {
                            lineTo(moodCoords[i].x, moodCoords[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = moodColor,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                moodCoords.forEach { coord ->
                    drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = coord)
                    drawCircle(color = moodColor, radius = 4.dp.toPx(), center = coord)
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                points.forEach { pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendPill(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = color,
            shape = CircleShape,
            modifier = Modifier.size(10.dp)
        ) { Box(Modifier) }
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
