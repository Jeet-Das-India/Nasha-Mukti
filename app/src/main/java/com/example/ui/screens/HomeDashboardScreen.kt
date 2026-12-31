package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyCheckIn
import com.example.data.OfflineContent
import com.example.data.RecoveryMetric
import com.example.data.RecoveryRepository
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationContent
import com.example.ui.components.LotusDivider
import com.example.ui.components.MandalaWatermark
import com.example.ui.components.dialNumber
import com.example.ui.components.formatInr
import com.example.ui.components.shareSosMessage
import com.example.viewmodel.StreakSnapshot
import kotlin.math.roundToInt

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    streak: StreakSnapshot,
    checkIns: List<DailyCheckIn>,
    resistedCount: Int,
    activeLanguage: AppLanguage,
    onOpenSos: () -> Unit,
    onOpenCravingLog: () -> Unit,
    onOpenVikas: () -> Unit,
    onOpenSavings: () -> Unit,
    onOpenSwasthya: () -> Unit,
    onQuickCheckIn: () -> Unit
) {
    val context = LocalContext.current
    val strings = AppStrings.forLanguage(activeLanguage)
    val ui = LocalizationContent.ui(activeLanguage)
    var quoteOffset by remember { mutableIntStateOf(0) }
    val quote = OfflineContent.quoteForDay(activeLanguage, streak.days + quoteOffset)
    val todayTip = OfflineContent.ayurvedaRemedies[streak.days % OfflineContent.ayurvedaRemedies.size]
    val todayTipCopy = LocalizationContent.ayurvedaCopy(activeLanguage, todayTip)
    val todayCheckIn = checkIns.firstOrNull { it.dateKey == RecoveryRepository.todayDateKey() }
    val todayDone = todayCheckIn != null
    val overallHealthPct = OfflineContent.recoveryScoreForDay(streak.days, RecoveryMetric.OVERALL).roundToInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Streak Hero Card with Mandala Watermark
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF8C3315)
                            )
                        )
                    )
            ) {
                MandalaWatermark(
                    modifier = Modifier.matchParentSize(),
                    color = Color(0x2EFFD794)
                )
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Namaste, ${profile.displayName.substringBefore(" ")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFE6C7)
                            )
                            Text(
                                text = strings.streakTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFF5E8).copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            color = Color(0x33FFD794),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, Color(0x66FFD794))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD87A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = streak.milestoneBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFF5E8)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${streak.days}",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color(0xFFFFFBF4)
                        )
                        Column(modifier = Modifier.padding(bottom = 7.dp)) {
                            Text(
                                text = strings.daysFree,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFE6C7)
                            )
                            Text(
                                text = "${streak.hours} ${strings.hoursShort}  •  ${streak.minutes} ${strings.minsShort}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFF5E8).copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroStatPill(
                            label = strings.moneySaved,
                            value = formatInr(streak.totalSavedInr),
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatPill(
                            label = "Avoided",
                            value = "${streak.unitsAvoided}",
                            modifier = Modifier.weight(0.75f)
                        )
                        HeroStatPill(
                            label = strings.resistedLabel,
                            value = "$resistedCount",
                            modifier = Modifier.weight(0.75f)
                        )
                    }
                }
            }
        }

        // 2. Quick Actions Row (SOS Urge Wave + Log Craving + Daily Pledge)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenSos,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                    modifier = Modifier.weight(1f).testTag("home_sos_button")
                ) {
                    Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.sosBreathing, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                FilledTonalButton(
                    onClick = onOpenCravingLog,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                    modifier = Modifier.weight(1f).testTag("home_log_craving_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.logCraving, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }

        // 3. Daily Sankalp Pledge Card (always clickable to log or update mood/energy/triggers)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onQuickCheckIn)
                    .testTag("home_daily_pledge_card"),
                shape = RoundedCornerShape(20.dp),
                color = if (todayDone && todayCheckIn?.tobaccoFree == true) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (todayDone && todayCheckIn?.tobaccoFree == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (todayDone && todayCheckIn?.tobaccoFree == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (todayDone && todayCheckIn?.tobaccoFree == true) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (todayDone) "Today's Check-In Saved" else strings.dailyCheckIn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val detailText = if (todayCheckIn != null) {
                            val pranaText = if (todayCheckIn.pranayamaDone) " • Pranayama ✓" else ""
                            "Mood ${todayCheckIn.mood}/5 • Energy ${todayCheckIn.energy}/5$pranaText"
                        } else strings.sankalpPledge
                        Text(
                            text = detailText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (todayDone) "Edit" else "Check In",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3b. Trusted Buddy (Sathi) Quick SOS Actions when configured
        if (profile.buddyPhone.isNotBlank()) {
            item {
                val buddyLabel = profile.buddyName.ifBlank { "Sathi" }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { dialNumber(context, profile.buddyPhone) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_call_sathi_btn")
                    ) {
                        Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${ui.callSathiLabel}: $buddyLabel", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { shareSosMessage(context, profile.buddyName, profile.displayName) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_sos_text_btn")
                    ) {
                        Icon(Icons.Rounded.Message, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(ui.sosTextLabel, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 4. Desi Motivational Quote Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { quoteOffset += 1 }
                    .testTag("home_quote_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.dailyQuote,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = "Tap for next",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"${quote.text}\"",
                        style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "— ${quote.author}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Preview Tiles for 3D Recovery Graph & Animated Organ Healing
        item {
            LotusDivider(modifier = Modifier.padding(vertical = 2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenVikas)
                        .testTag("home_3d_preview_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "3D Recovery",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "$overallHealthPct% score today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { overallHealthPct / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenVikas)
                        .testTag("home_organ_preview_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Organ Healing",
                            style = MaterialTheme.typography.titleSmall
                        )
                        val lungPct = OfflineContent.recoveryScoreForDay(streak.days, RecoveryMetric.LUNGS).roundToInt()
                        Text(
                            text = "Lungs ~$lungPct% recovering",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { lungPct / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        // 6. Projected Yearly Savings Teaser
        item {
            val yearly = profile.dailySpendInr.toLong() * 365L
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSavings)
                    .testTag("home_savings_teaser"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "1-Year Projected Savings",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${formatInr(yearly)} at ${formatInr(profile.dailySpendInr)}/day",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f))
                }
            }
        }

        // 7. Daily Ayurvedic Tip
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSwasthya)
                    .testTag("home_ayurveda_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFlorist,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${strings.ayurvedaTip} • ${todayTipCopy.category}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = todayTipCopy.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = todayTipCopy.benefit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 8. Free Quitline Quick Dial Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { dialNumber(context, "1800112356") }
                    .testTag("home_quitline_banner"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Call,
                        contentDescription = "Call Free Quitline",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.quickHelpline,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Free Government Counseling • NMBA 14446 • Tele-MANAS 14416",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0x28FFF5E8),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFE6C7),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFFBF4),
                maxLines = 1
            )
        }
    }
}
