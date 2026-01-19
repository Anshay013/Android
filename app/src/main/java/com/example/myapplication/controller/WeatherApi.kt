package com.example.myapplication.controller

import com.example.myapplication.apiresponse.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("current")
    suspend fun getCurrentWeather(
        @Query("access_key") accessKey: String,
        @Query("query") city: String
    ): Response<WeatherResponse>

}