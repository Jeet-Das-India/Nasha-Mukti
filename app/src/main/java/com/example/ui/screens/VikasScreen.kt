package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.CravingLog
import com.example.data.DailyCheckIn
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.ui.components.Improvement3DGraph
import com.example.ui.components.LotusDivider
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.OrganHealingVisualizer
import com.example.viewmodel.StreakSnapshot

private data class MilestoneEntry(val dayReq: Int, val title: String, val desc: String)

private val recoveryMilestones = listOf(
    MilestoneEntry(0, "20 Minutes", "Heart rate and blood pressure begin moving toward normal."),
    MilestoneEntry(1, "24 Hours", "Carbon monoxide leaves your blood; lungs clear carbon load."),
    MilestoneEntry(2, "48 Hours", "Nicotine leaves the body; taste & smell wake up sharply."),
    MilestoneEntry(7, "1 Week", "Oral tissues & breath improve; acute physical urges soften."),
    MilestoneEntry(14, "2 Weeks", "Walking and breathing feel lighter as blood circulation rises."),
    MilestoneEntry(30, "1 Month", "Morning cough fades and energy levels climb steadily."),
    MilestoneEntry(90, "3 Months", "Dopamine pathways reset; lung capacity improves markedly."),
    MilestoneEntry(180, "6 Months", "Gum/cheek lining stabilizes (huge win for gutka/khaini quitters)."),
    MilestoneEntry(365, "1 Year", "Major reduction in heart risk — a full tobacco-free year!")
)

@Composable
fun VikasScreen(
    profile: UserProfile,
    streak: StreakSnapshot,
    checkIns: List<DailyCheckIn>,
    cravings: List<CravingLog>,
    usesSmokeless: Boolean,
    activeLanguage: AppLanguage
) {
    val strings = AppStrings.forLanguage(activeLanguage)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Improvement3DGraph(
                currentStreakDays = streak.days,
                dailySpendInr = profile.dailySpendInr,
                title = strings.improvement3dTitle,
                checkIns = checkIns,
                cravings = cravings,
                quitStartMillis = profile.quitStartMillis
            )
        }

        item {
            OrganHealingVisualizer(
                liveStreakDays = streak.days,
                usesSmokeless = usesSmokeless,
                title = strings.organHealingTitle
            )
        }

        item {
            LotusDivider()
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tobacco Recovery Timeline",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(recoveryMilestones) { item ->
            val unlocked = streak.days >= item.dayReq
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (unlocked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (unlocked) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (unlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            MedicalDisclaimerBanner(text = strings.medicalDisclaimer)
        }
    }
}
