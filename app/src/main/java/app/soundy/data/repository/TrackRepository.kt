package app.soundy.data.repository

import app.soundy.data.model.TrackDto
import app.soundy.data.network.SoundCloudApi

class TrackRepository(
    private val api: SoundCloudApi
) {
    suspend fun search(query: String): List<TrackDto> {
        if (query.isBlank()) return emptyList()
        return api.searchTracks(query = query.trim())
    }
}
