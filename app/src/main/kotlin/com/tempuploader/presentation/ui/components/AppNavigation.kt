package com.tempuploader.presentation.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tempuploader.presentation.ui.history.HistoryScreen
import com.tempuploader.presentation.ui.home.HomeScreen
import com.tempuploader.presentation.ui.providers.ProvidersScreen
import com.tempuploader.presentation.ui.settings.AppearanceScreen
import com.tempuploader.presentation.ui.settings.SettingsScreen
import kotlinx.coroutines.delay

sealed class Screen(
    val route: String,
    val label: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        label = "Upload",
        title = "Temp-Uploader",
        selectedIcon = Icons.Filled.CloudUpload,
        unselectedIcon = Icons.Outlined.CloudUpload
    )

    data object History : Screen(
        route = "history",
        label = "History",
        title = "Upload History",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    )

    data object Settings : Screen(
        route = "settings",
        label = "Settings",
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

val navItems = listOf(Screen.Home, Screen.History, Screen.Settings)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var activeTabRoute by remember { mutableStateOf(Screen.Home.route) }
    var broadcastMessage by remember { mutableStateOf<String?>(null) }
    var displayedMessage by remember { mutableStateOf("") }

    LaunchedEffect(broadcastMessage) {
        if (broadcastMessage != null) {
            displayedMessage = broadcastMessage!!
            delay(1000)
            broadcastMessage = null
        }
    }

    LaunchedEffect(currentDestination) {
        val currentRoute = currentDestination?.route
        when {
            currentRoute == "settings/appearance" -> {
                activeTabRoute = Screen.Settings.route
            }
            currentRoute == "settings/providers" -> {
                activeTabRoute = Screen.Settings.route
            }
            else -> {
                navItems.find { item ->
                    currentDestination?.hierarchy?.any { it.route == item.route } == true
                }?.let {
                    activeTabRoute = it.route
                }
            }
        }
    }

    val currentTitle = when {
        currentDestination?.route == "settings/appearance" -> "Appearance"
        currentDestination?.route == "settings/providers" -> "Providers"
        else -> navItems.find { it.route == activeTabRoute }?.title ?: "Temp-Uploader"
    }

    val onShowBroadcast: (String) -> Unit = { message -> broadcastMessage = message }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    val initialRoute = initialState.destination.route
                    val targetRoute = targetState.destination.route

                    val animationSpec = spring<IntOffset>(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )

                    val initialIndex = navItems.indexOfFirst { it.route == initialRoute }
                    val targetIndex = navItems.indexOfFirst { it.route == targetRoute }

                    if (targetIndex > initialIndex && initialIndex != -1) {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = animationSpec
                        ) + fadeIn()
                    } else {
                        slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = animationSpec
                        ) + fadeIn()
                    }
                },
                exitTransition = {
                    val initialRoute = initialState.destination.route
                    val targetRoute = targetState.destination.route

                    val animationSpec = spring<IntOffset>(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessLow
                    )

                    val initialIndex = navItems.indexOfFirst { it.route == initialRoute }
                    val targetIndex = navItems.indexOfFirst { it.route == targetRoute }

                    if (targetIndex > initialIndex) {
                        slideOutHorizontally(
                            targetOffsetX = { -it / 3 },
                            animationSpec = animationSpec
                        ) + fadeOut()
                    } else {
                        slideOutHorizontally(
                            targetOffsetX = { it / 3 },
                            animationSpec = animationSpec
                        ) + fadeOut()
                    }
                },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn()
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeOut()
                }
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(onShowBroadcast = onShowBroadcast)
                }
                composable(Screen.History.route) {
                    HistoryScreen(
                        onShowBroadcast = onShowBroadcast
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onNavigateToAppearance = {
                            navController.navigate("settings/appearance")
                        },
                        onNavigateToProviders = {
                            navController.navigate("settings/providers")
                        }
                    )
                }
                composable("settings/appearance") {
                    AppearanceScreen()
                }
                composable("settings/providers") {
                    ProvidersScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            Color.Transparent
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = currentTitle,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.92f))
                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.92f))
                },
                label = "HeaderTitleAnimation"
            ) { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }

        // Back button for sub-pages (above gradient)
        val isSubPage = currentDestination?.route == "settings/appearance" || currentDestination?.route == "settings/providers"
        
        AnimatedVisibility(
            visible = isSubPage,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 16.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) + 
                    scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)) +
                    slideInHorizontally(initialOffsetX = { -it / 2 }, animationSpec = spring(stiffness = Spring.StiffnessLow)),
            exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)) + 
                   scaleOut(targetScale = 0.92f) +
                   slideOutHorizontally(targetOffsetX = { -it / 2 }, animationSpec = spring(stiffness = Spring.StiffnessLow))
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .clickable(onClick = { navController.popBackStack() })
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = true,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + expandVertically(expandFrom = Alignment.Top),
            exit = slideOutVertically(targetOffsetY = { it }) + shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    modifier = Modifier
                        .animateContentSize()
                        .height(68.dp),
                    shape = RoundedCornerShape(100),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                        toolbarContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    navItems.forEach { screen ->
                        val selected = activeTabRoute == screen.route
                        ShortNavigationBarItem(
                            selected = selected,
                            onClick = {
                                val isOnSubPage = currentDestination?.route == "settings/appearance" ||
                                        currentDestination?.route == "settings/providers"
                                if (isOnSubPage) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                } else if (currentDestination?.route != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                val extraHeight by animateDpAsState(
                                    targetValue = if (selected) 16.dp else 0.dp,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "indicatorHeight"
                                )
                                Box(
                                    modifier = Modifier.height(26.dp + extraHeight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                        contentDescription = screen.label,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            },
                            label = {
                                AnimatedVisibility(
                                    visible = selected,
                                    enter = fadeIn() + slideInHorizontally(
                                        initialOffsetX = { -15 },
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    ) + expandHorizontally(expandFrom = Alignment.Start),
                                    exit = fadeOut() + slideOutHorizontally(
                                        targetOffsetX = { -15 }) + shrinkHorizontally(
                                        shrinkTowards = Alignment.Start
                                    )
                                ) {
                                    Text(
                                        text = screen.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(start = 2.dp, end = 4.dp)
                                    )
                                }
                            },
                            iconPosition = NavigationItemIconPosition.Start,
                            colors = ShortNavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColorStartIconPosition = MaterialTheme.colorScheme.onPrimary,
                                selectedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                unselectedTextColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = broadcastMessage != null,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 38.dp)
        ) {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .height(64.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(100)
                    )
                    .padding(horizontal = if (displayedMessage == "Copied All") 90.dp else 102.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text(
                        text = displayedMessage,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
