package com.qazan.app.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.qazan.app.R
import com.qazan.app.presentation.auth.AuthScreen
import com.qazan.app.presentation.common.rememberMessages
import com.qazan.app.presentation.discover.DiscoverScreen
import com.qazan.app.presentation.editrecipe.EditRecipeScreen
import com.qazan.app.presentation.mealdetails.MealDetailsScreen
import com.qazan.app.presentation.recipedetails.RecipeDetailsScreen
import com.qazan.app.presentation.recipes.RecipesScreen
import com.qazan.app.presentation.settings.SettingsScreen

private enum class Tab(val route: Any, val icon: ImageVector, @StringRes val labelRes: Int) {
    RECIPES(RecipesRoute, Icons.AutoMirrored.Filled.MenuBook, R.string.nav_recipes),
    DISCOVER(DiscoverRoute, Icons.Filled.Explore, R.string.nav_discover),
    SETTINGS(SettingsRoute, Icons.Filled.Settings, R.string.nav_settings),
}

@Composable
fun QazanNavHost(isSignedIn: Boolean) {
    val navController = rememberNavController()
    val messages = rememberMessages()
    val startsSignedIn = rememberSaveable { isSignedIn }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.find { backStackEntry?.destination.isRoute(it.route) }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = currentTab != null,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                QazanBottomBar(currentTab = currentTab, onTabClick = navController::openTab)
            }
        },
        // Every screen has its own top bar and takes care of the system bars itself.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (startsSignedIn) RecipesRoute else AuthRoute,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
            enterTransition = { fadeIn() + slideInHorizontally { it / SLIDE_FRACTION } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / SLIDE_FRACTION } },
        ) {
            composable<AuthRoute> { AuthScreen(messages = messages) }
            composable<RecipesRoute> {
                RecipesScreen(
                    messages = messages,
                    onRecipeClick = { navController.navigate(RecipeDetailsRoute(it)) },
                    onAddClick = { navController.navigate(EditRecipeRoute()) },
                )
            }
            composable<RecipeDetailsRoute> {
                RecipeDetailsScreen(
                    messages = messages,
                    onBack = navController::navigateUp,
                    onEditClick = { navController.navigate(EditRecipeRoute(it)) },
                )
            }
            composable<EditRecipeRoute> {
                EditRecipeScreen(messages = messages, onBack = navController::navigateUp)
            }
            composable<DiscoverRoute> {
                DiscoverScreen(
                    messages = messages,
                    onMealClick = { navController.navigate(MealDetailsRoute(it)) },
                )
            }
            composable<MealDetailsRoute> {
                MealDetailsScreen(messages = messages, onBack = navController::navigateUp)
            }
            composable<SettingsRoute> { SettingsScreen(messages = messages) }
        }
    }

    LaunchedEffect(isSignedIn) {
        val isOnAuth = navController.currentDestination.isRoute(AuthRoute)
        when {
            isSignedIn && isOnAuth -> navController.replaceAllWith(RecipesRoute)
            !isSignedIn && !isOnAuth -> navController.replaceAllWith(AuthRoute)
        }
    }
}

@Composable
private fun QazanBottomBar(currentTab: Tab?, onTabClick: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(label) },
            )
        }
    }
}

private fun NavDestination?.isRoute(route: Any): Boolean = this?.hasRoute(route::class) == true

/** Keeps the state of each tab and leaves only Recipes under it, so Back returns there. */
private fun NavHostController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(RecipesRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Clears the back stack, so Back cannot return to the previous account. */
private fun NavHostController.replaceAllWith(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private const val SLIDE_FRACTION = 8
