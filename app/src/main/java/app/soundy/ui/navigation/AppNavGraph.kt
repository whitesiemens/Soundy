package app.soundy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import app.soundy.ui.screens.HomeScreen
import app.soundy.ui.screens.LibraryScreen
import app.soundy.ui.screens.SearchScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.Home.route,
        modifier = modifier
    ) {
        composable(Destinations.Home.route) { HomeScreen() }
        composable(Destinations.Search.route) { SearchScreen() }
        composable(Destinations.Library.route) { LibraryScreen() }
    }
}
