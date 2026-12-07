package com.example.weatherapp.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.BuildConfig
import com.example.weatherapp.model.LocalForecastItem
import com.example.weatherapp.model.mapIconToResource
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
            try {
                val apiKey = BuildConfig.OPEN_WEATHER_API_KEY
                val items = mutableListOf<LocalForecastItem>()

                if (apiKey != "demo_key" && apiKey.isNotBlank() && apiKey != "oma_api_avain_tahan") {
                    val dto = RetrofitInstance.weatherApi.getForecast(
                        latitude = 61.4978,
                        longitude = 23.7610,
                        apiKey = apiKey
                    )
                    dto.list.take(5).forEach { itemDto ->
                        val desc = itemDto.weather?.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "Clear"
                        val rawDate = itemDto.dtTxt.split(" ").firstOrNull() ?: itemDto.dtTxt
                        val dayName = try {
                            val parsed = LocalDate.parse(rawDate, DateTimeFormatter.ISO_LOCAL_DATE)
                            parsed.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        } catch (e: Exception) {
                            rawDate
                        }
                        items.add(
                            LocalForecastItem(
                                date = dayName,
                                minimumTemperature = itemDto.main?.tempMin ?: 0.0,
                                maximumTemperature = itemDto.main?.tempMax ?: 0.0,
                                description = desc,
                                iconResource = mapIconToResource(desc)
                            )
                        )
                    }
                } else {
                    val om = RetrofitInstance.weatherApi.getOpenMeteoWeather()
                    val daily = om.daily ?: throw Exception("Ennustedata ei ole saatavilla")
                    for (i in 0 until daily.time.size) {
                        val dateStr = daily.time[i]
                        val dayName = try {
                            val parsed = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
                            parsed.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        } catch (e: Exception) {
                            dateStr
                        }
                        val code = daily.weatherCode.getOrNull(i) ?: 0
                        val desc = when (code) {
                            0 -> "Clear"
                            1, 2 -> "Partly cloudy"
                            3 -> "Cloudy"
                            61, 63, 65 -> "Rain"
                            71, 73, 75 -> "Snow"
                            else -> "Cloudy"
                        }
                        items.add(
                            LocalForecastItem(
                                date = dayName,
                                minimumTemperature = daily.minTemp.getOrNull(i) ?: 0.0,
                                maximumTemperature = daily.maxTemp.getOrNull(i) ?: 0.0,
                                description = desc,
                                iconResource = mapIconToResource(desc)
                            )
                        )
                    }
                }
                _uiState.value = ForecastUiState.Success(items)
            } catch (e: Exception) {
                _uiState.value = ForecastUiState.Error(
                    e.localizedMessage ?: "Verkkokutsu epäonnistui"
                )
            }
        }
    }
}
