package tn.esprit.dam.api

import retrofit2.Response
import retrofit2.http.*
import tn.esprit.dam.models.*

/**
 * Retrofit API service for Tournament Bracket endpoints
 */
interface TournamentBracketApiService {

    // Bracket management
    @POST("{id}/generate-bracket")
    suspend fun generateBracket(
        @Path("id") coupeId: String,
        @Header("Authorization") authHeader: String
    ): Response<BracketResponse>

    @GET("{id}/bracket")
    suspend fun getBracket(
        @Path("id") coupeId: String,
        @Header("Authorization") authHeader: String
    ): Response<List<BracketRound>>

    // Match officiating
    @POST("matches/{id}/bracket/start")
    suspend fun startMatch(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<TournamentMatch>

    @POST("matches/{id}/bracket/end-first-half")
    suspend fun endFirstHalf(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<TournamentMatch>

    @POST("matches/{id}/bracket/start-second-half")
    suspend fun startSecondHalf(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<TournamentMatch>

    @POST("matches/{id}/bracket/end-match")
    suspend fun endMatch(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<Map<String, Boolean>>

    @POST("matches/{id}/bracket/update-time")
    suspend fun updateCurrentMinute(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String,
        @Body body: Map<String, Int>
    ): Response<TournamentMatch>

    // Match events
    @POST("matches/{id}/bracket/goal")
    suspend fun addGoal(
        @Path("id") matchId: String,
        @Body request: CreateMatchEventRequest,
        @Header("Authorization") authHeader: String
    ): Response<MatchEvent>

    @POST("matches/{id}/bracket/card")
    suspend fun addCard(
        @Path("id") matchId: String,
        @Body request: CreateMatchEventRequest,
        @Header("Authorization") authHeader: String
    ): Response<MatchEvent>

    @POST("matches/{id}/bracket/substitution")
    suspend fun addSubstitution(
        @Path("id") matchId: String,
        @Body request: CreateMatchEventRequest,
        @Header("Authorization") authHeader: String
    ): Response<MatchEvent>

    @GET("matches/{id}/bracket/events")
    suspend fun getEvents(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<List<MatchEvent>>

    // Match statistics
    @GET("matches/{id}/bracket/statistics")
    suspend fun getStatistics(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<MatchStatistics>

    @PATCH("matches/{id}/bracket/statistics")
    suspend fun updateStatistics(
        @Path("id") matchId: String,
        @Body request: UpdateStatisticsRequest,
        @Header("Authorization") authHeader: String
    ): Response<MatchStatistics>

    @GET("matches/{id}/bracket/full-data")
    suspend fun getFullMatchData(
        @Path("id") matchId: String,
        @Header("Authorization") authHeader: String
    ): Response<FullMatchData>
}
