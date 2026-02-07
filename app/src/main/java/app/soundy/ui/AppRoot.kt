package app.soundy.ui

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.soundy.data.AppContainer
import app.soundy.ui.auth.AuthViewModel
import app.soundy.ui.auth.handleOAuthRedirect
import app.soundy.ui.navigation.AppNavGraph
import app.soundy.ui.navigation.Destinations

@Composable
fun AppRoot(
    initialOAuthUri: Uri? = null
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val sessionStore = remember { AppContainer.sessionStore(context) }
    val isLoggedIn by sessionStore.isLoggedInFlow.collectAsStateWithLifecycle(initialValue = false)

    // We need AuthViewModel only to pass the redirect to it.
    val authVm: AuthViewModel = viewModel(factory = AuthViewModel.factory(context))

    // Consume initial redirect if app was opened via deep link.
    LaunchedEffect(initialOAuthUri) {
        authVm.handleOAuthRedirect(initialOAuthUri)
    }

    val startDestination = if (isLoggedIn) Destinations.Home.route else Destinations.Auth

    val showBottomBar = currentDestination?.route in setOf(
        Destinations.Home.route,
        Destinations.Search.route,
        Destinations.Library.route
    )

    val items = listOf(
        Destinations.Home,
        Destinations.Search,
        Destinations.Library,
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    items.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (dest) {
                                        Destinations.Home -> Icons.Filled.Home
                                        Destinations.Search -> Icons.Filled.Search
                                        Destinations.Library -> Icons.Filled.LibraryMusic
                                    },
                                    contentDescription = null
                                )
                            },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        AppNavGraph(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        )
    }
}
