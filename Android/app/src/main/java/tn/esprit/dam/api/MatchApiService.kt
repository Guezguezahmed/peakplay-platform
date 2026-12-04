package tn.esprit.dam.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import tn.esprit.dam.models.RefereeStatsDto

interface MatchApiService {
    @GET("matches/stats/referee/{id}")
    suspend fun getRefereeStats(
        @Path("id") id: String,
        @Header("Authorization") authHeader: String
    ): Response<RefereeStatsDto>
}
