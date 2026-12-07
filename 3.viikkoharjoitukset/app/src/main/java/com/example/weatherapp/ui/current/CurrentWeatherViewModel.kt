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

data class CurrentWeatherUiState(
    val weather: LocalCurrentWeather? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CurrentWeatherViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CurrentWeatherUiState())
    val uiState: StateFlow<CurrentWeatherUiState> = _uiState.asStateFlow()

    init {
        loadCurrentWeather()
    }

    fun loadCurrentWeather() {
        viewModelScope.launch {
            _uiState.value = CurrentWeatherUiState(isLoading = true)
            delay(300) // Simuloidaan lyhyt vive
            val testData = LocalCurrentWeather(
                city = "Tampere",
                temperature = 4.5,
                feelsLike = 1.8,
                description = "Partly cloudy",
                humidity = 81,
                windSpeed = 4.2,
                iconResource = R.drawable.weather_cloudy
            )
            _uiState.value = CurrentWeatherUiState(
                weather = testData,
                isLoading = false,
                errorMessage = null
            )
        }
    }
}
