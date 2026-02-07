package app.soundy.data

import android.content.Context
import app.soundy.data.auth.AuthRepository
import app.soundy.data.auth.OAuthConfig
import app.soundy.data.auth.SessionStore
import app.soundy.data.network.NetworkModule
import app.soundy.data.repository.TrackRepository

object AppContainer {
    // SoundCloud API base
    private const val API_BASE_URL = "https://api.soundcloud.com/"
    // OAuth token endpoint base (Retrofit needs base URL; endpoint is /oauth/token)
    private const val AUTH_BASE_URL = "https://secure.soundcloud.com/"

    private val api by lazy { NetworkModule.api(API_BASE_URL) }
    private val authApi by lazy { NetworkModule.authApi(AUTH_BASE_URL) }

    fun sessionStore(context: Context) = SessionStore(context)

    fun authRepository(context: Context) = AuthRepository(
        authApi = authApi,
        sessionStore = sessionStore(context)
    )

    val trackRepository by lazy { TrackRepository(api) }
}
