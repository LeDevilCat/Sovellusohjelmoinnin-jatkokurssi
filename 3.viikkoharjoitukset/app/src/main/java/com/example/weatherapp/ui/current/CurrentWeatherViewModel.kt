package com.example.weatherapp.ui.current

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.R
import com.example.weatherapp.model.LocalCurrentWeather
import kotlinx.coroutines.delay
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
        loadCurrentWeather()
    }

    fun loadCurrentWeather() {
        viewModelScope.launch {
            _uiState.value = CurrentWeatherUiState.Loading
            delay(1500) // Simuloidaan verkkokutsun viivettä
            try {
                val testData = LocalCurrentWeather(
                    city = "Tampere",
                    temperature = 4.5,
                    feelsLike = 1.8,
                    description = "Partly cloudy",
                    humidity = 81,
                    windSpeed = 4.2,
                    iconResource = R.drawable.weather_cloudy
                )
                _uiState.value = CurrentWeatherUiState.Success(testData)
            } catch (e: Exception) {
                _uiState.value = CurrentWeatherUiState.Error("Epäonnistui sään lataamisessa")
            }
        }
    }
}
