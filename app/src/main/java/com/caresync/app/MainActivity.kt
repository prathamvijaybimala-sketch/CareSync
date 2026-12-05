package com.caresync.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caresync.app.ui.AppTab
import com.caresync.app.ui.CareSyncViewModel
import com.caresync.app.ui.components.CelebrationToastBanner
import com.caresync.app.ui.screens.CalendarScreen
import com.caresync.app.ui.screens.CareVaultScreen
import com.caresync.app.ui.screens.OnboardingScreen
import com.caresync.app.ui.screens.PlaybookScreen
import com.caresync.app.ui.screens.TodayScreen
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSyncTheme
import com.caresync.app.ui.theme.accentColor
import com.caresync.app.ui.theme.softTintColor
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* Optional permission */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            CareSyncTheme {
                CareSyncApp()
            }
        }
    }
}

@Composable
fun CareSyncApp(
    viewModel: CareSyncViewModel = viewModel()
) {
    val profile by viewModel.profile.collectAsState()
    val todaySnapshot by viewModel.todaySnapshot.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val displayedMonth by viewModel.displayedMonth.collectAsState()
    val selectedCalendarDate by viewModel.selectedCalendarDate.collectAsState()
    val selectedPlaybookPhase by viewModel.selectedPlaybookPhase.collectAsState()
    val celebration by viewModel.celebration.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (!profile.onboardingCompleted) {
            OnboardingScreen(
                onComplete = { name, lastStart, cycleLen, periodLen, comfortItems ->
                    viewModel.completeOnboarding(
                        partnerName = name,
                        lastPeriodStart = lastStart,
                        cycleLength = cycleLen,
                        periodDuration = periodLen,
                        selectedComfortItems = comfortItems
                    )
                }
            )
        } else {
            val activeAccent = todaySnapshot.phase.accentColor()
            Scaffold(
                containerColor = CareColors.Canvas,
                bottomBar = {
                    NavigationBar(
                        containerColor = CareColors.Surface,
                        tonalElevation = 8.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            val icon = when (tab) {
                                AppTab.TODAY -> Icons.Rounded.Home
                                AppTab.CALENDAR -> Icons.Rounded.CalendarMonth
                                AppTab.PLAYBOOK -> Icons.Rounded.AutoStories
                                AppTab.VAULT -> Icons.Rounded.Favorite
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activeAccent,
                                    selectedTextColor = activeAccent,
                                    indicatorColor = todaySnapshot.phase.softTintColor(),
                                    unselectedIconColor = CareColors.InkSecondary,
                                    unselectedTextColor = CareColors.InkSecondary
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = selectedTab,
                    label = "caresync_tab_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { tab ->
                    when (tab) {
                        AppTab.TODAY -> TodayScreen(
                            profile = profile,
                            snapshot = todaySnapshot,
                            onLogPeriodToday = { viewModel.logPeriodStartedOn(LocalDate.now()) },
                            onTogglePlayCompleted = viewModel::togglePlayCompleted,
                            onRatePlay = viewModel::ratePlay,
                            onToggleDiscreet = viewModel::toggleDiscreetMode,
                            onAddCheckIn = viewModel::addCheckIn,
                            onOpenPlaybook = { viewModel.selectTab(AppTab.PLAYBOOK) },
                            onOpenVault = { viewModel.selectTab(AppTab.VAULT) },
                            onCopiedScript = viewModel::notifyCopied
                        )

                        AppTab.CALENDAR -> CalendarScreen(
                            profile = profile,
                            displayedMonth = displayedMonth,
                            selectedDate = selectedCalendarDate,
                            onSelectDate = viewModel::selectCalendarDate,
                            onChangeMonth = viewModel::changeMonth,
                            onJumpToToday = viewModel::jumpToTodayOnCalendar,
                            onLogPeriodStartOnDate = viewModel::logPeriodStartedOn
                        )

                        AppTab.PLAYBOOK -> PlaybookScreen(
                            profile = profile,
                            currentPhase = todaySnapshot.phase,
                            selectedPhase = selectedPlaybookPhase,
                            onSelectPhase = viewModel::selectPlaybookPhase,
                            onTogglePlayCompleted = viewModel::togglePlayCompleted,
                            onRatePlay = viewModel::ratePlay,
                            onCopiedScript = viewModel::notifyCopied
                        )

                        AppTab.VAULT -> CareVaultScreen(
                            profile = profile,
                            onAddComfortItem = viewModel::addComfortItem,
                            onRemoveComfortItem = viewModel::removeComfortItem,
                            onAddImportantDate = viewModel::addImportantDate,
                            onRemoveImportantDate = viewModel::removeImportantDate,
                            onUpdateSettings = viewModel::updateSettings,
                            onExportJson = viewModel::exportBackupJson,
                            onImportJson = viewModel::importBackupJson,
                            onCopiedBackup = viewModel::notifyCopied
                        )
                    }
                }
            }
        }

        // Peak-End celebratory feedback toast floating near top
        CelebrationToastBanner(
            message = celebration,
            onDismiss = viewModel::dismissCelebration,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }
}
