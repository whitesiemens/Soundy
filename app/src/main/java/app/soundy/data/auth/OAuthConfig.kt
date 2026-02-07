package app.soundy.data.auth

import app.soundy.BuildConfig

object OAuthConfig {
    val clientId: String = BuildConfig.OAUTH_CLIENT_ID
    val clientSecret: String = BuildConfig.OAUTH_CLIENT_SECRET

    val authEndpoint: String = BuildConfig.OAUTH_AUTH_ENDPOINT
    val tokenEndpoint: String = BuildConfig.OAUTH_TOKEN_ENDPOINT
    val redirectUri: String = BuildConfig.OAUTH_REDIRECT_URI
    val scopes: String = BuildConfig.OAUTH_SCOPES
}
