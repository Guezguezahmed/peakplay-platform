package tn.esprit.dam.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import tn.esprit.dam.api.upload.UploadApiService
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import java.io.ByteArrayOutputStream
import java.io.InputStream

class ImageUploadService(private val context: Context) {
    
    private val uploadApi: UploadApiService by lazy {
        RetrofitClient.getRetrofit(context).create(UploadApiService::class.java)
    }
    
    private val authRepo = AuthRepository(context.applicationContext as android.app.Application)
    
    /**
     * Upload user avatar
     * @param imageUri - URI of the selected image
     * @return URL of uploaded image
     */
    suspend fun uploadAvatar(imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Compress image
            val compressed = compressImage(imageUri, maxSizeMB = 1)
            
            // Create multipart body
            val requestBody = compressed.toRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData(
                "file",
                "avatar_${System.currentTimeMillis()}.jpg",
                requestBody
            )
            
            // Get JWT token
            val jwt = authRepo.getToken()
            
            // Upload
            val response = uploadApi.uploadAvatar(part, "Bearer $jwt")
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.url)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload multiple post images (max 4)
     * @param imageUris - List of image URIs (max 4)
     * @return List of uploaded image URLs
     */
    suspend fun uploadPostImages(imageUris: List<Uri>): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            if (imageUris.size > 4) {
                return@withContext Result.failure(Exception("Maximum 4 images allowed"))
            }
            
            // Create multipart parts for all images
            val parts = imageUris.mapIndexed { index, uri ->
                val compressed = compressImage(uri, maxSizeMB = 2)
                val requestBody = compressed.toRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData(
                    "files",
                    "post_${System.currentTimeMillis()}_$index.jpg",
                    requestBody
                )
            }
            
            // Get JWT token
            val jwt = authRepo.getToken()
            
            // Upload
            val response = uploadApi.uploadPostImages(parts, "Bearer $jwt")
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.urls)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload single post image
     * @param imageUri - URI of the selected image
     * @return URL of uploaded image
     */
    suspend fun uploadPostImage(imageUri: Uri): String = withContext(Dispatchers.IO) {
        try {
            // Compress image
            val compressed = compressImage(imageUri, maxSizeMB = 2)
            
            // Create multipart body
            val requestBody = compressed.toRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData(
                "file",
                "post_${System.currentTimeMillis()}.jpg",
                requestBody
            )
            
            // Get JWT token
            val jwt = authRepo.getToken()
            
            // Upload
            val response = uploadApi.uploadPostImage(part, "Bearer $jwt")
            
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.url
            } else {
                throw Exception("Upload failed: ${response.code()}")
            }
        } catch (e: Exception) {
            throw e
        }
    }
    
    /**
     * Compress image to reduce file size
     * @param uri - Image URI
     * @param maxSizeMB - Maximum size in MB
     * @return Compressed image as ByteArray
     */
    private fun compressImage(uri: Uri, maxSizeMB: Int = 1): ByteArray {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        
        // Calculate compression quality
        var quality = 90
        val maxSizeBytes = maxSizeMB * 1024 * 1024
        val outputStream = ByteArrayOutputStream()
        
        do {
            outputStream.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            quality -= 10
        } while (outputStream.size() > maxSizeBytes && quality > 0)
        
        return outputStream.toByteArray()
    }
}
