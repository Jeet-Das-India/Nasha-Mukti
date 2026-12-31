package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.OfflineContent
import com.example.data.TobaccoType
import com.example.data.TriggerType
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationContent
import com.example.ui.components.LotusDivider
import com.example.ui.components.formatInr
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    userId: String,
    googleEmail: String,
    googleName: String,
    activeLanguage: AppLanguage,
    isSaving: Boolean,
    existingProfile: UserProfile? = null,
    onLanguageSelected: (AppLanguage) -> Unit,
    onComplete: (UserProfile, String?, Int?) -> Unit
) {
    val strings = AppStrings.forLanguage(activeLanguage)
    val ui = LocalizationContent.ui(activeLanguage)
    var step by remember { mutableIntStateOf(0) }

    // Step 1: Personal, Contact & State
    var name by remember { mutableStateOf(existingProfile?.displayName?.ifBlank { googleName } ?: googleName.ifBlank { "" }) }
    var phone by remember { mutableStateOf(existingProfile?.contactPhone ?: "") }
    var recoveryEmail by remember { mutableStateOf(existingProfile?.recoveryEmail?.ifBlank { googleEmail } ?: googleEmail) }
    var selectedState by remember { mutableStateOf(existingProfile?.stateCode ?: "Maharashtra") }
    var stateMenuOpen by remember { mutableStateOf(false) }

    // Step 2: Tobacco Types & Spend
    val selectedTypes = remember {
        mutableStateListOf<String>().apply {
            val init = existingProfile?.tobaccoTypes.orEmpty()
            if (init.isNotEmpty()) addAll(init) else add(TobaccoType.CIGARETTE.code)
        }
    }
    var dailyUnits by remember { mutableIntStateOf(existingProfile?.dailyUnits?.takeIf { it > 0 } ?: 8) }
    var dailySpend by remember { mutableIntStateOf(existingProfile?.dailySpendInr?.takeIf { it > 0 } ?: 150) }
    var yearsUsed by remember { mutableIntStateOf(existingProfile?.yearsUsed?.takeIf { it > 0 } ?: 4) }

    // Step 3: Triggers & Motivation
    val selectedTriggers = remember {
        mutableStateListOf<String>().apply {
            val init = existingProfile?.triggers.orEmpty()
            if (init.isNotEmpty()) addAll(init) else addAll(listOf(TriggerType.CHAI_BREAK.code, TriggerType.STRESS.code))
        }
    }
    var motivation by remember {
        mutableStateOf(existingProfile?.motivation?.ifBlank { "For my family, lungs, and peace of mind" } ?: "For my family, lungs, and peace of mind")
    }

    // Step 4: Quit Start & First Goal
    var daysAlreadyFree by remember { mutableIntStateOf(0) }
    var firstGoalTitle by remember { mutableStateOf("Gold Coin / Family Gift") }
    var firstGoalAmount by remember { mutableStateOf("5000") }

    val phoneDigits = phone.filter { it.isDigit() }
    val step1Valid = name.trim().isNotEmpty() && (phone.isBlank() || phoneDigits.length >= 10)
    val step2Valid = selectedTypes.isNotEmpty() && dailySpend > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Header & Step Indicator
            Text(
                text = strings.onboardingTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Step ${step + 1} of 4 • Tailors your streak, savings & organ recovery plan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            // Step Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedContent(targetState = step, label = "onboardingStep") { currentStep ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            when (currentStep) {
                                0 -> {
                                    Text(
                                        text = ui.stepProfileTitle,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { if (it.length <= 80) name = it },
                                        label = { Text(ui.fullNameLabel) },
                                        leadingIcon = { Icon(Icons.Rounded.Person, null) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_name_input")
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { if (it.length <= 16) phone = it },
                                        label = { Text(ui.phoneLabel) },
                                        leadingIcon = { Icon(Icons.Rounded.Phone, null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        isError = phone.isNotBlank() && phoneDigits.length < 10,
                                        supportingText = {
                                            if (phone.isNotBlank() && phoneDigits.length < 10) {
                                                Text("Enter at least 10 digits")
                                            }
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = recoveryEmail,
                                        onValueChange = { if (it.length <= 120) recoveryEmail = it },
                                        label = { Text("Recovery Email") },
                                        leadingIcon = { Icon(Icons.Rounded.Email, null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_email_input")
                                    )
                                    ExposedDropdownMenuBox(
                                        expanded = stateMenuOpen,
                                        onExpandedChange = { stateMenuOpen = it }
                                    ) {
                                        OutlinedTextField(
                                            value = selectedState,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(ui.stateLabel) },
                                            leadingIcon = { Icon(Icons.Rounded.Place, null) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuOpen) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .testTag("onboard_state_dropdown")
                                        )
                                        ExposedDropdownMenu(
                                            expanded = stateMenuOpen,
                                            onDismissRequest = { stateMenuOpen = false }
                                        ) {
                                            OfflineContent.allStateNames.forEach { stateName ->
                                                DropdownMenuItem(
                                                    text = { Text(stateName) },
                                                    onClick = {
                                                        selectedState = stateName
                                                        stateMenuOpen = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "App Language (10 Offline Packs)",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AppLanguage.entries.forEach { lang ->
                                            FilterChip(
                                                selected = activeLanguage == lang,
                                                onClick = { onLanguageSelected(lang) },
                                                label = { Text(lang.nativeName) }
                                            )
                                        }
                                    }
                                }

                                1 -> {
                                    Text(
                                        text = ui.stepHabitTitle,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = ui.stepHabitSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TobaccoType.entries.forEach { type ->
                                            val picked = type.code in selectedTypes
                                            FilterChip(
                                                selected = picked,
                                                onClick = {
                                                    if (picked && selectedTypes.size > 1) selectedTypes.remove(type.code)
                                                    else if (!picked) selectedTypes.add(type.code)
                                                },
                                                label = { Text(LocalizationContent.tobaccoLabel(activeLanguage, type)) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.testTag("tobacco_${type.code.lowercase()}")
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${ui.dailyUnitsLabel}: $dailyUnits",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Slider(
                                        value = dailyUnits.toFloat(),
                                        onValueChange = { dailyUnits = it.roundToInt() },
                                        valueRange = 1f..60f
                                    )

                                    Text(
                                        text = "${ui.dailySpendLabel}: ${formatInr(dailySpend)}  •  Yearly: ${formatInr(dailySpend * 365L)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Slider(
                                        value = dailySpend.toFloat(),
                                        onValueChange = { dailySpend = (it / 10f).roundToInt() * 10 },
                                        valueRange = 10f..1500f
                                    )

                                    Text(
                                        text = "${ui.yearsUsedLabel}: $yearsUsed yrs",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Slider(
                                        value = yearsUsed.toFloat(),
                                        onValueChange = { yearsUsed = it.roundToInt() },
                                        valueRange = 1f..45f
                                    )
                                }

                                2 -> {
                                    Text(
                                        text = ui.stepTriggerTitle,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = ui.stepTriggerSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TriggerType.entries.forEach { trigger ->
                                            val picked = trigger.code in selectedTriggers
                                            FilterChip(
                                                selected = picked,
                                                onClick = {
                                                    if (picked) selectedTriggers.remove(trigger.code)
                                                    else selectedTriggers.add(trigger.code)
                                                },
                                                label = { Text(LocalizationContent.triggerLabel(activeLanguage, trigger)) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = motivation,
                                        onValueChange = { if (it.length <= 160) motivation = it },
                                        label = { Text(ui.motivationLabel) },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_motivation_input")
                                    )
                                }

                                else -> {
                                    Text(
                                        text = ui.stepGoalTitle,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = ui.stepGoalSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(0 to "Start Today", 1 to "1 Day Ago", 3 to "3 Days Ago", 7 to "1 Week Ago", 30 to "1 Month Ago").forEach { (d, lbl) ->
                                            FilterChip(
                                                selected = daysAlreadyFree == d,
                                                onClick = { daysAlreadyFree = d },
                                                label = { Text(lbl) }
                                            )
                                        }
                                    }
                                    LotusDivider()
                                    OutlinedTextField(
                                        value = firstGoalTitle,
                                        onValueChange = { if (it.length <= 80) firstGoalTitle = it },
                                        label = { Text(ui.firstGoalLabel) },
                                        leadingIcon = { Icon(Icons.Rounded.Savings, null) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = firstGoalAmount,
                                        onValueChange = { firstGoalAmount = it.filter { ch -> ch.isDigit() }.take(7) },
                                        label = { Text(ui.targetAmountLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = strings.sankalpPledge,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Footer Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                        modifier = Modifier.height(52.dp).testTag("onboard_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.backLabel)
                    }
                }
                Button(
                    onClick = {
                        if (step < 3) {
                            step += 1
                        } else {
                            val quitStart = existingProfile?.quitStartMillis?.takeIf { daysAlreadyFree == 0 && it > 0L }
                                ?: (System.currentTimeMillis() - daysAlreadyFree * 86_400_000L)
                            val profile = UserProfile(
                                userId = userId,
                                displayName = name.trim().ifEmpty { "Sankalp Warrior" },
                                email = googleEmail,
                                contactPhone = phone.trim(),
                                recoveryEmail = recoveryEmail.trim(),
                                stateCode = selectedState,
                                languageCode = activeLanguage.code,
                                onboardingCompleted = true,
                                tobaccoTypes = selectedTypes.toList(),
                                dailyUnits = dailyUnits,
                                dailySpendInr = dailySpend,
                                yearsUsed = yearsUsed,
                                triggers = selectedTriggers.toList(),
                                motivation = motivation.trim(),
                                quitStartMillis = quitStart,
                                longestStreakDays = maxOf(existingProfile?.longestStreakDays ?: 0, daysAlreadyFree),
                                totalResets = existingProfile?.totalResets ?: 0
                            )
                            val goalAmt = firstGoalAmount.toIntOrNull()
                            onComplete(
                                profile,
                                if (existingProfile == null) firstGoalTitle.trim().takeIf { it.isNotEmpty() } else null,
                                if (existingProfile == null) goalAmt else null
                            )
                        }
                    },
                    enabled = !isSaving && when (step) {
                        0 -> step1Valid
                        1 -> step2Valid
                        else -> true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("onboard_next_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (step < 3) strings.nextLabel else strings.startJourney,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            if (step < 3) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CheckCircle,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}
