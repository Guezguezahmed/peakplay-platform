package tn.esprit.dam.api

import retrofit2.Response
import retrofit2.http.*
import tn.esprit.dam.models.CalendarEvent
import tn.esprit.dam.models.CreateCalendarEventRequest

/**
 * Retrofit API service for Calendar Event endpoints
 */
interface CalendarApiService {

    @GET("calendar-events/user/{userId}")
    suspend fun getEventsByUser(
        @Path("userId") userId: String,
        @Header("Authorization") authHeader: String
    ): Response<List<CalendarEvent>>

    @GET("calendar-events/user/{userId}/month/{year}/{month}")
    suspend fun getEventsByMonth(
        @Path("userId") userId: String,
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Header("Authorization") authHeader: String
    ): Response<List<CalendarEvent>>

    @GET("calendar-events/user/{userId}/date/{date}")
    suspend fun getEventsByDate(
        @Path("userId") userId: String,
        @Path("date") date: String,
        @Header("Authorization") authHeader: String
    ): Response<List<CalendarEvent>>

    @POST("calendar-events")
    suspend fun createEvent(
        @Body request: CreateCalendarEventRequest,
        @Header("Authorization") authHeader: String
    ): Response<CalendarEvent>

    @DELETE("calendar-events/{id}")
    suspend fun deleteEvent(
        @Path("id") id: String,
        @Header("Authorization") authHeader: String
    ): Response<CalendarEvent>
}
