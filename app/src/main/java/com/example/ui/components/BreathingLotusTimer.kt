package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private enum class BreathMode(val label: String, val inhaleSec: Int, val holdSec: Int, val exhaleSec: Int) {
    ANULOM("Anulom 4-2-6", 4, 2, 6),
    RELAX("4-7-8 Calm", 4, 7, 8)
}

@Composable
fun BreathingLotusTimer(
    onFinishedRound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(BreathMode.ANULOM) }
    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableIntStateOf(0) } // 0=inhale, 1=hold, 2=exhale
    var secondsLeft by remember { mutableIntStateOf(mode.inhaleSec) }
    var rounds by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, mode) {
        if (!running) return@LaunchedEffect
        while (running) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else {
                when (phase) {
                    0 -> {
                        phase = 1
                        secondsLeft = mode.holdSec
                    }
                    1 -> {
                        phase = 2
                        secondsLeft = mode.exhaleSec
                    }
                    else -> {
                        phase = 0
                        secondsLeft = mode.inhaleSec
                        rounds += 1
                        if (rounds == 3) onFinishedRound()
                    }
                }
            }
        }
    }

    val phaseText = when {
        !running -> "Ready"
        phase == 0 -> "Inhale slowly"
        phase == 1 -> "Hold gently"
        else -> "Exhale & release"
    }

    val targetScale = when {
        !running -> 0.62f
        phase == 0 -> 1.0f
        phase == 1 -> 0.96f
        else -> 0.50f
    }

    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 900),
        label = "lotusBreath"
    )

    val petalColor = MaterialTheme.colorScheme.secondary
    val innerColor = MaterialTheme.colorScheme.tertiary
    val ringColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BreathMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = {
                        mode = m
                        running = false
                        phase = 0
                        secondsLeft = m.inhaleSec
                    },
                    label = { Text(m.label) },
                    modifier = Modifier.testTag("breath_mode_${m.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier.size(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(210.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = size.minDimension * 0.45f * animScale

                drawCircle(
                    color = ringColor.copy(alpha = 0.14f),
                    radius = maxR * 1.15f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.4f),
                    radius = maxR * 1.08f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )

                val petals = 8
                for (i in 0 until petals) {
                    val angle = (2 * Math.PI * i) / petals
                    val px = cx + (maxR * 0.46f * cos(angle)).toFloat()
                    val py = cy + (maxR * 0.46f * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) petalColor.copy(alpha = 0.65f) else innerColor.copy(alpha = 0.55f),
                        radius = maxR * 0.42f,
                        center = Offset(px, py)
                    )
                }

                drawCircle(
                    color = Color(0xFFFFF8EE),
                    radius = maxR * 0.48f,
                    center = Offset(cx, cy)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (running) "$secondsLeft" else "ॐ",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = phaseText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(50.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = "Completed Rounds: $rounds",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp).testTag("breath_toggle_button")
            ) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (running) "Pause" else "Start Breathing")
            }
            FilledTonalButton(
                onClick = {
                    running = false
                    phase = 0
                    secondsLeft = mode.inhaleSec
                    rounds = 0
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp).testTag("breath_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset breathing timer")
            }
        }
    }
}
