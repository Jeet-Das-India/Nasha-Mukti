package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CopingAction
import com.example.data.CravingLog
import com.example.data.CustomUnitPrices
import com.example.data.DailyCheckIn
import com.example.data.SavingsGoal
import com.example.data.TobaccoType
import com.example.data.TriggerPlan
import com.example.data.TriggerType
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationContent
import com.example.ui.components.TrendAnalyticsChart
import com.example.ui.components.formatInr
import com.example.viewmodel.StreakSnapshot
import kotlin.math.roundToInt

@Composable
fun TrackerScreen(
    profile: UserProfile,
    streak: StreakSnapshot,
    cravings: List<CravingLog>,
    goals: List<SavingsGoal>,
    checkIns: List<DailyCheckIn>,
    triggerPlans: List<TriggerPlan>,
    customUnitPrices: CustomUnitPrices,
    activeLanguage: AppLanguage,
    openCravingDialogInitially: Boolean = false,
    onCravingDialogConsumed: () -> Unit = {},
    onLogCraving: (CravingLog) -> Unit,
    onUpdateCraving: (CravingLog) -> Unit,
    onDeleteCraving: (String) -> Unit,
    onAddGoal: (String, Int, String) -> Unit,
    onUpdateGoal: (String, String, Int) -> Unit,
    onToggleGoalAchieved: (String, Boolean) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onAddTriggerPlan: (String, String, String) -> Unit,
    onUpdateTriggerPlan: (String, String, String, String) -> Unit,
    onDeleteTriggerPlan: (String) -> Unit,
    onSaveCustomPrices: (CustomUnitPrices) -> Unit,
    onUpdateDailySpend: (Int) -> Unit
) {
    val strings = AppStrings.forLanguage(activeLanguage)
    val ui = LocalizationContent.ui(activeLanguage)

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Cravings, 1=Savings
    var showLogDialog by remember(openCravingDialogInitially) { mutableStateOf(openCravingDialogInitially) }
    var editingCraving by remember { mutableStateOf<CravingLog?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    var showPlanDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<TriggerPlan?>(null) }

    // Interactive Calculator State
    var calcCigs by remember { mutableIntStateOf(if (profile.tobaccoTypes.contains("CIGARETTE")) profile.dailyUnits.coerceAtMost(20) else 0) }
    var calcBidi by remember { mutableIntStateOf(if (profile.tobaccoTypes.contains("BIDI")) profile.dailyUnits.coerceAtMost(25) else 0) }
    var calcGutka by remember { mutableIntStateOf(if (profile.tobaccoTypes.contains("GUTKA")) profile.dailyUnits.coerceAtMost(15) else 0) }
    var calcKhaini by remember { mutableIntStateOf(if (profile.tobaccoTypes.contains("KHAINI") || profile.tobaccoTypes.contains("PAN_MASALA")) 4 else 0) }

    val calcDailyTotal = calcCigs * customUnitPrices.cigarette +
        calcBidi * customUnitPrices.bidi +
        calcGutka * customUnitPrices.gutka +
        calcKhaini * customUnitPrices.khaini

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.cravingTrackerTitle, maxLines = 1) },
                icon = { Icon(Icons.Rounded.Psychology, null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tracker_tab_cravings")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.savingsCalcTitle, maxLines = 1) },
                icon = { Icon(Icons.Rounded.Savings, null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tracker_tab_savings")
            )
        }

        if (selectedTab == 0) {
            val resistedCount = cravings.count { it.resisted }
            val triggerStats = cravings.groupingBy { it.trigger }.eachCount().entries.sortedByDescending { it.value }.take(4)

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. 7-Day Craving Intensity & Mood Trend Chart
                item {
                    TrendAnalyticsChart(cravings = cravings, checkIns = checkIns)
                }

                // 2. Victory Rate + Top Triggers
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                    Text("Craving Victory Rate", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val rate = if (cravings.isEmpty()) 100 else (resistedCount * 100 / cravings.size)
                                    Text(
                                        "$rate% ($resistedCount / ${cravings.size})",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Button(
                                    onClick = {
                                        editingCraving = null
                                        showLogDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp).testTag("open_log_craving_btn")
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.logCraving)
                                }
                            }

                            if (triggerStats.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("Top Triggers", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(6.dp))
                                triggerStats.forEach { (code, count) ->
                                    val pct = count.toFloat() / cravings.size.coerceAtLeast(1).toFloat()
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            LocalizationContent.triggerLabel(activeLanguage, TriggerType.fromCode(code)),
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.width(120.dp)
                                        )
                                        LinearProgressIndicator(
                                            progress = { pct },
                                            modifier = Modifier.weight(1f).height(7.dp),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("$count", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Personal If-Then Relapse Prevention Plan
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(ui.triggerPlanTitle, style = MaterialTheme.typography.titleSmall)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        editingPlan = null
                                        showPlanDialog = true
                                    },
                                    modifier = Modifier.height(48.dp).testTag("add_plan_btn")
                                ) {
                                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add")
                                }
                            }

                            if (triggerPlans.isEmpty()) {
                                Text(
                                    "Tap a smart starter below from your triggers to build your relapse shield:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val starters = remember(profile.triggers) {
                                    val base = profile.triggers.ifEmpty { listOf("CHAI_BREAK", "STRESS", "AFTER_MEAL") }
                                    base.take(3).map { code ->
                                        when (code) {
                                            "CHAI_BREAK" -> Triple("CHAI_BREAK", "SAUNF_CHEW", "Chew roasted saunf & sip warm water")
                                            "AFTER_MEAL" -> Triple("AFTER_MEAL", "MULETHI", "Chew elaichi/laung right after meals")
                                            "STRESS" -> Triple("STRESS", "ANULOM_VILOM", "Do 3 rounds of Anulom Vilom breathing")
                                            "FRIENDS" -> Triple("FRIENDS", "CALL_FRIEND", "Excuse myself for 2 mins & call my Sathi")
                                            else -> Triple(code, "WARM_WATER", "Drink warm water & walk for 5 minutes")
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    starters.forEach { (trig, cop, actionText) ->
                                        AssistChip(
                                            onClick = { onAddTriggerPlan(trig, cop, actionText) },
                                            label = {
                                                Text(
                                                    "+ ${LocalizationContent.triggerLabel(activeLanguage, TriggerType.fromCode(trig))}",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        )
                                    }
                                }
                            } else {
                                triggerPlans.forEach { plan ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "IF ${LocalizationContent.triggerLabel(activeLanguage, TriggerType.fromCode(plan.trigger))}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                                Text(
                                                    text = "THEN ${plan.thenPlan.ifBlank { LocalizationContent.copingLabel(activeLanguage, CopingAction.fromCode(plan.copingAction)) }}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    editingPlan = plan
                                                    showPlanDialog = true
                                                }
                                            ) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit plan", modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { onDeleteTriggerPlan(plan.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete plan", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Cravings History List (Editable + Deletable)
                if (cravings.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No cravings logged yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Log every urge — resisted or slipped — to spot chai-break and stress patterns.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(cravings, key = { it.id }) { log ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (log.resisted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = if (log.resisted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${LocalizationContent.triggerLabel(activeLanguage, TriggerType.fromCode(log.trigger))} • ${log.intensity}/10",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${LocalizationContent.tobaccoLabel(activeLanguage, TobaccoType.fromCode(log.tobaccoType))} • ${LocalizationContent.copingLabel(activeLanguage, CopingAction.fromCode(log.copingAction))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (log.note.isNotBlank()) {
                                        Text(
                                            text = log.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingCraving = log
                                        showLogDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_craving_${log.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit craving log", modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteCraving(log.id) },
                                    modifier = Modifier.testTag("delete_craving_${log.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete craving log", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Savings Hero
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Total Saved So Far", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
                            Text(
                                text = formatInr(streak.totalSavedInr),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(Modifier.height(6.dp))
                            val monthly = profile.dailySpendInr.toLong() * 30L
                            val yearly = profile.dailySpendInr.toLong() * 365L
                            val tenYr = yearly * 10L
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                ProjectionChip("1 Month", formatInr(monthly))
                                ProjectionChip("1 Year", formatInr(yearly))
                                ProjectionChip("10 Years", formatInr(tenYr))
                            }
                        }
                    }
                }

                // Interactive Multi-Tobacco Cost Calculator with Custom Unit Prices
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Desi Tobacco Cost Calculator", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Customize price per stick/pouch (saved offline) & adjust daily use:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CalcRowWithPrice(
                                label = LocalizationContent.tobaccoLabel(activeLanguage, TobaccoType.CIGARETTE),
                                count = calcCigs,
                                unitPrice = customUnitPrices.cigarette,
                                range = 0f..30f,
                                onCountChange = { calcCigs = it },
                                onPriceChange = { onSaveCustomPrices(customUnitPrices.copy(cigarette = it.coerceIn(1, 200))) }
                            )
                            CalcRowWithPrice(
                                label = LocalizationContent.tobaccoLabel(activeLanguage, TobaccoType.BIDI),
                                count = calcBidi,
                                unitPrice = customUnitPrices.bidi,
                                range = 0f..40f,
                                onCountChange = { calcBidi = it },
                                onPriceChange = { onSaveCustomPrices(customUnitPrices.copy(bidi = it.coerceIn(1, 100))) }
                            )
                            CalcRowWithPrice(
                                label = LocalizationContent.tobaccoLabel(activeLanguage, TobaccoType.GUTKA),
                                count = calcGutka,
                                unitPrice = customUnitPrices.gutka,
                                range = 0f..25f,
                                onCountChange = { calcGutka = it },
                                onPriceChange = { onSaveCustomPrices(customUnitPrices.copy(gutka = it.coerceIn(1, 200))) }
                            )
                            CalcRowWithPrice(
                                label = "${LocalizationContent.tobaccoLabel(activeLanguage, TobaccoType.KHAINI)} / Pan Masala",
                                count = calcKhaini,
                                unitPrice = customUnitPrices.khaini,
                                range = 0f..20f,
                                onCountChange = { calcKhaini = it },
                                onPriceChange = { onSaveCustomPrices(customUnitPrices.copy(khaini = it.coerceIn(1, 200))) }
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Estimated Daily Spend", style = MaterialTheme.typography.labelMedium)
                                        Text(
                                            "${formatInr(calcDailyTotal)}/day • ${formatInr(calcDailyTotal * 365L)}/yr",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { if (calcDailyTotal > 0) onUpdateDailySpend(calcDailyTotal) },
                                        enabled = calcDailyTotal > 0,
                                        modifier = Modifier.height(48.dp).testTag("apply_calc_spend_btn")
                                    ) {
                                        Text("Apply")
                                    }
                                }
                            }
                        }
                    }
                }

                // Savings Goals Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Family & Personal Goals", style = MaterialTheme.typography.titleLarge)
                        Button(
                            onClick = {
                                editingGoal = null
                                showGoalDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("add_goal_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add Goal")
                        }
                    }
                }

                items(goals, key = { it.id }) { goal ->
                    val pct = (streak.totalSavedInr.toFloat() / goal.targetAmountInr.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = goal.achieved,
                                onCheckedChange = { onToggleGoalAchieved(goal.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${formatInr(streak.totalSavedInr)} / ${formatInr(goal.targetAmountInr)} (${(pct * 100).roundToInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingGoal = goal
                                    showGoalDialog = true
                                },
                                modifier = Modifier.testTag("edit_goal_${goal.id}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit goal", modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete goal", modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        LogCravingDialog(
            defaultType = profile.tobaccoTypes.firstOrNull() ?: TobaccoType.CIGARETTE.code,
            activeLanguage = activeLanguage,
            editingLog = editingCraving,
            onDismiss = {
                showLogDialog = false
                editingCraving = null
                onCravingDialogConsumed()
            },
            onSave = { log ->
                if (editingCraving == null) onLogCraving(log) else onUpdateCraving(log)
                showLogDialog = false
                editingCraving = null
                onCravingDialogConsumed()
            }
        )
    }

    if (showGoalDialog) {
        GoalDialog(
            editingGoal = editingGoal,
            onDismiss = {
                showGoalDialog = false
                editingGoal = null
            },
            onSave = { title, amt ->
                val current = editingGoal
                if (current == null) onAddGoal(title, amt, "GOLD")
                else onUpdateGoal(current.id, title, amt)
                showGoalDialog = false
                editingGoal = null
            }
        )
    }

    if (showPlanDialog) {
        TriggerPlanDialog(
            activeLanguage = activeLanguage,
            editingPlan = editingPlan,
            onDismiss = {
                showPlanDialog = false
                editingPlan = null
            },
            onSave = { trig, cop, thenText ->
                val current = editingPlan
                if (current == null) onAddTriggerPlan(trig, cop, thenText)
                else onUpdateTriggerPlan(current.id, trig, cop, thenText)
                showPlanDialog = false
                editingPlan = null
            }
        )
    }
}

@Composable
private fun ProjectionChip(label: String, amount: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f))
        Text(amount, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onTertiaryContainer)
    }
}

@Composable
private fun CalcRowWithPrice(
    label: String,
    count: Int,
    unitPrice: Int,
    range: ClosedFloatingPointRange<Float>,
    onCountChange: (Int) -> Unit,
    onPriceChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                Text("$count/day × ₹$unitPrice = ${formatInr(count * unitPrice)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (unitPrice > 1) onPriceChange(unitPrice - 1) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease price", modifier = Modifier.size(18.dp))
                }
                Text("₹$unitPrice", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                IconButton(onClick = { onPriceChange(unitPrice + 1) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase price", modifier = Modifier.size(18.dp))
                }
            }
        }
        Slider(value = count.toFloat(), onValueChange = { onCountChange(it.roundToInt()) }, valueRange = range)
    }
}
