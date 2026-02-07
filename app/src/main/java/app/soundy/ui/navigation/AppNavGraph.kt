package app.soundy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import app.soundy.ui.auth.AuthRoute
import app.soundy.ui.screens.HomeScreen
import app.soundy.ui.screens.LibraryScreen
import app.soundy.ui.screens.SearchScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Destinations.Auth) { AuthRoute(onAuthed = { navController.navigate(Destinations.Home.route) {
            popUpTo(Destinations.Auth) { inclusive = true }
            launchSingleTop = true
        } }) }

        composable(Destinations.Home.route) { HomeScreen() }
        composable(Destinations.Search.route) { SearchScreen() }
        composable(Destinations.Library.route) { LibraryScreen() }
    }
}
