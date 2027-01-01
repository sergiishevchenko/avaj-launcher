package avaj.simulator;

import java.util.Objects;
import java.util.SplittableRandom;

public class WeatherProvider {
	private static final WeatherProvider INSTANCE = new WeatherProvider();
	private String[] weather = {"RAIN", "FOG", "SUN", "SNOW"};

	private WeatherProvider() {
	}

	public static WeatherProvider getInstance() {
		return INSTANCE;
	}

	public String getCurrentWeather(Coordinates coordinates) {
		long seed = Objects.hash(
				coordinates.getLongitude(),
				coordinates.getLatitude(),
				coordinates.getHeight());
		return weather[new SplittableRandom(seed).nextInt(weather.length)];
	}
}
