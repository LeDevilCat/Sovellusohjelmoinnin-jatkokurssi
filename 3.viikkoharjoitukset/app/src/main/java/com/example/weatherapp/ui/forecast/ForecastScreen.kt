package com.example.weatherapp.ui.forecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.model.LocalForecastItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    onBackClick: () -> Unit
) {
    val forecast = listOf(
        LocalForecastItem(
            date = "Thursday",
            minimumTemperature = 1.0,
            maximumTemperature = 5.0,
            description = "Cloudy",
            iconResource = R.drawable.weather_cloudy
        ),
        LocalForecastItem(
            date = "Friday",
            minimumTemperature = -1.0,
            maximumTemperature = 4.0,
            description = "Rain",
            iconResource = R.drawable.weather_rain
        ),
        LocalForecastItem(
            date = "Saturday",
            minimumTemperature = -3.0,
            maximumTemperature = 1.0,
            description = "Snow",
            iconResource = R.drawable.weather_snow
        ),
        LocalForecastItem(
            date = "Sunday",
            minimumTemperature = -2.0,
            maximumTemperature = 3.0,
            description = "Partly cloudy",
            iconResource = R.drawable.weather_cloudy
        ),
        LocalForecastItem(
            date = "Monday",
            minimumTemperature = 0.0,
            maximumTemperature = 4.0,
            description = "Clear",
            iconResource = R.drawable.weather_clear
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weather Forecast") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text("←")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "Tampere",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            ForecastList(
                forecast = forecast,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ForecastList(
    forecast: List<LocalForecastItem>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = forecast,
            key = { item -> item.date }
        ) { item ->
            ForecastCard(item = item)
        }
    }
}

@Composable
fun ForecastCard(
    item: LocalForecastItem
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = item.iconResource),
                contentDescription = item.description,
                modifier = Modifier.size(56.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(text = item.description)
            }

            Text(
                text = "${item.minimumTemperature.toInt()}° / ${item.maximumTemperature.toInt()}°",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
