package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.CyberBackgroundBox
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NetworkScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceTint
import com.example.ui.theme.RoKBoosterTheme
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterViewModel

const val ROUTE_HOME = "home"
const val ROUTE_GAMES = "games"
const val ROUTE_PERFORMANCE = "performance"
const val ROUTE_NETWORK = "network"
const val ROUTE_TOOLS = "tools"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val compactLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color
)

private val TopLevelDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, "Home", "Home", Icons.Rounded.Home, Icons.Outlined.Home, ElectricBlue),
    NavDestinationItem(ROUTE_GAMES, "Games", "Games", Icons.Rounded.Games, Icons.Outlined.Games, VioletPulse),
    NavDestinationItem(ROUTE_PERFORMANCE, "Performance", "Perf", Icons.Rounded.Speed, Icons.Outlined.Speed, CyberCyan),
    NavDestinationItem(ROUTE_NETWORK, "Network", "Net", Icons.Rounded.Wifi, Icons.Outlined.Wifi, CobaltBright),
    NavDestinationItem(ROUTE_TOOLS, "Tools", "Tools", Icons.Rounded.Build, Icons.Outlined.Build, ElectricPurple),
    NavDestinationItem(ROUTE_SETTINGS, "Settings", "Setup", Icons.Rounded.Settings, Icons.Outlined.Settings, CobaltBright)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoKBoosterTheme {
                RoKBoosterApp()
            }
        }
    }
}

@Composable
fun RoKBoosterApp(
    viewModel: BoosterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.startTelemetry()
        viewModel.refreshAllData()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.stopTelemetry()
    }

    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissBanner()
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp
        val isCompactWidth = maxWidth < 430.dp

        CyberBackgroundBox {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = GlassSurfaceElevated,
                                border = BorderStroke(
                                    width = 0.9.dp,
                                    brush = Brush.linearGradient(
                                        listOf(GlassBorderBright.copy(alpha = 0.52f), GlassBorderSoft)
                                    )
                                ),
                                shadowElevation = 16.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 580.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TopLevelDestinations.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(
                                                    if (selected) dest.accentColor.copy(alpha = 0.16f) else Color.Transparent
                                                )
                                                .clickable { navigateTo(dest.route) }
                                                .padding(vertical = 6.dp, horizontal = 2.dp)
                                                .testTag("nav_${dest.route}")
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                tint = if (selected) dest.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Text(
                                                text = if (isCompactWidth) dest.compactLabel else dest.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = if (isCompactWidth) 10.sp else 11.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) dest.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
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
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = GlassSurfaceTint
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = dest.accentColor,
                                        selectedTextColor = dest.accentColor,
                                        indicatorColor = dest.accentColor.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        enterTransition = { fadeIn(animationSpec = tween(200)) },
                        exitTransition = { fadeOut(animationSpec = tween(160)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onBoostClick = { activity -> viewModel.performOneClickBoost(activity) },
                                onToggleGamingMode = { activity, enabled ->
                                    viewModel.toggleGamingMode(activity, enabled)
                                },
                                onSelectPowerProfile = { activity, profile ->
                                    viewModel.selectPowerProfile(activity, profile)
                                },
                                onLaunchGame = { activity, game ->
                                    viewModel.boostAndLaunchGame(activity, game)
                                },
                                onTrimAll = viewModel::trimAllBackgroundApps,
                                onNavigateToPerformance = { navigateTo(ROUTE_PERFORMANCE) },
                                onNavigateToNetwork = { navigateTo(ROUTE_NETWORK) },
                                onNavigateToTools = { navigateTo(ROUTE_TOOLS) },
                                onNavigateToGames = { navigateTo(ROUTE_GAMES) },
                                onOpenBatterySettings = {
                                    viewModel.launchSystemIntent(viewModel.getBatterySaverIntent())
                                }
                            )
                        }

                        composable(ROUTE_GAMES) {
                            GamesScreen(
                                uiState = uiState,
                                onAddGame = viewModel::addUserGame,
                                onRemoveGame = viewModel::removeUserGame,
                                onUpdateGameProfile = viewModel::updateGameProfile,
                                onActivateBattleMode = viewModel::activateBattleMode,
                                onOpenPerformanceTuning = { navigateTo(ROUTE_PERFORMANCE) },
                                onBoostAndLaunch = viewModel::boostAndLaunchGame
                            )
                        }

                        composable(ROUTE_PERFORMANCE) {
                            PerformanceScreen(
                                uiState = uiState,
                                onSelectTier = viewModel::updateCurrentRokTier,
                                onSelectPowerProfile = viewModel::selectPowerProfile,
                                onApplyRefreshRate = viewModel::applyRefreshRate,
                                onApplyResolution = viewModel::applyResolutionMode,
                                onApplyBrightness = viewModel::applyManualBrightness,
                                onSelectThermalThreshold = viewModel::setThermalThreshold,
                                onOpenDisplaySettings = {
                                    viewModel.launchSystemIntent(viewModel.getDisplaySettingsIntent())
                                },
                                onOpenBatterySettings = {
                                    viewModel.launchSystemIntent(viewModel.getBatterySaverIntent())
                                },
                                onCloseBackgroundApp = viewModel::closeBackgroundApp,
                                onTrimAllBackgroundApps = viewModel::trimAllBackgroundApps,
                                onOpenAppDetails = { pkg ->
                                    viewModel.launchSystemIntent(viewModel.getAppDetailsIntent(pkg))
                                },
                                onOpenUsageAccess = {
                                    viewModel.launchSystemIntent(viewModel.getUsageAccessIntent())
                                },
                                onRefreshApps = viewModel::refreshBackgroundApps
                            )
                        }

                        composable(ROUTE_NETWORK) {
                            NetworkScreen(
                                uiState = uiState,
                                onRefreshPing = viewModel::refreshPingOnce,
                                onToggleWifiLowLatency = viewModel::setWifiLowLatencyOnBoost,
                                onRunStabilityTest = viewModel::runNetworkStabilityTest,
                                onRunSpeedTest = viewModel::runNetworkSpeedTest,
                                onOpenDnsSettings = {
                                    viewModel.launchSystemIntent(viewModel.getDnsSettingsIntent())
                                },
                                onOpenWifiSettings = {
                                    viewModel.launchSystemIntent(viewModel.getWifiSettingsIntent())
                                },
                                onOpenDataUsageSettings = {
                                    viewModel.launchSystemIntent(viewModel.getDataUsageIntent())
                                }
                            )
                        }

                        composable(ROUTE_TOOLS) {
                            ToolsScreen(
                                uiState = uiState,
                                onBoostNow = { activity -> viewModel.performOneClickBoost(activity) },
                                onTrimAll = viewModel::trimAllBackgroundApps,
                                onToggleTimer = viewModel::toggleSessionTimer,
                                onResetAndLogTimer = viewModel::resetAndLogSessionTimer,
                                onToggleDndOnBoost = viewModel::setDndOnBoost,
                                onOpenDndAccess = {
                                    viewModel.launchSystemIntent(viewModel.getDndAccessIntent())
                                },
                                onOpenNotificationSettings = {
                                    viewModel.launchSystemIntent(viewModel.getNotificationSettingsIntent())
                                },
                                onLaunchScreenRecorder = viewModel::launchScreenRecorder,
                                onShowBanner = viewModel::showInfoBanner,
                                onFpsBenchmarkComplete = viewModel::recordFpsBenchmark,
                                onTouchBenchmarkRecorded = viewModel::recordTouchBenchmark,
                                onCleanSafeCache = viewModel::cleanSafeCache,
                                onRescanCache = viewModel::scanCache,
                                onOpenAppDetails = { pkg ->
                                    viewModel.launchSystemIntent(viewModel.getAppDetailsIntent(pkg))
                                },
                                onScanSafFolder = viewModel::scanSafFolder,
                                onDeleteSafFile = viewModel::deleteSafFile,
                                onClearHistory = viewModel::clearSessionHistory
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onToggleAutoGameMode = viewModel::setAutoGameMode,
                                onToggleDndOnBoost = viewModel::setDndOnBoost,
                                onToggleBrightnessLock = viewModel::setBrightnessLock,
                                onToggleWifiLowLatency = viewModel::setWifiLowLatencyOnBoost,
                                onToggleKeepScreenAwake = viewModel::setKeepScreenAwakeOnBoost,
                                onToggleLockRotation = viewModel::setLockRotationOnBoost,
                                onToggleRestoreOnExit = viewModel::setRestoreOnExit,
                                onSelectThermalThreshold = viewModel::setThermalThreshold,
                                onGrantUsageAccess = {
                                    viewModel.launchSystemIntent(viewModel.getUsageAccessIntent())
                                },
                                onGrantDndAccess = {
                                    viewModel.launchSystemIntent(viewModel.getDndAccessIntent())
                                },
                                onGrantWriteSettings = {
                                    viewModel.launchSystemIntent(viewModel.getWriteSettingsIntent())
                                },
                                onOpenOemGameSuite = {
                                    viewModel.launchSystemIntent(viewModel.getOemGameSuiteIntent())
                                },
                                onOpenDisplaySettings = {
                                    viewModel.launchSystemIntent(viewModel.getDisplaySettingsIntent())
                                },
                                onClearHistory = viewModel::clearSessionHistory
                            )
                        }
                    }
                }
            }
        }
    }
}
