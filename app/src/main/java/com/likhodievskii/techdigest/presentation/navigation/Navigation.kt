package com.likhodievskii.techdigest.presentation.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.likhodievskii.techdigest.presentation.screen.digest.DigestScreen
import com.likhodievskii.techdigest.presentation.screen.favorite.FavoriteScreen

private val enterTransition: EnterTransition = fadeIn(tween(350))
private val exitTransition: ExitTransition = fadeOut(tween(350))

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .safeDrawingPadding()
                    .navigationBarsPadding()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(Screen.Digest, currentRoute, Icons.Rounded.Home, navController, Modifier.weight(1f))
                NavItem(Screen.Favorites, currentRoute, Icons.Rounded.Favorite, navController, Modifier.weight(1f))
                NavItem(Screen.Trends, currentRoute, Icons.AutoMirrored.Rounded.TrendingUp, navController, Modifier.weight(1f))
                NavItem(Screen.Settings, currentRoute, Icons.Rounded.Settings, navController, Modifier.weight(1f))
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Digest.route,
            // top берём из innerPadding; bottom НЕ применяем,
            // чтобы контент уходил под плавающую панель
            modifier = Modifier.padding(start = innerPadding.calculateRightPadding(layoutDirection = LayoutDirection.Rtl))
        ) {
            animatedComposable(Screen.Digest.route) { DigestScreen() }
            animatedComposable(Screen.Favorites.route) { FavoriteScreen() }
            animatedComposable(Screen.Trends.route) { Text("Trends") }
            animatedComposable(Screen.Settings.route) { Text("Settings") }
        }
    }
}



private fun NavGraphBuilder.animatedComposable(
    route: String,
    content: @Composable () -> Unit
) {
    composable(
        route,
        enterTransition = { enterTransition },
        exitTransition = { exitTransition },
        popEnterTransition = { enterTransition },
        popExitTransition = { exitTransition }
    ) { content() }
}

sealed class Screen(val route: String, val label: String) {
    data object Digest : Screen("digest", "Digest")
    data object Favorites : Screen("favorites", "Favorites")
    data object Trends : Screen("trends", "Trends")
    data object Settings : Screen("settings", "Settings")
}

@Composable
private fun NavItem(
    screen: Screen,
    currentRoute: String?,
    icon: ImageVector,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val isSelected = currentRoute == screen.route

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(CircleShape)
            .clickable { navController.navigateTo(screen.route) }
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = screen.label,
            modifier = Modifier.size(24.dp),
            tint = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = screen.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun NavController.navigateTo(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}