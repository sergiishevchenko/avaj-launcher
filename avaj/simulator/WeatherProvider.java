package avaj.simulator;

public class WeatherProvider {
	private static final WeatherProvider INSTANCE = new WeatherProvider();
	private String[] weather = {"RAIN", "FOG", "SUN", "SNOW"};

	private WeatherProvider() {
	}

	public static WeatherProvider getInstance() {
		return INSTANCE;
	}

	public String getCurrentWeather(Coordinates coordinates) {
		int i = Math.floorMod(
				coordinates.getLongitude() + coordinates.getLatitude() + coordinates.getHeight(),
				weather.length);
		return weather[i];
	}
}
