package com.streamvault.app.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.streamvault.app.ui.screens.beout.BeoutMyListScreen
import com.streamvault.app.ui.screens.beout.BeoutPersonScreen
import com.streamvault.app.ui.screens.beout.BeoutPlatformScreen
import com.streamvault.app.ui.screens.beout.BeoutRoutes
import com.streamvault.app.ui.screens.beout.BeoutSportsScreen
import com.streamvault.app.ui.screens.beout.BeoutTmdbDetailScreen
import com.streamvault.core.navigation.AppDestination
import com.streamvault.core.navigation.NavigationActions

/**
 * beOUT pages that upstream has no destination for: My list, Sports (match list from the beOUT site),
 * TMDB title and person pages, platform pages. beOUT routes open with the nav controller,
 * every other route goes through the app's top-level destination handling.
 */
internal fun NavGraphBuilder.registerBeoutRoutes(
    navController: NavHostController,
    actions: NavigationActions,
    catalogDetailActions: CatalogDetailNavigationActions,
    onTopLevelDestinationRequested: (AppDestination) -> Unit,
) {
    val navigate: (String) -> Unit = { route ->
        if (route.startsWith("beout_")) {
            navController.navigate(route) { launchSingleTop = true }
        } else {
            AppRouteCodec.decode(route)?.let(onTopLevelDestinationRequested)
        }
    }

    composable(BeoutRoutes.MY_LIST) {
        BeoutMyListScreen(
            currentRoute = BeoutRoutes.MY_LIST,
            onNavigate = navigate,
            onMovieClick = { movie -> catalogDetailActions.openMovieDetail(movie) },
            onSeriesClick = { series -> catalogDetailActions.openSeriesDetail(series) }
        )
    }

    composable(BeoutRoutes.REMOTE) {
        com.streamvault.app.ui.screens.beout.BeoutRemoteScreen(
            currentRoute = BeoutRoutes.REMOTE,
            onNavigate = navigate
        )
    }

    composable(BeoutRoutes.SPORTS) {
        BeoutSportsScreen(
            currentRoute = BeoutRoutes.SPORTS,
            onNavigate = navigate,
            onPlayChannel = { channel ->
                actions.openPlayer(channel.toLivePlayerRequest(returnDestination = AppDestination.Home))
            }
        )
    }

    composable(
        route = BeoutRoutes.TMDB,
        arguments = listOf(
            navArgument("type") { type = NavType.StringType },
            navArgument("id") { type = NavType.IntType }
        )
    ) { entry ->
        BeoutTmdbDetailScreen(
            type = entry.arguments?.getString("type") ?: "movie",
            id = entry.arguments?.getInt("id") ?: 0,
            currentRoute = Routes.HOME,
            onNavigate = navigate,
            onMovieClick = { movie -> catalogDetailActions.openMovieDetail(movie) },
            onSeriesClick = { series -> catalogDetailActions.openSeriesDetail(series) }
        )
    }

    composable(
        route = BeoutRoutes.PERSON,
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        BeoutPersonScreen(
            id = entry.arguments?.getInt("id") ?: 0,
            currentRoute = Routes.HOME,
            onNavigate = navigate
        )
    }

    composable(
        route = BeoutRoutes.PLATFORM,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) { entry ->
        BeoutPlatformScreen(
            platformId = entry.arguments?.getString("id").orEmpty(),
            currentRoute = Routes.HOME,
            onNavigate = navigate,
            onMovieClick = { movie -> catalogDetailActions.openMovieDetail(movie) },
            onSeriesClick = { series -> catalogDetailActions.openSeriesDetail(series) }
        )
    }
}
