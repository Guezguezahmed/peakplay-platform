package tn.esprit.dam.api


import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Header
import retrofit2.Response
import tn.esprit.dam.models.AddArbitreRequest
import tn.esprit.dam.models.Arbitre
import tn.esprit.dam.models.Coach
import tn.esprit.dam.models.CoachExistsResponse
import tn.esprit.dam.models.StaffUpdateResponse

interface StaffApiService {

    @PATCH("staff/add-arbitre/{idAcademie}")
    suspend fun addArbitre(
        @Path("idAcademie") idAcademie: String,
        @Body request: AddArbitreRequest
    ): StaffUpdateResponse // Use updated response model

    @GET("staff/arbitres/{idAcademie}")
    suspend fun getArbitres(@Path("idAcademie") idAcademie: String): List<Arbitre>

    @GET("staff/coaches/{idAcademie}")
    suspend fun getCoachs(@Path("idAcademie") idAcademie: String): List<Coach>

    @DELETE("staff/remove-arbitre/{idAcademie}/{idArbitre}")
    suspend fun removeArbitre(
        @Path("idAcademie") idAcademie: String,
        @Path("idArbitre") idArbitre: String
    ): StaffUpdateResponse // Use updated response model

    @POST("staff/{idAcademie}/coach/{idCoach}")
    suspend fun addCoach(
        @Path("idAcademie") idAcademie: String,
        @Path("idCoach") idCoach: String,
        @Header("Authorization") authHeader: String
    ): Response<Unit>

    @DELETE("staff/{idAcademie}/coach/{idCoach}")
    suspend fun removeCoach(
        @Path("idAcademie") idAcademie: String,
        @Path("idCoach") idCoach: String,
        @Header("Authorization") authHeader: String
    ): Response<Unit>

    @GET("staff/{idAcademie}/coach/{idCoach}/check")
    suspend fun isCoachInAcademie(
        @Path("idAcademie") idAcademie: String,
        @Path("idCoach") idCoach: String,
        @Header("Authorization") authHeader: String
    ): Response<CoachExistsResponse>

    @GET("staff/my-staff/colleagues")
    suspend fun getMyStaff(@Header("Authorization") authHeader: String): Response<StaffResponse>

    @GET("staff/academy-id/coach/{coachId}")
    suspend fun getAcademyIdByCoachId(@Path("coachId") coachId: String): Response<AcademyIdResponse>

    @GET("staff/stats/coach/{coachId}")
    suspend fun getCoachStats(@Path("coachId") coachId: String): Response<CoachStatsDto>
}

data class StaffResponse(
    val _id: String,
    val id_academie: Any?, // Can be object or string based on populate
    val id_arbitres: List<tn.esprit.dam.models.User>,
    val id_coaches: List<tn.esprit.dam.models.User>
)

data class AcademyIdResponse(
    val id_academie: String
)

data class CoachStatsDto(
    val teams: Int,
    val matches: Int,
    val players: Int,
    val wins: Int,
    val winRate: String
)
