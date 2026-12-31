package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DailyCheckIn
import com.example.data.TriggerType
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInDialog(
    existing: DailyCheckIn?,
    title: String,
    triggerLabelProvider: (TriggerType) -> String,
    onDismiss: () -> Unit,
    onSave: (tobaccoFree: Boolean, mood: Int, energy: Int, pranayamaDone: Boolean, peakTrigger: String, note: String) -> Unit
) {
    var tobaccoFree by remember(existing) { mutableStateOf(existing?.tobaccoFree ?: true) }
    var mood by remember(existing) { mutableIntStateOf(existing?.mood ?: 4) }
    var energy by remember(existing) { mutableIntStateOf(existing?.energy ?: 4) }
    var pranayamaDone by remember(existing) { mutableStateOf(existing?.pranayamaDone ?: false) }
    var peakTrigger by remember(existing) { mutableStateOf(existing?.peakTrigger.orEmpty()) }
    var note by remember(existing) { mutableStateOf(existing?.note.orEmpty()) }

    val moodLabels = mapOf(1 to "Low", 2 to "Tense", 3 to "Okay", 4 to "Calm", 5 to "Strong")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Did you stay tobacco-free today?", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tobaccoFree,
                        onClick = { tobaccoFree = true },
                        label = { Text("Yes, Free!") },
                        modifier = Modifier.testTag("checkin_free_yes")
                    )
                    FilterChip(
                        selected = !tobaccoFree,
                        onClick = { tobaccoFree = false },
                        label = { Text("Had a slip") },
                        modifier = Modifier.testTag("checkin_free_no")
                    )
                }

                Text("Mood: ${moodLabels[mood] ?: mood} ($mood/5)", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { score ->
                        FilterChip(
                            selected = mood == score,
                            onClick = { mood = score },
                            label = { Text("$score") }
                        )
                    }
                }

                Text("Energy Level: $energy/5", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = energy.toFloat(),
                    onValueChange = { energy = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    steps = 3
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pranayamaDone,
                        onCheckedChange = { pranayamaDone = it },
                        modifier = Modifier.testTag("checkin_pranayama_cb")
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Completed Pranayama / Breathing today", style = MaterialTheme.typography.bodyMedium)
                }

                Text("Strongest Trigger Today (optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriggerType.entries.forEach { t ->
                        FilterChip(
                            selected = peakTrigger == t.code,
                            onClick = { peakTrigger = if (peakTrigger == t.code) "" else t.code },
                            label = { Text(triggerLabelProvider(t), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 240) note = it },
                    label = { Text("Reflection Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(tobaccoFree, mood, energy, pranayamaDone, peakTrigger, note.trim()) },
                modifier = Modifier.testTag("checkin_save_btn")
            ) {
                Text("Save Pledge")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
