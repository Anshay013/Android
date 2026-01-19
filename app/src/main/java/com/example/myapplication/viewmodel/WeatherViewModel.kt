package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apiresponse.WeatherResponse
import com.example.myapplication.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log
import com.example.myapplication.model.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject



@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {
    private val _weather = MutableStateFlow<WeatherResponse?>(null)
    val weather: StateFlow<WeatherResponse?> = _weather

    private val _loadUI = MutableStateFlow<UiState?>(null)
    val loadUI = _loadUI.asStateFlow()

    fun loadWeather(city: String) {
        viewModelScope.launch {
            try{
            val response = repository.fetchWeather("72b6b00f6b9150ed34dcf29f20f1cb49", city)

            if (response.isSuccessful) {
                _weather.value = response.body()
            }
            else {
                Log.i("anshay-->", response.errorBody().toString())
            }
        }
            catch (e : IOException){}
            catch (e : HttpException){
                // Non-2xx response
            }
        }
    }

    fun changUIState() {
        viewModelScope.launch(Dispatchers.IO) {
            _loadUI.update {
                it?.copy(
                    isLoading = true,
                    value = "Anshay"
                )
            }
        }
    }
}