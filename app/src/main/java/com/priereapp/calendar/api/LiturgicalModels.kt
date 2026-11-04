package com.priereapp.calendar.api

import com.google.gson.annotations.SerializedName

data class LiturgicalDayResponse(
    @SerializedName("date") val date: String,
    @SerializedName("season") val season: String,
    @SerializedName("season_week") val seasonWeek: Int,
    @SerializedName("celebrations") val celebrations: List<CelebrationResponse>,
    @SerializedName("weekday") val weekday: String
)

data class CelebrationResponse(
    @SerializedName("title") val title: String,
    @SerializedName("colour") val colour: String,
    @SerializedName("rank") val rank: String,
    @SerializedName("rank_num") val rankNum: Double,
    @SerializedName("gospel") val gospel: String? = null
)
