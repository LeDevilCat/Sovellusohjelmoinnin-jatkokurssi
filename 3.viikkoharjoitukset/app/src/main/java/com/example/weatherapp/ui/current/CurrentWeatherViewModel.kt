package com.example.weatherapp.ui.current

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.BuildConfig
import com.example.weatherapp.model.LocalCurrentWeather
import com.example.weatherapp.model.mapIconToResource
import com.example.weatherapp.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
        loadCurrentWeather()
    }

    fun loadCurrentWeather() {
        viewModelScope.launch {
            _uiState.value = CurrentWeatherUiState.Loading
            try {
                val apiKey = BuildConfig.OPEN_WEATHER_API_KEY
                val weather = if (apiKey != "demo_key" && apiKey.isNotBlank() && apiKey != "oma_api_avain_tahan") {
                    val dto = RetrofitInstance.weatherApi.getWeather(
                        latitude = 61.4978,
                        longitude = 23.7610,
                        apiKey = apiKey
                    )
                    val desc = dto.weather?.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "Clear"
                    val rawTemp = dto.main?.temp ?: 0.0
                    val rawFeels = dto.main?.feelsLike ?: 0.0
                    val rawWind = dto.wind?.speed ?: 0.0
                    LocalCurrentWeather(
                        city = dto.name ?: "Tampere",
                        temperature = (rawTemp * 10).roundToInt() / 10.0,
                        feelsLike = (rawFeels * 10).roundToInt() / 10.0,
                        description = desc,
                        humidity = dto.main?.humidity ?: 0,
                        windSpeed = (rawWind * 10).roundToInt() / 10.0,
                        iconResource = mapIconToResource(desc)
                    )
                } else {
                    val om = RetrofitInstance.weatherApi.getOpenMeteoWeather()
                    val cur = om.current ?: throw Exception("Säädata ei ole saatavilla")
                    val desc = when (cur.weatherCode) {
                        0 -> "Clear sky"
                        1, 2 -> "Partly cloudy"
                        3 -> "Overcast"
                        61, 63, 65 -> "Rain"
                        71, 73, 75 -> "Snow"
                        else -> "Partly cloudy"
                    }
                    LocalCurrentWeather(
                        city = "Tampere",
                        temperature = (cur.temperature * 10).roundToInt() / 10.0,
                        feelsLike = (cur.apparentTemperature * 10).roundToInt() / 10.0,
                        description = desc,
                        humidity = cur.relativeHumidity,
                        windSpeed = (cur.windSpeed * 10).roundToInt() / 10.0,
                        iconResource = mapIconToResource(desc)
                    )
                }
                _uiState.value = CurrentWeatherUiState.Success(weather)
            } catch (e: Exception) {
                _uiState.value = CurrentWeatherUiState.Error(
                    e.localizedMessage ?: "Verkkokutsu epäonnistui"
                )
            }
        }
    }
}
