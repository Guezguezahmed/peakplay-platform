package tn.esprit.dam.api.post

import retrofit2.Response
import retrofit2.http.*

interface PostApiService {
    @GET("posts/feed")
    suspend fun getFeed(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Header("Authorization") auth: String
    ): Response<List<PostDto>>

    @POST("posts")
    suspend fun createPost(
        @Body post: CreatePostDto,
        @Header("Authorization") auth: String
    ): Response<PostDto>

    @PATCH("posts/{id}/like")
    suspend fun toggleLike(
        @Path("id") id: String,
        @Header("Authorization") auth: String
    ): Response<PostDto>

    @POST("posts/{id}/comment")
    suspend fun addComment(
        @Path("id") id: String,
        @Body comment: AddCommentDto,
        @Header("Authorization") auth: String
    ): Response<PostDto>

    @DELETE("posts/{id}")
    suspend fun deletePost(
        @Path("id") id: String,
        @Header("Authorization") auth: String
    ): Response<Unit>

    @GET("users/rising-stars")
    suspend fun getRisingStars(
        @Query("limit") limit: Int = 10,
        @Header("Authorization") auth: String
    ): Response<List<RisingStarDto>>
}

// DTOs
data class PostDto(
    val _id: String,
    val author: AuthorDto,
    val content: String,
    val images: List<String> = emptyList(),
    val likes: List<String> = emptyList(),
    val comments: List<CommentDto> = emptyList(),
    val createdAt: String,
    val updatedAt: String
)

data class AuthorDto(
    val _id: String,
    val nom: String?,
    val prenom: String?,
    val picture: String?,
    val role: String?,
    val rating: Int?
)

data class CommentDto(
    val author: AuthorDto,
    val content: String,
    val createdAt: String
)

data class CreatePostDto(
    val content: String,
    val images: List<String> = emptyList()
)

data class AddCommentDto(
    val content: String
)

data class RisingStarDto(
    val _id: String,
    val nom: String?,
    val prenom: String?,
    val picture: String?,
    val rating: Int?,
    val poste: String?
)
