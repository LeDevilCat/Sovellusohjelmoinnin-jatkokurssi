import 'package:material_ui/material_ui.dart';

void main() {
  runApp(const WeatherApp());
}

class WeatherApp extends StatelessWidget {
  const WeatherApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Weather Card',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.deepPurple,
          brightness: Brightness.light,
        ),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.deepPurple,
          brightness: Brightness.dark,
        ),
      ),
      home: const WeatherHomePage(),
    );
  }
}

class WeatherHomePage extends StatefulWidget {
  const WeatherHomePage({super.key});

  @override
  State<WeatherHomePage> createState() => _WeatherHomePageState();
}

class _WeatherHomePageState extends State<WeatherHomePage> {
  final TextEditingController _cityController = TextEditingController();
  String _searchedCity = 'Helsinki';
  bool _useFahrenheit = false;

  @override
  void dispose() {
    _cityController.dispose();
    super.dispose();
  }

  void _updateCity() {
    final input = _cityController.text.trim();
    if (input.isNotEmpty) {
      setState(() {
        _searchedCity = input;
      });
    }
  }

  WeatherInfo _getWeatherForCity(String city) {
    final normalized = city.trim().toLowerCase();
    switch (normalized) {
      case 'helsinki':
        return WeatherInfo(
          cityName: 'Helsinki',
          temperature: 18,
          condition: 'Aurinkoista',
          icon: Icons.wb_sunny,
          humidity: 55,
          windSpeed: 4.2,
        );
      case 'tampere':
        return WeatherInfo(
          cityName: 'Tampere',
          temperature: 15,
          condition: 'Pilvistä',
          icon: Icons.cloud,
          humidity: 65,
          windSpeed: 3.5,
        );
      case 'turku':
        return WeatherInfo(
          cityName: 'Turku',
          temperature: 17,
          condition: 'Puolipilvistä',
          icon: Icons.cloud_queue,
          humidity: 60,
          windSpeed: 5.0,
        );
      case 'oulu':
        return WeatherInfo(
          cityName: 'Oulu',
          temperature: 12,
          condition: 'Sadekuroja',
          icon: Icons.water_drop,
          humidity: 80,
          windSpeed: 6.1,
        );
      case 'rovaniemi':
        return WeatherInfo(
          cityName: 'Rovaniemi',
          temperature: 5,
          condition: 'Lumisadetta',
          icon: Icons.ac_unit,
          humidity: 85,
          windSpeed: 4.8,
        );
      default:
        final hash = city.hashCode.abs();
        final temp = (hash % 30) - 5;
        final conditions = [
          ('Aurinkoista', Icons.wb_sunny),
          ('Puolipilvistä', Icons.cloud_queue),
          ('Pilvistä', Icons.cloud),
          ('Sadekuroja', Icons.water_drop),
          ('Ukkosta', Icons.thunderstorm),
        ];
        final picked = conditions[hash % conditions.length];
        return WeatherInfo(
          cityName: city,
          temperature: temp,
          condition: picked.$1,
          icon: picked.$2,
          humidity: 40 + (hash % 50),
          windSpeed: 1.0 + ((hash % 100) / 10.0),
        );
    }
  }

  @override
  Widget build(BuildContext context) {
    final weather = _getWeatherForCity(_searchedCity);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Weather Card'),
        centerTitle: true,
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _cityController,
                    decoration: const InputDecoration(
                      labelText: 'Kaupungin nimi',
                      hintText: 'Syötä kaupunki (esim. Tampere)',
                      border: OutlineInputBorder(),
                      prefixIcon: Icon(Icons.location_city),
                    ),
                    onSubmitted: (_) => _updateCity(),
                  ),
                ),
                const SizedBox(width: 8),
                FilledButton.icon(
                  onPressed: _updateCity,
                  icon: const Icon(Icons.search),
                  label: const Text('Hae'),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                const Text('°C', style: TextStyle(fontWeight: FontWeight.bold)),
                Switch(
                  value: _useFahrenheit,
                  onChanged: (value) {
                    setState(() {
                      _useFahrenheit = value;
                    });
                  },
                ),
                const Text('°F', style: TextStyle(fontWeight: FontWeight.bold)),
              ],
            ),
            const SizedBox(height: 12),
            WeatherCard(
              weather: weather,
              useFahrenheit: _useFahrenheit,
            ),
          ],
        ),
      ),
    );
  }
}

class WeatherCard extends StatelessWidget {
  final WeatherInfo weather;
  final bool useFahrenheit;

  const WeatherCard({
    super.key,
    required this.weather,
    this.useFahrenheit = false,
  });

  int get _displayedTemperature {
    if (useFahrenheit) {
      return ((weather.temperature * 9 / 5) + 32).round();
    }
    return weather.temperature;
  }

  String get _unitSymbol => useFahrenheit ? '°F' : '°C';

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 4,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
      ),
      child: Padding(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              weather.cityName,
              style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
            ),
            const SizedBox(height: 12),
            Icon(
              weather.icon,
              size: 72,
              color: Theme.of(context).colorScheme.primary,
            ),
            const SizedBox(height: 12),
            Text(
              '$_displayedTemperature$_unitSymbol',
              style: Theme.of(context).textTheme.displaySmall?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
            ),
            const SizedBox(height: 4),
            Text(
              weather.condition,
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const Divider(height: 32),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceAround,
              children: [
                Row(
                  children: [
                    const Icon(Icons.water_drop_outlined, size: 20),
                    const SizedBox(width: 4),
                    Text('Kosteus: ${weather.humidity}%'),
                  ],
                ),
                Row(
                  children: [
                    const Icon(Icons.air, size: 20),
                    const SizedBox(width: 4),
                    Text('Tuuli: ${weather.windSpeed.toStringAsFixed(1)} m/s'),
                  ],
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class WeatherInfo {
  final String cityName;
  final int temperature;
  final String condition;
  final IconData icon;
  final int humidity;
  final double windSpeed;

  WeatherInfo({
    required this.cityName,
    required this.temperature,
    required this.condition,
    required this.icon,
    required this.humidity,
    required this.windSpeed,
  });
}
