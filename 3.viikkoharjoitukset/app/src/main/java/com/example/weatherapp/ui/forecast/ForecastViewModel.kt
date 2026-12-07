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
import kotlin.math.roundToInt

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
                        val rawMin = itemDto.main?.tempMin ?: 0.0
                        val rawMax = itemDto.main?.tempMax ?: 0.0
                        items.add(
                            LocalForecastItem(
                                date = dayName,
                                minimumTemperature = (rawMin * 10).roundToInt() / 10.0,
                                maximumTemperature = (rawMax * 10).roundToInt() / 10.0,
                                description = desc,
                                iconResource = mapIconToResource(desc)
                            )
                        )
                    }
                } else {
                    val geo = try {
                        RetrofitInstance.weatherApi.getGeocoding(name = cityName)
                    } catch (e: Exception) { null }

                    val lat = geo?.results?.firstOrNull()?.latitude ?: 61.4978
                    val lon = geo?.results?.firstOrNull()?.longitude ?: 23.7610
                    val resolvedName = geo?.results?.firstOrNull()?.name ?: cityName

                    val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto"
                    val om = RetrofitInstance.weatherApi.getOpenMeteoWeatherForLocation(url)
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
                        val rawMin = daily.minTemp.getOrNull(i) ?: 0.0
                        val rawMax = daily.maxTemp.getOrNull(i) ?: 0.0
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
                                minimumTemperature = (rawMin * 10).roundToInt() / 10.0,
                                maximumTemperature = (rawMax * 10).roundToInt() / 10.0,
                                description = desc,
                                iconResource = mapIconToResource(desc)
                            )
                        )
                    }
                    // Rajataan ennustelista 5 ensimmäiseen päivään (.take(5))
                    _uiState.value = ForecastUiState.Success(city = resolvedName, forecast = items.take(5))
                    return@launch
                }
                // Rajataan ennustelista 5 ensimmäiseen päivään (.take(5))
                _uiState.value = ForecastUiState.Success(city = cityName, forecast = items.take(5))
            } catch (e: Exception) {
                _uiState.value = ForecastUiState.Error(
                    e.localizedMessage ?: "Verkkokutsu epäonnistui"
                )
            }
        }
    }
}
