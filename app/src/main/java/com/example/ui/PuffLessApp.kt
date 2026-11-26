package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.TripOrigin
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.TripOrigin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.CravingSosModal
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinishDay1Dialog
import com.example.ui.screens.GoalSettingsSheet
import com.example.ui.screens.HouseScreen
import com.example.ui.screens.LogCigaretteSheet
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PatternsCoachScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.state.AppUiState
import com.example.ui.state.PuffLessViewModel
import com.example.ui.theme.LocalPuffLessColors
import com.example.util.DateUtils

private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_HOUSE = "house"
private const val ROUTE_PATTERNS = "patterns"
private const val ROUTE_REWARDS = "rewards"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTab(ROUTE_DASHBOARD, R.string.nav_dashboard, Icons.Rounded.TripOrigin, Icons.Outlined.TripOrigin, "nav_tab_dashboard"),
    NavTab(ROUTE_HOUSE, R.string.nav_house, Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_house"),
    NavTab(ROUTE_PATTERNS, R.string.nav_patterns, Icons.Rounded.Insights, Icons.Outlined.Insights, "nav_tab_patterns"),
    NavTab(ROUTE_REWARDS, R.string.nav_rewards, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tab_rewards")
)

@Composable
fun PuffLessApp(
    viewModel: PuffLessViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val promptState by viewModel.promptState.collectAsStateWithLifecycle()
    val insightState by viewModel.insightState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    when (val state = uiState) {
        AppUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        AppUiState.Onboarding -> {
            OnboardingScreen(
                onCompleteOnboarding = viewModel::completeOnboarding
            )
        }
        is AppUiState.Ready -> {
            val snapshot = state.snapshot
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            var showLogSheet by remember { mutableStateOf(false) }
            var showCravingSos by remember { mutableStateOf(false) }
            var showFinishDay1 by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }

            if (showLogSheet) {
                val limit = snapshot.dailyTarget ?: snapshot.profile.day1BaselineCount
                val wouldTriggerRelapse = !snapshot.isDay1Active &&
                    snapshot.profile.day1BaselineCount > 0 &&
                    (snapshot.todayCount + 1) > limit
                LogCigaretteSheet(
                    costPerCigFormatted = DateUtils.formatCurrency(
                        snapshot.profile.currencySymbol,
                        snapshot.profile.costPerCigarette
                    ),
                    isDay1 = snapshot.isDay1Active,
                    wouldTriggerRelapse = wouldTriggerRelapse,
                    onDismiss = { showLogSheet = false },
                    onConfirmLog = { trigger, note ->
                        viewModel.logCigarette(trigger, note)
                    }
                )
            }

            if (showFinishDay1) {
                FinishDay1Dialog(
                    currentLoggedCount = snapshot.todayCount,
                    costPerCig = snapshot.profile.costPerCigarette,
                    currencySymbol = snapshot.profile.currencySymbol,
                    onDismiss = { showFinishDay1 = false },
                    onConfirmBaseline = { baselineCount ->
                        viewModel.finishDay1Baseline(baselineCount)
                    }
                )
            }

            if (showCravingSos) {
                CravingSosModal(
                    snapshot = snapshot,
                    promptState = promptState,
                    onRequestPrompt = { trigger ->
                        viewModel.requestCravingPrompt(trigger, snapshot)
                    },
                    onVictory = { trigger, promptUsed ->
                        viewModel.recordCravingVictory(trigger, promptUsed)
                    },
                    onDismiss = { showCravingSos = false }
                )
            }

            if (showSettings) {
                GoalSettingsSheet(
                    snapshot = snapshot,
                    onSave = viewModel::updateSettings,
                    onResetAll = viewModel::resetAllData,
                    onDismiss = { showSettings = false }
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            PuffLessBottomDock(
                                tabs = NAV_TABS,
                                isSelected = { route ->
                                    currentDestination?.hierarchy?.any { it.route == route } == true
                                },
                                onSelectTab = { route ->
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NAV_TABS.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_DASHBOARD,
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxSize()
                            ) {
                                composable(ROUTE_DASHBOARD) {
                                    DashboardScreen(
                                        snapshot = snapshot,
                                        onOpenLogSheet = { showLogSheet = true },
                                        onOpenCravingSos = { showCravingSos = true },
                                        onOpenFinishDay1 = { showFinishDay1 = true },
                                        onOpenSettings = { showSettings = true },
                                        onNavigateToRewards = {
                                            navController.navigate(ROUTE_REWARDS) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onDeleteLog = viewModel::deleteCigaretteLog
                                    )
                                }
                                composable(ROUTE_HOUSE) {
                                    HouseScreen(
                                        snapshot = snapshot,
                                        onRepairRoom = { roomType ->
                                            viewModel.repairRoom(roomType, snapshot.availableCredits)
                                        },
                                        onBuyOrRecolorFurniture = { id, name, color ->
                                            viewModel.buyOrRecolorFurniture(id, name, color, snapshot.availableCredits)
                                        },
                                        onFixIssueWithCredits = { issueId ->
                                            viewModel.fixIssueWithCredits(issueId, snapshot.availableCredits)
                                        },
                                        onFixIssueWithAd = { issueId ->
                                            viewModel.fixIssueWithAd(issueId)
                                        },
                                        onOpenBreatheWithCompanion = { showCravingSos = true }
                                    )
                                }
                                composable(ROUTE_PATTERNS) {
                                    PatternsCoachScreen(
                                        snapshot = snapshot,
                                        promptState = promptState,
                                        insightState = insightState,
                                        onRequestPrompt = { trigger ->
                                            viewModel.requestCravingPrompt(trigger, snapshot)
                                        },
                                        onRequestInsight = {
                                            viewModel.requestBehavioralInsight(snapshot)
                                        }
                                    )
                                }
                                composable(ROUTE_REWARDS) {
                                    RewardsScreen(snapshot = snapshot)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PuffLessBottomDock(
    tabs: List<NavTab>,
    isSelected: (String) -> Boolean,
    onSelectTab: (String) -> Unit
) {
    val ext = LocalPuffLessColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = ext.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = isSelected(tab.route)
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = false),
                                onClick = { onSelectTab(tab.route) }
                            )
                            .padding(vertical = 6.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(tab.labelRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        } else {
                            Box(modifier = Modifier.size(4.dp))
                        }
                    }
                }
            }
        }
    }
}
