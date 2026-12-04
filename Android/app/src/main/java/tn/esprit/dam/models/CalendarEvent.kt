package tn.esprit.dam.models

import com.google.gson.annotations.SerializedName

/**
 * Data class for Calendar Event
 */
data class CalendarEvent(
    @SerializedName("_id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("title") val title: String,
    @SerializedName("location") val location: String? = null,
    @SerializedName("date") val date: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String? = null,
    @SerializedName("color") val color: String? = "#84CC16",
    @SerializedName("type") val type: String? = "other",
    @SerializedName("description") val description: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

/**
 * Request DTO for creating a calendar event
 */
data class CreateCalendarEventRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("title") val title: String,
    @SerializedName("location") val location: String? = null,
    @SerializedName("date") val date: String, // ISO 8601: "2026-01-14"
    @SerializedName("startTime") val startTime: String, // "HH:mm"
    @SerializedName("endTime") val endTime: String? = null,
    @SerializedName("color") val color: String? = "#84CC16",
    @SerializedName("type") val type: String? = "other",
    @SerializedName("description") val description: String? = null
)
