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
data class OpenWeatherCurrentDto(
    val name: String? = null,
    val main: OpenWeatherMainDto? = null,
    val weather: List<OpenWeatherDescriptionDto>? = null,
    val wind: OpenWeatherWindDto? = null
)

@Serializable
data class OpenWeatherMainDto(
    val temp: Double = 0.0,
    @SerialName("feels_like")
    val feelsLike: Double = 0.0,
    val humidity: Int = 0,
    @SerialName("temp_min")
    val tempMin: Double = 0.0,
    @SerialName("temp_max")
    val tempMax: Double = 0.0
)

@Serializable
data class OpenWeatherDescriptionDto(
    val main: String = "",
    val description: String = "",
    val icon: String = ""
)

@Serializable
data class OpenWeatherWindDto(
    val speed: Double = 0.0
)

@Serializable
data class OpenWeatherForecastDto(
    val city: OpenWeatherCityDto? = null,
    val list: List<OpenWeatherForecastItemDto> = emptyList()
)

@Serializable
data class OpenWeatherCityDto(
    val name: String = ""
)

@Serializable
data class OpenWeatherForecastItemDto(
    @SerialName("dt_txt")
    val dtTxt: String = "",
    val main: OpenWeatherMainDto? = null,
    val weather: List<OpenWeatherDescriptionDto>? = null
)

@Serializable
data class OpenMeteoResponse(
    @SerialName("current")
    val current: OpenMeteoCurrentDto? = null,
    val daily: OpenMeteoDailyDto? = null
)

@Serializable
data class OpenMeteoCurrentDto(
    @SerialName("temperature_2m")
    val temperature: Double = 0.0,
    @SerialName("apparent_temperature")
    val apparentTemperature: Double = 0.0,
    @SerialName("relative_humidity_2m")
    val relativeHumidity: Int = 0,
    @SerialName("wind_speed_10m")
    val windSpeed: Double = 0.0,
    @SerialName("weather_code")
    val weatherCode: Int = 0
)

@Serializable
data class OpenMeteoDailyDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int> = emptyList(),
    @SerialName("temperature_2m_max")
    val maxTemp: List<Double> = emptyList(),
    @SerialName("temperature_2m_min")
    val minTemp: List<Double> = emptyList()
)

fun mapIconToResource(description: String): Int {
    val lower = description.lowercase()
    return when {
        lower.contains("clear") || lower.contains("sun") -> R.drawable.weather_clear
        lower.contains("partly") -> R.drawable.weather_partly_cloudy
        lower.contains("cloud") || lower.contains("overcast") || lower.contains("fog") -> R.drawable.weather_cloudy
        lower.contains("rain") || lower.contains("drizzle") || lower.contains("thunder") -> R.drawable.weather_rain
        lower.contains("snow") || lower.contains("sleet") || lower.contains("ice") -> R.drawable.weather_snow
        else -> R.drawable.weather_cloudy
    }
}
