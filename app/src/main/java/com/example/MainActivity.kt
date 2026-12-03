package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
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
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.GamesAutoScreen
import com.example.ui.screens.RokBattleScreen
import com.example.ui.screens.ToolsMonitorScreen
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.RoKBoosterTheme
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterViewModel

const val ROUTE_COMMAND = "command"
const val ROUTE_ROK_BATTLE = "rok_battle"
const val ROUTE_TOOLS = "tools"
const val ROUTE_GAMES = "games"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopLevelDestinations = listOf(
    NavDestinationItem(ROUTE_COMMAND, "Command", Icons.Rounded.Speed, Icons.Outlined.Speed),
    NavDestinationItem(ROUTE_ROK_BATTLE, "RoK & Battle", Icons.Rounded.Shield, Icons.Outlined.Shield),
    NavDestinationItem(ROUTE_TOOLS, "Tools", Icons.Rounded.Build, Icons.Outlined.Build),
    NavDestinationItem(ROUTE_GAMES, "Games", Icons.Rounded.Games, Icons.Outlined.Games)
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
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_COMMAND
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

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val accent = if (dest.route == ROUTE_ROK_BATTLE) ImperialGold else TacticalCyan
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val accent = if (dest.route == ROUTE_ROK_BATTLE) ImperialGold else TacticalCyan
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
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.16f),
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
                    startDestination = ROUTE_COMMAND,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_COMMAND) {
                        CommandScreen(
                            uiState = uiState,
                            onBoostClick = { activity -> viewModel.performOneClickBoost(activity) },
                            onToggleGamingMode = { activity, enabled ->
                                viewModel.toggleGamingMode(activity, enabled)
                            },
                            onActivateBattleMode = { activity, preset ->
                                viewModel.activateBattleMode(activity, preset)
                            },
                            onLaunchRok = { activity ->
                                val rok = uiState.trackedGames.firstOrNull { it.isPrimaryRok }
                                if (rok != null) {
                                    viewModel.boostAndLaunchGame(activity, rok)
                                } else {
                                    viewModel.performOneClickBoost(activity)
                                }
                            },
                            onOpenRokConfig = { navigateTo(ROUTE_ROK_BATTLE) },
                            onOpenBatterySettings = {
                                viewModel.launchSystemIntent(viewModel.getBatterySaverIntent())
                            }
                        )
                    }

                    composable(ROUTE_ROK_BATTLE) {
                        RokBattleScreen(
                            uiState = uiState,
                            onSelectPlayMode = viewModel::selectRokPlayMode,
                            onSelectTier = viewModel::updateCurrentRokTier,
                            onSelectTargetHz = viewModel::updateCurrentRokHz,
                            onSelectBattlePreset = viewModel::selectBattlePreset,
                            onActivateBattleMode = viewModel::activateBattleMode,
                            onOpenXiaomiGameTurbo = {
                                viewModel.launchSystemIntent(viewModel.getXiaomiGameTurboIntent())
                            },
                            onOpenDisplaySettings = {
                                viewModel.launchSystemIntent(viewModel.getDisplaySettingsIntent())
                            }
                        )
                    }

                    composable(ROUTE_TOOLS) {
                        ToolsMonitorScreen(
                            uiState = uiState,
                            onApplyRefreshRate = viewModel::applyRefreshRate,
                            onOpenDisplaySettings = {
                                viewModel.launchSystemIntent(viewModel.getDisplaySettingsIntent())
                            },
                            onSelectGraphicsTier = viewModel::updateCurrentRokTier,
                            onCloseBackgroundApp = viewModel::closeBackgroundApp,
                            onOpenAppDetails = { pkg ->
                                viewModel.launchSystemIntent(viewModel.getAppDetailsIntent(pkg))
                            },
                            onOpenUsageAccess = {
                                viewModel.launchSystemIntent(viewModel.getUsageAccessIntent())
                            },
                            onRefreshApps = viewModel::refreshBackgroundApps,
                            onCleanSafeCache = viewModel::cleanSafeCache,
                            onRescanCache = viewModel::scanCache
                        )
                    }

                    composable(ROUTE_GAMES) {
                        GamesAutoScreen(
                            uiState = uiState,
                            onToggleAutoGameMode = viewModel::setAutoGameMode,
                            onToggleDndOnBoost = viewModel::setDndOnBoost,
                            onToggleBrightnessLock = viewModel::setBrightnessLock,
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
                            onAddGame = viewModel::addUserGame,
                            onRemoveGame = viewModel::removeUserGame,
                            onUpdateGameProfile = viewModel::updateGameProfile,
                            onBoostAndLaunch = viewModel::boostAndLaunchGame,
                            onClearHistory = viewModel::clearSessionHistory
                        )
                    }
                }
            }
        }
    }
}
