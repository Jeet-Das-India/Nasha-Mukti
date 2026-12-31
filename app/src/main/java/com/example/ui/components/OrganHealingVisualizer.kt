package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineContent
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun OrganHealingVisualizer(
    liveStreakDays: Int,
    usesSmokeless: Boolean,
    title: String,
    modifier: Modifier = Modifier
) {
    var selectedOrganId by remember { mutableStateOf("lungs") }
    var previewMode by remember { mutableStateOf(false) }
    var previewDays by remember { mutableFloatStateOf(liveStreakDays.coerceIn(1, 365).toFloat()) }

    val activeDays = if (previewMode) previewDays.roundToInt() else liveStreakDays.coerceAtLeast(0)
    val selectedOrgan = OfflineContent.organs.firstOrNull { it.id == selectedOrganId } ?: OfflineContent.organs.first()

    val infiniteTransition = rememberInfiniteTransition(label = "organPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lungBreath"
    )

    val outlineCol = MaterialTheme.colorScheme.outline
    val silhouetteFill = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val healGreen = MaterialTheme.colorScheme.tertiary
    val healGold = MaterialTheme.colorScheme.secondary
    val healAccent = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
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
                        text = "Tap any glowing organ to inspect healing",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Switch(
                        checked = previewMode,
                        onCheckedChange = { previewMode = it },
                        modifier = Modifier.testTag("organ_preview_switch")
                    )
                }
            }

            if (previewMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Day ${previewDays.roundToInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(68.dp)
                    )
                    Slider(
                        value = previewDays,
                        onValueChange = { previewDays = it },
                        valueRange = 0f..365f,
                        modifier = Modifier.weight(1f).testTag("organ_preview_slider")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Anatomical Human Silhouette Canvas
                Canvas(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(310.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                val cx = w / 2f
                                val targets = mapOf(
                                    "brain" to Offset(cx, h * 0.13f),
                                    "mouth" to Offset(cx, h * 0.22f),
                                    "lungs" to Offset(cx, h * 0.39f),
                                    "heart" to Offset(cx + w * 0.04f, h * 0.44f),
                                    "digestion" to Offset(cx, h * 0.59f)
                                )
                                val nearest = targets.minByOrNull { (_, pos) ->
                                    hypot((offset.x - pos.x).toDouble(), (offset.y - pos.y).toDouble())
                                }
                                if (nearest != null) {
                                    selectedOrganId = nearest.key
                                }
                            }
                        }
                        .testTag("organ_body_canvas")
                ) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f

                    // Aura halo behind body
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(healGreen.copy(alpha = 0.18f * pulse.coerceAtMost(1.1f)), Color.Transparent),
                            center = Offset(cx, h * 0.42f),
                            radius = w * 0.52f
                        ),
                        radius = w * 0.52f,
                        center = Offset(cx, h * 0.42f)
                    )

                    // Head
                    drawCircle(
                        color = silhouetteFill,
                        radius = w * 0.15f,
                        center = Offset(cx, h * 0.145f)
                    )
                    drawCircle(
                        color = outlineCol,
                        radius = w * 0.15f,
                        center = Offset(cx, h * 0.145f),
                        style = Stroke(1.6.dp.toPx())
                    )

                    // Neck
                    drawRoundRect(
                        color = silhouetteFill,
                        topLeft = Offset(cx - w * 0.055f, h * 0.215f),
                        size = Size(w * 0.11f, h * 0.07f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Torso silhouette
                    val torso = Path().apply {
                        moveTo(cx - w * 0.28f, h * 0.30f)
                        quadraticTo(cx, h * 0.25f, cx + w * 0.28f, h * 0.30f)
                        quadraticTo(cx + w * 0.34f, h * 0.46f, cx + w * 0.25f, h * 0.69f)
                        quadraticTo(cx, h * 0.75f, cx - w * 0.25f, h * 0.69f)
                        quadraticTo(cx - w * 0.34f, h * 0.46f, cx - w * 0.28f, h * 0.30f)
                        close()
                    }
                    drawPath(torso, color = silhouetteFill)
                    drawPath(torso, color = outlineCol, style = Stroke(1.6.dp.toPx()))

                    // Arms
                    drawRoundRect(
                        color = silhouetteFill,
                        topLeft = Offset(cx - w * 0.40f, h * 0.31f),
                        size = Size(w * 0.10f, h * 0.37f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = silhouetteFill,
                        topLeft = Offset(cx + w * 0.30f, h * 0.31f),
                        size = Size(w * 0.10f, h * 0.37f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )

                    // Legs
                    drawRoundRect(
                        color = silhouetteFill,
                        topLeft = Offset(cx - w * 0.20f, h * 0.69f),
                        size = Size(w * 0.15f, h * 0.26f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = silhouetteFill,
                        topLeft = Offset(cx + w * 0.05f, h * 0.69f),
                        size = Size(w * 0.15f, h * 0.26f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )

                    // Helper to calculate healing color
                    fun organColor(id: String, fullDays: Int): Color {
                        val p = (activeDays.toFloat() / fullDays.toFloat()).coerceIn(0f, 1f)
                        return when {
                            p >= 0.7f -> healGreen
                            p >= 0.25f -> healGold
                            else -> healAccent
                        }
                    }

                    // 1. Brain node
                    val brainPt = Offset(cx, h * 0.128f)
                    val brainCol = organColor("brain", 90)
                    if (selectedOrganId == "brain") {
                        drawCircle(brainCol.copy(alpha = 0.28f), radius = 16.dp.toPx() * pulse, center = brainPt)
                    }
                    drawCircle(brainCol, radius = 9.dp.toPx(), center = brainPt)

                    // 2. Mouth / Throat / Gums node
                    val mouthPt = Offset(cx, h * 0.21f)
                    val mouthCol = organColor("mouth", 180)
                    if (selectedOrganId == "mouth") {
                        drawCircle(mouthCol.copy(alpha = 0.28f), radius = 14.dp.toPx() * pulse, center = mouthPt)
                    }
                    drawRoundRect(
                        color = mouthCol,
                        topLeft = Offset(mouthPt.x - 10.dp.toPx(), mouthPt.y - 4.dp.toPx()),
                        size = Size(20.dp.toPx(), 8.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )

                    // 3. Animated breathing Lungs
                    val lungCol = organColor("lungs", 270)
                    val lungY = h * 0.39f
                    val lw = 18.dp.toPx() * breathScale
                    val lh = 28.dp.toPx() * breathScale
                    if (selectedOrganId == "lungs") {
                        drawCircle(lungCol.copy(alpha = 0.22f), radius = 34.dp.toPx() * pulse, center = Offset(cx, lungY))
                    }
                    // Left lung lobe
                    drawRoundRect(
                        color = lungCol.copy(alpha = 0.85f),
                        topLeft = Offset(cx - lw - 4.dp.toPx(), lungY - lh / 2f),
                        size = Size(lw, lh),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Right lung lobe
                    drawRoundRect(
                        color = lungCol.copy(alpha = 0.85f),
                        topLeft = Offset(cx + 4.dp.toPx(), lungY - lh / 2f),
                        size = Size(lw, lh),
                        cornerRadius = CornerRadius(24f, 24f)
                    )

                    // 4. Heart (beats gently)
                    val heartPt = Offset(cx + 4.dp.toPx(), h * 0.43f)
                    val heartCol = organColor("heart", 365)
                    val heartR = 8.dp.toPx() * (0.9f + (pulse - 0.72f) * 0.28f)
                    if (selectedOrganId == "heart") {
                        drawCircle(heartCol.copy(alpha = 0.32f), radius = 18.dp.toPx() * pulse, center = heartPt)
                    }
                    drawCircle(heartCol, radius = heartR, center = heartPt)
                    drawCircle(Color.White.copy(alpha = 0.7f), radius = heartR * 0.35f, center = heartPt)

                    // 5. Liver / Digestion
                    val digPt = Offset(cx, h * 0.58f)
                    val digCol = organColor("digestion", 120)
                    if (selectedOrganId == "digestion") {
                        drawCircle(digCol.copy(alpha = 0.28f), radius = 22.dp.toPx() * pulse, center = digPt)
                    }
                    drawRoundRect(
                        color = digCol.copy(alpha = 0.88f),
                        topLeft = Offset(digPt.x - 19.dp.toPx(), digPt.y - 10.dp.toPx()),
                        size = Size(38.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(18f, 18f)
                    )

                    // Subtle spine energy line connecting chakras
                    drawLine(
                        color = Color.White.copy(alpha = 0.38f),
                        start = Offset(cx, h * 0.14f),
                        end = Offset(cx, h * 0.61f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Quick Organ List Buttons
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OfflineContent.organs.forEach { organ ->
                        val pct = ((activeDays.toFloat() / organ.fullRecoveryDays.toFloat()).coerceIn(0f, 1f) * 100f).roundToInt()
                        val selected = organ.id == selectedOrganId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOrganId = organ.id }
                                .testTag("organ_btn_${organ.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary) else null
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = organ.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(5.dp),
                                    color = if (pct >= 70) healGreen else if (pct >= 25) healGold else healAccent,
                                    trackColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animated Selected Organ Detail Panel
            AnimatedContent(targetState = selectedOrgan, label = "organDetail") { organ ->
                val pct = ((activeDays.toFloat() / organ.fullRecoveryDays.toFloat()).coerceIn(0f, 1f) * 100f).roundToInt()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = organ.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = organ.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = MaterialTheme.colorScheme.tertiary
                            ) {
                                Text(
                                    text = "$pct% healed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (usesSmokeless) organ.smokelessNote else organ.smokingNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        organ.milestones.forEach { (time, note) ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Text(
                                    text = "$time: ",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
