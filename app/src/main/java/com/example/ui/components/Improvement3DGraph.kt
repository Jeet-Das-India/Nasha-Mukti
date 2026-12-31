package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CravingLog
import com.example.data.DailyCheckIn
import com.example.data.OfflineContent
import com.example.data.RecoveryMetric
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val milestoneDays = listOf(1, 3, 7, 14, 30, 60, 90, 180, 270, 365)

private data class CheckInOverlayPoint(
    val daySinceQuit: Int,
    val mood: Int,
    val tobaccoFree: Boolean,
    val dateKey: String
)

@Composable
fun Improvement3DGraph(
    currentStreakDays: Int,
    dailySpendInr: Int,
    title: String,
    checkIns: List<DailyCheckIn> = emptyList(),
    cravings: List<CravingLog> = emptyList(),
    quitStartMillis: Long = 0L,
    modifier: Modifier = Modifier
) {
    var selectedMetric by remember { mutableStateOf(RecoveryMetric.OVERALL) }
    var showCheckInOverlay by remember { mutableStateOf(true) }
    var selectedDayIndex by remember {
        val closest = milestoneDays.indexOfFirst { it >= currentStreakDays.coerceAtLeast(1) }
            .let { if (it == -1) milestoneDays.lastIndex else it }
        mutableIntStateOf(closest)
    }
    var tiltX by remember { mutableFloatStateOf(0.55f) } // perspective depth X factor
    var tiltY by remember { mutableFloatStateOf(0.45f) } // perspective elevation Y factor

    val animTiltX by animateFloatAsState(tiltX, animationSpec = spring(stiffness = 260f), label = "tiltX")
    val animTiltY by animateFloatAsState(tiltY, animationSpec = spring(stiffness = 260f), label = "tiltY")

    // Map real check-ins & cravings to day offsets since quit start
    val overlayPoints = remember(checkIns, quitStartMillis) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val baseMillis = if (quitStartMillis > 0L) quitStartMillis else System.currentTimeMillis()
        checkIns.mapNotNull { ci ->
            val parsed = runCatching { fmt.parse(ci.dateKey)?.time }.getOrNull() ?: return@mapNotNull null
            val dayOffset = (((parsed - baseMillis) / 86_400_000L).toInt() + 1).coerceIn(1, 365)
            CheckInOverlayPoint(
                daySinceQuit = dayOffset,
                mood = ci.mood.coerceIn(1, 5),
                tobaccoFree = ci.tobaccoFree,
                dateKey = ci.dateKey
            )
        }
    }

    val cravingsByBucket = remember(cravings, quitStartMillis) {
        val baseMillis = if (quitStartMillis > 0L) quitStartMillis else System.currentTimeMillis()
        val counts = mutableMapOf<Int, Int>()
        cravings.forEach { log ->
            val ts = log.createdAt?.toDate()?.time ?: Date().time
            val dayOffset = (((ts - baseMillis) / 86_400_000L).toInt() + 1).coerceIn(1, 365)
            val bucketIdx = milestoneDays.indexOfFirst { dayOffset <= it }.let { if (it == -1) milestoneDays.lastIndex else it }
            counts[bucketIdx] = (counts[bucketIdx] ?: 0) + 1
        }
        counts
    }

    val checkInsByBucket = remember(overlayPoints) {
        val grouped = mutableMapOf<Int, MutableList<CheckInOverlayPoint>>()
        overlayPoints.forEach { pt ->
            val bucketIdx = milestoneDays.indexOfFirst { pt.daySinceQuit <= it }.let { if (it == -1) milestoneDays.lastIndex else it }
            grouped.getOrPut(bucketIdx) { mutableListOf() }.add(pt)
        }
        grouped
    }

    val selectedDay = milestoneDays[selectedDayIndex]
    val selectedScore = OfflineContent.recoveryScoreForDay(selectedDay, selectedMetric)
    val projectedSavings = selectedDay.toLong() * dailySpendInr.coerceAtLeast(0).toLong()
    val selectedCheckIns = checkInsByBucket[selectedDayIndex].orEmpty()
    val selectedCravingsCount = cravingsByBucket[selectedDayIndex] ?: 0

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bgCard = MaterialTheme.colorScheme.surface

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = bgCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap any 3D bar to inspect • Drag to tilt perspective",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ViewInAr,
                            contentDescription = "3D interactive tilt",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "3D",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Metric filter chips + Real Check-Ins Overlay toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = showCheckInOverlay,
                    onClick = { showCheckInOverlay = !showCheckInOverlay },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            if (overlayPoints.isEmpty()) "My Check-Ins" else "My Check-Ins (${overlayPoints.size})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ),
                    modifier = Modifier.testTag("toggle_checkin_overlay")
                )

                RecoveryMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric },
                        label = { Text(metric.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("metric_chip_${metric.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3D Isometric Perspective Bar + Glowing Ribbon + Real Check-In Overlay Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .pointerInput(tiltX) {
                        detectTapGestures { offset ->
                            val n = milestoneDays.size
                            val padStart = 20.dp.toPx()
                            val padEnd = 28.dp.toPx()
                            val depthX = 16.dp.toPx() * tiltX
                            val usableW = (size.width - padStart - padEnd - depthX).coerceAtLeast(100f)
                            val slotW = usableW / n
                            val tappedIndex = ((offset.x - padStart) / slotW).toInt()
                            if (tappedIndex in 0 until n) {
                                selectedDayIndex = tappedIndex
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            tiltX = (tiltX + dragAmount.x / 500f).coerceIn(0.18f, 0.95f)
                            tiltY = (tiltY - dragAmount.y / 500f).coerceIn(0.18f, 0.85f)
                        }
                    }
                    .testTag("recovery_3d_canvas")
            ) {
                val n = milestoneDays.size
                val padStart = 20.dp.toPx()
                val padEnd = 28.dp.toPx()
                val depthX = 16.dp.toPx() * animTiltX
                val depthY = 12.dp.toPx() * animTiltY
                val baseY = size.height - 26.dp.toPx()
                val usableW = (size.width - padStart - padEnd - depthX).coerceAtLeast(100f)
                val maxBarH = (size.height - 54.dp.toPx() - depthY).coerceAtLeast(60f)

                // Draw angled 3D floor grid plane
                val floorPath = Path().apply {
                    moveTo(padStart, baseY)
                    lineTo(padStart + depthX * 1.4f, baseY - depthY * 1.4f)
                    lineTo(padStart + usableW + depthX * 1.4f, baseY - depthY * 1.4f)
                    lineTo(padStart + usableW, baseY)
                    close()
                }
                drawPath(floorPath, color = gridColor.copy(alpha = 0.28f))

                // Horizontal reference grid lines on back plane
                for (step in 1..4) {
                    val y = baseY - depthY - (maxBarH * step / 4f)
                    drawLine(
                        color = gridColor.copy(alpha = 0.4f),
                        start = Offset(padStart + depthX, y),
                        end = Offset(padStart + usableW + depthX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val slotW = usableW / n
                val barW = slotW * 0.62f
                val ribbonPoints = mutableListOf<Offset>()

                milestoneDays.forEachIndexed { i, day ->
                    val score = OfflineContent.recoveryScoreForDay(day, selectedMetric)
                    val barH = (score / 100f) * maxBarH
                    val x = padStart + i * slotW + (slotW - barW) / 2f
                    val topY = baseY - barH

                    val isCurrentOrPast = day <= currentStreakDays.coerceAtLeast(1)
                    val isSelected = i == selectedDayIndex

                    val frontColor = when {
                        isSelected -> primaryColor
                        isCurrentOrPast -> tertiaryColor
                        else -> secondaryColor.copy(alpha = 0.55f)
                    }
                    val sideColor = when {
                        isSelected -> Color(0xFF7D2E15)
                        isCurrentOrPast -> Color(0xFF284B37)
                        else -> secondaryColor.copy(alpha = 0.35f)
                    }
                    val topColor = when {
                        isSelected -> Color(0xFFFFA57D)
                        isCurrentOrPast -> Color(0xFF83C69E)
                        else -> Color(0xFFFFD194)
                    }

                    // Front face
                    val front = Path().apply {
                        moveTo(x, baseY)
                        lineTo(x, topY)
                        lineTo(x + barW, topY)
                        lineTo(x + barW, baseY)
                        close()
                    }
                    drawPath(
                        front,
                        brush = Brush.verticalGradient(
                            colors = listOf(frontColor, frontColor.copy(alpha = 0.72f)),
                            startY = topY,
                            endY = baseY
                        )
                    )

                    // Right 3D extruded face
                    val side = Path().apply {
                        moveTo(x + barW, baseY)
                        lineTo(x + barW, topY)
                        lineTo(x + barW + depthX, topY - depthY)
                        lineTo(x + barW + depthX, baseY - depthY)
                        close()
                    }
                    drawPath(side, color = sideColor)

                    // Top 3D cap face
                    val cap = Path().apply {
                        moveTo(x, topY)
                        lineTo(x + depthX, topY - depthY)
                        lineTo(x + barW + depthX, topY - depthY)
                        lineTo(x + barW, topY)
                        close()
                    }
                    drawPath(cap, color = topColor)

                    if (isSelected) {
                        drawPath(cap, color = Color.White.copy(alpha = 0.75f), style = Stroke(1.6.dp.toPx()))
                    }

                    val centerX = x + barW * 0.5f + depthX * 0.5f
                    ribbonPoints.add(Offset(centerX, topY - depthY * 0.5f - 6.dp.toPx()))

                    // Real Check-In Overlay Diamond Marker & Craving Badge Dot
                    if (showCheckInOverlay) {
                        val bucketCheckIns = checkInsByBucket[i].orEmpty()
                        if (bucketCheckIns.isNotEmpty()) {
                            val avgMood = bucketCheckIns.map { it.mood }.average().toFloat()
                            val hasSlip = bucketCheckIns.any { !it.tobaccoFree }
                            val markerY = baseY - (avgMood / 5f).coerceIn(0.18f, 1f) * maxBarH
                            val markerColor = if (hasSlip) errorColor else Color(0xFF1F7A4C)
                            val r = 5.8.dp.toPx()
                            val diamond = Path().apply {
                                moveTo(centerX, markerY - r)
                                lineTo(centerX + r, markerY)
                                lineTo(centerX, markerY + r)
                                lineTo(centerX - r, markerY)
                                close()
                            }
                            drawPath(diamond, color = Color.White)
                            drawPath(diamond, color = markerColor, style = Stroke(width = 2.dp.toPx()))
                            drawCircle(color = markerColor, radius = 2.2.dp.toPx(), center = Offset(centerX, markerY))
                        }

                        val cCount = cravingsByBucket[i] ?: 0
                        if (cCount > 0) {
                            drawCircle(
                                color = Color.White,
                                radius = 4.2.dp.toPx(),
                                center = Offset(x + barW * 0.5f, baseY + 10.dp.toPx())
                            )
                            drawCircle(
                                color = secondaryColor,
                                radius = 3.dp.toPx(),
                                center = Offset(x + barW * 0.5f, baseY + 10.dp.toPx())
                            )
                        }
                    }
                }

                // Glowing 3D progression trend ribbon above bars
                if (ribbonPoints.size > 1) {
                    val ribbon = Path().apply {
                        moveTo(ribbonPoints.first().x, ribbonPoints.first().y)
                        for (i in 1 until ribbonPoints.size) {
                            val prev = ribbonPoints[i - 1]
                            val curr = ribbonPoints[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        ribbon,
                        color = primaryColor.copy(alpha = 0.85f),
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val selPt = ribbonPoints[selectedDayIndex]
                    drawCircle(color = primaryColor.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = selPt)
                    drawCircle(color = primaryColor, radius = 4.5.dp.toPx(), center = selPt)
                }
            }

            // Day labels row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("D1", "D7", "D30", "D90", "D180", "1 Yr").forEach { lbl ->
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showCheckInOverlay) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "◇ Check-in mood marker  •  ● Craving logged in milestone",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))

            Slider(
                value = selectedDayIndex.toFloat(),
                onValueChange = { selectedDayIndex = it.roundToInt().coerceIn(0, milestoneDays.lastIndex) },
                valueRange = 0f..milestoneDays.lastIndex.toFloat(),
                steps = milestoneDays.size - 2,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("recovery_day_slider")
            )

            // Selected Day Summary Pill (including real check-in overlay info)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Day $selectedDay • ${selectedMetric.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${selectedScore.roundToInt()}% Projected",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Cumulative Saved",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatInr(projectedSavings),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (showCheckInOverlay && (selectedCheckIns.isNotEmpty() || selectedCravingsCount > 0)) {
                        Spacer(Modifier.height(6.dp))
                        val moodAvgText = if (selectedCheckIns.isNotEmpty()) {
                            String.format(Locale.US, "%.1f", selectedCheckIns.map { it.mood }.average())
                        } else "—"
                        Text(
                            text = "Real Data: ${selectedCheckIns.size} check-in(s) (Avg mood $moodAvgText/5) • $selectedCravingsCount craving(s)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
