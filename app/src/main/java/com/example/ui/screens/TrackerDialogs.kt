package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CopingAction
import com.example.data.CravingLog
import com.example.data.SavingsGoal
import com.example.data.TobaccoType
import com.example.data.TriggerPlan
import com.example.data.TriggerType
import com.example.localization.AppLanguage
import com.example.localization.LocalizationContent
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LogCravingDialog(
    defaultType: String,
    activeLanguage: AppLanguage,
    editingLog: CravingLog? = null,
    onDismiss: () -> Unit,
    onSave: (CravingLog) -> Unit
) {
    val ui = LocalizationContent.ui(activeLanguage)
    var intensity by remember(editingLog) { mutableIntStateOf(editingLog?.intensity ?: 6) }
    var tobaccoType by remember(editingLog) { mutableStateOf(editingLog?.tobaccoType ?: defaultType) }
    var trigger by remember(editingLog) { mutableStateOf(editingLog?.trigger ?: TriggerType.CHAI_BREAK.code) }
    var coping by remember(editingLog) { mutableStateOf(editingLog?.copingAction ?: CopingAction.ANULOM_VILOM.code) }
    var resisted by remember(editingLog) { mutableStateOf(editingLog?.resisted ?: true) }
    var note by remember(editingLog) { mutableStateOf(editingLog?.note.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingLog == null) ui.logCravingTitle else ui.editCravingTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Intensity: $intensity / 10", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = intensity.toFloat(),
                    onValueChange = { intensity = it.roundToInt().coerceIn(1, 10) },
                    valueRange = 1f..10f,
                    steps = 8
                )

                Text("Tobacco Form", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TobaccoType.entries.forEach { t ->
                        FilterChip(
                            selected = tobaccoType == t.code,
                            onClick = { tobaccoType = t.code },
                            label = { Text(LocalizationContent.tobaccoLabel(activeLanguage, t), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Trigger", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriggerType.entries.forEach { t ->
                        FilterChip(
                            selected = trigger == t.code,
                            onClick = { trigger = t.code },
                            label = { Text(LocalizationContent.triggerLabel(activeLanguage, t), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Coping Action Taken", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CopingAction.entries.forEach { c ->
                        FilterChip(
                            selected = coping == c.code,
                            onClick = { coping = c.code },
                            label = { Text(LocalizationContent.copingLabel(activeLanguage, c), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Outcome", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = resisted,
                        onClick = { resisted = true },
                        label = { Text("Resisted!") },
                        modifier = Modifier.testTag("craving_outcome_resisted")
                    )
                    FilterChip(
                        selected = !resisted,
                        onClick = { resisted = false },
                        label = { Text("Slipped") },
                        modifier = Modifier.testTag("craving_outcome_slipped")
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 200) note = it },
                    label = { Text("Short Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (editingLog ?: CravingLog()).copy(
                        intensity = intensity,
                        tobaccoType = tobaccoType,
                        trigger = trigger,
                        copingAction = coping,
                        resisted = resisted,
                        note = note.trim()
                    )
                    onSave(saved)
                },
                modifier = Modifier.testTag("dialog_save_craving_btn")
            ) {
                Text(if (editingLog == null) "Save Log" else "Update Log")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun GoalDialog(
    editingGoal: SavingsGoal? = null,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var title by remember(editingGoal) { mutableStateOf(editingGoal?.title.orEmpty()) }
    var amount by remember(editingGoal) { mutableStateOf(editingGoal?.targetAmountInr?.toString().orEmpty()) }
    val validAmt = amount.toIntOrNull()?.takeIf { it > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingGoal == null) "New Savings Goal" else "Edit Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text("Goal (e.g., Family Dinner, Gold Coin)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() }.take(7) },
                    label = { Text("Target Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && validAmt != null) onSave(title.trim(), validAmt) },
                enabled = title.isNotBlank() && validAmt != null,
                modifier = Modifier.testTag("dialog_save_goal_btn")
            ) {
                Text(if (editingGoal == null) "Add Goal" else "Save Changes")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TriggerPlanDialog(
    activeLanguage: AppLanguage,
    editingPlan: TriggerPlan? = null,
    onDismiss: () -> Unit,
    onSave: (trigger: String, copingAction: String, thenPlan: String) -> Unit
) {
    var trigger by remember(editingPlan) { mutableStateOf(editingPlan?.trigger ?: TriggerType.CHAI_BREAK.code) }
    var coping by remember(editingPlan) { mutableStateOf(editingPlan?.copingAction ?: CopingAction.SAUNF_CHEW.code) }
    var thenPlan by remember(editingPlan) { mutableStateOf(editingPlan?.thenPlan.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingPlan == null) "New If-Then Plan" else "Edit If-Then Plan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("IF this trigger happens…", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriggerType.entries.forEach { t ->
                        FilterChip(
                            selected = trigger == t.code,
                            onClick = { trigger = t.code },
                            label = { Text(LocalizationContent.triggerLabel(activeLanguage, t), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("THEN I will do…", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CopingAction.entries.forEach { c ->
                        FilterChip(
                            selected = coping == c.code,
                            onClick = { coping = c.code },
                            label = { Text(LocalizationContent.copingLabel(activeLanguage, c), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = thenPlan,
                    onValueChange = { if (it.length <= 200) thenPlan = it },
                    label = { Text("My personal action step") },
                    placeholder = { Text("e.g., Chew roasted saunf and drink warm water") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fallback = LocalizationContent.copingLabel(activeLanguage, CopingAction.fromCode(coping))
                    onSave(trigger, coping, thenPlan.trim().ifEmpty { fallback })
                },
                modifier = Modifier.testTag("dialog_save_plan_btn")
            ) {
                Text(if (editingPlan == null) "Save Plan" else "Update Plan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
