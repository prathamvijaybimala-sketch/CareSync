package com.caresync.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caresync.app.ui.CareSyncViewModel
import com.caresync.app.ui.screens.CalendarScreen
import com.caresync.app.ui.screens.OnboardingScreen
import com.caresync.app.ui.screens.PlaybookScreen
import com.caresync.app.ui.screens.ProfileScreen
import com.caresync.app.ui.screens.TodayScreen
import com.caresync.app.ui.theme.CareSyncTheme
import com.caresync.app.ui.theme.CareSyncType
import com.caresync.app.ui.theme.LocalPhasePalette
import kotlinx.coroutines.launch

private enum class CareTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Rounded.Home),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth),
    PLAYBOOK("Playbook", Icons.Rounded.MenuBook),
    PROFILE("Her Kit", Icons.Rounded.Favorite)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareSyncApp()
        }
    }
}

@Composable
fun CareSyncApp(vm: CareSyncViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(CareTab.TODAY) }

    val showToast: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    CareSyncTheme(activePhase = state.todaySnapshot.phase) {
        if (!state.profile.onboardingCompleted) {
            OnboardingScreen(
                onFinish = { name, lastStart, cycleLen, periodLen, comfortItems ->
                    vm.completeOnboarding(name, lastStart, cycleLen, periodLen, comfortItems)
                }
            )
        } else {
            val palette = LocalPhasePalette.current
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        CareTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = CareSyncType.CaptionBold
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.accent,
                                    selectedTextColor = palette.accent,
                                    indicatorColor = palette.softTint,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f),
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(targetState = currentTab, label = "tabTransition") { tab ->
                        when (tab) {
                            CareTab.TODAY -> TodayScreen(
                                state = state,
                                onTogglePlayDone = vm::togglePlayCompleted,
                                onRatePlay = vm::ratePlay,
                                onLogPeriodToday = { vm.logPeriodStart(state.today) },
                                onAddCheckIn = vm::addCheckIn,
                                onDismissCelebration = vm::dismissCelebration,
                                onOpenPlaybook = { currentTab = CareTab.PLAYBOOK },
                                onCopied = showToast
                            )
                            CareTab.CALENDAR -> CalendarScreen(
                                state = state,
                                onLogPeriodOnDate = { date ->
                                    vm.logPeriodStart(date)
                                    showToast("Logged period start for $date")
                                }
                            )
                            CareTab.PLAYBOOK -> PlaybookScreen(
                                state = state,
                                onToast = showToast
                            )
                            CareTab.PROFILE -> ProfileScreen(
                                state = state,
                                onUpdatePartnerName = vm::updatePartnerName,
                                onUpdateCycleSettings = vm::updateCycleSettings,
                                onAddComfortItem = vm::addComfortItem,
                                onRemoveComfortItem = vm::removeComfortItem,
                                onAddImportantDate = vm::addImportantDate,
                                onRemoveImportantDate = vm::removeImportantDate,
                                onToggleDiscreet = vm::setDiscreetMode,
                                onToggleFertile = vm::setShowFertileWindow,
                                onToggleReminders = vm::setRemindersEnabled,
                                onExportJson = vm::exportBackupJson,
                                onImportJson = vm::importBackupJson,
                                onToast = showToast
                            )
                        }
                    }
                }
            }
        }
    }
}
