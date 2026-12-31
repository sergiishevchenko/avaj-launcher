package avaj.simulator;

public class Balloon extends Aircraft {
	public Balloon(long id, String name, Coordinates coordinates) {
		super(id, name, coordinates);
	}

	@Override
	public void updateConditions() {
		switch (weatherTower.getWeather(coordinates)) {
			case "SUN" -> react(2, 0, 4, "Let's enjoy the good weather and take some pics.");
			case "RAIN" -> react(0, 0, -5, "Damn you rain! You messed up my balloon.");
			case "FOG" -> react(0, 0, -3, "I can't see anything!");
			case "SNOW" -> react(0, 0, -15, "It's snowing. We're gonna crash.");
		}
	}
}
