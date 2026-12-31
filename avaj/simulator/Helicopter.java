package avaj.simulator;

public class Helicopter extends Aircraft {
	public Helicopter(long id, String name, Coordinates coordinates) {
		super(id, name, coordinates);
	}

	@Override
	public void updateConditions() {
		switch (weatherTower.getWeather(coordinates)) {
			case "SUN" -> react(10, 0, 2, "This is hot.");
			case "RAIN" -> react(5, 0, 0, "I'm singing in the rain!");
			case "FOG" -> react(1, 0, 0, "Where am I going?");
			case "SNOW" -> react(0, 0, -12, "My rotor is going to freeze!");
		}
	}
}
