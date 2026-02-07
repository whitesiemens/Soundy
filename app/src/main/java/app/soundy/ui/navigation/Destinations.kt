package app.soundy.ui.navigation

object Destinations {
    const val Auth = "auth"

    sealed class BottomDestination(val route: String, val label: String) {
        data object Home : BottomDestination("home", "Home")
        data object Search : BottomDestination("search", "Search")
        data object Library : BottomDestination("library", "Library")
    }

    val Home = BottomDestination.Home
    val Search = BottomDestination.Search
    val Library = BottomDestination.Library
}
