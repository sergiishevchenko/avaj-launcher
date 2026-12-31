package avaj.simulator;

public class JetPlane extends Aircraft {
	public JetPlane(long id, String name, Coordinates coordinates) {
		super(id, name, coordinates);
	}

	@Override
	public void updateConditions() {
		switch (weatherTower.getWeather(coordinates)) {
			case "SUN" -> react(0, 10, 2, "Good visibility, full speed!");
			case "RAIN" -> react(0, 5, 0, "It's raining. Better watch out for lightings.");
			case "FOG" -> react(0, 1, 0, "Foggy windows, careful!");
			case "SNOW" -> react(0, 0, -7, "OMG! Winter is coming!");
		}
	}
}
