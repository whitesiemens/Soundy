package app.soundy.data.auth

import android.net.Uri
import app.soundy.data.network.AuthApi
import java.net.URLEncoder

class AuthRepository(
    private val authApi: AuthApi,
    private val sessionStore: SessionStore
) {

    data class AuthRequest(
        val url: String,
        val state: String,
        val codeVerifier: String
    )

    fun buildAuthorizationRequest(): AuthRequest {
        val state = Pkce.generateState()
        val verifier = Pkce.generateCodeVerifier()
        val challenge = Pkce.codeChallengeS256(verifier)

        val uri = Uri.parse(OAuthConfig.authEndpoint).buildUpon()
            .appendQueryParameter("client_id", OAuthConfig.clientId)
            .appendQueryParameter("redirect_uri", OAuthConfig.redirectUri)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("state", state)
            // Mobile optimized connect screen
            .appendQueryParameter("display", "popup")
            .apply {
                if (OAuthConfig.scopes.isNotBlank()) {
                    appendQueryParameter("scope", OAuthConfig.scopes)
                }
            }
            .build()

        return AuthRequest(url = uri.toString(), state = state, codeVerifier = verifier)
    }

    suspend fun exchangeCodeForToken(
        code: String,
        codeVerifier: String,
    ) {
        val token = authApi.exchangeAuthorizationCode(
            clientId = OAuthConfig.clientId,
            clientSecret = OAuthConfig.clientSecret,
            redirectUri = OAuthConfig.redirectUri,
            codeVerifier = codeVerifier,
            code = code
        )
        sessionStore.save(token)
    }

    suspend fun logout() {
        sessionStore.clear()
    }
}
