package app.soundy.data.network

import app.soundy.data.model.TrackDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Skeleton interface for the SoundCloud REST API.
 * We'll fill endpoints based on the official docs as we implement features.
 */
interface SoundCloudApi {

    // Example placeholder. Replace with real endpoints as we implement.
    @GET("tracks")
    suspend fun searchTracks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): List<TrackDto>
}
