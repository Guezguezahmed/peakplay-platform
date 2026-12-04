package tn.esprit.dam.api.upload

data class UploadResponse(
    val url: String,
    val filename: String,
    val message: String
)

data class MultiUploadResponse(
    val urls: List<String>,
    val count: Int,
    val message: String
)
