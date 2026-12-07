package com.example.weatherapp.network

import com.example.weatherapp.model.GeocodingResponse
import com.example.weatherapp.model.OpenMeteoResponse
import com.example.weatherapp.model.OpenWeatherCurrentDto
import com.example.weatherapp.model.OpenWeatherForecastDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface WeatherApiService {

    @GET
    suspend fun getGeocoding(
        @Url url: String = "https://geocoding-api.open-meteo.com/v1/search",
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponse

    @GET("data/2.5/weather")
    suspend fun getWeather(
        @Query("lat") latitude: Double = 61.4978,
        @Query("lon") longitude: Double = 23.7610,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OpenWeatherCurrentDto

    @GET("data/2.5/forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double = 61.4978,
        @Query("lon") longitude: Double = 23.7610,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OpenWeatherForecastDto

    @GET
    suspend fun getOpenMeteoWeather(
        @Url url: String = "https://api.open-meteo.com/v1/forecast?latitude=61.4978&longitude=23.7610&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto"
    ): OpenMeteoResponse

    @GET
    suspend fun getOpenMeteoWeatherForLocation(
        @Url url: String
    ): OpenMeteoResponse
}
