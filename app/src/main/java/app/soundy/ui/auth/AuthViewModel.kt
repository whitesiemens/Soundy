package app.soundy.ui.auth

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.soundy.data.AppContainer
import app.soundy.data.auth.AuthRepository
import app.soundy.data.auth.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var pendingState: String? = null
    private var pendingCodeVerifier: String? = null

    init {
        viewModelScope.launch {
            sessionStore.isLoggedInFlow.collectLatest { loggedIn ->
                _uiState.value = _uiState.value.copy(isLoggedIn = loggedIn)
            }
        }
    }

    fun startAuth(): String {
        val req = authRepository.buildAuthorizationRequest()
        pendingState = req.state
        pendingCodeVerifier = req.codeVerifier
        return req.url
    }

    fun handleRedirect(uri: Uri) {
        val code = uri.getQueryParameter("code")
        val state = uri.getQueryParameter("state")
        val error = uri.getQueryParameter("error")

        if (!error.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = error)
            return
        }
        if (code.isNullOrBlank()) return

        val expectedState = pendingState
        if (expectedState.isNullOrBlank() || state != expectedState) {
            _uiState.value = _uiState.value.copy(errorMessage = "Invalid state. Please try again.")
            return
        }

        val verifier = pendingCodeVerifier
        if (verifier.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Missing PKCE verifier. Please try again.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                authRepository.exchangeCodeForToken(code = code, codeVerifier = verifier)
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = t.message ?: "Authorization failed"
                )
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repo = AppContainer.authRepository(context)
                    val store = AppContainer.sessionStore(context)
                    return AuthViewModel(repo, store) as T
                }
            }
    }
}
