package app.soundy.ui.auth

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthRoute(
    onAuthed: () -> Unit
) {
    val context = LocalContext.current
    val vm: AuthViewModel = viewModel(factory = AuthViewModel.factory(context))
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onAuthed()
    }

    AuthScreen(
        state = state,
        onSignInClick = {
            val url = vm.startAuth()
            CustomTabs.open(context, url)
        }
    )
}

/**
 * Called by MainActivity when we receive the OAuth redirect.
 */
fun AuthViewModel.handleOAuthRedirect(uri: Uri?) {
    if (uri == null) return
    handleRedirect(uri)
}
