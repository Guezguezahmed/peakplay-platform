package tn.esprit.dam.api.equipe
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Body
import retrofit2.http.HTTP

interface EquipeApiService {

    // Rechercher des joueurs dans une équipe avec un texte de recherche
    @GET("equipes/search-joueurs-equipe/{idAcademie}")
    suspend fun searchJoueursTitulaireOuRemplacent(
        @Path("idAcademie") idAcademie: String,
        @Query("categorie") categorie: String, // On peut aussi utiliser Categorie.name
        @Query("query") query: String,
        @Header("Authorization") auth: String
    ): Response<List<JoueurDto>>

    // Get starters by academy and category
    @GET("equipes/starters/{idAcademie}/{categorie}")
    suspend fun getStarters(
        @Path("idAcademie") idAcademie: String,
        @Path("categorie") categorie: String,
        @Header("Authorization") auth: String
    ): Response<List<JoueurDto>>

    // Get substitutes by academy and category
    @GET("equipes/substitutes/{idAcademie}/{categorie}")
    suspend fun getSubstitutes(
        @Path("idAcademie") idAcademie: String,
        @Path("categorie") categorie: String,
        @Header("Authorization") auth: String
    ): Response<List<JoueurDto>>

    @PATCH("equipes/toggle-starter-substitute/{idAcademie}")
    suspend fun toggleTitulaireRemplacent(
        @Path("idAcademie") idAcademie: String,
        @Body body: Map<String, String>,
        @Header("Authorization") auth: String
    ): Response<Any>

    @GET("equipes/membres/{idAcademie}/{categorie}")
    suspend fun getMembres(
        @Path("idAcademie") idAcademie: String,
        @Path("categorie") categorie: String,
        @Header("Authorization") auth: String
    ): Response<List<MembreDto>>

    // Get team by ID
    @GET("equipes/{id}")
    suspend fun getEquipeById(
        @Path("id") id: String,
        @Header("Authorization") auth: String
    ): Response<EquipeDto>

    // Get members by team ID
    @GET("equipes/members/{id}")
    suspend fun getMembres(
        @Path("id") teamId: String,
        @Header("Authorization") auth: String
    ): Response<List<MembreDto>>

    @GET("users/search/joueurs")
    suspend fun searchJoueurs(
        @Query("q") q: String,
        @Header("Authorization") auth: String
    ): Response<List<MembreDto>>

    @PATCH("equipes/add-joueur/{idAcademie}")
    suspend fun addJoueur(
        @Path("idAcademie") idAcademie: String,
        @Body body: Map<String, String>,
        @Header("Authorization") auth: String
    ): Response<Any>

    @HTTP(method = "DELETE", path = "equipes/remove-joueur/{idAcademie}/{idJoueur}", hasBody = true)
    suspend fun removeJoueur(
        @Path("idAcademie") idAcademie: String,
        @Path("idJoueur") idJoueur: String,
        @Body body: Map<String, String>,
        @Header("Authorization") auth: String
    ): Response<Any>

    @GET("equipes/by-academy/{idAcademie}/{categorie}")
    suspend fun getEquipeByAcademyAndCategory(
        @Path("idAcademie") idAcademie: String,
        @Path("categorie") categorie: String,
        @Header("Authorization") auth: String
    ): Response<EquipeDto>

    // Get ALL equipes for an academy (for OWNER profile stats)
    @GET("equipes/academie/{idAcademie}")
    suspend fun getAllEquipesByAcademy(
        @Path("idAcademie") idAcademie: String,
        @Header("Authorization") auth: String
    ): Response<List<EquipeDto>>
}

data class MembreDto(
    val _id: String,
    val nom: String?,
    val prenom: String?,
    val email: String?,
    val picture: String? = null,
    val poste: String? = null,
    val numero: String? = null,
    val rating: Int? = null
)

data class StatsDto(
    val total_matches: Int? = 0,
    val wins: Int? = 0,
    val draws: Int? = 0,
    val losses: Int? = 0,
    val goals_for: Int? = 0,
    val goals_against: Int? = 0,
    val current_win_streak: Int? = 0,
    val best_win_streak: Int? = 0,
    val current_loss_streak: Int? = 0,
    val best_loss_streak: Int? = 0,
    val trophies_won: Int? = 0,
    val runners_up: Int? = 0,
    val third_place: Int? = 0,
    val total_yellow_cards: Int? = 0,
    val total_red_cards: Int? = 0,
    val home_wins: Int? = 0,
    val away_wins: Int? = 0,
    val clean_sheets: Int? = 0,
    val rating: Double? = 2.5
)

data class EquipeDto(
    val _id: String,
    val id_academie: String,
    val nom: String,
    val logo: String? = null,
    val members: List<Any>? = emptyList(),  // Can be String IDs or populated objects
    val starters: List<Any>? = emptyList(),
    val substitutes: List<Any>? = emptyList(),
    val categorie: String,
    val is_active: Boolean? = true,
    val stats: StatsDto? = null,
    val maillots: List<Any>? = emptyList()
)
