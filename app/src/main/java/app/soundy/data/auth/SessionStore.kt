package app.soundy.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class SessionStore(private val context: Context) {

    private object Keys {
        val accessToken = stringPreferencesKey("access_token")
        val refreshToken = stringPreferencesKey("refresh_token")
        val expiresAtEpochSec = longPreferencesKey("expires_at_epoch_sec")
        val scope = stringPreferencesKey("scope")
        val tokenType = stringPreferencesKey("token_type")
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { it[Keys.accessToken] }

    val isLoggedInFlow: Flow<Boolean> = accessTokenFlow.map { !it.isNullOrBlank() }

    suspend fun save(token: OAuthTokenDto) {
        val nowSec = System.currentTimeMillis() / 1000L
        val expiresAt = token.expiresIn?.let { nowSec + it } ?: 0L

        context.dataStore.edit { prefs ->
            prefs[Keys.accessToken] = token.accessToken
            token.refreshToken?.let { prefs[Keys.refreshToken] = it }
            prefs[Keys.expiresAtEpochSec] = expiresAt
            token.scope?.let { prefs[Keys.scope] = it }
            token.tokenType?.let { prefs[Keys.tokenType] = it }
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
