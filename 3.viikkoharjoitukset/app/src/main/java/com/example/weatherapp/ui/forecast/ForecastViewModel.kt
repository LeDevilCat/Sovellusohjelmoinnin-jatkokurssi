package com.example.weatherapp.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.LocalForecastItem
import com.example.weatherapp.model.mapWeatherCodeToDescription
import com.example.weatherapp.model.mapWeatherCodeToIcon
import com.example.weatherapp.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

sealed interface ForecastUiState {
    object Initial : ForecastUiState
    object Loading : ForecastUiState
    data class Success(val city: String, val forecast: List<LocalForecastItem>) : ForecastUiState
    data class Error(val message: String) : ForecastUiState
}

class ForecastViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Initial)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    fun fetchForecast(cityName: String) {
        viewModelScope.launch {
            _uiState.value = ForecastUiState.Loading
            try {
                val geoResponse = RetrofitInstance.api.getGeocoding(name = cityName)
                val location = geoResponse.results?.firstOrNull()
                    ?: throw Exception("City '$cityName' not found")

                val weatherResponse = RetrofitInstance.api.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                val dailyData = weatherResponse.daily
                    ?: throw Exception("Forecast data unavailable")

                val items = mutableListOf<LocalForecastItem>()
                val count = dailyData.time.size
                for (i in 0 until count) {
                    val dateStr = dailyData.time.getOrNull(i) ?: ""
                    val dayName = try {
                        val parsed = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
                        parsed.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                    } catch (e: Exception) {
                        dateStr
                    }

                    val code = dailyData.weatherCode.getOrNull(i) ?: 0
                    val minTemp = dailyData.minTemp.getOrNull(i) ?: 0.0
                    val maxTemp = dailyData.maxTemp.getOrNull(i) ?: 0.0

                    items.add(
                        LocalForecastItem(
                            date = dayName,
                            minimumTemperature = minTemp,
                            maximumTemperature = maxTemp,
                            description = mapWeatherCodeToDescription(code),
                            iconResource = mapWeatherCodeToIcon(code)
                        )
                    )
                }

                _uiState.value = ForecastUiState.Success(
                    city = location.name,
                    forecast = items
                )
            } catch (e: Exception) {
                _uiState.value = ForecastUiState.Error(
                    e.localizedMessage ?: "Failed to load forecast"
                )
            }
        }
    }
}
