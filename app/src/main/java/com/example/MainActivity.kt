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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Settings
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
import com.example.ui.screens.BoosterScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BurnishedBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceTint
import com.example.ui.theme.PlatinumIvory
import com.example.ui.theme.RoKBoosterTheme
import com.example.viewmodel.BoosterViewModel

const val ROUTE_HOME = "home"
const val ROUTE_GAMES = "games"
const val ROUTE_BOOSTER = "booster"
const val ROUTE_MONITOR = "monitor"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color
)

private val TopLevelDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, ChampagneGold),
    NavDestinationItem(ROUTE_GAMES, "Games", Icons.Rounded.Games, Icons.Outlined.Games, PlatinumIvory),
    NavDestinationItem(ROUTE_BOOSTER, "Booster", Icons.Rounded.Bolt, Icons.Outlined.Bolt, ChampagneGold),
    NavDestinationItem(ROUTE_MONITOR, "Monitor", Icons.Rounded.MonitorHeart, Icons.Outlined.MonitorHeart, PlatinumIvory),
    NavDestinationItem(ROUTE_SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, BurnishedBronze)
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
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = GlassSurfaceElevated,
                                border = BorderStroke(
                                    width = 0.9.dp,
                                    brush = Brush.linearGradient(
                                        listOf(GlassBorderBright.copy(alpha = 0.55f), GlassBorderSoft)
                                    )
                                ),
                                shadowElevation = 16.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 540.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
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
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(
                                                    if (selected) dest.accentColor.copy(alpha = 0.13f) else Color.Transparent
                                                )
                                                .clickable { navigateTo(dest.route) }
                                                .padding(vertical = 7.dp, horizontal = 4.dp)
                                                .testTag("nav_${dest.route}")
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                tint = if (selected) dest.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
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
                                        indicatorColor = dest.accentColor.copy(alpha = 0.15f),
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
                        enterTransition = { fadeIn(animationSpec = tween(220)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onBoostClick = { activity -> viewModel.performOneClickBoost(activity) },
                                onToggleGamingMode = { activity, enabled ->
                                    viewModel.toggleGamingMode(activity, enabled)
                                },
                                onLaunchRok = { activity ->
                                    val rok = uiState.trackedGames.firstOrNull { it.isPrimaryRok }
                                    if (rok != null) {
                                        viewModel.boostAndLaunchGame(activity, rok)
                                    } else {
                                        viewModel.performOneClickBoost(activity)
                                    }
                                },
                                onNavigateToBooster = { navigateTo(ROUTE_BOOSTER) },
                                onNavigateToMonitor = { navigateTo(ROUTE_MONITOR) },
                                onNavigateToGames = { navigateTo(ROUTE_GAMES) },
                                onQuickCleanCache = viewModel::cleanSafeCache,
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
                                onOpenRokTuning = { navigateTo(ROUTE_BOOSTER) },
                                onBoostAndLaunch = viewModel::boostAndLaunchGame
                            )
                        }

                        composable(ROUTE_BOOSTER) {
                            BoosterScreen(
                                uiState = uiState,
                                onSelectPlayMode = viewModel::selectRokPlayMode,
                                onSelectTier = viewModel::updateCurrentRokTier,
                                onApplyRefreshRate = viewModel::applyRefreshRate,
                                onOpenDisplaySettings = {
                                    viewModel.launchSystemIntent(viewModel.getDisplaySettingsIntent())
                                },
                                onSelectBattlePreset = viewModel::selectBattlePreset,
                                onActivateBattleMode = viewModel::activateBattleMode,
                                onCloseBackgroundApp = viewModel::closeBackgroundApp,
                                onOpenAppDetails = { pkg ->
                                    viewModel.launchSystemIntent(viewModel.getAppDetailsIntent(pkg))
                                },
                                onOpenUsageAccess = {
                                    viewModel.launchSystemIntent(viewModel.getUsageAccessIntent())
                                },
                                onRefreshApps = viewModel::refreshBackgroundApps,
                                onTrimAllBackgroundApps = viewModel::trimAllBackgroundApps,
                                onCleanSafeCache = viewModel::cleanSafeCache,
                                onRescanCache = viewModel::scanCache
                            )
                        }

                        composable(ROUTE_MONITOR) {
                            MonitorScreen(uiState = uiState)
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
                                onGrantUsageAccess = {
                                    viewModel.launchSystemIntent(viewModel.getUsageAccessIntent())
                                },
                                onGrantDndAccess = {
                                    viewModel.launchSystemIntent(viewModel.getDndAccessIntent())
                                },
                                onGrantWriteSettings = {
                                    viewModel.launchSystemIntent(viewModel.getWriteSettingsIntent())
                                },
                                onOpenXiaomiGameTurbo = {
                                    viewModel.launchSystemIntent(viewModel.getXiaomiGameTurboIntent())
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
