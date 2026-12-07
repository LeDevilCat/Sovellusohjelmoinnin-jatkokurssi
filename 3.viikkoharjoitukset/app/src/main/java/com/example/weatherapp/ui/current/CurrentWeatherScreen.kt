package com.example.weatherapp.ui.current

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.model.LocalCurrentWeather

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrentWeatherScreen(
    onForecastClick: (String) -> Unit,
    viewModel: CurrentWeatherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchInput by remember { mutableStateOf("") }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    label = { Text("City name") },
                    placeholder = { Text("e.g. Tampere") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (searchInput.isNotBlank()) {
                            viewModel.fetchCurrentWeather(searchInput.trim())
                        }
                    }
                ) {
                    Text("Search")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Tampere", "Helsinki", "Oulu", "Turku").forEach { city ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            searchInput = city
                            viewModel.fetchCurrentWeather(city)
                        },
                        label = { Text(city) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (val state = uiState) {
                is CurrentWeatherUiState.Initial,
                is CurrentWeatherUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is CurrentWeatherUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Error: ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.fetchCurrentWeather("Tampere") }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                is CurrentWeatherUiState.Success -> {
                    val weather = state.weather
                    Text(
                        text = weather.city,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.fillMaxWidth()
                    )

                    CurrentWeatherCard(weather = weather)

                    Button(
                        onClick = { onForecastClick(weather.city) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View forecast for ${weather.city}")
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(weather: LocalCurrentWeather) {
    Card(modifier = Modifier.fillMaxWidth()) {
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
private fun WeatherValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
