package tn.esprit.dam.api.upload

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface UploadApiService {
    
    /**
     * Upload user avatar (profile picture)
     */
    @Multipart
    @POST("upload/avatar")
    suspend fun uploadAvatar(
        @Part file: MultipartBody.Part,
        @Header("Authorization") auth: String
    ): Response<UploadResponse>
    
    /**
     * Upload single post image
     */
    @Multipart
    @POST("upload/post-image")
    suspend fun uploadPostImage(
        @Part file: MultipartBody.Part,
        @Header("Authorization") auth: String
    ): Response<UploadResponse>
    
    /**
     * Upload post images (max 4)
     */
    @Multipart
    @POST("upload/post-images")
    suspend fun uploadPostImages(
        @Part files: List<MultipartBody.Part>,
        @Header("Authorization") auth: String
    ): Response<MultiUploadResponse>
    
    /**
     * Upload team logo
     */
    @Multipart
    @POST("upload/team-logo")
    suspend fun uploadTeamLogo(
        @Part file: MultipartBody.Part,
        @Header("Authorization") auth: String
    ): Response<UploadResponse>
}
