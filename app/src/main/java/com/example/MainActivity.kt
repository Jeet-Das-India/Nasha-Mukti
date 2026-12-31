package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.CustomUnitPrices
import com.example.data.PreferencesStore
import com.example.data.RecoveryRepository
import com.example.data.ReminderSettings
import com.example.data.ThemeMode
import com.example.data.TriggerType
import com.example.data.UiState
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationContent
import com.example.ui.components.BreathingLotusTimer
import com.example.ui.components.DailyCheckInDialog
import com.example.ui.components.dialNumber
import com.example.ui.components.shareSosMessage
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SahayataScreen
import com.example.ui.screens.SwasthyaScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.screens.VikasScreen
import com.example.ui.theme.NashaMuktTheme
import com.example.viewmodel.RecoveryViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class MainTab(val route: String, val icon: ImageVector) {
    HOME("home", Icons.Rounded.Home),
    VIKAS("vikas", Icons.Rounded.AutoGraph),
    TRACKER("tracker", Icons.Rounded.TrackChanges),
    SWASTHYA("swasthya", Icons.Rounded.LocalFlorist),
    HELP("help", Icons.Rounded.SupportAgent)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NashaMuktRoot()
        }
    }
}

@Composable
private fun NashaMuktRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesStore(context.applicationContext) }
    val langCode by prefs.languageCode.collectAsStateWithLifecycle(initialValue = "en")
    val themeMode by prefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.LIGHT)
    val activeLanguage = AppLanguage.fromCode(langCode)

    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    NashaMuktTheme(darkTheme = useDark) {
        if (currentUser == null) {
            AuthScreen(
                activeLanguage = activeLanguage,
                onLanguageSelected = { lang ->
                    scope.launch { prefs.setLanguageCode(lang.code) }
                },
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        } else {
            val uid = currentUser!!.uid
            val googleEmail = currentUser!!.email.orEmpty()
            val googleName = currentUser!!.displayName.orEmpty()
            key(uid) {
                AuthenticatedAppShell(
                    userId = uid,
                    googleEmail = googleEmail,
                    googleName = googleName,
                    prefs = prefs,
                    activeLanguage = activeLanguage,
                    themeMode = themeMode
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(
    userId: String,
    googleEmail: String,
    googleName: String,
    prefs: PreferencesStore,
    activeLanguage: AppLanguage,
    themeMode: ThemeMode
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context) { RecoveryRepository(context.applicationContext) }

    val viewModel: RecoveryViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer { RecoveryViewModel(userId, repository, prefs) }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val cravingsState by viewModel.cravingsState.collectAsStateWithLifecycle()
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val checkInsState by viewModel.checkInsState.collectAsStateWithLifecycle()
    val triggerPlansState by viewModel.triggerPlansState.collectAsStateWithLifecycle()
    val customUnitPrices by viewModel.customUnitPrices.collectAsStateWithLifecycle(initialValue = CustomUnitPrices())
    val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle(initialValue = ReminderSettings())
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var showProfile by remember { mutableStateOf(false) }
    var showRetakeOnboarding by remember { mutableStateOf(false) }
    var showSosSheet by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }
    var pendingOpenCravingDialog by remember { mutableStateOf(false) }

    val strings = AppStrings.forLanguage(activeLanguage)
    val ui = LocalizationContent.ui(activeLanguage)

    when (val pState = profileState) {
        is UiState.Loading -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("Loading your Sankalp…", style = MaterialTheme.typography.bodyMedium)
                }
            }
            return
        }

        is UiState.Error -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Connection Issue", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(pState.message, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { signOutUser(credentialManager, scope) }) {
                        Text("Sign Out & Retry")
                    }
                }
            }
            return
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || !profile.onboardingCompleted || showRetakeOnboarding) {
                if (showRetakeOnboarding) {
                    BackHandler { showRetakeOnboarding = false }
                }
                OnboardingScreen(
                    userId = userId,
                    googleEmail = googleEmail,
                    googleName = googleName,
                    activeLanguage = activeLanguage,
                    isSaving = isSaving,
                    existingProfile = profile,
                    onLanguageSelected = { viewModel.setLanguage(it, alsoSaveProfile = false) },
                    onComplete = { savedProfile, goalTitle, goalAmt ->
                        if (profile != null && showRetakeOnboarding) {
                            viewModel.updateProfile(
                                mapOf(
                                    "displayName" to savedProfile.displayName,
                                    "contactPhone" to savedProfile.contactPhone,
                                    "recoveryEmail" to savedProfile.recoveryEmail,
                                    "stateCode" to savedProfile.stateCode,
                                    "languageCode" to savedProfile.languageCode,
                                    "tobaccoTypes" to savedProfile.tobaccoTypes,
                                    "dailyUnits" to savedProfile.dailyUnits,
                                    "dailySpendInr" to savedProfile.dailySpendInr,
                                    "yearsUsed" to savedProfile.yearsUsed,
                                    "triggers" to savedProfile.triggers,
                                    "motivation" to savedProfile.motivation,
                                    "onboardingCompleted" to true
                                ),
                                successMessage = "Recovery intake updated!"
                            )
                            showRetakeOnboarding = false
                        } else {
                            viewModel.completeOnboarding(savedProfile, goalTitle, goalAmt)
                        }
                    }
                )
                return
            }

            if (showProfile) {
                ProfileSettingsScreen(
                    profile = profile,
                    activeLanguage = activeLanguage,
                    themeMode = themeMode,
                    reminderSettings = reminderSettings,
                    onBack = { showProfile = false },
                    onSaveProfileEdits = { viewModel.updateProfile(it) },
                    onSaveReminderSettings = { viewModel.saveReminderSettings(it) },
                    onLanguageSelected = { viewModel.setLanguage(it, alsoSaveProfile = true) },
                    onThemeModeSelected = { viewModel.setThemeMode(it) },
                    onRetakeQuestionnaire = {
                        showProfile = false
                        showRetakeOnboarding = true
                    },
                    onResetStreak = { viewModel.resetStreak(profile) },
                    onSignOut = {
                        showProfile = false
                        signOutUser(credentialManager, scope)
                    },
                    onDeleteAccountData = {
                        viewModel.wipeAllUserData {
                            signOutUser(credentialManager, scope)
                        }
                    }
                )
                return
            }

            val cravings = (cravingsState as? UiState.Success)?.data.orEmpty()
            val goals = (goalsState as? UiState.Success)?.data.orEmpty()
            val checkIns = (checkInsState as? UiState.Success)?.data.orEmpty()
            val triggerPlans = (triggerPlansState as? UiState.Success)?.data.orEmpty()
            val todayCheckIn = checkIns.firstOrNull { it.dateKey == RecoveryRepository.todayDateKey() }
            val streak = viewModel.computeStreak(profile, nowMillis)
            val usesSmokeless = viewModel.usesSmokeless(profile)

            fun tabLabel(tab: MainTab): String = when (tab) {
                MainTab.HOME -> strings.navHome
                MainTab.VIKAS -> strings.navVikas
                MainTab.TRACKER -> strings.navTrack
                MainTab.SWASTHYA -> strings.navSwasthya
                MainTab.HELP -> strings.navHelp
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = strings.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${activeLanguage.nativeName} • ${profile.stateCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showSosSheet = true },
                                    modifier = Modifier.testTag("topbar_sos_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.SelfImprovement,
                                        contentDescription = "SOS Urge Breathing",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(
                                    onClick = { showProfile = true },
                                    modifier = Modifier.testTag("topbar_profile_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.AccountCircle,
                                        contentDescription = "Open Profile and Settings",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                MainTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                        label = { Text(tabLabel(tab), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                MainTab.entries.forEach { tab ->
                                    NavigationRailItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                        label = { Text(tabLabel(tab), maxLines = 1) },
                                        modifier = Modifier.testTag("rail_${tab.route}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (currentTab) {
                                MainTab.HOME -> HomeDashboardScreen(
                                    profile = profile,
                                    streak = streak,
                                    checkIns = checkIns,
                                    resistedCount = cravings.count { it.resisted },
                                    activeLanguage = activeLanguage,
                                    onOpenSos = { showSosSheet = true },
                                    onOpenCravingLog = {
                                        pendingOpenCravingDialog = true
                                        currentTab = MainTab.TRACKER
                                    },
                                    onOpenVikas = { currentTab = MainTab.VIKAS },
                                    onOpenSavings = { currentTab = MainTab.TRACKER },
                                    onOpenSwasthya = { currentTab = MainTab.SWASTHYA },
                                    onQuickCheckIn = { showCheckInDialog = true }
                                )

                                MainTab.VIKAS -> VikasScreen(
                                    profile = profile,
                                    streak = streak,
                                    checkIns = checkIns,
                                    cravings = cravings,
                                    usesSmokeless = usesSmokeless,
                                    activeLanguage = activeLanguage
                                )

                                MainTab.TRACKER -> TrackerScreen(
                                    profile = profile,
                                    streak = streak,
                                    cravings = cravings,
                                    goals = goals,
                                    checkIns = checkIns,
                                    triggerPlans = triggerPlans,
                                    customUnitPrices = customUnitPrices,
                                    activeLanguage = activeLanguage,
                                    openCravingDialogInitially = pendingOpenCravingDialog,
                                    onCravingDialogConsumed = { pendingOpenCravingDialog = false },
                                    onLogCraving = { viewModel.logCraving(it) },
                                    onUpdateCraving = { viewModel.updateCraving(it) },
                                    onDeleteCraving = { viewModel.deleteCraving(it) },
                                    onAddGoal = { t, a, k -> viewModel.addSavingsGoal(t, a, k) },
                                    onUpdateGoal = { id, t, a -> viewModel.updateSavingsGoal(id, t, a) },
                                    onToggleGoalAchieved = { id, ch -> viewModel.toggleGoalAchieved(id, ch) },
                                    onDeleteGoal = { viewModel.deleteGoal(it) },
                                    onAddTriggerPlan = { trig, cop, thenText -> viewModel.addTriggerPlan(trig, cop, thenText) },
                                    onUpdateTriggerPlan = { id, trig, cop, thenText -> viewModel.updateTriggerPlan(id, trig, cop, thenText) },
                                    onDeleteTriggerPlan = { viewModel.deleteTriggerPlan(it) },
                                    onSaveCustomPrices = { viewModel.saveCustomPrices(it) },
                                    onUpdateDailySpend = { newSpend ->
                                        viewModel.updateProfile(
                                            mapOf("dailySpendInr" to newSpend),
                                            successMessage = "Daily spend updated to ₹$newSpend"
                                        )
                                    }
                                )

                                MainTab.SWASTHYA -> SwasthyaScreen(activeLanguage = activeLanguage)

                                MainTab.HELP -> SahayataScreen(
                                    userStateName = profile.stateCode,
                                    userName = profile.displayName,
                                    buddyName = profile.buddyName,
                                    buddyPhone = profile.buddyPhone,
                                    activeLanguage = activeLanguage,
                                    onOpenProfileSettings = { showProfile = true }
                                )
                            }
                        }
                    }
                }
            }

            if (showCheckInDialog) {
                DailyCheckInDialog(
                    existing = todayCheckIn,
                    title = ui.dailyPledgeTitle,
                    triggerLabelProvider = { LocalizationContent.triggerLabel(activeLanguage, it) },
                    onDismiss = { showCheckInDialog = false },
                    onSave = { free, mood, energy, pranayama, peakTrigger, note ->
                        viewModel.saveDailyCheckIn(
                            tobaccoFree = free,
                            mood = mood,
                            energy = energy,
                            pranayamaDone = pranayama,
                            peakTrigger = peakTrigger,
                            note = note
                        )
                        showCheckInDialog = false
                    }
                )
            }

            if (showSosSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSosSheet = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.sosBreathing,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Every craving peaks and passes in 3–5 minutes. Breathe with the lotus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        BreathingLotusTimer(
                            onFinishedRound = {
                                viewModel.saveDailyCheckIn(
                                    tobaccoFree = todayCheckIn?.tobaccoFree ?: true,
                                    mood = todayCheckIn?.mood ?: 4,
                                    energy = todayCheckIn?.energy ?: 4,
                                    pranayamaDone = true,
                                    peakTrigger = todayCheckIn?.peakTrigger.orEmpty(),
                                    note = todayCheckIn?.note.orEmpty()
                                )
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        val firstPlan = triggerPlans.firstOrNull()
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (firstPlan != null) {
                                    "Your Plan — IF ${LocalizationContent.triggerLabel(activeLanguage, TriggerType.fromCode(firstPlan.trigger))}: ${firstPlan.thenPlan}"
                                } else {
                                    "Quick Grounding: Sip warm water • Chew roasted saunf/ajwain • Step outside for 2 mins."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (profile.buddyPhone.isNotBlank()) {
                                Button(
                                    onClick = { dialNumber(context, profile.buddyPhone) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(ui.callSathiLabel, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { shareSosMessage(context, profile.buddyName, profile.displayName) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Message, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(ui.sosTextLabel, maxLines = 1)
                                }
                            } else {
                                Button(
                                    onClick = { dialNumber(context, "1800112356") },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.quickHelpline)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
