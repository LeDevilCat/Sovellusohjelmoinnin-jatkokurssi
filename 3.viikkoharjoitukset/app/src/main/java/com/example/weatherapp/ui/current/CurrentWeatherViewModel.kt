package com.example.weatherapp.ui.current

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.LocalCurrentWeather
import com.example.weatherapp.model.mapWeatherCodeToDescription
import com.example.weatherapp.model.mapWeatherCodeToIcon
import com.example.weatherapp.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CurrentWeatherUiState {
    object Initial : CurrentWeatherUiState
    object Loading : CurrentWeatherUiState
    data class Success(val weather: LocalCurrentWeather) : CurrentWeatherUiState
    data class Error(val message: String) : CurrentWeatherUiState
}

class CurrentWeatherViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<CurrentWeatherUiState>(CurrentWeatherUiState.Initial)
    val uiState: StateFlow<CurrentWeatherUiState> = _uiState.asStateFlow()

    init {
        fetchCurrentWeather("Tampere")
    }

    fun fetchCurrentWeather(cityName: String) {
        viewModelScope.launch {
            _uiState.value = CurrentWeatherUiState.Loading
            try {
                val geoResponse = RetrofitInstance.api.getGeocoding(name = cityName)
                val location = geoResponse.results?.firstOrNull()
                    ?: throw Exception("City '$cityName' not found")

                val weatherResponse = RetrofitInstance.api.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                val currentData = weatherResponse.currentWeather
                    ?: throw Exception("Weather data unavailable")

                val weather = LocalCurrentWeather(
                    city = location.name,
                    temperature = currentData.temperature,
                    feelsLike = currentData.apparentTemperature,
                    description = mapWeatherCodeToDescription(currentData.weatherCode),
                    humidity = currentData.relativeHumidity,
                    windSpeed = currentData.windSpeed,
                    iconResource = mapWeatherCodeToIcon(currentData.weatherCode)
                )

                _uiState.value = CurrentWeatherUiState.Success(weather)
            } catch (e: Exception) {
                _uiState.value = CurrentWeatherUiState.Error(
                    e.localizedMessage ?: "Failed to load current weather"
                )
            }
        }
    }
}
