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

sealed interface ForecastUiState {
    object Initial : ForecastUiState
    object Loading : ForecastUiState
    data class Success(val forecast: List<LocalForecastItem>) : ForecastUiState
    data class Error(val message: String) : ForecastUiState
}

class ForecastViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Initial)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    init {
        loadForecast()
    }

    fun loadForecast() {
        viewModelScope.launch {
            _uiState.value = ForecastUiState.Loading
            delay(1500) // Simuloidaan verkkokutsun viivettä
            try {
                val testData = listOf(
                    LocalForecastItem("Thursday", 1.0, 5.0, "Cloudy", R.drawable.weather_cloudy),
                    LocalForecastItem("Friday", -1.0, 4.0, "Rain", R.drawable.weather_rain),
                    LocalForecastItem("Saturday", -3.0, 1.0, "Snow", R.drawable.weather_snow),
                    LocalForecastItem("Sunday", -2.0, 3.0, "Partly cloudy", R.drawable.weather_cloudy),
                    LocalForecastItem("Monday", 0.0, 4.0, "Clear", R.drawable.weather_clear)
                )
                _uiState.value = ForecastUiState.Success(testData)
            } catch (e: Exception) {
                _uiState.value = ForecastUiState.Error("Epäonnistui ennusteen lataamisessa")
            }
        }
    }
}
