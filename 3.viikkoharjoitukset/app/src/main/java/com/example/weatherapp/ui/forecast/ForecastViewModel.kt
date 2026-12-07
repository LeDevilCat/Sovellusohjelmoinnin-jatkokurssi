package com.example.weatherapp.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.R
import com.example.weatherapp.model.LocalForecastItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ForecastUiState(
    val forecast: List<LocalForecastItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ForecastViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ForecastUiState())
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    init {
        loadForecast()
    }

    fun loadForecast() {
        viewModelScope.launch {
            _uiState.value = ForecastUiState(isLoading = true)
            delay(300) // Simuloidaan lyhyt vive
            val testData = listOf(
                LocalForecastItem("Thursday", 1.0, 5.0, "Cloudy", R.drawable.weather_cloudy),
                LocalForecastItem("Friday", -1.0, 4.0, "Rain", R.drawable.weather_rain),
                LocalForecastItem("Saturday", -3.0, 1.0, "Snow", R.drawable.weather_snow),
                LocalForecastItem("Sunday", -2.0, 3.0, "Partly cloudy", R.drawable.weather_cloudy),
                LocalForecastItem("Monday", 0.0, 4.0, "Clear", R.drawable.weather_clear)
            )
            _uiState.value = ForecastUiState(
                forecast = testData,
                isLoading = false,
                errorMessage = null
            )
        }
    }
}
