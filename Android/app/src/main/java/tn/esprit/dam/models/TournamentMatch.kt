package tn.esprit.dam.models

import com.google.gson.annotations.SerializedName

/**
 * Tournament Match data models
 */
data class TournamentMatch(
    @SerializedName("_id") val id: String,
    @SerializedName("coupeId") val coupeId: String?,
    @SerializedName("roundName") val roundName: String?,
    @SerializedName("roundNumber") val roundNumber: Int?,
    @SerializedName("matchNumber") val matchNumber: Int?,
    @SerializedName("round") val round: Int,
    @SerializedName("matchStatus") val matchStatus: String?,
    @SerializedName("currentMinute") val currentMinute: Int?,
    @SerializedName("currentHalf") val currentHalf: String?,
    @SerializedName("id_equipe1") val id_equipe1: Any?,  // Can be populated or ObjectId
    @SerializedName("id_equipe2") val id_equipe2: Any?,
    @SerializedName("score_eq1") val score_eq1: Int,
    @SerializedName("score_eq2") val score_eq2: Int,
    @SerializedName("date") val date: String,
    @SerializedName("statut") val statut: String,
    @SerializedName("id_terrain") val id_terrain: Any?,
    @SerializedName("id_arbitre") val id_arbitre: Any?,
    @SerializedName("winnerId") val winnerId: String?,
    @SerializedName("nextMatch") val nextMatch: String?
)

data class BracketRound(
    val name: String,
    val matches: List<TournamentMatch>
)

data class BracketResponse(
    val success: Boolean?,
    val rounds: List<BracketRound>
)

/**
 * Match Event data models
 */
data class MatchEvent(
    @SerializedName("_id") val id: String,
    @SerializedName("matchId") val matchId: String,
    @SerializedName("type") val type: String, // "GOAL", "YELLOW_CARD", "RED_CARD", "SUBSTITUTION"
    @SerializedName("teamId") val teamId: String,
    @SerializedName("playerId") val playerId: String?,
    @SerializedName("playerName") val playerName: String?,
    @SerializedName("minute") val minute: Int,
    @SerializedName("half") val half: String,
    @SerializedName("assistPlayerId") val assistPlayerId: String?,
    @SerializedName("assistPlayerName") val assistPlayerName: String?,
    @SerializedName("playerOutId") val playerOutId: String?,
    @SerializedName("playerOutName") val playerOutName: String?,
    @SerializedName("playerInId") val playerInId: String?,
    @SerializedName("playerInName") val playerInName: String?,
    @SerializedName("createdAt") val createdAt: String?
)

data class CreateMatchEventRequest(
    val matchId: String,
    val type: String,
    val teamId: String,
    val playerId: String? = null,
    val playerName: String? = null,
    val minute: Int,
    val half: String,
    val assistPlayerId: String? = null,
    val assistPlayerName: String? = null,
    val playerOutId: String? = null,
    val playerOutName: String? = null,
    val playerInId: String? = null,
    val playerInName: String? = null
)

/**
 * Match Statistics
 */
data class TeamStats(
    val possession: Int,
    val shots: Int,
    val shotsOnTarget: Int,
    val corners: Int,
    val fouls: Int,
    val yellowCards: Int,
    val redCards: Int
)

data class MatchStatistics(
    @SerializedName("_id") val id: String,
    @SerializedName("matchId") val matchId: String,
    @SerializedName("team1Id") val team1Id: String,
    @SerializedName("team2Id") val team2Id: String,
    @SerializedName("team1Stats") val team1Stats: TeamStats,
    @SerializedName("team2Stats") val team2Stats: TeamStats
)

data class UpdateStatisticsRequest(
    val teamId: String,
    val possession: Int? = null,
    val shots: Int? = null,
    val shotsOnTarget: Int? = null,
    val corners: Int? = null,
    val fouls: Int? = null
)

/**
 * Full match data
 */
data class FullMatchData(
    val match: TournamentMatch,
    val events: List<MatchEvent>,
    val statistics: MatchStatistics?
)
