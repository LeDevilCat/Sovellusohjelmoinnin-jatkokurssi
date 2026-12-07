package com.example.weatherapp.model

import com.example.weatherapp.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResponse(
    val results: List<GeocodeLocation>? = null
)

@Serializable
data class GeocodeLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null
)

@Serializable
data class WeatherApiResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("current")
    val currentWeather: CurrentWeatherDataDto? = null,
    val daily: DailyWeatherDataDto? = null
)

@Serializable
data class CurrentWeatherDataDto(
    @SerialName("temperature_2m")
    val temperature: Double,
    @SerialName("relative_humidity_2m")
    val relativeHumidity: Int = 0,
    @SerialName("apparent_temperature")
    val apparentTemperature: Double = 0.0,
    @SerialName("weather_code")
    val weatherCode: Int = 0,
    @SerialName("wind_speed_10m")
    val windSpeed: Double = 0.0
)

@Serializable
data class DailyWeatherDataDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int> = emptyList(),
    @SerialName("temperature_2m_max")
    val maxTemp: List<Double> = emptyList(),
    @SerialName("temperature_2m_min")
    val minTemp: List<Double> = emptyList()
)

fun mapWeatherCodeToDescription(code: Int): String {
    return when (code) {
        0 -> "Clear sky"
        1, 2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Thunderstorm"
        else -> "Partly cloudy"
    }
}

fun mapWeatherCodeToIcon(code: Int): Int {
    return when (code) {
        0 -> R.drawable.weather_clear
        1, 2 -> R.drawable.weather_partly_cloudy
        3, 45, 48 -> R.drawable.weather_cloudy
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99 -> R.drawable.weather_rain
        71, 73, 75, 77, 85, 86 -> R.drawable.weather_snow
        else -> R.drawable.weather_unknown
    }
}
