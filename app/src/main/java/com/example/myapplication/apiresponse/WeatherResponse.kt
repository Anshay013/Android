package com.example.myapplication.apiresponse
 import com.example.myapplication.model.Current
 import com.example.myapplication.model.Location
 import com.example.myapplication.model.Request
 import com.fasterxml.jackson.annotation.JsonProperty
import com.google.gson.annotations.SerializedName


data class WeatherResponse(
    val request: Request?,
    val location: Location?,
    val current: Current?
)