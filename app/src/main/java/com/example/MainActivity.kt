package com.example

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BackupSettingsSheet
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppTab
import com.example.viewmodel.HardStyleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(GraphiteCard.toArgb())
        )
        setContent {
            HardStyleKBTheme {
                HardStyleAppRoot()
            }
        }
    }
}

@Composable
fun HardStyleAppRoot(
    viewModel: HardStyleViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val timerPresets by viewModel.timerPresets.collectAsStateWithLifecycle()
    val personalRecords by viewModel.personalRecords.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var showBackupSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearStatusMessage()
        }
    }

    // Android Gym Mode: Keep screen awake while timer is running (native equivalent of navigator.wakeLock)
    val context = LocalContext.current
    DisposableEffect(timerState.isRunning) {
        val window = (context as? Activity)?.window
        if (timerState.isRunning) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Predictive back handling: return to primary Training tab from secondary tabs
    BackHandler(enabled = selectedTab != AppTab.TRAINING) {
        viewModel.selectTab(AppTab.TRAINING)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = GraphiteElevated,
                    contentColor = TextPrimary,
                    actionColor = WorkAmber
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = GraphiteCard,
                contentColor = TextPrimary,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple(AppTab.TRAINING, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
                    Triple(AppTab.PLAN_12W, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
                    Triple(AppTab.TIMER, Icons.Filled.Timer, Icons.Outlined.Timer),
                    Triple(AppTab.BUILDER_DB, Icons.Filled.Construction, Icons.Outlined.Construction),
                    Triple(AppTab.TONNAGE, Icons.Filled.BarChart, Icons.Outlined.BarChart)
                )
                tabs.forEach { (tab, filledIcon, outlinedIcon) ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (tab == AppTab.TIMER && timerState.isRunning) {
                                        Badge(containerColor = WorkAmber)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) filledIcon else outlinedIcon,
                                    contentDescription = tab.label
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextOnAccent,
                            selectedTextColor = WorkAmber,
                            indicatorColor = WorkAmber,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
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
            when (selectedTab) {
                AppTab.TRAINING -> TrainingScreen(
                    viewModel = viewModel,
                    session = activeSession,
                    allSessions = sessions,
                    onOpenBackup = { showBackupSheet = true }
                )
                AppTab.PLAN_12W -> Plan12WeeksScreen(
                    viewModel = viewModel,
                    sessions = sessions,
                    activeSessionId = activeSessionId,
                    onOpenBackup = { showBackupSheet = true }
                )
                AppTab.TIMER -> TimerScreen(
                    viewModel = viewModel,
                    timerState = timerState,
                    presets = timerPresets
                )
                AppTab.BUILDER_DB -> BuilderAndLibraryScreen(
                    viewModel = viewModel,
                    exercises = exercises
                )
                AppTab.TONNAGE -> TonnageAnalyticsScreen(
                    viewModel = viewModel,
                    sessions = sessions,
                    personalRecords = personalRecords
                )
            }
        }
    }

    if (showBackupSheet) {
        BackupSettingsSheet(
            viewModel = viewModel,
            onDismiss = { showBackupSheet = false }
        )
    }
}
