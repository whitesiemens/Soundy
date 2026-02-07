package app.soundy.data

import app.soundy.data.network.NetworkModule
import app.soundy.data.repository.TrackRepository

object AppContainer {
    private const val BASE_URL = "https://api.soundcloud.com/"

    private val api by lazy { NetworkModule.api(BASE_URL) }

    val trackRepository by lazy { TrackRepository(api) }
}
