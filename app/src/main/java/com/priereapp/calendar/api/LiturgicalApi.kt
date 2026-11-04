package com.priereapp.calendar.api

import retrofit2.http.GET
import retrofit2.http.Path

interface LiturgicalApi {
    @GET("api/v0/fr/calendars/default/{year}/{month}")
    suspend fun getMonthCalendar(
        @Path("year") year: Int,
        @Path("month") month: Int
    ): List<LiturgicalDayResponse>

    @GET("api/v0/fr/calendars/default/{year}/{month}/{day}")
    suspend fun getDayDetails(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Path("day") day: Int
    ): LiturgicalDayResponse
}
