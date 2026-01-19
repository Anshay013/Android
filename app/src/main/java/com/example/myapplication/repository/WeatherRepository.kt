package com.example.myapplication.repository

import com.example.myapplication.apiresponse.WeatherResponse
import com.example.myapplication.controller.WeatherApi
import retrofit2.Response
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val api: WeatherApi
){

    suspend fun fetchWeather(accessKey: String, city: String): Response<WeatherResponse> {
        return api.getCurrentWeather(accessKey, city)
    }

}
