package com.example.weatherapp.ui.current

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.model.LocalCurrentWeather

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrentWeatherScreen(
    onForecastClick: () -> Unit
) {
    val weather = LocalCurrentWeather(
        city = "Tampere",
        temperature = 4.5,
        feelsLike = 1.8,
        description = "Partly cloudy",
        humidity = 81,
        windSpeed = 4.2,
        iconResource = R.drawable.weather_cloudy
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Current Weather") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = weather.city,
                style = MaterialTheme.typography.headlineMedium
            )

            CurrentWeatherCard(weather = weather)

            Button(
                onClick = onForecastClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View forecast")
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(
    weather: LocalCurrentWeather
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = weather.iconResource),
                contentDescription = weather.description,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${weather.temperature} °C",
                style = MaterialTheme.typography.displayMedium
            )

            Text(
                text = weather.description,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherValue(
                    label = "Feels like",
                    value = "${weather.feelsLike} °C"
                )

                WeatherValue(
                    label = "Humidity",
                    value = "${weather.humidity} %"
                )

                WeatherValue(
                    label = "Wind",
                    value = "${weather.windSpeed} m/s"
                )
            }
        }
    }
}

@Composable
private fun WeatherValue(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
